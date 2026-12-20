/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import dev.jstech.computers.supercomputer.Flops;

/**
 * How big a job is, said as the time it takes a machine of reference nodes: a node of the Standard era's
 * supercomputers, two processors, a Phi and a compute card, about five teraflops at its peak. A machine of faster nodes
 * gets through it sooner, a slower one later. The times are estimates to calibrate.
 */
public final class JobWork {

    /** The reference node's peak, in operations a second. */
    public static final double REFERENCE_NODE = 5.0E12;

    private JobWork() {
    }

    /** The work {@code nodes} reference nodes get through in {@code seconds}, at what LINPACK reaches of their peak. */
    public static double of(final int nodes, final double seconds) {
        return Flops.rmax(REFERENCE_NODE) * Math.max(1, nodes) * Math.max(0.0, seconds);
    }
}
