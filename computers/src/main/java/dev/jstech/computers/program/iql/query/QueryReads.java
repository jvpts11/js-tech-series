/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a QUERY read on its way to its answer, as an engine's EXPLAIN shows it (computers/docs/design/databases.md):
 * each table it scanned and how many rows, how many rows its WHERE kept, how many groups it made, how many rows it
 * joined and sorted, and how many it answered. A step it did not take is -1.
 *
 * <p>Pure: no part of the game.
 */
public final class QueryReads {

    private final List<Scan> scans = new ArrayList<>();
    private long filtered = -1L;
    private long grouped = -1L;
    private long joined = -1L;
    private long sorted = -1L;
    private long answered;

    /** The tables it scanned, in the order it read them. */
    public List<Scan> scans() {
        return List.copyOf(scans);
    }

    /** How many rows its WHERE kept, or -1 when it had none. */
    public long filtered() {
        return filtered;
    }

    /** How many groups it made, or -1 when it summed nothing. */
    public long grouped() {
        return grouped;
    }

    /** How many rows its joins made, or -1 when it joined nothing. */
    public long joined() {
        return joined;
    }

    /** How many rows it sorted, or -1 when it had no ORDER BY. */
    public long sorted() {
        return sorted;
    }

    /** How many rows it answered. */
    public long answered() {
        return answered;
    }

    /** Every row it scanned, of every table. */
    public long scannedRows() {
        long total = 0L;
        for (final Scan scan : scans) {
            total += scan.rows();
        }
        return total;
    }

    /**
     * Every row it worked through: those it scanned, and those its joins made of them, which are far more where every
     * row of a table meets every row of another.
     */
    public long workedRows() {
        return this.scannedRows() + Math.max(0L, joined);
    }

    void scan(@Nullable final String database, final String table, final long rows) {
        scans.add(new Scan(database, table, rows));
    }

    void filtered(final long rows) {
        this.filtered = rows;
    }

    void grouped(final long groups) {
        this.grouped = groups;
    }

    void joined(final long rows) {
        this.joined = rows;
    }

    void sorted(final long rows) {
        this.sorted = rows;
    }

    void answered(final long rows) {
        this.answered = rows;
    }

    /**
     * A table a query scanned.
     *
     * @param database the database it named, or null for the one in use
     * @param table    the table's name, as the query wrote it
     * @param rows     how many rows were read from it
     */
    public record Scan(@Nullable String database, String table, long rows) {
    }
}
