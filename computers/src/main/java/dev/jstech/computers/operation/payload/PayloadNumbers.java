/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

/** The numbers a window sends as typed: read on the server, where what was typed is not taken on trust. */
public final class PayloadNumbers {

    private PayloadNumbers() {
    }

    /** The whole number {@code typed} is, its ends trimmed; {@code otherwise} when it is none. */
    public static int of(final String typed, final int otherwise) {
        try {
            return Integer.parseInt(typed.strip());
        } catch (final NumberFormatException notANumber) {
            return otherwise;
        }
    }
}
