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
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The faces of Frames 95's Explorer toolbar, as the real one's were: the place box, a sunken field with the open
 * place's picture and name and its drop-down button; then raised buttons of a picture each, Up, Cut, Copy, Paste,
 * Undo, Delete, Properties and the four views, in groups with a gap between them. A button that can do nothing right
 * then has its picture greyed, as the real one did.
 */
@PaletteHolder
final class Frames95Toolbar {

    /** {@code jsc:app/frames_95_toolbar}: a picture's navy, a view's black, a spent one's grey, the field's white. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/frames_95_toolbar",
            new Colours(0xFF000080, 0xFF000000, 0xFF808080, 0xFFFFFFFF));
    /** One button: square, a picture in its middle. */
    static final int BUTTON_W = 13;
    /** The gap between two groups of buttons. */
    static final int GROUP_GAP = 4;
    /** The place box's width, the drop-down button included. */
    static final int PLACE_W = 96;

    /* The pictures, a 5 by 5 grid each, as the mock of Frames 95's Explorer draws them. */
    static final String[] UP = {"..#..", ".###.", "#####", "..#..", "..###"};
    static final String[] CUT = {"#...#", ".#.#.", "..#..", "##.##", "##.##"};
    static final String[] COPY = {"####.", "#..##", "#..##", "####.", ".####"};
    static final String[] PASTE = {".##..", "####.", "#..#.", "#.###", "###.#"};
    static final String[] UNDO = {"..##.", ".#..#", "###.#", ".#...", "..#.."};
    static final String[] DELETE = {"#...#", ".#.#.", "..#..", ".#.#.", "#...#"};
    static final String[] PROPERTIES = {"#####", "#...#", "#.#.#", "#...#", "#####"};
    static final String[] LARGE = {"##.##", "##.##", ".....", "##.##", "##.##"};
    static final String[] SMALL = {"#.###", ".....", "#.###", ".....", "#.###"};
    static final String[] LIST = {"#.###", "#.###", "#.###", "#.###", "#.###"};
    static final String[] DETAILS = {"#####", "#.#.#", "#####", "#.#.#", "#####"};
    private static final String[] CARET = {"#####", ".###.", "..#.."};

    private Frames95Toolbar() {
    }

    /** A raised button with {@code picture} on it: navy for a command, black for a view, grey when it can't act. */
    static Button.IFace picture(final String[] picture, final boolean view) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            ctx.skin().button(g, ctx.font(), x, y, w, h, "", lit, pressed, false, enabled);
            final Colours c = PALETTE.get();
            final int ink = !enabled ? c.spent() : view ? c.view() : c.command();
            glyph(g, picture, x + (w - 5) / 2 + (pressed ? 1 : 0), y + (h - 5) / 2 + (pressed ? 1 : 0), ink);
        };
    }

    /**
     * The place box: a white field with the open place's picture and name, which the drop-down at its end opens on
     * the places it can go to.
     */
    static Button.IFace place(final Supplier<String> name, final Supplier<String> iconSet) {
        return (g, ctx, x, y, w, h, lit, pressed, enabled) -> {
            final Colours c = PALETTE.get();
            g.fill(x, y, x + w, y + h, c.field());
            Draw.outline(g, x, y, w, h, ctx.skin().edge());
            SkinSprites.draw(g, SkinSprites.find("file", "folder", "folder", iconSet.get()), x + 2, y + 1, h - 2,
                    h - 2, FileIcons.SIZE);
            final int caretX = x + w - h;
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), name.get(), caretX - (x + h + 2) - 2), x + h + 2, y + 2,
                    c.view());
            ctx.skin().button(g, ctx.font(), caretX, y, h, h, "", lit, pressed, false, true);
            glyph(g, CARET, caretX + (h - 5) / 2, y + (h - 3) / 2, c.view());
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

    private record Colours(int command, int view, int spent, int field) {
    }
}
