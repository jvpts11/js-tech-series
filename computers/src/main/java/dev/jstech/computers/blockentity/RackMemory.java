/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.DiskSystems;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.power.UpsRating;
import dev.jstech.computers.rack.RackThermals;
import java.util.Arrays;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jetbrains.annotations.Nullable;

/**
 * What a rack keeps of the units mounted in it from one change to the next. Every tick asks the same few things of each
 * server many times over (which drives are its, which of them starts it, whether its board has its firmware), and a
 * hall of cabinets asks them of a thousand servers; none of it changes but when a unit, a part or a drive does.
 *
 * <p>What hangs on which units are mounted is forgotten when one goes in or out ({@link #unitsChanged}); what hangs on
 * an item checks that the item still says what it said, since a drive gets its system, and a board its firmware, where
 * it sits.
 */
final class RackMemory {

    /* The front slots that hold each unit's drives, by the row it is topped at, in the order the unit counts them. */
    private final int[][] driveSlots = new int[ServerRackBlockEntity.CAPACITY_U][];
    /* The parts each server had when its board was last looked at, and whether that board had no firmware. */
    private final ItemContainerContents[] partsRead = new ItemContainerContents[ServerRackBlockEntity.CAPACITY_U];
    private final boolean[] firmwareBlank = new boolean[ServerRackBlockEntity.CAPACITY_U];
    private final SystemDisk[] systemDisks = new SystemDisk[ServerRackBlockEntity.CAPACITY_U];
    @Nullable
    private Supplies supplies;

    /** A unit was mounted, taken out or swapped: what the units say together is worked out again. */
    void unitsChanged() {
        Arrays.fill(this.driveSlots, null);
        this.supplies = null;
    }

    /** The front slots that hold the drives of the unit topped at {@code row}, worked out once by {@code work}. */
    int[] driveSlots(final int row, final Supplier<int[]> work) {
        int[] slots = this.driveSlots[row];
        if (slots == null) {
            slots = work.get();
            this.driveSlots[row] = slots;
        }
        return slots;
    }

    /** Whether the board of {@code server}, topped at {@code row}, came out of the chain with no firmware on it. */
    boolean firmwareBlank(final int row, final ItemStack server) {
        final ItemContainerContents parts = ServerItem.hardware(server);
        // A part replaced leaves the server with other contents, never the same ones changed.
        if (this.partsRead[row] != parts) {
            this.partsRead[row] = parts;
            this.firmwareBlank[row] = BoardFirmware.blank(ServerItem.board(server));
        }
        return this.firmwareBlank[row];
    }

    /**
     * The drive the machine topped at {@code row} starts from, as {@link OsDisks#systemDisk} finds it among its
     * {@code count} drives, {@code preferred} the one its firmware was told to start from.
     */
    ItemStack systemDisk(final int row, final int count, final IntFunction<ItemStack> disks, final int preferred) {
        final SystemDisk known = this.systemDisks[row];
        if (known != null && known.stands(count, disks, preferred)) {
            return known.disk();
        }
        final int slot = OsDisks.systemDiskSlot(count, disks, preferred);
        this.systemDisks[row] = slot < 0 ? null : SystemDisk.found(slot, count, disks, preferred);
        return slot < 0 ? ItemStack.EMPTY : disks.apply(slot);
    }

    /** What the rack's power units and cooling add up to, worked out from the unit in each row. */
    Supplies supplies(final IntFunction<ItemStack> unitAt) {
        Supplies known = this.supplies;
        if (known == null) {
            known = Supplies.of(unitAt);
            this.supplies = known;
        }
        return known;
    }

    /**
     * What the units that serve the whole cabinet give it.
     *
     * @param ups        the rating of its UPS units and their batteries together, or none
     * @param airBudgetW how much heat its air takes away, in watts
     */
    record Supplies(@Nullable UpsRating ups, int airBudgetW) {

        private static Supplies of(final IntFunction<ItemStack> unitAt) {
            int cooling = 0;
            for (int row = 0; row < ServerRackBlockEntity.CAPACITY_U; row++) {
                cooling += RackUnitItem.coolingWattsOf(unitAt.apply(row));
            }
            return new Supplies(RackUnitItem.rackUps(ServerRackBlockEntity.CAPACITY_U, unitAt),
                    RackThermals.budgetWatts(cooling));
        }
    }

    /**
     * The drive a machine starts from, with every drive that was looked at to find it and the systems each had: while
     * those are the same drives with the same systems, it is still the one.
     *
     * @param slot      which of the machine's drives it is
     * @param count     how many drives the machine had
     * @param preferred the drive its firmware was told to start from
     * @param looked    the drives up to it
     * @param systems   the systems each of those had
     */
    private record SystemDisk(int slot, int count, int preferred, ItemStack[] looked, DiskSystems[] systems) {

        private static SystemDisk found(final int slot, final int count, final IntFunction<ItemStack> disks,
                                        final int preferred) {
            // Told to start from this one, the machine looks at no other; else at each in turn up to it.
            final int first = slot == preferred ? slot : 0;
            final ItemStack[] looked = new ItemStack[slot - first + 1];
            final DiskSystems[] systems = new DiskSystems[looked.length];
            for (int i = 0; i < looked.length; i++) {
                looked[i] = disks.apply(first + i);
                systems[i] = OsDisks.systemsOn(looked[i]);
            }
            return new SystemDisk(slot, count, preferred, looked, systems);
        }

        private ItemStack disk() {
            return this.looked[this.looked.length - 1];
        }

        private boolean stands(final int drives, final IntFunction<ItemStack> disks, final int told) {
            // A machine told to start from a drive that has no system looks at that one too: it is not remembered.
            if (drives != this.count || told != this.preferred || told >= 0 && told != this.slot) {
                return false;
            }
            final int first = this.slot - this.looked.length + 1;
            for (int i = 0; i < this.looked.length; i++) {
                if (disks.apply(first + i) != this.looked[i] || this.looked[i].isEmpty()
                        || OsDisks.systemsOn(this.looked[i]) != this.systems[i]) {
                    return false;
                }
            }
            // The system may itself be gone from the world, as one a player wrote and took away is.
            return OsDisks.hasSystem(disk());
        }
    }
}
