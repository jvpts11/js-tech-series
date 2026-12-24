/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Doodle's round mark, red, green and yellow round a blue eye, which ChromoOS shows at its start, on its installer, on
 * its page of Settings and in its launcher: drawn a cell at a time, so it is the same mark at every size.
 */
@PaletteHolder
public final class ChromoMark {

    /** How many cells it is across; a size that is a multiple of it keeps every cell the same. */
    public static final int CELLS = 14;

    /** The mark's own colours, {@code jsc:boot/chromo_mark}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "boot/chromo_mark",
            new Colours(0xFFEA4335, 0xFFFBBC05, 0xFF34A853, 0xFF4285F4, 0xFFFFFFFF));
    private static final String[] ROUND = {"....rrrrrr....", "..rrrrrrrrrr..", ".rrrrrrrrrrrr.", ".grrrwwwwrryy.",
        "gggrwbbbbwyyyy", "gggwbbbbbbwyyy", "gggwbbbbbbwyyy", "gggwbbbbbbwyyy", "gggwbbbbbbwyyy", "ggggwbbbbwyyyy",
        ".ggggwwwwyyyy.", ".gggggggyyyyy.", "..ggggggyyyy..", "....gggyyy...."};

    private ChromoMark() {
    }

    /** Draws it {@code size} pixels across, its top left corner at {@code (x, y)}. */
    public static void draw(final GuiGraphics g, final float x, final float y, final float size) {
        final Colours c = PALETTE.get();
        final float cell = size / CELLS;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(cell, cell, 1.0F);
        for (int row = 0; row < ROUND.length; row++) {
            // Each run of one colour is one rectangle, so no seam shows between cells at an odd size.
            int from = 0;
            for (int col = 1; col <= CELLS; col++) {
                if (col == CELLS || ROUND[row].charAt(col) != ROUND[row].charAt(from)) {
                    final int ink = c.of(ROUND[row].charAt(from));
                    if (ink != 0) {
                        g.fill(from, row, col, row + 1, ink);
                    }
                    from = col;
                }
            }
        }
        g.pose().popPose();
    }

    /** The mark's colours, each by the letter its cells are written with; nothing for a cell left empty. */
    private record Colours(int red, int yellow, int green, int blue, int white) {

        private int of(final char cell) {
            return switch (cell) {
                case 'r' -> this.red;
                case 'y' -> this.yellow;
                case 'g' -> this.green;
                case 'b' -> this.blue;
                case 'w' -> this.white;
                default -> 0;
            };
        }
    }
}
