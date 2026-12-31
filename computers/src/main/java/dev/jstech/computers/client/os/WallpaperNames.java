/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;

/** What each wallpaper is called, where the system picks one from a list of names. */
@TextHolder
final class WallpaperNames {

    static final TextKey WIN95 = TextKey.of("jsc.wallpaper.win95", "Teal");
    static final TextKey WINXP = TextKey.of("jsc.wallpaper.winxp", "Bliss");
    static final TextKey WIN7 = TextKey.of("jsc.wallpaper.win7", "Harmony");
    static final TextKey WIN10 = TextKey.of("jsc.wallpaper.win10", "Hero");
    static final TextKey WIN11 = TextKey.of("jsc.wallpaper.win11", "Bloom");
    static final TextKey BREEZE = TextKey.of("jsc.wallpaper.breeze", "Breeze");
    static final TextKey ADWAITA = TextKey.of("jsc.wallpaper.adwaita", "Adwaita");
    static final TextKey MINTY = TextKey.of("jsc.wallpaper.minty", "Mint-Y");
    static final TextKey FREEBSD_PLASMA = TextKey.of("jsc.wallpaper.freebsd_plasma", "FreeBSD Next");
    static final TextKey FREEBSD_GNOME = TextKey.of("jsc.wallpaper.freebsd_gnome", "FreeBSD Dusk");
    static final TextKey FREEBSD_CINNAMON = TextKey.of("jsc.wallpaper.freebsd_cinnamon", "FreeBSD Crimson");
    static final TextKey OPENBSD_SEA = TextKey.of("jsc.wallpaper.openbsd_sea", "Puffy at Sea");
    static final TextKey QUINCE_SYSTEM = TextKey.of("jsc.wallpaper.quince_system", "Quince Pattern");
    static final TextKey QUINCE_OS_9 = TextKey.of("jsc.wallpaper.quince_os_9", "Quince Blue");
    static final TextKey QUINCE_PULP = TextKey.of("jsc.wallpaper.quince_pulp", "Pulp");
    static final TextKey QUINCE_FLAT = TextKey.of("jsc.wallpaper.quince_flat", "Flat Hills");
    static final TextKey QUINCEOS = TextKey.of("jsc.wallpaper.quinceos", "Dunes");
    static final TextKey EXA = TextKey.of("jsc.wallpaper.exa", "Exa");
    static final TextKey DROIDIX = TextKey.of("jsc.wallpaper.droidix", "Last Light");
    static final TextKey CHROMO_STANDARD = TextKey.of("jsc.wallpaper.chromo_standard", "Clear Sky");
    static final TextKey CHROMO_ADVANCED = TextKey.of("jsc.wallpaper.chromo_advanced", "Coral Hills");
    static final TextKey CHROMO_EXA = TextKey.of("jsc.wallpaper.chromo_exa", "Night Hills");
    static final TextKey QUINCEOS_30 = TextKey.of("jsc.wallpaper.quinceos_30", "Glass");
    static final TextKey OPENWINDOWS = TextKey.of("jsc.wallpaper.openwindows", "OpenWindows");
    static final TextKey SOLARIX_SUN = TextKey.of("jsc.wallpaper.solarix_sun", "Solarix Sun");
    static final TextKey SOLARIX_PROPHET = TextKey.of("jsc.wallpaper.solarix_prophet", "Red Sun");
    static final TextKey CTWM = TextKey.of("jsc.wallpaper.ctwm", "Woven Steel");
    static final TextKey CACHYOS = TextKey.of("jsc.wallpaper.cachyos", "CachyOS");
    static final TextKey UBUNTU = TextKey.of("jsc.wallpaper.ubuntu", "Axolotl");
    static final TextKey DEBIAN = TextKey.of("jsc.wallpaper.debian", "Debian Swirl");
    static final TextKey FEDORA = TextKey.of("jsc.wallpaper.fedora", "Fedora Peaks");
    static final TextKey NIXOS = TextKey.of("jsc.wallpaper.nixos", "NixOS Snow");
    static final TextKey ARCH = TextKey.of("jsc.wallpaper.arch", "Arch Peak");
    static final TextKey GENTOO = TextKey.of("jsc.wallpaper.gentoo", "Gentoo Curve");
    static final TextKey NETBSD = TextKey.of("jsc.wallpaper.netbsd", "NetBSD Flag");
    static final TextKey GNOME_EXA = TextKey.of("jsc.wallpaper.gnome_exa", "Aurora");
    static final TextKey PLASMA_EXA = TextKey.of("jsc.wallpaper.plasma_exa", "Arcs of Light");
    static final TextKey CINNAMON_EXA = TextKey.of("jsc.wallpaper.cinnamon_exa", "Green Leaf");
    static final TextKey SERVER_2003 = TextKey.of("jsc.wallpaper.server_2003", "Server Blue");
    static final TextKey SERVER_2008 = TextKey.of("jsc.wallpaper.server_2008", "Server Waves");
    static final TextKey CDE = TextKey.of("jsc.wallpaper.cde", "Motif");
    static final TextKey PATTERN_BRICKS = TextKey.of("jsc.wallpaper.pattern_bricks", "Bricks");
    static final TextKey PATTERN_BUTTONS = TextKey.of("jsc.wallpaper.pattern_buttons", "Buttons");
    static final TextKey PATTERN_QUARRY = TextKey.of("jsc.wallpaper.pattern_quarry", "Quarry");
    static final TextKey PATTERN_WEAVE = TextKey.of("jsc.wallpaper.pattern_weave", "Weave");
    static final TextKey PATTERN_AZUL_LIGHT = TextKey.of("jsc.wallpaper.pattern_azul_light", "Azul Light");
    static final TextKey PATTERN_BUBBLES_POPPY = TextKey.of("jsc.wallpaper.pattern_bubbles_poppy", "Bubbles Poppy");
    static final TextKey PATTERN_CANDY_BAR = TextKey.of("jsc.wallpaper.pattern_candy_bar", "Candy Bar");
    static final TextKey PATTERN_FOUNDATION = TextKey.of("jsc.wallpaper.pattern_foundation", "Foundation");
    static final TextKey PATTERN_QUARRY_STONE = TextKey.of("jsc.wallpaper.pattern_quarry_stone", "Quarry Stone");
    static final TextKey PATTERN_WAVES_SUNNY = TextKey.of("jsc.wallpaper.pattern_waves_sunny", "Waves Sunny");

    private static final Map<String, TextKey> BY_ID = Map.ofEntries(
            Map.entry("win95", WIN95),
            Map.entry("winxp", WINXP),
            Map.entry("win7", WIN7),
            Map.entry("win10", WIN10),
            Map.entry("win11", WIN11),
            Map.entry("server_2003", SERVER_2003),
            Map.entry("server_2008", SERVER_2008),
            Map.entry("breeze", BREEZE),
            Map.entry("adwaita", ADWAITA),
            Map.entry("minty", MINTY),
            Map.entry("freebsd_plasma", FREEBSD_PLASMA),
            Map.entry("freebsd_gnome", FREEBSD_GNOME),
            Map.entry("freebsd_cinnamon", FREEBSD_CINNAMON),
            Map.entry("openbsd_sea", OPENBSD_SEA),
            Map.entry("quince_system", QUINCE_SYSTEM),
            Map.entry("quince_os_9", QUINCE_OS_9),
            Map.entry("quince_pulp", QUINCE_PULP),
            Map.entry("quince_flat", QUINCE_FLAT),
            Map.entry("quinceos", QUINCEOS),
            Map.entry("exa", EXA),
            Map.entry("droidix", DROIDIX),
            Map.entry("chromo_standard", CHROMO_STANDARD),
            Map.entry("chromo_advanced", CHROMO_ADVANCED),
            Map.entry("chromo_exa", CHROMO_EXA),
            Map.entry("quinceos_30", QUINCEOS_30),
            Map.entry("openwindows", OPENWINDOWS),
            Map.entry("solarix_sun", SOLARIX_SUN),
            Map.entry("solarix_prophet", SOLARIX_PROPHET),
            Map.entry("ctwm", CTWM),
            Map.entry("cachyos", CACHYOS),
            Map.entry("ubuntu", UBUNTU),
            Map.entry("debian", DEBIAN),
            Map.entry("fedora", FEDORA),
            Map.entry("nixos", NIXOS),
            Map.entry("arch", ARCH),
            Map.entry("gentoo", GENTOO),
            Map.entry("netbsd", NETBSD),
            Map.entry("gnome_exa", GNOME_EXA),
            Map.entry("plasma_exa", PLASMA_EXA),
            Map.entry("cinnamon_exa", CINNAMON_EXA),
            Map.entry("cde", CDE),
            Map.entry("pattern_bricks", PATTERN_BRICKS),
            Map.entry("pattern_buttons", PATTERN_BUTTONS),
            Map.entry("pattern_quarry", PATTERN_QUARRY),
            Map.entry("pattern_weave", PATTERN_WEAVE),
            Map.entry("pattern_azul_light", PATTERN_AZUL_LIGHT),
            Map.entry("pattern_bubbles_poppy", PATTERN_BUBBLES_POPPY),
            Map.entry("pattern_candy_bar", PATTERN_CANDY_BAR),
            Map.entry("pattern_foundation", PATTERN_FOUNDATION),
            Map.entry("pattern_quarry_stone", PATTERN_QUARRY_STONE),
            Map.entry("pattern_waves_sunny", PATTERN_WAVES_SUNNY));

    private WallpaperNames() {
    }

    /** The name of the wallpaper kept under that id; another mod's goes by its own id's words. */
    static String of(final String id) {
        final TextKey named = BY_ID.get(id);
        return named != null ? GameText.resolve(named) : id.substring(id.indexOf(':') + 1).replace('_', ' ');
    }
}
