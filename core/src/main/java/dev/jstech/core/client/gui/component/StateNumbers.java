/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

/** The numbers a component tells of itself, one space between each two ({@link UiComponent#shownState}). */
final class StateNumbers {

    private StateNumbers() {
    }

    /** The numbers {@code told} holds, each as it is in {@code now} where it says nothing readable. */
    static int[] of(final String told, final int... now) {
        final int[] out = now.clone();
        final String[] parts = told.split(" ");
        for (int i = 0; i < out.length && i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (final NumberFormatException unreadable) {
                out[i] = now[i];
            }
        }
        return out;
    }
}
