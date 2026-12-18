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
 * The viewers that ask for a computer before showing it (computers/docs/design/programs.md), the VNC viewer and
 * Screen Sharing: the question and its field with the button on one line near the top, the reason a connection was
 * turned away under it; and the VNC viewer's F8 menu, its items and the rules between them.
 */
public final class RemotePromptLayout {

    public static final int WIDTH = 360;
    public static final int HEIGHT = 250;
    public static final int MIN_WIDTH = 260;
    public static final int MIN_HEIGHT = 160;
    public static final int PAD = 8;
    public static final int PROMPT_Y = 12;
    public static final int LABEL_W = 70;
    public static final int FIELD_H = 12;
    public static final int BUTTON_W = 52;
    public static final int REFUSAL_Y = PROMPT_Y + FIELD_H + 6;
    public static final int REFUSAL_LINES = 3;
    public static final int LINE = 10;
    /** The F8 menu: its width, an item's height, a rule's height, and where each rule falls after an item. */
    public static final int MENU_W = 172;
    public static final int ITEM_H = 11;
    public static final int RULE_H = 4;
    public static final int MENU_PAD = 3;
    public static final int MENU_ITEMS = 7;
    private static final int MENU_CHARS = 26;
    private static final int LABEL_CHARS = 11;
    private static final int REFUSAL_CHARS = 52;

    private RemotePromptLayout() {
    }

    /** Whether a rule follows the {@code n}th item of the F8 menu: after Full screen, and after the clipboard's two. */
    public static boolean ruleAfter(final int n) {
        return n == 2 || n == 4;
    }

    /** Where the F8 menu's {@code n}th item starts, from the menu's top. */
    public static int itemY(final int n) {
        int y = MENU_PAD;
        for (int i = 0; i < n; i++) {
            y += ITEM_H + (ruleAfter(i) ? RULE_H : 0);
        }
        return y;
    }

    /** How high the F8 menu is. */
    public static int menuH() {
        return itemY(MENU_ITEMS) + MENU_PAD;
    }

    /** Where the field starts. */
    public static int fieldX() {
        return PAD + LABEL_W;
    }

    /** How wide the field is in a window {@code width} wide. */
    public static int fieldW(final int width) {
        return width - fieldX() - BUTTON_W - 4 - PAD;
    }

    /** The question, at that size. */
    public static GuiLayout promptLayout(final int width, final int height) {
        final GuiLayout l = new GuiLayout(width, height);
        l.text("label", PAD, PROMPT_Y + 2, LABEL_CHARS, 1.0f);
        l.box("field", fieldX(), PROMPT_Y, fieldW(width), FIELD_H);
        l.box("button", width - PAD - BUTTON_W, PROMPT_Y, BUTTON_W, FIELD_H);
        for (int line = 0; line < REFUSAL_LINES; line++) {
            l.text("refusal-" + line, PAD, REFUSAL_Y + line * LINE, Math.min(REFUSAL_CHARS, (width - 2 * PAD) / 6),
                    1.0f);
        }
        return l;
    }

    /** The F8 menu, from its own top left. */
    public static GuiLayout menuLayout() {
        final GuiLayout l = new GuiLayout(MENU_W, menuH());
        for (int n = 0; n < MENU_ITEMS; n++) {
            l.box("item-" + n, MENU_PAD, itemY(n), MENU_W - 2 * MENU_PAD, ITEM_H);
        }
        return l;
    }

    /** An item's words fit its row: for the test, the longest item, in characters. */
    public static int menuChars() {
        return MENU_CHARS;
    }
}
