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
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 12's windows, in the manner of its Autopilot's pane ({@link AutopilotPen}): a square pane white at its head
 * that falls to a pale blue, the line from blue through violet to rose along the window in hand, the program's name in
 * heavy letters and, under it, what the window is about. The button that is meant is the fade, every other white.
 */
@PaletteHolder
final class AutopilotChrome implements IFormChrome {

    private final Palette<Colours> palette;
    private final boolean dark;

    /** How tall a window's bar is with its name alone, and with what it is about under it. */
    static final int TITLE = 18;
    static final int TITLE_OF_TWO = 24;
    private static final int TITLE_ICON = 14;
    private static final int ICON_X = 6;
    private static final int WORDS_X = 26;
    /* What the three buttons take of the bar at its right. */
    private static final int BUTTONS = 50;
    private static final float WORDS_TALL = 6.4F;
    private static final float SECOND_LINE = 14.0F;
    private static final String[] MINUS = {".....", ".....", "XXXXX"};
    private static final String[] SQUARE = {"XXXXX", "X...X", "X...X", "X...X", "XXXXX"};
    private static final String[] TWO = {".XXXX", "XXXXX", "X..XX", "X..XX", "XXXX."};
    private static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};

    static final AutopilotChrome DAY = new AutopilotChrome(Palettes.declare(JsComputers.MODID, "chrome/frames_12",
            new Colours(0xFFF4F6FC, 0xFFDFEAFD, 0xFFC9DCFB, 0xFFC5341A, 0xFFE5413A, 0xFFFFFFFF, 0xFFB9C4DE,
                    0xFFF0F4FF)), false);
    static final AutopilotChrome NIGHT = new AutopilotChrome(Palettes.declare(JsComputers.MODID,
            "chrome/frames_12_dark", new Colours(0xFF20242F, 0xFF2B3A5A, 0xFF34466C, 0xFFC5341A, 0xFFE5413A,
                    0xFFFFFFFF, 0xFF4A536A, 0xFF1D2130)), true);

    private AutopilotChrome(final Palette<Colours> palette, final boolean dark) {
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
    public int titleHeight(final boolean about) {
        return about ? TITLE_OF_TWO : TITLE;
    }

    @Override
    public int titleIcon() {
        return TITLE_ICON;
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
        return AutopilotArt.colours(this.dark).line();
    }

    @Override
    public int panelFill(final OsSkin skin) {
        return AutopilotArt.colours(this.dark).card();
    }

    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        final AutopilotPen pen = this.pen(g);
        pen.ground(x, y, w, h);
        pen.frame(x, y, w, h, pen.colours().paneEdge(), ShellPen.THIN);
        Grounds.declare(g, x, y, x + w, y + h, skin.windowBg());
    }

    @Override
    public void titleBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                         final boolean active, final int left, final int right) {
        final AutopilotPen pen = this.pen(g);
        final int ground = active ? pen.colours().pane() : this.palette.get().behind();
        pen.fall(x + ShellPen.THIN, y + ShellPen.THIN, w - 2 * ShellPen.THIN, h - ShellPen.THIN, ground, ground);
        pen.rule(x + ShellPen.THIN, y + h - ShellPen.THIN, w - 2 * ShellPen.THIN);
        if (active) {
            pen.line(x, y, w, ShellPen.EDGE);
        }
        Grounds.declare(g, x, y, x + w, y + h, ground);
    }

    /** The program's picture, its name in heavy letters and, on a taller bar, what the window is about under it. */
    @Override
    public boolean title(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                         final String title, final String about, @Nullable final ResourceLocation icon,
                         final String icons, final boolean active) {
        final AutopilotPen pen = this.pen(g);
        final boolean two = !about.isEmpty();
        final int tall = this.titleHeight(two);
        if (icon != null) {
            pen.icon(icon, icons, x + ICON_X, y + (tall - TITLE_ICON) / 2.0F + ShellPen.THIN, TITLE_ICON);
        }
        final float room = w - WORDS_X - BUTTONS;
        final float top = two ? y + 5 : y + (tall - WORDS_TALL) / 2 + ShellPen.THIN;
        pen.bold(pen.cutBold(title, room, ShellPen.SMALL), x + WORDS_X, top, active ? pen.ink() : pen.dim(),
                ShellPen.SMALL);
        if (two) {
            pen.text(pen.cut(about, room, ShellPen.SMALL), x + WORDS_X, y + SECOND_LINE, pen.dim(), ShellPen.SMALL);
        }
        return true;
    }

    @Override
    public void control(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int bw, final int bh, final OsSkin.Control control, final boolean hovered,
                        final boolean pressed) {
        final Colours c = this.palette.get();
        final AutopilotPen pen = this.pen(g);
        final boolean closes = control == OsSkin.Control.CLOSE;
        final boolean lit = hovered || pressed;
        if (lit) {
            pen.rect(x - 1, y - 1, bw + 2, bh + 2, closes ? pressed ? c.closePressed() : c.closeHover()
                    : pressed ? c.pressed() : c.hover());
        }
        pen.glyphMid(switch (control) {
            case MINIMIZE -> MINUS;
            case MAXIMIZE -> SQUARE;
            case RESTORE -> TWO;
            case CLOSE -> CROSS;
        }, x + bw / 2.0F, y + bh / 2.0F, closes && lit ? c.closeGlyph() : pen.dim());
    }

    @Override
    public void panel(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h) {
        this.pen(g).card(x, y, w, h, false);
        Grounds.declare(g, x, y, x + w, y + h, this.panelFill(skin));
    }

    @Override
    public void button(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                       final boolean hovered, final boolean pressed, final boolean primary) {
        final AutopilotPen pen = this.pen(g);
        pen.buttonFace(x, y, w, h, primary, hovered, pressed);
        Grounds.declare(g, x, y, x + w, y + h, primary ? pen.colours().mineFrom() : hovered || pressed ? pen.pale()
                : pen.colours().card());
    }

    @Override
    public int buttonText(final OsSkin skin, final boolean primary) {
        return primary ? AutopilotArt.colours(this.dark).mineText() : skin.text();
    }

    @Override
    public void field(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        final AutopilotPen pen = this.pen(g);
        pen.frame(x, y, w, h, pen.colours().paneEdge(), ShellPen.THIN);
        if (focused) {
            pen.line(x, y + h - ShellPen.EDGE, w, ShellPen.EDGE);
        }
    }

    @Override
    public void tab(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                    final boolean active) {
        if (active) {
            this.pen(g).line(x, y + h - ShellPen.EDGE, w, ShellPen.EDGE);
        }
    }

    @Override
    public int tabText(final OsSkin skin, final boolean active) {
        return active ? skin.accent() : skin.dim();
    }

    @Override
    public boolean selectionBar() {
        return true;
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
        this.pen(g).rule(x, y, w);
    }

    private AutopilotPen pen(final GuiGraphics g) {
        return new AutopilotPen(g, Minecraft.getInstance().font, this.dark, null, -1, -1);
    }

    /**
     * The colours of Frames 12's windows beside Autopilot's own.
     *
     * @param behind       the bar of a window behind
     * @param hover        a button of the bar under the pointer
     * @param pressed      and pressed
     * @param closePressed the close button pressed
     * @param closeHover   and under the pointer
     * @param closeGlyph   its mark then
     * @param thumb        a scroll bar's thumb
     * @param status       a status bar
     */
    record Colours(int behind, int hover, int pressed, int closePressed, int closeHover, int closeGlyph, int thumb,
                   int status) {
    }
}
