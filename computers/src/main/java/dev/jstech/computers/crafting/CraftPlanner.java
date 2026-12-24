/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Sizes;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The recursive CRAFT planner: given the network's pattern set and its current stock, expands a request
 * ("512 pistons") bottom-up into ordered pattern executions.
 */
public final class CraftPlanner {

    /*
     * How many steps deep a plan goes before it calls the rest missing. The longest routes the series has are a chip's:
     * five machine steps from its silicon wafer, and its materials have steps of their own before that, the resist's,
     * the gases' and the metals'; a loop never gets this deep, as a step never asks again for what it is making.
     */
    private static final int MAX_DEPTH = 64;
    /*
     * How many recipes one plan works out before it stops weighing one way to make a thing against another. Where the
     * stock falls short every way of every thing below is tried, so the work multiplies at each level of the tree and a
     * short request on a network of many recipes would hold the server for seconds. Past this each thing is made the
     * first way there is: the plan is still a true one, only perhaps not the best.
     */
    private static final int MOST_WORKED = 20_000;
    /* The same for all the plans the search for the most that can be made goes through. */
    private static final int MOST_WORKED_IN_A_SEARCH = 3 * MOST_WORKED;

    private CraftPlanner() {
    }

    /**
     * One recipe executed {@code runs} times, inputs guaranteed by the steps before it: either a bench pattern
     * a Crafting Computer runs, or a machine pattern the network feeds through a Crafting Interface.
     *
     * <p>A machine step may be run for a thing its machine gives only by chance, its {@code target}: it is planned by
     * what the runs give on average, and its machine is fed again while what came out by chance falls short of
     * {@code targetDemand}, the most of it the step is asked for.
     */
    public record Step(@Nullable CraftingPattern pattern, @Nullable ProcessingPattern machine, long runs,
                       @Nullable StorageKey target, long targetDemand) {

        public static Step bench(final CraftingPattern pattern, final long runs) {
            return new Step(pattern, null, runs, null, 0L);
        }

        public static Step machine(final ProcessingPattern machine, final long runs) {
            return new Step(null, machine, runs, null, 0L);
        }

        /** A machine step run for {@code demand} of {@code target}, a thing its machine gives only by chance. */
        public static Step byChance(final ProcessingPattern machine, final long runs, final StorageKey target,
                                    final long demand) {
            return new Step(null, machine, runs, target, demand);
        }

        public boolean isMachine() {
            return machine != null;
        }

        /** Units of the result one run yields. */
        public long perRun() {
            if (machine != null) {
                final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
                return primary == null ? 1 : Math.max(1, primary.amount());
            }
            return Math.max(1, pattern.result().getCount());
        }

        public StorageKey resultKey() {
            if (target != null) {
                return target;
            }
            if (machine != null) {
                final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
                return primary == null ? null : primary.key();
            }
            return StorageKey.of(pattern.result());
        }

        /**
         * Whether a run of this step yields {@code key}: its result, or another output its machine always gives, as a
         * Packaging Line gives each class of a chip beside the plain ones.
         */
        public boolean makes(final StorageKey key) {
            return key != null && (key.equals(resultKey()) || machine != null && sureAmount(machine, key) > 0);
        }

        /** How much of its result a share of {@code shareRuns} of its runs is asked for. */
        public long demandFor(final long shareRuns) {
            return target == null ? Sizes.times(shareRuns, perRun())
                    : Sizes.ceilDiv(Sizes.times(targetDemand, shareRuns), Math.max(1L, runs));
        }

        /**
         * How many of a share's {@code shareRuns} count as done, the share having produced {@code produced} of its
         * result against the {@code demanded} it was asked for. A share run for a chance output counts whole once what
         * came out reaches what it was asked for, however many runs that took.
         */
        public long runsMade(final long shareRuns, final long produced, final long demanded) {
            if (target == null) {
                return Math.min(shareRuns, produced / perRun());
            }
            return produced >= demanded ? shareRuns : Sizes.times(produced, shareRuns) / Math.max(1L, demanded);
        }

        /** How much of its result {@code runsDone} of its runs made. */
        public long madeBy(final long runsDone) {
            if (target == null) {
                return Sizes.times(runsDone, perRun());
            }
            return runsDone >= runs ? targetDemand : Sizes.times(targetDemand, runsDone) / Math.max(1L, runs);
        }

        public String resultName() {
            return resultText().english();
        }

        /** What the step is called: its recipe's name, which tells apart steps that make the same thing. */
        public String name() {
            return machine != null ? machine.displayName() : pattern.displayName();
        }

        /** What the step makes, named in the language of whoever reads it. */
        public Text resultText() {
            final StorageKey key = resultKey();
            return key == null ? Text.literal("?") : GameText.of(key.displayName());
        }

        /** Work units one run costs a computer: the ingredients it handles. */
        public long unitsPerRun() {
            return machine != null ? Math.max(1, machine.inputs().size()) : Math.max(1, pattern.filledCells());
        }

        public long produced() {
            return madeBy(runs);
        }
    }

    /**
     * The bill of materials for a request. {@code missing} holds everything a plan falls short of, made things too;
     * {@code unmakeable} only what the stock lacks and nothing on the network makes, the raw shortage behind it.
     */
    public record Plan(List<Step> steps, Map<StorageKey, Long> rawConsumption,
                       Map<StorageKey, Long> missing, long produced, Map<StorageKey, Long> unmakeable) {

        public boolean feasible() {
            return missing.isEmpty();
        }
    }

    public static Plan plan(final StorageKey resultKey, final long quantity,
                            final List<CraftingPattern> patterns, final Map<StorageKey, Long> stock) {
        return plan(resultKey, quantity, patterns, List.of(), stock);
    }

    /**
     * Plans with bench patterns AND machine patterns: an ingredient no bench pattern makes may come out of a
     * machine, whose own inputs are planned the same way, so a request expands through both kinds of recipe.
     */
    public static Plan plan(final StorageKey resultKey, final long quantity,
                            final List<CraftingPattern> patterns, final List<ProcessingPattern> machines,
                            final Map<StorageKey, Long> stock) {
        return plan(resultKey, quantity, patterns, machines, stock, false);
    }

    /**
     * The same, with the choice between a bench and a machine turned around when {@code machineFirst}: a thing that
     * both a machine and a bench make is made on the machine. An engine weighing both plans asks for each.
     */
    public static Plan plan(final StorageKey resultKey, final long quantity,
                            final List<CraftingPattern> patterns, final List<ProcessingPattern> machines,
                            final Map<StorageKey, Long> stock, final boolean machineFirst) {
        return plan(resultKey, quantity, Recipes.of(patterns, machines), stock, machineFirst,
                new Effort(MOST_WORKED));
    }

    private static Plan plan(final StorageKey resultKey, final long quantity, final Recipes recipes,
                             final Map<StorageKey, Long> stock, final boolean machineFirst, final Effort effort) {
        final State state = new State(recipes, stock, machineFirst, effort);
        final long covered = state.produce(resultKey, quantity, 0, new HashSet<>(), true);
        return new Plan(mergeMachineSteps(state.steps, recipes), Map.copyOf(state.rawConsumption),
                Map.copyOf(state.missing), covered, Map.copyOf(state.unmakeable));
    }

    /**
     * Folds later machine steps of the same pattern into the first one, so a machine is fed once for all the
     * runs a request needs instead of once per ingredient that needs it. A later step only moves up when every
     * input of that machine is raw stock or is made by a step that already precedes the first occurrence, so
     * the dependency order still holds; making more of an intermediate earlier never harms a later consumer.
     *
     * <p>Only steps run for the same thing fold: one run for what its machine gives by chance is fed again until that
     * comes out, which one run for the machine's sure output never is, so the two stay steps of their own.
     */
    private static List<Step> mergeMachineSteps(final List<Step> steps, final Recipes recipes) {
        final List<Step> merged = new ArrayList<>();
        for (final Step step : steps) {
            boolean folded = false;
            if (step.isMachine()) {
                for (int i = 0; i < merged.size(); i++) {
                    final Step earlier = merged.get(i);
                    if (earlier.isMachine() && earlier.machine().sameRecipe(step.machine())
                            && Objects.equals(earlier.target(), step.target())
                            && inputsAvailableBefore(step.machine(), merged, i, recipes)) {
                        merged.set(i, new Step(null, earlier.machine(), earlier.runs() + step.runs(),
                                earlier.target(), earlier.targetDemand() + step.targetDemand()));
                        folded = true;
                        break;
                    }
                }
            }
            if (!folded) {
                merged.add(step);
            }
        }
        return List.copyOf(merged);
    }

    /** Whether every input of {@code machine} is raw stock or produced by a step before index {@code at}. */
    private static boolean inputsAvailableBefore(final ProcessingPattern machine, final List<Step> steps, final int at,
                                                 final Recipes recipes) {
        for (final ProcessingPattern.ProcessingInput in : machine.inputs()) {
            boolean madeAnywhere = false;
            boolean madeEarlier = false;
            for (int i = 0; i < steps.size(); i++) {
                if (steps.get(i).makes(in.key()) || recipes.left(steps.get(i).pattern()).containsKey(in.key())) {
                    madeAnywhere = true;
                    madeEarlier |= i < at;
                }
            }
            // An input no step makes is raw stock (locked from the start); an intermediate must already exist.
            if (madeAnywhere && !madeEarlier) {
                return false;
            }
        }
        return true;
    }

    /* How much of {@code key} each run of {@code machine} surely gives; none when it gives none or only by chance. */
    private static long sureAmount(final ProcessingPattern machine, final StorageKey key) {
        for (final ProcessingPattern.ProcessingOutput out : machine.outputs()) {
            if (!out.probabilistic() && out.key().equals(key)) {
                return out.amount();
            }
        }
        return 0L;
    }

    /* The output by which {@code machine} gives {@code key} only by chance, or null when it gives it otherwise. */
    @Nullable
    private static ProcessingPattern.ProcessingOutput chanceOutput(final ProcessingPattern machine,
                                                                   final StorageKey key) {
        for (final ProcessingPattern.ProcessingOutput out : machine.outputs()) {
            if (out.probabilistic() && out.key().equals(key)) {
                return out;
            }
        }
        return null;
    }

    /* The runs that give {@code wanted} of {@code chance}'s thing on average: 89 at one in four take 356. */
    static long chanceRuns(final ProcessingPattern.ProcessingOutput chance, final long wanted) {
        return Sizes.ceilDiv(Sizes.times(wanted, 100L),
                Math.max(1L, Sizes.times(chance.amount(), chance.chancePercent())));
    }

    /* What {@code runs} give of {@code chance}'s thing on average, whole. */
    static long expected(final ProcessingPattern.ProcessingOutput chance, final long runs) {
        return Sizes.times(Sizes.times(runs, chance.amount()), chance.chancePercent()) / 100L;
    }

    public static long maxFeasible(final StorageKey resultKey, final long quantity,
                                   final List<CraftingPattern> patterns, final Map<StorageKey, Long> stock) {
        return maxFeasible(resultKey, quantity, patterns, List.of(), stock);
    }

    public static long maxFeasible(final StorageKey resultKey, final long quantity,
                                   final List<CraftingPattern> patterns, final List<ProcessingPattern> machines,
                                   final Map<StorageKey, Long> stock) {
        return maxFeasible(resultKey, quantity, patterns, machines, stock, false);
    }

    /** The most of {@code resultKey} the plan made with the bench and machine order of {@code machineFirst} reaches. */
    public static long maxFeasible(final StorageKey resultKey, final long quantity,
                                   final List<CraftingPattern> patterns, final List<ProcessingPattern> machines,
                                   final Map<StorageKey, Long> stock, final boolean machineFirst) {
        long low = 0;
        /*
         * Cap the search ceiling so the midpoint arithmetic below cannot overflow when quantity is near
         * Long.MAX_VALUE (e.g. an IQL CRAFT with no count cap); a craft beyond this bound is unrealistic.
         */
        long high = Math.min(quantity, 2_000_000_000L);
        // Indexed once: every probe below plans the same recipes again.
        final Recipes recipes = Recipes.of(patterns, machines);
        final Effort search = new Effort(MOST_WORKED_IN_A_SEARCH);
        while (low < high) {
            final long mid = low + (high - low + 1) / 2;
            // Each as far as a plan asked for on its own goes, so what is found feasible is planned the same again.
            final Effort effort = new Effort(Math.min(MOST_WORKED, search.left));
            final boolean feasible = plan(resultKey, mid, recipes, stock, machineFirst, effort).feasible();
            search.left -= Math.min(MOST_WORKED, search.left) - effort.left;
            if (feasible) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return low;
    }

    /**
     * The recipes of a planning call by what they make, each list in the order it was given, so a lookup costs one hash
     * instead of a pass over every pattern.
     */
    private record Recipes(Map<StorageKey, List<CraftingPattern>> benches,
                           Map<StorageKey, List<ProcessingPattern>> machines,
                           Map<CraftingPattern, Map<StorageKey, Long>> leaves) {

        static Recipes of(final List<CraftingPattern> patterns, final List<ProcessingPattern> machines) {
            final Map<StorageKey, List<CraftingPattern>> benches = new HashMap<>();
            for (final CraftingPattern pattern : patterns) {
                final List<CraftingPattern> ways = benches.computeIfAbsent(StorageKey.of(pattern.result()),
                        key -> new ArrayList<>());
                if (!ways.contains(pattern)) {
                    ways.add(pattern);
                }
            }
            final Map<StorageKey, List<ProcessingPattern>> byOutput = new HashMap<>();
            for (final ProcessingPattern machine : machines) {
                final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
                if (primary != null && !machine.inputs().isEmpty()) {
                    addWay(byOutput, primary.key(), machine);
                }
            }
            // A machine is also a way to each other thing it always gives, after those that make it first.
            for (final ProcessingPattern machine : machines) {
                if (!machine.inputs().isEmpty()) {
                    for (final ProcessingPattern.ProcessingOutput out : machine.outputs()) {
                        if (!out.probabilistic()) {
                            addWay(byOutput, out.key(), machine);
                        }
                    }
                }
            }
            /*
             * And, last of all, a way to what it gives only by chance, planned by what its runs give on average: the
             * gallium a crusher of aluminium ore gives one run in four. Its machine is fed again while the chance
             * falls short, so the craft gets what it asked for.
             */
            for (final ProcessingPattern machine : machines) {
                if (!machine.inputs().isEmpty()) {
                    for (final ProcessingPattern.ProcessingOutput out : machine.outputs()) {
                        if (out.probabilistic()) {
                            addWay(byOutput, out.key(), machine);
                        }
                    }
                }
            }
            // By the pattern itself: the plan holds the very ones it was given, and comparing two walks both grids.
            return new Recipes(benches, byOutput, new IdentityHashMap<>());
        }

        /*
         * What a run of {@code pattern} leaves in the grid beside its result; nothing for none, a machine's step.
         * Asked only of the patterns a plan comes to: a catalog plans every one of its things over all of them.
         */
        Map<StorageKey, Long> left(@Nullable final CraftingPattern pattern) {
            return pattern == null ? Map.of() : leaves.computeIfAbsent(pattern, BenchRecipes::leaves);
        }

        private static void addWay(final Map<StorageKey, List<ProcessingPattern>> byOutput, final StorageKey key,
                                   final ProcessingPattern machine) {
            final List<ProcessingPattern> ways = byOutput.computeIfAbsent(key, made -> new ArrayList<>());
            if (!ways.contains(machine)) {
                ways.add(machine);
            }
        }

        /* The ways to make {@code key}: its bench patterns, then its machine ones, or the machines first. */
        List<Way> ways(final StorageKey key, final boolean machineFirst) {
            final List<Way> benchWays = new ArrayList<>();
            for (final CraftingPattern pattern : benches.getOrDefault(key, List.of())) {
                benchWays.add(new Way(pattern, null));
            }
            final List<Way> machineWays = new ArrayList<>();
            for (final ProcessingPattern machine : machines.getOrDefault(key, List.of())) {
                machineWays.add(new Way(null, machine));
            }
            final List<Way> out = new ArrayList<>(machineFirst ? machineWays : benchWays);
            out.addAll(machineFirst ? benchWays : machineWays);
            return out;
        }
    }

    /* How many more recipes may be worked out before alternatives are no longer weighed. */
    private static final class Effort {
        private int left;

        private Effort(final int left) {
            this.left = left;
        }
    }

    /* One way to make a thing: a bench pattern or a machine pattern. */
    private record Way(@Nullable CraftingPattern pattern, @Nullable ProcessingPattern machine) {
    }

    /**
     * Mutable planning pass: virtual stock + intermediates, consumed as the tree expands.
     */
    private static final class State {
        private final Recipes recipes;
        private final Map<StorageKey, Long> remainingStock;
        private final Map<StorageKey, Long> intermediates = new HashMap<>();
        private final List<Step> steps = new ArrayList<>();
        private final Map<StorageKey, Long> rawConsumption = new LinkedHashMap<>();
        private final Map<StorageKey, Long> missing = new LinkedHashMap<>();
        private final Map<StorageKey, Long> unmakeable = new LinkedHashMap<>();
        /* The runs what was taken of each kept input still lasts, which later steps use before taking more. */
        private final Map<ProcessingPattern.ProcessingInput, Long> lasting = new HashMap<>();
        /* How to take back each change made so far, the last first: a way tried and found short is taken back. */
        private final Deque<Runnable> undo = new ArrayDeque<>();
        private final boolean machineFirst;
        private final Effort effort;

        private State(final Recipes recipes, final Map<StorageKey, Long> stock, final boolean machineFirst,
                      final Effort effort) {
            this.recipes = recipes;
            this.remainingStock = new HashMap<>(stock);
            this.machineFirst = machineFirst;
            this.effort = effort;
        }

        private long produce(final StorageKey key, final long quantity, final int depth,
                             final Set<StorageKey> chain, final boolean isRoot) {
            long deficit = quantity;

            if (!isRoot) {
                deficit -= takeFrom(intermediates, key, deficit);
                final long fromStock = takeFrom(remainingStock, key, deficit);
                if (fromStock > 0) {
                    add(rawConsumption, key, fromStock);
                    deficit -= fromStock;
                }
            }
            if (deficit <= 0) {
                return quantity;
            }
            final boolean looped = depth >= MAX_DEPTH || chain.contains(key);
            final List<Way> ways = looped ? List.of() : recipes.ways(key, machineFirst);
            if (ways.isEmpty()) {
                add(missing, key, deficit);
                if (!looped) {
                    add(unmakeable, key, deficit);
                }
                return quantity - deficit;
            }
            return quantity - deficit + bestOf(ways, key, deficit, depth, chain);
        }

        /*
         * Makes {@code deficit} of {@code key} the first of {@code ways} that covers all of it, or, where none does,
         * the one that covers most. Each way is tried on the plan as it stands and taken back before the next is tried,
         * so a way that loops back on itself (zinc ingots from zinc dust made of zinc ingots) gives way to one from
         * stock.
         */
        private long bestOf(final List<Way> ways, final StorageKey key, final long deficit, final int depth,
                            final Set<StorageKey> chain) {
            if (ways.size() == 1 || effort.left <= 0) {
                return make(ways.getFirst(), key, deficit, depth, chain);
            }
            final int before = undo.size();
            Way best = ways.getFirst();
            long bestMade = -1;
            for (final Way way : ways) {
                final long made = make(way, key, deficit, depth, chain);
                // The last way, when none before it made as much, stands as it is rather than be worked out twice.
                if (made >= deficit || made > bestMade && way == ways.getLast()) {
                    return made;
                }
                if (made > bestMade) {
                    bestMade = made;
                    best = way;
                }
                while (undo.size() > before) {
                    undo.pop().run();
                }
            }
            return make(best, key, deficit, depth, chain);
        }

        /* Makes as much of {@code deficit} of {@code key} as {@code way} can, and says how much that is. */
        private long make(final Way way, final StorageKey key, final long deficit, final int depth,
                          final Set<StorageKey> chain) {
            effort.left--;
            final CraftingPattern pattern = way.pattern();
            final ProcessingPattern machine = way.machine();
            // A machine chosen for a thing it gives only by chance runs as often as that thing needs on average.
            final ProcessingPattern.ProcessingOutput chance = pattern == null && sureAmount(machine, key) == 0
                    ? chanceOutput(machine, key) : null;
            // A machine chosen for a thing it gives beside its result runs as often as that thing needs.
            final long perRun = pattern != null ? Math.max(1, pattern.result().getCount())
                    : Math.max(1, sureAmount(machine, key));
            final long runs = chance != null ? chanceRuns(chance, deficit) : Sizes.ceilDiv(deficit, perRun);

            // Secure every ingredient before this step executes (dependency order).
            chain.add(key);
            long feasibleRuns = runs;
            final Map<StorageKey, Long> left = recipes.left(pattern);
            final Map<StorageKey, Long> used = pattern == null ? Map.of() : pattern.ingredientTotals();
            if (pattern != null) {
                for (final Map.Entry<StorageKey, Long> ingredient : used.entrySet()) {
                    final GridUse use = new GridUse(ingredient.getValue(),
                            left.getOrDefault(ingredient.getKey(), 0L));
                    final long need = use.need(runs);
                    final long got = produce(ingredient.getKey(), need, depth + 1, chain, false);
                    if (got < need) {
                        // Short on this ingredient: only the runs it fully covers can execute.
                        feasibleRuns = Math.min(feasibleRuns, use.covers(got, runs));
                    }
                }
            } else {
                for (final StorageKey ingredient : machine.inputKeys()) {
                    final ProcessingPattern.ProcessingInput kept = machine.keptInput(ingredient);
                    if (kept != null) {
                        feasibleRuns = Math.min(feasibleRuns, keep(kept, runs, depth, chain));
                        continue;
                    }
                    final long need = machine.need(ingredient, runs);
                    final long got = produce(ingredient, need, depth + 1, chain, false);
                    if (got < need) {
                        feasibleRuns = Math.min(feasibleRuns, machine.runsCovered(ingredient, got, runs));
                    }
                }
            }
            chain.remove(key);

            // What the runs give: surely, or on average for a thing they give by chance.
            final long produced = chance != null ? expected(chance, feasibleRuns) : feasibleRuns * perRun;
            if (feasibleRuns < runs) {
                /*
                 * The uncovered remainder of the request is missing; surplus ingredients secured
                 * above stay in the virtual pools (the real operation only locks what it uses).
                 */
                add(missing, key, Math.max(0L, deficit - produced));
            }
            if (feasibleRuns <= 0) {
                return 0L;
            }
            steps.add(pattern != null ? Step.bench(pattern, feasibleRuns) : chance != null
                    ? Step.byChance(machine, feasibleRuns, key, Math.min(deficit, produced))
                    : Step.machine(machine, feasibleRuns));
            undo.push(steps::removeLast);
            // What a chance gives beyond the average is no surplus to count on; its machine stops once it has enough.
            final long surplus = chance != null ? 0L : produced - Math.min(deficit, produced);
            if (surplus > 0) {
                add(intermediates, key, surplus); // rounding overflow, never wasted
            }
            // What the runs leave in the grid, the empty buckets or the tool, is there for the steps after.
            for (final Map.Entry<StorageKey, Long> after : left.entrySet()) {
                add(intermediates, after.getKey(),
                        new GridUse(used.getOrDefault(after.getKey(), 0L), after.getValue()).after(feasibleRuns));
            }
            if (machine != null) {
                // What else the runs always give is there for the steps after: a wafer packaged for one class of
                // its chip gives the plain ones and every other class too.
                for (final ProcessingPattern.ProcessingOutput out : machine.outputs()) {
                    if (!out.probabilistic() && !out.key().equals(key)) {
                        add(intermediates, out.key(), Sizes.times(out.amount(), feasibleRuns));
                    }
                }
            }
            return Math.min(deficit, produced);
        }

        /*
         * How many of {@code runs} an input kept in the machine covers. What earlier steps took of it still lasts the
         * runs they did not use, as the machine keeps it between jobs: a station's mask, lent to every wafer it
         * exposes, is taken once, not once a wafer.
         */
        private long keep(final ProcessingPattern.ProcessingInput kept, final long runs, final int depth,
                          final Set<StorageKey> chain) {
            final long credit = lasting.getOrDefault(kept, 0L);
            final long fromCredit = Math.min(credit, runs);
            final long left = runs - fromCredit;
            final long need = kept.need(left);
            final long got = need > 0 ? produce(kept.key(), need, depth + 1, chain, false) : 0L;
            final long gotRuns = Sizes.times(got / kept.amount(), kept.lasts());
            final long covered = Math.min(left, gotRuns);
            set(lasting, kept, credit - fromCredit + gotRuns - covered);
            return fromCredit + covered;
        }

        private long takeFrom(final Map<StorageKey, Long> pool, final StorageKey key, final long want) {
            if (want <= 0) {
                return 0;
            }
            final long have = pool.getOrDefault(key, 0L);
            final long taken = Math.min(have, want);
            if (taken > 0) {
                set(pool, key, have - taken);
            }
            return taken;
        }

        private <K> void add(final Map<K, Long> map, final K key, final long amount) {
            set(map, key, map.getOrDefault(key, 0L) + amount);
        }

        /* Sets {@code key} in {@code map}, keeping how to put it back as it was. */
        private <K> void set(final Map<K, Long> map, final K key, final long value) {
            final Long was = map.put(key, value);
            undo.push(() -> {
                if (was == null) {
                    map.remove(key);
                } else {
                    map.put(key, was);
                }
            });
        }
    }
}
