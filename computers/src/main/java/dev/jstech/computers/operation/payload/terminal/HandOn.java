/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.terminal;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Items on their last step, from a computer's own storage into a player's inventory. Everything a network holds
 * reaches a player through a computer (computers/docs/design/operations.md); a request may ask that what it brings be
 * handed on as it lands, so nobody has to ask twice. What the player has no room for, or was not there to take, stays
 * in the computer, and they are told so.
 */
@TextHolder
public final class HandOn {

    /* How far from the glass they asked at a player may have gone and still be handed what came. */
    private static final double REACH = 32.0;
    private static final TextKey AWAY = TextKey.of("jsc.interactor.hand.away",
            "%s %s stayed in the storage of %s: you had gone away");
    private static final TextKey NO_ROOM = TextKey.of("jsc.interactor.hand.no_room",
            "%s %s stayed in the storage of %s: your inventory has no more room");

    private HandOn() {
    }

    /**
     * Hands over up to {@code asked} of {@code key} out of {@code store}, never more than the player has room for;
     * what did not fit after all goes back where it came from, and what the store will not take back goes at the
     * player's feet. How many were handed over.
     */
    public static long handOver(final LocalStore store, final ServerPlayer player, final StorageKey key,
                                final long asked) {
        if (!key.isItem()) {
            return 0L;
        }
        final int maxStack = Math.max(1, key.stack(1).getMaxStackSize());
        final long fits = Math.min(Math.min(asked, store.count(key)),
                TerminalHosts.inventoryRoomFor(player, key, maxStack));
        if (fits <= 0L) {
            return 0L;
        }
        final long taken = store.extract(key, fits);
        long left = taken;
        while (left > 0L) {
            final int batch = (int) Math.min(left, maxStack);
            final ItemStack out = key.stack(batch);
            // What did not fit is left in the stack.
            player.getInventory().add(out);
            final int placed = batch - out.getCount();
            left -= placed;
            if (placed <= 0) {
                break;
            }
        }
        long dropped = left > 0L ? left - store.insert(key, left) : 0L;
        while (dropped > 0L) {
            final int batch = (int) Math.min(dropped, maxStack);
            player.drop(key.stack(batch), false);
            dropped -= batch;
        }
        // The screen they are at holds none of their slots, and the game would hear of it only once that was closed.
        player.inventoryMenu.broadcastChanges();
        return taken - left;
    }

    /**
     * What to do once {@code pull} settles, having brought items of {@code key} into the storage of {@code host}, the
     * computer at {@code address}: hand them on to the player who asked at {@code glass}, and then {@code after}.
     */
    public static Runnable whenHere(final ServerPlayer player, final ServerLevel level,
                                    final IComputerTerminalHost host, final IHostAddress address,
                                    final IHostAddress glass, final StorageKey key, final INetworkOperation pull,
                                    final Runnable after) {
        return () -> {
            final long came = pull.liveRecord().moved();
            if (came > 0L && key.isItem()) {
                final boolean here = within(player, level, address, glass);
                final long left = came - (here ? handOver(host.localStore(), player, key, came) : 0L);
                if (left > 0L && !player.hasDisconnected()) {
                    player.displayClientMessage(GameText.component((here ? NO_ROOM : AWAY).with(left,
                            GameText.of(key.displayName()), host.hostname())), false);
                }
            }
            after.run();
        };
    }

    private static boolean within(final ServerPlayer player, final ServerLevel level, final IHostAddress address,
                                  final IHostAddress glass) {
        if (player.hasDisconnected() || !player.isAlive() || player.serverLevel() != level) {
            return false;
        }
        final BlockPos at = glass.blockPos();
        return at == null ? TerminalHosts.niHost(player, level, address, glass) != null
                : player.distanceToSqr(MovingStructures.inWorld(level, Vec3.atCenterOf(at))) <= REACH * REACH;
    }
}
