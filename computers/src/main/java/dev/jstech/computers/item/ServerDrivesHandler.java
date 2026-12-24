/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.function.Supplier;

/**
 * An item-handler view over the drives a server carries in its item (computers/docs/design/servers-and-racks.md),
 * for its assembly screen: one slot for each of its own bays, in their order, which a rack or a tank fills from these
 * when the server is mounted and empties back into them when it is pulled out.
 */
public final class ServerDrivesHandler implements IItemHandlerModifiable {

    private final Supplier<ItemStack> server;
    /* Told after every write, so whatever holds the server reads it afresh. */
    private final Runnable changed;

    public ServerDrivesHandler(final Supplier<ItemStack> server, final Runnable changed) {
        this.server = server;
        this.changed = changed;
    }

    @Override
    public int getSlots() {
        final RackChassis chassis = ServerItem.chassisOf(server.get());
        return chassis == null ? 0 : ServerItem.ownBays(chassis);
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        final ItemContainerContents drives = carried();
        return slot >= 0 && slot < drives.getSlots() ? drives.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setStackInSlot(final int slot, final ItemStack stack) {
        final int bays = getSlots();
        if (slot < 0 || slot >= bays) {
            return;
        }
        final ItemContainerContents current = carried();
        final NonNullList<ItemStack> drives = NonNullList.withSize(bays, ItemStack.EMPTY);
        boolean any = false;
        for (int i = 0; i < bays; i++) {
            final ItemStack drive = i == slot ? stack.copyWithCount(Math.min(stack.getCount(), 1))
                    : i < current.getSlots() ? current.getStackInSlot(i).copy() : ItemStack.EMPTY;
            drives.set(i, drive);
            any |= !drive.isEmpty();
        }
        final ItemStack held = server.get();
        if (!(held.getItem() instanceof ServerItem)) {
            return; // the server left the hand; ignore the write
        }
        if (any) {
            held.set(ComputingComponents.SERVER_DRIVES.get(), ItemContainerContents.fromItems(drives));
        } else {
            held.remove(ComputingComponents.SERVER_DRIVES.get());
        }
        changed.run();
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack) || !getStackInSlot(slot).isEmpty()) {
            return stack;
        }
        if (!simulate) {
            setStackInSlot(slot, stack.copyWithCount(1));
        }
        return stack.copyWithCount(stack.getCount() - 1);
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        final ItemStack drive = getStackInSlot(slot);
        if (amount <= 0 || drive.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack taken = drive.copy();
        if (!simulate) {
            setStackInSlot(slot, ItemStack.EMPTY);
        }
        return taken;
    }

    @Override
    public int getSlotLimit(final int slot) {
        return 1;
    }

    /*
     * A drive of the server's era or an earlier one, as its rack's bays take: the server mounts only where it fits. An
     * AI Server's last one is its media slot, which takes a USB stick or an optical disc as well
     * (computers/docs/design/ai.md). A bay the server does not have takes nothing, or what went in would be lost: the
     * window may still show the bays of the one it was opened on.
     */
    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        if (slot < 0 || slot >= getSlots()) {
            return false;
        }
        final RackChassis chassis = ServerItem.chassisOf(server.get());
        if (chassis != null && chassis.isAiServer() && slot == chassis.driveSlots() - 1
                && stack.getItem() instanceof FormattedMediaItem media) {
            return media.format() != MediaFormat.FLOPPY;
        }
        final DiskSpec disk = HardwareRegistry.disk(stack);
        return chassis != null && disk != null && PartFitting.diskFits(disk, chassis.era());
    }

    private ItemContainerContents carried() {
        return server.get().getOrDefault(ComputingComponents.SERVER_DRIVES.get(), ItemContainerContents.EMPTY);
    }
}
