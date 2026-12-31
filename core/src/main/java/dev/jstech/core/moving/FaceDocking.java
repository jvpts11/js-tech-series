/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import dev.jstech.core.util.Loaded;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * How a block finds another of its kind facing it, across a gap of at most two blocks, to dock with it face to face: a
 * portable interface on a wagon with the one on the platform, say. Both are looked at where they stand in the world, so
 * either may ride a moving structure, one of the kit's or a contraption of Create's riding the kit's yard; they meet
 * only squarely, and only while the one looking moves slowly or not at all.
 *
 * <p>Each block keeps one of these and asks it once a tick: how fast it moves is told by where it stood a tick before.
 *
 * @param <T> the kind of block entity that docks
 */
@ApiStatus.Experimental
public final class FaceDocking<T extends BlockEntity> {

    private final T self;
    private final Class<T> kind;
    private final Function<T, Direction> facing;
    private @Nullable Vec3 lastPlace;

    /** The most blocks between two that dock. */
    public static final int MOST_GAP = 2;
    /* How far a place may be off the line between two faces and still meet: about a quarter of a block. */
    private static final double SQUARE = 0.3;
    /* How fast, in blocks a tick, a carried one may still dock, as a train rolling into a station. */
    private static final double SLOW = 0.15;
    /* How closely a face must look along a world axis to meet another: within some fifteen degrees. */
    private static final double ALIGNED = 0.96;

    /** The docking of {@code self}, with others of {@code kind}, whose faces look the way {@code facing} says. */
    public FaceDocking(final T self, final Class<T> kind, final Function<T, Direction> facing) {
        this.self = self;
        this.kind = kind;
        this.facing = facing;
    }

    /** Looks, once a tick: the one whose face meets this one's now, or null while none does. */
    public @Nullable Met<T> look(final ServerLevel level) {
        final BlockPos pos = this.self.getBlockPos();
        final Vec3 centre = Vec3.atCenterOf(pos);
        final Vec3 place = MovingStructures.inWorld(level, centre);
        final Vec3 was = this.lastPlace;
        this.lastPlace = place;
        if (was != null && place.distanceTo(was) > SLOW) {
            return null;
        }
        final Direction way = this.worldWay(level, centre, place);
        if (way == null) {
            return null;
        }
        for (int apart = 1; apart <= MOST_GAP + 1; apart++) {
            final Vec3 there = place.add(Vec3.atLowerCornerOf(way.getNormal()).scale(apart));
            final BlockPos at = BlockPos.containing(there);
            if (at.equals(pos) || Vec3.atCenterOf(at).distanceTo(there) > SQUARE) {
                continue;
            }
            final BlockEntity found = Loaded.blockEntity(level, at);
            if (this.kind.isInstance(found) && this.facing.apply(this.kind.cast(found)) == way.getOpposite()) {
                return new Met<>(this.kind.cast(found), apart - 1);
            }
        }
        return null;
    }

    /* The world's way its face looks, from where its structure carries it; null when it looks along no axis. */
    private @Nullable Direction worldWay(final ServerLevel level, final Vec3 centre, final Vec3 place) {
        final Vec3 out = Vec3.atLowerCornerOf(this.facing.apply(this.self).getNormal()).scale(0.5);
        final Vec3 ahead = MovingStructures.inWorld(level, centre.add(out)).subtract(place).normalize();
        final Direction nearest = Direction.getNearest(ahead.x, ahead.y, ahead.z);
        return ahead.dot(Vec3.atLowerCornerOf(nearest.getNormal())) >= ALIGNED ? nearest : null;
    }

    /**
     * One facing it.
     *
     * @param other the other
     * @param gap   the blocks between them, from none to {@link #MOST_GAP}
     * @param <T>   the kind of block entity that docks
     */
    public record Met<T extends BlockEntity>(T other, int gap) {
    }
}
