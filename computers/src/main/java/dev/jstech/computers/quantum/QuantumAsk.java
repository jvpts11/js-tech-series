/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftRouting;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.engine.nextgre.NextgrePlanner;
import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a craft's planner asks of the network's quantum computers before it plans (computers/docs/design/quantum.md):
 * the choice among its recipes, and which server each of its raw materials is drawn from. Either is asked only when it
 * is big enough to be worth it and one of them is ready to take it. The planner waits for the answers, plans with
 * those that came, and plans by itself without those that did not.
 */
public final class QuantumAsk {

    private final MainframeBlockEntity mainframe;
    private final StorageKey key;
    private final String label;
    /* Set on the server's thread before the planning starts, as the answers are. */
    private volatile PlanSearch.Reach reach;
    private final Map<StorageKey, List<NextgrePlanner.Source>> sources;
    private final List<QuantumProblem> asked;
    private final String askedOf;
    private int waiting;
    /* Set on the server's thread before the planning starts, read by it on its own. */
    private volatile boolean planned;
    private volatile boolean routed;

    private QuantumAsk(final MainframeBlockEntity mainframe, final StorageKey key, final String label,
                       final PlanSearch.Reach reach, final Map<StorageKey, List<NextgrePlanner.Source>> sources,
                       final List<QuantumProblem> asked, final String askedOf) {
        this.mainframe = mainframe;
        this.key = key;
        this.label = label;
        this.reach = reach;
        this.sources = sources;
        this.asked = asked;
        this.askedOf = askedOf;
    }

    /**
     * What a craft of {@code key} would ask, on the server's thread; null when no quantum computer is ready on the
     * network, or nothing of it is worth asking or fits one.
     */
    public static @Nullable QuantumAsk of(final MainframeBlockEntity mainframe, final StorageKey key,
                                          final String label, final List<CraftingPattern> patterns,
                                          final List<ProcessingPattern> machines) {
        if (!(mainframe.getLevel() instanceof ServerLevel level) || mainframe.networkUuid() == null
                || QuantumNetwork.of(level).biggest(mainframe.networkUuid()) == null) {
            return null;
        }
        final PlanSearch.Reach reach = PlanSearch.reach(key, patterns, machines);
        final Map<StorageKey, List<NextgrePlanner.Source>> sources = new HashMap<>();
        int places = 0;
        for (final StorageKey thing : reach.things()) {
            final List<NextgrePlanner.Source> held = NextgreEngine.sourcesOf(level, mainframe, thing);
            if (held.size() > 1) {
                sources.put(thing, held);
                places += held.size();
            }
        }
        final List<QuantumProblem> asked = new ArrayList<>();
        String of = "";
        for (final QuantumProblem problem : List.of(
                new QuantumProblem(QuantumProblem.Kind.CRAFT_PLAN, reach.alternatives()),
                new QuantumProblem(QuantumProblem.Kind.ROUTES, places))) {
            final QuantumComputerBlockEntity taker = problem.worthIt()
                    ? QuantumNetwork.of(level).takerOf(mainframe.networkUuid(), problem) : null;
            if (taker != null) {
                asked.add(problem);
                of = of.isEmpty() ? taker.hostname() : of;
            }
        }
        return asked.isEmpty() ? null : new QuantumAsk(mainframe, key, label, reach, sources, asked, of);
    }

    /** The quantum computer it asks first, by the name it goes by. */
    public String askedOf() {
        return askedOf;
    }

    /**
     * Sends what it asks out as OPTIMIZE Operations and runs {@code plan} once each was answered or given up on, on
     * the server's thread; at once when the Mainframe takes none on. One no longer {@code wanted} is let go of.
     */
    public void thenPlan(final BooleanSupplier wanted, final Runnable plan) {
        waiting = asked.size();
        for (final QuantumProblem problem : asked) {
            final OptimizeOperation sent = mainframe.submitNeural((level, network) -> new OptimizeOperation(level,
                    network, problem, key, label, wanted, answered -> heard(problem, answered, plan)));
            if (sent == null) {
                heard(problem, false, plan);
            }
        }
    }

    /**
     * Has what was answered read over {@code patterns} and {@code machines}, the recipes as they stand once the answers
     * came: the wait is long enough for a cell that takes a tag to be settled to another thing. On the server's thread,
     * before the planning starts.
     */
    public void readOver(final List<CraftingPattern> patterns, final List<ProcessingPattern> machines) {
        reach = PlanSearch.reach(key, patterns, machines);
    }

    /** Whether the choice among its recipes was answered. */
    public boolean planned() {
        return planned;
    }

    /** Whether the servers to draw from were answered. */
    public boolean routed() {
        return routed;
    }

    /**
     * The best plan among every choice of recipe for {@code quantity}, by what it takes out of storage; null when it
     * was not answered, or none makes the whole of it.
     */
    public @Nullable CraftPlanner.Plan bestPlan(final long quantity, final Map<StorageKey, Long> stock) {
        return planned ? PlanSearch.best(key, quantity, reach, stock, PlanSearch::materials) : null;
    }

    /** What the craft may go through. */
    public PlanSearch.Reach reach() {
        return reach;
    }

    /** How {@code plan} draws its raw materials: from the servers that give each soonest, once that was answered. */
    public CraftRouting routing(final CraftPlanner.Plan plan) {
        return routed ? new CraftRouting(NextgrePlanner.fastestServers(plan, sources, Set.of()), Set.of(), 0)
                : CraftRouting.NONE;
    }

    /**
     * The plan of the core's own planner with its answers: the recipes and the servers they chose, and the planner's
     * own for what they did not; {@code own} is what it plans by itself.
     */
    public CraftPlanning.Routed answer(final CraftPlanning.Routed own, final long quantity,
                                       final Map<StorageKey, Long> stock) {
        final CraftPlanner.Plan best = bestPlan(quantity, stock);
        final CraftPlanning.Planned chosen = best != null ? new CraftPlanning.Planned(best, quantity) : own.planned();
        return chosen == null ? own : new CraftPlanning.Routed(chosen, routing(chosen.plan()));
    }

    private void heard(final QuantumProblem problem, final boolean answered, final Runnable plan) {
        if (problem.kind() == QuantumProblem.Kind.CRAFT_PLAN) {
            planned = answered;
        } else {
            routed = answered;
        }
        if (--waiting == 0) {
            plan.run();
        }
    }
}
