/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The cords of the notebook chargers players hold (computers/docs/design/power.md): a player takes a charger's cord
 * in hand and plugs it into one notebook within its reach, as a real one is plugged in; nothing charges by being near.
 * Held on the server only, until it is plugged in or put back.
 */
public final class NotebookCords {

    /** How far a charger's cord reaches from the charger to a notebook, in blocks. */
    public static final double REACH = 3.0;
    /* Which charger's cord each player holds, by the charger's place. */
    private static final Map<UUID, GlobalPos> HELD = new HashMap<>();

    private NotebookCords() {
    }

    /**
     * Says what the cords answer, once, from the mod's constructor: a player who leaves lets go of the cord in hand,
     * and a world closing lets go of every one, so no cord of an old world is held in the next.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class,
                event -> HELD.remove(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> HELD.clear());
    }

    /** {@code player} takes the cord of the charger at {@code charger} in hand. */
    public static void hold(final ServerPlayer player, final BlockPos charger) {
        HELD.put(player.getUUID(), GlobalPos.of(player.level().dimension(), charger.immutable()));
    }

    /** The charger whose cord {@code player} holds, in the level they stand in; null when they hold none there. */
    @Nullable
    public static BlockPos held(final ServerPlayer player) {
        final GlobalPos at = HELD.get(player.getUUID());
        return at != null && at.dimension().equals(player.level().dimension()) ? at.pos() : null;
    }

    /** {@code player} lets go of the cord they hold, plugged in or put back. */
    public static void letGo(final ServerPlayer player) {
        HELD.remove(player.getUUID());
    }

    /** Whether a charger at {@code charger} reaches a notebook at {@code notebook} with its cord. */
    public static boolean reaches(final BlockPos charger, final BlockPos notebook) {
        return charger.distSqr(notebook) <= REACH * REACH;
    }
}
