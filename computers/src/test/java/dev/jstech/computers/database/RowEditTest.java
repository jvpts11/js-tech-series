/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class RowEditTest {

    @Test
    void table_isTheOneAQueryReads() {
        assertEquals("quarry.plan", RowEdit.table("QUERY * FROM quarry.plan;"));
        assertEquals("plan", RowEdit.table("query item, wanted\nfrom plan\nwhere wanted > 3 order by item limit 10"));
    }

    @Test
    void table_isNoneForRowsOfSeveral() {
        assertNull(RowEdit.table("QUERY o.id FROM orders o JOIN plan p ON p.item = o.item;"));
        assertNull(RowEdit.table("QUERY who, COUNT(*) FROM orders GROUP BY who;"));
        assertNull(RowEdit.table("UPDATE plan SET wanted = 1;"));
    }

    @Test
    void update_findsTheRowByItsKey() {
        assertEquals("UPDATE quarry.orders SET state = 'it''s done' WHERE id = 42", RowEdit.update("quarry.orders",
                List.of("id", "state"), List.of("INT", "TEXT"), List.of("42", "open"), List.of("id"), 1,
                "it's done"));
    }

    @Test
    void update_usesEveryColumnOfTheKey() {
        assertEquals("UPDATE stock SET qty = NULL WHERE shelf = 2 AND item = 'minecraft:rail'", RowEdit.update(
                "stock", List.of("item", "shelf", "qty"), List.of("ITEM", "INT", "INT"),
                List.of("minecraft:rail", "2", "64"), List.of("shelf", "item"), 2, ""));
    }
}
