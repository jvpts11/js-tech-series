/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * How one {@link OsSkin.Form} draws a window and the controls in it: its shapes, and the colours of its own palette
 * for the parts every skin of that form shares. What differs from one skin of the form to the next (the window's
 * ground, its text, its accent) the chrome asks of the skin it is drawing for.
 *
 * <p>Each form is a design of its own, not a recolour of another, so each is its own class; the defaults here are
 * what most of them do.
 */
sealed interface IFormChrome permits BevelChrome, LunaChrome, AeroChrome, MetroChrome, FlatChrome, Kde2Chrome,
        Gnome1Chrome, OxygenChrome, ClearlooksChrome, MotifFormChrome, QuinceChrome, PlayerChrome, OpenLookChrome,
        CtwmChrome, DroidixChrome, UnixChrome, AutopilotChrome {

    /** The form this chrome draws. */
    OsSkin.Form form();

    /** A 1px border or separator for panels and bands. */
    int edge(OsSkin skin);

    /** The fill of a content panel. */
    int panelFill(OsSkin skin);

    /** The title bar, lit when the window has focus; {@code left} and {@code right} are what its buttons take. */
    void titleBar(GuiGraphics g, OsSkin skin, int x, int y, int w, int h, boolean active, int left, int right);

    /** One button of a title bar, with its mark, and a pressed state so a click reads. */
    void control(GuiGraphics g, Font font, OsSkin skin, int x, int y, int bw, int bh, OsSkin.Control control,
                 boolean hovered, boolean pressed);

    /** A group panel. */
    void panel(GuiGraphics g, OsSkin skin, int x, int y, int w, int h);

    /** A push button's face; its label is written over it in {@link #buttonText}. */
    void button(GuiGraphics g, OsSkin skin, int x, int y, int w, int h, boolean hovered, boolean pressed,
                boolean primary);

    /** The border of a text field, over the field's ground. */
    void field(GuiGraphics g, OsSkin skin, int x, int y, int w, int h, boolean focused);

    /** A tab's face; its label is written over it in {@link #tabText}. */
    void tab(GuiGraphics g, OsSkin skin, int x, int y, int w, int h, boolean active);

    /** A scrollbar thumb. */
    void scrollThumb(GuiGraphics g, OsSkin skin, int x, int y, int w, int h);

    /** A status or footer bar. */
    void statusBar(GuiGraphics g, OsSkin skin, int x, int y, int w, int h);

    /** A window's body and its border, with the skin's rounding. Rounded corner pixels are left unpainted. */
    default void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                             final int h) {
        final int t = frameThickness();
        ChromeShapes.roundedRect(g, x - t, y - t, w + t * 2, h + t * 2, skin.windowBorder(), skin.topRadius(),
                skin.bottomRadius());
        ChromeShapes.roundedRect(g, x, y, w, h, skin.windowBg(), skin.topRadius(), skin.bottomRadius());
    }

    /**
     * The same for a window that has a title bar {@code titleH} tall and keeps its content {@code inset} in from its
     * edges. Only a form whose frame is glass needs to know: it leaves the title and the margins for the glass. Every
     * other form draws the window as above, and its title bar over it.
     */
    default void windowFrame(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                             final int h, final int titleH, final int inset) {
        windowFrame(g, skin, x, y, w, h);
    }

    /**
     * Whatever a form lays behind a title's words, {@code textW} wide from {@code x}, on a bar whose words start at
     * {@code y}: nothing for most, a white glow on glass.
     */
    default void titleGlow(final GuiGraphics g, final int x, final int y, final int textW) {
        // Most forms write the title straight on their bar.
    }

    /**
     * Writes the window's name on its bar, {@code w} wide from ({@code x}, {@code y}), for a form with a hand of its
     * own for it, with the program's {@code icon} from the set {@code icons} where it has one there and, on a form that
     * says what a window is {@code about} under its name, those words. False for most, whose names are written alike.
     */
    default boolean title(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                          final String title, final String about, @Nullable final ResourceLocation icon,
                          final String icons, final boolean active) {
        return false;
    }

    /** Whether this is a dark variant of its form; only the flat form has one. */
    default boolean dark() {
        return false;
    }

    /** What a button's label is written in. */
    default int buttonText(final OsSkin skin, final boolean primary) {
        return skin.text();
    }

    /** What a tab's label is written in. */
    default int tabText(final OsSkin skin, final boolean active) {
        return skin.text();
    }

    /** Whether a selected list row carries a bar of the accent down its left side. */
    default boolean selectionBar() {
        return false;
    }

    /** Whether a progress bar fills in separate blocks on a white field, as Frames XP's do, rather than in one run. */
    default boolean blockProgress() {
        return false;
    }

    /** The thickness of the window frame in pixels. */
    default int frameThickness() {
        return 1;
    }

    /**
     * How near its edges a window's program may be drawn without covering what this form draws of the frame inside
     * them: the line round the window in front, and the corners of one that rounds them.
     */
    default int leastInset(final OsSkin skin) {
        return skin.bottomRadius() > 0 ? 2 : 1;
    }

    /** Whether a window title is centred on its bar. */
    default boolean titleCentered() {
        return false;
    }

    /** Whether a window's one way out sits at the left end of its bar, with minimise and maximise at the right. */
    default boolean menuAtLeft() {
        return false;
    }

    /** Where a window's buttons stand: Motif's menu at the left, everyone else's three at the right. */
    default OsSkin.Controls controls() {
        return menuAtLeft() ? OsSkin.Controls.MENU_LEFT : OsSkin.Controls.RIGHT;
    }

    /** Whether the window in front carries an outline in the accent, so which one is typed into reads at a glance. */
    default boolean focusOutline() {
        return true;
    }

    /** How many pixels a window's shadow reaches past it. */
    default int shadowSpread() {
        return 5;
    }

    /** How dark each layer of a window's shadow is, as an alpha. */
    default int shadowStrength() {
        return 0x12;
    }

    /** How tall a window's title bar is. */
    default int titleHeight() {
        return DesktopWindow.TITLE_H;
    }

    /** The same for a window that says what it is {@code about}, which one form writes under its name. */
    default int titleHeight(final boolean about) {
        return titleHeight();
    }

    /** How large the program's icon is on the bar. */
    default int titleIcon() {
        return DesktopWindow.ICON;
    }

    /** Whether a window's name on its bar, with an arrow after it, opens a menu of what may be done with it. */
    default boolean titleMenu() {
        return false;
    }

    /** Whether a window has a mark in its corner to be stretched by. */
    default boolean grip() {
        return true;
    }

    /** What is drawn round a window once its program has been: nothing for most, whose frame is under it. */
    default void windowEdge(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w, final int h,
                            final boolean active) {
        // Most forms draw their whole frame before the program.
    }
}
