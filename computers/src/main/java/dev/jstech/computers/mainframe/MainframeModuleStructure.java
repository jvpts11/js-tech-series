/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.multiblock.IBlockMatcher;
import dev.jstech.core.multiblock.MultiblockPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * Where a Mainframe module stands: a big block one wide, two tall and two deep, its origin the block the player
 * places, at the bottom of its front; and where along a Mainframe's side each module of a row stands, the first against
 * the cabinet and each next one against the one before, all facing as the Mainframe faces, their fronts in line with
 * its front.
 *
 * <pre>
 *   y=0  z=0 (front): #      y=1  z=0 (front): P
 *        z=1 (back):  P           z=1 (back):  P
 * </pre>
 */
public final class MainframeModuleStructure {

    public static final int HEIGHT = 2;
    public static final int DEPTH = 2;
    /** How many modules a row along one side of a Mainframe holds; an estimate. */
    public static final int MOST_A_SIDE = 4;
    /** The module's footprint, for any of the four horizontal ways it faces. */
    public static final IBigBlockGeometry FOOTPRINT = new BigBlockFootprint(
            MultiblockPattern.builder("mainframe_module")
                    .layer("#", "P")
                    .layer("P", "P")
                    .where('P', IBlockMatcher.any())
                    .build());
    /* How far the Mainframe's sides are from its origin, the middle of its three columns. */
    private static final int MAINFRAME_HALF = 1;

    private MainframeModuleStructure() {
    }

    /** The block {@code h} up and {@code d} back of a module's origin at {@code origin}, facing {@code facing}. */
    public static BlockPos at(final BlockPos origin, final Direction facing, final int h, final int d) {
        return origin.above(h).relative(facing.getOpposite(), d);
    }

    /**
     * The origin of the {@code n}th module, from 1, of the row along {@code side} of the Mainframe whose origin is at
     * {@code mainframe}, facing {@code facing}.
     */
    public static BlockPos place(final BlockPos mainframe, final Direction facing, final MainframeSide side,
                                 final int n) {
        return place(mainframe, facing, side, n, MAINFRAME_HALF);
    }

    /** The same along a cabinet that stands out {@code half} blocks on each side of its origin: none a Subframe's. */
    public static BlockPos place(final BlockPos cabinet, final Direction facing, final MainframeSide side,
                                 final int n, final int half) {
        return cabinet.relative(side.toward(facing), half + n);
    }
}
