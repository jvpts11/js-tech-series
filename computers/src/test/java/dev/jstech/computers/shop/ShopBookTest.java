/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShopBookTest {

    private ShopBook book;

    @BeforeEach
    void setUp() {
        book = new ShopBook("net");
        book.offer(false, "diamond", 10L, Set.of());
        book.offer(false, "blaze_rod", 8L, Set.of("lobby", "market"));
        book.offer(true, "oak_log", 1L, Set.of());
    }

    @Test
    void on_listsWhatATerminalSells_everyTerminalForNoneNamed() {
        assertEquals(2, book.on("Lobby", false).size());
        assertEquals(1, book.on("gate", false).size());
        assertEquals(1, book.on("gate", true).size());
    }

    @Test
    void offer_changesThePriceOfAnItemAlreadyListed() {
        assertTrue(book.offer(false, "diamond", 12L, Set.of()));

        assertEquals(2, book.sells().size());
        assertEquals(12L, book.offerOf(false, "diamond").price());
        assertFalse(book.offer(false, "emerald", 0L, Set.of()));
    }

    @Test
    void remove_takesTheItemOff() {
        assertTrue(book.remove(false, "diamond"));

        assertNull(book.offerOf(false, "diamond"));
        assertFalse(book.remove(false, "diamond"));
    }

    @Test
    void record_countsTheSaleAndTheDaysTakings() {
        book.record(new ShopBook.Sale(41L, 9000L, "lobby", false, "Sold 2 Diamond", 2, 20L, "trc1qbuyer"), "diamond",
                2);
        book.record(new ShopBook.Sale(41L, 9500L, "market", true, "Bought 32 Oak Log", 32, 16L, "trc1qseller"),
                "oak_log", 32);
        book.record(new ShopBook.Sale(40L, 2000L, "lobby", false, "Sold 1 Diamond", 1, 10L, "trc1qbuyer"), "diamond",
                1);

        assertEquals(3L, book.offerOf(false, "diamond").count());
        assertEquals(new ShopBook.Day(20L, 16L, 2L), book.day(41L, null));
        assertEquals(new ShopBook.Day(20L, 0L, 2L), book.day(41L, "lobby"));
        assertEquals("Sold 1 Diamond", book.log().get(0).what());
    }

    @Test
    void saved_restoresTheBook() {
        book.setName("Overworld Supply");
        book.setPayout("trc1qshop", "shop");
        book.setBuyWallet("trc1qtill", "key", "till");

        final ShopBook copy = ShopBook.restore(book.saved());

        assertEquals("Overworld Supply", copy.name());
        assertEquals("trc1qshop", copy.payout());
        assertEquals("key", copy.buyKey());
        assertEquals(2, copy.sells().size());
    }
}
