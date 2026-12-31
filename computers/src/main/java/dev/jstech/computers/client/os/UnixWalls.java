/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.Nullable;

/**
 * The wallpaper each theme of GNOME, KDE Plasma and Cinnamon hangs: the distribution's own, the same on all three but
 * for FreeBSD's, which drew one for each; and the desktop's where no distribution gives one, another on the Exa.
 */
final class UnixWalls {

    private UnixWalls() {
    }

    /** The wallpaper of the theme {@code ink} is of, on hardware of {@code era}. */
    static WallpaperStyle of(final UnixInk ink, @Nullable final Era era) {
        return of(ink.theme(), ink.desk(), ink.glass(), era);
    }

    /** The wallpaper {@code theme} hangs on {@code desk}. */
    static WallpaperStyle of(final UnixTheme theme, final UnixInk.Desk desk, final boolean exa,
                             @Nullable final Era era) {
        return switch (theme) {
            case UBUNTU -> WallpaperStyle.UBUNTU;
            case DEBIAN -> WallpaperStyle.DEBIAN;
            case FEDORA -> WallpaperStyle.FEDORA;
            case MINT -> WallpaperStyle.MINT_Y;
            case NIXOS -> WallpaperStyle.NIXOS;
            case ARCH -> WallpaperStyle.ARCH;
            case GENTOO -> WallpaperStyle.GENTOO;
            case CACHYOS -> WallpaperStyle.CACHYOS;
            case OPENBSD -> WallpaperStyle.OPENBSD_SEA;
            case SOLARIX -> era == null || era.isAtMost(HardwareEra.TRANSITION) ? WallpaperStyle.SOLARIX_SUN
                    : WallpaperStyle.SOLARIX_PROPHET;
            case FREEBSD -> switch (desk) {
                case GNOME -> WallpaperStyle.FREEBSD_GNOME;
                case PLASMA -> WallpaperStyle.FREEBSD_PLASMA;
                case CINNAMON -> WallpaperStyle.FREEBSD_CINNAMON;
            };
            case OXYGEN -> WallpaperStyle.PLASMA_EXA;
            case SYSTEM, PLAIN, TWILIGHT -> switch (desk) {
                case GNOME -> exa ? WallpaperStyle.GNOME_EXA : WallpaperStyle.ADWAITA;
                case PLASMA -> exa ? WallpaperStyle.PLASMA_EXA : WallpaperStyle.BREEZE;
                case CINNAMON -> exa ? WallpaperStyle.CINNAMON_EXA : WallpaperStyle.MINT_Y;
            };
        };
    }
}
