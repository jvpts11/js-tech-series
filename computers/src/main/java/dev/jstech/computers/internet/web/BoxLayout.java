/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.computers.internet.web.css.Length;
import dev.jstech.computers.internet.web.css.Style;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * Sets out a page with a look of its own at a browser's width (computers/docs/design/internet.md): blocks one under the
 * other, rows of things side by side, grids, tables, and lines of words between them, each box as wide as its style
 * says and as tall as what it holds. What comes out are the same pieces any page is drawn from.
 *
 * <p>Pure, and every box is laid once: a box that grows to its neighbours' height only has its ground made taller, and
 * how wide things would like to be is asked once of each.
 */
final class BoxLayout {

    private final IPageMetrics metrics;
    private final List<PageLayout.Piece> out = new ArrayList<>();
    private final Map<WebBox, Wants> asked = new IdentityHashMap<>();

    /* The room a field's words have at its sides, and over and under them, when its style gives it none. */
    private static final int FIELD_SIDE = 6;
    private static final int FIELD_TOP = 2;
    /* The side of a picture that marks a list's items. */
    private static final int MARK = 9;
    private static final int ENOUGH = 1 << 20;

    private BoxLayout(final IPageMetrics metrics) {
        this.metrics = metrics;
    }

    /** The page {@code whole} set out in {@code width}. */
    static PageLayout.Laid lay(final WebBox.Holder whole, final int width, final IPageMetrics metrics) {
        final BoxLayout layout = new BoxLayout(metrics);
        final Style.Box box = whole.style().box();
        final int room = Math.max(8, width - box.margin().across());
        final int wide = widthOf(whole, room, room);
        final int x = box.margin().left() + pushed(box, room - wide);
        final int tall = layout.content(whole, x, box.margin().top(), wide);
        return new PageLayout.Laid(List.copyOf(layout.out), box.margin().down() + Math.max(tall, box.least().of(0, 0)),
                box.ground());
    }

    // boxes

    /*
     * Lays the box at (x, y), {@code width} wide from edge to edge, its own ground first; how tall it is. The first
     * piece it adds is its ground when it has one.
     */
    private int place(final WebBox.Holder box, final int x, final int y, final int width) {
        final Style.Box own = box.style().box();
        final int at = out.size();
        final boolean ground = grounded(box);
        if (ground) {
            out.add(null);
        }
        final int natural = content(box, x, y, width);
        final int tall = own.height().set() ? own.height().of(natural, natural)
                : Math.max(natural, own.least().of(natural, 0));
        if (ground) {
            out.set(at, new PageLayout.Piece(x, y, width, tall, PageLayout.Role.BOX, "", box.href().isEmpty() ? null
                    : new WebInline.Span("", false, false, false, box.href()), 0, box.style()));
        }
        return tall;
    }

    private static boolean grounded(final WebBox.Holder box) {
        return box.style().painted() || !box.href().isEmpty();
    }

    /* What the box holds, laid inside its border and its padding; how tall the box comes out for it. */
    private int content(final WebBox.Holder box, final int x, final int y, final int width) {
        final Style.Box own = box.style().box();
        final int left = x + own.border().left() + own.padding().left();
        final int top = y + own.border().top() + own.padding().top();
        final int room = Math.max(1, width - own.across());
        if (box.mark() != null) {
            mark(box, box.mark(), left, top);
        }
        final int bottom = switch (box.style().flow().display()) {
            case ROW -> row(box, left, top, room);
            case GRID -> grid(box, left, top, room);
            case TABLE -> table(box, left, top, room);
            default -> stack(box, left, top, room);
        };
        return bottom - top + own.down();
    }

    /* A list item's mark, at its left on its first line. */
    private void mark(final WebBox.Holder box, final WebInline mark, final int left, final int top) {
        final float size = box.style().words().size();
        final int line = metrics.lineAt(size);
        if (!(mark instanceof WebInline.Span span)) {
            out.add(new PageLayout.Piece(left - MARK - 3, top + (line - MARK) / 2, MARK, MARK, PageLayout.Role.PICTURE,
                    "", mark, 0));
            return;
        }
        final int wide = span.text().isEmpty() ? 4 : metrics.widthAt(span.text(), span, size);
        out.add(new PageLayout.Piece(left - wide - 5, top, wide, line, PageLayout.Role.MARKER, span.text(), null, 0,
                box.style()));
    }

    /* Blocks one under the other, what stands between them in lines of its own; the y under the last. */
    private int stack(final WebBox.Holder box, final int left, final int top, final int room) {
        int y = top;
        int under = 0;
        boolean first = true;
        final int gap = box.style().flow().gap();
        List<WebBox> line = new ArrayList<>();
        for (final WebBox one : box.inside()) {
            if (!(one instanceof WebBox.Holder block) || inLine(block)) {
                line.add(one);
                continue;
            }
            if (hasWords(line)) {
                y = lines(line, box.style().words(), left, y + under, room);
                under = 0;
                first = false;
            }
            line = new ArrayList<>();
            final Style.Box own = block.style().box();
            final int over = own.margin().top();
            // The margins of two that follow each other are one, the larger, unless one pulls the other back.
            y += first ? over : gap + (under >= 0 && over >= 0 ? Math.max(under, over) : under + over);
            final int free = room - own.margin().across();
            final int wide = widthOf(block, free, wantsOf(block).most());
            y += place(block, left + own.margin().left() + pushed(own, free - wide), y, wide);
            under = own.margin().bottom();
            first = false;
        }
        if (hasWords(line)) {
            return lines(line, box.style().words(), left, y + under, room);
        }
        return y + under;
    }

    /* Whether anything of a line is seen, white space between two blocks being nothing. */
    private static boolean hasWords(final List<WebBox> line) {
        for (final WebBox one : line) {
            if (!(one instanceof WebBox.Leaf leaf && leaf.inline() instanceof WebInline.Span span
                    && span.text().isBlank() && span.text().indexOf('\u00a0') < 0)) {
                return true;
            }
        }
        return false;
    }

    private static boolean inLine(final WebBox.Holder box) {
        return box.style().flow().display() == Style.Display.INLINE_BLOCK;
    }

    /* Words and what stands among them, in lines; the y under the last. */
    private int lines(final List<WebBox> line, final Style.Words words, final int left, final int y, final int room) {
        final LineFlow flow = new LineFlow(metrics, out, words, left, room, y);
        for (final WebBox one : line) {
            switch (one) {
                case WebBox.Break end -> flow.end(end.style());
                case WebBox.Holder small -> small(small, flow, room);
                case WebBox.Leaf leaf -> {
                    if (leaf.inline() instanceof WebInline.Span span) {
                        flow.words(leaf, span);
                    } else if (!hidden(leaf.inline())) {
                        final IPageMetrics.Size size = sizeOf(leaf, room);
                        flow.box(leaf.style(), size.width(), size.height(), List.of(new PageLayout.Piece(0, 0,
                                size.width(), size.height(), leaf.inline() instanceof WebInline.Field
                                ? PageLayout.Role.FIELD : PageLayout.Role.PICTURE, "", leaf.inline(), 0,
                                leaf.style())));
                    }
                }
            }
        }
        return flow.done();
    }

    /* A box that stands in a line as a word does: laid by itself, then put on the line. */
    private void small(final WebBox.Holder box, final LineFlow flow, final int room) {
        final int wide = widthOf(box, room - box.style().box().margin().across(), wantsOf(box).most());
        final int from = out.size();
        final int tall = place(box, 0, 0, wide);
        final List<PageLayout.Piece> own = new ArrayList<>(out.subList(from, out.size()));
        out.subList(from, out.size()).clear();
        flow.box(box.style(), wide, tall, own);
    }

    private static boolean hidden(final WebInline inline) {
        return inline instanceof WebInline.Field field && field.kind() == WebInline.Field.Kind.HIDDEN;
    }

    /* How big a field or a picture is: as its style says, else as its browser or the picture itself has it. */
    private IPageMetrics.Size sizeOf(final WebBox.Leaf leaf, final int room) {
        final Style.Box own = leaf.style().box();
        if (leaf.inline() instanceof WebInline.Picture picture) {
            final IPageMetrics.Size size = metrics.picture(picture.src());
            int wide = own.width().of(room, 0);
            int tall = own.height().of(room, 0);
            // One of the two said, the other keeps the picture's shape.
            if (wide <= 0 && tall <= 0) {
                wide = size.width();
                tall = size.height();
            } else if (wide <= 0) {
                wide = Math.max(1, Math.round(tall * size.width() / (float) size.height()));
            } else if (tall <= 0) {
                tall = Math.max(1, Math.round(wide * size.height() / (float) size.width()));
            }
            return new IPageMetrics.Size(wide + own.across(), tall + own.down());
        }
        final WebInline.Field field = (WebInline.Field) leaf.inline();
        final boolean button = field.kind() == WebInline.Field.Kind.SUBMIT;
        int wide = metrics.fieldWidth(field);
        int tall = metrics.fieldHeight(field);
        final float size = leaf.style().words().size();
        if (button) {
            final boolean bold = leaf.style().words().bold();
            wide = metrics.widthAt(field.value(), new WebInline.Span("", bold, false, false, ""), size)
                    + own.border().across() + (own.padding().across() > 0 ? own.padding().across() : 2 * FIELD_SIDE);
        }
        if (field.kind() != WebInline.Field.Kind.CHECKBOX && field.kind() != WebInline.Field.Kind.TEXTAREA
                && (size != 1.0f || own.padding().down() > 0)) {
            tall = metrics.lineAt(size) + own.border().down()
                    + (own.padding().down() > 0 ? own.padding().down() : 2 * FIELD_TOP - 1);
        }
        return new IPageMetrics.Size(Math.min(room, own.width().of(room, wide)), own.height().of(tall, tall));
    }

    /* How wide a box is where {@code room} is left for it: as its style says, else all of it, or as much as it likes
       for one that takes no more than it needs. */
    private static int widthOf(final WebBox.Holder box, final int room, final int likes) {
        final Style.Box own = box.style().box();
        final Style.Display display = box.style().flow().display();
        final boolean snug = display == Style.Display.TABLE || display == Style.Display.INLINE_BLOCK;
        final int wide = own.width().of(room, snug ? Math.min(room, likes) : room);
        return Math.max(1, Math.min(wide, own.most().of(room, ENOUGH)));
    }

    /* What of the {@code free} width goes to a box's left. */
    private static int pushed(final Style.Box box, final int free) {
        return free <= 0 || !box.autoLeft() ? 0 : box.autoRight() ? free / 2 : free;
    }

    // rows

    /* Things side by side, sharing the room by what each asks and how it grows; the y under them. */
    private int row(final WebBox.Holder box, final int left, final int top, final int room) {
        final Style.Flow flow = box.style().flow();
        final List<WebBox.Holder> items = items(box);
        final int[] bases = new int[items.size()];
        final int[] leasts = new int[items.size()];
        for (int i = 0; i < bases.length; i++) {
            final Style.Box own = items.get(i).style().box();
            final Wants wants = wantsOf(items.get(i));
            final boolean said = own.width().set() && own.width().value() > 0;
            leasts[i] = said ? 0 : wants.least();
            bases[i] = Math.min(own.width().of(room, wants.most()), own.most().of(room, ENOUGH));
        }
        int y = top;
        int from = 0;
        while (from < bases.length) {
            int to = from + 1;
            int used = bases[from] + items.get(from).style().box().margin().across();
            while (to < bases.length) {
                final int more = flow.gap() + bases[to] + items.get(to).style().box().margin().across();
                if (flow.wraps() && used + more > room) {
                    break;
                }
                used += more;
                to++;
            }
            y += (from > 0 ? flow.gap() : 0);
            y = line(box, items.subList(from, to), shared(items, bases, leasts, from, to, room - used), left, y, room);
            from = to;
        }
        return y;
    }

    /* The widths of the things from {@code from} to {@code to}, once {@code free} more or less room is shared out. */
    private static int[] shared(final List<WebBox.Holder> items, final int[] bases, final int[] leasts, final int from,
                                final int to, final int free) {
        final int[] out = Arrays.copyOfRange(bases, from, to);
        float grows = 0.0f;
        int gives = 0;
        for (int i = from; i < to; i++) {
            grows += items.get(i).style().flow().grow();
            gives += Math.max(0, bases[i] - leasts[i]);
        }
        if (free < 0 && gives > 0) {
            for (int i = from; i < to; i++) {
                final int give = Math.max(0, bases[i] - leasts[i]);
                out[i - from] -= (int) Math.min(give, (long) -free * give / gives);
            }
        } else if (free > 0 && grows > 0.0f) {
            grow(items, leasts, from, free, grows, out);
        }
        for (int i = 0; i < out.length; i++) {
            out[i] = Math.max(out[i], leasts[from + i]);
        }
        return out;
    }

    /* Shares {@code free} by how much each thing grows; one its share leaves too narrow for its words has its least. */
    private static void grow(final List<WebBox.Holder> items, final int[] leasts, final int from, final int free,
                             final float grows, final int[] out) {
        final boolean[] settled = new boolean[out.length];
        final int[] bases = out.clone();
        int left = free;
        float sharing = grows;
        boolean again = true;
        while (again && sharing > 0.0f) {
            again = false;
            for (int i = 0; i < out.length; i++) {
                final float grow = items.get(from + i).style().flow().grow();
                if (!settled[i] && grow > 0.0f && bases[i] + left * grow / sharing < leasts[from + i]) {
                    out[i] = leasts[from + i];
                    settled[i] = true;
                    left -= out[i] - bases[i];
                    sharing -= grow;
                    again = true;
                }
            }
        }
        float before = 0.0f;
        for (int i = 0; i < out.length; i++) {
            final float grow = items.get(from + i).style().flow().grow();
            if (!settled[i] && grow > 0.0f && left > 0) {
                // The edges are rounded, not the widths, so the last of them ends where the row does.
                final int start = Math.round(left * before / sharing);
                before += grow;
                out[i] = bases[i] + Math.round(left * before / sharing) - start;
            }
        }
    }

    /* One line of a row, everything on it as tall as it or standing where its style says; the y under it. */
    private int line(final WebBox.Holder box, final List<WebBox.Holder> items, final int[] widths, final int left,
                     final int y, final int room) {
        final Style.Flow flow = box.style().flow();
        int used = flow.gap() * (widths.length - 1);
        int pushes = 0;
        for (int i = 0; i < widths.length; i++) {
            final Style.Box own = items.get(i).style().box();
            used += widths[i] + own.margin().across();
            pushes += (own.autoLeft() ? 1 : 0) + (own.autoRight() ? 1 : 0);
        }
        final int free = Math.max(0, room - used);
        final int push = pushes == 0 ? 0 : free / pushes;
        final int between = pushes == 0 && flow.justify() == Style.Along.BETWEEN && widths.length > 1
                ? free / (widths.length - 1) : 0;
        int x = left + (pushes > 0 ? 0 : switch (flow.justify()) {
            case CENTER -> free / 2;
            case END -> free;
            case START, STRETCH, BETWEEN -> 0;
        });
        final int[] starts = new int[widths.length + 1];
        final int[] talls = new int[widths.length];
        int tall = 0;
        for (int i = 0; i < widths.length; i++) {
            final Style.Box own = items.get(i).style().box();
            x += own.margin().left() + (own.autoLeft() ? push : 0);
            starts[i] = out.size();
            talls[i] = place(items.get(i), x, y + own.margin().top(), widths[i]);
            tall = Math.max(tall, talls[i] + own.margin().down());
            x += widths[i] + own.margin().right() + (own.autoRight() ? push : 0) + flow.gap() + between;
        }
        starts[widths.length] = out.size();
        tall = Math.max(tall, inner(box));
        for (int i = 0; i < widths.length; i++) {
            final int spare = tall - talls[i] - items.get(i).style().box().margin().down();
            switch (flow.across()) {
                case CENTER -> move(starts[i], starts[i + 1], spare / 2);
                case END -> move(starts[i], starts[i + 1], spare);
                case START, BETWEEN -> {
                }
                case STRETCH -> stretch(items.get(i), starts[i], talls[i] + spare);
            }
        }
        return y + tall;
    }

    /* How tall a box's inside is when its style says how tall it is, else 0. */
    private static int inner(final WebBox.Holder box) {
        final Style.Box own = box.style().box();
        return Math.max(0, Math.max(own.height().of(0, 0), own.least().of(0, 0)) - own.down());
    }

    /* A row's or a grid's things: its boxes, and what stands loose between them in boxes of its own. */
    private static List<WebBox.Holder> items(final WebBox.Holder box) {
        final List<WebBox.Holder> out = new ArrayList<>();
        List<WebBox> loose = new ArrayList<>();
        for (final WebBox one : box.inside()) {
            // A picture or a field right in a row is one of its things, as every element of it is.
            final boolean alone = one instanceof WebBox.Leaf leaf && !(leaf.inline() instanceof WebInline.Span);
            if (one instanceof WebBox.Holder || alone) {
                if (hasWords(loose)) {
                    out.add(round(box, loose));
                }
                loose = new ArrayList<>();
                if (!alone) {
                    out.add((WebBox.Holder) one);
                } else if (!hidden(((WebBox.Leaf) one).inline())) {
                    out.add(round(box, List.of(one)));
                }
            } else {
                loose.add(one);
            }
        }
        if (hasWords(loose)) {
            out.add(round(box, loose));
        }
        return out;
    }

    private static WebBox.Holder round(final WebBox.Holder box, final List<WebBox> inside) {
        return WebBox.Holder.round(new Style(box.style().words(), Style.Box.PLAIN,
                Style.Flow.PLAIN.shown(Style.Display.BLOCK)), inside);
    }

    // grids

    private int grid(final WebBox.Holder box, final int left, final int top, final int room) {
        final Style.Flow flow = box.style().flow();
        final List<WebBox.Holder> items = items(box);
        final int[] widths = columns(flow, room);
        int y = top;
        for (int from = 0; from < items.size(); from += widths.length) {
            final int to = Math.min(items.size(), from + widths.length);
            y += from > 0 ? flow.gap() : 0;
            final int[] starts = new int[to - from];
            final int[] talls = new int[to - from];
            int tall = 0;
            int x = left;
            for (int i = from; i < to; i++) {
                final Style.Sides margin = items.get(i).style().box().margin();
                starts[i - from] = out.size();
                talls[i - from] = place(items.get(i), x + margin.left(), y + margin.top(),
                        Math.max(1, widths[i - from] - margin.across()));
                tall = Math.max(tall, talls[i - from] + margin.down());
                x += widths[i - from] + flow.gap();
            }
            for (int i = from; i < to; i++) {
                if (flow.across() == Style.Along.STRETCH) {
                    stretch(items.get(i), starts[i - from], tall - items.get(i).style().box().margin().down());
                }
            }
            y += tall;
        }
        return y;
    }

    private static int[] columns(final Style.Flow flow, final int room) {
        final List<Length> said = flow.columns().isEmpty() ? List.of(new Length(1.0f, Length.Unit.SHARE))
                : flow.columns();
        final int[] out = new int[said.size()];
        int left = room - flow.gap() * (out.length - 1);
        float shares = 0.0f;
        for (int i = 0; i < out.length; i++) {
            final Length one = said.get(i);
            if (one.unit() == Length.Unit.POINTS || one.unit() == Length.Unit.PERCENT) {
                out[i] = Math.max(1, one.of(room, 0));
                left -= out[i];
            } else {
                shares += share(one);
            }
        }
        float before = 0.0f;
        for (int i = 0; i < out.length; i++) {
            if (out[i] == 0) {
                final int start = Math.round(Math.max(0, left) * before / shares);
                before += share(said.get(i));
                out[i] = Math.max(1, Math.round(Math.max(0, left) * before / shares) - start);
            }
        }
        return out;
    }

    private static float share(final Length column) {
        return column.unit() == Length.Unit.SHARE ? Math.max(0.01f, column.value()) : 1.0f;
    }

    // tables

    private int table(final WebBox.Holder table, final int left, final int top, final int room) {
        final List<WebBox.Holder> rows = rows(table);
        final int gap = table.style().flow().gap();
        final int[] widths = fitted(table, rows, room);
        int y = top;
        boolean first = true;
        for (final WebBox.Holder row : rows) {
            y += first ? 0 : gap;
            first = false;
            y = tableRow(row, widths, gap, left, y);
        }
        return y;
    }

    private int tableRow(final WebBox.Holder row, final int[] widths, final int gap, final int left, final int y) {
        final int ground = out.size();
        if (row.style().painted()) {
            out.add(null);
        }
        final List<WebBox.Holder> cells = cells(row);
        final int[] starts = new int[cells.size() + 1];
        final int[] talls = new int[cells.size()];
        int tall = inner(row);
        int column = 0;
        int x = left;
        for (int i = 0; i < talls.length; i++) {
            final int wide = across(widths, gap, column, cells.get(i).span());
            starts[i] = out.size();
            talls[i] = place(cells.get(i), x, y, wide);
            tall = Math.max(tall, talls[i]);
            x += wide + gap;
            column += cells.get(i).span();
        }
        starts[talls.length] = out.size();
        for (int i = 0; i < talls.length; i++) {
            // Its ground takes the row's height, and what it holds stands in it where its style says.
            final int own = starts[i] + (grounded(cells.get(i)) ? 1 : 0);
            stretch(cells.get(i), starts[i], tall);
            move(own, starts[i + 1], switch (cells.get(i).style().flow().vertical()) {
                case START, BETWEEN, STRETCH -> 0;
                case CENTER -> (tall - talls[i]) / 2;
                case END -> tall - talls[i];
            });
        }
        if (row.style().painted()) {
            out.set(ground, new PageLayout.Piece(left, y, across(widths, gap, 0, widths.length), tall,
                    PageLayout.Role.BOX, "", null, 0, row.style()));
        }
        return y + tall;
    }

    /* How wide the columns from {@code column} on are together, {@code span} of them, with the room between them. */
    private static int across(final int[] widths, final int gap, final int column, final int span) {
        int wide = 0;
        for (int i = column; i < Math.min(widths.length, column + span); i++) {
            wide += widths[i] + (i > column ? gap : 0);
        }
        return Math.max(1, wide);
    }

    private static List<WebBox.Holder> rows(final WebBox.Holder table) {
        final List<WebBox.Holder> out = new ArrayList<>();
        for (final WebBox one : table.inside()) {
            if (one instanceof WebBox.Holder row && row.style().flow().display() == Style.Display.TABLE_ROW) {
                out.add(row);
            }
        }
        return out;
    }

    private static List<WebBox.Holder> cells(final WebBox.Holder row) {
        final List<WebBox.Holder> out = new ArrayList<>();
        for (final WebBox one : row.inside()) {
            if (one instanceof WebBox.Holder cell && out.size() < HtmlReader.MOST_COLUMNS) {
                out.add(cell);
            }
        }
        return out;
    }

    /*
     * The widths of a table's columns: what each says of itself, and for the rest between the least and the most their
     * words ask, what is over or short shared by how much each has of it.
     */
    private int[] fitted(final WebBox.Holder table, final List<WebBox.Holder> rows, final int room) {
        final Columns asked = columnsOf(table, rows, room);
        final int count = asked.least().length;
        final int all = room - table.style().flow().gap() * (count - 1);
        final int[] out = new int[count];
        int most = 0;
        int least = 0;
        int open = 0;
        for (int i = 0; i < count; i++) {
            final int said = asked.said()[i];
            out[i] = said > 0 ? Math.max(said, asked.least()[i]) : asked.most()[i];
            most += out[i];
            least += Math.min(out[i], asked.least()[i]);
            open += said > 0 ? 0 : asked.most()[i];
        }
        if (most > all) {
            final int gives = Math.max(1, most - least);
            final int short_ = Math.min(most - all, gives);
            for (int i = 0; i < count; i++) {
                out[i] -= (int) ((long) short_ * (out[i] - Math.min(out[i], asked.least()[i])) / gives);
            }
        } else if (table.style().box().width().set() && most > 0) {
            // A table told how wide it is fills it: the columns that say nothing take what is over, or all of them.
            final int spare = all - most;
            int before = 0;
            final int shares = open > 0 ? open : most;
            for (int i = 0; i < count; i++) {
                final int share = open > 0 ? asked.said()[i] > 0 ? 0 : asked.most()[i] : out[i];
                final int start = (int) ((long) spare * before / shares);
                before += share;
                out[i] += (int) ((long) spare * before / shares) - start;
            }
        }
        for (int i = 0; i < count; i++) {
            out[i] = Math.max(1, out[i]);
        }
        return out;
    }

    private Columns columnsOf(final WebBox.Holder table, final List<WebBox.Holder> rows, final int room) {
        int count = 1;
        for (final WebBox.Holder row : rows) {
            count = Math.max(count, Math.min(HtmlReader.MOST_COLUMNS,
                    cells(row).stream().mapToInt(WebBox.Holder::span).sum()));
        }
        final Columns out = new Columns(new int[count], new int[count], new int[count]);
        final int gap = table.style().flow().gap();
        // The cells of one column first; one across several only asks for what those left it short of.
        for (final boolean wide : new boolean[] {false, true}) {
            for (final WebBox.Holder row : rows) {
                int column = 0;
                for (final WebBox.Holder cell : cells(row)) {
                    final int last = Math.min(count, column + cell.span()) - 1;
                    if (column < count && cell.span() > 1 == wide) {
                        out.ask(column, last, wantsOf(cell), wide ? 0
                                : cell.style().box().width().of(room, 0), gap);
                    }
                    column += cell.span();
                }
            }
        }
        return out;
    }

    // moving what is laid

    private void move(final int from, final int to, final int down) {
        if (down == 0) {
            return;
        }
        for (int i = from; i < to; i++) {
            out.set(i, out.get(i).moved(0, down));
        }
    }

    /* Makes the box whose pieces start at {@code at} that tall, when it has a ground to be seen by. */
    private void stretch(final WebBox.Holder box, final int at, final int tall) {
        if (grounded(box) && !box.style().box().height().set()) {
            out.set(at, out.get(at).tall(tall));
        }
    }

    // how wide things would like to be

    private Wants wantsOf(final WebBox.Holder box) {
        final Wants known = asked.get(box);
        if (known != null) {
            return known;
        }
        final Style.Box own = box.style().box();
        final Wants inside = switch (box.style().flow().display()) {
            case ROW -> rowWants(box);
            case GRID -> gridWants(box);
            case TABLE -> tableWants(box);
            default -> stackWants(box);
        };
        int most = inside.most() + own.across();
        int least = inside.least() + own.across();
        // A cell's width is its column's, which is never less than its words ask.
        final boolean cell = box.style().flow().display() == Style.Display.CELL;
        if (!cell && own.width().unit() == Length.Unit.POINTS && own.width().value() > 0) {
            most = Math.max(1, own.width().of(0, most));
            least = Math.min(least, most);
        }
        if (own.most().unit() == Length.Unit.POINTS) {
            most = Math.min(most, own.most().of(0, most));
            least = Math.min(least, most);
        }
        final Wants out = new Wants(least, most);
        asked.put(box, out);
        return out;
    }

    private Wants stackWants(final WebBox.Holder box) {
        int most = 0;
        int least = 0;
        int line = 0;
        for (final WebBox one : box.inside()) {
            switch (one) {
                case WebBox.Break end -> line = 0;
                case WebBox.Holder inner -> {
                    final Wants wants = wantsOf(inner);
                    final int sides = inner.style().box().margin().across();
                    line = inLine(inner) ? line + wants.most() + sides : 0;
                    most = Math.max(most, inLine(inner) ? line : wants.most() + sides);
                    least = Math.max(least, wants.least() + sides);
                }
                case WebBox.Leaf leaf -> {
                    if (leaf.inline() instanceof WebInline.Span span) {
                        final Wants wants = wordsWant(leaf, span);
                        line += wants.most();
                        least = Math.max(least, wants.least());
                    } else if (!hidden(leaf.inline())) {
                        final int wide = sizeOf(leaf, own(leaf)).width() + leaf.style().box().margin().across();
                        line += wide;
                        least = Math.max(least, wide);
                    }
                    most = Math.max(most, line);
                }
            }
        }
        return new Wants(Math.min(least, most), most);
    }

    /* The room a field or a picture is measured in before there is any: enough, or none for one that takes a part. */
    private static int own(final WebBox.Leaf leaf) {
        return leaf.style().box().width().unit() == Length.Unit.PERCENT ? 1 : ENOUGH;
    }

    private Wants wordsWant(final WebBox.Leaf leaf, final WebInline.Span span) {
        final float size = leaf.style().words().size();
        if (leaf.style().words().kept()) {
            int wide = 0;
            for (final String line : span.text().split("\n", -1)) {
                wide = Math.max(wide, metrics.widthAt(line, span, size));
            }
            return new Wants(wide, wide);
        }
        final String text = span.text().replaceAll("[ \\t\\r\\n]+", " ");
        final int whole = text.isBlank() && span.text().indexOf('\u00a0') < 0 ? 0 : metrics.widthAt(text, span, size);
        if (leaf.style().words().nowrap()) {
            return new Wants(whole, whole);
        }
        int longest = 0;
        for (final String word : text.split(" ")) {
            longest = Math.max(longest, metrics.widthAt(word, span, size));
        }
        return new Wants(longest, whole);
    }

    private Wants rowWants(final WebBox.Holder box) {
        int most = 0;
        int sum = 0;
        int widest = 0;
        final List<WebBox.Holder> items = items(box);
        for (final WebBox.Holder one : items) {
            final Wants wants = wantsOf(one);
            final int sides = one.style().box().margin().across();
            most += wants.most() + sides;
            sum += wants.least() + sides;
            widest = Math.max(widest, wants.least() + sides);
        }
        final int gaps = box.style().flow().gap() * Math.max(0, items.size() - 1);
        return new Wants(box.style().flow().wraps() ? widest : sum + gaps, most + gaps);
    }

    private Wants gridWants(final WebBox.Holder box) {
        final int columns = Math.max(1, box.style().flow().columns().size());
        int most = 0;
        int least = 0;
        for (final WebBox.Holder one : items(box)) {
            most = Math.max(most, wantsOf(one).most());
            least = Math.max(least, wantsOf(one).least());
        }
        final int gaps = box.style().flow().gap() * (columns - 1);
        return new Wants(least * columns + gaps, most * columns + gaps);
    }

    private Wants tableWants(final WebBox.Holder box) {
        final Columns columns = columnsOf(box, rows(box), 0);
        final int gaps = box.style().flow().gap() * (columns.least().length - 1);
        int most = gaps;
        int least = gaps;
        for (int i = 0; i < columns.least().length; i++) {
            most += Math.max(columns.said()[i], columns.most()[i]);
            least += columns.least()[i];
        }
        return new Wants(least, most);
    }

    /** The narrowest a box can be without breaking a word, and as wide as it would be with all the room there is. */
    private record Wants(int least, int most) {
    }

    /** What a table's columns ask for: the least, the most, and what one says it is, 0 for one that says nothing. */
    private record Columns(int[] least, int[] most, int[] said) {

        private void ask(final int from, final int to, final Wants wants, final int says, final int gap) {
            said[from] = Math.max(said[from], says);
            int narrow = wants.least() - gap * (to - from);
            int broad = wants.most() - gap * (to - from);
            for (int i = from; i <= to; i++) {
                narrow -= least[i];
                broad -= most[i];
            }
            for (int i = from; i <= to; i++) {
                least[i] += Math.max(0, share(narrow, i - from, to - from + 1));
                most[i] = Math.max(least[i], most[i] + Math.max(0, share(broad, i - from, to - from + 1)));
            }
        }

        private static int share(final int all, final int place, final int count) {
            return all <= 0 ? 0 : all * (place + 1) / count - all * place / count;
        }
    }
}
