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
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A cell of a program's table, its words clipped to their column: one way for the tables of the network's pages, which
 * each lay their columns out by the table's width.
 */
final class TableCells {

    /* The room kept between a cell's words and the next column. */
    private static final int GAP = 3;

    private TableCells() {
    }

    /**
     * Draws {@code text} in the cell of {@code column} of a table {@code w} wide at {@code x}, on the line at
     * {@code y}, clipped to where the next column starts, or to the table's padding on the last one.
     */
    static void draw(final GuiGraphics g, final Font f, final Columns columns, final int x, final int w,
                     final int column, final int y, final String text, final int colour) {
        final int left = columns.x().applyAsInt(w, column) + (column == 0 ? columns.firstInset() : 0);
        final int right = column + 1 < columns.count().applyAsInt(w)
                ? columns.x().applyAsInt(w, column + 1) - GAP : w - columns.pad();
        Draw.text(g, f, Texts.clip(f, text, right - left), x + left, y, colour);
    }

    /**
     * A table's columns, each table's kept once as a constant.
     *
     * @param x          where a column starts in a table of a width: {@code (width, column) -> x}
     * @param count      how many columns a table of a width has
     * @param pad        the room the last column keeps from the table's right edge
     * @param firstInset how far the first column's words stand in from its edge, past a mark drawn there
     */
    record Columns(IntBinaryOperator x, IntUnaryOperator count, int pad, int firstInset) {
    }
}
