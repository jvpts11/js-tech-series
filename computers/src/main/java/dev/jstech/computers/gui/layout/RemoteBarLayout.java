/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * The geometry of a remote session's connection bar, at the top of the glass and in its middle, in units from the
 * glass's top left: the pin, the quality's four bars, the far computer's name with its line and its ping, and the
 * buttons that fold the bar away and disconnect. When folded, a small tab stays to bring it back.
 */
public final class RemoteBarLayout {

    public static final int HEIGHT = 11;
    public static final int MIN_WIDTH = 180;
    public static final int PIN = 4;
    public static final int PIN_X = 3;
    public static final int BARS_X = 12;
    public static final int BAR_W = 2;
    public static final int BAR_GAP = 1;
    public static final int BARS = 4;
    public static final int NAME_X = BARS_X + BARS * (BAR_W + BAR_GAP) + 5;
    public static final int BUTTON = 9;
    public static final int BUTTON_GAP = 3;
    public static final int TAB_W = 24;
    public static final int TAB_H = 4;
    /* The name and its line, as much of them as fits before the buttons on the smallest bar. */
    private static final int NAME_CHARS = 20;

    private RemoteBarLayout() {
    }

    /** The bar's width on a glass {@code glassWidth} wide: half the glass, never under its least. */
    public static int width(final int glassWidth) {
        return Math.min(glassWidth, Math.max(MIN_WIDTH, glassWidth / 2));
    }

    /** Where the bar starts across a glass {@code glassWidth} wide. */
    public static int left(final int glassWidth) {
        return (glassWidth - width(glassWidth)) / 2;
    }

    /** Where the button {@code n} from the right (0 disconnect, 1 fold) starts, from the bar's left. */
    public static int buttonX(final int glassWidth, final int n) {
        return width(glassWidth) - (n + 1) * (BUTTON + BUTTON_GAP);
    }

    /** Every piece of the bar on a glass {@code glassWidth} wide. */
    public static GuiLayout layout(final int glassWidth) {
        final int w = width(glassWidth);
        final GuiLayout l = new GuiLayout(w, HEIGHT);
        l.box("pin", PIN_X, (HEIGHT - PIN) / 2, PIN, PIN);
        l.box("bars", BARS_X, 2, BARS * (BAR_W + BAR_GAP), HEIGHT - 4);
        l.text("name", NAME_X, 2, NAME_CHARS, 1.0f);
        for (int n = 0; n < 2; n++) {
            l.box("button-" + n, buttonX(glassWidth, n), 1, BUTTON, BUTTON);
        }
        return l;
    }
}
