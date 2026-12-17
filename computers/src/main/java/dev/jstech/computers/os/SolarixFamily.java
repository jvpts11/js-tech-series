/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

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
}
