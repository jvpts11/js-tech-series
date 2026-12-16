/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.core.multiblock.IBlockMatcher;
import dev.jstech.core.multiblock.MultiblockPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Geometry of the immersion tank, a big block lying on the floor (computers/docs/design/servers-and-racks.md): 3
 * long, 2 deep and 2 tall, its servers set in upright from the top. The origin is the middle of its front row on the
 * floor, as its model is centred on it; the water's two ports are on its end clockwise of the front, in the back
 * column: the cold water's inlet low, the hot water's outlet high.
 *
 * <p>The canonical NORTH-facing layout (x = clockwise from the origin, z = depth):
 * <pre>
 *   y=0  z=0 (front): P # P
 *        z=1 (back):  P P P
 *   y=1  the same, all parts
 * </pre>
 */
public final class ImmersionTankStructure {

    /** The footprint, drawn as every big block's is. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder("immersion_tank")
            .layer("P#P", "PPP")
            .layer("PPP", "PPP")
            .where('P', IBlockMatcher.any())
            .build();
    /** How many blocks it is long, from its counter-clockwise end to its clockwise one. */
    public static final int LENGTH = 3;
    public static final int HEIGHT = 2;
    public static final int DEPTH = 2;
    /* Its model's eight seats: the first 2.5 pixels in from the ports' end, 5.5 pixels apart. */
    private static final double SEAT_START = 2.5;
    private static final double SEAT_PITCH = 5.5;
    private static final int SEATS = 8;

    private ImmersionTankStructure() {
    }

    /**
     * The tank's block {@code w} columns clockwise of the origin's (-1 to 1), {@code h} up and {@code d} back, when it
     * faces {@code facing}.
     */
    public static BlockPos at(final BlockPos origin, final Direction facing, final int w, final int h, final int d) {
        return origin.relative(facing.getClockWise(), w).above(h).relative(facing.getOpposite(), d);
    }

    /** The block of the cold water's inlet: the clockwise end's back column, on the floor. */
    public static BlockPos coldInlet(final BlockPos origin, final Direction facing) {
        return at(origin, facing, 1, 0, 1);
    }

    /** The block of the hot water's outlet: over the inlet. */
    public static BlockPos hotOutlet(final BlockPos origin, final Direction facing) {
        return at(origin, facing, 1, 1, 1);
    }

    /** The face both water ports are on: the end clockwise of the front. */
    public static Direction portFace(final Direction facing) {
        return facing.getClockWise();
    }

    /** Whether {@code part} is in the tank's top layer, whose roof the servers go in through. */
    public static boolean isTopLayer(final BlockPos origin, final BlockPos part) {
        return part.getY() - origin.getY() == HEIGHT - 1;
    }

    /**
     * The seat under a point of the tank's roof {@code fromPortsEnd} blocks in from its clockwise end, the ports' (0
     * to 3): its eight seats run along it from that end, as its model sets them, so seat 0 is the rack's top row.
     */
    public static int seatAt(final double fromPortsEnd) {
        final double fromFirst = (fromPortsEnd * 16.0 - SEAT_START) / SEAT_PITCH;
        return Math.max(0, Math.min(SEATS - 1, (int) Math.floor(fromFirst)));
    }
}
