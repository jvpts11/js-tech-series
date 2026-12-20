/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

/**
 * What a query costs by the rows it scans: work, in floating-point operations, done at the speed of whatever runs it,
 * a machine alone or a supercomputer's nodes, both measured by the same {@link Flops}. Calibrated on eighteen million
 * rows taking about four seconds on thirty-two reference nodes; an estimate to calibrate.
 */
public final class QueryCost {

    /** The floating-point operations a row costs to scan. */
    public static final double FLOPS_PER_ROW = 2.4E7;

    private QueryCost() {
    }

    /** The work scanning {@code rows} rows is. */
    public static double work(final long rows) {
        return Math.max(0L, rows) * FLOPS_PER_ROW;
    }

    /** The seconds a machine reaching {@code rmax} operations a second takes to scan {@code rows} rows. */
    public static double seconds(final long rows, final double rmax) {
        return work(rows) / Math.max(1.0, rmax);
    }
}
