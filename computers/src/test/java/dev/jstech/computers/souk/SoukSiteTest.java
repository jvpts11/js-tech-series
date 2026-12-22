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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoukSiteTest {

    private SoukSite site;

    private static final long TRC = 100_000_000L;

    @BeforeEach
    void setUp() {
        site = new SoukSite("srv");
        site.setFee(20, "trc1qowner");
        site.join("Steve", "h1", "trc1qsteve", 1L);
        site.join("Alex", "h2", "trc1qalex", 1L);
    }

    @Test
    void join_refusesATakenNameAndOneWithASpace() {
        assertEquals(SoukSite.JoinResult.TAKEN, site.join("steve", "x", "trc1qx", 2L));
        assertEquals(SoukSite.JoinResult.BAD_NAME, site.join("A B", "x", "trc1qx", 2L));
        assertEquals(SoukSite.JoinResult.NO_PAYOUT, site.join("Kai", "x", "", 2L));
        assertTrue(site.signIn("STEVE", "h1"));
        assertFalse(site.signIn("Steve", "wrong"));
    }

    @Test
    void buy_ofItems_paysTheSellerLessTheFeeWhenDelivered() {
        final SoukSite.Listing listed = site.list("Steve", SoukSite.Kind.ITEM, "64 Diamonds", "", 540 * TRC,
                "minecraft:diamond", 64, "", "", 0, 3L);
        assertNotNull(listed);
        assertEquals(64L, site.heldOf("minecraft:diamond"));

        final SoukSite.Order order = site.buy(listed.id(), "Alex", "Mesa Works", "trc1qalex", 10L, 4L);

        assertNotNull(order);
        assertFalse(listed.open());
        assertEquals(SoukSite.OrderState.PAID, order.state());
        final List<SoukSite.Payout> paid = site.delivered(order.id(), "Mesa Works");
        assertEquals(2, paid.size());
        assertEquals(540 * TRC * 98 / 100, paid.get(0).amount());
        assertEquals("trc1qsteve", paid.get(0).address());
        assertEquals(540 * TRC * 2 / 100, paid.get(1).amount());
        assertEquals(SoukSite.PayoutKind.FEE, paid.get(1).kind());
        assertTrue(site.delivered(order.id(), "again").isEmpty());
    }

    @Test
    void buy_refusesTheSellersOwnListing() {
        final SoukSite.Listing listed = site.list("Steve", SoukSite.Kind.OTHER, "I build", "", TRC, "", 0, "", "",
                0, 3L);

        assertNull(site.buy(listed.id(), "Steve", "", "trc1qsteve", 10L, 4L));
    }

    @Test
    void file_sellsACopyEachUntilItsLimit() {
        final SoukSite.Listing listed = site.list("Alex", SoukSite.Kind.FILE, "Sorter script", "", 3 * TRC, "", 0,
                "sorter.sigma", "code", 2, 3L);
        site.join("Kai", "h3", "trc1qkai", 1L);

        final SoukSite.Order first = site.buy(listed.id(), "Steve", "", "trc1qsteve", 10L, 4L);
        assertEquals(SoukSite.OrderState.DELIVERED, first.state());
        assertEquals(2, site.filePaid(first.id()).size());
        assertTrue(listed.open());
        site.buy(listed.id(), "Kai", "", "trc1qkai", 11L, 4L);

        assertFalse(listed.open());
    }

    @Test
    void other_holdsTheTrcUntilConfirmedOrThreeDaysPass() {
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "I build your house", "", 300 * TRC,
                "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalex", 100L, 4L);

        assertTrue(site.releaseDue(100L + SoukSite.HOLD_TICKS - 1).isEmpty());
        assertEquals(2, site.releaseDue(100L + SoukSite.HOLD_TICKS).size());
        assertEquals(SoukSite.OrderState.CONFIRMED, order.state());
    }

    @Test
    void confirm_paysAtOnceOnlyForItsBuyer() {
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "I build your house", "", 300 * TRC,
                "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalex", 100L, 4L);

        assertTrue(site.confirm(order.id(), "Steve").isEmpty());
        assertEquals(2, site.confirm(order.id(), "Alex").size());
    }

    @Test
    void dispute_isDecidedByTheAdmin_aRefundGoingBackToThePayingWallet() {
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "I build your house", "", 300 * TRC,
                "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalexcold", 100L, 4L);

        assertTrue(site.dispute(order.id(), "Alex", "half built"));
        assertEquals(1, site.disputes().size());
        assertTrue(site.releaseDue(100L + SoukSite.HOLD_TICKS).isEmpty());
        final List<SoukSite.Payout> refund = site.decide(order.id(), false);

        assertEquals(1, refund.size());
        assertEquals("trc1qalexcold", refund.get(0).address());
        assertEquals(300 * TRC, refund.get(0).amount());
        assertEquals(SoukSite.OrderState.REFUNDED, order.state());
    }

    @Test
    void rate_countsOnceAfterThePayout() {
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "Job", "", TRC, "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalex", 100L, 4L);

        assertFalse(site.rate(order.id(), "Alex", 5));
        site.confirm(order.id(), "Alex");
        assertTrue(site.rate(order.id(), "Alex", 4));
        assertFalse(site.rate(order.id(), "Alex", 5));

        assertEquals(40, site.account("Steve").ratingTenths());
    }

    @Test
    void browse_filtersByKindAndTitleNewestFirst() {
        site.list("Steve", SoukSite.Kind.ITEM, "64 Diamonds", "", TRC, "minecraft:diamond", 64, "", "", 0, 3L);
        site.list("Alex", SoukSite.Kind.FILE, "Blast furnace plans", "", TRC, "", 0, "a.blz", "x", 0, 3L);
        site.list("Steve", SoukSite.Kind.ITEM, "32 Golden Apples", "", TRC, "minecraft:golden_apple", 32, "", "", 0,
                3L);

        assertEquals(3, site.browse(null, "").size());
        assertEquals("32 Golden Apples", site.browse(SoukSite.Kind.ITEM, "").get(0).title());
        assertEquals(1, site.browse(null, "diamond").size());
    }

    @Test
    void fee_withNoAddressTakesNothing() {
        site.setFee(500, "");
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "Job", "", TRC, "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalex", 100L, 4L);

        final List<SoukSite.Payout> paid = site.confirm(order.id(), "Alex");

        assertEquals(1, paid.size());
        assertEquals(TRC, paid.get(0).amount());
    }

    @Test
    void owed_keepsEachPayoutUntilSettled() {
        final SoukSite.Listing house = site.list("Steve", SoukSite.Kind.OTHER, "Job", "", TRC, "", 0, "", "", 0, 3L);
        final SoukSite.Order order = site.buy(house.id(), "Alex", "", "trc1qalex", 100L, 4L);
        site.confirm(order.id(), "Alex");

        assertEquals(2, site.owed().size());
        site.settled(site.owed().get(0));

        assertEquals(1, site.owed().size());
        assertEquals(SoukSite.PayoutKind.FEE, site.owed().get(0).kind());
    }

    @Test
    void join_admin_onlyFromTheSitesOwnNetwork_andTakesTheFee() {
        final SoukSite fresh = new SoukSite("srv");
        final SoukSite.WalletRef wallet = new SoukSite.WalletRef("trc1qowner", "main", "computer:srv", true);

        assertEquals(SoukSite.JoinResult.ADMIN_ELSEWHERE, fresh.join("admin", "h", wallet, 1L, false));
        assertEquals(SoukSite.JoinResult.MADE, fresh.join("admin", "h", wallet, 1L, true));
        assertEquals("trc1qowner", fresh.feeAddress());
        assertTrue(SoukSite.isAdmin("Admin"));
    }

    @Test
    void wallets_payoutWalletCannotBeRemovedAndPayoutMoves() {
        site.addWallet("Steve", new SoukSite.WalletRef("trc1qcold", "cold", "coldkey", false));

        assertFalse(site.removeWallet("Steve", "trc1qsteve"));
        site.setPayout("Steve", "trc1qcold");

        assertEquals("trc1qcold", site.account("Steve").payout());
        assertTrue(site.removeWallet("Steve", "trc1qsteve"));
        assertEquals(1, site.account("Steve").wallets().size());
    }

    @Test
    void setPayout_refusesAnAddressTheAccountDoesNotHave() {
        site.setPayout("Steve", "trc1qnobody");

        assertEquals("trc1qsteve", site.account("Steve").payout());
    }

    @Test
    void ordersWaiting_listsItemsPaidAndNotSent() {
        final SoukSite.Listing listed = site.list("Steve", SoukSite.Kind.ITEM, "Iron", "", TRC, "item", 8, "", "", 0,
                3L);
        final SoukSite.Order order = site.buy(listed.id(), "Alex", "network:x", "trc1qalex", 10L, 4L);

        assertEquals(1, site.ordersWaiting().size());
        site.delivered(order.id(), "Mesa Works");

        assertTrue(site.ordersWaiting().isEmpty());
        assertEquals("Mesa Works", order.deliveredTo());
    }

    @Test
    void setPassword_needsTheOldOne() {
        assertFalse(site.setPassword("Steve", "wrong", "h9"));
        assertTrue(site.setPassword("Steve", "h1", "h9"));
        assertTrue(site.signIn("Steve", "h9"));
    }

    @Test
    void newSellers_countsTheLastSevenDays() {
        site.join("Kai", "h3", "trc1qkai", 20L);

        assertEquals(1, site.newSellers(22L));
        assertEquals(3, site.newSellers(5L));
    }

    @Test
    void saved_restoresAccountsListingsAndOrders() {
        final SoukSite.Listing listed = site.list("Steve", SoukSite.Kind.OTHER, "Job", "", TRC, "", 0, "", "", 0, 3L);
        site.buy(listed.id(), "Alex", "", "trc1qalex", 100L, 4L);
        site.message("Alex", "Steve", listed.id(), "Hello", 4L);

        final SoukSite copy = SoukSite.restore(site.saved());

        assertEquals(2, copy.accounts().size());
        assertEquals("Job", copy.listing(listed.id()).title());
        assertEquals(1, copy.ordersOf("Alex").size());
        assertEquals(1, copy.messagesOf("Steve").size());
        assertEquals(20, copy.feePermille());
        assertEquals(site.owed(), copy.owed());
    }
}
