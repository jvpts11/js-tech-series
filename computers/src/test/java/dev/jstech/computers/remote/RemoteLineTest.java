/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class RemoteLineTest {

    @Test
    void of_isTheKindOfTheCableWhateverItsEra() {
        assertEquals(RemoteLine.FIBRE, RemoteLine.of(new DataLink(DataLine.BACKBONE, HardwareEra.STANDARD)));
        assertEquals(RemoteLine.FIBRE, RemoteLine.of(new DataLink(DataLine.BACKBONE, HardwareEra.LEGACY)));
        assertEquals(RemoteLine.FIBRE, RemoteLine.of(new DataLink(DataLine.HPC, HardwareEra.ADVANCED)));
        assertEquals(RemoteLine.ETHERNET, RemoteLine.of(new DataLink(DataLine.ACCESS, HardwareEra.EXA)));
        assertEquals(RemoteLine.WAN, RemoteLine.of(new DataLink(DataLine.LONG_DISTANCE, HardwareEra.EXA)));
        assertEquals(RemoteLine.TELEPHONE, RemoteLine.of(new DataLink(DataLine.LONG_DISTANCE, HardwareEra.VINTAGE)));
    }

    @Test
    void picture_isTheOneTheLineCarries() {
        assertEquals("full picture, 60 frames a second", RemoteLine.FIBRE.picture().english());
        assertEquals("full picture, 30 frames a second", RemoteLine.ETHERNET.picture().english());
        assertEquals("fewer colours, 15 frames a second", RemoteLine.WAN.picture().english());
        assertEquals("grey picture, 2 frames a second", RemoteLine.TELEPHONE.picture().english());
        assertTrue(RemoteLine.WAN.fewerColours() && !RemoteLine.WAN.grey());
        assertTrue(RemoteLine.TELEPHONE.grey() && !RemoteLine.TELEPHONE.fewerColours());
        assertFalse(RemoteLine.ETHERNET.fewerColours() || RemoteLine.ETHERNET.grey());
    }

    @Test
    void orWorse_keepsTheLineThatCarriesLess() {
        assertEquals(RemoteLine.ETHERNET, RemoteLine.FIBRE.orWorse(RemoteLine.ETHERNET));
        assertEquals(RemoteLine.TELEPHONE, RemoteLine.TELEPHONE.orWorse(RemoteLine.WAN));
        assertEquals(RemoteLine.WAN, RemoteLine.WAN.orWorse(RemoteLine.WAN));
    }

    @Test
    void byId_readsBackEachLineAndEthernetForNone() {
        for (final RemoteLine line : RemoteLine.values()) {
            assertEquals(line, RemoteLine.byId(line.id()));
        }
        assertEquals(RemoteLine.ETHERNET, RemoteLine.byId(9));
    }
}
