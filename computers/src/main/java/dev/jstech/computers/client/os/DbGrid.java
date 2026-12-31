/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * What a query read, as a database program's grid shows it: each column with what it holds, an item with its picture
 * and its name, numbers to the right, and the row and the column chosen.
 */
@TextHolder
final class DbGrid {

    private int row = -1;
    private int column = -1;
    private int scroll;
    private int across;
    private int shown = 1;
    private int shownRows;
    /** Whether a cell can be chosen by itself, the one chosen, where it is drawn, and whether it was just chosen. */
    private boolean cells;
    private int cell = -1;
    private int @Nullable [] cellBox;
    private boolean cellIsNew;
    private boolean wrapped;
    static final TextKey ITEM = TextKey.of("jsc.db.type.item", "item");
    static final TextKey NUMBER = TextKey.of("jsc.db.type.number", "number");
    static final TextKey TEXT = TextKey.of("jsc.db.type.text", "text");
    private static final int GUTTER = 22;
    private static final int MEASURED = 64;
    private static final int LEAST = 40;
    private static final int MOST = 170;
    private static final int WRAPPED_MOST = 84;
    private static final String ITEM_COLUMN = "item";
    /* The items by the name a player reads, for the answers that say a name and not an id; made once a language. */
    private static final Map<String, Item> BY_NAME = new HashMap<>();
    private static String language = "";

    /** What a column holds, told by what is in it. */
    enum Kind {
        ITEM(DbGrid.ITEM),
        NUMBER(DbGrid.NUMBER),
        TEXT(DbGrid.TEXT);

        private final TextKey word;

        Kind(final TextKey word) {
            this.word = word;
        }

        String word() {
            return GameText.resolve(this.word);
        }
    }

    /** How a program has its grid drawn. */
    record Face(int rowH, int headH, boolean types, boolean striped, boolean numbered) {
    }

    void clear() {
        this.row = -1;
        this.column = -1;
        this.scroll = 0;
        this.across = 0;
        this.leaveCell();
    }

    /** Whether a press chooses a cell of its row, for a program that has cells changed. */
    void cells(final boolean now) {
        this.cells = now;
    }

    /** Whether long words take more than a line of their cell, narrower than they would be. */
    void wrapped(final boolean now) {
        this.wrapped = now;
    }

    /** The column of the cell chosen, or -1; its row is {@link #row}. */
    int cell() {
        return this.cell;
    }

    /** Where the cell chosen was drawn last, as x, y, width and height; null while none is in sight. */
    int @Nullable [] cellBox() {
        return this.cell < 0 ? null : this.cellBox;
    }

    /** Whether the cell was chosen since this was last asked. */
    boolean cellIsNew() {
        final boolean was = this.cellIsNew;
        this.cellIsNew = false;
        return was;
    }

    void leaveCell() {
        this.cell = -1;
        this.cellBox = null;
        this.cellIsNew = false;
    }

    int row() {
        return this.row;
    }

    void row(final int which) {
        this.row = which;
    }

    /** The column chosen, or the last one of numbers while none is; -1 for an answer with none. */
    int chart(final DbSheet.Answer answer) {
        if (this.column >= 0 && this.column < answer.columns().size() && kind(answer, this.column) == Kind.NUMBER) {
            return this.column;
        }
        for (int i = answer.columns().size() - 1; i >= 0; i--) {
            if (kind(answer, i) == Kind.NUMBER) {
                return i;
            }
        }
        return -1;
    }

    void scroll(final double delta, final boolean sideways) {
        if (sideways) {
            this.across = Math.max(0, this.across - (int) Math.signum(delta) * 24);
        } else {
            this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta) * 3);
        }
    }

    /** Draws the rows of {@code answer} numbered in {@code which}; how wide its columns came to. */
    int draw(final PagePen pen, final DbLook.Colours c, final Face face, final DbSheet.Answer answer,
             final List<Integer> which, final int x, final int y, final int w, final int h) {
        this.cellBox = null;
        final int[] widths = widths(pen, answer);
        if (this.wrapped) {
            for (int i = 0; i < widths.length; i++) {
                widths[i] = kind(answer, i) == Kind.TEXT ? Math.min(widths[i], WRAPPED_MOST) : widths[i];
            }
        }
        int all = GUTTER;
        for (final int one : widths) {
            all += one;
        }
        this.across = Math.max(0, Math.min(this.across, all - w + 8));
        final int chart = this.chart(answer);
        this.shown = Math.max(1, (h - face.headH()) / face.rowH());
        this.shownRows = which.size();
        this.scroll = Math.max(0, Math.min(this.scroll, which.size() - this.shown));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        final int left = x - this.across;
        pen.fill(x, y, face.types() ? w : Math.min(w, all), face.headH(), c.side());
        final int foot = Math.min(y + h, face.types() ? y + h : y + face.headH() + which.size() * face.rowH());
        int cx = left + GUTTER;
        pen.fill(cx, y, 1, foot - y, c.line());
        for (int i = 0; i < widths.length; i++) {
            final int column = i;
            pen.small(pen.cut(answer.columns().get(i), widths[i] - 8), cx + 5, y + 4, c.ink());
            if (face.types()) {
                Tiny.draw(pen, kind(answer, i).word(), cx + 5, y + 13, c.dim());
            }
            pen.spot("column." + i, cx, y, widths[i], face.headH(), () -> this.column = column);
            cx += widths[i];
            pen.fill(cx, y, 1, foot - y, c.line());
        }
        for (int i = this.scroll; i < which.size() && y + face.headH() + (i - this.scroll) * face.rowH() < y + h; i++) {
            this.row(pen, c, face, answer, widths, chart, i, which.get(i), left,
                    y + face.headH() + (i - this.scroll) * face.rowH(), face.types() ? w + this.across : all);
        }
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + w - 4, y + face.headH() + 1, h - face.headH() - 2, this.scroll, which.size(), this.shown,
                to -> this.scroll = to);
        return all - this.across;
    }

    private void row(final PagePen pen, final DbLook.Colours c, final Face face, final DbSheet.Answer answer,
                     final int[] widths, final int chart, final int place, final int index, final int x, final int y,
                     final int w) {
        final boolean chosen = index == this.row;
        if (chosen) {
            pen.fill(x + (face.numbered() ? 0 : GUTTER), y, w, face.rowH(), c.pick());
        } else if (face.striped() && place % 2 == 1) {
            pen.fill(x, y, w, face.rowH(), c.side());
        }
        pen.fill(x, y, w, 1, PagePen.mix(c.page(), c.line(), 0.6));
        final int text = y + (face.rowH() - 6) / 2;
        if (face.numbered()) {
            pen.smallTo(Integer.toString(index + 1), x + GUTTER - 5, text, c.faint());
        } else if (chosen) {
            pen.glyph(POINTS, x + 5, y + face.rowH() / 2 - 2, c.ink());
        }
        pen.spot("row." + index, x, y, w, face.rowH(), () -> this.choose(index, -1));
        int cx = x + GUTTER;
        final List<String> cells = answer.rows().get(index);
        for (int i = 0; i < widths.length; i++) {
            if (this.cells) {
                final int which = i;
                pen.spot("cell." + index + "." + i, cx, y, widths[i], face.rowH(), () -> this.choose(index, which));
                if (chosen && i == this.cell) {
                    this.cellBox = new int[] {cx, y, widths[i], face.rowH()};
                }
            }
            final String cell = i < cells.size() ? cells.get(i) : "";
            final int ink = i == chart && face.types() ? c.bad() : chosen ? c.onPick() : c.ink();
            switch (kind(answer, i)) {
                case ITEM -> {
                    final ItemStack stack = itemOf(cell);
                    if (!stack.isEmpty()) {
                        item(pen, stack, cx + 4, y + (face.rowH() - 11) / 2);
                    }
                    pen.small(pen.cut(stack.isEmpty() ? cell : stack.getHoverName().getString(), widths[i] - 22),
                            cx + 18, text, ink);
                }
                case NUMBER -> pen.smallTo(cell, cx + widths[i] - 5, text, ink);
                case TEXT -> this.words(pen, cell, cx + 5, y, widths[i] - 8, face.rowH(), ink);
            }
            cx += widths[i];
        }
    }

    private void words(final PagePen pen, final String cell, final int x, final int y, final int room, final int rowH,
                       final int ink) {
        final List<String> lines = this.wrapped ? pen.lines(cell, room) : List.of(cell);
        final int fit = Math.max(1, rowH / PagePen.LINE_H);
        final int shown = Math.min(fit, lines.size());
        final int top = y + (rowH - (shown - 1) * PagePen.LINE_H - 6) / 2;
        for (int i = 0; i < shown; i++) {
            final String line = i == fit - 1 && lines.size() > fit ? lines.get(i) + ".." : lines.get(i);
            pen.small(pen.cut(line, room), x, top + i * PagePen.LINE_H, ink);
        }
    }

    private void choose(final int index, final int which) {
        this.cellIsNew = which >= 0 && (index != this.row || which != this.cell);
        this.row = index;
        this.cell = which;
    }

    private static final String[] POINTS = {"X...", "XXX.", "XXXX", "XXX.", "X..."};

    /** An item's picture at two thirds of its size, as these grids and trees have it. */
    static void item(final PagePen pen, final ItemStack stack, final int x, final int y) {
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x, y, 0F);
        pen.graphics().pose().scale(0.67F, 0.67F, 1F);
        DesktopItems.item(pen.graphics(), stack, 0, 0);
        pen.graphics().pose().popPose();
    }

    private static int[] widths(final PagePen pen, final DbSheet.Answer answer) {
        final int[] out = new int[answer.columns().size()];
        for (int i = 0; i < out.length; i++) {
            final Kind kind = kind(answer, i);
            int most = pen.smallW(answer.columns().get(i));
            for (int r = 0; r < Math.min(MEASURED, answer.rows().size()); r++) {
                final String cell = i < answer.rows().get(r).size() ? answer.rows().get(r).get(i) : "";
                final ItemStack stack = kind == Kind.ITEM ? itemOf(cell) : ItemStack.EMPTY;
                most = Math.max(most, pen.smallW(stack.isEmpty() ? cell : stack.getHoverName().getString())
                        + (kind == Kind.ITEM ? 16 : 0));
            }
            out[i] = Math.max(LEAST, Math.min(MOST, most + 14));
        }
        return out;
    }

    /** What a column of an answer holds. */
    static Kind kind(final DbSheet.Answer answer, final int column) {
        boolean number = !answer.rows().isEmpty();
        boolean item = !answer.rows().isEmpty()
                && answer.columns().get(column).toLowerCase(Locale.ROOT).endsWith(ITEM_COLUMN);
        for (int r = 0; r < Math.min(MEASURED, answer.rows().size()); r++) {
            final List<String> cells = answer.rows().get(r);
            final String cell = column < cells.size() ? cells.get(column) : "";
            number &= cell.isEmpty() || cell.matches("-?[0-9][0-9.,_ ]*");
            item &= cell.isEmpty() || !itemOf(cell).isEmpty();
        }
        return item ? Kind.ITEM : number ? Kind.NUMBER : Kind.TEXT;
    }

    /** The number a cell says, or 0 for one that says none. */
    static double number(final String cell) {
        try {
            return Double.parseDouble(cell.replaceAll("[,_ ]", ""));
        } catch (final NumberFormatException none) {
            return 0.0;
        }
    }

    /** The item a cell names, by its id or by the name a player reads; empty for one that names none. */
    static ItemStack itemOf(final String cell) {
        final Item item = named(cell.strip());
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Nullable
    private static Item named(final String cell) {
        final ResourceLocation id = cell.isEmpty() ? null : ResourceLocation.tryParse(cell);
        if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
            return BuiltInRegistries.ITEM.get(id);
        }
        final String now = Minecraft.getInstance().getLanguageManager().getSelected();
        if (!now.equals(language)) {
            language = now;
            BY_NAME.clear();
            BuiltInRegistries.ITEM.forEach(one -> BY_NAME.putIfAbsent(one.getDescription().getString(), one));
        }
        return BY_NAME.get(cell);
    }

    /** The rows whose cells hold {@code sought}, in the order they came; all of them for nothing sought. */
    static List<Integer> found(final DbSheet.Answer answer, final String sought) {
        final String low = sought.toLowerCase(Locale.ROOT);
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < answer.rows().size(); i++) {
            if (low.isEmpty() || answer.rows().get(i).stream().anyMatch(cell -> cell.toLowerCase(Locale.ROOT)
                    .contains(low))) {
                out.add(i);
            }
        }
        return out;
    }

    /** The smallest letters these programs write: the types under a column's name, the small heads of a pane. */
    static final class Tiny {

        static final float SCALE = 0.67F;

        private Tiny() {
        }

        static void draw(final PagePen pen, final String words, final int x, final int y, final int colour) {
            Texts.scaled(pen.graphics(), pen.font(), words, x, y, SCALE, colour);
        }

        static int width(final PagePen pen, final String words) {
            return Math.round(pen.font().width(words) * SCALE);
        }
    }
}
