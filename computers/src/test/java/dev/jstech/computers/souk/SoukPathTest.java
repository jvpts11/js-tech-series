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

import org.junit.jupiter.api.Test;

class SoukPathTest {

    @Test
    void of_readsTheListingAndItsCheckout() {
        assertEquals(SoukPath.listing(208), SoukPath.of("/listing/208"));
        assertEquals(SoukPath.checkout(208), SoukPath.of("/checkout/208/"));
        assertEquals(SoukPath.Page.HOME, SoukPath.of("/listing/abc").page());
    }

    @Test
    void of_readsTheSearchAndTheMessageTo() {
        assertEquals("golden apples", SoukPath.of("/?q=golden+apples").query());
        assertEquals("Steve", SoukPath.of("/messages?to=Steve").query());
        assertEquals(SoukPath.Page.MESSAGES, SoukPath.of("/messages?to=Steve").page());
    }

    @Test
    void of_readsTheAccountsPagesAndAnUnknownOne() {
        assertEquals(SoukPath.Page.WALLETS, SoukPath.of("/account/wallets").page());
        assertTrue(SoukPath.of("/account/wallets").account());
        assertEquals(SoukPath.Page.MISSING, SoukPath.of("/nowhere").page());
        assertEquals(SoukPath.Page.HOME, SoukPath.of("").page());
    }

    @Test
    void target_writesTheAddressBack() {
        assertEquals("/listing/208", SoukPath.listing(208).target());
        assertEquals("/?q=64+diamonds", SoukPath.search("64 diamonds").target());
        assertEquals("/items", SoukPath.of(SoukPath.Page.ITEMS).target());
    }

    @Test
    void browses_onlyTheListingsPages() {
        assertTrue(SoukPath.of("/files").browses());
        assertEquals(SoukSite.Kind.FILE, SoukPath.of("/files").page().kind());
        assertFalse(SoukPath.of("/orders").browses());
    }
}
