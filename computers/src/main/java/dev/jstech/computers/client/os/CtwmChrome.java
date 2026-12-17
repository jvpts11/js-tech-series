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
 * CTWM, NetBSD's window manager (computers/docs/design/operating-systems.md), as the approved picture draws it: a black
 * outline round each window, its title bar orange while it has the focus and grey when not, the title at the left after
 * the iconify button, and the resize button at the right, both white boxes outlined in black.
 */
@PaletteHolder
final class CtwmChrome implements IFormChrome {

    private final Palette<Colours> palette;

    static final CtwmChrome INSTANCE = new CtwmChrome(Palettes.declare(JsComputers.MODID, "chrome/ctwm",
            new Colours(0xFFC4C4C4, 0xFFF08A20, 0xFFE0E0E0, 0xFFFFFFFF, 0xFF000000, 0xFF1C2C40)));

    private CtwmChrome(final Palette<Colours> palette) {
        this.palette = palette;
    }

    @Override
    public OsSkin.Form form() {
        return OsSkin.Form.CTWM;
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
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, this.palette.get().line());
        Grounds.fill(g, x, y, x + w, y + h, skin.windowBg());
    }

    @Override
    public void titleBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                         final boolean active, final int left, final int right) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, active ? c.title() : c.idle());
        g.fill(x, y + h - 1, x + w, y + h, c.line());
    }

    @Override
    public void control(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int bw, final int bh, final OsSkin.Control control, final boolean hovered,
                        final boolean pressed) {
        final Colours c = this.palette.get();
        final int size = Math.min(bw, bh) - 2;
        final int bx = x + (bw - size) / 2;
        final int by = y + (bh - size) / 2;
        g.fill(bx, by, bx + size, by + size, pressed ? c.idle() : c.box());
        outline(g, bx, by, size, size, c.line());
        // CTWM's iconify button is empty; its resize button carries a small corner, and closing has its own box.
        if (control == OsSkin.Control.MAXIMIZE || control == OsSkin.Control.RESTORE) {
            g.fill(bx + 2, by + 2, bx + size - 2, by + 3, c.line());
            g.fill(bx + size - 3, by + 2, bx + size - 2, by + size - 2, c.line());
        } else if (control == OsSkin.Control.CLOSE) {
            g.fill(bx + 2, by + size / 2, bx + size - 2, by + size / 2 + 1, c.line());
        }
    }

    @Override
    public void panel(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, c.face());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void button(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                       final boolean hovered, final boolean pressed, final boolean primary) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, pressed ? c.idle() : c.box());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void field(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        outline(g, x, y, w, h, this.palette.get().line());
    }

    @Override
    public void tab(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                    final boolean active) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, active ? c.title() : c.idle());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void scrollThumb(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        final Colours c = this.palette.get();
        g.fill(x, y, x + w, y + h, c.idle());
        outline(g, x, y, w, h, c.line());
    }

    @Override
    public void statusBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                          final int h) {
        final Colours c = this.palette.get();
        Grounds.fill(g, x, y, x + w, y + h, c.face());
        g.fill(x, y, x + w, y + 1, c.line());
    }

    /** CTWM's hard shadow, as the approved picture throws it. */
    @Override
    public int shadowSpread() {
        return 3;
    }

    @Override
    public int shadowStrength() {
        return 0x50;
    }

    private static void outline(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                final int ink) {
        g.fill(x, y, x + w, y + 1, ink);
        g.fill(x, y + h - 1, x + w, y + h, ink);
        g.fill(x, y, x + 1, y + h, ink);
        g.fill(x + w - 1, y, x + w, y + h, ink);
    }

    /**
     * CTWM's colours.
     *
     * @param face   the grey of its panels
     * @param title  the title bar of the window with the focus
     * @param idle   the title bar of the others, and a pressed button
     * @param box    a button's white box
     * @param line   the black of the outlines
     * @param shadow the shadow a window throws on the root
     */
    public record Colours(int face, int title, int idle, int box, int line, int shadow) {
    }
}
