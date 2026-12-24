/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.core.moving.MovingStructures;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The portables used where they stand in their docks (computers/docs/design/wireless.md): a right click with an empty
 * hand uses the device in place, still charging, and what its user does on it reaches the device in the dock as it
 * would one in the hand, while they stand near. Kept on the server only.
 */
public final class PortableDocking {

    /** How near a player stands to a dock to use the device in it, in blocks. */
    public static final double REACH = 8.0;
    /* The dock each player last used a device in. */
    private static final Map<UUID, GlobalPos> USING = new HashMap<>();

    private PortableDocking() {
    }

    /**
     * Says what the docks' users answer, once, from the mod's constructor: a player who leaves uses no dock, and a
     * world closing forgets every one, so no dock of an old world is used in the next.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class,
                event -> USING.remove(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> USING.clear());
    }

    /**
     * Whether {@code player} stands near enough to the dock at {@code dock} to use the device in it, on both sides:
     * near where the dock is in the world, so one aboard a contraption, a train or a ship, whose blocks are kept far
     * away, is as near as it looks.
     */
    public static boolean near(final Player player, final BlockPos dock) {
        return player.blockPosition().distSqr(MovingStructures.inWorld(player.level(), dock)) <= REACH * REACH;
    }

    /** {@code player} uses the device standing in the dock at {@code dock}. */
    public static void use(final ServerPlayer player, final BlockPos dock) {
        USING.put(player.getUUID(), GlobalPos.of(player.level().dimension(), dock.immutable()));
    }

    /** The device {@code device} in the dock {@code player} uses, while they stand near it; else an empty stack. */
    public static ItemStack used(final ServerPlayer player, final UUID device) {
        final ChargingDockBlockEntity dock = dockOf(player, device);
        return dock == null ? ItemStack.EMPTY : dock.held();
    }

    /** Who uses the device in the dock at {@code dock} of {@code level} now, standing near it, or null for nobody. */
    @Nullable
    public static ServerPlayer userOf(final ServerLevel level, final BlockPos dock) {
        for (final Map.Entry<UUID, GlobalPos> one : USING.entrySet()) {
            final ServerPlayer player = level.getServer().getPlayerList().getPlayer(one.getKey());
            if (player != null && player.level() == level && one.getValue().pos().equals(dock)
                    && one.getValue().dimension().equals(level.dimension())
                    && near(player, dock)) {
                return player;
            }
        }
        return null;
    }

    /** What the device {@code device} in the dock {@code player} uses shows changed: the dock tells those who see it. */
    public static void changed(final ServerPlayer player, final ServerLevel level, final UUID device) {
        final ChargingDockBlockEntity dock = dockOf(player, device);
        if (dock != null) {
            dock.deviceChanged();
        }
    }

    /* The dock {@code player} uses, holding {@code device}, while they stand near it; else null. */
    @Nullable
    private static ChargingDockBlockEntity dockOf(final ServerPlayer player, final UUID device) {
        final GlobalPos at = USING.get(player.getUUID());
        if (at == null || !at.dimension().equals(player.level().dimension())
                || !near(player, at.pos())
                || !(player.level().getBlockEntity(at.pos()) instanceof ChargingDockBlockEntity dock)
                || !device.equals(Portables.id(dock.held()))) {
            return null;
        }
        return dock;
    }
}
