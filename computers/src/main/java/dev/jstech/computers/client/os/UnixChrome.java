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
 * The windows of GNOME, KDE Plasma and Cinnamon from the Standard on, in the colours of their theme: GNOME's tall
 * header with its name in the middle and its one button, Plasma's short bar with the program's icon and three marks,
 * and Cinnamon's dark one with three little squares. On the Exa each is of glass, a run of light along the top of the
 * one in front. What the controls inside a window look like goes by the same desktop.
 */
@PaletteHolder
final class UnixChrome implements IFormChrome {

    private final UnixInk ink;
    private final UnixMenu menu;

    /** How tall each desktop's bar is. */
    private static final int GNOME_BAR = 22;
    private static final int PLASMA_BAR = 17;
    private static final int CINNAMON_BAR = 16;
    private static final float ICON = 10.67F;
    /* What a title leaves clear at each end of the bar, so it stays in the middle. */
    private static final int ENDS = 50;
    private static final int BUTTON_FACE = 0;
    private static final String[] MINUS = {".....", ".....", ".....", ".....", "XXXXX"};
    private static final String[] SQUARE = {"XXXXX", "X...X", "X...X", "X...X", "XXXXX"};
    private static final String[] TWO = {".XXXX", "XXXXX", "X..XX", "X..XX", "XXXX."};
    private static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};
    private static final String[] DOWN = {"X...X", ".X.X.", "..X.."};
    private static final String[] UP = {"..X..", ".X.X.", "X...X"};
    private static final String[] DIAMOND = {"..X..", ".X.X.", "X...X", ".X.X.", "..X.."};

    /** What the three share that is no theme's: {@code jsc:chrome/unix}. */
    private static final Palette<Shades> SHADES = Palettes.declare(JsComputers.MODID, "chrome/unix",
            new Shades(0x58000000, 0xFF4C4C4C, 0xFFFFFFFF, 0xFFE81123, 0x1A000000, 0x2EFFFFFF));

    /**
     * @param ink  what the desktop is drawn in
     * @param menu how its menus are drawn
     */
    UnixChrome(final UnixInk ink, final UnixMenu menu) {
        this.ink = ink;
        this.menu = menu;
    }

    UnixMenu menu() {
        return this.menu;
    }

    UnixInk ink() {
        return this.ink;
    }

    @Override
    public OsSkin.Form form() {
        return OsSkin.Form.FLAT;
    }

    @Override
    public boolean dark() {
        return this.ink.dark();
    }

    @Override
    public int titleHeight() {
        return switch (this.ink.desk()) {
            case GNOME -> GNOME_BAR;
            case PLASMA -> PLASMA_BAR;
            case CINNAMON -> CINNAMON_BAR;
        };
    }

    @Override
    public OsSkin.Controls controls() {
        return switch (this.ink.desk()) {
            // Ubuntu kept the three buttons GNOME had given up.
            case GNOME -> this.ink.ubuntu() ? OsSkin.Controls.WIDE : OsSkin.Controls.CLOSE_RIGHT;
            case PLASMA -> OsSkin.Controls.WIDE;
            case CINNAMON -> OsSkin.Controls.SNUG;
        };
    }

    @Override
    public boolean titleCentered() {
        return true;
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
        return this.colours().line();
    }

    @Override
    public int panelFill(final OsSkin skin) {
        return this.ink.glass() ? PagePen.mix(this.colours().solid(), this.colours().ink(), 0.05)
                : this.ink.dark() ? this.colours().card() : this.colours().view();
    }

    /** The whole window is one plate; its program's page is laid on it by the program. */
    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        this.windowFrame(g, skin, x, y, w, h, 0, 0);
    }

    @Override
    public void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h, final int titleH, final int inset) {
        final UnixPen pen = this.pen(g);
        if (titleH > 0) {
            pen.plate(x, y, w, titleH, this.colours().head());
        }
        pen.rect(x, y + titleH, w, h - titleH, skin.windowBg());
        Grounds.declare(g, x, y, x + w, y + h, skin.windowBg());
    }

    @Override
    public void titleBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                         final boolean active, final int left, final int right) {
        final UnixPen pen = this.pen(g);
        final UnixInk.Colours c = this.colours();
        if (!this.ink.glass()) {
            pen.fall(x, y, w, h, c.head(), c.head2());
        }
        final boolean lined = this.ink.desk() == UnixInk.Desk.PLASMA && active && !this.ink.glass();
        if (this.ink.desk() != UnixInk.Desk.CINNAMON || this.ink.glass()) {
            pen.rect(x, y + h - UnixPen.THIN, w, UnixPen.THIN, lined ? c.accent()
                    : this.flatHead() ? c.head2() : c.line());
        }
        Grounds.declare(g, x, y, x + w, y + h, c.head());
    }

    /** Each writes a window's name in its own hand: GNOME and Cinnamon heavy, Plasma plain beside the icon. */
    @Override
    public boolean title(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                         final String title, final String about, @Nullable final ResourceLocation icon,
                         final String icons, final boolean active) {
        final UnixPen pen = this.pen(g);
        final UnixInk.Colours c = this.colours();
        final int inkNow = active ? c.headInk() : PagePen.mix(c.headInk(), c.head(), 0.42);
        final String shown = pen.cut(title, w - 2 * ENDS, UnixPen.SMALL);
        final float top = y + (this.titleHeight() - 6.4F) / 2;
        if (this.ink.desk() == UnixInk.Desk.PLASMA) {
            if (icon != null) {
                pen.icon(icon, icons, x + 5, y + 2.67F, ICON);
            }
            pen.textMid(shown, x + w / 2.0F, top, inkNow, UnixPen.SMALL);
        } else {
            pen.boldMid(shown, x + w / 2.0F, top, inkNow, UnixPen.SMALL);
        }
        return true;
    }

    @Override
    public void windowEdge(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                           final boolean active) {
        final UnixPen pen = this.pen(g);
        if (this.ink.desk() != UnixInk.Desk.CINNAMON || this.ink.glass()) {
            pen.frame(x, y, w, h, this.colours().line(), UnixPen.THIN);
        }
        if (active && this.ink.glass()) {
            pen.light(x, y - UnixPen.THIN, w, UnixPen.EDGE);
        }
    }

    @Override
    public void control(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                        final int bw, final int bh, final OsSkin.Control control, final boolean hovered,
                        final boolean pressed) {
        final UnixPen pen = this.pen(g);
        final UnixInk.Colours c = this.colours();
        final Shades s = SHADES.get();
        final boolean closes = control == OsSkin.Control.CLOSE;
        int face = BUTTON_FACE;
        int mark = c.headInk();
        String[] shape = switch (control) {
            case MINIMIZE -> MINUS;
            case MAXIMIZE -> SQUARE;
            case RESTORE -> TWO;
            case CLOSE -> CROSS;
        };
        switch (this.ink.desk()) {
            case PLASMA -> {
                shape = switch (control) {
                    case MINIMIZE -> DOWN;
                    case MAXIMIZE -> UP;
                    case RESTORE -> DIAMOND;
                    case CLOSE -> CROSS;
                };
                if (closes && hovered) {
                    face = s.closing();
                    mark = s.mark();
                }
            }
            case GNOME -> {
                if (closes && this.ink.ubuntu()) {
                    face = c.accent();
                    mark = s.mark();
                } else if (this.ink.face() != UnixInk.Face.STANDARD) {
                    face = c.card();
                }
            }
            case CINNAMON -> {
                final boolean filled = closes && !this.ink.glass();
                face = filled ? c.accent() : this.ink.glass() ? c.card() : s.square();
                mark = closes && this.ink.glass() ? c.accent() : filled ? UnixInk.onColour(c.accent()) : s.mark();
            }
        }
        if (face != BUTTON_FACE) {
            pen.rect(x, y, bw, bh, face);
        }
        if (hovered || pressed) {
            final boolean light = UnixInk.onColour(c.head()) != s.mark();
            pen.rect(x, y, bw, bh, light ? s.under() : s.over());
            if (pressed) {
                pen.rect(x, y, bw, bh, light ? s.under() : s.over());
            }
        }
        pen.glyphMid(shape, x + bw / 2.0F, y + bh / 2.0F, mark);
    }

    @Override
    public void panel(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h) {
        Grounds.fill(g, x, y, x + w, y + h, this.panelFill(skin));
        this.pen(g).frame(x, y, w, h, this.colours().line(), UnixPen.THIN);
    }

    @Override
    public void button(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                       final boolean hovered, final boolean pressed, final boolean primary) {
        final UnixPen pen = this.pen(g);
        final UnixInk.Colours c = this.colours();
        if (primary) {
            pen.light(x, y, w, h);
            Grounds.declare(g, x, y, x + w, y + h, c.accent());
            if (hovered || pressed) {
                pen.rect(x, y, w, h, SHADES.get().over());
            }
            return;
        }
        final int face = this.buttonFace(skin);
        final int shown = pressed ? PagePen.mix(face, c.ink(), 0.16) : hovered ? PagePen.mix(face, c.ink(), 0.07)
                : face;
        Grounds.fill(g, x, y, x + w, y + h, shown);
        // GNOME's flat buttons have no edge from the Advanced on, nor Cinnamon's; Plasma's lights under the pointer.
        final boolean edged = this.ink.desk() == UnixInk.Desk.PLASMA || this.ink.glass()
                || this.ink.desk() == UnixInk.Desk.GNOME && this.ink.face() == UnixInk.Face.STANDARD;
        if (edged) {
            pen.frame(x, y, w, h, hovered && this.ink.desk() == UnixInk.Desk.PLASMA ? c.accent() : c.line(),
                    UnixPen.THIN);
        }
    }

    @Override
    public int buttonText(final OsSkin skin, final boolean primary) {
        return primary ? this.ink.onAccent() : skin.text();
    }

    @Override
    public void field(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                      final boolean focused) {
        this.pen(g).frame(x, y, w, h, focused ? this.colours().accent() : this.colours().line(), UnixPen.THIN);
    }

    @Override
    public void tab(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                    final boolean active) {
        final UnixPen pen = this.pen(g);
        if (!active) {
            return;
        }
        // Plasma lights a tab along its top, GNOME under its words, Cinnamon raises it.
        switch (this.ink.desk()) {
            case PLASMA -> pen.light(x, y, w, UnixPen.EDGE);
            case GNOME -> pen.light(x, y + h - UnixPen.EDGE, w, UnixPen.EDGE);
            case CINNAMON -> {
                pen.frame(x, y, w, h, this.colours().line(), UnixPen.THIN);
                pen.light(x, y + h - UnixPen.EDGE, w, UnixPen.EDGE);
            }
        }
    }

    @Override
    public int tabText(final OsSkin skin, final boolean active) {
        return active ? skin.text() : skin.dim();
    }

    @Override
    public void scrollThumb(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h) {
        g.fill(x + 1, y, x + w - 1, y + h, PagePen.mix(skin.windowBg(), this.colours().ink(), 0.36));
    }

    @Override
    public void statusBar(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                          final int h) {
        final int ground = this.ink.glass() ? skin.windowBg()
                : this.ink.desk() == UnixInk.Desk.CINNAMON ? this.colours().win2() : this.colours().win();
        Grounds.fill(g, x, y, x + w, y + h, ground);
        this.pen(g).rect(x, y, w, UnixPen.THIN, this.colours().line());
    }

    private int buttonFace(final OsSkin skin) {
        final UnixInk.Colours c = this.colours();
        return this.ink.glass() ? PagePen.mix(skin.windowBg(), c.ink(), 0.09)
                : this.ink.desk() == UnixInk.Desk.PLASMA ? PagePen.mix(c.win(), c.view(), 0.5) : c.card();
    }

    /* GNOME's header from the Advanced on runs into the page under it, with no line between them. */
    private boolean flatHead() {
        return this.ink.desk() == UnixInk.Desk.GNOME && this.ink.face() == UnixInk.Face.ADVANCED;
    }

    private UnixInk.Colours colours() {
        return this.ink.colours();
    }

    /* A pen for the shapes alone: a window's own frame is pressed on through the window. */
    private UnixPen pen(final GuiGraphics g) {
        return new UnixPen(g, Minecraft.getInstance().font, this.ink, null, 0, 0);
    }

    /**
     * What is no theme's.
     *
     * @param shadow  a plate's shadow
     * @param square  Cinnamon's buttons on its dark bar
     * @param mark    the marks on a filled button
     * @param closing Plasma's close button under the pointer
     * @param under   what a button on a light bar takes under the pointer
     * @param over    the same on a dark one
     */
    private record Shades(int shadow, int square, int mark, int closing, int under, int over) {
    }
}
