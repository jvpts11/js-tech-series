/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.UiLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;

/**
 * What stands over the window of a player's program that an error stopped: the picture it had gone pale, and a box in
 * the words the system it runs on has for it, with the error and the button that shuts the window. Without it a
 * program that fell looks like one still thinking.
 */
@TextHolder
final class FallenFace {

    private UiLayout.Rect button;

    private static final int PAD = 8;
    private static final int LINE_H = 10;
    private static final int BUTTON_H = 14;
    private static final int MOST_W = 230;
    /* How much of the window's own ground is laid over the picture it had, of 255. */
    private static final int PALE = 176;

    private static final TextKey ILLEGAL = TextKey.of("jsc.sigma_window.fallen.illegal",
            "%s has performed an illegal operation and will be shut down.");
    private static final TextKey NEEDS_TO_CLOSE = TextKey.of("jsc.sigma_window.fallen.needs_to_close",
            "%s has encountered a problem and needs to close. We are sorry for the inconvenience.");
    private static final TextKey STOPPED = TextKey.of("jsc.sigma_window.fallen.stopped", "%s has stopped working");
    private static final TextKey QUIT = TextKey.of("jsc.sigma_window.fallen.quit", "%s quit unexpectedly.");
    private static final TextKey CLOSED = TextKey.of("jsc.sigma_window.fallen.closed", "%s closed unexpectedly");
    private static final TextKey CLOSE = TextKey.of("jsc.sigma_window.fallen.close", "Close");

    /** Draws it over the window at that place, for a program called {@code name} that fell for {@code why}. */
    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final String name, final Text why, final int x,
              final int y, final int w, final int h, final int mouseX, final int mouseY) {
        g.fill(x, y, x + w, y + h, FastColor.ARGB32.color(PALE, skin.windowBg()));
        final int wide = Math.min(MOST_W, w - 8);
        final List<String> lines = new ArrayList<>(TextTable.wrap(GameText.resolve(words(skin).with(name)),
                wide - 2 * PAD, font::width));
        final int first = lines.size();
        lines.addAll(TextTable.wrap(GameText.resolve(why), wide - 2 * PAD, font::width));
        // A window too low for all of the error shows what of it there is room for; its terminal has the whole.
        final int room = Math.max(first, (h - 3 * PAD - BUTTON_H - 4) / LINE_H);
        final int shown = Math.min(room, lines.size());
        final int tall = Math.min(h, 2 * PAD + shown * LINE_H + 4 + BUTTON_H + 4);
        final int left = x + (w - wide) / 2;
        final int top = y + (h - tall) / 2;
        g.fill(left, top, left + wide, top + tall, skin.windowBg());
        Draw.outline(g, left, top, wide, tall, skin.edge());
        for (int i = 0; i < shown; i++) {
            Draw.text(g, font, lines.get(i), left + PAD, top + PAD + i * LINE_H + (i >= first ? 3 : 0),
                    i < first ? skin.text() : skin.dim());
        }
        final String close = GameText.resolve(CLOSE);
        final int bw = Math.max(50, font.width(close) + 16);
        this.button = new UiLayout.Rect(0, left + wide - PAD - bw, top + tall - PAD / 2 - BUTTON_H, bw, BUTTON_H);
        skin.button(g, font, this.button.x(), this.button.y(), bw, BUTTON_H, close, this.at(mouseX, mouseY), false,
                true);
    }

    /** Whether the button that shuts the window is there. */
    boolean at(final double mx, final double my) {
        return this.button != null && mx >= this.button.x() && mx < this.button.x() + this.button.w()
                && my >= this.button.y() && my < this.button.y() + this.button.h();
    }

    /** The middle of that button, for the tests. */
    int[] point() {
        return this.button == null ? null : new int[] {this.button.x() + this.button.w() / 2,
            this.button.y() + this.button.h() / 2};
    }

    private static TextKey words(final OsSkin skin) {
        if (skin.quince()) {
            return QUIT;
        }
        if (!skin.frames()) {
            return CLOSED;
        }
        return switch (skin.form()) {
            case BEVEL -> ILLEGAL;
            case LUNA -> NEEDS_TO_CLOSE;
            default -> STOPPED;
        };
    }
}
