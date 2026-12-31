/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.core.moving.ForeignMover;
import dev.jstech.core.moving.ForeignMovers;
import dev.jstech.core.moving.IStructureBody;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.RideMotion;
import dev.jstech.core.region.Box;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Which moving thing a block of the level is aboard, whoever moves it. */
public final class ContraptionBodies {

    private static final double TICKS = 20.0;

    private ContraptionBodies() {
    }

    /** The moving thing whose blocks hold {@code pos}, or null for a block that stands on the ground. */
    @Nullable
    public static IContraptionBody at(final ServerLevel level, final BlockPos pos) {
        final IStructureBody body = MovingStructures.at(level, pos);
        if (body instanceof MovingStructure structure) {
            if (structure.motion() instanceof RideMotion ride) {
                final Entity mover = level.getEntity(ride.mover());
                return mover == null ? null : CreateComputers.contraption(mover);
            }
            return new BlocksBody(structure.id(), level, structure.bounds(), structure.frame(), speedOf(structure),
                    ContraptionShape.SHIP);
        }
        return ForeignMovers.any() && ForeignMovers.holding(level, pos) != null ? foreign(level, pos) : null;
    }

    private static Vec3 speedOf(final MovingStructure structure) {
        final Vec3 now = middle(structure.bounds(), structure.frame()::worldX, structure.frame()::worldY,
                structure.frame()::worldZ);
        final Vec3 was = middle(structure.bounds(), structure.previousFrame()::worldX,
                structure.previousFrame()::worldY, structure.previousFrame()::worldZ);
        return now.subtract(was).scale(TICKS);
    }

    /** One coordinate of the world a place of the yard is at. */
    private interface IPlaces {

        double at(double x, double y, double z);
    }

    private static Vec3 middle(final Box box, final IPlaces x, final IPlaces y, final IPlaces z) {
        final double mx = (box.minX() + box.maxX() + 1) / 2.0;
        final double my = (box.minY() + box.maxY() + 1) / 2.0;
        final double mz = (box.minZ() + box.maxZ() + 1) / 2.0;
        return new Vec3(x.at(mx, my, mz), y.at(mx, my, mz), z.at(mx, my, mz));
    }

    /* Another mod's, which keeps its blocks in a place of the level: the one near where the block is shown. */
    @Nullable
    private static IContraptionBody foreign(final ServerLevel level, final BlockPos pos) {
        final Vec3 shown = ForeignMovers.inWorld(level, Vec3.atCenterOf(pos));
        for (final ForeignMover one : ForeignMovers.near(level, AABB.ofSize(shown, 1, 1, 1))) {
            final Box box = one.blocks();
            if (one.loaded() == level && pos.getX() >= box.minX() && pos.getX() <= box.maxX()
                    && pos.getZ() >= box.minZ() && pos.getZ() <= box.maxZ()) {
                return new BlocksBody(one.name() + box.minX() + "," + box.minZ(), level, box, one.frame(), one.speed(),
                        ContraptionShape.SHIP);
            }
        }
        return null;
    }
}
