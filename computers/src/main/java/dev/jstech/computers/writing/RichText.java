/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.UnaryOperator;

/**
 * How the letters of a page are written, kept beside the page's text rather than in it: stretches of letters of one
 * style, in order, and the side each line keeps to. It never changes; what is done to a page gives another one.
 *
 * @param runs   the stretches, no two beside each other alike, as long together as the text
 * @param aligns a side for each line of the text
 */
public record RichText(List<Run> runs, List<TextAlign> aligns) {

    public RichText {
        runs = joined(runs);
        aligns = aligns.isEmpty() ? List.of(TextAlign.LEFT) : List.copyOf(aligns);
    }

    /** A stretch of letters of one style. */
    public record Run(int length, TextStyle style) {
    }

    /** A text with every letter in one style. */
    public static RichText of(final String text, final TextStyle style) {
        return new RichText(List.of(new Run(text.length(), style)),
                Collections.nCopies(breaks(text, 0, text.length()) + 1, TextAlign.LEFT));
    }

    /** Whether nothing on the page is but as plain text is, so nothing is lost when it is saved as one. */
    public boolean plain() {
        return this.runs.stream().allMatch(run -> run.style().plain())
                && this.aligns.stream().allMatch(side -> side == TextAlign.LEFT);
    }

    /** The style of the letter at {@code at}, or of the last one past the end. */
    public TextStyle styleAt(final int at) {
        int from = 0;
        TextStyle last = TextStyle.PLAIN;
        for (final Run run : this.runs) {
            last = run.style();
            from += run.length();
            if (at < from) {
                return last;
            }
        }
        return last;
    }

    public TextAlign alignOf(final int line) {
        return line < 0 || line >= this.aligns.size() ? TextAlign.LEFT : this.aligns.get(line);
    }

    /** The stretches between two points of the text, cut to them. */
    public List<Run> between(final int from, final int to) {
        final List<Run> out = new ArrayList<>();
        int at = 0;
        for (final Run run : this.runs) {
            final int begins = Math.max(from, at);
            final int ends = Math.min(to, at + run.length());
            if (begins < ends) {
                out.add(new Run(ends - begins, run.style()));
            }
            at += run.length();
        }
        return out;
    }

    /** The same page with something changed about the letters between two points. */
    public RichText styled(final int from, final int to, final UnaryOperator<TextStyle> change) {
        final List<Run> out = new ArrayList<>(this.between(0, from));
        for (final Run run : this.between(from, to)) {
            out.add(new Run(run.length(), change.apply(run.style())));
        }
        out.addAll(this.between(to, Integer.MAX_VALUE));
        return new RichText(out, this.aligns);
    }

    /** The same page with its lines from one to another, both counted, kept to a side. */
    public RichText aligned(final int fromLine, final int toLine, final TextAlign side) {
        final List<TextAlign> out = new ArrayList<>(this.aligns);
        for (int i = Math.max(0, fromLine); i <= toLine && i < out.size(); i++) {
            out.set(i, side);
        }
        return new RichText(this.runs, out);
    }

    /**
     * The page after its text went from {@code before} to {@code after}: what came in is written in {@code typing},
     * and everything on either side of it is as it was.
     */
    public RichText following(final String before, final String after, final TextStyle typing) {
        final int least = Math.min(before.length(), after.length());
        int head = 0;
        while (head < least && before.charAt(head) == after.charAt(head)) {
            head++;
        }
        int tail = 0;
        while (tail < least - head
                && before.charAt(before.length() - 1 - tail) == after.charAt(after.length() - 1 - tail)) {
            tail++;
        }
        final List<Run> out = new ArrayList<>(this.between(0, head));
        final int came = after.length() - head - tail;
        if (came > 0) {
            out.add(new Run(came, typing));
        }
        out.addAll(this.between(before.length() - tail, Integer.MAX_VALUE));
        final int line = breaks(before, 0, head);
        final int gone = breaks(before, head, before.length() - tail);
        final int more = breaks(after, head, after.length() - tail);
        final List<TextAlign> sides = new ArrayList<>(this.aligns);
        final TextAlign side = this.alignOf(line);
        for (int i = 0; i < gone && line + 1 < sides.size(); i++) {
            sides.remove(line + 1);
        }
        sides.addAll(Math.min(line + 1, sides.size()), Collections.nCopies(more, side));
        return new RichText(out, sides);
    }

    private static List<Run> joined(final List<Run> runs) {
        final List<Run> out = new ArrayList<>();
        for (final Run run : runs) {
            if (run.length() <= 0) {
                continue;
            }
            final Run last = out.isEmpty() ? null : out.getLast();
            if (last != null && last.style().equals(run.style())) {
                out.set(out.size() - 1, new Run(last.length() + run.length(), run.style()));
            } else {
                out.add(run);
            }
        }
        return List.copyOf(out);
    }

    private static int breaks(final String text, final int from, final int to) {
        int count = 0;
        for (int i = from; i < to; i++) {
            if (text.charAt(i) == '\n') {
                count++;
            }
        }
        return count;
    }
}
