/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.id.IStableName;
import java.util.List;

/**
 * A mobile system as it was in its years (computers/docs/design/wireless.md), each a look of its family: Frames Pocket
 * of 2002 and of 2007, the qOS of 2007, 2013 and 2017 on, Droidix of 2009, 2014 and 2019. A portable comes with its
 * own from the factory, with no installer, and keeps it.
 *
 * <p>Each takes room on its device's storage: none on the first Frames Pocket, which ran from its read-only memory,
 * and more with each generation after it (estimates).
 *
 * <p>Each locks its device after a time unused with its screen closed, as its real one did, the times its settings
 * offer and the one it comes set to: qOS's Auto-Lock, a minute (thirty seconds from 2017, which added that time);
 * Droidix's Screen timeout, thirty seconds; Frames Pocket's Power, three minutes.
 *
 * <p>Pure: no part of the game.
 */
public enum MobileSystem implements IStableName {

    FRAMES_POCKET_2002("frames_pocket_2002", MobileFamily.FRAMES_POCKET, 2002, 0, Locks.MINUTES, Locks.THREE_MINUTES),
    FRAMES_POCKET_2007("frames_pocket_2007", MobileFamily.FRAMES_POCKET, 2007, 256, Locks.MINUTES,
            Locks.THREE_MINUTES),
    QOS_2007("qos_2007", MobileFamily.QOS, 2007, 512, Locks.MINUTES, Locks.MINUTE),
    DROIDIX_2009("droidix_2009", MobileFamily.DROIDIX, 2009, 256, Locks.TIMEOUTS, Locks.HALF_MINUTE),
    QOS_2013("qos_2013", MobileFamily.QOS, 2013, 4_096, Locks.MINUTES, Locks.MINUTE),
    DROIDIX_2014("droidix_2014", MobileFamily.DROIDIX, 2014, 2_048, Locks.TIMEOUTS, Locks.HALF_MINUTE),
    QOS_2017("qos_2017", MobileFamily.QOS, 2017, 6_144, Locks.HALF_AND_MINUTES, Locks.HALF_MINUTE),
    DROIDIX_2019("droidix_2019", MobileFamily.DROIDIX, 2019, 8_192, Locks.TIMEOUTS, Locks.HALF_MINUTE);

    /** The auto-lock time that never locks. */
    public static final int NEVER = -1;

    private final String serializedName;
    private final MobileFamily family;
    private final int year;
    private final int footprintMb;
    /* The auto-lock times its settings offer, in seconds, and the one it comes set to. */
    private final List<Integer> lockTimes;
    private final int lockDefault;

    MobileSystem(final String serializedName, final MobileFamily family, final int year, final int footprintMb,
                 final List<Integer> lockTimes, final int lockDefault) {
        this.serializedName = serializedName;
        this.family = family;
        this.year = year;
        this.footprintMb = footprintMb;
        this.lockTimes = lockTimes;
        this.lockDefault = lockDefault;
    }

    /** The family it is a look of. */
    public MobileFamily family() {
        return family;
    }

    /** The year whose look it wears. */
    public int year() {
        return year;
    }

    /** The megabytes of its device's storage it takes. */
    public int footprintMb() {
        return footprintMb;
    }

    /** The auto-lock times its settings offer, in seconds, {@link #NEVER} among them where it has Never. */
    public List<Integer> lockTimes() {
        return lockTimes;
    }

    /** The auto-lock time it comes set to, in seconds. */
    public int lockDefault() {
        return lockDefault;
    }

    /** The version its About page says, the one its real system had in its year. */
    public String version() {
        return switch (this) {
            case FRAMES_POCKET_2002 -> "3.0";
            case FRAMES_POCKET_2007 -> "6.0";
            case QOS_2007 -> "1.0";
            case DROIDIX_2009 -> "2.0";
            case QOS_2013 -> "7.0";
            case DROIDIX_2014 -> "5.0";
            case QOS_2017 -> "11.0";
            case DROIDIX_2019 -> "10";
        };
    }

    /** The number of its build, which its About page says too. */
    public String build() {
        return switch (this) {
            case FRAMES_POCKET_2002 -> "11171";
            case FRAMES_POCKET_2007 -> "17740";
            case QOS_2007 -> "1A543";
            case DROIDIX_2009 -> "ESD20";
            case QOS_2013 -> "11A465";
            case DROIDIX_2014 -> "LRX21";
            case QOS_2017 -> "15A372";
            case DROIDIX_2019 -> "QP1A.190711.020";
        };
    }

    /** The Linux kernel under it, as a Droidix says; empty on the others, which say none. */
    public String kernel() {
        return switch (this) {
            case DROIDIX_2009 -> "2.6.29";
            case DROIDIX_2014 -> "3.10.49";
            case DROIDIX_2019 -> "4.14.85";
            default -> "";
        };
    }

    @Override
    public String serializedName() {
        return serializedName;
    }

    /* The auto-lock times of the systems, in seconds; declared apart, since the constants above take them. */
    private static final class Locks {

        static final int HALF_MINUTE = 30;
        static final int MINUTE = 60;
        static final int THREE_MINUTES = 180;
        /* One to five minutes, or never: qOS's and Frames Pocket's. */
        static final List<Integer> MINUTES = List.of(60, 120, 180, 240, 300, NEVER);
        /* Thirty seconds too, from qOS 2017. */
        static final List<Integer> HALF_AND_MINUTES = List.of(30, 60, 120, 180, 240, 300, NEVER);
        /* Fifteen seconds to half an hour: Droidix's, which never stays on for ever. */
        static final List<Integer> TIMEOUTS = List.of(15, 30, 60, 120, 300, 600, 1_800);

        private Locks() {
        }
    }
}
