/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.TaskTableLayout;
import dev.jstech.computers.os.proc.FramesImages;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A task manager's table of processes: headings that sort by a click and widen by a drag of their border, every figure
 * under its own heading on its own side, a picture before each name, and a bar down the side for what does not fit.
 * What is picked stays picked by its number, wherever a new list has it.
 */
final class TaskTable {

    private final List<Column> columns;
    private final List<Integer> keep;
    private final int[] widths;
    /** The column the rows are in the order of, -1 for the machine's own, and whether from the most to the least. */
    private int sortedBy = -1;
    private boolean falling;
    private int scroll;
    private int selected;
    /* The column whose border a hand is dragging, or -1. */
    private int dragged = -1;
    /* Where the last frame drew the table and how much it showed of how much. */
    private int left;
    private int top;
    private int width;
    private int shownRows;
    private int allRows;
    private final List<String> names = new ArrayList<>();

    private static final int LEAST_W = 24;
    private static final int ICON = 11;
    private static final int BAR_W = 10;
    /* How large the figure over a heading is written. */
    private static final float TOTAL_SCALE = 1.33F;

    /**
     * @param columns the columns, the first the one that takes the room the others leave
     * @param keep    the columns after it in the order they stay when room is short
     */
    TaskTable(final List<Column> columns, final List<Integer> keep) {
        this.columns = List.copyOf(columns);
        this.keep = List.copyOf(keep);
        this.widths = columns.stream().mapToInt(Column::width).toArray();
    }

    /**
     * A column.
     *
     * @param title the heading
     * @param width what it asks for; the first column's least
     * @param right whether its figures stand at its right edge, under a heading that does too
     * @param text  what it says of a process
     * @param order how its rows are put in order, the least first
     * @param heat  how much of a machine the figure is, from 0 to 1, for a table that tints its cells; null for none
     */
    record Column(TextKey title, int width, boolean right, Function<LiveProcess, String> text,
                  Comparator<LiveProcess> order, @Nullable ToDoubleFunction<LiveProcess> heat) {
    }

    /** A row: a process, set in {@code depth} steps, or a heading over a group of them. */
    record Row(@Nullable LiveProcess process, String heading) {

        static Row of(final LiveProcess process) {
            return new Row(process, "");
        }

        static Row heading(final String words) {
            return new Row(null, words);
        }
    }

    /**
     * How an edition draws the table.
     *
     * @param rowH       the height of a row and {@code headH} of the headings
     * @param totals     the figure over each heading, for the editions that give it, or null
     * @param chevrons   whether a mark stands before each name
     * @param icons      whether each name has its picture
     * @param nameOnly   whether what is picked is lit under its name alone rather than across the row
     * @param heat       the tints of a cell from idle to busiest, or empty
     */
    record Style(int rowH, int headH, float scale, @Nullable String[] totals, boolean chevrons, boolean icons,
                 boolean nameOnly, int[] heat, int ink, int dim, int groupInk, int selected, int selectedInk,
                 int hover, int rule, int barTrack, int barThumb, String iconSet) {
    }

    int selected() {
        return this.selected;
    }

    void select(final int pid) {
        this.selected = pid;
    }

    /** The order of the rows, how far down it is, and what is picked, for whoever else has the window. */
    List<Integer> told() {
        return List.of(this.sortedBy, this.falling ? 1 : 0, this.scroll, this.selected);
    }

    /** Stands as {@link #told} says somebody else left it. */
    void follow(final List<Integer> told) {
        if (told.size() == told().size() && told.get(0) < this.columns.size()) {
            this.sortedBy = told.get(0);
            this.falling = told.get(1) == 1;
            this.scroll = Math.max(0, told.get(2));
            this.selected = told.get(3);
        }
    }

    /** The names the last frame listed, top to bottom, headings aside. */
    List<String> names() {
        return List.copyOf(this.names);
    }

    /** A notch of the wheel. */
    void scrollBy(final int rows) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.allRows - this.shownRows), this.scroll + rows));
    }

    /** The rows of one group in the order the headings ask for. */
    List<LiveProcess> ordered(final List<LiveProcess> rows) {
        if (this.sortedBy < 0) {
            return rows;
        }
        final Comparator<LiveProcess> order = this.columns.get(this.sortedBy).order();
        return rows.stream().sorted(this.falling ? order.reversed() : order).toList();
    }

    /** The table at that place, its rows already in order; what it draws answers in {@code hits}. */
    void render(final GuiGraphics g, final Font font, final TaskHits hits, final int x, final int y, final int w,
                final int h, final int mx, final int my, final List<Row> rows, final Style s,
                final IHeading heading, final IMenu menu) {
        this.left = x;
        this.top = y;
        this.shownRows = Math.max(1, (h - s.headH()) / s.rowH());
        this.allRows = rows.size();
        final boolean bar = this.allRows > this.shownRows;
        this.width = w - (bar ? BAR_W : 0);
        this.scrollBy(0);
        final TaskTableLayout at = TaskTableLayout.of(this.width, this.widths, this.keep);
        this.drawHeads(g, font, hits, x, y, at, s, heading);
        this.names.clear();
        int ry = y + s.headH();
        for (int i = this.scroll; i < Math.min(rows.size(), this.scroll + this.shownRows); i++) {
            final Row row = rows.get(i);
            if (row.process() == null) {
                this.tint(g, x, ry, at, s, null);
                Draw.text(g, font, StartCascade.cut(font, row.heading(), at.w()[0] - 6, 1.0F), x + 5,
                        ry + (s.rowH() - 8) / 2 + 1, s.groupInk());
            } else {
                this.drawRow(g, font, hits, x, ry, at, s, row.process(), mx, my, menu);
            }
            ry += s.rowH();
        }
        if (bar) {
            this.drawBar(g, hits, x + this.width, y + s.headH(), this.shownRows * s.rowH(), s);
        }
    }

    /** A press on a heading's border begins to widen it. */
    boolean grab(final double mx, final double my, final int headH) {
        if (my < this.top || my >= this.top + headH) {
            return false;
        }
        this.dragged = TaskTableLayout.of(this.width, this.widths, this.keep).borderAt(mx - this.left);
        return this.dragged >= 0;
    }

    /** The cursor moved with a border held: the column at its right takes what it is given. */
    boolean drag(final double mx) {
        if (this.dragged < 0) {
            return false;
        }
        final TaskTableLayout at = TaskTableLayout.of(this.width, this.widths, this.keep);
        final int right = at.x()[this.dragged] + at.w()[this.dragged];
        final int others = at.w()[0] + at.w()[this.dragged] - this.widths[0];
        this.widths[this.dragged] = (int) Math.max(LEAST_W, Math.min(others, right - (mx - this.left)));
        return true;
    }

    void letGo() {
        this.dragged = -1;
    }

    /** How a heading's ground is drawn, by editions that give it one. */
    interface IHeading {
        void ground(GuiGraphics g, int x, int y, int w, int h);
    }

    /** What the right button opens on a process. */
    interface IMenu {
        void open(LiveProcess process, int mx, int my);
    }

    /** The picture of a process: its program's own, or the plain one of a file that runs. */
    static void picture(final GuiGraphics g, final LiveProcess p, final int x, final int y, final int size,
                        final String iconSet) {
        final ResourceLocation id = p.image().indexOf(':') > 0 ? ResourceLocation.tryParse(p.image()) : null;
        if (id != null) {
            ProgramIcons.draw(g, x, y, size, size, id, iconSet);
        } else {
            SkinSprites.draw(g, SkinSprites.find("file", FileIcons.Kind.EXE.picture(), "doc", iconSet), x, y, size,
                    size, FileIcons.SIZE);
        }
    }

    /** The file a process runs from, as Frames lists it. */
    static String image(final LiveProcess p) {
        return FramesImages.of(p.image());
    }

    private void drawHeads(final GuiGraphics g, final Font font, final TaskHits hits, final int x, final int y,
                           final TaskTableLayout at, final Style s, final IHeading heading) {
        for (int i = 0; i < this.columns.size(); i++) {
            if (!at.shows(i)) {
                continue;
            }
            final Column column = this.columns.get(i);
            final int cx = x + at.x()[i];
            final int cw = at.w()[i];
            heading.ground(g, cx, y, cw, s.headH());
            final String words = StartCascade.cut(font, GameText.resolve(column.title()), cw - 7, s.scale());
            final int wide = (int) Math.ceil(font.width(words) * s.scale());
            final int wx = column.right() ? cx + cw - 4 - wide : cx + 4;
            Draw.textScaled(g, font, words, wx, y + s.headH() - 9, s.totals() == null ? s.ink() : s.dim(), s.scale());
            if (s.totals() != null && i < s.totals().length && s.totals()[i] != null) {
                final String total = s.totals()[i];
                final int tw = (int) Math.ceil(font.width(total) * TOTAL_SCALE);
                Draw.textScaled(g, font, total, cx + cw - 4 - tw, y + 3, s.ink(), TOTAL_SCALE);
            }
            if (i == this.sortedBy) {
                this.drawArrow(g, column.right() ? cx + 3 : Math.min(cx + cw - 8, wx + wide + 3),
                        y + s.headH() - 7, s.dim());
            }
            final int index = i;
            hits.add("head:" + i, cx, y, cw, s.headH(), () -> this.sortBy(index));
        }
        g.fill(x, y + s.headH() - 1, x + this.width, y + s.headH(), s.rule());
    }

    private void drawArrow(final GuiGraphics g, final int x, final int y, final int colour) {
        for (int i = 0; i < 3; i++) {
            final int row = this.falling ? 2 - i : i;
            g.fill(x + 2 - i, y + row, x + 3 + i, y + row + 1, colour);
        }
    }

    private void drawRow(final GuiGraphics g, final Font font, final TaskHits hits, final int x, final int y,
                         final TaskTableLayout at, final Style s, final LiveProcess p, final int mx, final int my,
                         final IMenu menu) {
        final boolean picked = p.pid() == this.selected;
        final boolean hovered = mx >= x && mx < x + this.width && my >= y && my < y + s.rowH();
        final String name = this.columns.getFirst().text().apply(p);
        this.names.add(name);
        this.tint(g, x, y, at, s, p);
        int nx = x + 4;
        if (s.chevrons()) {
            for (int i = 0; i < 3; i++) {
                final int step = i == 1 ? 1 : 0;
                g.fill(nx + step, y + s.rowH() / 2 - 1 + i, nx + step + 1, y + s.rowH() / 2 + i, s.dim());
            }
            nx += 8;
        }
        final int words = nx + (s.icons() ? ICON + 4 : 0);
        final String shown = StartCascade.cut(font, name, x + at.w()[0] - words - 3, s.scale());
        if (picked || hovered) {
            final int from = s.nameOnly() ? words - 1 : x;
            final int to = s.nameOnly() ? words + (int) Math.ceil(font.width(shown) * s.scale()) + 2
                    : s.heat().length > 0 ? x + at.w()[0] : x + this.width;
            g.fill(from, y, to, y + s.rowH(), picked ? s.selected() : s.hover());
        }
        if (s.icons()) {
            picture(g, p, nx, y + (s.rowH() - ICON) / 2, ICON, s.iconSet());
        }
        final int ink = picked ? s.selectedInk() : s.ink();
        final int ty = y + (s.rowH() - 6) / 2;
        Draw.textScaled(g, font, shown, words, ty, ink, s.scale());
        for (int i = 1; i < this.columns.size(); i++) {
            if (!at.shows(i)) {
                continue;
            }
            final Column column = this.columns.get(i);
            final int cx = x + at.x()[i];
            final String said = StartCascade.cut(font, column.text().apply(p), at.w()[i] - 6, s.scale());
            final int wide = (int) Math.ceil(font.width(said) * s.scale());
            Draw.textScaled(g, font, said, column.right() ? cx + at.w()[i] - 4 - wide : cx + 4, ty,
                    s.nameOnly() || s.heat().length > 0 ? s.ink() : ink, s.scale());
        }
        hits.add("row:" + name, x, y, this.width, s.rowH(), () -> this.selected = p.pid(), () -> {
            this.selected = p.pid();
            menu.open(p, mx, my);
        });
    }

    /* The tint of each figure's cell, the palest under a heading. */
    private void tint(final GuiGraphics g, final int x, final int y, final TaskTableLayout at, final Style s,
                      @Nullable final LiveProcess p) {
        if (s.heat().length == 0) {
            return;
        }
        for (int i = 1; i < this.columns.size(); i++) {
            if (!at.shows(i) || this.columns.get(i).heat() == null) {
                continue;
            }
            final double much = p == null ? 0.0 : this.columns.get(i).heat().applyAsDouble(p);
            final int steps = s.heat().length - 1;
            final int step = much <= 0.0 ? 0
                    : 1 + (int) Math.min(steps - 1, Math.pow(Math.min(1.0, much), 0.6) * steps);
            g.fill(x + at.x()[i], y, x + at.x()[i] + at.w()[i], y + s.rowH(), s.heat()[step]);
        }
    }

    private void drawBar(final GuiGraphics g, final TaskHits hits, final int x, final int y, final int h,
                         final Style s) {
        g.fill(x, y, x + BAR_W, y + h, s.barTrack());
        final int thumb = Math.max(10, h * this.shownRows / this.allRows);
        final int most = Math.max(1, this.allRows - this.shownRows);
        final int at = y + (h - thumb) * this.scroll / most;
        g.fill(x + 1, at, x + BAR_W - 1, at + thumb, s.barThumb());
        hits.add("bar:up", x, y, BAR_W, at - y, () -> this.scrollBy(-this.shownRows));
        hits.add("bar:down", x, at + thumb, BAR_W, y + h - at - thumb, () -> this.scrollBy(this.shownRows));
        ScrollGrips.upright(g, x, y, BAR_W, h, at, thumb, most, to -> this.scroll = to);
    }

    private void sortBy(final int column) {
        // The first press on a figure's heading puts the most first, as every edition did, and on a name's the first.
        this.falling = this.sortedBy == column ? !this.falling : this.columns.get(column).right();
        this.sortedBy = column;
    }
}
