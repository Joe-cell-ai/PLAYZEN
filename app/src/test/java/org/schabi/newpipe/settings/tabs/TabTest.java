package org.schabi.newpipe.settings.tabs;

import android.content.Context;

import org.junit.Test;
import org.schabi.newpipe.R;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class TabTest {
    @Test
    public void checkIdDuplication() {
        final Set<Integer> usedIds = new HashSet<>();

        for (final Tab.Type type : Tab.Type.values()) {
            final boolean added = usedIds.add(type.getTabId());
            assertTrue("Id was already used: " + type.getTabId(), added);
        }
    }

    @Test
    public void blankTabUsesLocalizedBlankPageLabel() {
        final Context context = mock(Context.class);
        when(context.getString(R.string.blank_page_summary)).thenReturn("Blank page");

        assertEquals("Blank page", new Tab.BlankTab().getTabName(context));
    }

    @Test
    public void feedGroupTabUsesItsConfiguredName() {
        final Context context = mock(Context.class);
        when(context.getString(R.string.fragment_feed_title)).thenReturn("What's New");

        assertEquals("Music", new Tab.FeedGroupTab(7L, "Music", R.drawable.ic_asterisk)
                .getTabName(context));
    }

    @Test
    public void feedGroupTabFallsBackForMissingOrBlankName() {
        final Context context = mock(Context.class);
        when(context.getString(R.string.fragment_feed_title)).thenReturn("What's New");

        assertEquals("What's New", new Tab.FeedGroupTab(7L, null, R.drawable.ic_asterisk)
                .getTabName(context));
        assertEquals("What's New", new Tab.FeedGroupTab(7L, "", R.drawable.ic_asterisk)
                .getTabName(context));
        assertEquals("What's New", new Tab.FeedGroupTab(7L, "   ", R.drawable.ic_asterisk)
                .getTabName(context));
        assertEquals("What's New", new Tab.FeedGroupTab(7L, "<no-name>", R.drawable.ic_asterisk)
                .getTabName(context));
    }

    @Test
    public void feedGroupTabEqualityHandlesNullLegacyFields() {
        final Tab.FeedGroupTab first =
                new Tab.FeedGroupTab(null, null, R.drawable.ic_asterisk);
        final Tab.FeedGroupTab second =
                new Tab.FeedGroupTab(null, null, R.drawable.ic_asterisk);
        final Tab.FeedGroupTab different =
                new Tab.FeedGroupTab(7L, "Music", R.drawable.ic_asterisk);

        assertTrue(first.equals(second));
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(different));
    }
}
