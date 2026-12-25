/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.hardware.BayDriveSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The drives in a front's 5.25-inch bays and its USB ports, with what they hold: a small computer's case or a
 * Mainframe's I/O Module. A click works them, and a look outlines them, the same way on both, so what a player learns
 * on a PC holds on a Mainframe.
 *
 * <p>Its slots are its bays, then its ports, one item in each.
 */
public interface IDriveFront {

    /** The most bays a front has, whose slots come before its ports'. */
    int BAYS = 2;

    /** The slot of port {@code port}, after the bays'. */
    static int portSlot(final int port) {
        return BAYS + port;
    }

    /** How many 5.25-inch bays it has. */
    int bays();

    /** How many USB ports it has. */
    int ports();

    /** The part in bay {@code bay}, by its kind, or null for an empty bay or one it does not have. */
    @Nullable
    BayDriveSpec.Kind kind(int bay);

    /** The tray of the drive in bay {@code bay}. */
    DiscTray tray(int bay);

    /**
     * Whether its machine is reading the disc in the drive in bay {@code bay}, installing a system or a program from
     * it: the tray stays in until the work is done. Both sides answer alike.
     */
    boolean reading(int bay);

    /** What slot {@code slot} holds, read or not. */
    ItemStack held(int slot);

    /** The stick in port {@code port}, or nothing. */
    default ItemStack stick(final int port) {
        return port >= 0 && port < ports() ? held(portSlot(port)) : ItemStack.EMPTY;
    }

    /** The disc the drive in bay {@code bay} reads: the one on its tray, with the tray in. */
    default ItemStack readable(final int bay) {
        final BayDriveSpec.Kind kind = kind(bay);
        final ItemStack disc = held(bay);
        return kind != null && kind.reads() != null && tray(bay).reads(disc) ? disc : ItemStack.EMPTY;
    }

    /** The volume the system addresses slot {@code slot} by. */
    default MediaVolume volume(final int slot) {
        return MediaVolume.front(at().asLong(), slot);
    }

    /** Whether slot {@code slot} takes {@code stack}. */
    boolean accepts(int slot, ItemStack stack);

    /**
     * Puts {@code stack} in slot {@code slot}.
     *
     * @return what is left over: empty when it went in, the stack unchanged when the slot takes it not or is full
     */
    ItemStack insert(int slot, ItemStack stack);

    /** Takes out and returns what slot {@code slot} holds, or nothing when it is empty. */
    ItemStack take(int slot);

    /**
     * What a screen's eject does to slot {@code slot}: the tray of a drive in a bay comes out, unless its disc is being
     * read or it is out already, and the disc waits on it for a hand; a port hands its stick to the player, or lets it
     * fall by the machine when the player has no room.
     */
    default void eject(final int slot, final ServerLevel level, final ServerPlayer player) {
        if (slot < BAYS) {
            final BayDriveSpec.Kind kind = kind(slot);
            if (kind != null && kind.reads() != null && !reading(slot) && !tray(slot).isOpen()) {
                tray(slot).press(level, at());
            }
            return;
        }
        final ItemStack out = take(slot);
        if (!out.isEmpty() && !player.addItem(out)) {
            Containers.dropItemStack(level, at().getX() + 0.5, at().getY() + 1.0, at().getZ() + 0.5, out);
        }
    }

    /** Has its machine write what it keeps in memory of its disks onto them, before one of them leaves. */
    void settleDisks();

    /** The world it stands in, or none before it stands in any. */
    @Nullable
    Level level();

    /** The block whose machine or module it is: it is heard from there, and what a hand has no room for falls by it. */
    BlockPos at();
}
