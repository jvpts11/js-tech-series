/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Text in a URL or a form, percent-coded as browsers send it: every byte of a character's UTF-8 outside the plain set
 * written as {@code %XX}, so a name with accents or any other script comes through whole. Reading is forgiving, as a
 * server is: a {@code %} not followed by two hexadecimal digits stays as it is, and bytes that make no character
 * become the replacement character, never an error.
 *
 * <p>Pure: no part of the game.
 */
public final class UrlCoding {

    private static final String HEX = "0123456789ABCDEF";

    private UrlCoding() {
    }

    /** {@code text} percent-coded: letters, digits and {@code -_.~} as they are, every other byte as {@code %XX}. */
    public static String encode(final String text) {
        final StringBuilder out = new StringBuilder(text.length());
        for (final byte b : text.getBytes(StandardCharsets.UTF_8)) {
            final int unsigned = b & 0xFF;
            if (plain(unsigned)) {
                out.append((char) unsigned);
            } else {
                out.append('%').append(HEX.charAt(unsigned >> 4)).append(HEX.charAt(unsigned & 0x0F));
            }
        }
        return out.toString();
    }

    /** {@code text} with its {@code %XX} bytes read back as UTF-8; a {@code +} stays a plus sign. */
    public static String decode(final String text) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(text.length());
        int i = 0;
        while (i < text.length()) {
            if (text.charAt(i) == '%' && i + 2 < text.length() && hex(text.charAt(i + 1)) >= 0
                    && hex(text.charAt(i + 2)) >= 0) {
                bytes.write(hex(text.charAt(i + 1)) * 16 + hex(text.charAt(i + 2)));
                i += 3;
            } else {
                // A character as it is, whole: one beyond the first plane is two chars in Java.
                final int point = text.codePointAt(i);
                final byte[] own = new String(Character.toChars(point)).getBytes(StandardCharsets.UTF_8);
                bytes.write(own, 0, own.length);
                i += Character.charCount(point);
            }
        }
        return bytes.toString(StandardCharsets.UTF_8);
    }

    /** A form field as a browser sends it: a {@code +} is a space, then the bytes are read back as {@link #decode}. */
    public static String decodeForm(final String text) {
        return decode(text.replace('+', ' '));
    }

    private static boolean plain(final int b) {
        return b >= 'a' && b <= 'z' || b >= 'A' && b <= 'Z' || b >= '0' && b <= '9'
                || b == '-' || b == '_' || b == '.' || b == '~';
    }

    private static int hex(final char c) {
        return HEX.indexOf(Character.toUpperCase(c));
    }
}
