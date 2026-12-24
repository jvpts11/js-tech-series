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

/* An order of items disputed before they were delivered: whoever the admin finds for, the items follow the TRC. */
class SoukDisputeTest {

    private static final long PRICE = 1_000_000L;
    private static final String ITEM = "minecraft:diamond";
    private static final int COUNT = 64;

    private SoukSite site;
    private SoukSite.Order order;

    @BeforeEach
    void setUp() {
        this.site = new SoukSite("srv");
        this.site.join("Steve", "h1", "trc1qsteve", 1L);
        this.site.join("Alex", "h2", "trc1qalex", 1L);
        final SoukSite.Listing listed = this.site.list("Steve", SoukSite.Kind.ITEM, "Diamonds", "", PRICE, ITEM,
                COUNT, "", "", 0, 3L);
        this.order = this.site.buy(listed.id(), "Alex", "network:x", "trc1qalex", 10L, 4L);
    }

    @Test
    void decide_forTheSeller_paysThemAndGoesOnDelivering() {
        assertTrue(this.site.dispute(this.order.id(), "Alex", "nothing came"));
        assertTrue(this.site.ordersWaiting().isEmpty(), "in dispute, nothing is sent");
        assertEquals(COUNT, this.site.heldOf(ITEM), "but its items are held for it still");

        final List<SoukSite.Payout> paid = this.site.decide(this.order.id(), true);

        assertEquals("trc1qsteve", paid.getFirst().address());
        assertEquals(List.of(this.order), this.site.ordersWaiting(), "its items are the buyer's still to get");
        assertTrue(this.site.delivered(this.order.id(), "Mesa Works").isEmpty(), "and their seller is paid once");
        assertEquals(SoukSite.OrderState.DELIVERED, this.order.state());
        assertEquals(0L, this.site.heldOf(ITEM));
    }

    @Test
    void decide_forTheSeller_leavesItemsWaitingAtTheirTerminal() {
        this.site.atTerminal(this.order.id(), "counter");
        this.site.dispute(this.order.id(), "Alex", "too far");

        this.site.decide(this.order.id(), true);

        assertEquals(List.of(this.order), this.site.ordersAt("counter"));
    }

    @Test
    void decide_forTheBuyer_sendsTheItemsBackToTheSeller() {
        this.site.sent(this.order.id(), 10L);
        this.site.dispute(this.order.id(), "Alex", "only ten came");

        final List<SoukSite.Payout> refund = this.site.decide(this.order.id(), false);

        assertEquals(PRICE, refund.getFirst().amount());
        assertEquals("trc1qalex", refund.getFirst().address());
        assertEquals(List.of(this.order), this.site.ordersGoingBack());
        assertEquals(COUNT - 10L, this.site.heldOf(ITEM), "what never reached the buyer is the seller's");
        this.site.wentBack(this.order.id());
        assertTrue(this.site.ordersGoingBack().isEmpty());
        assertEquals(0L, this.site.heldOf(ITEM));
    }

    @Test
    void restore_bringsADisputeBackAsItStood() {
        this.site.atTerminal(this.order.id(), "counter");
        this.site.dispute(this.order.id(), "Alex", "too far");

        final SoukSite copy = SoukSite.restore(this.site.saved());
        copy.decide(this.order.id(), true);

        assertEquals(1, copy.ordersAt("counter").size());
        assertFalse(copy.ordersAt("counter").getFirst().goesBack());
    }
}
