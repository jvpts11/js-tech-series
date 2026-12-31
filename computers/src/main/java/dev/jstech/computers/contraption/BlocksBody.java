/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.core.moving.StructureFrame;
import dev.jstech.core.region.Box;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * A moving thing whose blocks stand in the level itself, in a place kept for them, and are shown where a frame has
 * them: a structure of J's Core's own, or a ship of Create Aeronautics'.
 *
 * @param same what tells it from another
 * @param box  the box of the level its blocks lie in, both corners included
 */
public record BlocksBody(Object same, ServerLevel level, Box box, StructureFrame frame, Vec3 speed,
                         ContraptionShape shape) implements IContraptionBody {

    private static final int CHUNK = 16;
    /* From how fast it goes sideways its heading is the way it goes, and not the way it was built. */
    private static final double UNDER_WAY = 0.5;

    @Override
    public Vec3 at() {
        final double x = (this.box.minX() + this.box.maxX() + 1) / 2.0;
        final double y = this.box.minY();
        final double z = (this.box.minZ() + this.box.maxZ() + 1) / 2.0;
        return new Vec3(this.frame.worldX(x, y, z), this.frame.worldY(x, y, z), this.frame.worldZ(x, y, z));
    }

    @Override
    public double heading() {
        return headingOf(this.speed, this.frame.turnX(0, 0, -1), this.frame.turnZ(0, 0, -1));
    }

    /** The way it goes, or while it hardly moves the way its own north points, in degrees from north towards east. */
    public static double headingOf(final Vec3 speed, final double northX, final double northZ) {
        final boolean going = speed.x * speed.x + speed.z * speed.z > UNDER_WAY * UNDER_WAY;
        final double degrees = Math.toDegrees(Math.atan2(going ? speed.x : northX, going ? -speed.z : -northZ));
        return (degrees + 360.0) % 360.0;
    }

    @Override
    public Vec3 local(final BlockPos pos) {
        return new Vec3(pos.getX() - this.box.minX(), pos.getY() - this.box.minY(), pos.getZ() - this.box.minZ());
    }

    @Override
    public void hull(final IHullTaker out) {
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int cx = this.box.minX() >> 4; cx <= this.box.maxX() >> 4; cx++) {
            for (int cz = this.box.minZ() >> 4; cz <= this.box.maxZ() >> 4; cz++) {
                final LevelChunk chunk = this.level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (int x = Math.max(this.box.minX(), cx * CHUNK); x <= Math.min(this.box.maxX(), cx * CHUNK + 15);
                        x++) {
                    for (int z = Math.max(this.box.minZ(), cz * CHUNK); z <= Math.min(this.box.maxZ(),
                            cz * CHUNK + 15); z++) {
                        for (int y = this.box.minY(); y <= this.box.maxY(); y++) {
                            final BlockState state = chunk.getBlockState(at.set(x, y, z));
                            if (!state.isAir()) {
                                out.block(x - this.box.minX(), y - this.box.minY(), z - this.box.minZ(), state);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public CompoundTag shown(final int x, final int y, final int z) {
        final BlockPos at = new BlockPos(x + this.box.minX(), y + this.box.minY(), z + this.box.minZ());
        final LevelChunk chunk = this.level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4);
        final BlockEntity one = chunk == null ? null : chunk.getBlockEntity(at);
        return one == null ? new CompoundTag() : one.getUpdateTag(this.level.registryAccess());
    }

    @Override
    public Cargo cargo() {
        Cargo all = Cargo.NONE;
        for (int cx = this.box.minX() >> 4; cx <= this.box.maxX() >> 4; cx++) {
            for (int cz = this.box.minZ() >> 4; cz <= this.box.maxZ() >> 4; cz++) {
                final LevelChunk chunk = this.level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (final BlockEntity one : chunk.getBlockEntities().values()) {
                    if (one instanceof Container store && this.holds(one.getBlockPos())) {
                        all = all.and(cargoOf(store, this.local(one.getBlockPos())));
                    }
                }
            }
        }
        return all;
    }

    private boolean holds(final BlockPos pos) {
        return pos.getX() >= this.box.minX() && pos.getX() <= this.box.maxX() && pos.getY() >= this.box.minY()
                && pos.getY() <= this.box.maxY() && pos.getZ() >= this.box.minZ() && pos.getZ() <= this.box.maxZ();
    }

    private static Cargo cargoOf(final Container store, final Vec3 place) {
        long items = 0L;
        for (int i = 0; i < store.getContainerSize(); i++) {
            items += store.getItem(i).getCount();
        }
        return new Cargo(1, items, (long) store.getContainerSize() * Math.min(store.getMaxStackSize(),
                Item.DEFAULT_MAX_STACK_SIZE), place);
    }
}
