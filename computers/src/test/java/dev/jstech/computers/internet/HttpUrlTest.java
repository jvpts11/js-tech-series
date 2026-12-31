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

import java.util.Optional;
import org.junit.jupiter.api.Test;

class HttpUrlTest {

    @Test
    void parse_readsTheSchemeComputerPortAndTarget() {
        assertEquals(Optional.of(new HttpUrl(false, "shop.ironnetwork.com", 8080, "/items/3?q=1")),
                HttpUrl.parse("http://shop.ironnetwork.com:8080/items/3?q=1"));
        assertEquals(Optional.of(new HttpUrl(true, "shop", 443, "/")), HttpUrl.parse("https://shop"));
        assertEquals(Optional.of(new HttpUrl(false, "10.24.0.10", 80, "/")), HttpUrl.parse("10.24.0.10"));
    }

    @Test
    void parse_readsAnIpv6AddressInBrackets() {
        assertEquals(Optional.of(new HttpUrl(false, "fd00:24::10", 8080, "/")),
                HttpUrl.parse("http://[fd00:24::10]:8080/"));
    }

    @Test
    void parse_refusesOtherSchemesNoComputerAndBadPorts() {
        assertTrue(HttpUrl.parse("ftp://shop/").isEmpty());
        assertTrue(HttpUrl.parse("http:///items").isEmpty());
        assertTrue(HttpUrl.parse("http://shop:70000/").isEmpty());
    }

    @Test
    void hostHeader_namesThePortOnlyWhenItIsNotTheUsual() {
        assertEquals("shop", HttpUrl.parse("https://shop/").orElseThrow().hostHeader());
        assertEquals("shop:8080", HttpUrl.parse("http://shop:8080/").orElseThrow().hostHeader());
    }

    @Test
    void text_writesTheUrlBackAsTheAddressBarShowsIt() {
        assertEquals("https://shop.ironnetwork.com/items?q=1",
                HttpUrl.parse("https://shop.ironnetwork.com:443/items?q=1").orElseThrow().text());
        assertEquals("http://shop:8080/", HttpUrl.parse("shop:8080").orElseThrow().text());
    }

    @Test
    void resolve_followsEveryKindOfLink() {
        final HttpUrl page = HttpUrl.parse("http://wiki.ironnetwork.com/pages/federation/rights?x=1").orElseThrow();
        assertEquals("http://wiki.ironnetwork.com/pages/federation/names", resolved(page, "names"));
        assertEquals("http://wiki.ironnetwork.com/pages/main", resolved(page, "../main"));
        assertEquals("http://wiki.ironnetwork.com/history", resolved(page, "/history"));
        assertEquals("http://wiki.ironnetwork.com/pages/federation/rights?page=2", resolved(page, "?page=2"));
        assertEquals("https://shop.ironnetwork.com/", resolved(page, "https://shop.ironnetwork.com"));
        assertEquals("http://board.ironnetwork.com/index", resolved(page, "//board.ironnetwork.com/index"));
        assertEquals("http://wiki.ironnetwork.com/pages/federation/names", resolved(page, "names#joining"));
    }

    @Test
    void resolve_leadsNowhereForAnotherScheme() {
        final HttpUrl page = HttpUrl.parse("http://wiki/").orElseThrow();
        assertTrue(page.resolve("ftp://files/x").isEmpty());
    }

    private static String resolved(final HttpUrl page, final String href) {
        return page.resolve(href).orElseThrow().text();
    }
}
