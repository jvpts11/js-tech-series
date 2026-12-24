/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Taking many cables out of the network at once, as a structure that moves does: the networks of what is left are what
 * taking them out one by one would leave, and a network none of them carried is not touched.
 */
class ConnectivityRemovalTest {

    private static final long OWNER = 9_000L;
    private static final long OTHER_OWNER = 9_001L;
    private static final long OTHERS = 100L;
    private static final int LENGTH = 5;

    private ConnectivityIndex index;
    private NetworkUuid network;
    private NetworkUuid other;

    @BeforeEach
    void setUp() {
        this.index = new ConnectivityIndex();
        this.network = NetworkUuid.random();
        this.other = NetworkUuid.random();
        line(0);
        this.index.assignUuid(0, this.network);
        this.index.anchor(OWNER, this.network, Set.of(0L));
        line(OTHERS);
        this.index.assignUuid(OTHERS, this.other);
        this.index.anchor(OTHER_OWNER, this.other, Set.of(OTHERS));
    }

    @Test
    void removeTogether_keepsTheNetworkOfWhatStaysWithItsOwner() {
        this.index.removeTogether(List.of(3L, 4L));

        assertEquals(Optional.of(this.network), this.index.networkOf(0));
        assertEquals(Optional.of(this.network), this.index.networkOf(2));
        assertTrue(this.index.joinedNetwork(3).isEmpty() && !this.index.contains(3));
    }

    @Test
    void removeTogether_takesTheNetworkFromWhatIsCutFromItsOwner() {
        this.index.removeTogether(List.of(0L, 1L));

        assertTrue(this.index.joinedNetwork(2).isEmpty(), "the only cable its owner touched is gone");
        assertTrue(this.index.joinedNetwork(4).isEmpty());
    }

    @Test
    void removeTogether_leavesANetworkNoneOfThemCarried() {
        this.index.removeTogether(List.of(0L, 2L, 4L));

        for (long each = OTHERS; each < OTHERS + LENGTH; each++) {
            assertEquals(Optional.of(this.other), this.index.networkOf(each));
        }
    }

    @Test
    void removeTogether_leavesWhatTakingThemOutOneByOneLeaves() {
        final ConnectivityIndex apart = new ConnectivityIndex();
        final ConnectivityIndex first = this.index;
        this.index = apart;
        line(0);
        apart.assignUuid(0, this.network);
        apart.anchor(OWNER, this.network, Set.of(0L));

        first.removeTogether(List.of(2L, 4L));
        apart.onCableRemoved(2);
        apart.onCableRemoved(4);

        for (long each = 0; each < LENGTH; each++) {
            assertEquals(apart.networkOf(each), first.networkOf(each), "at " + each);
            assertEquals(apart.contains(each), first.contains(each));
        }
    }

    @Test
    void place_afterARemovalInheritsNoNetworkThatIsGone() {
        this.index.removeTogether(List.of(0L, 1L, 2L, 3L, 4L));

        this.index.onCablePlaced(50, Set.of());
        this.index.onCablePlaced(51, Set.of());

        assertTrue(this.index.joinedNetwork(50).isEmpty() && this.index.joinedNetwork(51).isEmpty(),
                "a new cable is on no network, whatever the ones before it were on");
    }

    /* A line of cables from {@code start} on, each joined to the one before. */
    private void line(final long start) {
        for (int each = 0; each < LENGTH; each++) {
            this.index.onCablePlaced(start + each, each == 0 ? Set.of() : Set.of(start + each - 1));
        }
    }
}
