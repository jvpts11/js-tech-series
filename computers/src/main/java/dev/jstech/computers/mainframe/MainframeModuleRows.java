/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A Mainframe's two rows of modules, kept between the moments they change: read many times a tick (its disks, its
 * cards, its memory), they are walked again only when a module comes or goes, and every few seconds besides, for a row
 * that runs into a chunk loaded after the cabinet's. Each time they are walked, the modules learn which of their sides
 * are docked and those that left a row are told they are docked no longer.
 */
public final class MainframeModuleRows {

    private final AbstractModularCabinetBlockEntity mainframe;
    private final Map<MainframeSide, List<IMainframeModule>> rows = new EnumMap<>(MainframeSide.class);
    private List<IMainframeModule> all = List.of();
    private boolean dirty = true;
    private long walkedAt = Long.MIN_VALUE;

    /* How often the rows are walked again when nothing said they changed, in ticks. */
    private static final int WALK_EVERY = 100;

    public MainframeModuleRows(final AbstractModularCabinetBlockEntity mainframe) {
        this.mainframe = mainframe;
        for (final MainframeSide side : MainframeSide.values()) {
            rows.put(side, List.of());
        }
    }

    /** Says a module came or went, so the rows are walked again on the next tick. */
    public void changed() {
        dirty = true;
    }

    /** Walks the rows again when they changed or are due; true when what they hold is not what it was. */
    public boolean tick(final ServerLevel level) {
        if (!dirty && level.getGameTime() - walkedAt < WALK_EVERY) {
            return false;
        }
        dirty = false;
        walkedAt = level.getGameTime();
        final List<IMainframeModule> before = all;
        final List<IMainframeModule> now = new ArrayList<>();
        for (final MainframeSide side : MainframeSide.values()) {
            final List<IMainframeModule> row = MainframeModuleChain.row(level, mainframe, side);
            rows.put(side, List.copyOf(row));
            for (int n = 0; n < row.size(); n++) {
                // Docked toward the cabinet always, and outward too when another module follows it.
                final int outer = n + 1 < row.size() ? side.bit() : 0;
                row.get(n).dock(side.opposite().bit() | outer, side);
            }
            now.addAll(row);
        }
        for (final IMainframeModule left : before) {
            if (!now.contains(left)) {
                left.dock(0, null);
            }
        }
        all = List.copyOf(now);
        return !before.equals(all);
    }

    /** Lets every module go, as the Mainframe is broken: none of them is docked any more. */
    public void release() {
        for (final IMainframeModule module : all) {
            module.dock(0, null);
        }
        all = List.of();
        for (final MainframeSide side : MainframeSide.values()) {
            rows.put(side, List.of());
        }
    }

    /** Every module docked, the left row from the cabinet out, then the right. */
    public List<IMainframeModule> all() {
        return all;
    }

    /** The modules of the row along {@code side}, from the cabinet out. */
    public List<IMainframeModule> row(final MainframeSide side) {
        return rows.get(side);
    }

    /** The modules docked that are {@code type}, in the order of {@link #all()}. */
    public <T> List<T> of(final Class<T> type) {
        List<T> found = null;
        for (final IMainframeModule module : all) {
            if (type.isInstance(module)) {
                if (found == null) {
                    found = new ArrayList<>();
                }
                found.add(type.cast(module));
            }
        }
        return found == null ? Collections.emptyList() : found;
    }

    /** Every disk bay of its modules, the Storage Modules' and the I/O Modules' hot-swap bays, in row order. */
    public List<DiskBay> diskBays() {
        final List<DiskBay> out = new ArrayList<>();
        for (final IModuleDisks module : of(IModuleDisks.class)) {
            for (int bay = 0; bay < module.diskBays(); bay++) {
                out.add(new DiskBay(module, bay));
            }
        }
        return out;
    }

    /** The cards in its Card Expansion Modules, module by module and slot by slot, the empty slots left out. */
    public List<ItemStack> cards() {
        final List<ItemStack> out = new ArrayList<>();
        for (final PartsModuleBlockEntity module : of(PartsModuleBlockEntity.class)) {
            if (module.kind() == MainframeModuleKind.CARD_EXPANSION) {
                out.addAll(module.held());
            }
        }
        return out;
    }

    /** The memory modules in its Memory Expansion Modules, drawer by drawer, the empty banks left out. */
    public List<ItemStack> memory() {
        final List<ItemStack> out = new ArrayList<>();
        for (final PartsModuleBlockEntity module : of(PartsModuleBlockEntity.class)) {
            if (module.kind() == MainframeModuleKind.MEMORY_EXPANSION) {
                out.addAll(module.held());
            }
        }
        return out;
    }

    /** The memory its Memory Expansion Modules add to its index, in items of 4 MB. */
    public long memoryItems() {
        long items = 0L;
        for (final PartsModuleBlockEntity module : of(PartsModuleBlockEntity.class)) {
            items += module.memoryItems();
        }
        return items;
    }

    /** One disk bay of a module: bay {@code bay} of {@code module}. */
    public record DiskBay(IModuleDisks module, int bay) {

        /** The disk in it, or an empty stack. */
        public ItemStack disk() {
            return module.disk(bay);
        }
    }

    /** The sides with a row of modules, as a mask of {@link MainframeSide} bits, so the covers there come off. */
    public int sides() {
        int mask = 0;
        for (final MainframeSide side : MainframeSide.values()) {
            mask |= rows.get(side).isEmpty() ? 0 : side.bit();
        }
        return mask;
    }
}
