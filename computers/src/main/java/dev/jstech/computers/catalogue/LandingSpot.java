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
 * Where a delivery rocket comes down (computers/docs/design/survival.md): a place open to the sky near its player, flat
 * when there is one, on the ground before water and before the crown of a tree. It lands on the blocks as they are and
 * breaks none.
 */
final class LandingSpot {

    /* How near and how far from the player it may land, in blocks: never so near that its legs come down on them. */
    private static final int NEAREST = 6;
    private static final int FARTHEST = 18;
    /* What each fault of a place weighs, against a block farther off. */
    private static final double RISES = 14.0;
    private static final double UNEVEN = 2.0;
    private static final double WET = 60.0;
    private static final double LEAVES = 80.0;
    private static final double TAKEN = 200.0;
    private static final double A_LEVEL = 0.5;
    /* From its middle block out, in blocks: what its hull comes down over, what its feet stand on, and its room. */
    private static final int HULL = 1;
    private static final int FEET = 2;
    private static final double ROOM = 5.0;

    private LandingSpot() {
    }

    /** The place near {@code from} a rocket would land on; none where there is no sky over the world. */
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

    /*
     * The first free block over the ground there, or null where the world is not there to be landed on: nor is it where
     * it is loaded but nothing in it moves, for a rocket let go of there would hang in the sky.
     */
    private static BlockPos top(final ServerLevel level, final int x, final int z) {
        if (!Loaded.chunk(level, x >> 4, z >> 4) || !level.isPositionEntityTicking(new BlockPos(x, 0, z))) {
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
        for (int dz = -FEET; dz <= FEET && weighs < least; dz++) {
            for (int dx = -FEET; dx <= FEET; dx++) {
                final BlockPos beside = top(level, spot.getX() + dx, spot.getZ() + dz);
                if (beside == null || beside.getY() != spot.getY()) {
                    weighs += UNEVEN;
                }
                // What stands higher where the hull comes down would be inside it.
                if (beside != null && beside.getY() > spot.getY() && Math.max(Math.abs(dx), Math.abs(dz)) <= HULL) {
                    weighs += RISES;
                }
            }
        }
        final AABB room = new AABB(spot).inflate(ROOM);
        if (weighs < least && !level.getEntitiesOfClass(DeliveryRocket.class, room).isEmpty()) {
            weighs += TAKEN;
        }
        return weighs;
    }
}
