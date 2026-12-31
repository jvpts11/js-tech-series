/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.computers.internet.web.css.Style;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Lines of a page with a look being filled (computers/docs/design/internet.md): words, fields, pictures and small boxes
 * placed left to right, each line set when it is full or when the page ends it, standing where the text's alignment
 * says and each thing on it where its own style does.
 *
 * <p>One use a run of lines.
 */
final class LineFlow {

    private final IPageMetrics metrics;
    private final List<PageLayout.Piece> out;
    private final Style.Words words;
    private final int left;
    private final int right;
    private final List<Placed> line = new ArrayList<>();
    private final StringBuilder run = new StringBuilder();
    @Nullable
    private WebBox.Leaf runOf;
    private int runX;
    private int x;
    private int y;
    /* Whether the last thing of the line is white space, or nothing yet: more of it is none. */
    private boolean spaced = true;

    /* The space that is never collapsed nor broken at, drawn as any other once the line is set. */
    private static final char HARD_SPACE = '\u00a0';

    LineFlow(final IPageMetrics metrics, final List<PageLayout.Piece> out, final Style.Words words, final int left,
             final int width, final int y) {
        this.metrics = metrics;
        this.out = out;
        this.words = words;
        this.left = left;
        this.right = left + Math.max(8, width);
        this.x = left;
        this.y = y;
    }

    /** Words, wrapped where a line ends unless their style keeps them on one, or keeps their lines as written. */
    void words(final WebBox.Leaf leaf, final WebInline.Span span) {
        final Style.Words style = leaf.style().words();
        if (style.kept()) {
            final String[] lines = span.text().replace("\r", "").split("\n", -1);
            for (int i = 0; i < lines.length; i++) {
                if (i > 0) {
                    end(leaf.style());
                }
                put(leaf, lines[i]);
            }
            return;
        }
        final String text = flowing(span.text());
        int from = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == ' ') {
                word(leaf, text.substring(from, i + 1), style.nowrap());
                from = i + 1;
            }
        }
        if (from < text.length()) {
            word(leaf, text.substring(from), style.nowrap());
        }
    }

    /** Something with a size of its own, its pieces laid from the corner of it. */
    void box(final Style style, final int width, final int height, final List<PageLayout.Piece> pieces) {
        endRun();
        final Style.Sides margin = style.box().margin();
        final int wide = width + margin.across();
        if (x > left && x + wide > right && !words.nowrap()) {
            set(0);
        }
        line.add(new Placed(x + margin.left(), width, height + margin.down(), margin.top(), pieces,
                style.flow().vertical()));
        x += wide;
        spaced = false;
    }

    /** The end of a line the page says itself, which on an empty one leaves a line of that style. */
    void end(final Style style) {
        set(line(style.words()));
    }

    /** Sets what is left; the y under the last line. */
    int done() {
        endRun();
        if (!line.isEmpty()) {
            set(0);
        }
        return y;
    }

    /* The text as it flows on from what stands before it: each run of white space one space, none where one is. */
    private String flowing(final String text) {
        final StringBuilder flowed = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            final boolean space = c != HARD_SPACE && Character.isWhitespace(c);
            if (!space) {
                flowed.append(c);
            } else if (!spaced) {
                flowed.append(' ');
            }
            spaced = space;
        }
        return flowed.toString();
    }

    private void word(final WebBox.Leaf leaf, final String word, final boolean whole) {
        final String bare = word.stripTrailing();
        final int wide = wide(leaf, bare);
        // Measured with what is written before it, as it is drawn: a part of a pixel a word would break a line early.
        final int end = runOf == leaf ? runX + wide(leaf, run + bare) : x + wide;
        if (x > left && end > right && !whole) {
            set(0);
            if (word.isBlank()) {
                return;
            }
        }
        if (wide > right - left && !whole) {
            broken(leaf, word);
        } else {
            put(leaf, word);
        }
    }

    /* A word wider than the whole line, broken where the line ends, as a long address is. */
    private void broken(final WebBox.Leaf leaf, final String word) {
        int from = 0;
        while (from < word.length()) {
            int to = from + 1;
            while (to < word.length() && wide(leaf, word.substring(from, to + 1).stripTrailing()) <= right - left) {
                to++;
            }
            if (x > left) {
                set(0);
            }
            put(leaf, word.substring(from, to));
            from = to;
        }
    }

    private void put(final WebBox.Leaf leaf, final String text) {
        if (text.isEmpty()) {
            return;
        }
        if (runOf != leaf) {
            endRun();
            runOf = leaf;
            runX = x;
        }
        run.append(text);
        // Measured from where the run began, so the letters' own room is never counted a word at a time.
        x = runX + wide(leaf, run.toString());
        spaced = Character.isWhitespace(text.charAt(text.length() - 1));
    }

    private void endRun() {
        if (runOf != null && !run.isEmpty()) {
            final WebInline.Span span = (WebInline.Span) runOf.inline();
            final Style style = runOf.style();
            final String text = run.toString().replace(HARD_SPACE, ' ');
            final int tall = metrics.lineAt(style.words().size());
            final int room = line(style.words());
            line.add(new Placed(runX, wide(runOf, run.toString().stripTrailing()), room, (room - tall) / 2,
                    List.of(new PageLayout.Piece(0, 0, wide(runOf, run.toString().stripTrailing()), tall,
                            PageLayout.Role.TEXT, text, span, 0, style)), Style.Along.END));
        }
        run.setLength(0);
        runOf = null;
    }

    /* Sets the line, at least {@code least} tall: everything on it where its style has it, the whole aligned. */
    private void set(final int least) {
        endRun();
        int tall = least;
        int end = left;
        for (final Placed one : line) {
            tall = Math.max(tall, one.height());
            end = Math.max(end, one.x() + one.width());
        }
        final int free = Math.max(0, right - end);
        final int moved = switch (words.align()) {
            case LEFT -> 0;
            case CENTER -> free / 2;
            case RIGHT -> free;
        };
        for (final Placed one : line) {
            final int room = tall - one.height();
            final int down = switch (one.vertical()) {
                case START -> 0;
                case CENTER -> room / 2;
                case END, BETWEEN, STRETCH -> room;
            };
            for (final PageLayout.Piece piece : one.pieces()) {
                out.add(piece.moved(one.x() + moved, y + down + one.top()));
            }
        }
        line.clear();
        y += tall;
        x = left;
        spaced = true;
    }

    private int line(final Style.Words style) {
        final int usual = metrics.lineAt(style.size());
        return style.line() <= 0.0f ? usual : Math.max(1, Math.round(usual * style.line()));
    }

    private int wide(final WebBox.Leaf leaf, final String text) {
        return metrics.widthAt(text.replace(HARD_SPACE, ' '), (WebInline.Span) leaf.inline(),
                leaf.style().words().size());
    }

    /**
     * Something on the line.
     *
     * @param x        where it starts
     * @param top      the room over it, which its height counts
     * @param pieces   its pieces, from the corner of it
     * @param vertical where it stands in a line taller than it
     */
    private record Placed(int x, int width, int height, int top, List<PageLayout.Piece> pieces, Style.Along vertical) {
    }
}
