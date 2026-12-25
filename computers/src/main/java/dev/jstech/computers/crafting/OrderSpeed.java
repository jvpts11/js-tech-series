/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * How fast a network works at one craft, as an estimate counts on: every Crafting Computer that is on together where a
 * supercomputer is ready to share the craft out, the fastest of them alone where none is.
 *
 * @param work    the work done a tick, in the units of {@link CraftingWork}; 0 when nothing there can craft
 * @param threads how many of the craft's machine steps run at once
 * @param slots   how many slots the ready supercomputer with the most of them has free; 0 where none is ready
 * @param crew    how many Crafting Computers are on
 */
public record OrderSpeed(double work, int threads, long slots, int crew) {

    /** The speed of the network {@code mainframe} runs, as it stands now. */
    public static OrderSpeed of(final ServerLevel level, final MainframeBlockEntity mainframe) {
        long slots = 0L;
        boolean ready = false;
        for (final BlockPos pos : mainframe.supercomputerPositions()) {
            if (Loaded.blockEntity(level, pos) instanceof HbwInterfaceBlockEntity one && one.clusterOnline()) {
                ready = true;
                slots = Math.max(slots, one.parallelCrafts() - one.craftSlotsInUse());
            }
        }
        final List<CraftingComputerBlockEntity> crew = new ArrayList<>();
        for (final BlockPos pos : mainframe.craftingComputerPositions()) {
            if (Loaded.blockEntity(level, pos) instanceof CraftingComputerBlockEntity one && one.canCraft()) {
                crew.add(one);
            }
        }
        double work = 0.0;
        int threads = 0;
        for (final CraftingComputerBlockEntity one : crew) {
            if (ready) {
                work += one.craftingRate();
                threads += one.craftingThreads();
            } else if (one.craftingRate() > work) {
                work = one.craftingRate();
                threads = one.craftingThreads();
            }
        }
        return new OrderSpeed(work, threads, slots, crew.size());
    }

    /** The work done a tick in whole units, never below one: what a plan divides by. */
    public long wholeWork() {
        return Math.max(1L, Math.round(work));
    }
}
