package top.nkbe.singram.settings;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tlgen.TLGen_Dialog;
import org.telegram.tlgen.TLGen_User;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;

import java.util.ArrayList;
import java.util.Locale;

import top.nkbe.singram.broadcast.BroadcastEntry;
import top.nkbe.singram.broadcast.SinBroadcast;
import top.nkbe.singram.ui.cells.HeaderCell;

/**
 * Picker for the Sin Broadcast targets. It lists the chats of every logged in
 * account (contacts, groups and channels) so the broadcast can reach chats
 * that belong to another account too.
 */
public class BroadcastTargetsActivity extends BaseNekoSettingsActivity {

    private static class Row {
        final boolean header;
        final int account;
        final long dialogId;

        Row(boolean header, int account, long dialogId) {
            this.header = header;
            this.account = account;
            this.dialogId = dialogId;
        }
    }

    private final ArrayList<Row> rows = new ArrayList<>();
    private int emptyRow = -1;

    @Override
    public int getDrawable() {
        return R.drawable.msg_send;
    }

    @Override
    protected String getKey() {
        return "sinbroadcast_targets";
    }

    @Override
    protected String getActionBarTitle() {
        return getString(R.string.SinBroadcastSelectTargets);
    }

    @Override
    public void updateRows() {
        super.updateRows();
        rows.clear();
        emptyRow = -1;

        for (int account = 0; account < UserConfig.MAX_ACCOUNT_COUNT; account++) {
            if (!UserConfig.isValidAccount(account)) {
                continue;
            }
            ArrayList<TLGen_Dialog> dialogs;
            try {
                dialogs = MessagesController.getInstance(account).getAllDialogs();
            } catch (Exception e) {
                dialogs = null;
            }
            if (dialogs == null || dialogs.isEmpty()) {
                continue;
            }
            rows.add(new Row(true, account, 0));
            for (TLGen_Dialog dialog : dialogs) {
                if (dialog == null || dialog.peer == null) {
                    continue;
                }
                long dialogId = DialogObject.getPeerDialogId(dialog.peer);
                if (dialogId == 0) {
                    continue;
                }
                rows.add(new Row(false, account, dialogId));
            }
        }
        if (rows.isEmpty()) {
            emptyRow = addRow();
            return;
        }
        for (int i = 0; i < rows.size(); i++) {
            addRow();
        }
    }

    @Override
    protected BaseListAdapter createAdapter(Context context) {
        return new ListAdapter(context);
    }

    private boolean isSelected(int account, long dialogId) {
        for (BroadcastEntry entry : SinBroadcast.getTargets(getCurrentAccount())) {
            if (entry.sameChat(account, dialogId)) {
                return true;
            }
        }
        return false;
    }

    private void toggle(int account, long dialogId) {
        ArrayList<BroadcastEntry> targets = SinBroadcast.getTargets(getCurrentAccount());
        for (int i = 0; i < targets.size(); i++) {
            if (targets.get(i).sameChat(account, dialogId)) {
                targets.remove(i);
                SinBroadcast.setTargets(getCurrentAccount(), targets);
                return;
            }
        }
        targets.add(SinBroadcast.resolveEntry(account, dialogId));
        SinBroadcast.setTargets(getCurrentAccount(), targets);
    }

    @Override
    protected void onItemClick(View view, int position, float x, float y) {
        if (emptyRow != -1 || position < 0 || position >= rows.size()) {
            return;
        }
        Row row = rows.get(position);
        if (row.header) {
            return;
        }
        toggle(row.account, row.dialogId);
        if (view instanceof CheckBoxCell) {
            ((CheckBoxCell) view).setChecked(isSelected(row.account, row.dialogId), true);
        }
    }

    private class ListAdapter extends BaseListAdapter {

        public ListAdapter(Context context) {
            super(context);
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == TYPE_CHECKBOX2;
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position, boolean payload) {
            if (holder.getItemViewType() == TYPE_INFO_PRIVACY) {
                ((TextInfoPrivacyCell) holder.itemView).setText(getString(R.string.SinBroadcastTargetsEmpty));
                return;
            }
            if (position < 0 || position >= rows.size()) {
                return;
            }
            Row row = rows.get(position);
            if (holder.getItemViewType() == TYPE_HEADER) {
                HeaderCell headerCell = (HeaderCell) holder.itemView;
                String name = "";
                TLGen_User user = UserConfig.getInstance(row.account).getCurrentUser();
                if (user != null) {
                    name = UserObject.getUserName(user);
                }
                headerCell.setText(String.format(Locale.US, getString(R.string.SinBroadcastAccount), row.account + 1) + (name.isEmpty() ? "" : " · " + name));
            } else if (holder.getItemViewType() == TYPE_CHECKBOX2) {
                CheckBoxCell checkBoxCell = (CheckBoxCell) holder.itemView;
                String title = SinBroadcast.resolveEntry(row.account, row.dialogId).title;
                if (SinBroadcast.isBlacklisted(row.account, row.dialogId)) {
                    title = title + " · " + getString(R.string.SinBroadcastBlacklisted);
                }
                checkBoxCell.setText(title, "", isSelected(row.account, row.dialogId), true, true);
                checkBoxCell.setPad(1);
            }
        }

        @Override
        public int getItemViewType(int position) {
            if (emptyRow != -1) {
                return TYPE_INFO_PRIVACY;
            }
            Row row = rows.get(position);
            return row.header ? TYPE_HEADER : TYPE_CHECKBOX2;
        }
    }
}
