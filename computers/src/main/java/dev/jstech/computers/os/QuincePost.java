/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.Objects;

/**
 * What the self-test of a machine with its maker's own firmware puts on the glass, beside what every self-test does:
 * whose firmware it is, and of one of Quince's (computers/docs/design/quince.md) how the machine starts, whether it
 * stands at the start-up choices a sneaking power-on opened, and whether its parts make no computer, which is the Sad
 * Quince's.
 *
 * @param house   whose firmware it is
 * @param start   how one of Quince's starts; {@link QuinceStart#NONE} for any other machine
 * @param choices whether it stands at its start-up choices
 * @param fault   whether it stands at a hardware fault, the self-test's complaint naming it
 */
public record QuincePost(FirmwareHouse house, QuinceStart start, boolean choices, boolean fault) {

    /** What a machine with a PC's firmware shows: nothing of any maker's. */
    public static final QuincePost NONE = new QuincePost(FirmwareHouse.PC, QuinceStart.NONE, false, false);

    public QuincePost {
        Objects.requireNonNull(house, "house");
        Objects.requireNonNull(start, "start");
    }

    /** Whether the machine is one of Quince's, so its firmware draws its self-test in pictures. */
    public boolean quince() {
        return start != QuinceStart.NONE;
    }

    /** Whether it is of another of the makers with a firmware of their own, which tests itself in its own words. */
    public boolean otherHouse() {
        return house.own() && !quince();
    }
}
