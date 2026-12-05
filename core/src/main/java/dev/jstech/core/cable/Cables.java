/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.cable;

import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.GridPlace;
import dev.jstech.core.grid.GridPlaces;
import dev.jstech.core.util.Loaded;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/**
 * Reading cable blocks from the blocks around them: which wires reach a device's face, the number each wire is known by
 * in its grid, and the blocks a set of those numbers stand in.
 */
public final class Cables {

    private Cables() {
    }

    /**
     * The wires of the cable block beside the block at {@code pos}, beyond its {@code face}, that cross into it: those
     * that join it, as the cable block worked out from what the block takes on that face. None when no cable block
     * stands there.
     */
    public static List<Wire> reaching(final BlockGetter level, final BlockPos pos, final Direction face) {
        final CableBlockEntity cable = at(level, pos.relative(face));
        return cable == null ? List.of() : cable.wiresThrough(face.getOpposite());
    }

    /**
     * The cable block at {@code pos}, or null when none stands there.
     *
     * <p>The block is looked at before its block entity is asked for. Most places a device asks about hold no cable,
     * and asking the game for the block entity of a place that has none is not free: it looks the place up, takes it
     * off the list of block entities waiting to load, and goes to make one before finding the block has none. Machines
     * ask about the places round them every tick, so that cost was paid many times over.
     *
     * <p>On the server a loaded chunk is read itself: the level's own read leaves a ticket on the chunk for the next
     * tick to clear, which, from every machine every tick, cost more than the reading.
     */
    public static @Nullable CableBlockEntity at(final BlockGetter level, final BlockPos pos) {
        final LevelChunk chunk = level instanceof ServerLevel server ? Loaded.serverChunk(server, pos) : null;
        final BlockGetter from = chunk != null ? chunk : level;
        if (!(from.getBlockState(pos).getBlock() instanceof CableBlock)) {
            return null;
        }
        final BlockEntity entity = chunk != null ? chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE)
                : level.getBlockEntity(pos);
        return entity instanceof CableBlockEntity cable ? cable : null;
    }

    /** Whether the block at {@code pos} is a cable block holding a wire of {@code type}. */
    public static boolean holds(final BlockGetter level, final BlockPos pos, final CableType type) {
        final CableBlockEntity cable = at(level, pos);
        return cable != null && cable.holds(type);
    }

    /** The number the wire of {@code type} in the cable block at {@code pos} is known by in its grid, if it is in. */
    public static OptionalLong number(final ServerLevel level, final BlockPos pos, final CableType type) {
        return CoreGrids.places(level).find(GridPlace.wire(pos.asLong(), Wire.of(type).slot().id()));
    }

    /** The blocks {@code numbers} stand in, each once, in the order first met. */
    public static Set<BlockPos> blocksOf(final ServerLevel level, final Collection<Long> numbers) {
        final GridPlaces places = CoreGrids.places(level);
        final Set<BlockPos> blocks = new LinkedHashSet<>();
        for (final long number : numbers) {
            final GridPlace place = places.place(number);
            if (place != null) {
                blocks.add(BlockPos.of(place.pos()));
            }
        }
        return blocks;
    }

    /** The block a number stands in, or null when it stands for no place. */
    public static @Nullable BlockPos blockOf(final ServerLevel level, final long number) {
        final GridPlace place = CoreGrids.places(level).place(number);
        return place == null ? null : BlockPos.of(place.pos());
    }

    /** Lays a wire of {@code type} at {@code pos}, in the cable block there or a new one; false when it could not. */
    public static boolean lay(final Level level, final BlockPos pos, final CableType type) {
        return CableItem.lay(level, pos, type);
    }
}
