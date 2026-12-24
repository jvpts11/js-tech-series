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
 * PC Elsewhere's Remote Control window (computers/docs/design/programs.md), from its content's top left: the heading,
 * the hosts to call on the left with Call, Add host... and Properties under them, the host's screen on the right with
 * its caption, the line that adds a host or tells one's properties, why the last call did not start, and the hint at
 * the foot.
 */
public final class PcElsewhereLayout {

    public static final int WIDTH = 340;
    public static final int HEIGHT = 224;
    public static final int PAD = 6;
    public static final int HEAD_Y = 4;
    public static final int LIST_Y = 15;
    public static final int LIST_W = 150;
    public static final int LIST_H = 104;
    public static final int ROW = 17;
    public static final int ICON = 10;
    public static final int BUTTON_Y = LIST_Y + LIST_H + 5;
    public static final int BUTTON_H = 12;
    public static final int BUTTON_W = 48;
    public static final int BUTTON_GAP = 3;
    public static final int PANE_X = PAD + LIST_W + 6;
    public static final int CAPTION_Y = LIST_Y + LIST_H + 3;
    public static final int EXTRA_Y = BUTTON_Y + BUTTON_H + 6;
    public static final int FIELD_H = 12;
    public static final int ADD_W = 40;
    public static final int HINT_LINES = 2;
    public static final int LINE = 10;
    /** The most lines why a call did not start takes. */
    public static final int REFUSAL_LINES = 3;
    public static final int HINT_Y = HEIGHT - PAD - HINT_LINES * LINE;
    private static final int HEAD_CHARS = 26;
    private static final int CAPTION_CHARS = 28;
    private static final int HINT_CHARS = 52;
    /* What parts the line that adds a host from why the last call did not start, under it. */
    private static final int REFUSAL_GAP = 3;

    private PcElsewhereLayout() {
    }

    /** How many hosts the list shows. */
    public static int rows() {
        return (LIST_H - 2) / ROW;
    }

    /** Where the {@code n}th button (Call, Add host..., Properties) starts. */
    public static int buttonX(final int n) {
        return PAD + n * (BUTTON_W + BUTTON_GAP);
    }

    /** How wide the host's screen is, in a window {@code width} wide. */
    public static int paneW(final int width) {
        return width - PANE_X - PAD;
    }

    /** Where why the last call did not start begins: under the line that adds a host while it is {@code shown}. */
    public static int refusalY(final boolean shown) {
        return shown ? EXTRA_Y + FIELD_H + REFUSAL_GAP : EXTRA_Y + 2;
    }

    /** Every piece of the window at its own size. */
    public static GuiLayout layout() {
        final GuiLayout l = new GuiLayout(WIDTH, HEIGHT);
        l.text("heading", PAD, HEAD_Y, HEAD_CHARS, 1.0f);
        l.box("list", PAD, LIST_Y, LIST_W, LIST_H);
        for (int n = 0; n < 3; n++) {
            l.box("button-" + n, buttonX(n), BUTTON_Y, BUTTON_W, BUTTON_H);
        }
        l.box("pane", PANE_X, LIST_Y, paneW(WIDTH), LIST_H);
        l.text("caption", PANE_X, CAPTION_Y, CAPTION_CHARS, 1.0f);
        l.box("extra", PAD, EXTRA_Y, WIDTH - 2 * PAD, FIELD_H);
        l.box("refusal", PAD, refusalY(true), WIDTH - 2 * PAD, REFUSAL_LINES * LINE);
        for (int line = 0; line < HINT_LINES; line++) {
            l.text("hint-" + line, PAD, HINT_Y + line * LINE, HINT_CHARS, 1.0f);
        }
        return l;
    }
}
