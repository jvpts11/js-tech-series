/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.blockentity.BoolField;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * What a machine with parts inside carries in its item (computers/docs/design/survival.md): every place of every
 * handler it keeps parts in, one handler after the other, its name, and the mark of one a machine put together and
 * nobody started yet. Placed from that item, it stands with them. Every computer that can come assembled shares it,
 * from a Personal Computer to a Mainframe, and so does a Mainframe's module of parts, which has no name nor mark.
 */
public final class CarriedParts {

    /* Made by a machine and never started since: its first start runs its self-test. */
    private final BoolField neverStarted;

    /** The mark kept among {@code fields}, a computer's. */
    CarriedParts(final BlockEntityFields fields) {
        this.neverStarted = fields.flag("NeverStarted", false).save();
    }

    /** Whether it was made by a machine and never started since. */
    boolean neverStarted() {
        return neverStarted.get();
    }

    /** It runs: from its first start on it is no longer a machine that never started. */
    void started() {
        if (neverStarted.get()) {
            neverStarted.set(false);
        }
    }

    /**
     * Placed from an item that carries {@code parts}, they go into {@code places}, each where it was; and it is one
     * never started when the item is marked so.
     */
    void placed(final ItemContainerContents parts, final boolean marked, final List<IItemHandlerModifiable> places) {
        putIn(parts, places);
        neverStarted.set(marked);
    }

    /** As an item: what {@code places} hold, {@code name} where it has one, and the mark. */
    void collect(final DataComponentMap.Builder components, final String name,
                 final List<IItemHandlerModifiable> places) {
        collectParts(components, places);
        if (!name.isEmpty()) {
            components.set(ComputingComponents.COMPUTER_NAME.get(), name);
        }
        if (neverStarted.get()) {
            components.set(ComputingComponents.NEVER_STARTED.get(), Unit.INSTANCE);
        }
    }

    /** {@code parts} into {@code places}, each place in its order, one handler after the other. */
    public static void putIn(final ItemContainerContents parts, final List<IItemHandlerModifiable> places) {
        int at = 0;
        for (final IItemHandlerModifiable each : places) {
            for (int slot = 0; slot < each.getSlots() && at < parts.getSlots(); slot++, at++) {
                each.setStackInSlot(slot, parts.getStackInSlot(at).copy());
            }
        }
    }

    /** What {@code places} hold onto {@code components}, place for place; nothing when they are all empty. */
    public static void collectParts(final DataComponentMap.Builder components,
                                    final List<IItemHandlerModifiable> places) {
        final List<ItemStack> parts = new ArrayList<>();
        boolean any = false;
        for (final IItemHandlerModifiable each : places) {
            for (int slot = 0; slot < each.getSlots(); slot++) {
                parts.add(each.getStackInSlot(slot).copy());
                any |= !each.getStackInSlot(slot).isEmpty();
            }
        }
        if (any) {
            components.set(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.fromItems(parts));
        }
    }
}
