/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * OPEN LOOK, the look of OpenWindows on Solarix 2 (computers/docs/design/operating-systems.md), as the approved picture
 * draws it: windows in one light grey with a black outline, the title in the middle of a darker band, the window-menu
 * button at the band's left with its triangle, and the pushpin at its right that keeps a window up.
 */
@PaletteHolder
final class OpenLookChrome implements IFormChrome {

    private final Palette<Colours> palette;

    static final OpenLookChrome INSTANCE = new OpenLookChrome(Palettes.declare(JsComputers.MODID, "chrome/open_look",
            new Colours(0xFFCCCCCC, 0xFFBDBDBD, 0xFFE8E8E8, 0xFF8C8C8C, 0xFF000000, 0xFF404850)));

    private static final String[] MENU_MARK = {"#####", ".###.", "..#.."};
    private static final String[] PIN = {".##...", "#..###", ".##..."};

    private OpenLookChrome(final Palette<Colours> palette) {
        this.palette = palette;
    }

    @Override
    public OsSkin.Form form() {
        return OsSkin.Form.OPEN_LOOK;
    }

    @Override
    public int edge(final OsSkin skin) {
        return this.palette.get().line();
    }

    @Override
    public int panelFill(final OsSkin skin) {
        return this.palette.get().face();
    }

    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        final Colours c = this.palette.get();
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.line());
        Grounds.fill(g, x, y, x + w, y + h, skin.windowBg());
    }

    @Override
    public void titleBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                         final boolean active, final int left, final int right) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, active ? c.band() : c.face());
        g.fill(x, y + h - 1, x + w, y + h, c.shade());
    }

    @Override
    public void control(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int bw, final int bh, final OsSkin.Control control, final boolean hovered,
                        final boolean pressed) {
        final Colours c = this.palette.get();
        // The window menu's button stands for putting a window away, the pin for keeping it up, as OPEN LOOK did.
        if (control == OsSkin.Control.CLOSE) {
            pattern(g, PIN, x + (bw - 6) / 2, y + (bh - 3) / 2, c.line());
            return;
        }
        g.fill(x + 1, y + 1, x + bw - 1, y + bh - 1, pressed ? c.shade() : c.light());
        outline(g, x + 1, y + 1, bw - 2, bh - 2, c.line());
        pattern(g, MENU_MARK, x + (bw - 5) / 2, y + (bh - 3) / 2, c.line());
    }

    @Override
    public void panel(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, c.face());
        outline(g, x, y, w, h, c.shade());
    }

    @Override
    public void button(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                       final boolean hovered, final boolean pressed, final boolean primary) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, pressed ? c.shade() : c.light());
        outline(g, x, y, w, h, c.line());
        // The default button wears a second ring, as OPEN LOOK marked it.
        if (primary) {
            outline(g, x + 1, y + 1, w - 2, h - 2, c.line());
        }
    }

    @Override
    public void field(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        final Colours c = this.palette.get();
        g.fill(x, y + h - 1, x + w, y + h, focused ? c.line() : c.shade());
    }

    @Override
    public void tab(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                    final boolean active) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, active ? c.face() : c.band());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void scrollThumb(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        final Colours c = this.palette.get();
        g.fill(x, y, x + w, y + h, c.light());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void statusBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                          final int h) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, c.face());
        g.fill(x, y, x + w, y + 1, c.shade());
    }

    @Override
    public boolean titleCentered() {
        return true;
    }

    /** OPEN LOOK's hard shadow, offset to the lower right as the approved picture lays it. */
    @Override
    public int shadowSpread() {
        return 3;
    }

    @Override
    public int shadowStrength() {
        return 0x40;
    }

    private static void outline(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                final int ink) {
        g.fill(x, y, x + w, y + 1, ink);
        g.fill(x, y + h - 1, x + w, y + h, ink);
        g.fill(x, y, x + 1, y + h, ink);
        g.fill(x + w - 1, y, x + w, y + h, ink);
    }

    private static void pattern(final GuiGraphics g, final String[] rows, final int x, final int y, final int ink) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, ink);
                }
            }
        }
    }

    /**
     * OPEN LOOK's colours.
     *
     * @param face   the grey of a window and its controls
     * @param band   the title's darker band
     * @param light  a button's face
     * @param shade  the shaded edges and the separators
     * @param line   the black of the outlines and the marks
     * @param shadow the hard shadow a window throws
     */
    public record Colours(int face, int band, int light, int shade, int line, int shadow) {
    }
}
