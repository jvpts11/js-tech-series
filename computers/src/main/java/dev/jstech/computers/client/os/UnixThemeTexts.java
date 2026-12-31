/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the themes of GNOME, KDE Plasma and Cinnamon are called where they are picked. */
@TextHolder
final class UnixThemeTexts {

    static final TextKey ADWAITA = TextKey.of("jsc.unix.theme.adwaita", "Adwaita");
    static final TextKey BREEZE = TextKey.of("jsc.unix.theme.breeze", "Breeze");
    static final TextKey CINNAMON = TextKey.of("jsc.unix.theme.cinnamon", "Cinnamon");
    static final TextKey UBUNTU = TextKey.of("jsc.unix.theme.ubuntu", "Ubuntu");
    static final TextKey DEBIAN = TextKey.of("jsc.unix.theme.debian", "Debian");
    static final TextKey FEDORA = TextKey.of("jsc.unix.theme.fedora", "Fedora");
    static final TextKey MINT = TextKey.of("jsc.unix.theme.mint", "Mint-Y");
    static final TextKey NIXOS = TextKey.of("jsc.unix.theme.nixos", "NixOS");
    static final TextKey ARCH = TextKey.of("jsc.unix.theme.arch", "Arch");
    static final TextKey GENTOO = TextKey.of("jsc.unix.theme.gentoo", "Gentoo");
    static final TextKey CACHYOS = TextKey.of("jsc.unix.theme.cachyos", "CachyOS");
    static final TextKey FREEBSD = TextKey.of("jsc.unix.theme.freebsd", "FreeBSD");
    static final TextKey OPENBSD = TextKey.of("jsc.unix.theme.openbsd", "OpenBSD");
    static final TextKey SOLARIX = TextKey.of("jsc.unix.theme.solarix", "Solarix");
    static final TextKey TWILIGHT = TextKey.of("jsc.unix.theme.twilight", "Breeze Twilight");
    static final TextKey OXYGEN = TextKey.of("jsc.unix.theme.oxygen", "Oxygen");

    private UnixThemeTexts() {
    }

    /** The name of a theme on a desktop of that panel, whose own plain one has a name of the desktop's. */
    static TextKey of(final UnixTheme theme, final PanelStyle style) {
        return switch (theme) {
            case SYSTEM, PLAIN -> style == PanelStyle.KDE ? BREEZE : style == PanelStyle.CINNAMON ? CINNAMON : ADWAITA;
            case UBUNTU -> UBUNTU;
            case DEBIAN -> DEBIAN;
            case FEDORA -> FEDORA;
            case MINT -> MINT;
            case NIXOS -> NIXOS;
            case ARCH -> ARCH;
            case GENTOO -> GENTOO;
            case CACHYOS -> CACHYOS;
            case FREEBSD -> FREEBSD;
            case OPENBSD -> OPENBSD;
            case SOLARIX -> SOLARIX;
            case TWILIGHT -> TWILIGHT;
            case OXYGEN -> OXYGEN;
        };
    }
}
