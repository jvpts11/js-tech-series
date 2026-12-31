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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Droidix's windows on the PC, of the Exa: a solid page under a tall bar, the bar of the window in hand in the tone of
 * what is chosen and any other's in a grey one, with the app's icon, its name and the arrow of its menu. Its buttons
 * and fields are flat, the main one filled with the accent.
 */
@PaletteHolder
final class DroidixChrome implements IFormChrome {

    private final Palette<Colours> palette;
    private final boolean dark;

    /** How tall a window's bar is and how large its icon. */
    static final int TITLE = 18;
    private static final int TITLE_ICON = 12;
    /* How far the edge of the window in hand goes from its bar's tone to that of its words. */
    private static final double IN_HAND = 0.35;
    private static final String[] MINUS = {"......", "......", "XXXXXX", "......", "......"};
    private static final String[] SQUARE = {"XXXXXX", "X....X", "X....X", "X....X", "XXXXXX"};
    private static final String[] TWO = {".XXXXX", "XXXXXX", "X...XX", "X...XX", "XXXXX."};
    private static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};

    static final DroidixChrome NIGHT = new DroidixChrome(Palettes.declare(JsComputers.MODID, "chrome/droidix",
            new Colours(0xFF45443A, 0xFF23231D, 0xFF4A4A3C, 0xFF2F2F27, 0xFF3A3A30, 0xFFB5472E, 0xFFD65F43, 0xFFE2EAB9,
                    0xFFFFFFFF, 0xFF57564A, 0xFF23231D)), true);
    static final DroidixChrome DAY = new DroidixChrome(Palettes.declare(JsComputers.MODID, "chrome/droidix_day",
            new Colours(0xFFCFCCB9, 0xFFEEECDF, 0xFFCBC8B4, 0xFFE3E1D1, 0xFFD8D5C2, 0xFF93331A, 0xFFB3401F, 0xFF2C3209,
                    0xFFFFFFFF, 0xFFBDB9A3, 0xFFEEECDF)), false);

    private DroidixChrome(final Palette<Colours> palette, final boolean dark) {
        this.palette = palette;
        this.dark = dark;
    }

    @Override
    public OsSkin.Form form() {
        return OsSkin.Form.FLAT;
    }

    @Override
    public boolean dark() {
        return this.dark;
    }

    @Override
    public int titleHeight() {
        return TITLE;
    }

    @Override
    public int titleIcon() {
        return TITLE_ICON;
    }

    @Override
    public boolean titleMenu() {
        return true;
    }

    @Override
    public OsSkin.Controls controls() {
        return OsSkin.Controls.SPACED;
    }

    @Override
    public boolean focusOutline() {
        return false;
    }

    @Override
    public boolean grip() {
        return false;
    }

    @Override
    public int shadowSpread() {
        return 3;
    }

    @Override
    public int edge(final OsSkin skin) {
        return this.palette.get().edge();
    }

    @Override
    public int panelFill(final OsSkin skin) {
        return this.palette.get().panel();
    }

    /** The whole window is one pane; its program's page is laid on it by the program. */
    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        Grounds.fill(g, x, y, x + w, y + h, skin.windowBg());
        this.pen(g).frame(x, y, w, h, this.palette.get().edge(), DroidixPen.LINE);
    }

    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h, final int titleH, final int inset) {
        Grounds.fill(g, x, y, x + w, y + h, skin.windowBg());
    }

    @Override
    public void titleBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                         final boolean active, final int left, final int right) {
        final DroidixInk.Colours c = DroidixInk.now().colours();
        Grounds.fill(g, x, y, x + w, y + h, active ? c.chosen() : c.high());
    }

    @Override
    public void windowEdge(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                           final boolean active) {
        final DroidixInk.Colours c = DroidixInk.now().colours();
        this.pen(g).frame(x, y, w, h, active ? PagePen.mix(c.chosen(), c.onChosen(), IN_HAND) : c.line(),
                DroidixPen.LINE);
    }

    @Override
    public void control(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int bw, final int bh, final OsSkin.Control control, final boolean hovered,
                        final boolean pressed) {
        final Colours c = this.palette.get();
        final boolean closes = control == OsSkin.Control.CLOSE;
        if (hovered || pressed) {
            g.fill(x, y, x + bw, y + bh, closes ? pressed ? c.closePressed() : c.closeHover()
                    : DroidixInk.now().colours().veil());
        }
        final String[] mark = switch (control) {
            case MINIMIZE -> MINUS;
            case MAXIMIZE -> SQUARE;
            case RESTORE -> TWO;
            case CLOSE -> CROSS;
        };
        this.pen(g).glyph(mark, x + (bw - mark[0].length()) / 2, y + (bh - mark.length) / 2,
                closes && (hovered || pressed) ? c.closeMark() : c.mark());
    }

    @Override
    public void panel(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h) {
        Grounds.fill(g, x, y, x + w, y + h, this.palette.get().panel());
    }

    @Override
    public void button(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                       final boolean hovered, final boolean pressed, final boolean primary) {
        final Colours c = this.palette.get();
        if (primary) {
            Grounds.fill(g, x, y, x + w, y + h, skin.accent());
            if (pressed || hovered) {
                this.pen(g).rect(x, y, w, h, DroidixInk.now().colours().veil());
            }
            return;
        }
        Grounds.fill(g, x, y, x + w, y + h, pressed ? c.pressed() : hovered ? c.hover() : c.button());
    }

    @Override
    public int buttonText(final OsSkin skin, final boolean primary) {
        return primary ? DroidixInk.now().colours().onAccent() : skin.text();
    }

    @Override
    public void field(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        if (focused) {
            this.pen(g).rect(x, y + h - DroidixPen.EDGE, w, DroidixPen.EDGE, skin.accent());
        }
    }

    @Override
    public void tab(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                    final boolean active) {
        if (active) {
            this.pen(g).rect(x, y + h - DroidixPen.EDGE, w, DroidixPen.EDGE, skin.accent());
        }
    }

    @Override
    public int tabText(final OsSkin skin, final boolean active) {
        return active ? skin.accent() : skin.dim();
    }

    @Override
    public void scrollThumb(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        g.fill(x + 1, y, x + w - 1, y + h, this.palette.get().thumb());
    }

    @Override
    public void statusBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                          final int h) {
        Grounds.fill(g, x, y, x + w, y + h, this.palette.get().status());
    }

    /* A pen for the shapes alone: a window's own frame is pressed on through the window. */
    private DroidixPen pen(final GuiGraphics g) {
        return new DroidixPen(g, Minecraft.getInstance().font, null, 0, 0);
    }

    /**
     * The colours of Droidix's windows.
     *
     * @param edge         the edge of a pane of a window's
     * @param panel        a group on a page
     * @param pressed      a button held
     * @param button       a button
     * @param hover        a button under the pointer
     * @param closePressed the close button held
     * @param closeHover   the close button under the pointer
     * @param mark         the marks on the bar's buttons
     * @param closeMark    the close button's while it is lit
     * @param thumb        a scrollbar's thumb
     * @param status       a status bar
     */
    private record Colours(int edge, int panel, int pressed, int button, int hover, int closePressed, int closeHover,
                           int mark, int closeMark, int thumb, int status) {
    }
}
