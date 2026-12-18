/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

/**
 * What a qPhone the player carries last copied (computers/docs/design/wireless.md): Continuity's shared clipboard
 * puts it on the computer's clipboard too, and a quinceOS window pasting it says it came from the phone.
 */
public final class PhoneClipboard {

    private static String text = "";
    private static String device = "";

    private PhoneClipboard() {
    }

    /** A qPhone called {@code from} copied {@code copied}. */
    static void copied(final String copied, final String from) {
        text = copied;
        device = from;
    }

    /** The qPhone {@code pasted} was copied on, or empty when it was not a qPhone's copy. */
    public static String pastedFrom(final String pasted) {
        return !text.isEmpty() && text.equals(pasted) ? device : "";
    }

    /** Lets it go, as the player leaves the world. */
    public static void clear() {
        text = "";
        device = "";
    }
}
