/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

/**
 * The order of an engine's versions, as a house numbers them: a dotted version and a year both read as numbers, so
 * {@code 4.2} comes before {@code 2000}, and {@code 2008} before {@code 2012}; a number with letters after it reads
 * by its number first, so the Prophet Database's {@code 9i} comes before {@code 11g}, and {@code 8i} after {@code 8}.
 */
public final class EngineVersions {

    private static final int MOST_DIGITS = 18;

    private EngineVersions() {
    }

    /**
     * Compares two versions part by part: each part by the number it starts with, then by the letters after it (none
     * first); a part with no number reads as text. A missing part counts as nothing. Negative when {@code a} is the
     * older.
     */
    public static int compare(final String a, final String b) {
        final String[] left = a.split("\\.");
        final String[] right = b.split("\\.");
        for (int i = 0; i < Math.max(left.length, right.length); i++) {
            final int order = comparePart(i < left.length ? left[i] : "0", i < right.length ? right[i] : "0");
            if (order != 0) {
                return order;
            }
        }
        return 0;
    }

    /** Whether {@code have} is {@code min} or newer. */
    public static boolean atLeast(final String have, final String min) {
        return compare(have, min) >= 0;
    }

    private static int comparePart(final String l, final String r) {
        final int leftDigits = leadingDigits(l);
        final int rightDigits = leadingDigits(r);
        if (leftDigits == 0 || rightDigits == 0) {
            return l.compareTo(r);
        }
        final int order = Long.compare(Long.parseLong(l.substring(0, leftDigits)),
                Long.parseLong(r.substring(0, rightDigits)));
        return order != 0 ? order : l.substring(leftDigits).compareTo(r.substring(rightDigits));
    }

    /* How many digits the part starts with, or none when it starts otherwise or the number is too long to read. */
    private static int leadingDigits(final String part) {
        int digits = 0;
        while (digits < part.length() && Character.isDigit(part.charAt(digits))) {
            digits++;
        }
        return digits > MOST_DIGITS ? 0 : digits;
    }
}
