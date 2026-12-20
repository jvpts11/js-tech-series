/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.List;

/**
 * How far a seismic survey reaches and what imaging it asks of a supercomputer (computers/docs/design/
 * servers-and-racks.md): a square of 32, 64, 128 or 256 blocks a side, down to the bottom of the world; 32 by 32 needs
 * 4 nodes, 64 by 64 16, 128 by 128 48, and 256 by 256 a supercomputer of the Exa era. Imaging is work by the area:
 * twelve minutes on sixteen reference nodes for 64 by 64, an estimate to calibrate.
 */
public final class SeismicReach {

    /** The sides a survey may take, in blocks. */
    public static final List<Integer> SIDES = List.of(32, 64, 128, 256);
    /** The nodes each side's imaging needs, the Exa one's included: 48 of the Exa era. */
    public static final List<Integer> NODES = List.of(4, 16, 48, 48);
    /** The side only an Exa supercomputer images. */
    public static final int EXA_SIDE = 256;
    /** The strikes a survey records, whatever its side. */
    public static final int STRIKES = 512;
    /** The geophones on the station's line: eight strings of six. */
    public static final int GEOPHONES = 48;
    /** How long imaging 64 by 64 takes sixteen reference nodes, in seconds. */
    public static final double BASE_SECONDS = 720.0;
    public static final int BASE_SIDE = 64;
    public static final int BASE_NODES = 16;

    private SeismicReach() {
    }

    /** Where {@code side} sits among the sides, or -1 for a side a survey does not take. */
    public static int indexOf(final int side) {
        return SIDES.indexOf(side);
    }

    /** The nodes imaging a survey of {@code side} needs. */
    public static int nodesFor(final int side) {
        final int at = indexOf(side);
        return at < 0 ? NODES.getLast() : NODES.get(at);
    }

    /** Whether a survey of {@code side} needs a supercomputer of the Exa era. */
    public static boolean needsExa(final int side) {
        return side >= EXA_SIDE;
    }

    /** How much of the base survey's area {@code side} is: its imaging is that much of the base's work. */
    public static double areaShare(final int side) {
        return (double) side * side / ((double) BASE_SIDE * BASE_SIDE);
    }

    /**
     * How sure a body's size is, in thousandths: the echoes of a big body agree more than a small one's, and imaging on
     * the nodes the square needs, or more, is surer than on fewer; never certain.
     */
    public static int sureThousandths(final int blocks, final int nodes, final int side) {
        final double size = Math.min(0.25, 0.04 * Math.log(Math.max(1, blocks)) / Math.log(2));
        final double grid = Math.min(1.0, (double) Math.max(1, nodes) / nodesFor(side));
        return (int) Math.round(Math.min(0.99, (0.6 + size) * (0.75 + 0.25 * grid)) * 1000);
    }

    /** How many columns of the area each strike records, the last strike taking what is left. */
    public static int columnsPerStrike(final int side) {
        return Math.max(1, (side * side + STRIKES - 1) / STRIKES);
    }
}
