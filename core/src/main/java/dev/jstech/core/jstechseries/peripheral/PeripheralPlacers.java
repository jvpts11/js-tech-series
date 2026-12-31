/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.peripheral;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Who placed the blocks placed a moment ago, for a peripheral to learn on its first tick who put it there: what it
 * links to is that player's business and nobody else's, and a block entity is never told its placer by the game.
 *
 * <p>Only the blocks with a block entity of the last second are held, so it stays as short as a second's building.
 */
@ApiStatus.Internal
public final class PeripheralPlacers {

    private static final Deque<Placed> LATELY = new ArrayDeque<>();
    private static final long HELD_TICKS = 20;

    private PeripheralPlacers() {
    }

    /** Hands the game's bus what notes a block as it is placed, once, from the Core. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(BlockEvent.EntityPlaceEvent.class, PeripheralPlacers::placed);
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> LATELY.clear());
    }

    /** Who placed the block at {@code pos} within the last second, or null when no player did. */
    @Nullable
    static UUID of(final ServerLevel level, final BlockPos pos) {
        forgetOld(level.getServer().getTickCount());
        // The last one placed there, where a block was broken and another put in its place within the second.
        final Iterator<Placed> newestFirst = LATELY.descendingIterator();
        while (newestFirst.hasNext()) {
            final Placed one = newestFirst.next();
            if (one.dimension().equals(level.dimension()) && one.pos().equals(pos)) {
                return one.player();
            }
        }
        return null;
    }

    private static void placed(final BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getPlacedBlock().hasBlockEntity()) {
            final int now = player.server.getTickCount();
            forgetOld(now);
            LATELY.addLast(new Placed(player.serverLevel().dimension(), event.getPos().immutable(), player.getUUID(),
                    now));
        }
    }

    private static void forgetOld(final int now) {
        while (!LATELY.isEmpty() && now - LATELY.peekFirst().tick() > HELD_TICKS) {
            LATELY.removeFirst();
        }
    }

    /** A block, where it was placed, by whom and at which tick of the server. */
    private record Placed(ResourceKey<Level> dimension, BlockPos pos, UUID player, int tick) {
    }
}
