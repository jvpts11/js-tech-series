/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleFunction;
import org.jetbrains.annotations.Nullable;

/**
 * The search a quantum computer answers for a craft (computers/docs/design/quantum.md): every thing the craft may go
 * through that more than one recipe makes, and, of the recipes they could be made by, the ones that together make the
 * best plan. A planner by itself takes the first recipe of each; this weighs them against one another.
 *
 * <p>Few enough combinations are all weighed; past that it settles from the network's own choice, changing a recipe at
 * a time for as long as that makes a better plan. It reads only what it is given, so it runs on a virtual thread as the
 * planners do, and what it answers is never worse than the plan it started from.
 */
public final class PlanSearch {

    /** The most plans it makes for one search. */
    public static final int MOST_PLANS = 512;
    /* The most things a craft is followed through, so a loop of recipes the size of a modpack still ends. */
    private static final int MOST_THINGS = 4_096;
    private static final int NONE = -1;

    private PlanSearch() {
    }

    /**
     * What a craft may go through: the recipes it can reach and no others, and the things more than one of them makes.
     *
     * @param patterns the bench recipes, in the network's order
     * @param machines the machine recipes, in the network's order
     * @param things   everything it may take or make
     * @param choices  the things with more than one recipe, each with how many
     */
    public record Reach(List<CraftingPattern> patterns, List<ProcessingPattern> machines, Set<StorageKey> things,
                        Map<StorageKey, Integer> choices) {

        /** How many recipes there are to choose from, over every thing with more than one. */
        public int alternatives() {
            int count = 0;
            for (final int makers : choices.values()) {
                count += makers;
            }
            return count;
        }
    }

    /** What a craft of {@code key} may go through, of all {@code patterns} and {@code machines} of its network. */
    public static Reach reach(final StorageKey key, final List<CraftingPattern> patterns,
                              final List<ProcessingPattern> machines) {
        final Map<StorageKey, List<CraftingPattern>> benches = new HashMap<>();
        for (final CraftingPattern pattern : patterns) {
            benches.computeIfAbsent(StorageKey.of(pattern.result()), made -> new ArrayList<>()).add(pattern);
        }
        final Map<StorageKey, List<ProcessingPattern>> makers = new HashMap<>();
        for (final ProcessingPattern machine : machines) {
            for (final ProcessingPattern.ProcessingOutput output : machine.outputs()) {
                makers.computeIfAbsent(output.key(), made -> new ArrayList<>()).add(machine);
            }
        }
        final Set<StorageKey> things = new LinkedHashSet<>();
        final Set<CraftingPattern> reachedBenches = new LinkedHashSet<>();
        final Set<ProcessingPattern> reachedMachines = new LinkedHashSet<>();
        final Map<StorageKey, Integer> choices = new HashMap<>();
        final Deque<StorageKey> open = new ArrayDeque<>();
        open.add(key);
        things.add(key);
        while (!open.isEmpty() && things.size() < MOST_THINGS) {
            final StorageKey made = open.poll();
            int ways = 0;
            for (final CraftingPattern pattern : benches.getOrDefault(made, List.of())) {
                ways++;
                reachedBenches.add(pattern);
                follow(pattern.ingredientTotals().keySet(), things, open);
            }
            for (final ProcessingPattern machine : makers.getOrDefault(made, List.of())) {
                ways += makes(machine, made) ? 1 : 0;
                reachedMachines.add(machine);
                follow(machine.ingredientTotals().keySet(), things, open);
            }
            if (ways > 1) {
                choices.put(made, ways);
            }
        }
        final List<CraftingPattern> keptBenches = new ArrayList<>(patterns);
        keptBenches.retainAll(reachedBenches);
        final List<ProcessingPattern> keptMachines = new ArrayList<>(machines);
        keptMachines.retainAll(reachedMachines);
        return new Reach(keptBenches, keptMachines, things, choices);
    }

    /**
     * The best plan for {@code quantity} of {@code key} by {@code cost}, the lowest being best, over every choice of
     * recipe in {@code reach}; null when no choice makes the whole of it.
     */
    public static @Nullable CraftPlanner.Plan best(final StorageKey key, final long quantity, final Reach reach,
                                                   final Map<StorageKey, Long> stock,
                                                   final ToDoubleFunction<CraftPlanner.Plan> cost) {
        return new Search(key, quantity, reach, stock, cost).run();
    }

    /** What a plan takes out of storage, as a cost: its raw materials by their weight, then the runs it needs. */
    public static double materials(final CraftPlanner.Plan plan) {
        double weight = 0.0;
        for (final Map.Entry<StorageKey, Long> raw : plan.rawConsumption().entrySet()) {
            weight += raw.getKey().weight(raw.getValue());
        }
        double runs = 0.0;
        for (final CraftPlanner.Step step : plan.steps()) {
            runs += step.runs();
        }
        return weight + runs / (runs + 1.0);
    }

    /* Whether {@code machine} is run for {@code thing}, rather than giving it beside what it is run for. */
    private static boolean makes(final ProcessingPattern machine, final StorageKey thing) {
        final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
        return primary != null && thing.equals(primary.key());
    }

    private static void follow(final Set<StorageKey> ingredients, final Set<StorageKey> things,
                               final Deque<StorageKey> open) {
        for (final StorageKey ingredient : ingredients) {
            if (things.add(ingredient)) {
                open.add(ingredient);
            }
        }
    }

    /** One search: the recipes chosen now, and the best plan any choice made. */
    private static final class Search {

        private final StorageKey key;
        private final long quantity;
        private final Reach reach;
        private final Map<StorageKey, Long> stock;
        private final ToDoubleFunction<CraftPlanner.Plan> cost;
        /* For each recipe, which choice it is one of and which one of it; none for a recipe alone in what it makes. */
        private final int[] benchChoice;
        private final int[] benchWay;
        private final int[] machineChoice;
        private final int[] machineWay;
        /* How many ways each choice has, and the way it is made now. */
        private final int[] ways;
        private final int[] chosen;
        private int plans;
        @Nullable
        private CraftPlanner.Plan best;
        private double bestCost = Double.MAX_VALUE;

        Search(final StorageKey key, final long quantity, final Reach reach, final Map<StorageKey, Long> stock,
               final ToDoubleFunction<CraftPlanner.Plan> cost) {
            this.key = key;
            this.quantity = quantity;
            this.reach = reach;
            this.stock = stock;
            this.cost = cost;
            final Map<StorageKey, Integer> places = new HashMap<>();
            for (final StorageKey thing : reach.choices().keySet()) {
                places.put(thing, places.size());
            }
            this.ways = new int[places.size()];
            this.chosen = new int[places.size()];
            this.benchChoice = new int[reach.patterns().size()];
            this.benchWay = new int[reach.patterns().size()];
            for (int n = 0; n < benchChoice.length; n++) {
                benchChoice[n] = places.getOrDefault(StorageKey.of(reach.patterns().get(n).result()), NONE);
                benchWay[n] = benchChoice[n] == NONE ? NONE : ways[benchChoice[n]]++;
            }
            this.machineChoice = new int[reach.machines().size()];
            this.machineWay = new int[reach.machines().size()];
            for (int n = 0; n < machineChoice.length; n++) {
                final ProcessingPattern.ProcessingOutput primary = reach.machines().get(n).primaryOutput();
                machineChoice[n] = primary == null ? NONE : places.getOrDefault(primary.key(), NONE);
                machineWay[n] = machineChoice[n] == NONE ? NONE : ways[machineChoice[n]]++;
            }
        }

        @Nullable
        CraftPlanner.Plan run() {
            // The network's own plan first, which may make a thing two ways at once where one alone falls short.
            weigh(CraftPlanner.plan(key, quantity, reach.patterns(), reach.machines(), stock));
            if (everyCombination() <= MOST_PLANS) {
                all(0);
            } else {
                settle();
            }
            return best;
        }

        private long everyCombination() {
            long product = 1L;
            for (final int way : ways) {
                product = Math.min(Integer.MAX_VALUE, product * Math.max(1, way));
            }
            return product;
        }

        private void all(final int from) {
            if (from == ways.length) {
                weighChosen();
                return;
            }
            for (int way = 0; way < Math.max(1, ways[from]); way++) {
                chosen[from] = way;
                all(from + 1);
            }
        }

        /* A recipe at a time, round and round, while any change makes a better plan than the best so far. */
        private void settle() {
            weighChosen();
            boolean better = true;
            while (better && plans < MOST_PLANS) {
                better = false;
                for (int choice = 0; choice < ways.length && plans < MOST_PLANS; choice++) {
                    final int was = chosen[choice];
                    int kept = was;
                    for (int way = 0; way < ways[choice] && plans < MOST_PLANS; way++) {
                        chosen[choice] = way;
                        if (way != was && weighChosen()) {
                            kept = way;
                            better = true;
                        }
                    }
                    chosen[choice] = kept;
                }
            }
        }

        private boolean weighChosen() {
            final List<CraftingPattern> patterns = new ArrayList<>();
            for (int n = 0; n < benchChoice.length; n++) {
                if (benchChoice[n] == NONE || chosen[benchChoice[n]] == benchWay[n]) {
                    patterns.add(reach.patterns().get(n));
                }
            }
            final List<ProcessingPattern> machines = new ArrayList<>();
            for (int n = 0; n < machineChoice.length; n++) {
                if (machineChoice[n] == NONE || chosen[machineChoice[n]] == machineWay[n]) {
                    machines.add(reach.machines().get(n));
                }
            }
            return weigh(CraftPlanner.plan(key, quantity, patterns, machines, stock));
        }

        private boolean weigh(final CraftPlanner.Plan plan) {
            plans++;
            if (plan.steps().isEmpty() || !plan.feasible()) {
                return false;
            }
            final double now = cost.applyAsDouble(plan);
            if (now >= bestCost) {
                return false;
            }
            best = plan;
            bestCost = now;
            return true;
        }
    }
}
