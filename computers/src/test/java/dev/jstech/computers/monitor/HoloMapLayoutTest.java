/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.monitor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.monitor.HoloMapLayout.Floors;
import dev.jstech.computers.monitor.HoloMapLayout.Stand;
import org.junit.jupiter.api.Test;

/** The hologram's Map: three floors, the Mainframe in the middle, nothing over anything else and all of it readable. */
class HoloMapLayoutTest {

    private static final double WIDE = 3.6;
    private static final double TALL = 2.4;
    private static final double DEEP = 2.7;
    private static final double NAME = 0.12;

    @Test
    void stand_putsTheMainframeInTheMiddleOfItsRow() {
        final Floors floors = HoloMapLayout.stand(1, 6, 7, WIDE, TALL, DEEP, NAME);

        assertEquals(14, floors.stands().size());
        assertEquals(0.0, floors.stands().get(1).x());
        assertEquals(0.0, floors.stands().get(1).z());
    }

    @Test
    void stand_putsTheWayOutOverAllAndTheUsersBelow() {
        final Floors floors = HoloMapLayout.stand(2, 5, 6, WIDE, TALL, DEEP, NAME);

        final double lowestTop = Math.min(floors.stands().get(0).y(), floors.stands().get(1).y());
        final double mainframe = floors.stands().get(2).y();
        assertTrue(lowestTop > mainframe, "the way out over the Mainframe");
        for (final Stand user : floors.stands().subList(7, 13)) {
            assertTrue(user.y() < mainframe, "a user's machine under the Mainframe");
        }
    }

    @Test
    void stand_keepsEveryMachineApartFromEveryOther() {
        for (final int[] network : new int[][] {{0, 1, 0}, {1, 3, 10}, {3, 9, 12}, {6, 26, 24}}) {
            final Floors floors = HoloMapLayout.stand(network[0], network[1], network[2], WIDE, TALL, DEEP, NAME);
            for (int i = 0; i < floors.stands().size(); i++) {
                for (int k = 0; k < i; k++) {
                    final Stand one = floors.stands().get(i);
                    final Stand other = floors.stands().get(k);
                    assertTrue(Math.abs(one.y() - other.y()) > 1.0
                            || Math.abs(one.x() - other.x()) >= HoloMapLayout.SLOT - 1.0E-6, one + " and " + other);
                }
            }
        }
    }

    @Test
    void stand_staysInItsRoom() {
        for (final int[] network : new int[][] {{0, 1, 0}, {1, 6, 7}, {2, 12, 30}}) {
            final Floors floors = HoloMapLayout.stand(network[0], network[1], network[2], WIDE, TALL, DEEP, NAME);
            assertTrue(floors.wide() * floors.scale() <= WIDE + 1.0E-6);
            assertTrue(floors.tall() * floors.scale() <= TALL + 1.0E-6);
            for (final Stand stand : floors.stands()) {
                assertTrue(stand.y() * floors.scale() >= NAME - 1.0E-6, "room for its name under " + stand);
                assertTrue(Math.abs(stand.z()) <= HoloMapLayout.DEEP / 2.0);
            }
        }
    }

    @Test
    void stand_drawsFourteenMachinesLargeEnoughToTellApart() {
        final Floors floors = HoloMapLayout.stand(1, 6, 7, WIDE, TALL, DEEP, NAME);

        assertTrue(floors.scale() > 0.25, "a computer a quarter of a block tall at the least: " + floors.scale());
    }

    @Test
    void size_drawsALargeMachineLargerButByLessThanItIs() {
        assertEquals(1.0, HoloMapLayout.size(1.0));
        assertTrue(HoloMapLayout.size(3.0) > 1.3 && HoloMapLayout.size(3.0) < 1.6);
    }
}
