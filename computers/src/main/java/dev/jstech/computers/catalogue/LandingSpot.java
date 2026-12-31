/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.core.util.Loaded;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/**
 * Where a delivery capsule comes down (computers/docs/design/survival.md): a place open to the sky near its player,
 * flat when there is one, on the ground before water and before the crown of a tree. It lands on the blocks as they are
 * and breaks none.
 */
final class LandingSpot {

    /* How near and how far from the player it may land, in blocks. */
    private static final int NEAREST = 4;
    private static final int FARTHEST = 14;
    /* What each fault of a place weighs, against a block farther off. */
    private static final double UNEVEN = 40.0;
    private static final double WET = 60.0;
    private static final double LEAVES = 80.0;
    private static final double TAKEN = 200.0;
    private static final double A_LEVEL = 0.5;
    /* What a capsule stands on, its petals open, from its middle block out. */
    private static final int STANDS_ON = 1;
    private static final double ROOM = 3.0;

    private LandingSpot() {
    }

    /** The place near {@code from} a capsule would land on; none where there is no sky over the world. */
    static Optional<BlockPos> near(final ServerLevel level, final BlockPos from) {
        if (level.dimensionType().hasCeiling()) {
            return Optional.empty();
        }
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (int dz = -FARTHEST; dz <= FARTHEST; dz++) {
            for (int dx = -FARTHEST; dx <= FARTHEST; dx++) {
                final double away = Math.sqrt(dx * dx + dz * dz);
                if (away < NEAREST || away > FARTHEST || away >= least) {
                    continue;
                }
                final BlockPos spot = top(level, from.getX() + dx, from.getZ() + dz);
                if (spot == null) {
                    continue;
                }
                final double weighs = away + Math.abs(spot.getY() - from.getY()) * A_LEVEL + faults(level, spot, least);
                if (weighs < least) {
                    least = weighs;
                    best = spot;
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /* The first free block over the ground there, or null where the world is not there to be landed on. */
    private static BlockPos top(final ServerLevel level, final int x, final int z) {
        if (!Loaded.chunk(level, x >> 4, z >> 4)) {
            return null;
        }
        final int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        return y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight() - 1 ? null : new BlockPos(x, y, z);
    }

    /* What is wrong with a place, as so many blocks farther off; asked only of one that could still be the best. */
    private static double faults(final ServerLevel level, final BlockPos spot, final double least) {
        double weighs = 0.0;
        if (!level.getFluidState(spot.below()).isEmpty()) {
            weighs += WET;
        }
        if (level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spot.getX(), spot.getZ()) != spot.getY()) {
            weighs += LEAVES;
        }
        for (int dz = -STANDS_ON; dz <= STANDS_ON; dz++) {
            for (int dx = -STANDS_ON; dx <= STANDS_ON; dx++) {
                final BlockPos beside = top(level, spot.getX() + dx, spot.getZ() + dz);
                if (beside == null || beside.getY() != spot.getY()) {
                    weighs += UNEVEN / 9.0;
                }
            }
        }
        final AABB room = new AABB(spot).inflate(ROOM);
        if (weighs < least && !level.getEntitiesOfClass(DeliveryCapsule.class, room).isEmpty()) {
            weighs += TAKEN;
        }
        return weighs;
    }
}
