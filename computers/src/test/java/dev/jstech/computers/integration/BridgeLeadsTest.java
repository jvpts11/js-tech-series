/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.uuid.NetworkUuid;
import org.junit.jupiter.api.Test;

class BridgeLeadsTest {

    @Test
    void leads_isTheFirstBridgeBetweenTheSameTwoNetworksAlone() {
        final NetworkUuid ours = NetworkUuid.random();
        final Object grid = new Object();
        final Object first = new Object();
        final Object second = new Object();

        assertTrue(BridgeLeads.leads(ours, grid, first, 10L));
        assertFalse(BridgeLeads.leads(ours, grid, second, 10L), "one speaks for the two networks");
        assertFalse(BridgeLeads.leads(ours, grid, second, 11L), "whichever of them ticks first the next time");
        assertTrue(BridgeLeads.leads(ours, grid, first, 11L));
    }

    @Test
    void leads_passesToTheNextOnceTheFirstStopsSayingSo() {
        final NetworkUuid ours = NetworkUuid.random();
        final Object grid = new Object();
        final Object first = new Object();
        final Object second = new Object();

        assertTrue(BridgeLeads.leads(ours, grid, first, 20L));
        assertFalse(BridgeLeads.leads(ours, grid, second, 21L));
        assertTrue(BridgeLeads.leads(ours, grid, second, 22L), "the first said nothing for two ticks");
        assertFalse(BridgeLeads.leads(ours, grid, first, 23L), "back again, it waits its turn");
    }

    @Test
    void leads_tellsOtherNetworksApart() {
        final Object grid = new Object();
        final Object other = new Object();
        final NetworkUuid ours = NetworkUuid.random();

        assertTrue(BridgeLeads.leads(ours, grid, new Object(), 30L));
        assertTrue(BridgeLeads.leads(ours, other, new Object(), 30L), "another network of the other mod's");
        assertTrue(BridgeLeads.leads(NetworkUuid.random(), grid, new Object(), 30L), "another network of ours");
    }
}
