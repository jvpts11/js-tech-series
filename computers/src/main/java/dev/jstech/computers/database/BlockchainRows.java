/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlValue;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

/**
 * A blockchain table's chain (computers/docs/design/databases.md): each row carries the world's day it was written,
 * the Teracoin block that was the newest then, and a hash of its own values with the hash of the row before it, so a
 * row changed or taken out breaks every hash after it. Its rows are only ever added; the table is dropped only once
 * its newest row is old enough.
 *
 * <p>Pure: no part of the game.
 */
public final class BlockchainRows {

    /** The chain's columns, after the table's own. */
    public static final List<String> CHAIN_COLUMNS = List.of("chain_day", "chain_block", "chain_hash");
    /** How many days a blockchain table waits, after its newest row, before it may be dropped. */
    public static final long RETENTION_DAYS = 16L;
    private static final int HASH_CHARS = 16;
    private static final String FIRST = "0000000000000000";

    private BlockchainRows() {
    }

    /** The columns a row of {@code table} is written by when an INSERT names none: its own, not the chain's. */
    public static List<String> ownColumns(final DbTable table) {
        final List<String> own = new ArrayList<>();
        for (final DbColumn column : table.columns()) {
            if (!CHAIN_COLUMNS.contains(column.name().toLowerCase(Locale.ROOT))) {
                own.add(column.name());
            }
        }
        return own;
    }

    /**
     * Fills {@code row}'s chain columns for a row added to {@code table} on {@code day}, when Teracoin's newest block
     * is {@code block}: its hash is of its own values and the hash of the table's last row.
     */
    public static void chain(final DbTable table, final List<IqlValue> row, final long day, final long block) {
        final int dayAt = table.columnIndex(CHAIN_COLUMNS.get(0));
        final int blockAt = table.columnIndex(CHAIN_COLUMNS.get(1));
        final int hashAt = table.columnIndex(CHAIN_COLUMNS.get(2));
        if (dayAt < 0 || blockAt < 0 || hashAt < 0) {
            return;
        }
        final List<List<IqlValue>> rows = table.rows();
        final IqlValue last = rows.isEmpty() ? null : rows.getLast().get(hashAt);
        final StringBuilder written = new StringBuilder(last == null || last.isNull() ? FIRST : last.shown());
        for (int i = 0; i < row.size(); i++) {
            if (i != dayAt && i != blockAt && i != hashAt) {
                written.append('|').append(row.get(i).shown());
            }
        }
        written.append('|').append(day).append('|').append(block);
        row.set(dayAt, new IqlValue.Int(day));
        row.set(blockAt, new IqlValue.Int(block));
        row.set(hashAt, new IqlValue.Text(hash(written.toString())));
    }

    /** The day {@code table}'s newest row was written, or -1 for a table with none. */
    public static long newestDay(final DbTable table) {
        final int dayAt = table.columnIndex(CHAIN_COLUMNS.get(0));
        if (dayAt < 0 || table.rows().isEmpty()) {
            return -1L;
        }
        final IqlValue day = table.rows().getLast().get(dayAt);
        return day instanceof IqlValue.Int whole ? whole.value() : -1L;
    }

    /** Whether every row's hash still follows from its values and the row before it. */
    public static boolean intact(final DbTable table) {
        final int dayAt = table.columnIndex(CHAIN_COLUMNS.get(0));
        final int blockAt = table.columnIndex(CHAIN_COLUMNS.get(1));
        final int hashAt = table.columnIndex(CHAIN_COLUMNS.get(2));
        String previous = FIRST;
        for (final List<IqlValue> row : table.rows()) {
            final StringBuilder written = new StringBuilder(previous);
            for (int i = 0; i < row.size(); i++) {
                if (i != dayAt && i != blockAt && i != hashAt) {
                    written.append('|').append(row.get(i).shown());
                }
            }
            written.append('|').append(row.get(dayAt).shown()).append('|').append(row.get(blockAt).shown());
            final String expected = hash(written.toString());
            if (!expected.equals(row.get(hashAt).shown())) {
                return false;
            }
            previous = expected;
        }
        return true;
    }

    private static String hash(final String text) {
        try {
            final byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, HASH_CHARS);
        } catch (final NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("every Java runtime has SHA-256", impossible);
        }
    }
}
