/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/* What a site still has of its sellers', and they are to have back: counted by what got home, never by what left. */
class SoukGoingHomeTest {

    private static final String ITEM = "minecraft:diamond";
    private static final int COUNT = 64;

    private SoukSite site;
    private SoukSite.Listing listing;

    @BeforeEach
    void setUp() {
        this.site = new SoukSite("srv");
        this.site.join("Steve", "h1", "trc1qsteve", 1L);
        this.site.join("Alex", "h2", "trc1qalex", 1L);
        this.listing = this.site.list("Steve", SoukSite.Kind.ITEM, "Diamonds", "", 1_000_000L, ITEM, COUNT, "", "",
                0, 3L);
    }

    @Test
    void goesHome_holdsTheItemsOfAClosedListingUntilTheyAreHome() {
        this.site.close(this.listing.id(), "Steve");
        this.site.goesHome(this.listing.id(), COUNT);

        assertEquals(List.of(this.listing), this.site.listingsGoingHome());
        assertEquals(COUNT, this.site.heldOf(ITEM), "nobody else may put them up meanwhile");
        assertEquals(COUNT, this.site.wentHome(this.listing.id(), 0L), "a send that moved none changes nothing");
        assertEquals(COUNT - 20, this.site.wentHome(this.listing.id(), 20L));
        assertEquals(COUNT - 20L, this.site.heldOf(ITEM));
        assertEquals(0, this.site.wentHome(this.listing.id(), COUNT));
        assertTrue(this.site.listingsGoingHome().isEmpty());
        assertEquals(0L, this.site.heldOf(ITEM));
    }

    @Test
    void cameIn_shortOfItsItems_leavesWhatCameToGoHome() {
        this.site.comingIn(this.listing.id());

        assertFalse(this.site.cameIn(this.listing.id(), false));
        this.site.goesHome(this.listing.id(), 10L);

        assertTrue(this.listing.closed());
        assertEquals(10, this.listing.goingHome());
    }

    @Test
    void sent_countsARefundedOrdersItemsHomeToo() {
        final SoukSite.Order order = this.site.buy(this.listing.id(), "Alex", "network:x", "trc1qalex", 10L, 4L);
        this.site.sent(order.id(), 10L);
        this.site.dispute(order.id(), "Alex", "only ten came");
        this.site.decide(order.id(), false);

        assertEquals(COUNT - 40, this.site.sent(order.id(), 30L), "thirty more are home at their seller's");
        assertEquals(COUNT - 40L, this.site.heldOf(ITEM), "and the rest is still here for them");
        assertTrue(order.goesBack());
    }
}
