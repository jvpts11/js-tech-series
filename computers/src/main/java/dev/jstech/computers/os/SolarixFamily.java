/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * Solarix's systems as a family (computers/docs/design/operating-systems.md): where each sits in its order, and what
 * changed along it. Solarix 2 had OpenWindows and then CDE, 8 and 9 CDE, 10 brought ZFS, DTrace, Zones and the GNOME 2
 * desktop, and from 11 it is Prophet's, after Prophet bought Sun in 2010.
 *
 * <p>Pure: the place every rule that tells the versions apart reads it from, so they cannot come to disagree.
 */
public final class SolarixFamily {

    /** Solarix 2's place in the family. */
    public static final int SOLARIX_2 = 1;
    /** Solarix 8's. */
    public static final int SOLARIX_8 = 2;
    /** Solarix 9's. */
    public static final int SOLARIX_9 = 3;
    /** Solarix 10's, the first with ZFS, DTrace and Zones. */
    public static final int SOLARIX_10 = 4;
    /** Prophet Solarix 11's. */
    public static final int SOLARIX_11 = 5;
    /** Prophet Solarix 11.4's, the last. */
    public static final int SOLARIX_11_4 = 6;

    private SolarixFamily() {
    }

    /** Whether a Solarix at that place keeps its root on a ZFS pool, as every one from Solarix 10 does. */
    public static boolean zfsRoot(final int familyRank) {
        return familyRank >= SOLARIX_10;
    }

    /** Whether a Solarix at that place has DTrace and Zones, which Solarix 10 brought. */
    public static boolean zonesAndDtrace(final int familyRank) {
        return familyRank >= SOLARIX_10;
    }

    /** Whether a Solarix at that place is Prophet's, as every one from Solarix 11 is. */
    public static boolean prophets(final int familyRank) {
        return familyRank >= SOLARIX_11;
    }

    /** Whether a Solarix at that place has Sun's Java Desktop, the GNOME 2 with one panel that Solarix 10 shipped. */
    public static boolean javaDesktop(final int familyRank) {
        return familyRank == SOLARIX_10;
    }

    /**
     * The era of the GNOME that a Solarix at that place comes with, which it has on any machine: GNOME 2 on 10 and on
     * 11, GNOME 3 on 11.4, whose newer faces a newer machine still gives it.
     *
     * @param machine the machine's own era
     */
    public static Era deskEra(final int familyRank, final Era machine) {
        if (familyRank == SOLARIX_10 || familyRank == SOLARIX_11) {
            return HardwareEra.TRANSITION;
        }
        return familyRank == SOLARIX_11_4 && !machine.isAtLeast(HardwareEra.STANDARD) ? HardwareEra.STANDARD : machine;
    }
}
