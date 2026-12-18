/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HttpRoutesTest {

    @Test
    void match_takesEachBracedSegmentAsAParameter() {
        assertEquals(Map.of("id", "42"), HttpRoutes.match("/items/{id}", "/items/42"));
        assertEquals(Map.of("shop", "ores", "id", "7"), HttpRoutes.match("/{shop}/items/{id}", "/ores/items/7"));
        assertEquals(Map.of(), HttpRoutes.match("/", "/"));
    }

    @Test
    void match_isNullForAPathOfOtherSegments() {
        assertNull(HttpRoutes.match("/items/{id}", "/items"));
        assertNull(HttpRoutes.match("/items/{id}", "/orders/42"));
        assertNull(HttpRoutes.match("/items", "/items/42"));
    }

    @Test
    void match_readsThePathWithoutItsQueryAndDecodesParameters() {
        assertEquals(Map.of("name", "iron ingot"), HttpRoutes.match("/items/{name}", "/items/iron%20ingot?x=1"));
    }

    @Test
    void query_readsThePartsAfterTheMark() {
        assertEquals("/items", HttpRoutes.pathOf("/items?q=iron&page=2"));
        assertEquals("q=iron&page=2", HttpRoutes.queryOf("/items?q=iron&page=2"));
        assertEquals("iron ore", HttpRoutes.queryValue("q=iron+ore&page=2", "q"));
        assertEquals("", HttpRoutes.queryValue("q=iron", "missing"));
    }

    @Test
    void headerValue_readsTheNameInAnyCase() {
        assertEquals("application/json", HttpRoutes.headerValue(List.of("Host: shop", "content-type: application/json"),
                "Content-Type"));
        assertEquals("", HttpRoutes.headerValue(List.of("Host: shop"), "Accept"));
    }
}
