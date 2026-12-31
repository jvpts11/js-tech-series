/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.Locale;

/** A processor's clock as a tool at the prompt writes it, out of the megahertz the machine tells of itself. */
final class ClockWords {

    private static final String TOLD = " MHz";
    private static final int MHZ_PER_GHZ = 1_000;

    private ClockWords() {
    }

    /**
     * What a machine says, {@code "2000 MHz"}, in gigahertz from a thousand on, with {@code gap} between the figure and
     * its unit: 2.0 GHz, or 66 MHz of 66. What is no clock is given back as it is.
     */
    static String of(final String said, final String gap) {
        final int unit = said.indexOf(TOLD);
        final String figure = unit < 0 ? "" : said.substring(0, unit);
        if (figure.isEmpty() || !figure.chars().allMatch(Character::isDigit)) {
            return said;
        }
        final int mhz = Integer.parseInt(figure);
        return mhz < MHZ_PER_GHZ ? mhz + gap + "MHz"
                : String.format(Locale.ROOT, "%.1f%sGHz", mhz / (double) MHZ_PER_GHZ, gap);
    }
}
