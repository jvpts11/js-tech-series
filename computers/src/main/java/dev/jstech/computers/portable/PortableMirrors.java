/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/**
 * The telephones used from a computer (computers/docs/design/operating-systems.md): with Your phone open, the one it
 * shows is worked from the computer's screen while it stays in its player's inventory, and what is done there reaches
 * it as it would in the hand. The window says every little while that it is still open; one that stopped saying so is
 * closed. Kept on the server only.
 */
public final class PortableMirrors {

    /** How long a window that has said it is open is taken to be, in ticks. */
    public static final long KEPT = 100L;
    private static final Map<UUID, Use> USING = new HashMap<>();

    private PortableMirrors() {
    }

    /** Says what a player leaving and a world closing do to them, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class,
                event -> USING.remove(event.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> USING.clear());
    }

    /** {@code player} has the device {@code device} on a computer's screen. */
    public static void use(final ServerPlayer player, final UUID device) {
        USING.put(player.getUUID(), new Use(device, player.serverLevel().getGameTime() + KEPT));
    }

    /** {@code player} closed the window it was on. */
    public static void leave(final ServerPlayer player) {
        USING.remove(player.getUUID());
    }

    /** Whether {@code player} uses the device {@code device} from a computer now. */
    static boolean uses(final ServerPlayer player, final UUID device) {
        final Use use = USING.get(player.getUUID());
        return use != null && use.device().equals(device) && player.serverLevel().getGameTime() <= use.until();
    }

    /** The device {@code device} in {@code player}'s inventory, while they use it from a computer; else none. */
    static ItemStack used(final ServerPlayer player, final UUID device) {
        return uses(player, device) ? carried(player, device) : ItemStack.EMPTY;
    }

    /** The device {@code device} wherever it is in {@code player}'s inventory, or an empty stack. */
    public static ItemStack carried(final ServerPlayer player, final UUID device) {
        for (final ItemStack stack : player.getInventory().items) {
            if (stack.getItem() instanceof PortableItem && device.equals(Portables.id(stack))) {
                return stack;
            }
        }
        final ItemStack off = player.getOffhandItem();
        return off.getItem() instanceof PortableItem && device.equals(Portables.id(off)) ? off : ItemStack.EMPTY;
    }

    /* Which device, and the game time until which its window is taken to be open. */
    private record Use(UUID device, long until) {
    }
}
