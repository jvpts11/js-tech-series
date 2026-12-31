/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A program's dialog whose program draws it by hand and answers its clicks and keys, rather than making it of parts:
 * in the window every dialog has, up for as long as the program says it is.
 */
final class DrawnDialog extends Popup {

    private final BooleanSupplier asked;
    private final IDrawn drawn;

    /**
     * A dialog called {@code title}, up while {@code asked} is true, drawn by {@code drawn}; {@code away} puts it away
     * in the program, for the close box of its window.
     */
    DrawnDialog(final Supplier<String> title, final BooleanSupplier asked, final IDrawn drawn, final Runnable away) {
        super(title, 0, 0);
        this.asked = asked;
        this.drawn = drawn;
        setOnClose(away);
        setCloseOnOutsideClick(false);
    }

    /** Draws what is in a dialog. */
    interface IDrawn {

        /** Draws it in that rectangle of the desktop. */
        void draw(GuiGraphics g, UiContext ctx, int x, int y, int width, int height);
    }

    /** Has it up this frame with that much room inside, over the program's content rectangle. */
    void show(final GuiGraphics g, final UiContext ctx, final int wide, final int high, final int x, final int y,
              final int width, final int height) {
        setPreferredSize(wide, high + contentTop() - y());
        open();
        renderIn(g, ctx, x, y, width, height);
    }

    @Override
    public boolean isOpen() {
        return super.isOpen() && this.asked.getAsBoolean();
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        super.render(g, ctx);
        // Going away it is drawn as it was, but the program may have nothing to draw in it any more.
        if (isOpen()) {
            this.drawn.draw(g, ctx, x(), contentTop(), width(), bottom() - contentTop());
        }
    }
}
