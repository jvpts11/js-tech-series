/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.Map;

/**
 * The themes GNOME, KDE Plasma and Cinnamon wear (computers/docs/design/operating-systems.md): each desktop's own, as
 * its makers ship it, those of the distributions, which give their colour, their picture and whether they are dark,
 * and the ones Plasma brings beside its own.
 */
public enum UnixTheme implements IStableName {

    /** What the system the desktop is on comes with: its distribution's theme, or the desktop's own. */
    SYSTEM("system", false),
    /** The desktop as its makers ship it: Adwaita, Breeze, Mint-Y. */
    PLAIN("plain", false),
    UBUNTU("ubuntu", false),
    DEBIAN("debian", true),
    FEDORA("fedora", false),
    MINT("mint", false),
    NIXOS("nixos", true),
    ARCH("arch", false),
    GENTOO("gentoo", false),
    CACHYOS("cachyos", true),
    FREEBSD("freebsd", false),
    OPENBSD("openbsd", true),
    SOLARIX("solarix", false),
    /** Plasma's Breeze with its panel in the dark. */
    TWILIGHT("twilight", false),
    /** Plasma's Oxygen, as Plasma 4 was. */
    OXYGEN("oxygen", false);

    private final String serializedName;
    private final boolean dark;

    private static final StableNames<UnixTheme> NAMES = StableNames.of(UnixTheme.class);
    /** The theme each system comes with, by its id's path. */
    private static final Map<String, UnixTheme> BY_SYSTEM = Map.ofEntries(Map.entry("ubuntu", UBUNTU),
            Map.entry("debian", DEBIAN), Map.entry("fedora", FEDORA), Map.entry("linux_mint", MINT),
            Map.entry("nixos", NIXOS), Map.entry("arch", ARCH), Map.entry("gentoo", GENTOO),
            Map.entry("cachyos", CACHYOS), Map.entry("freebsd", FREEBSD), Map.entry("openbsd", OPENBSD),
            Map.entry("solarix_10", SOLARIX), Map.entry("solarix_11", SOLARIX), Map.entry("solarix_11_4", SOLARIX));

    UnixTheme(final String serializedName, final boolean dark) {
        this.serializedName = serializedName;
        this.dark = dark;
    }

    /** The theme of that name; the system's own for a name none has. */
    public static UnixTheme byName(final String name) {
        return NAMES.byName(name, SYSTEM);
    }

    /** The theme the system of that id's path comes with; the desktop's own for one that has none. */
    public static UnixTheme ofSystem(final String systemPath) {
        return BY_SYSTEM.getOrDefault(systemPath, PLAIN);
    }

    /** This theme on the system of that id's path: the one it comes with, for the system's own. */
    public UnixTheme on(final String systemPath) {
        return this == SYSTEM ? ofSystem(systemPath) : this;
    }

    /** Whether it comes dark. */
    public boolean dark() {
        return this.dark;
    }

    /** Whether it is a distribution's, which any desktop may wear, and not one of Plasma's own. */
    public boolean anyDesktop() {
        return this != TWILIGHT && this != OXYGEN;
    }

    @Override
    public String serializedName() {
        return this.serializedName;
    }
}
