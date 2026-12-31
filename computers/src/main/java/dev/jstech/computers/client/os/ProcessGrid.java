/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * The older list of processes, each under its number first: columns that stand where the system put them, spread over
 * whatever width the window has, a press on a heading putting the rows in its order. CDE's Process Manager and Quince's
 * Activity Monitor draw their own ground, headings and bar round it.
 */
final class ProcessGrid {

    private final List<Column> columns;
    /* How wide the window the columns were placed on is. */
    private final int placedOn;
    /* The column with the process's name, which is the one its picture stands in. */
    private final int named;
    private int sortedBy;
    private boolean falling = true;
    private int scroll;
    private int selected;
    private int shown = 1;
    private int all;
    private final List<String> names = new ArrayList<>();

    private static final int ICON = 11;
    private static final int GAP = 6;

    ProcessGrid(final List<Column> columns, final int placedOn, final int named, final int sortedBy) {
        this.columns = List.copyOf(columns);
        this.placedOn = placedOn;
        this.named = named;
        this.sortedBy = sortedBy;
    }

    /**
     * A column.
     *
     * @param title its heading
     * @param at    where its left edge stands, or its right one for a column of figures
     * @param right whether it is one of figures
     * @param text  what it says of a process
     * @param order how its rows are put in order, the least first
     */
    record Column(TextKey title, int at, boolean right, Function<LiveProcess, String> text,
                  Comparator<LiveProcess> order) {
    }

    /**
     * How a system draws it.
     *
     * @param rowH    the height of a row and {@code headH} of the headings
     * @param stripe  the ground of every second row, 0 for none
     * @param iconSet the set each name's picture is of, or empty for a list with none
     */
    record Style(float rowH, int headH, int ink, int selected, int selectedInk, int hover, int stripe, String iconSet) {
    }

    /** How the ground of a heading is drawn, lit for the one the rows are in the order of. */
    interface IHeading {
        void ground(float x, float w, boolean sorted);
    }

    int selected() {
        return this.selected;
    }

    void select(final int pid) {
        this.selected = pid;
    }

    /** The heading the rows are in the order of. */
    TextKey sortedBy() {
        return this.columns.get(this.sortedBy).title();
    }

    /** The names the last frame listed, top to bottom. */
    List<String> names() {
        return List.copyOf(this.names);
    }

    void scrollBy(final int rows) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.all - this.shown), this.scroll + rows));
    }

    /** How far it is scrolled and how much of it is in sight, each from 0 to 1, for a bar of the system's own. */
    double from() {
        return this.all == 0 ? 0.0 : this.scroll / (double) this.all;
    }

    double inSight() {
        return this.all <= this.shown ? 1.0 : this.shown / (double) this.all;
    }

    /** Draws the headings and the rows; {@code menu} is what the right button opens on a process. */
    void render(final ShellPen pen, final TaskHits hits, final int x, final int y, final int w, final int h,
                final List<LiveProcess> rows, final Style s, final IHeading heading, final TaskTable.IMenu menu,
                final int mx, final int my) {
        this.shown = Math.max(1, (int) ((h - s.headH()) / s.rowH()));
        this.all = rows.size();
        this.scrollBy(0);
        final float times = w / (float) this.placedOn;
        for (int i = 0; i < this.columns.size(); i++) {
            final float left = this.left(i, times);
            final float right = this.right(i, times, w);
            final boolean sorted = i == this.sortedBy;
            heading.ground(x + left, right - left, sorted);
            this.write(pen, ShellPen.say(this.columns.get(i).title()), i, x, y + s.headH() / 2F - 3.5F, times, s.ink(),
                    sorted, w);
            final int index = i;
            hits.add("head:" + i, (int) (x + left), y, (int) (right - left), s.headH(), () -> this.sortBy(index));
        }
        this.names.clear();
        final Comparator<LiveProcess> order = this.columns.get(this.sortedBy).order();
        final List<LiveProcess> sorted = rows.stream().sorted(this.falling ? order.reversed() : order).toList();
        for (int i = this.scroll; i < Math.min(sorted.size(), this.scroll + this.shown); i++) {
            final LiveProcess one = sorted.get(i);
            final float ry = y + s.headH() + (i - this.scroll) * s.rowH();
            final boolean picked = one.pid() == this.selected;
            if (picked) {
                pen.rect(x, ry, w, s.rowH(), s.selected());
            } else if (pen.over(x, ry, w, s.rowH())) {
                pen.rect(x, ry, w, s.rowH(), s.hover());
            } else if (s.stripe() != 0 && i % 2 == 1) {
                pen.rect(x, ry, w, s.rowH(), s.stripe());
            }
            if (!s.iconSet().isEmpty()) {
                TaskTable.picture(pen.graphics(), one, (int) (x + this.columns.get(this.named).at() * times - 2),
                        (int) (ry + (s.rowH() - ICON) / 2), ICON, s.iconSet());
            }
            for (int column = 0; column < this.columns.size(); column++) {
                final int inset = column == this.named && !s.iconSet().isEmpty() ? ICON + 2 : 0;
                this.write(pen, this.columns.get(column).text().apply(one), column, x + inset,
                        ry + (s.rowH() - 6) / 2, times, picked ? s.selectedInk() : s.ink(), false, w - inset);
            }
            this.names.add(one.name());
            hits.add("row:" + one.name(), x, (int) ry, w, (int) s.rowH(), () -> this.selected = one.pid(), () -> {
                this.selected = one.pid();
                menu.open(one, mx, my);
            });
        }
    }

    private void write(final ShellPen pen, final String said, final int column, final float x, final float y,
                       final float times, final int ink, final boolean bold, final int w) {
        final Column of = this.columns.get(column);
        final float room = this.right(column, times, w) - this.left(column, times) - (of.right() ? 2 : GAP);
        final String fits = bold ? pen.cutBold(said, room, ShellPen.SMALL) : pen.cut(said, room, ShellPen.SMALL);
        final float at = x + of.at() * times - (!of.right() ? 0 : bold ? pen.boldWide(fits, ShellPen.SMALL)
                : pen.wide(fits, ShellPen.SMALL));
        if (bold) {
            pen.bold(fits, at, y, ink, ShellPen.SMALL);
        } else {
            pen.text(fits, at, y, ink, ShellPen.SMALL);
        }
    }

    /* Where a column begins: at its own edge, or after the one before it for one that ends at its edge. */
    private float left(final int i, final float times) {
        final Column of = this.columns.get(i);
        if (!of.right()) {
            return i == 0 ? 0F : of.at() * times - 3;
        }
        if (i == 0) {
            return 0F;
        }
        final Column before = this.columns.get(i - 1);
        return before.right() ? before.at() * times + 4 : of.at() * times - 36 * times;
    }

    /* And where it ends: at the next one's beginning, or at the window's side. */
    private float right(final int i, final float times, final int w) {
        if (this.columns.get(i).right()) {
            return this.columns.get(i).at() * times + 4;
        }
        return i == this.columns.size() - 1 ? w : this.left(i + 1, times);
    }

    private void sortBy(final int column) {
        this.falling = this.sortedBy == column ? !this.falling : this.columns.get(column).right();
        this.sortedBy = column;
    }
}
