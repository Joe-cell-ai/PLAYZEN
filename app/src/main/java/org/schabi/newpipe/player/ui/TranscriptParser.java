package org.schabi.newpipe.player.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class TranscriptCue {
    final long startMs;
    final long endMs;
    final String text;

    TranscriptCue(final long startMs, final long endMs, final String text) {
        this.startMs = startMs;
        this.endMs = endMs;
        this.text = text;
    }
}

final class TranscriptParser {
    private static final Pattern TIMESTAMP = Pattern.compile(
            "(?m)^(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[,.](\\d{3})\\s*-->\\s*"
                    + "(?:(\\d{1,2}):)?(\\d{2}):(\\d{2})[,.](\\d{3}).*$");

    private TranscriptParser() { }

    static List<TranscriptCue> parse(final String source) {
        final List<TranscriptCue> cues = new ArrayList<>();
        if (source == null || source.trim().isEmpty()) {
            return cues;
        }

        final String normalized = source.replace("\r", "");
        final String[] blocks = normalized.split("\\n\\s*\\n");
        for (final String block : blocks) {
            final String[] lines = block.split("\\n");
            int timestampLine = -1;
            Matcher matcher = null;
            for (int i = 0; i < lines.length; i++) {
                final Matcher candidate = TIMESTAMP.matcher(lines[i].trim());
                if (candidate.matches()) {
                    timestampLine = i;
                    matcher = candidate;
                    break;
                }
            }
            if (timestampLine < 0 || matcher == null) {
                continue;
            }

            final long start = timestamp(matcher.group(1), matcher.group(2),
                    matcher.group(3), matcher.group(4));
            final long end = timestamp(matcher.group(5), matcher.group(6),
                    matcher.group(7), matcher.group(8));
            if (end <= start) {
                continue;
            }

            final StringBuilder text = new StringBuilder();
            for (int i = timestampLine + 1; i < lines.length; i++) {
                final String line = lines[i].replaceAll("<[^>]*>", "")
                        .replace("&amp;", "&").replace("&lt;", "<")
                        .replace("&gt;", ">").replace("&nbsp;", " ").trim();
                if (!line.isEmpty()) {
                    if (text.length() > 0) {
                        text.append(' ');
                    }
                    text.append(line);
                }
            }
            if (text.length() > 0) {
                cues.add(new TranscriptCue(start, end, text.toString()));
            }
        }
        return cues;
    }

    private static long timestamp(final String hours, final String minutes,
                                  final String seconds, final String millis) {
        final long h = hours == null ? 0 : Long.parseLong(hours);
        return (((h * 60 + Long.parseLong(minutes)) * 60)
                + Long.parseLong(seconds)) * 1000 + Long.parseLong(millis);
    }
}
