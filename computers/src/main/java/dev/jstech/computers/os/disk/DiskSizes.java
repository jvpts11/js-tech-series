/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.disk;

import java.util.List;
import java.util.Locale;

/** How an installer writes the size of a disk, or of what is on one, for a person to read. */
public final class DiskSizes {

    private static final List<String> UNITS = List.of("MB", "GB", "TB", "PB", "EB");
    private static final double STEP = 1_024.0;

    private DiskSizes() {
    }

    /** With one figure after the point, as a table lines them up: {@code 32.0 GB}; megabytes are always whole. */
    public static String even(final long mb) {
        final int unit = unitOf(mb);
        return unit == 0 ? mb + " " + UNITS.getFirst()
                : String.format(Locale.ROOT, "%.1f %s", mb / Math.pow(STEP, unit), UNITS.get(unit));
    }

    /** As it is said in a line: {@code 32 GB}, and {@code 1.2 TB} where it is no whole number of them. */
    public static String said(final long mb) {
        return even(mb).replace(".0 ", " ");
    }

    private static int unitOf(final long mb) {
        int unit = 0;
        for (double left = mb; left >= STEP && unit < UNITS.size() - 1; left /= STEP) {
            unit++;
        }
        return unit;
    }
}
