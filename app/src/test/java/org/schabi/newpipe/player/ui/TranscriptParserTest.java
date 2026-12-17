package org.schabi.newpipe.player.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class TranscriptParserTest {
    @Test
    public void parsesWebVttWithAndWithoutHourComponent() {
        final String input = "WEBVTT\n\n"
                + "00:00:01.200 --> 00:00:02.500\nHello &amp; welcome\n\n"
                + "00:01:02.000 --> 00:01:04.000\nSecond cue\n\n"
                + "01:02:03.000 --> 01:02:05.000\nThird cue";
        final List<TranscriptCue> cues = TranscriptParser.parse(input);

        assertEquals(3, cues.size());
        assertEquals(1_200L, cues.get(0).startMs);
        assertEquals(2_500L, cues.get(0).endMs);
        assertEquals("Hello & welcome", cues.get(0).text);
        assertEquals(62_000L, cues.get(1).startMs);
        assertEquals(3_723_000L, cues.get(2).startMs);
    }

    @Test
    public void parsesSrtAndRemovesMarkup() {
        final String input = "1\r\n00:00:03,000 --> 00:00:05,000\r\n"
                + "<i>Important</i> subtitle\r\n";
        final List<TranscriptCue> cues = TranscriptParser.parse(input);

        assertEquals(1, cues.size());
        assertEquals(3_000L, cues.get(0).startMs);
        assertEquals("Important subtitle", cues.get(0).text);
    }

    @Test
    public void ignoresInvalidAndEmptyCues() {
        final String input = "not a subtitle\n\n00:00:05.000 --> 00:00:02.000\n"
                + "invalid order\n\n00:00:06.000 --> 00:00:07.000\n   ";
        assertTrue(TranscriptParser.parse(input).isEmpty());
        assertTrue(TranscriptParser.parse(null).isEmpty());
    }
}
