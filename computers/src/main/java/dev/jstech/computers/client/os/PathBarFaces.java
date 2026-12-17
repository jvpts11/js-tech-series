/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Button;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The buttons of a picture each on the bars of GNOME's Files, Nemo and Dolphin: back and forward, the search, the
 * switch between the grid and the list, and the menu, each the desktop's own button with a small picture on it, in
 * its ink, greyed when it can do nothing.
 */
final class PathBarFaces {

    /** One button: a little wider than tall, a picture in its middle. */
    static final int BUTTON_W = 15;

    /* The pictures, a 5 by 5 grid each, as the mocks of these file managers draw them. */
    static final String[] BACK = {"..#..", ".##..", "#####", ".##..", "..#.."};
    static final String[] FORWARD = {"..#..", "..##.", "#####", "..##.", "..#.."};
    static final String[] UP = {"..#..", ".###.", "#.#.#", "..#..", "..#.."};
    static final String[] LENS = {".###.", "#...#", "#...#", ".####", "....#"};
    static final String[] GRID = {"##.##", "##.##", ".....", "##.##", "##.##"};
    static final String[] LIST = {"#.###", ".....", "#.###", ".....", "#.###"};
    /* Nemo's compact view: small rows in two columns. */
    static final String[] COMPACT = {"#.#.#", ".....", "#.#.#", ".....", "#.#.#"};
    static final String[] MENU = {"#####", ".....", "#####", ".....", "#####"};
    static final String[] REFRESH = {".###.", "#...#", "#..##", "#...#", ".###."};
    static final String[] CARET = {"#####", ".###.", "..#.."};

    private PathBarFaces() {
    }

    /** The desktop's own button with {@code picture} on it; held in while {@code held} says so. */
    static Button.IFace picture(final String[] picture, final BooleanSupplier held) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            ctx.skin().button(g, ctx.font(), x, y, w, h, "", lit, pressed || held.getAsBoolean(), false, enabled);
            glyph(g, picture, x + (w - 5) / 2, y + (h - 5) / 2 + (pressed ? 1 : 0),
                    enabled ? ctx.skin().text() : ctx.skin().dim());
        };
    }

    /**
     * A flat button of File Explorer's: the picture alone, lit under the pointer, greyed when it can do nothing, as
     * Frames 10's back, forward, history, up and refresh are.
     */
    static Button.IFace flat(final String[] picture) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            if (lit && enabled) {
                ctx.skin().listRow(g, x, y, w, h, true, false);
            }
            glyph(g, picture, x + (w - picture[0].length()) / 2, y + (h - picture.length) / 2 + (pressed ? 1 : 0),
                    enabled ? ctx.skin().text() : ctx.skin().dim());
        };
    }

    /** The grid-or-list switch: the picture of the view a press goes to, as GNOME's Files shows it. */
    static Button.IFace view(final BooleanSupplier grid) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            ctx.skin().button(g, ctx.font(), x, y, w, h, "", lit, pressed, false, enabled);
            glyph(g, grid.getAsBoolean() ? LIST : GRID, x + (w - 5) / 2, y + (h - 5) / 2 + (pressed ? 1 : 0),
                    ctx.skin().text());
        };
    }

    private static void glyph(final GuiGraphics g, final String[] rows, final int x, final int y, final int colour) {
        for (int r = 0; r < rows.length; r++) {
            for (int col = 0; col < rows[r].length(); col++) {
                if (rows[r].charAt(col) == '#') {
                    g.fill(x + col, y + r, x + col + 1, y + r + 1, colour);
                }
            }
        }
    }
}
