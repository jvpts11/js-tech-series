/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * A module's places as its window's slots work them: a place that is shut now, behind a cover or in a closed drive,
 * neither gives nor takes, and the module is told of a part before it leaves, while a disk of an array still has what
 * the array is to keep.
 *
 * @param places the module's own places
 * @param shut   whether a place is shut now
 * @param leaves told of the place whose part is about to come out
 */
public record ModuleSlots(IItemHandlerModifiable places, IntPredicate shut, IntConsumer leaves)
        implements IItemHandlerModifiable {

    @Override
    public int getSlots() {
        return this.places.getSlots();
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        return this.places.getStackInSlot(slot);
    }

    @Override
    public int getSlotLimit(final int slot) {
        return this.places.getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        return !this.shut.test(slot) && this.places.isItemValid(slot, stack);
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        return this.shut.test(slot) ? stack : this.places.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        if (this.shut.test(slot)) {
            return ItemStack.EMPTY;
        }
        if (!simulate && amount > 0 && !this.places.getStackInSlot(slot).isEmpty()) {
            this.leaves.accept(slot);
        }
        return this.places.extractItem(slot, amount, simulate);
    }

    @Override
    public void setStackInSlot(final int slot, final ItemStack stack) {
        final ItemStack there = this.places.getStackInSlot(slot);
        if (!there.isEmpty() && there != stack) {
            this.leaves.accept(slot);
        }
        this.places.setStackInSlot(slot, stack);
    }
}
