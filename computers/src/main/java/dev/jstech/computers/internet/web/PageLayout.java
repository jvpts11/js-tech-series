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
 * Lays a {@link WebPage} out at a browser's width (computers/docs/design/internet.md): its blocks one under the other,
 * the text of each flowed into lines and wrapped at the width, a list's items indented under their marks, a table's
 * cells side by side, text kept as written left as it is. The browser draws the pieces where they land; a click finds
 * the link or the field under it here.
 *
 * <p>Pure: the sizes come from the browser's {@link IPageMetrics}.
 */
public final class PageLayout {

    private final IPageMetrics metrics;
    private final List<Piece> pieces = new ArrayList<>();

    /** How far each level of a list is indented. */
    public static final int INDENT = 18;
    /** The room inside a table's cell, round its text. */
    public static final int CELL_PAD = 3;

    private PageLayout(final IPageMetrics metrics) {
        this.metrics = metrics;
    }

    /** The page laid out at {@code width}, its pieces and how tall it came out. */
    public static Laid lay(final WebPage page, final int width, final IPageMetrics metrics) {
        final int wide = Math.max(16, width);
        if (page.look() != null) {
            return BoxLayout.lay(page.look(), wide, metrics);
        }
        final PageLayout layout = new PageLayout(metrics);
        int y = 0;
        for (final WebBlock block : page.blocks()) {
            y = layout.block(block, 0, wide, y);
        }
        return new Laid(List.copyOf(layout.pieces), y, Style.Ground.NONE);
    }

    /** What a role a piece plays, which says how the browser draws it. */
    public enum Role {
        /** Words in their span's style. */
        TEXT,
        /** A list item's mark: its number, or a bullet when its text is empty. */
        MARKER,
        /** A line across the page. */
        RULE,
        /** A form's field. */
        FIELD,
        /** A picture. */
        PICTURE,
        /** A line of text kept as written. */
        PRE,
        /** A table cell's frame, filled when its text is {@code header}. */
        CELL,
        /** The ground and the edges of a box of a page with a look. */
        BOX
    }

    /**
     * Something drawn on the laid-out page.
     *
     * @param heading the heading's level the text is drawn at, 0 for body text
     * @param look    the look the page gives it, null for one the browser gives its own
     */
    public record Piece(int x, int y, int width, int height, Role role, String text, @Nullable WebInline inline,
                        int heading, @Nullable Style look) {

        /** One drawn as the browser draws any. */
        public Piece(final int x, final int y, final int width, final int height, final Role role, final String text,
                     @Nullable final WebInline inline, final int heading) {
            this(x, y, width, height, role, text, inline, heading, null);
        }

        /** Whether the point is on this piece. */
        public boolean contains(final int px, final int py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }

        /** The same moved by that much. */
        Piece moved(final int dx, final int dy) {
            return dx == 0 && dy == 0 ? this : new Piece(x + dx, y + dy, width, height, role, text, inline, heading,
                    look);
        }

        /** The same that tall. */
        Piece tall(final int other) {
            return new Piece(x, y, width, other, role, text, inline, heading, look);
        }
    }

    /**
     * The laid-out page: its pieces in the order they are drawn, and its height.
     *
     * @param ground what the whole of the page's view is painted with, {@link Style.Ground#NONE} for the browser's own
     */
    public record Laid(List<Piece> pieces, int height, Style.Ground ground) {

        /** The link's words, box or picture, or the field, under the point; null when the point is on none. */
        @Nullable
        public Piece at(final int px, final int py) {
            for (int i = pieces.size() - 1; i >= 0; i--) {
                final Piece piece = pieces.get(i);
                final boolean link = piece.inline() != null && !piece.inline().href().isEmpty();
                if ((link || piece.role() == Role.FIELD) && piece.contains(px, py)) {
                    return piece;
                }
            }
            return null;
        }
    }

    private int block(final WebBlock block, final int x0, final int width, final int y) {
        return switch (block) {
            case WebBlock.Heading heading -> flow(heading.inlines(), x0, width, y, heading.level()) + gap();
            case WebBlock.Paragraph paragraph -> flow(paragraph.inlines(), x0, width, y, 0) + gap();
            case WebBlock.Item item -> item(item, x0, width, y);
            case WebBlock.Rule rule -> rule(x0, width, y);
            case WebBlock.Table table -> table(table, x0, width, y);
            case WebBlock.Preformatted kept -> preformatted(kept, x0, y);
        };
    }

    private int item(final WebBlock.Item item, final int x0, final int width, final int y) {
        final int indent = x0 + item.depth() * INDENT;
        final String mark = item.number() > 0 ? item.number() + "." : "";
        final int markWidth = mark.isEmpty() ? 4 : metrics.width(mark, plain(mark), 0);
        pieces.add(new Piece(indent - markWidth - 5, y, markWidth, metrics.lineHeight(0), Role.MARKER, mark, null, 0));
        return flow(item.inlines(), indent, width - (indent - x0), y, 0) + gap() / 2;
    }

    private int rule(final int x0, final int width, final int y) {
        final int at = y + gap() / 2;
        pieces.add(new Piece(x0, at, width, 2, Role.RULE, "", null, 0));
        return at + 2 + gap() / 2;
    }

    private int preformatted(final WebBlock.Preformatted kept, final int x0, final int y) {
        int at = y;
        final int line = metrics.lineHeight(0);
        for (final String text : kept.lines()) {
            final WebInline.Span style = new WebInline.Span(text, false, false, true, "");
            pieces.add(new Piece(x0, at, metrics.width(text, style, 0), line, Role.PRE, text, style, 0));
            at += line;
        }
        return at + gap();
    }

    private int table(final WebBlock.Table table, final int x0, final int width, final int y) {
        final int columns = Math.max(1, table.columns());
        final int column = Math.max(8, width / columns);
        int at = y;
        for (final WebBlock.Table.Row row : table.rows()) {
            final int start = pieces.size();
            int tallest = metrics.lineHeight(0) + 2 * CELL_PAD;
            for (int c = 0; c < row.cells().size(); c++) {
                final List<WebInline> cell = row.header() ? bolded(row.cells().get(c)) : row.cells().get(c);
                final int bottom = flow(cell, x0 + c * column + CELL_PAD, column - 2 * CELL_PAD, at + CELL_PAD, 0);
                tallest = Math.max(tallest, bottom - at + CELL_PAD);
            }
            // Only the cells a row has are framed: one wide row over many short ones would frame every gap of them all.
            final List<Piece> frames = new ArrayList<>();
            for (int c = 0; c < row.cells().size(); c++) {
                frames.add(new Piece(x0 + c * column, at, column, tallest, Role.CELL, row.header() ? "header" : "",
                        null, 0));
            }
            // the frames go under the cells' words, drawn first
            pieces.addAll(start, frames);
            at += tallest;
        }
        return at + gap();
    }

    /* The runs flowed from x0 across the width, wrapping; the y under the last line. */
    private int flow(final List<WebInline> inlines, final int x0, final int width, final int y, final int heading) {
        final Flow flow = new Flow(x0, width, y, heading);
        for (final WebInline inline : inlines) {
            switch (inline) {
                case WebInline.Span span -> flow.text(span);
                case WebInline.Field field -> {
                    if (field.kind() != WebInline.Field.Kind.HIDDEN) {
                        flow.box(field, metrics.fieldWidth(field), metrics.fieldHeight(field), Role.FIELD);
                    }
                }
                case WebInline.Picture picture -> {
                    final IPageMetrics.Size own = metrics.picture(picture.src());
                    flow.box(picture, picture.width() > 0 ? picture.width() : own.width(),
                            picture.height() > 0 ? picture.height() : own.height(), Role.PICTURE);
                }
            }
        }
        return flow.end();
    }

    private int gap() {
        return metrics.lineHeight(0) / 2;
    }

    private static WebInline.Span plain(final String text) {
        return new WebInline.Span(text, false, false, false, "");
    }

    private static List<WebInline> bolded(final List<WebInline> cell) {
        final List<WebInline> out = new ArrayList<>(cell.size());
        for (final WebInline inline : cell) {
            out.add(inline instanceof WebInline.Span span
                    ? new WebInline.Span(span.text(), true, span.italic(), span.code(), span.href()) : inline);
        }
        return out;
    }

    /* One block's lines being filled: words and boxes placed left to right, each line set when it is full. */
    private final class Flow {

        private final int left;
        private final int right;
        private final int heading;
        private final List<Piece> line = new ArrayList<>();
        private final StringBuilder run = new StringBuilder();
        private int lineY;
        private int x;
        private int runX;
        private WebInline.Span runStyle;

        private Flow(final int left, final int width, final int y, final int heading) {
            this.left = left;
            this.right = left + Math.max(8, width);
            this.heading = heading;
            this.lineY = y;
            this.x = left;
        }

        private void text(final WebInline.Span span) {
            for (final String word : words(span.text())) {
                place(span, word);
            }
        }

        /* A word with the space after it: on this line if it fits, else on the next; cut when no line holds it. */
        private void place(final WebInline.Span span, final String word) {
            final String bare = word.stripTrailing();
            final int bareWidth = metrics.width(bare, span, heading);
            if (x > left && x + bareWidth > right) {
                newLine();
            }
            if (x == left && bareWidth > right - left) {
                cut(span, word);
                return;
            }
            if (runStyle != span) {
                endRun();
                runStyle = span;
                runX = x;
            }
            run.append(word);
            x += metrics.width(word, span, heading);
        }

        /* A word wider than the whole line, broken where the line ends, as a long address is. */
        private void cut(final WebInline.Span span, final String word) {
            int from = 0;
            while (from < word.length()) {
                int to = from + 1;
                while (to < word.length()
                        && metrics.width(word.substring(from, to + 1), span, heading) <= right - left) {
                    to++;
                }
                if (x > left) {
                    newLine();
                }
                endRun();
                runStyle = span;
                runX = x;
                run.append(word, from, to);
                x += metrics.width(word.substring(from, to), span, heading);
                from = to;
            }
        }

        private void box(final WebInline inline, final int width, final int height, final Role role) {
            endRun();
            if (x > left && x + width > right) {
                newLine();
            }
            line.add(new Piece(x, 0, Math.min(width, right - left), height, role, "", inline, heading));
            x += Math.min(width, right - left) + 4;
        }

        private void endRun() {
            if (!run.isEmpty() && runStyle != null) {
                final String text = run.toString();
                line.add(new Piece(runX, 0, metrics.width(text.stripTrailing(), runStyle, heading),
                        metrics.lineHeight(heading), Role.TEXT, text, runStyle, heading));
            }
            run.setLength(0);
            runStyle = null;
        }

        /* Sets the line: its height the tallest of what is on it, everything standing on its foot. */
        private void newLine() {
            endRun();
            int height = metrics.lineHeight(heading);
            for (final Piece piece : line) {
                height = Math.max(height, piece.height());
            }
            for (final Piece piece : line) {
                pieces.add(new Piece(piece.x(), lineY + height - piece.height(), piece.width(), piece.height(),
                        piece.role(), piece.text(), piece.inline(), piece.heading()));
            }
            line.clear();
            lineY += height;
            x = left;
        }

        private int end() {
            endRun();
            if (!line.isEmpty()) {
                newLine();
            }
            return lineY;
        }

        /* The words of a run, each with the space that follows it. */
        private static List<String> words(final String text) {
            final List<String> out = new ArrayList<>();
            int start = 0;
            for (int i = 0; i < text.length(); i++) {
                if (text.charAt(i) == ' ') {
                    out.add(text.substring(start, i + 1));
                    start = i + 1;
                }
            }
            if (start < text.length()) {
                out.add(text.substring(start));
            }
            return out;
        }
    }
}
