/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;

import java.util.Map;

/**
 * Who made a machine or a system, and when.
 *
 * <p>Every firmware banner and system greeting used to carry the same present-day line, so a machine
 * built from parts three decades old booted claiming a copyright from this year. A banner is one of the
 * few places the fiction states its own age out loud, so it says the year that machine's era belongs to
 * and names the house that wrote its software, which each system carries as its {@link SoftwareHouse}.
 *
 * <p>Pure text and numbers, no rendering, so a screen on either firmware can share it.
 */
public final class Branding {

    /** The hardware house: the machines, their boards, and the firmware that posts them. */
    public static final String HARDWARE_HOUSE = "JSC Technologies";

    /**
     * The year a system was released, for the ones whose names say it, keyed by the name the system prints
     * of itself. Everything else falls back to its era's year, which is what a banner needs: a decade, not
     * a date.
     */
    private static final Map<String, Integer> RELEASE_YEARS = Map.ofEntries(
            Map.entry("MC-DOS", 1987),
            Map.entry("MC-NET", 1992),
            Map.entry("Frames 95", 1995),
            Map.entry("Frames XP", 2001),
            Map.entry("Frames XP 64-Bit Edition", 2003),
            Map.entry("Frames Server 2003", 2003),
            Map.entry("Frames Server 2008", 2008),
            Map.entry("Frames 7", 2009),
            Map.entry("Frames 10", 2015),
            Map.entry("Frames 11", 2021),
            Map.entry("Solarix 2", 1996),
            Map.entry("Solarix 8", 2000),
            Map.entry("Solarix 9", 2002),
            Map.entry("Solarix 10", 2005),
            Map.entry("Prophet Solarix 11", 2011),
            Map.entry("Prophet Solarix 11.4", 2018),
            Map.entry("PK-UX 11i v1.5", 2001),
            Map.entry("PK-UX 11i v2", 2003),
            Map.entry("PK-UX 11i v3", 2007),
            Map.entry("NetBSD", 2024),
            Map.entry("NixOS", 2025),
            Map.entry("CachyOS", 2025),
            Map.entry("ChromoOS", 2023));

    /**
     * The version a system gives for itself where its prompt opens on one, keyed by the name it prints of itself: every
     * Frames from XP on, whose two lines of servers and whose 64 bit XP have versions of their own.
     */
    private static final Map<String, String> BUILDS = Map.of(
            "Frames XP", "5.1.2600",
            "Frames XP 64-Bit Edition", "5.2.3790",
            "Frames Server 2003", "5.2.3790",
            "Frames Server 2008", "6.0.6003",
            "Frames 7", "6.1.7601",
            "Frames 10", "10.0.19045",
            "Frames 11", "10.0.22631",
            "Frames 12", "10.0.26100");
    /* The one system whose prompt says its own name beside its house's, as it did in its day; the rest say the line. */
    private static final String NAMED_WHOLE = "Frames XP";
    /*
     * The firmware version an era's machines carry: the Transition has the same blue BIOS as the Legacy boards, a
     * later version of it, and the boards from the Standard on carry the last.
     */
    private static final EraTable<String> BIOS_VERSIONS = EraTable.of("1.02")
            .from(HardwareEra.LEGACY, "2.41")
            .from(HardwareEra.TRANSITION, "3.10")
            .from(HardwareEra.STANDARD, "4.06");

    private Branding() {
    }

    /** The build that system's prompt opens on, or empty for one whose prompt names none. */
    public static String systemBuild(final String osName) {
        return BUILDS.getOrDefault(osName == null ? "" : osName.trim(), "");
    }

    /**
     * The name a system's prompt says over its build: its house and its family, the edition's number dropped, the way
     * those prompts named the line rather than the release ({@code Midsoft Frames}).
     */
    public static String systemLine(final String osName) {
        final String name = osName == null ? "" : osName.trim();
        final int space = name.equals(NAMED_WHOLE) ? -1 : name.indexOf(' ');
        return houseOf(name).name() + " " + (space > 0 ? name.substring(0, space) : name);
    }

    /** The year the machines of an era were built, for a firmware banner; the Standard's for no era. */
    public static int year(final Era era) {
        return (era == null ? HardwareEra.STANDARD : era).year();
    }

    /** The year a system shipped: its own, where its name says so, else its era's. */
    public static int osYear(final String osName, final Era era) {
        final Integer own = RELEASE_YEARS.get(osName == null ? "" : osName.trim());
        return own != null ? own : year(era);
    }

    /** The firmware version an era's machines carry, so a 1987 board does not claim a modern BIOS. */
    public static String biosVersion(final Era era) {
        return era == null ? BIOS_VERSIONS.get(HardwareEra.STANDARD) : BIOS_VERSIONS.get(era);
    }

    /** The firmware banner's first line: who built the board and which firmware it runs. */
    public static String biosBanner(final Era era) {
        return HARDWARE_HOUSE + " BIOS v" + biosVersion(era);
    }

    /** The copyright line under a firmware banner. */
    public static String firmwareCopyright(final Era era) {
        return "Copyright (C) " + year(era) + " " + HARDWARE_HOUSE;
    }

    /**
     * The house of the system that prints itself as {@code osName}. Screens carry the system's name, not its
     * definition, so the lookup goes by the name the registry knows; an unknown name falls back to the house
     * that writes the Frames line, which is what every banner said before systems named their makers.
     */
    public static SoftwareHouse houseOf(final String osName) {
        final String wanted = osName == null ? "" : osName.trim();
        for (final OsDef os : OsRegistry.oses()) {
            if (os.displayName().equals(wanted)) {
                return os.house();
            }
        }
        // A system a player wrote names its own house, its author's.
        for (final OsDef os : PlayerSystems.oses()) {
            if (os.displayName().equals(wanted)) {
                return os.house();
            }
        }
        return SoftwareHouse.MIDSOFT;
    }

    /** The copyright line a system prints under its own name. */
    public static String systemCopyright(final String osName, final Era era) {
        return "(C) " + osYear(osName, era) + " " + houseOf(osName).legalName();
    }
}
