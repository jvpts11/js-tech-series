/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SiteWeightTest {

    @Test
    void of_weighsASiteByItsListing() {
        final SiteWeight weight = SiteWeight.of(2_400_000L);
        assertEquals(96, weight.baseMb());
        assertEquals(6.2, weight.sessionMb());
        assertEquals(3.3, weight.pageMb());
    }

    @Test
    void capacity_keepsOneSessionsRoomForThePages() {
        assertEquals(66, SiteWeight.of(2_400_000L).capacity(512));
        assertEquals(0, SiteWeight.of(2_400_000L).capacity(64));
    }

    @Test
    void usedMb_addsTheBaseThePagesAndTheSessions() {
        final SiteWeight weight = SiteWeight.of(2_400_000L);
        assertEquals(96 + 59 + 254, weight.usedMb(41, 18));
        assertEquals(254, weight.sessionsMb(41));
        assertEquals(59, weight.pagesMb(18));
    }
}
