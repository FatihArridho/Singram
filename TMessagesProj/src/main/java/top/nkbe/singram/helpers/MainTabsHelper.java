package top.nkbe.singram.helpers;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.view.Gravity;

import java.util.ArrayList;

import top.nkbe.singram.config.SinConfig;

public final class MainTabsHelper {
    public static final int MAIN_TABS_HEIGHT = 56;
    public static final int MAIN_TABS_MARGIN = 8;
    public static final int MAIN_TABS_MARGIN_COMPACT = 4;
    public static final int FILTER_TABS_HEIGHT = 36;
    public static final int TAB_WIDTH = 80;
    public static final int TAB_PADDING = 4;

    public static final int ALIGN_CENTER = 0;
    public static final int ALIGN_LEFT = 1;
    public static final int ALIGN_RIGHT = 2;

    public static final int INDEX_CHATS = 0;
    public static final int INDEX_NEWS = 1;
    public static final int INDEX_CONTACTS = 2;
    public static final int INDEX_SETTINGS = 3;
    public static final int INDEX_CALLS = 4;
    public static final int INDEX_PROFILE = 5;

    private MainTabsHelper() {
    }

    public static boolean isMainTabsShowTitles() {
        final SharedPreferences prefs = SinConfig.getPreferences();
        if (!prefs.contains("MainTabsShowTitles") && SinConfig.INSTANCE.getMainTabsHideTitles().Bool()) {
            return false;
        }
        return SinConfig.INSTANCE.getMainTabsShowTitles().Bool();
    }

    public static void setMainTabsShowTitles(boolean show) {
        SinConfig.INSTANCE.getMainTabsShowTitles().setConfigBool(show);
        SinConfig.INSTANCE.getMainTabsHideTitles().setConfigBool(!show);
    }

    public static boolean isMainTabsHideTitleStyle() {
        return !isMainTabsShowTitles();
    }

    public static int getMainTabsHeight() {
        return isMainTabsHideTitleStyle() ? FILTER_TABS_HEIGHT : MAIN_TABS_HEIGHT;
    }

    public static int getMainTabsMargin() {
        return isMainTabsHideTitleStyle() ? MAIN_TABS_MARGIN_COMPACT : MAIN_TABS_MARGIN;
    }

    public static int getMainTabsHeightWithMargins() {
        return getMainTabsHeight() + getMainTabsMargin() * 2;
    }

    public static boolean isNewsTabShown() {
        return SinConfig.INSTANCE.getMainTabsShowNews().Bool();
    }

    public static boolean isContactsTabShown() {
        final SharedPreferences prefs = SinConfig.getPreferences();
        if (!prefs.contains("MainTabsShowContacts") && SinConfig.INSTANCE.getMainTabsHideContacts().Bool()) {
            return false;
        }
        return SinConfig.INSTANCE.getMainTabsShowContacts().Bool();
    }

    public static void setContactsTabShown(boolean show) {
        SinConfig.INSTANCE.getMainTabsShowContacts().setConfigBool(show);
        SinConfig.INSTANCE.getMainTabsHideContacts().setConfigBool(!show);
    }

    public static boolean isContactsTabHidden() {
        return !isContactsTabShown();
    }

    public static boolean isCallsTabShown() {
        return SinConfig.INSTANCE.getMainTabsShowCalls().Bool();
    }

    public static boolean isSettingsTabShown() {
        return SinConfig.INSTANCE.getMainTabsShowSettings().Bool();
    }

    public static boolean isProfileTabShown() {
        return SinConfig.INSTANCE.getMainTabsShowProfile().Bool();
    }

    public static boolean isSearchButtonShown() {
        return SinConfig.INSTANCE.getMainTabsShowSearch().Bool();
    }

    public static boolean isSettingsOnNegativeOne() {
        return SinConfig.INSTANCE.getMainTabsSettingsOnNegativeOne().Bool();
    }

    public static boolean isHidePermissionWarning() {
        return SinConfig.INSTANCE.getMainTabsHidePermissionWarning().Bool();
    }

    public static boolean isLongPressChatsRecent() {
        return SinConfig.INSTANCE.getMainTabsLongPressChatsRecent().Bool();
    }

    public static int getButtonWidthPercent() {
        int val = SinConfig.INSTANCE.getMainTabsButtonWidth().Int();
        if (val < 0) return 0;
        if (val > 100) return 100;
        return val;
    }

    @SuppressLint("RtlHardcoded")
    public static int getAlignmentGravity() {
        return switch (SinConfig.INSTANCE.getMainTabsAlignment().Int()) {
            case ALIGN_LEFT -> Gravity.LEFT;
            case ALIGN_RIGHT -> Gravity.RIGHT;
            default -> Gravity.CENTER_HORIZONTAL;
        };
    }

    public static int[] buildPagerTabIndices() {
        if (SinConfig.INSTANCE.getHideBottomNavigationBar().Bool()) {
            return isSettingsOnNegativeOne()
                    ? new int[]{INDEX_SETTINGS, INDEX_CHATS}
                    : new int[]{INDEX_CHATS};
        }
        final ArrayList<Integer> list = new ArrayList<>(6);
        if (isNewsTabShown()) {
            list.add(INDEX_NEWS);
        }
        if (isSettingsOnNegativeOne()) {
            list.add(INDEX_SETTINGS);
        }
        list.add(INDEX_CHATS);
        if (isContactsTabShown()) {
            list.add(INDEX_CONTACTS);
        }
        if (isCallsTabShown()) {
            list.add(INDEX_CALLS);
        }
        if (isSettingsTabShown() && !isSettingsOnNegativeOne()) {
            list.add(INDEX_SETTINGS);
        }
        if (isProfileTabShown()) {
            list.add(INDEX_PROFILE);
        }
        final int[] result = new int[list.size()];
        for (int i = 0; i < list.size(); i++) {
            result[i] = list.get(i);
        }
        return result;
    }

    private static int findPosition(int tabIndex) {
        final int[] indices = buildPagerTabIndices();
        for (int i = 0; i < indices.length; i++) {
            if (indices[i] == tabIndex) {
                return i;
            }
        }
        return -1;
    }

    public static String getLayoutSignature() {
        return SinConfig.INSTANCE.getHideBottomNavigationBar().Bool() + "|"
                + isNewsTabShown() + "|"
                + isContactsTabShown() + "|"
                + isCallsTabShown() + "|"
                + isSettingsTabShown() + "|"
                + isProfileTabShown() + "|"
                + isSearchButtonShown() + "|"
                + isSettingsOnNegativeOne() + "|"
                + isMainTabsShowTitles() + "|"
                + getButtonWidthPercent() + "|"
                + SinConfig.INSTANCE.getMainTabsAlignment().Int() + "|"
                + SinConfig.INSTANCE.getMainTabsLiquidGlass().Bool();
    }

    public static void resetToDefaults() {
        SinConfig.INSTANCE.getMainTabsShowNews().setConfigBool(true);
        setContactsTabShown(true);
        SinConfig.INSTANCE.getMainTabsShowCalls().setConfigBool(false);
        SinConfig.INSTANCE.getMainTabsShowSettings().setConfigBool(true);
        SinConfig.INSTANCE.getMainTabsShowProfile().setConfigBool(true);
        SinConfig.INSTANCE.getMainTabsShowSearch().setConfigBool(false);
        setMainTabsShowTitles(true);
        SinConfig.INSTANCE.getMainTabsButtonWidth().setConfigInt(0);
        SinConfig.INSTANCE.getMainTabsAlignment().setConfigInt(ALIGN_CENTER);
        SinConfig.INSTANCE.getMainTabsHidePermissionWarning().setConfigBool(false);
        SinConfig.INSTANCE.getMainTabsLongPressChatsRecent().setConfigBool(true);
        SinConfig.INSTANCE.getMainTabsSettingsOnNegativeOne().setConfigBool(false);
        SinConfig.INSTANCE.getMainTabsLiquidGlass().setConfigBool(true);
        SinConfig.INSTANCE.getHideBottomNavigationBar().setConfigBool(false);
    }

    public static int getNewsPosition() {
        return findPosition(INDEX_NEWS);
    }

    public static int getChatsPosition() {
        int pos = findPosition(INDEX_CHATS);
        return Math.max(0, pos);
    }

    public static int getContactsPosition() {
        return findPosition(INDEX_CONTACTS);
    }

    public static int getCallsOrSettingsPosition() {
        int calls = findPosition(INDEX_CALLS);
        if (calls >= 0) return calls;
        return findPosition(INDEX_SETTINGS);
    }

    public static int getProfilePosition() {
        return findPosition(INDEX_PROFILE);
    }

    public static int getFragmentsCount() {
        return buildPagerTabIndices().length;
    }

    public static int getTabsViewWidth() {
        return TAB_WIDTH * getFragmentsCount() + (getMainTabsMargin() + TAB_PADDING) * 2;
    }
}
