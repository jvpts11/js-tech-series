/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.CraftingWork;
import dev.jstech.computers.crafting.OrderSpeed;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * How a network with a supercomputer shares an order out among the networks it is federated with
 * (computers/docs/design/autocrafting.md): the branches of the order's tree that weigh the most, or a part of one, go
 * to the networks that craft for its orders and can make them of what they hold, as much to each as has them all done
 * at about the same time. Taken on the server's thread, with the far networks' recipes and stock as they stand, and
 * worked out off it.
 *
 * @param patterns this network's bench recipes, every cell settled
 * @param machines its machine recipes
 * @param stock    what it holds
 * @param speed    the work its Crafting Computers do a tick, all together
 * @param slots    how many branches its supercomputer has room to follow
 * @param sites    the networks that may take a branch, port 1's first
 */
public record BranchPlanner(List<CraftingPattern> patterns, List<ProcessingPattern> machines,
                            Map<StorageKey, Long> stock, double speed, int slots, List<Site> sites) {

    /* The most branches one order is shared out in, however many slots there are. */
    private static final int MOST_BRANCHES = 16;
    /* What a branch has to save to be worth sending: less than this many ticks, and it stays. */
    private static final double LEAST_GAIN = 100.0;
    /* What asking a network, its planning and the first items' way back take, about. */
    private static final double WAY_THERE = 40.0;

    /**
     * What {@code home} shares an order out on now; null when it has no supercomputer ready with slots to spare
     * beside its own computers', or no network crafts for its orders.
     */
    @Nullable
    public static BranchPlanner of(final MainframeBlockEntity home, final List<CraftingPattern> patterns,
                                   final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return null;
        }
        final OrderSpeed here = OrderSpeed.of(level, home);
        final int slots = (int) Math.min(MOST_BRANCHES, here.slots() - here.crew());
        if (slots <= 0 || here.crew() == 0) {
            return null;
        }
        final List<Site> sites = new ArrayList<>();
        for (final FederationPath path : WanFederation.of(level).inPortOrder(network, level.getGameTime())) {
            final MainframeBlockEntity far = path.allows(WanRight.CRAFT_FOR)
                    ? DataWires.mainframeOf(level, path.target()) : null;
            final double farSpeed = far == null || far.networkOperations().planner() == null ? 0.0
                    : OrderSpeed.of(level, far).work();
            if (farSpeed <= 0.0) {
                continue;
            }
            final Map<StorageKey, Long> there = Map.copyOf(far.networkIndex().snapshot());
            // Known by the network's own name, as every other row of an order names it, not by its gateway's.
            sites.add(new Site(path, FederatedSends.nameOf(level, path.target()),
                    List.copyOf(far.resolvedNetworkPatterns(there)),
                    List.copyOf(far.networkProcessingPatterns()), there, farSpeed,
                    Math.max(1L, path.speed()) / (double) Math.max(1, path.ticksPerItem())));
        }
        return sites.isEmpty() ? null : new BranchPlanner(List.copyOf(patterns), List.copyOf(machines),
                Map.copyOf(stock), here.work(), slots, List.copyOf(sites));
    }

    /**
     * {@code demand} of {@code key}, which {@code whole} makes here, shared out; null when it is done sooner, or as
     * soon, by this network alone.
     */
    @Nullable
    public Shared split(final StorageKey key, final long demand, final CraftPlanner.Plan whole) {
        final List<Load> loads = new ArrayList<>();
        for (final Site site : sites) {
            loads.add(new Load(site));
        }
        final Map<StorageKey, Long> brought = new HashMap<>();
        final Map<Load, Map<StorageKey, Long>> sent = new LinkedHashMap<>();
        CraftPlanner.Plan plan = whole;
        long own = demand;
        for (int round = 0; round < 2 * slots && branches(sent) < slots; round++) {
            final Choice choice = best(plan, key, own, loads);
            if (choice == null) {
                break;
            }
            choice.load.asked.add(choice.key);
            final long amount = choice.load.canMake(choice.key, choice.amount);
            if (amount <= 0L) {
                continue;
            }
            final boolean result = choice.key.equals(key);
            final Map<StorageKey, Long> reach = new HashMap<>(stock);
            brought.forEach((thing, much) -> reach.merge(thing, much, Long::sum));
            if (!result) {
                reach.merge(choice.key, amount, Long::sum);
            }
            final long left = result ? own - amount : own;
            final CraftPlanner.Plan rest = left <= 0L ? null
                    : CraftPlanner.plan(key, left, patterns, machines, reach);
            if (rest == null || !rest.feasible() || CraftingWork.of(rest) >= CraftingWork.of(plan)) {
                continue;
            }
            choice.load.take(choice.key, amount, choice.there * amount / choice.amount);
            if (!result) {
                brought.merge(choice.key, amount, Long::sum);
            }
            sent.computeIfAbsent(choice.load, load -> new LinkedHashMap<>()).merge(choice.key, amount, Long::sum);
            plan = rest;
            own = left;
        }
        if (sent.isEmpty()) {
            return null;
        }
        final List<FederatedSupply.Import> branches = new ArrayList<>();
        sent.forEach((load, things) -> things.forEach((thing, amount) -> branches.add(new FederatedSupply.Import(
                load.site.source(thing), thing, amount, true))));
        return new Shared(new CraftPlanning.Planned(plan, own), List.copyOf(branches));
    }

    /*
     * The branch that saves the most, and the network it goes to: of the plan's things made here, as much of one as
     * has it done there when the rest is done here.
     */
    @Nullable
    private Choice best(final CraftPlanner.Plan plan, final StorageKey key, final long own, final List<Load> loads) {
        final double time = CraftingWork.of(plan) / speed;
        final Map<StorageKey, Double> perPiece = CraftingWork.perPiece(plan);
        final Map<StorageKey, Long> made = new LinkedHashMap<>();
        final Map<StorageKey, Long> perRun = new HashMap<>();
        for (final CraftPlanner.Step step : plan.steps()) {
            made.merge(step.resultKey(), step.produced(), Long::sum);
            perRun.merge(step.resultKey(), step.perRun(), Math::max);
        }
        made.computeIfPresent(key, (thing, all) -> Math.min(all, own));
        Choice best = null;
        for (final Map.Entry<StorageKey, Long> entry : made.entrySet()) {
            final StorageKey thing = entry.getKey();
            final double work = perPiece.getOrDefault(thing, 0.0) * entry.getValue();
            for (final Load load : loads) {
                if (load.asked.contains(thing) || !load.site.makes(thing)) {
                    continue;
                }
                final double here = work / speed;
                final double there = work / load.site.speed() + entry.getValue() / load.site.line();
                final double part = Math.min(1.0, (time - load.busy - WAY_THERE) / (here + there));
                if (part <= 0.0 || part * here < LEAST_GAIN || best != null && part * here <= best.gain) {
                    continue;
                }
                final long run = Math.max(1L, perRun.get(thing));
                final long amount = Math.min(entry.getValue(), (long) Math.ceil(part * entry.getValue() / run) * run);
                best = new Choice(load, thing, amount, part * here, part * there);
            }
        }
        return best;
    }

    private static int branches(final Map<Load, Map<StorageKey, Long>> sent) {
        int branches = 0;
        for (final Map<StorageKey, Long> things : sent.values()) {
            branches += things.size();
        }
        return branches;
    }

    /**
     * A network that may take a branch.
     *
     * @param path     the way there
     * @param name     what it is called
     * @param patterns its bench recipes, every cell settled
     * @param machines its machine recipes
     * @param stock    what it holds
     * @param speed    the work its Crafting Computers do a tick for one order
     * @param line     the items the line to it carries a tick
     */
    public record Site(FederationPath path, String name, List<CraftingPattern> patterns,
                       List<ProcessingPattern> machines, Map<StorageKey, Long> stock, double speed, double line) {

        /* Whether any of its recipes makes {@code thing}. */
        private boolean makes(final StorageKey thing) {
            for (final CraftingPattern pattern : patterns) {
                if (thing.equals(StorageKey.of(pattern.result()))) {
                    return true;
                }
            }
            for (final ProcessingPattern machine : machines) {
                if (machine.primaryOutput() != null && thing.equals(machine.primaryOutput().key())) {
                    return true;
                }
            }
            return false;
        }

        private FederatedSupply.Source source(final StorageKey thing) {
            return new FederatedSupply.Source(path, name, Map.of(), Set.of(thing));
        }
    }

    /**
     * An order shared out: what this network makes of it, and what the others do.
     *
     * @param planned  the plan of what is left here, counting on the branches
     * @param branches the branches, each made on a federated network and brought over
     */
    public record Shared(CraftPlanning.Planned planned, List<FederatedSupply.Import> branches) {
    }

    /* What a network has been given so far, while an order is shared out. */
    private static final class Load {

        private final Set<StorageKey> asked = new HashSet<>();
        private final Map<StorageKey, Long> stock;
        private final Site site;
        private double busy;

        private Load(final Site site) {
            this.site = site;
            this.stock = new HashMap<>(site.stock());
        }

        /* How much of {@code amount} of {@code thing} it can make of what it holds and was not given out yet. */
        private long canMake(final StorageKey thing, final long amount) {
            final Map<StorageKey, Long> without = new HashMap<>(stock);
            // Asked to make it: what it holds of it already is its own, and no part of what it makes.
            without.remove(thing);
            return CraftPlanner.plan(thing, amount, site.patterns(), site.machines(), without).feasible() ? amount
                    : CraftPlanner.maxFeasible(thing, amount, site.patterns(), site.machines(), without);
        }

        private void take(final StorageKey thing, final long amount, final double ticks) {
            busy += ticks;
            final Map<StorageKey, Long> without = new HashMap<>(stock);
            without.remove(thing);
            CraftPlanner.plan(thing, amount, site.patterns(), site.machines(), without).rawConsumption()
                    .forEach((used, much) -> stock.merge(used, -much, Long::sum));
        }
    }

    private record Choice(Load load, StorageKey key, long amount, double gain, double there) {
    }
}
