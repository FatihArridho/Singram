package top.nkbe.singram.broadcast;

/**
 * Pure helpers of the Sin Broadcast feature: prefix matching, message
 * templates and FLOOD_WAIT parsing. Kept free of Android dependencies so they
 * can be covered by unit tests.
 */
public final class BroadcastLogic {

    private BroadcastLogic() {
    }

    /** Returns the first prefix that the text starts with, or null. */
    public static String matchPrefix(String text, String... prefixes) {
        if (text == null || prefixes == null) {
            return null;
        }
        String trimmed = text.trim();
        for (String prefix : prefixes) {
            if (prefix == null) {
                continue;
            }
            String p = prefix.trim();
            if (!p.isEmpty() && trimmed.startsWith(p)) {
                return p;
            }
        }
        return null;
    }

    /** Text after the prefix, trimmed; empty string when nothing is left. */
    public static String payloadAfterPrefix(String text, String prefix) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (prefix == null || prefix.isEmpty() || !trimmed.startsWith(prefix)) {
            return trimmed;
        }
        return trimmed.substring(prefix.length()).trim();
    }

    /**
     * Replaces the template placeholders of a broadcast message.
     * Supported: {nama}/{name}/{judul}, {username}, {akun}/{account}.
     */
    public static String applyTemplate(String text, String name, String username, int account) {
        if (text == null) {
            return null;
        }
        String safeName = name == null ? "" : name;
        String safeUsername = username == null ? "" : username;
        return text
                .replace("{nama}", safeName)
                .replace("{name}", safeName)
                .replace("{judul}", safeName)
                .replace("{username}", safeUsername)
                .replace("{akun}", String.valueOf(account + 1))
                .replace("{account}", String.valueOf(account + 1));
    }

    /** Seconds from a FLOOD_WAIT_X error, or 0 when it is not one. */
    public static int parseFloodWaitSeconds(String errorText) {
        if (errorText == null
                || (!errorText.startsWith("FLOOD_WAIT") && !errorText.startsWith("FLOOD_PREMIUM_WAIT"))) {
            return 0;
        }
        try {
            return Integer.parseInt(errorText.substring(errorText.lastIndexOf('_') + 1));
        } catch (Exception e) {
            return 0;
        }
    }

    /** Clamps the number of chats that may be reached by one broadcast. */
    public static boolean exceedsLimit(int count, int limit) {
        return limit > 0 && count > limit;
    }
}
