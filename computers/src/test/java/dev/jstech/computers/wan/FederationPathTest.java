/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FederationPathTest {

    private static final NetworkUuid A = NetworkUuid.random();
    private static final NetworkUuid B = NetworkUuid.random();
    private static final NetworkUuid C = NetworkUuid.random();
    private static final DataLink LINE = new DataLink(DataLine.LONG_DISTANCE, HardwareEra.STANDARD);

    @Test
    void speedAt_isTheWholeSpeedEveryTickOverLines() {
        final FederationPath path = path(16L, side(A, B, FederationEdge.Pace.LINE));

        assertEquals(16L, path.speedAt(0L));
        assertEquals(16L, path.speedAt(7L));
        assertEquals(1, path.ticksPerItem());
        assertEquals(0, path.lagTicks());
    }

    @Test
    void speedAt_passesOneItemOnlyOnTheTicksOfACall() {
        final FederationPath path = path(1L, side(A, B, new FederationEdge.Pace(7, 4)));

        assertEquals(1L, path.speedAt(14L));
        assertEquals(0L, path.speedAt(15L));
        assertEquals(0L, path.speedAt(20L));
        assertEquals(1L, path.speedAt(21L));
    }

    @Test
    void ticksPerItem_isTheSlowestSideAndLagTheSumOfTheCalls() {
        final FederationPath path = path(1L, side(A, B, FederationEdge.Pace.LINE),
                side(B, C, new FederationEdge.Pace(20, 6)));

        assertEquals(20, path.ticksPerItem());
        assertEquals(6, path.lagTicks());
    }

    @Test
    void byTelephone_marksOnlyACallsSide() {
        assertFalse(side(A, B, FederationEdge.Pace.LINE).byTelephone());
        assertTrue(side(A, B, new FederationEdge.Pace(5, 3)).byTelephone());
    }

    @Test
    void pace_refusesNoTicksBetweenItemsAndANegativeLag() {
        assertThrows(IllegalArgumentException.class, () -> new FederationEdge.Pace(0, 0));
        assertThrows(IllegalArgumentException.class, () -> new FederationEdge.Pace(1, -1));
    }

    private static FederationEdge side(final NetworkUuid from, final NetworkUuid to, final FederationEdge.Pace pace) {
        return new FederationEdge(from, to, 1L, 0, 2L, 0, LINE, 1_000L, PortSettings.NEW, pace);
    }

    private static FederationPath path(final long speed, final FederationEdge... out) {
        final List<NetworkUuid> networks = new ArrayList<>();
        networks.add(out[0].from());
        for (final FederationEdge side : out) {
            networks.add(side.to());
        }
        return new FederationPath(networks, List.of(out), PortSettings.NEW, speed);
    }
}
