/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * What Frames 12's Autopilot is drawn with: its colours, its paper plane, the fade from blue through violet to rose that
 * says one talks to it, and the box in the taskbar made of the three.
 */
@PaletteHolder
final class AutopilotArt {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "desktop/autopilot",
            new Colours(0xFF2B3242, 0xFF232936, 0xFF3A4356, 0xFFD5DBEA, 0xFF343C50, 0xFF2A3143, 0xFF4A5670, 0xFFFFFFFF,
                    0xFF8FD0FF, 0xFF4A90F5, 0xFF8B6CF0, 0xFFD06BE0, 0xFF4AA3FF, 0xFF7B61FF, 0xFFD06BE0, 0xFF1F3B2E,
                    0xFF2E5A45, 0xFF7FE0A0, 0xFFFFFFFF, 0xFFE8EEFF, 0xFFC9D3E8, 0xFFD5DCEC, 0xFF1B2033, 0xFF626A82,
                    0xFF2F7BF0, 0xFF6A62F2, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF19845C, 0xFFD9F1E6, 0xFF2F6FE0, 0xFFDFEAFD));

    /* The same with the pane as the system's dark mode wears it; the taskbar's box is dark in either. */
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "desktop/autopilot_dark",
            new Colours(0xFF2B3242, 0xFF232936, 0xFF3A4356, 0xFFD5DBEA, 0xFF343C50, 0xFF2A3143, 0xFF4A5670, 0xFFFFFFFF,
                    0xFF8FD0FF, 0xFF4A90F5, 0xFF8B6CF0, 0xFFD06BE0, 0xFF4AA3FF, 0xFF7B61FF, 0xFFD06BE0, 0xFF1F3B2E,
                    0xFF2E5A45, 0xFF7FE0A0, 0xFF262B38, 0xFF1D2130, 0xFF454D62, 0xFF3A4154, 0xFFECEFF8, 0xFFA2ABC0,
                    0xFF2F7BF0, 0xFF6A62F2, 0xFFFFFFFF, 0xFF303646, 0xFF62D39C, 0xFF1F3D31, 0xFF8DB4FF, 0xFF263655));

    /* The plane, a cell a pixel: its lit wing, its body, the fold in the shade and the tail. */
    private static final List<String> PLANE = List.of(
            ".........a",
            ".......aab",
            ".....aaabb",
            "...aaabbb.",
            ".aaabcbbb.",
            "..bbccbb..",
            "....ccbb..",
            "....cdb...",
            "....d.b...");
    /** How wide and how tall the plane is. */
    static final int PLANE_W = 10;

    /**
     * @param box       the taskbar box's ground at its top
     * @param boxLow    the same at its foot
     * @param boxEdge   the line round it
     * @param boxText   the words in it
     * @param hot       its ground at its top under the pointer, or while the pane is open
     * @param hotLow    the same at its foot
     * @param hotEdge   the line round it then
     * @param hotText   the words in it then
     * @param wing      the plane's lit wing
     * @param body      the plane's other wing
     * @param fold      the plane's fold
     * @param tail      the plane's tail
     * @param fadeFrom  where the fade begins
     * @param fadeMid   its middle
     * @param fadeTo    where it ends
     * @param npu       the ground of the mark that says there is a neural processor
     * @param npuEdge   the line round that mark
     * @param npuText   the words in it
     * @param pane      the pane's ground at its top
     * @param paneLow   the same at its foot
     * @param paneEdge  the line round it
     * @param line      the lines inside it
     * @param ink       its words
     * @param dim       words that matter less
     * @param mineFrom  the ground of the player's own words, where it begins
     * @param mineTo    the same where it ends
     * @param mineText  the player's own words
     * @param card      the ground of what it did or would do
     * @param done      the mark of a thing done
     * @param doneTile  what that mark stands on
     * @param later     the mark of a thing that waits for a yes
     * @param laterTile what that mark stands on
     */
    record Colours(int box, int boxLow, int boxEdge, int boxText, int hot, int hotLow, int hotEdge, int hotText,
                   int wing, int body, int fold, int tail, int fadeFrom, int fadeMid, int fadeTo, int npu, int npuEdge,
                   int npuText, int pane, int paneLow, int paneEdge, int line, int ink, int dim, int mineFrom,
                   int mineTo, int mineText, int card, int done, int doneTile, int later,
                   int laterTile) {
    }

    /** The pane's small marks, a cell a pixel. */
    enum Glyph {
        CROSS("#...#", ".#.#.", "..#..", ".#.#.", "#...#"),
        UP("...#...", "..###..", ".#####.", "#######", "..###..", "..###..", "..###.."),
        TICK("......#", ".....##", "#...##.", "##.##..", ".###...", "..#...."),
        FOLDER("####.....", "#..##....", "#########", "#.......#", "#.......#", "#.......#", "#########");

        private final List<String> rows;

        Glyph(final String... rows) {
            this.rows = List.of(rows);
        }

        void draw(final GuiGraphics g, final int x, final int y, final int ink) {
            cells(g, rows, x, y, cell -> cell == '#' ? ink : 0);
        }
    }

    /** Which ink a letter of a pattern is drawn in; nought for none. */
    @FunctionalInterface
    private interface IInks {
        int of(char cell);
    }

    private AutopilotArt() {
    }

    static Colours colours() {
        return PALETTE.get();
    }

    /** The colours of the pane, which follows the system's dark mode as every window does. */
    static Colours colours(final boolean dark) {
        return dark ? DARK.get() : PALETTE.get();
    }

    /** Autopilot's paper plane. */
    static void plane(final GuiGraphics g, final int x, final int y) {
        final Colours c = PALETTE.get();
        cells(g, PLANE, x, y, cell -> switch (cell) {
            case 'a' -> c.wing();
            case 'b' -> c.body();
            case 'c' -> c.fold();
            case 'd' -> c.tail();
            default -> 0;
        });
    }

    /** How wide that box is for {@code words} to be whole in it. */
    static int boxWidth(final Font font, final String words) {
        return font.width(words) + PLANE_W + 13;
    }

    /** The box of the taskbar that asks it, brighter and with a stronger line under it when {@code hot}. */
    static void box(final GuiGraphics g, final Font font, final String words, final int x, final int y, final int w,
                    final int h, final boolean hot) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + w, y + h, hot ? c.hotEdge() : c.boxEdge());
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, hot ? c.hot() : c.box(), hot ? c.hotLow() : c.boxLow());
        fade(g, x, y + h - (hot ? 2 : 1), w, hot ? 2 : 1);
        plane(g, x + 5, y + 3);
        Draw.text(g, font, font.plainSubstrByWidth(words, w - PLANE_W - 13), x + PLANE_W + 9, y + 4,
                hot ? c.hotText() : c.boxText());
    }

    /** The fade from blue through violet to rose, along a stretch. */
    static void fade(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        across(g, x, y, w / 2, h, c.fadeFrom(), c.fadeMid());
        across(g, x + w / 2, y, w - w / 2, h, c.fadeMid(), c.fadeTo());
    }

    /** A fade of two colours along a stretch: the game only fades downwards, so it is that, lying on its side. */
    static void across(final GuiGraphics g, final int x, final int y, final int w, final int h, final int from,
                       final int to) {
        g.pose().pushPose();
        g.pose().translate(x, y + h, 0.0F);
        g.pose().mulPose(Axis.ZP.rotationDegrees(-90.0F));
        g.fillGradient(0, 0, h, w, from, to);
        g.pose().popPose();
    }

    /* Draws a pattern, the cells of one ink that stand side by side in one stroke. */
    private static void cells(final GuiGraphics g, final List<String> rows, final int x, final int y,
                              final IInks inks) {
        for (int row = 0; row < rows.size(); row++) {
            final String line = rows.get(row);
            int from = 0;
            while (from < line.length()) {
                int to = from + 1;
                while (to < line.length() && line.charAt(to) == line.charAt(from)) {
                    to++;
                }
                final int ink = inks.of(line.charAt(from));
                if (ink != 0) {
                    g.fill(x + from, y + row, x + to, y + row + 1, ink);
                }
                from = to;
            }
        }
    }
}
