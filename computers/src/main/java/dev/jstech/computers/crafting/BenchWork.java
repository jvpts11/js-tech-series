/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;

/**
 * The bench work of one craft, shared among the computers it works on: each is on a step of its own, the next one's
 * after it, so the branches of the craft's tree are made at the same time; one whose step is done, or waits for what
 * another makes, helps with the others'. What a computer does in a tick and does not use up is kept for the next, up to
 * the dearest run left, so a computer slower than one run a tick makes one over as many ticks as it takes.
 */
final class BenchWork {

    private final Map<BlockPos, Double> saved = new HashMap<>();
    /* Which computers were at each step the last time it was worked at, for the craft's rows to say. */
    private final Map<Integer, List<String>> at = new HashMap<>();
    private final UUID operationId;
    /* The items the Mainframe hands the craft and it has not used yet. */
    private double items;

    BenchWork(final UUID operationId) {
        this.operationId = operationId;
    }

    /** The names of the computers that worked at step {@code step} the last time any did. */
    List<String> at(final int step) {
        return at.getOrDefault(step, List.of());
    }

    /**
     * One tick of it: {@code crew} at the {@code open} bench steps, at most {@code handed} items of ingredients used
     * beside what is left of the ticks before. Answers whether it went forward, saving up towards a run counting.
     */
    boolean tick(final List<CraftingComputerBlockEntity> crew, final List<Integer> open, final double handed,
                 final long now, final IBench bench) {
        at.clear();
        if (crew.isEmpty() || open.isEmpty()) {
            return false;
        }
        double dearest = 0.0;
        double widest = 0.0;
        for (final int step : open) {
            dearest = Math.max(dearest, bench.work(step));
            widest = Math.max(widest, bench.items(step));
        }
        items = Math.min(items + handed, Math.max(handed, widest));
        final boolean[] stuck = new boolean[open.size()];
        boolean progressed = false;
        for (int i = 0; i < crew.size(); i++) {
            final CraftingComputerBlockEntity computer = crew.get(i);
            final double earned = computer.workFor(operationId, now);
            if (earned <= 0.0) {
                continue;
            }
            final BlockPos pos = computer.getBlockPos();
            final double had = Math.min(saved.getOrDefault(pos, 0.0) + earned, Math.max(earned, dearest));
            double left = had;
            for (int j = 0; j < open.size(); j++) {
                final int turn = (i + j) % open.size();
                final int step = open.get(turn);
                final double cost = bench.work(step);
                final long most = Math.min(bench.left(step), Math.min((long) (left / cost),
                        (long) (items / bench.items(step))));
                if (stuck[turn] || bench.left(step) <= 0L) {
                    continue;
                }
                if (most <= 0L) {
                    // Saving up for a run of the first step it could work at: that is what it is on.
                    note(step, computer);
                    break;
                }
                final long made = bench.make(step, most);
                if (made <= 0L) {
                    stuck[turn] = true;
                    continue;
                }
                left -= made * cost;
                items -= made * (double) bench.items(step);
                progressed = true;
                note(step, computer);
            }
            saved.put(pos, left);
            if (left < had || had < dearest) {
                // A computer at the bench works at it all it can, which heats it and draws its power.
                computer.reportLoad(1.0);
                progressed = true;
            }
        }
        return progressed;
    }

    private void note(final int step, final CraftingComputerBlockEntity computer) {
        final List<String> names = at.computeIfAbsent(step, s -> new ArrayList<>());
        final String name = CraftCrew.nameOf(computer);
        if (!names.contains(name)) {
            names.add(name);
        }
    }

    /** The bench steps of the craft the work is for. */
    interface IBench {

        /** The work one run of {@code step} is. */
        long work(int step);

        /** The items one run of {@code step} handles. */
        long items(int step);

        /** How many runs of {@code step} are left to make. */
        long left(int step);

        /** Makes up to {@code runs} runs of {@code step} of what there is, answering how many it made. */
        long make(int step, long runs);
    }
}
