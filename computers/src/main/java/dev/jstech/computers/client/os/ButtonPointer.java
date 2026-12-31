/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * Where the pointer is on the window being drawn, for the system's own buttons to light under it: each looks for itself,
 * so a program that draws one never has to say so, and none is left dead under the pointer because it forgot to.
 *
 * <p>Said by the window as it hands its program the pointer, in the numbers the program places its buttons with, and
 * taken back once it is drawn, so nothing drawn outside a window lights by it.
 */
final class ButtonPointer {

    private static int atX = Integer.MIN_VALUE;
    private static int atY = Integer.MIN_VALUE;

    private ButtonPointer() {
    }

    /** Draws a window's content, {@code drawn}, with the pointer there. */
    static void during(final int mouseX, final int mouseY, final Runnable drawn) {
        final int beforeX = atX;
        final int beforeY = atY;
        atX = mouseX;
        atY = mouseY;
        try {
            drawn.run();
        } finally {
            atX = beforeX;
            atY = beforeY;
        }
    }

    /** Whether it is over that button. */
    static boolean over(final int x, final int y, final int w, final int h) {
        return atX >= x && atX < x + w && atY >= y && atY < y + h;
    }
}
