/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The faces of Frames XP's folder toolbar, as the real one's standard buttons were: flat until the pointer is on them,
 * a picture beside the name. Back with its round green arrow, its name and the drop-down's caret; Forward with its
 * arrow and caret; Up with its folder; Search with its lens; Folders with its folder, held in while the tree is shown;
 * Views with its grid and caret; and the address row's caret and green Go. A rule stands before Search and Views.
 */
@PaletteHolder
final class XpToolbar {

    /**
     * {@code jsc:app/xp_toolbar}: the arrow's green, a spent arrow's grey-green, a glyph's white, the lens's and the
     * grid's blue, the words' ink, a spent caret's grey, the rule's, a lit button's fill and its edge, a held one's.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/xp_toolbar",
            new Colours(0xFF3AA52F, 0xFFA9B8A0, 0xFFFFFFFF, 0xFF2A62B8, 0xFF000000, 0xFF9A9A9A, 0xFFC5C5D0,
                    0xFFF3F3EE, 0xFFCECEC3, 0xFFE3E3DB));
    /** The pictures' side: an 11 pixel button holds one with a pixel above and under it. */
    static final int ICON = 9;
    private static final int GAP = 2;
    private static final int CARET_W = 5;
    private static final int PAD = 2;
    /* The glyphs on the arrows, a 5 by 5 grid each: back points left, forward right, Go right. */
    private static final String[] LEFT = {"..#..", ".##..", "#####", ".##..", "..#.."};
    private static final String[] RIGHT = {"..#..", "..##.", "#####", "..##.", "..#.."};
    private static final String[] GRID = {"##.##", "##.##", ".....", "##.##", "##.##"};
    private static final String[] CARET = {"#####", ".###.", "..#.."};

    private XpToolbar() {
    }

    /** Back: the arrow, its name, and the caret of the places it can go back to. */
    static Button.IFace back(final Supplier<String> label, final BooleanSupplier can) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final int at = frame(g, x, y, w, h, lit && can.getAsBoolean(), pressed, false);
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            arrow(g, at, iy, LEFT, can.getAsBoolean());
            final int tx = at + ICON + GAP;
            Draw.text(g, ctx.font(), label.get(), tx, iy + 1, can.getAsBoolean() ? ink() : dim());
            caret(g, tx + ctx.font().width(label.get()) + 3, iy + 3, can.getAsBoolean());
        };
    }

    static int backWidth(final Font font, final String label) {
        return PAD + ICON + GAP + font.width(label) + 3 + CARET_W + PAD;
    }

    /** Forward: the arrow and its caret, with no name, as XP had it. */
    static Button.IFace forward(final BooleanSupplier can) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final int at = frame(g, x, y, w, h, lit && can.getAsBoolean(), pressed, false);
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            arrow(g, at, iy, RIGHT, can.getAsBoolean());
            caret(g, at + ICON + GAP, iy + 3, can.getAsBoolean());
        };
    }

    static int forwardWidth() {
        return PAD + ICON + GAP + CARET_W + PAD;
    }

    /** Up: the folder with its arrow, in the desktop's own icon set. */
    static Button.IFace up(final Supplier<String> iconSet) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final int at = frame(g, x, y, w, h, lit && enabled, pressed, false);
            SkinSprites.draw(g, SkinSprites.find("file", "up", "folder", iconSet.get()), at,
                    y + (h - ICON) / 2 + (pressed ? 1 : 0), ICON, ICON, FileIcons.SIZE);
        };
    }

    static int upWidth() {
        return PAD + ICON + PAD;
    }

    /** Search: a rule before it, the lens, and its name; held in while the search box is out. */
    static Button.IFace search(final Supplier<String> label, final BooleanSupplier held) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            rule(g, x - 3, y, h);
            final int at = frame(g, x, y, w, h, lit, pressed, held.getAsBoolean());
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            lens(g, at, iy);
            Draw.text(g, ctx.font(), label.get(), at + ICON + GAP, iy + 1, ink());
        };
    }

    /** Folders: the folder and its name; held in while the tree is where the task pane was. */
    static Button.IFace folders(final Supplier<String> label, final BooleanSupplier held,
                                final Supplier<String> iconSet) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final int at = frame(g, x, y, w, h, lit, pressed, held.getAsBoolean());
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            SkinSprites.draw(g, SkinSprites.find("file", "folder", "folder", iconSet.get()), at, iy, ICON, ICON,
                    FileIcons.SIZE);
            Draw.text(g, ctx.font(), label.get(), at + ICON + GAP, iy + 1, ink());
        };
    }

    /** The width of a button of a picture and a name: Search's and Folders'. */
    static int namedWidth(final Font font, final String label) {
        return PAD + ICON + GAP + font.width(label) + PAD + 1;
    }

    /** Views: a rule before it, the grid, and the caret of the views to choose from. */
    static Button.IFace views() {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            rule(g, x - 3, y, h);
            final int at = frame(g, x, y, w, h, lit, pressed, false);
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            glyph(g, GRID, at + 2, iy + 2, PALETTE.get().blue());
            caret(g, at + ICON + GAP, iy + 3, true);
        };
    }

    static int viewsWidth() {
        return PAD + ICON + GAP + CARET_W + PAD;
    }

    /** The address field's caret, at its right end: the places the address can be set to. */
    static Button.IFace places() {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            frame(g, x, y, w, h, lit, pressed, false);
            caret(g, x + (w - CARET_W) / 2, y + (h - CARET.length) / 2 + (pressed ? 1 : 0), true);
        };
    }

    /** Go: the green arrow and its name, at the end of the address row. */
    static Button.IFace go(final Supplier<String> label) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final int at = frame(g, x, y, w, h, lit, pressed, false);
            final int iy = y + (h - ICON) / 2 + (pressed ? 1 : 0);
            arrow(g, at, iy, RIGHT, true);
            Draw.text(g, ctx.font(), label.get(), at + ICON + GAP, iy + 1, ink());
        };
    }

    /*
     * The button's ground: nothing while it rests, a pale face and edge while the pointer is on it, a darker face
     * while it is held in; answers where its picture starts.
     */
    private static int frame(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final boolean lit, final boolean pressed, final boolean held) {
        final Colours c = PALETTE.get();
        if (held || pressed) {
            g.fill(x, y, x + w, y + h, c.held());
            Draw.outline(g, x, y, w, h, c.edge());
        } else if (lit) {
            g.fill(x, y, x + w, y + h, c.lit());
            Draw.outline(g, x, y, w, h, c.edge());
        }
        return x + PAD;
    }

    /* The round arrow: a green disc, or a grey-green one when it cannot go, with the white glyph on it. */
    private static void arrow(final GuiGraphics g, final int x, final int y, final String[] glyph, final boolean on) {
        final Colours c = PALETTE.get();
        final int disc = on ? c.arrow() : c.arrowOff();
        g.fill(x + 2, y, x + ICON - 2, y + ICON, disc);
        g.fill(x, y + 2, x + ICON, y + ICON - 2, disc);
        g.fill(x + 1, y + 1, x + ICON - 1, y + ICON - 1, disc);
        glyph(g, glyph, x + 2, y + 2, c.glyph());
    }

    /* The lens: a ring and its handle, in blue. */
    private static void lens(final GuiGraphics g, final int x, final int y) {
        final int blue = PALETTE.get().blue();
        g.fill(x + 1, y, x + 5, y + 1, blue);
        g.fill(x + 1, y + 5, x + 5, y + 6, blue);
        g.fill(x, y + 1, x + 1, y + 5, blue);
        g.fill(x + 5, y + 1, x + 6, y + 5, blue);
        for (int i = 0; i < 3; i++) {
            g.fill(x + 5 + i, y + 5 + i, x + 7 + i, y + 6 + i, blue);
        }
    }

    private static void caret(final GuiGraphics g, final int x, final int y, final boolean on) {
        glyph(g, CARET, x, y, on ? ink() : dim());
    }

    private static void rule(final GuiGraphics g, final int x, final int y, final int h) {
        g.fill(x, y + 1, x + 1, y + h - 1, PALETTE.get().rule());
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

    private static int ink() {
        return PALETTE.get().ink();
    }

    private static int dim() {
        return PALETTE.get().dim();
    }

    private record Colours(int arrow, int arrowOff, int glyph, int blue, int ink, int dim, int rule, int lit,
                           int edge, int held) {
    }
}
