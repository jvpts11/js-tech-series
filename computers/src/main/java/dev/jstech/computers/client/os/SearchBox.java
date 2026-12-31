/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import org.lwjgl.glfw.GLFW;

/** A page's field to search by: a click puts the keyboard in it, and what is typed narrows what the page lists. */
final class SearchBox {

    private final String id;
    private final TextKey hint;
    private final TypedText typed = new TypedText(LONGEST);
    private boolean typing;

    private static final int LONGEST = 48;
    private static final String[] LENS = {".XXX...", "X...X..", "X...X..", "X...X..", ".XXX...", "....XX.", ".....XX"};

    SearchBox(final String id, final TextKey hint) {
        this.id = id;
        this.hint = hint;
    }

    void render(final PagePen pen, final int x, final int y, final int w) {
        pen.skin().field(pen.graphics(), x, y, w, PagePen.BUTTON_H, this.typing);
        pen.glyph(LENS, x + 4, y + 3, pen.dim());
        if (this.typed.isEmpty() && !this.typing) {
            pen.small(pen.cut(PagePen.say(this.hint), w - 18), x + 14, y + 3, pen.dim());
        } else {
            this.typed.draw(pen.graphics(), pen.font(), x + 14, y + 3, w - 18, Texts.SMALL, pen.ink(),
                    this.typing && TypedText.blinks());
        }
        pen.spot(this.id, x, y, w, PagePen.BUTTON_H, () -> this.typing = true);
    }

    boolean typing() {
        return this.typing;
    }

    /** Gives it the keyboard, as a click on it does. */
    void enter() {
        this.typing = true;
    }

    /** Takes the keyboard out of it: a click went elsewhere. */
    void leave() {
        this.typing = false;
    }

    boolean empty() {
        return this.typed.isEmpty();
    }

    /** What was typed. */
    String words() {
        return this.typed.text();
    }

    /** Puts {@code words} in it, as somebody else at the machine typed them. */
    void show(final String words) {
        this.typed.follow(words);
    }

    /** Forgets what was typed. */
    void clear() {
        this.typed.clear();
        this.typing = false;
    }

    /** Whether any of {@code words} holds what was typed, whatever the case; so does everything with nothing typed. */
    boolean finds(final String... words) {
        if (this.typed.isEmpty()) {
            return true;
        }
        final String sought = this.typed.text().toLowerCase(Locale.ROOT);
        for (final String word : words) {
            if (word.toLowerCase(Locale.ROOT).contains(sought)) {
                return true;
            }
        }
        return false;
    }

    boolean charTyped(final char c) {
        if (!this.typing || c < ' ') {
            return false;
        }
        this.typed.type(c);
        return true;
    }

    boolean keyPressed(final int key, final int modifiers) {
        if (!this.typing) {
            return false;
        }
        if (!this.typed.press(key, modifiers) && (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER
                || key == GLFW.GLFW_KEY_KP_ENTER)) {
            this.typing = false;
        }
        return true;
    }
}
