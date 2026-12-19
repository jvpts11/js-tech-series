/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BlockchainRowsTest {

    private DbTable ledger;

    @BeforeEach
    void setUp() {
        ledger = new DbTable("ledger", false, List.of(
                new DbColumn("who", IqlType.TEXT, false, false, null),
                new DbColumn("amount", IqlType.INT, false, false, null),
                new DbColumn("chain_day", IqlType.INT, false, false, null),
                new DbColumn("chain_block", IqlType.INT, false, false, null),
                new DbColumn("chain_hash", IqlType.TEXT, false, false, null)), List.of());
    }

    @Test
    void ownColumns_leavesTheChainsOut() {
        assertEquals(List.of("who", "amount"), BlockchainRows.ownColumns(ledger));
    }

    @Test
    void chain_fillsTheDayTheBlockAndAHash() {
        final List<IqlValue> row = add("alice", 64L, 3L, 1000L);
        assertEquals(new IqlValue.Int(3L), row.get(2));
        assertEquals(new IqlValue.Int(1000L), row.get(3));
        assertEquals(16, row.get(4).shown().length());
    }

    @Test
    void chain_aRowsHashFollowsFromTheRowBefore() {
        final List<IqlValue> first = add("alice", 64L, 3L, 1000L);
        final List<IqlValue> second = add("bob", 64L, 3L, 1000L);
        assertNotEquals(first.get(4), second.get(4));
        assertTrue(BlockchainRows.intact(ledger));
    }

    @Test
    void intact_findsARowChangedAfterItWasWritten() {
        add("alice", 64L, 3L, 1000L);
        add("bob", 10L, 4L, 1001L);
        ledger.rows().getFirst().set(1, IqlValue.of(6400L));
        assertFalse(BlockchainRows.intact(ledger));
    }

    @Test
    void intact_findsARowTakenOut() {
        add("alice", 64L, 3L, 1000L);
        add("bob", 10L, 4L, 1001L);
        add("carol", 5L, 4L, 1002L);
        ledger.rows().remove(1);
        assertFalse(BlockchainRows.intact(ledger));
    }

    @Test
    void newestDay_isTheLastRowsDay() {
        assertEquals(-1L, BlockchainRows.newestDay(ledger));
        add("alice", 64L, 3L, 1000L);
        add("bob", 10L, 9L, 1001L);
        assertEquals(9L, BlockchainRows.newestDay(ledger));
    }

    @Test
    void chain_leavesATableWithoutChainColumnsAlone() {
        final DbTable plain = new DbTable("plain", false, List.of(
                new DbColumn("who", IqlType.TEXT, false, false, null)), List.of());
        final List<IqlValue> row = new ArrayList<>(List.of(IqlValue.text("alice")));
        BlockchainRows.chain(plain, row, 1L, 1L);
        assertEquals(List.of(IqlValue.text("alice")), row);
    }

    private List<IqlValue> add(final String who, final long amount, final long day, final long block) {
        final List<IqlValue> row = new ArrayList<>(List.of(IqlValue.text(who), IqlValue.of(amount), IqlValue.NULL,
                IqlValue.NULL, IqlValue.NULL));
        BlockchainRows.chain(ledger, row, day, block);
        ledger.rows().add(row);
        return row;
    }
}
