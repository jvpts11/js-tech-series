/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.Nullable;

/**
 * The face ChromoOS wears by the age of the machine it runs on (computers/docs/design/operating-systems.md), as the
 * real one changed over the years: its shelf, its launcher, its windows and the wallpaper it hangs.
 *
 * <p>Pure: an era in, a face out, so its shell, its start and its look all answer the same.
 */
public enum ChromoAge {

    /** The Standard's: a dark, clear shelf with its apps beside the launcher, and white windows. */
    STANDARD("chromo_standard"),

    /** The Advanced's: a pale shelf with its apps in the middle, and white windows. */
    ADVANCED("chromo_advanced"),

    /** The Exa's: a dark shelf, dark windows, and the hour large over the wallpaper. */
    EXA("chromo_exa");

    private final String wallpaper;

    ChromoAge(final String wallpaper) {
        this.wallpaper = wallpaper;
    }

    /** The face on a machine of {@code era}; one with no era to tell wears the first. */
    public static ChromoAge of(@Nullable final Era era) {
        if (era == null || era.isAtMost(HardwareEra.STANDARD)) {
            return STANDARD;
        }
        return era.isAtMost(HardwareEra.ADVANCED) ? ADVANCED : EXA;
    }

    /** The id of the wallpaper it hangs. */
    public String wallpaper() {
        return this.wallpaper;
    }

    /** Whether its windows and its start are dark. */
    public boolean dark() {
        return this == EXA;
    }
}
