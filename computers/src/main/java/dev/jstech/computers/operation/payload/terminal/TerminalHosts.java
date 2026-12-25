/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.terminal;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.notebook.NotebookCarry;
import dev.jstech.computers.operation.DataHandoff;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.moving.MovingStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the computer a terminal payload is about from the monitor and host positions it names.
 */
public final class TerminalHosts {

    private TerminalHosts() {
    }

    static IComputerTerminalHost openTerminal(final ServerPlayer player, final IHostAddress monitorPos,
                                              final IHostAddress hostPos) {
        if (player.containerMenu instanceof ComputerTerminalMenu menu
                && menu.screenAddress().equals(monitorPos)
                && menu.hostAddress().equals(hostPos)
                && Hosts.at(player.level(), hostPos) instanceof IComputerTerminalHost host) {
            return host;
        }
        return null;
    }

    /**
     * The computer a payload gated onto {@code menu} is about, resolved fresh from where the menu says it is: the
     * gate already proved the menu is open and stands on the block the payload names, so nothing here re-checks that.
     * The payload's own {@code monitorPos} is still checked against the menu's, so a payload that names a foreign
     * monitor while riding a real terminal's gate is refused rather than acted on.
     */
    @Nullable
    static IComputerTerminalHost hostOf(final ComputerTerminalMenu menu, final IHostAddress monitorPos,
                                        final ServerLevel level) {
        if (!menu.screenAddress().equals(monitorPos)) {
            return null;
        }
        return Hosts.at(level, menu.hostAddress()) instanceof IComputerTerminalHost host ? host : null;
    }

    /**
     * The item source a deposit payload names: the cursor when {@code slotIndex} is one of the two cursor markers,
     * otherwise the menu slot at that index, or {@code null} when the index is outside the menu. Every slot in a
     * terminal menu belongs to the player's inventory, so any in-range slot is a legitimate source.
     */
    @Nullable
    static DataHandoff.ISource sourceOf(final ComputerTerminalMenu menu, final ServerPlayer player,
                                        final int slotIndex, final int cursor, final int cursorOne) {
        if (slotIndex == cursor || slotIndex == cursorOne) {
            return DataHandoff.cursor(player);
        }
        if (slotIndex < 0 || slotIndex >= menu.slots.size()) {
            return null;
        }
        return DataHandoff.slot(menu.getSlot(slotIndex), player);
    }

    /**
     * Resolves the computer for a craft request that may come from the MC-NET terminal (its container menu) OR
     * the desktop Network Interactor (no menu, authenticated by proximity to a linked monitor). Tries the
     * terminal first, then the NI host, so the shared craft flow works from both.
     */
    public static IComputerTerminalHost craftHost(final ServerPlayer player, final ServerLevel level,
                                                  final IHostAddress monitorPos, final IHostAddress hostPos) {
        final IComputerTerminalHost terminal = openTerminal(player, monitorPos, hostPos);
        if (terminal != null) {
            return terminal;
        }
        return niHost(player, level, hostPos, monitorPos);
    }

    /**
     * The computer at {@code hostPos}, for a question that only reads what a window of it shows and whose gate already
     * found the player at its screen or in sight of its face ({@link ComputerAccess#machineOrFace}); null for none.
     */
    @Nullable
    public static IComputerTerminalHost shown(final ServerLevel level, final IHostAddress hostPos) {
        return Hosts.at(level, hostPos) instanceof IComputerTerminalHost host ? host : null;
    }

    /**
     * Resolves the host computer for a desktop Network Interactor action, validating the player is within
     * reach of the monitor (the desktop is a client-only Screen with no server menu to authenticate against).
     * A notebook's own glass in the hand has no block to stand near: only the player holding that notebook
     * drives it.
     */
    public static IComputerTerminalHost niHost(final ServerPlayer player, final ServerLevel level,
                                               final IHostAddress hostPos, final IHostAddress monitorPos) {
        // A player with that machine's desktop open is at it, wherever its glass is: a session's is another's monitor.
        if (ComputerAccess.atScreenOf(player, hostPos)) {
            return Hosts.at(level, hostPos) instanceof IComputerTerminalHost host ? host : null;
        }
        final BlockPos glass = monitorPos.blockPos();
        if (glass == null) {
            return monitorPos instanceof IHostAddress.Notebook notebook && monitorPos.equals(hostPos)
                    && NotebookCarry.holds(player, notebook.id())
                    && Hosts.at(level, hostPos) instanceof IComputerTerminalHost host ? host : null;
        }
        // A monitor aboard a moving structure is where the structure has it in the world now.
        if (player.distanceToSqr(MovingStructures.inWorld(level, Vec3.atCenterOf(glass))) > 64.0) {
            return null;
        }
        if (!(Hosts.at(level, hostPos) instanceof IComputerTerminalHost host)) {
            return null;
        }
        /*
         * Anti-spoof: the monitor must actually be a linked peripheral of this host, so a player near any
         * monitor cannot drive a foreign computer by sending that computer's position as the host; and one the host
         * disabled shows it nothing.
         */
        if (!(host instanceof IPeripheralOwner owner)
                || !owner.enabledEndpoints().contains(glass.asLong())) {
            return null;
        }
        return host;
    }

    public static long inventoryRoomFor(final ServerPlayer player, final StorageKey key, final int maxStack) {
        final ItemStack probe = key.stack(1);
        final Inventory inv = player.getInventory();
        long room = 0L;
        for (int i = 0; i < inv.items.size(); i++) {
            final ItemStack slot = inv.items.get(i);
            if (slot.isEmpty()) {
                room += maxStack;
            } else if (ItemStack.isSameItemSameComponents(slot, probe)) {
                room += Math.max(0, maxStack - slot.getCount());
            }
        }
        return room;
    }
}
