/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.core.client.gui.component.TypedText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/** A field of an OpenSouk page that a player types in: its words, at most so many, shown as stars for a password. */
final class SoukField {

    private final TypedText text;
    private final int most;
    private final boolean masked;
    private boolean focused;

    private static final char MASK = '*';

    SoukField(final int most, final boolean masked) {
        this.text = new TypedText(most);
        this.most = most;
        this.masked = masked;
    }

    String text() {
        return text.text();
    }

    boolean isEmpty() {
        return text.isEmpty();
    }

    /** Draws its words in {@code width}, or a star for each letter of a password. */
    void draw(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int ink,
              final boolean caret) {
        if (masked) {
            text.drawHidden(g, font, MASK, x, y, width, ink, caret);
        } else {
            text.draw(g, font, x, y, width, ink, caret);
        }
    }

    boolean focused() {
        return focused;
    }

    void focus(final boolean on) {
        focused = on;
    }

    /** Puts {@code words} in the field in place of what it held. */
    void set(final String words) {
        text.set(words.length() > most ? words.substring(0, most) : words);
    }

    /** A letter typed; whether the field took it. */
    boolean typed(final char c) {
        return text.type(c);
    }

    /** A key pressed; whether it was one of a field's own. A password never goes to the clipboard. */
    boolean pressed(final int key, final int modifiers) {
        return masked ? text.pressHidden(key, modifiers) : text.press(key, modifiers);
    }
}
