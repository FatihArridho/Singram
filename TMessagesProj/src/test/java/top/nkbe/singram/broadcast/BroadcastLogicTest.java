package top.nkbe.singram.broadcast;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BroadcastLogicTest {

    @Test
    public void matchesAnyConfiguredPrefix() {
        assertEquals("xaddbl", BroadcastLogic.matchPrefix("xaddbl hello", "xrmbl", "xaddbl"));
        assertEquals("xrmbl", BroadcastLogic.matchPrefix("  xrmbl", "xrmbl"));
        assertNull(BroadcastLogic.matchPrefix("hello", "xrmbl", "xaddbl"));
        assertNull(BroadcastLogic.matchPrefix(null, "xaddbl"));
    }

    @Test
    public void emptyPrefixNeverMatches() {
        assertNull(BroadcastLogic.matchPrefix("anything", "", "   "));
    }

    @Test
    public void payloadIsTheTextAfterThePrefix() {
        assertEquals("hello world", BroadcastLogic.payloadAfterPrefix("xbc hello world", "xbc"));
        assertEquals("", BroadcastLogic.payloadAfterPrefix("xbc", "xbc"));
        assertEquals("  keep", BroadcastLogic.payloadAfterPrefix("  keep", "xbc"));
    }

    @Test
    public void templateReplacesKnownPlaceholders() {
        String text = "Hai {nama} (@{username}) dari akun {akun}";
        assertEquals("Hai Budi (@budi) dari akun 3",
                BroadcastLogic.applyTemplate(text, "Budi", "budi", 2));
    }

    @Test
    public void templateWithoutValuesKeepsTheText() {
        assertEquals("Hai ", BroadcastLogic.applyTemplate("Hai {nama}", null, null, 0));
        assertNull(BroadcastLogic.applyTemplate(null, "a", "b", 0));
    }

    @Test
    public void floodWaitIsParsed() {
        assertEquals(42, BroadcastLogic.parseFloodWaitSeconds("FLOOD_WAIT_42"));
        assertEquals(7, BroadcastLogic.parseFloodWaitSeconds("FLOOD_PREMIUM_WAIT_7"));
        assertEquals(0, BroadcastLogic.parseFloodWaitSeconds("PHONE_NUMBER_INVALID"));
        assertEquals(0, BroadcastLogic.parseFloodWaitSeconds("FLOOD_WAIT"));
        assertEquals(0, BroadcastLogic.parseFloodWaitSeconds(null));
    }

    @Test
    public void limitIsRespected() {
        assertTrue(BroadcastLogic.exceedsLimit(301, 300));
        assertFalse(BroadcastLogic.exceedsLimit(300, 300));
        assertFalse(BroadcastLogic.exceedsLimit(1000, 0));
    }

    @Test
    public void entriesCompareByAccountAndChat() {
        BroadcastEntry entry = new BroadcastEntry(-1001234L, 1, "Group", BroadcastEntry.TYPE_GROUP);
        assertTrue(entry.sameChat(1, -1001234L));
        assertFalse(entry.sameChat(2, -1001234L));
        assertFalse(entry.sameChat(1, 555L));
        assertEquals("1:-1001234", entry.key());
    }
}
