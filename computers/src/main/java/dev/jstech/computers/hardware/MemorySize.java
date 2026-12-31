/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.Locale;

/**
 * An amount of memory as a system writes it: in megabytes under a gigabyte, then in gigabytes and terabytes of 1,024,
 * to a tenth, with no tenth where there is none.
 */
public final class MemorySize {

    private static final double STEP = 1_024.0;

    private MemorySize() {
    }

    /** {@code megabytes} as "640 MB", "14.8 GB", "64 GB" or "1.5 TB". */
    public static String ofMegabytes(final double megabytes) {
        if (megabytes < STEP) {
            return tenth(megabytes) + " MB";
        }
        final double gigabytes = megabytes / STEP;
        return gigabytes < STEP ? tenth(gigabytes) + " GB" : tenth(gigabytes / STEP) + " TB";
    }

    /** The same for {@code bytes}. */
    public static String ofBytes(final long bytes) {
        return ofMegabytes(bytes / STEP / STEP);
    }

    private static String tenth(final double value) {
        final long tenths = Math.round(value * 10.0);
        return tenths % 10L == 0L ? Long.toString(tenths / 10L) : String.format(Locale.ROOT, "%.1f", tenths / 10.0);
    }
}
