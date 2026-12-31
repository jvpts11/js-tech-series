/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A modal panel floating over a program's content: it dims what is behind it, draws a frame and a title,
 * lays its children out through a layouter each frame, and takes every click while it is open. A click
 * outside it or Escape closes it.
 *
 * <p>Where the program is drawn {@link #hosted} by something with windows, a desktop, the popup has a window of its own
 * there instead: it neither dims nor frames anything, and what was its title's room lies under the window's own bar.
 */
public class Popup extends Panel {

    private static final int TITLE_X = 5;
    private static final int TITLE_Y = 4;
    private static final int MARGIN = 16;
    /* What of the popup its title takes, which a window's own bar has instead. */
    private static final int HEAD = 12;
    @Nullable
    private static IHost host;

    private final Supplier<String> title;
    private int preferredWidth;
    private int preferredHeight;
    private int dim = ComponentPalette.get().popupDim();
    private Consumer<Popup> layouter = popup -> { };
    private Runnable onClose = () -> { };
    private boolean closeOnOutsideClick = true;
    private boolean open;
    /* Whether the popup has just opened and its field to fill has yet to be given the keyboard. */
    private boolean focusPending;
    /* Where it sits while it has a window of its own: left, top, width and height; null while it has none. */
    private int @Nullable [] seat;

    public Popup(final String title, final int preferredWidth, final int preferredHeight) {
        this(() -> title, preferredWidth, preferredHeight);
    }

    public Popup(final Supplier<String> title, final int preferredWidth, final int preferredHeight) {
        this.title = title;
        this.preferredWidth = preferredWidth;
        this.preferredHeight = preferredHeight;
    }

    /** What gives a popup a window of its own: told of each one its program draws, which it then draws itself. */
    @ApiStatus.Experimental
    public interface IHost {

        /** The program has {@code popup} open, and drew it through {@code ctx}. */
        void show(Popup popup, UiContext ctx);
    }

    /** Draws a program whose popups {@code by} gives windows of their own. */
    @ApiStatus.Experimental
    public static void hosted(final IHost by, final Runnable drawing) {
        final IHost before = host;
        host = by;
        try {
            drawing.run();
        } finally {
            host = before;
        }
    }

    /** How wide what it holds wants a window of its own to be inside. */
    @ApiStatus.Experimental
    public int roomWide() {
        return preferredWidth;
    }

    /** How tall. */
    @ApiStatus.Experimental
    public int roomTall() {
        return preferredHeight - head();
    }

    /** Sits it inside a window of its own, whose content is that rectangle, and draws what it holds. */
    @ApiStatus.Experimental
    public void renderSeated(final GuiGraphics g, final UiContext ctx, final int sx, final int sy, final int sw,
                             final int sh) {
        seat = new int[] {sx, sy - head(), sw, sh + head()};
        placeIn(sx, sy, sw + MARGIN, sh + head() + MARGIN);
        render(g, ctx);
    }

    /** Whether it has a window of its own now, whose bar says its title and closes it. */
    @ApiStatus.Experimental
    public boolean seated() {
        return seat != null;
    }

    /** Takes it out of the window it had. */
    @ApiStatus.Experimental
    public void stand() {
        seat = null;
    }

    /** Places the children inside the popup's bounds; called every frame after the popup is placed. */
    public Popup setLayouter(final Consumer<Popup> value) {
        layouter = value;
        return this;
    }

    /** The size the popup takes when the content rectangle allows it; a popup that grows sets it again. */
    public Popup setPreferredSize(final int width, final int height) {
        preferredWidth = width;
        preferredHeight = height;
        return this;
    }

    /** The colour laid over the content behind the popup. */
    public Popup setDim(final int argb) {
        dim = argb;
        return this;
    }

    /** The title drawn at the top-left, empty when the popup draws its own header. */
    public String title() {
        return title.get();
    }

    public Popup setOnClose(final Runnable action) {
        onClose = action;
        return this;
    }

    public Popup setCloseOnOutsideClick(final boolean value) {
        closeOnOutsideClick = value;
        return this;
    }

    public boolean isOpen() {
        return open;
    }

    /**
     * Opens the popup. Its first field to fill takes the keyboard as soon as the popup is laid out, unless the
     * program hands the keyboard to another of its parts itself: what is typed into a box that has just opened goes
     * into it, with no click on its field first.
     */
    public void open() {
        if (!open) {
            open = true;
            focusPending = true;
        }
    }

    public void close() {
        if (!open) {
            return;
        }
        open = false;
        focus(null);
        onClose.run();
    }

    /** The top of the area below the title, where the children start. */
    public int contentTop() {
        return y() + TITLE_Y + 10;
    }

    /**
     * Centres the popup in the content rectangle, no wider or taller than the rectangle allows, and lays its
     * children out. Called on every modal render, and worth calling right after {@link #open()} so a click
     * that arrives before the first frame already finds the controls in place.
     */
    public void placeIn(final int cx, final int cy, final int cw, final int ch) {
        if (seat != null) {
            setBounds(seat[0], seat[1], seat[2], seat[3]);
        } else {
            final int pw = Math.min(cw - MARGIN, preferredWidth);
            final int ph = Math.min(ch - MARGIN, preferredHeight);
            setBounds(cx + (cw - pw) / 2, cy + (ch - ph) / 2, pw, ph);
        }
        layouter.accept(this);
        if (focusPending) {
            // Only now is it known which of its parts this opening shows.
            focusPending = false;
            if (focusedChild() == null) {
                focusFirstField();
            }
        }
    }

    /**
     * Dims the content rectangle and draws the popup centred in it. The caller decides when: an open popup is
     * drawn in the program's modal pass. Where something gives popups windows of their own, that draws it instead.
     */
    public void renderIn(final GuiGraphics g, final UiContext ctx, final int cx, final int cy, final int cw, final int ch) {
        placeIn(cx, cy, cw, ch);
        if (host != null) {
            host.show(this, ctx);
            return;
        }
        g.fill(cx, cy, cx + cw, cy + ch, dim);
        ScrollGrips.cover(g, cx, cy, cw, ch);
        // Nothing under a dialog is reached while it is open, so what drew under it no longer shapes the pointer.
        PointerShape.begin();
        render(g, ctx);
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        if (seat != null) {
            super.render(g, ctx);
            return;
        }
        ctx.skin().windowFrame(g, x(), y(), width(), height());
        Grounds.fill(g, x() + 1, y() + 1, right() - 1, bottom() - 1, ctx.skin().windowBg());
        final String text = title.get();
        if (!text.isEmpty()) {
            Draw.text(g, ctx.font(), text, x() + TITLE_X, y() + TITLE_Y, ctx.skin().text(), ctx.skin().windowBg());
        }
        super.render(g, ctx);
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (width() == 0 || height() == 0) {
            /*
             * Not laid out yet (opened this very tick): the click can be placed nowhere, and it is not a
             * click outside either.
             */
            return true;
        }
        if (!contains(mx, my)) {
            if (closeOnOutsideClick) {
                close();
            }
            return true;
        }
        super.mouseClicked(mx, my, button);
        return true; // modal: nothing behind the popup gets the click
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        final UiComponent had = focusedChild();
        super.keyPressed(key, scanCode, modifiers);
        /*
         * Enter in a box does what its one highlighted button does, as in every dialog: from a field that starts
         * nothing of its own on Enter, once it has kept what was typed, or with the keyboard on no part at all. A
         * button or a list with the keyboard has taken the key for itself, and a text of several lines for a line.
         */
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (enter && open && (had == null || (had instanceof TextField field && !field.startsOnEnter()))) {
            pressPrimary();
        }
        /*
         * A box still up after Enter turned down what its field holds, or waits for the answer. The field gave the
         * keyboard up to keep its text; it has it back, so a wrong name or number is typed again with no click first.
         */
        if (enter && open && had instanceof TextField && focusedChild() == null && had.visible()
                && children().contains(had)) {
            focus(had);
        }
        return true;
    }

    /* What of it a window's own bar stands in for: its title, or nothing when it draws a header of its own. */
    private int head() {
        return title.get().isEmpty() ? 0 : HEAD;
    }

    /* Hands the keyboard to the first part shown that is typed into, if there is one. */
    private void focusFirstField() {
        for (final UiComponent child : children()) {
            if (child.visible() && child.enabled() && child.focusable() && child.takesTyping()) {
                focus(child);
                return;
            }
        }
    }

    /* Presses the highlighted button shown, when there is exactly one: with two, Enter chooses neither. */
    private void pressPrimary() {
        Button only = null;
        for (final UiComponent child : children()) {
            if (child instanceof Button button && button.primary() && child.visible() && child.enabled()) {
                if (only != null) {
                    return;
                }
                only = button;
            }
        }
        if (only != null) {
            only.press();
        }
    }

    @Override
    public boolean charTyped(final char c) {
        super.charTyped(c);
        return true;
    }
}
