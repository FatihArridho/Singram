package top.nkbe.singram.settings;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.DialogObject;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.tlgen.TLGen_Dialog;
import org.telegram.tlgen.TLGen_User;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.ActionBarMenu;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.Cells.CheckBoxCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;

import java.util.ArrayList;
import java.util.Locale;

import top.nkbe.singram.broadcast.BroadcastEntry;
import top.nkbe.singram.broadcast.SinBroadcast;
import top.nkbe.singram.llm.ui.EditTextFactory;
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
    private String query = "";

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
        String filter = query.toLowerCase(Locale.ROOT).trim();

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
            ArrayList<Row> matches = new ArrayList<>();
            for (TLGen_Dialog dialog : dialogs) {
                if (dialog == null || dialog.peer == null) {
                    continue;
                }
                long dialogId = DialogObject.getPeerDialogId(dialog.peer);
                if (dialogId == 0) {
                    continue;
                }
                if (!filter.isEmpty()) {
                    String title = SinBroadcast.resolveEntry(account, dialogId).title;
                    if (title == null || !title.toLowerCase(Locale.ROOT).contains(filter)) {
                        continue;
                    }
                }
                matches.add(new Row(false, account, dialogId));
            }
            if (matches.isEmpty()) {
                continue;
            }
            rows.add(new Row(true, account, 0));
            rows.addAll(matches);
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
    public View createView(Context context) {
        View view = super.createView(context);
        ActionBarMenu menu = actionBar.createMenu();
        menu.addItem(1, R.drawable.ic_ab_search_solar);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                } else if (id == 1) {
                    showSearchDialog();
                }
            }
        });
        return view;
    }

    private void showSearchDialog() {
        Context context = getParentActivity();
        if (context == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context, resourcesProvider);
        builder.setTitle(getString(R.string.Search));
        EditTextBoldCursor editText = EditTextFactory.createAndSetupEditText(
                context, resourcesProvider, query, "", EditorInfo.IME_ACTION_SEARCH, true);
        FrameLayout container = new FrameLayout(context);
        container.addView(editText, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.LEFT, 24, 4, 24, 0));
        builder.setView(container);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        builder.setPositiveButton(getString(R.string.OK), (dialog, which) -> {
            query = editText.getText().toString().trim();
            updateRows();
            if (listAdapter != null) {
                listAdapter.notifyDataSetChanged();
            }
        });
        showDialog(builder.create());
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
