package top.nkbe.singram.broadcast;

import android.content.SharedPreferences;
import android.text.TextUtils;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SendMessagesHelper;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tlgen.TLGen_Chat;
import org.telegram.tgnet.TLRPC;
import org.telegram.tlgen.TLGen_User;

import java.util.ArrayList;

/**
 * Storage, prefix commands and the sender of the Sin Broadcast feature.
 *
 * Everything is stored per account: if the feature is enabled on account A and
 * not on account B, the prefix commands simply do nothing on B.
 */
public class SinBroadcast {

    public static final String DEFAULT_ADD_PREFIX = "xaddbl";
    public static final String DEFAULT_REMOVE_PREFIX = "xrmbl";
    public static final String DEFAULT_SEND_PREFIX = "xbc";
    public static final int DEFAULT_DELAY_MS = 1500;

    private static final String KEY_ENABLED = "sinBroadcast.enabled";
    private static final String KEY_ADD_PREFIX = "sinBroadcast.addPrefix";
    private static final String KEY_REMOVE_PREFIX = "sinBroadcast.removePrefix";
    private static final String KEY_SEND_PREFIX = "sinBroadcast.sendPrefix";
    private static final String KEY_DELAY = "sinBroadcast.delayMs";
    private static final String KEY_RICH_TEXT = "sinBroadcast.richText";
    private static final String KEY_BLACKLIST = "sinBroadcast.blacklist";
    private static final String KEY_TARGETS = "sinBroadcast.targets";

    private static boolean sendingBroadcast;

    private static final java.util.ArrayDeque<BroadcastEntry> queue = new java.util.ArrayDeque<>();
    private static final android.util.SparseLongArray floodWaitUntil = new android.util.SparseLongArray();
    private static int queueAccount;
    private static String queueText;
    private static ArrayList<TLRPC.MessageEntity> queueEntities;
    private static Runnable queueDone;
    private static BroadcastEntry lastSentEntry;

    public static final int MAX_TARGETS = 300;
    private static final String KEY_FAILED = "sinBroadcast.failed";
    private static final String KEY_FAILED_TEXT = "sinBroadcast.failedText";
    private static final String KEY_LAST_SENT = "sinBroadcast.lastSent";

    private static final ArrayList<BroadcastEntry> failedList = new ArrayList<>();
    private static int sentCount;

    public static SharedPreferences prefs(int account) {
        return MessagesController.getMainSettings(account);
    }

    public static boolean isEnabled(int account) {
        return prefs(account).getBoolean(KEY_ENABLED, false);
    }

    public static void setEnabled(int account, boolean enabled) {
        prefs(account).edit().putBoolean(KEY_ENABLED, enabled).apply();
    }

    public static String getAddPrefix(int account) {
        String value = prefs(account).getString(KEY_ADD_PREFIX, null);
        return value == null ? DEFAULT_ADD_PREFIX : value;
    }

    public static void setAddPrefix(int account, String prefix) {
        prefs(account).edit().putString(KEY_ADD_PREFIX, prefix == null ? "" : prefix.trim()).apply();
    }

    public static String getRemovePrefix(int account) {
        String value = prefs(account).getString(KEY_REMOVE_PREFIX, null);
        return value == null ? DEFAULT_REMOVE_PREFIX : value;
    }

    public static void setRemovePrefix(int account, String prefix) {
        prefs(account).edit().putString(KEY_REMOVE_PREFIX, prefix == null ? "" : prefix.trim()).apply();
    }

    public static String getSendPrefix(int account) {
        String value = prefs(account).getString(KEY_SEND_PREFIX, null);
        return value == null ? DEFAULT_SEND_PREFIX : value;
    }

    public static void setSendPrefix(int account, String prefix) {
        prefs(account).edit().putString(KEY_SEND_PREFIX, prefix == null ? "" : prefix.trim()).apply();
    }

    public static int getDelayMs(int account) {
        return prefs(account).getInt(KEY_DELAY, DEFAULT_DELAY_MS);
    }

    public static void setDelayMs(int account, int delayMs) {
        prefs(account).edit().putInt(KEY_DELAY, Math.max(0, delayMs)).apply();
    }

    public static boolean isRichTextEnabled(int account) {
        return prefs(account).getBoolean(KEY_RICH_TEXT, true);
    }

    public static void setRichTextEnabled(int account, boolean enabled) {
        prefs(account).edit().putBoolean(KEY_RICH_TEXT, enabled).apply();
    }

    public static ArrayList<BroadcastEntry> getBlacklist(int account) {
        return readEntries(prefs(account).getString(KEY_BLACKLIST, null));
    }

    public static ArrayList<BroadcastEntry> getTargets(int account) {
        return readEntries(prefs(account).getString(KEY_TARGETS, null));
    }

    public static void setTargets(int account, ArrayList<BroadcastEntry> entries) {
        writeEntries(prefs(account), KEY_TARGETS, entries);
    }

    private static ArrayList<BroadcastEntry> readEntries(String raw) {
        ArrayList<BroadcastEntry> result = new ArrayList<>();
        if (TextUtils.isEmpty(raw)) {
            return result;
        }
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                BroadcastEntry entry = BroadcastEntry.fromJson(array.optJSONObject(i));
                if (entry != null) {
                    result.add(entry);
                }
            }
        } catch (Exception ignore) {
        }
        return result;
    }

    private static void writeEntries(SharedPreferences prefs, String key, ArrayList<BroadcastEntry> entries) {
        JSONArray array = new JSONArray();
        if (entries != null) {
            for (BroadcastEntry entry : entries) {
                array.put(entry.toJson());
            }
        }
        prefs.edit().putString(key, array.toString()).apply();
    }

    public static boolean isBlacklisted(int account, long dialogId) {
        for (BroadcastEntry entry : getBlacklist(account)) {
            if (entry.sameChat(account, dialogId)) {
                return true;
            }
        }
        return false;
    }

    public static void addToBlacklist(int account, BroadcastEntry entry) {
        ArrayList<BroadcastEntry> list = getBlacklist(account);
        for (BroadcastEntry existing : list) {
            if (existing.sameChat(account, entry.dialogId)) {
                return;
            }
        }
        list.add(entry);
        writeEntries(prefs(account), KEY_BLACKLIST, list);
    }

    public static void removeFromBlacklist(int account, long dialogId) {
        ArrayList<BroadcastEntry> list = getBlacklist(account);
        list.removeIf(entry -> entry.sameChat(account, dialogId));
        writeEntries(prefs(account), KEY_BLACKLIST, list);
    }

    public static void clearBlacklist(int account) {
        prefs(account).edit().remove(KEY_BLACKLIST).apply();
    }

    /** Resolves a dialog id to a title/type using the data of the given account. */
    public static BroadcastEntry resolveEntry(int account, long dialogId) {
        MessagesController controller = MessagesController.getInstance(account);
        String title = String.valueOf(dialogId);
        int type = BroadcastEntry.TYPE_USER;
        try {
            if (dialogId > 0) {
                TLGen_User user = controller.getUser(dialogId);
                if (user != null) {
                    title = UserObject.getUserName(user);
                    type = BroadcastEntry.TYPE_USER;
                }
            } else {
                TLGen_Chat chat = controller.getChat(-dialogId);
                if (chat != null) {
                    title = chat.title;
                    type = chat.broadcast ? BroadcastEntry.TYPE_CHANNEL : BroadcastEntry.TYPE_GROUP;
                }
            }
        } catch (Exception ignore) {
        }
        return new BroadcastEntry(dialogId, account, title, type);
    }

    /**
     * Called for every outgoing text message. Returns true when the text was a
     * command, in which case the message must not be sent.
     */
    public static boolean handleCommand(int account, long peer, String text, MessageObject replyTo) {
        if (sendingBroadcast || peer == 0 || TextUtils.isEmpty(text)) {
            return false;
        }
        if (!isEnabled(account)) {
            return false;
        }
        String trimmed = text.trim();
        String addPrefix = getAddPrefix(account).trim();
        String removePrefix = getRemovePrefix(account).trim();
        if (!addPrefix.isEmpty() && trimmed.startsWith(addPrefix)) {
            BroadcastEntry entry = resolveEntry(account, peer);
            addToBlacklist(account, entry);
            toast("Blacklisted: " + entry.title);
            return true;
        }
        String sendPrefix = getSendPrefix(account).trim();
        if (!sendPrefix.isEmpty() && trimmed.startsWith(sendPrefix)) {
            String payload = trimmed.substring(sendPrefix.length()).trim();
            if (payload.isEmpty()) {
                if (replyTo != null && replyTo.messageText != null) {
                    if (countSendableTargets(account) == 0) {
                        toast("No broadcast chats selected");
                        return true;
                    }
                    ArrayList<TLRPC.MessageEntity> entities = replyTo.messageOwner == null ? null : replyTo.messageOwner.entities;
                    sendBroadcast(account, replyTo.messageText.toString(), entities, null);
                    toast("Replied message broadcast queued");
                } else {
                    toast("Usage: " + sendPrefix + " <message>");
                }
                return true;
            }
            if (countSendableTargets(account) == 0) {
                toast("No broadcast chats selected");
                return true;
            }
            sendBroadcast(account, payload, null);
            toast("Broadcast queued");
            return true;
        }
        if (!removePrefix.isEmpty() && trimmed.startsWith(removePrefix)) {
            if (isBlacklisted(account, peer)) {
                removeFromBlacklist(account, peer);
                toast("Removed from broadcast blacklist");
            } else {
                toast("This chat is not in the broadcast blacklist");
            }
            return true;
        }
        return false;
    }

    /**
     * Sends the text to every selected target, skipping blacklisted chats.
     * Each target is sent through the account that owns that chat.
     */
    public static void sendBroadcast(int account, String text, Runnable onDone) {
        sendBroadcast(account, text, null, onDone);
    }

    public static void sendBroadcast(int account, String text, ArrayList<TLRPC.MessageEntity> presetEntities, Runnable onDone) {
        AndroidUtilities.runOnUIThread(() -> {
            ArrayList<BroadcastEntry> targets = new ArrayList<>();
            for (BroadcastEntry entry : getTargets(account)) {
                if (UserConfig.isValidAccount(entry.account) && !isBlacklisted(entry.account, entry.dialogId)) {
                    targets.add(entry);
                }
            }
            if (targets.isEmpty()) {
                toast("No broadcast chats selected");
                return;
            }
            if (BroadcastLogic.exceedsLimit(targets.size(), MAX_TARGETS)) {
                toast("Too many chats (" + targets.size() + "), limit is " + MAX_TARGETS);
                return;
            }
            startQueue(account, text, presetEntities, targets, onDone);
        });
    }

    private static void startQueue(int account, String text, ArrayList<TLRPC.MessageEntity> presetEntities, ArrayList<BroadcastEntry> targets, Runnable onDone) {
        queue.clear();
        queue.addAll(targets);
        queueAccount = account;
        queueText = text;
        queueEntities = presetEntities == null ? null : new ArrayList<>(presetEntities);
        queueDone = onDone;
        lastSentEntry = null;
        failedList.clear();
        sentCount = 0;
        sendNext();
    }

    /** Re-sends the last text to the chats that failed. */
    public static void retryFailed(int account) {
        ArrayList<BroadcastEntry> failed = getFailedEntries(account);
        String text = prefs(account).getString(KEY_FAILED_TEXT, null);
        if (failed.isEmpty() || text == null) {
            return;
        }
        startQueue(account, text, null, failed, null);
    }

    public static int getLastSentCount(int account) {
        return prefs(account).getInt(KEY_LAST_SENT, 0);
    }

    public static int getFailedCount(int account) {
        return getFailedEntries(account).size();
    }

    public static ArrayList<BroadcastEntry> getFailedEntries(int account) {
        return readEntries(prefs(account).getString(KEY_FAILED, null));
    }

    private static String usernameOf(int account, long dialogId) {
        MessagesController controller = MessagesController.getInstance(account);
        try {
            if (dialogId > 0) {
                TLGen_User user = controller.getUser(dialogId);
                return user == null || user.username == null ? "" : user.username;
            }
            TLGen_Chat chat = controller.getChat(-dialogId);
            return chat == null || chat.username == null ? "" : chat.username;
        } catch (Exception e) {
            return "";
        }
    }

    private static void sendNext() {
        if (queue.isEmpty()) {
            finishQueue();
            return;
        }
        BroadcastEntry entry = queue.peek();
        long now = System.currentTimeMillis();
        long wait = floodWaitUntil.get(entry.account, 0) - now;
        long delay = Math.max(getDelayMs(queueAccount), wait);
        AndroidUtilities.runOnUIThread(() -> {
            BroadcastEntry next = queue.poll();
            if (next == null) {
                return;
            }
            sendingBroadcast = true;
            try {
                String text = queueText;
                ArrayList<TLRPC.MessageEntity> entities;
                if (queueEntities != null) {
                    entities = queueEntities;
                } else {
                    String name = resolveEntry(next.account, next.dialogId).title;
                    text = BroadcastLogic.applyTemplate(queueText, name, usernameOf(next.account, next.dialogId), next.account);
                    if (isRichTextEnabled(queueAccount)) {
                        CharSequence[] message = new CharSequence[]{text};
                        entities = MediaDataController.getInstance(next.account).getEntities(message, true, true);
                        text = message[0].toString();
                    } else {
                        entities = null;
                    }
                }
                SendMessagesHelper.SendMessageParams params =
                        SendMessagesHelper.SendMessageParams.of(text, next.dialogId);
                params.entities = entities;
                lastSentEntry = next;
                sentCount++;
                SendMessagesHelper.getInstance(next.account).sendMessage(params);
            } catch (Exception ignore) {
            } finally {
                sendingBroadcast = false;
            }
            sendNext();
        }, delay);
    }

    private static void finishQueue() {
        writeEntries(prefs(queueAccount), KEY_FAILED, failedList);
        prefs(queueAccount).edit()
                .putInt(KEY_LAST_SENT, Math.max(0, sentCount))
                .putString(KEY_FAILED_TEXT, queueText)
                .apply();
        Runnable done = queueDone;
        queueDone = null;
        if (done != null) {
            done.run();
        }
    }

    /**
     * Called by the send request error callback. A FLOOD_WAIT pauses the queue
     * and puts the failed chat back in front; other errors are collected so
     * they can be retried from Sin Settings.
     */
    public static void onSendError(int account, long dialogId, String errorText) {
        int seconds = BroadcastLogic.parseFloodWaitSeconds(errorText);
        if (seconds <= 0) {
            AndroidUtilities.runOnUIThread(() -> {
                if (!queue.isEmpty() && lastSentEntry != null && lastSentEntry.sameChat(account, dialogId)) {
                    sentCount--;
                    failedList.add(lastSentEntry);
                    lastSentEntry = null;
                }
            });
            return;
        }
        final int waitSeconds = seconds;
        final long until = System.currentTimeMillis() + waitSeconds * 1000L;
        floodWaitUntil.put(account, until);
        AndroidUtilities.runOnUIThread(() -> {
            if (queue.isEmpty()) {
                return;
            }
            if (lastSentEntry != null && lastSentEntry.sameChat(account, dialogId)) {
                queue.addFirst(lastSentEntry);
                lastSentEntry = null;
                sentCount--;
            }
            toast("Flood wait " + waitSeconds + "s, broadcast paused");
        });
    }

    public static boolean isBroadcasting() {
        return !queue.isEmpty();
    }

    public static int countSendableTargets(int account) {
        int count = 0;
        for (BroadcastEntry target : getTargets(account)) {
            if (UserConfig.isValidAccount(target.account) && !isBlacklisted(target.account, target.dialogId)) {
                count++;
            }
        }
        return count;
    }

    private static void toast(String message) {
        AndroidUtilities.runOnUIThread(() -> {
            try {
                Toast.makeText(ApplicationLoader.applicationContext, message, Toast.LENGTH_SHORT).show();
            } catch (Exception ignore) {
            }
        });
    }
}
