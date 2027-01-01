/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.api.client.ISkin;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.IMenuLook;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio's own look inside the window its system frames: a pale ground, a band for its tools, the editor's
 * white, the Solution Explorer and the dock on grounds of their own, and violet for what is in hand and for the bar
 * at its foot. The dialogs and the menus it opens are the system's.
 */
@PaletteHolder
final class StudioSkin implements ISkin {

    private final OsSkin system;
    private final Palette<Colours> palette;
    /* From where down the tabs are the dock's, whose mark is under them; the ones over it are the open files'. */
    private int dockTop = Integer.MAX_VALUE;

    private static final Palette<Colours> DAY = Palettes.declare(JsComputers.MODID, "editor/studio_look",
            new Colours(0xFFF5F6FA, 0xFFECEEF5, 0xFFF0F1F7, 0xFFFBFBFE, 0xFFC0C4D2, 0xFFFFFFFF, 0xFF202434,
                    0xFF6B7488, 0xFF7A4AD8, 0xFFE4E6F0, 0xFFDCD2F5, 0xFF202434, 0xFFFFFFFF, 0xFFE8E0F8, 0xFFB4B9C8,
                    0xFF2A9A4A, 0xFFCDD1E2, 0xFF8F96B0, 0xFFDDDAEE, 0xFFC6CADA));
    private static final Palette<Colours> NIGHT = Palettes.declare(JsComputers.MODID, "editor/studio_look_dark",
            new Colours(0xFF242530, 0xFF2C2E3A, 0xFF272934, 0xFF1F2029, 0xFF43475A, 0xFF1B1C24, 0xFFE2E5EF,
                    0xFF99A0B4, 0xFF7F55D6, 0xFF34374A, 0xFF493E70, 0xFFF2F3FA, 0xFFFFFFFF, 0xFFE8E0F8, 0xFF585D73,
                    0xFF4CC070, 0xFF13141A, 0xFF5D637C, 0xFF3A3654, 0xFF3F4356));

    /** How tall the bar with a tool window's name is, its foot's line with it. */
    static final int TOOL_HEAD = 12;
    /** How far apart the studio's panels stand, the ground between them darker than any of them. */
    static final int GAP = 3;
    private static final int TOOL_WORDS = 5;
    private static final float SMALL = ShellPen.SMALL;
    private static final String[] TRIANGLE = {"X....", "XXX..", "XXXXX", "XXX..", "X...."};
    private static final String[] CHEVRON = {"X...X", ".X.X.", "..X.."};

    StudioSkin(final OsSkin system) {
        this.system = system;
        this.palette = system.isDark() ? NIGHT : DAY;
    }

    /** The system's own look, for what the studio opens over itself. */
    OsSkin system() {
        return this.system;
    }

    boolean isDark() {
        return this.system.isDark();
    }

    /** The dock's tabs start at {@code y}: those over it are the open files'. */
    void dockFrom(final int y) {
        this.dockTop = y;
    }

    Colours colours() {
        return this.palette.get();
    }

    @Override
    public int text() {
        return this.colours().ink();
    }

    @Override
    public int dim() {
        return this.colours().dim();
    }

    @Override
    public int accent() {
        return this.colours().accent();
    }

    @Override
    public int edge() {
        return this.colours().line();
    }

    @Override
    public int windowBg() {
        return this.colours().ground();
    }

    @Override
    public int panelBg() {
        return this.colours().ground();
    }

    @Override
    public int fieldBg() {
        return this.colours().field();
    }

    @Override
    public int listHover() {
        return this.colours().hover();
    }

    @Override
    public int listRowText(final boolean selected) {
        return selected ? this.colours().pickedInk() : this.colours().ink();
    }

    @Override
    public int buttonText(final boolean primary) {
        return primary ? this.colours().onAccent() : this.colours().ink();
    }

    @Override
    public void panel(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.fill(x, y, x + w, y + h, this.colours().ground());
    }

    @Override
    public void button(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                       final String label, final boolean hovered, final boolean pressed, final boolean primary) {
        final Colours c = this.colours();
        g.fill(x, y, x + w, y + h, primary ? c.accent() : pressed ? c.picked() : hovered ? c.hover() : c.field());
        if (!primary || hovered) {
            Draw.outline(g, x, y, w, h, primary ? c.onAccent() : hovered ? c.accent() : c.line());
        }
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        pen.textMid(label, x + w / 2.0F, y + (h - 8 * SMALL) / 2.0F, this.buttonText(primary), SMALL);
    }

    /**
     * A tool window at the studio's side: its own ground framed all round, and its name on a bar at its top, where
     * {@code keys} pixels are left at the end for what the bar does.
     */
    void tool(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
              final String name, final int keys) {
        final Colours c = this.colours();
        g.fill(x, y, x + w, y + h, c.side());
        g.fill(x, y, x + w, y + TOOL_HEAD - 1, c.head());
        g.fill(x, y + TOOL_HEAD - 1, x + w, y + TOOL_HEAD, c.frame());
        Draw.outline(g, x, y, w, h, c.frame());
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        pen.bold(pen.cutBold(name, w - 2 * TOOL_WORDS - keys, SMALL), x + TOOL_WORDS,
                y + (TOOL_HEAD - 8 * SMALL) / 2.0F, c.ink(), SMALL);
    }

    /** What starts a program: the button's words after a green triangle, as they stand in a studio's toolbar. */
    static void start(final GuiGraphics g, final Font font, final StudioSkin skin, final int x, final int y,
                      final int w, final int h, final String label, final boolean lit, final boolean pressed) {
        final Colours c = skin.colours();
        g.fill(x, y, x + w, y + h, pressed ? c.picked() : lit ? c.hover() : c.field());
        Draw.outline(g, x, y, w, h, lit ? c.accent() : c.line());
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        pen.glyph(TRIANGLE, x + 5, y + (h - TRIANGLE.length) / 2.0F, c.go(), 1.0F);
        pen.text(label, x + 13, y + (h - 8 * SMALL) / 2.0F, c.ink(), SMALL);
    }

    @Override
    public void dropdown(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                         final String label, final boolean open, final boolean hovered) {
        this.field(g, x, y, w, h, open || hovered);
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        pen.text(pen.cut(label, w - 17, SMALL), x + 5, y + (h - 8 * SMALL) / 2.0F, this.text(), SMALL);
        pen.glyphMid(CHEVRON, x + w - 7, y + h / 2.0F, this.dim());
    }

    @Override
    public void field(final GuiGraphics g, final int x, final int y, final int w, final int h, final boolean focused) {
        final Colours c = this.colours();
        g.fill(x, y, x + w, y + h, c.field());
        Draw.outline(g, x, y, w, h, focused ? c.accent() : c.line());
    }

    /**
     * An open file's tab stands out of the band on the editor's own ground, with a violet line over the one in front;
     * the dock's are words on its ground, the one in front with the line under it.
     */
    @Override
    public void tab(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                    final String label, final boolean active) {
        final Colours c = this.colours();
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final boolean docked = y >= this.dockTop;
        if (docked) {
            if (active) {
                pen.rect(x + 3, y + h - 1.33F, w - 6, 1.33F, c.accent());
            }
        } else if (active) {
            g.fill(x, y, x + w, y + h, c.field());
            pen.rect(x, y, w, 1.33F, c.accent());
        }
        pen.textMid(label, x + w / 2.0F, y + (h - 8 * SMALL) / 2.0F, active ? c.ink() : c.dim(), SMALL);
    }

    @Override
    public void listRow(final GuiGraphics g, final int x, final int y, final int w, final int h, final boolean hovered,
                        final boolean selected) {
        if (selected || hovered) {
            g.fill(x, y, x + w, y + h, selected ? this.colours().picked() : this.colours().hover());
        }
    }

    @Override
    public void scrollThumb(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.fill(x, y, x + w, y + h, this.colours().thumb());
    }

    @Override
    public void statusBar(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        g.fill(x, y, x + w, y + h, this.colours().accent());
    }

    @Override
    public void windowFrame(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        this.system.windowFrame(g, x, y, w, h);
    }

    @Override
    @Nullable
    public IMenuLook menus() {
        return this.system.menus();
    }

    /**
     * The studio's colours, {@code jsc:editor/studio_look} and its dark twin: the ground, the tools' band, the Solution
     * Explorer's ground and the dock's, the lines, the editor's ground, the words and the quiet ones, the violet of
     * what is in hand, the row under the pointer, the row picked and its words, the words on the violet and the quiet
     * ones there, a scroll bar's thumb, the triangle of what starts a program, the ground between the panels, a
     * panel's frame, the bar with a tool window's name, and the lines down a tree's branches.
     */
    record Colours(int ground, int band, int side, int dock, int line, int field, int ink, int dim, int accent,
                   int hover, int picked, int pickedInk, int onAccent, int onAccentDim, int thumb, int go, int between,
                   int frame, int head, int guide) {
    }
}
