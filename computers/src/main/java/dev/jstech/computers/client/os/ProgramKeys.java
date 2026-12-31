/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.term.ProgramGlasses;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * The keyboard of a program's window, for a program that hears it by itself: which keys are down, and what the program
 * is told of each. A letter goes as what it types, with its case and the layout's own accents, and every other key by
 * the number it has in the library's Keys; what is held goes by the key itself, a letter's always the small one.
 *
 * <p>Keys pressed with Control or Alt are left to the desktop, and Escape is never the program's, so whoever is at the
 * window can always get away from it.
 */
final class ProgramKeys {

    /** The keys this screen said went down and has not said went up. */
    private final Set<Integer> down = new HashSet<>();

    /* What the keyboard names below this types a letter, a digit or a sign, which comes by itself as it is typed. */
    private static final int FIRST_NAMED = GLFW.GLFW_KEY_ESCAPE;
    private static final int WITH_OTHERS = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT | GLFW.GLFW_MOD_SUPER;

    ProgramKeys() {
    }

    /** A key pressed, or repeated while it is held; true when it was the program's. */
    boolean pressed(final int key, final int modifiers, final ITold to) {
        final int code = codeOf(key);
        if (code < 0 || (modifiers & WITH_OTHERS) != 0) {
            return false;
        }
        if (this.down.add(code)) {
            to.tell("keydown", code);
        }
        if (key >= FIRST_NAMED) {
            to.tell("key", code);
        }
        return true;
    }

    /** A letter typed. */
    boolean typed(final char letter, final ITold to) {
        if (letter < ' ' || letter == GLFW.GLFW_KEY_DELETE || Character.isSurrogate(letter)) {
            return false;
        }
        to.tell("key", letter);
        return true;
    }

    /** A key let go. */
    boolean released(final int key, final ITold to) {
        final int code = codeOf(key);
        if (!this.down.remove(code)) {
            return false;
        }
        to.tell("keyup", code);
        return true;
    }

    /** The window no longer has the keyboard, so nothing is held at it whatever the hands do. */
    void letGo(final ITold to) {
        if (!this.down.isEmpty()) {
            this.down.clear();
            to.tell("keyup", 0);
        }
    }

    /* The number a key is held by: a letter's small one, a digit's or a sign's own, and any other's in Keys. */
    private static int codeOf(final int key) {
        if (key == GLFW.GLFW_KEY_ESCAPE || key < 0) {
            return -1;
        }
        if (key < FIRST_NAMED) {
            return key >= GLFW.GLFW_KEY_A && key <= GLFW.GLFW_KEY_Z
                    ? String.valueOf((char) key).toLowerCase(Locale.ROOT).charAt(0) : key;
        }
        return ProgramGlasses.codeOf(key);
    }

    /** Who is told what the keyboard did: the program of the window it is at. */
    @FunctionalInterface
    interface ITold {

        void tell(String kind, int key);
    }
}
