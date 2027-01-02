package top.nkbe.singram.settings;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextCheckCell2;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Cells.TextSettingsCell;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Locale;

import top.nkbe.singram.broadcast.BroadcastEntry;
import top.nkbe.singram.broadcast.SinBroadcast;
import top.nkbe.singram.llm.ui.EditTextFactory;
import top.nkbe.singram.ui.cells.HeaderCell;

/**
 * Sin Broadcast settings: prefix commands, blacklist and broadcast targets.
 */
public class BroadcastActivity extends BaseNekoSettingsActivity {

    private int headerRow;
    private int enableRow;
    private int noticeRow;
    private int addPrefixRow;
    private int removePrefixRow;
    private int sendPrefixRow;
    private int delayRow;
    private int richTextRow;

    private int blacklistHeaderRow;
    private int blacklistStartRow;
    private int blacklistEndRow;
    private int blacklistEmptyRow;
    private int clearBlacklistRow;

    private int targetsHeaderRow;
    private int targetsRow;
    private int composeRow;
    private int lastResultRow;
    private int retryFailedRow;
    private int targetsNoticeRow;

    @Override
    public int getBaseGuid() {
        return 16000;
    }

    @Override
    public int getDrawable() {
        return R.drawable.msg_send;
    }

    @Override
    protected String getKey() {
        return "sinbroadcast";
    }

    @Override
    public void updateRows() {
        super.updateRows();

        headerRow = addRow();
        enableRow = addRow();
        noticeRow = addRow();
        addPrefixRow = addRow();
        removePrefixRow = addRow();
        sendPrefixRow = addRow();
        delayRow = addRow();
        richTextRow = addRow();

        ArrayList<BroadcastEntry> blacklist = SinBroadcast.getBlacklist(getCurrentAccount());
        blacklistHeaderRow = addRow();
        if (blacklist.isEmpty()) {
            blacklistStartRow = -1;
            blacklistEndRow = -1;
            blacklistEmptyRow = addRow();
            clearBlacklistRow = -1;
        } else {
            blacklistStartRow = addRow();
            for (int i = 1; i < blacklist.size(); i++) {
                addRow();
            }
            blacklistEndRow = blacklistStartRow + blacklist.size();
            blacklistEmptyRow = -1;
            clearBlacklistRow = addRow();
        }

        targetsHeaderRow = addRow();
        targetsRow = addRow();
        composeRow = addRow();
        lastResultRow = addRow();
        retryFailedRow = SinBroadcast.getFailedCount(getCurrentAccount()) > 0 ? addRow() : -1;
        targetsNoticeRow = addRow();
    }

    @Override
    protected String getActionBarTitle() {
        return getString(R.string.SinBroadcast);
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    private void refreshRows() {
        updateRows();
        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    private void showPrefixDialog(int kind) {
        int account = getCurrentAccount();
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        String current;
        String title;
        if (kind == 0) {
            current = SinBroadcast.getAddPrefix(account);
            title = getString(R.string.SinBroadcastAddPrefix);
        } else if (kind == 1) {
            current = SinBroadcast.getRemovePrefix(account);
            title = getString(R.string.SinBroadcastRemovePrefix);
        } else {
            current = SinBroadcast.getSendPrefix(account);
            title = getString(R.string.SinBroadcastSendPrefix);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourcesProvider);
        builder.setTitle(title);
        EditTextBoldCursor editText = EditTextFactory.createAndSetupEditText(
                context, resourcesProvider, current, getString(R.string.SinBroadcastPrefixHint),
                EditorInfo.IME_ACTION_DONE, true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        FrameLayout container = new FrameLayout(context);
        container.addView(editText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 24, 4, 24, 0));
        builder.setView(container);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton(getString(R.string.OK), null);
        AlertDialog dialog = builder.create();
        showDialog(dialog);
        View button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (button != null) {
            button.setOnClickListener(v -> {
                String value = editText.getText() == null ? "" : editText.getText().toString().trim();
                if (kind == 0) {
                    SinBroadcast.setAddPrefix(account, value);
                } else if (kind == 1) {
                    SinBroadcast.setRemovePrefix(account, value);
                } else {
                    SinBroadcast.setSendPrefix(account, value);
                }
                dialog.dismiss();
                refreshRows();
            });
        }
    }

    private void showDelayDialog() {
        int account = getCurrentAccount();
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourcesProvider);
        builder.setTitle(getString(R.string.SinBroadcastDelay));
        String current = String.format(Locale.US, "%.1f", SinBroadcast.getDelayMs(account) / 1000f);
        EditTextBoldCursor editText = EditTextFactory.createAndSetupEditText(
                context, resourcesProvider, current, getString(R.string.SinBroadcastDelayHint),
                EditorInfo.IME_ACTION_DONE, true);
        editText.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        editText.setSingleLine(true);
        FrameLayout container = new FrameLayout(context);
        container.addView(editText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 24, 4, 24, 0));
        builder.setView(container);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton(getString(R.string.OK), null);
        AlertDialog dialog = builder.create();
        showDialog(dialog);
        View button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (button != null) {
            button.setOnClickListener(v -> {
                String value = editText.getText() == null ? "" : editText.getText().toString().trim().replace(',', '.');
                try {
                    double seconds = Double.parseDouble(value);
                    seconds = Math.max(0, Math.min(60, seconds));
                    SinBroadcast.setDelayMs(account, (int) Math.round(seconds * 1000));
                    dialog.dismiss();
                    refreshRows();
                } catch (NumberFormatException e) {
                    AndroidUtilities.shakeViewSpring(editText, -4);
                }
            });
        }
    }

    private void showComposeDialog() {
        int account = getCurrentAccount();
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        int sendable = SinBroadcast.countSendableTargets(account);
        if (sendable == 0) {
            BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.SinBroadcastNoTargets)).show();
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourcesProvider);
        builder.setTitle(getString(R.string.SinBroadcastCompose));
        EditTextBoldCursor editText = EditTextFactory.createAndSetupMultilineEditText(
                context, resourcesProvider, "", getString(R.string.SinBroadcastComposeHint),
                EditorInfo.IME_ACTION_NONE, true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        FrameLayout container = new FrameLayout(context);
        container.addView(editText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 24, 4, 24, 0));
        builder.setView(container);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton(getString(R.string.SinBroadcastSend), null);
        AlertDialog dialog = builder.create();
        showDialog(dialog);
        View button = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        if (button != null) {
            button.setOnClickListener(v -> {
                String text = editText.getText() == null ? "" : editText.getText().toString();
                if (text.trim().isEmpty()) {
                    AndroidUtilities.shakeViewSpring(editText, -4);
                    return;
                }
                dialog.dismiss();
                confirmBroadcast(account, text, sendable);
            });
        }
    }

    private void confirmBroadcast(int account, String text, int sendable) {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourcesProvider);
        builder.setTitle(getString(R.string.SinBroadcast));
        builder.setMessage(String.format(Locale.US, getString(R.string.SinBroadcastSendConfirm), sendable));
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton(getString(R.string.SinBroadcastSend), (dialog, which) -> {
            SinBroadcast.sendBroadcast(account, text, () -> {
                if (getParentActivity() != null) {
                    BulletinFactory.of(BroadcastActivity.this)
                            .createSimpleBulletin(R.raw.info, String.format(Locale.US, getString(R.string.SinBroadcastSent), sendable))
                            .show();
                }
            });
        });
        showDialog(builder.create());
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        int account = getCurrentAccount();
        if (position == enableRow) {
            boolean enabled = !SinBroadcast.isEnabled(account);
            SinBroadcast.setEnabled(account, enabled);
            if (view instanceof TextCheckCell2) {
                ((TextCheckCell2) view).setChecked(enabled);
            }
        } else if (position == addPrefixRow) {
            showPrefixDialog(0);
        } else if (position == removePrefixRow) {
            showPrefixDialog(1);
        } else if (position == sendPrefixRow) {
            showPrefixDialog(2);
        } else if (position == delayRow) {
            showDelayDialog();
        } else if (position == richTextRow) {
            boolean enabled = !SinBroadcast.isRichTextEnabled(account);
            SinBroadcast.setRichTextEnabled(account, enabled);
            if (view instanceof TextCheckCell) {
                ((TextCheckCell) view).setChecked(enabled);
            }
        } else if (position == targetsRow) {
            presentFragment(new BroadcastTargetsActivity());
        } else if (position == composeRow) {
            showComposeDialog();
        } else if (position == retryFailedRow) {
            SinBroadcast.retryFailed(account);
            refreshRows();
        } else if (clearBlacklistRow != -1 && position == clearBlacklistRow) {
            AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity(), resourcesProvider);
            builder.setTitle(getString(R.string.SinBroadcastClearBlacklist));
            builder.setMessage(getString(R.string.SinBroadcastClearConfirm));
            builder.setNegativeButton(getString(R.string.Cancel), null);
            builder.setPositiveButton(getString(R.string.Delete), (dialog, which) -> {
                SinBroadcast.clearBlacklist(account);
                refreshRows();
            });
            showDialog(builder.create());
        } else if (blacklistStartRow != -1 && position >= blacklistStartRow && position < blacklistEndRow) {
            ArrayList<BroadcastEntry> blacklist = SinBroadcast.getBlacklist(account);
            int index = position - blacklistStartRow;
            if (index >= 0 && index < blacklist.size()) {
                BroadcastEntry entry = blacklist.get(index);
                SinBroadcast.removeFromBlacklist(account, entry.dialogId);
                refreshRows();
            }
        }
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            int type = holder.getItemViewType();
            return type == TYPE_CHECK2 || type == TYPE_CHECK || type == TYPE_SETTINGS;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position, boolean payload) {
            int account = getCurrentAccount();
            switch (holder.getItemViewType()) {
                case TYPE_HEADER: {
                    HeaderCell headerCell = (HeaderCell) holder.itemView;
                    if (position == headerRow) {
                        headerCell.setText(getString(R.string.SinBroadcast));
                    } else if (position == blacklistHeaderRow) {
                        headerCell.setText(getString(R.string.SinBroadcastBlacklist));
                    } else if (position == targetsHeaderRow) {
                        headerCell.setText(getString(R.string.SinBroadcastTargets));
                    }
                    break;
                }
                case TYPE_CHECK2: {
                    TextCheckCell2 checkCell = (TextCheckCell2) holder.itemView;
                    checkCell.setTextAndCheck(getString(R.string.SinBroadcastEnable), SinBroadcast.isEnabled(account), true, true);
                    checkCell.getCheckBox().setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked, Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
                    checkCell.getCheckBox().setDrawIconType(0);
                    break;
                }
                case TYPE_CHECK: {
                    TextCheckCell checkCell = (TextCheckCell) holder.itemView;
                    if (position == richTextRow) {
                        checkCell.setTextAndCheck(getString(R.string.SinBroadcastRichText), SinBroadcast.isRichTextEnabled(account), true);
                    }
                    break;
                }
                case TYPE_INFO_PRIVACY: {
                    TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                    if (position == noticeRow) {
                        cell.setText(getString(R.string.SinBroadcastNotice));
                    } else if (position == targetsNoticeRow) {
                        cell.setText(getString(R.string.SinBroadcastTargetsNotice));
                    } else if (position == blacklistEmptyRow) {
                        cell.setText(getString(R.string.SinBroadcastBlacklistEmpty));
                    }
                    break;
                }
                case TYPE_SETTINGS: {
                    TextSettingsCell cell = (TextSettingsCell) holder.itemView;
                    if (position == addPrefixRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastAddPrefix), SinBroadcast.getAddPrefix(account), true);
                    } else if (position == removePrefixRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastRemovePrefix), SinBroadcast.getRemovePrefix(account), true);
                    } else if (position == sendPrefixRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastSendPrefix), SinBroadcast.getSendPrefix(account), true);
                    } else if (position == delayRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastDelay), String.format(Locale.US, getString(R.string.SinBroadcastDelayValue), String.format(Locale.US, "%.1f", SinBroadcast.getDelayMs(account) / 1000f)), true);
                    } else if (position == targetsRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastTargets), String.valueOf(SinBroadcast.getTargets(account).size()), true);
                    } else if (position == composeRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastCompose), String.valueOf(SinBroadcast.countSendableTargets(account)), true);
                    } else if (position == lastResultRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastLastResult), String.format(Locale.US, getString(R.string.SinBroadcastLastResultValue), SinBroadcast.getLastSentCount(account), SinBroadcast.getFailedCount(account)), true);
                    } else if (position == retryFailedRow) {
                        cell.setTextAndValue(getString(R.string.SinBroadcastRetryFailed), String.valueOf(SinBroadcast.getFailedCount(account)), true);
                    } else if (clearBlacklistRow != -1 && position == clearBlacklistRow) {
                        cell.setText(getString(R.string.SinBroadcastClearBlacklist), false);
                    } else if (blacklistStartRow != -1 && position >= blacklistStartRow && position < blacklistEndRow) {
                        ArrayList<BroadcastEntry> blacklist = SinBroadcast.getBlacklist(account);
                        int index = position - blacklistStartRow;
                        if (index >= 0 && index < blacklist.size()) {
                            BroadcastEntry entry = blacklist.get(index);
                            String value = String.format(Locale.US, getString(R.string.SinBroadcastAccount), entry.account + 1);
                            cell.setTextAndValue(entry.title, value, position + 1 < blacklistEndRow);
                        }
                    }
                    break;
                }
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (position == headerRow || position == blacklistHeaderRow || position == targetsHeaderRow) {
                return TYPE_HEADER;
            } else if (position == enableRow) {
                return TYPE_CHECK2;
            } else if (position == richTextRow) {
                return TYPE_CHECK;
            } else if (position == noticeRow || position == targetsNoticeRow || position == blacklistEmptyRow) {
                return TYPE_INFO_PRIVACY;
            }
            return TYPE_SETTINGS;
        }
    }
}
