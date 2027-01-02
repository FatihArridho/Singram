package top.nkbe.singram.broadcast;

import org.json.JSONObject;

/**
 * One chat (target or blacklist entry) of the Sin Broadcast feature.
 * Every entry knows the account it belongs to, so a broadcast started from
 * one account can reach chats of the other accounts too.
 */
public class BroadcastEntry {

    public static final int TYPE_USER = 0;
    public static final int TYPE_GROUP = 1;
    public static final int TYPE_CHANNEL = 2;

    public long dialogId;
    public int account;
    public String title;
    public int type;

    public BroadcastEntry(long dialogId, int account, String title, int type) {
        this.dialogId = dialogId;
        this.account = account;
        this.title = title;
        this.type = type;
    }

    public String key() {
        return account + ":" + dialogId;
    }

    public boolean sameChat(int account, long dialogId) {
        return this.account == account && this.dialogId == dialogId;
    }

    public JSONObject toJson() {
        JSONObject object = new JSONObject();
        try {
            object.put("id", dialogId);
            object.put("acc", account);
            object.put("title", title == null ? "" : title);
            object.put("type", type);
        } catch (Exception ignore) {
        }
        return object;
    }

    public static BroadcastEntry fromJson(JSONObject object) {
        if (object == null) {
            return null;
        }
        return new BroadcastEntry(
                object.optLong("id"),
                object.optInt("acc"),
                object.optString("title", ""),
                object.optInt("type", TYPE_USER)
        );
    }
}
