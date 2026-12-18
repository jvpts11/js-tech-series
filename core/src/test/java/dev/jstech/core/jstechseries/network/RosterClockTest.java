/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import dev.jstech.core.uuid.NetworkUuid;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RosterClockTest {

    @Test
    void of_isZeroForANetworkNeverSeen() {
        assertEquals(0L, new RosterClock().of(NetworkUuid.random()));
    }

    @Test
    void changed_movesOnlyThatNetworksStamp() {
        final RosterClock clock = new RosterClock();
        final NetworkUuid a = NetworkUuid.random();
        final NetworkUuid b = NetworkUuid.random();
        clock.changed(a);
        final long bBefore = clock.of(b);
        clock.changed(a);
        assertEquals(bBefore, clock.of(b));
        assertNotEquals(0L, clock.of(a));
    }

    @Test
    void clear_neverGivesBackAStampSeenBefore() {
        final RosterClock clock = new RosterClock();
        final NetworkUuid network = NetworkUuid.random();
        clock.changed(network);
        final long before = clock.of(network);
        clock.clear();
        assertEquals(0L, clock.of(network), "cleared, the network is unseen");
        clock.changed(network);
        assertTrue(clock.of(network) > before, "and seen again, its stamp is newer than any kept from before");
    }
}
