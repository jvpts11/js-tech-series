/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.uuid.NetworkUuid;
import org.junit.jupiter.api.Test;

class HostIdentitiesTest {

    @Test
    void of_isZeroForANetworkNeverChanged() {
        assertEquals(0L, HostIdentities.of(NetworkUuid.random()));
    }

    @Test
    void changed_movesOnlyThatNetworksStamp() {
        final NetworkUuid changed = NetworkUuid.random();
        final NetworkUuid other = NetworkUuid.random();
        HostIdentities.changed(changed);
        final long first = HostIdentities.of(changed);
        HostIdentities.changed(changed);
        assertTrue(first > 0L && HostIdentities.of(changed) > first, "each change moves the network's stamp on");
        assertEquals(0L, HostIdentities.of(other), "and no other network's");
    }

    @Test
    void changed_onNoNetworkIsNothing() {
        final NetworkUuid network = NetworkUuid.random();
        HostIdentities.changed(null);
        assertEquals(0L, HostIdentities.of(network));
    }
}
