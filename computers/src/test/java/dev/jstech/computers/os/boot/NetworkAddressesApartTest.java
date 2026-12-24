/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The units of one server, each at an address of its own, and the Mainframe's address told from a machine's. */
class NetworkAddressesApartTest {

    @Test
    void hosts_givesNoTwoUnitsOneAddress() {
        final List<Long> seeds = new ArrayList<>();
        for (long seed = 0L; seed < 200L; seed++) {
            seeds.add(seed);
        }
        final List<String> hosts = NetworkAddresses.hosts(seeds);
        assertEquals(seeds.size(), hosts.size());
        assertEquals(hosts.size(), new HashSet<>(hosts).size());
        assertEquals(NetworkAddresses.host(0L), hosts.getFirst(), "the first keeps the address it has alone");
    }

    @Test
    void mainframeOf_isTheSecondHostOfTheMachinesRange() {
        assertEquals("10.24.0.2", NetworkAddresses.mainframeOf("10.24.3.31"));
        assertEquals("", NetworkAddresses.mainframeOf(""));
    }

    @Test
    void mask_isTheWholeRangesOwn() {
        assertEquals("255.255.0.0", NetworkAddresses.MASK);
    }
}
