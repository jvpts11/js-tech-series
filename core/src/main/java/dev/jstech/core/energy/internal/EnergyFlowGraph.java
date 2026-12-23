/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.energy.internal;

import dev.jstech.core.energy.EnergyDistributionResult;
import dev.jstech.core.energy.EnergyLoss;
import dev.jstech.core.energy.EnergyNodeRole;
import dev.jstech.core.energy.IEnergyCable;
import dev.jstech.core.energy.IEnergyNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;

/**
 * One energy network's shape, taken once, and the energy it moves in a tick. The way from each supplier to each
 * receiver is the one that loses least, and of those the one through fewest cables; it is worked out the first time
 * the supplier gives and kept while the shape lasts, so a tick only shares the energy out.
 *
 * <p>A tick gives in three rounds: generators feed consumers; what generators have left fills storage; storage feeds
 * what consumers still want. In each round every supplier, in the order of its position, shares what it has among the
 * receivers it reaches in proportion to what they want, never more than the cables on the way still carry, and a
 * limited cable several ways run through shared evenly among them.
 */
public final class EnergyFlowGraph {

    private final Map<Long, IEnergyNode> nodes;
    private final Map<Long, IEnergyCable> cables;
    private final Map<Long, List<Long>> adjacency;
    private final Map<Long, Map<Long, Route>> routes = new HashMap<>();
    /*
     * The cables by a number each, given once with the shape: a tick walks every cable of every way more than once, and
     * a number finds what a cable still carries in an array where its position would look it up in a map.
     */
    private final long[] cableAt;
    private final IEnergyCable[] cableOf;
    private final Map<Long, Integer> numbers;

    private static final Comparator<long[]> NEAREST =
            Comparator.<long[]>comparingLong(step -> step[0]).thenComparingLong(step -> step[1])
                    .thenComparingLong(step -> step[2]);

    public EnergyFlowGraph(
            final Map<Long, IEnergyNode> nodes,
            final Map<Long, IEnergyCable> cables,
            final Map<Long, List<Long>> adjacency) {
        // Walked in the order of their positions, looked up by a hash: a tick looks nodes up far more than it walks.
        this.nodes = new LinkedHashMap<>(new TreeMap<>(nodes));
        this.cables = Map.copyOf(cables);
        final Map<Long, List<Long>> copied = new HashMap<>();
        adjacency.forEach((pos, next) -> copied.put(pos, List.copyOf(next)));
        this.adjacency = copied;
        this.cableAt = new long[this.cables.size()];
        this.cableOf = new IEnergyCable[this.cables.size()];
        this.numbers = new HashMap<>();
        for (final Map.Entry<Long, IEnergyCable> cable : this.cables.entrySet()) {
            final int number = this.numbers.size();
            this.cableAt[number] = cable.getKey();
            this.cableOf[number] = cable.getValue();
            this.numbers.put(cable.getKey(), number);
        }
    }

    /**
     * Raw result of one distribution: used internally by {@link EnergyNetwork} to build the
     * {@link EnergyDistributionResult} exposed to the caller.
     */
    public record FlowResult(
            long totalSupply,
            long totalDemand,
            long totalDelivered,
            Map<Long, Long> consumerDelivered,
            Map<Long, Long> cableUsage,
            long totalLost,
            Map<Long, Long> supplierSent,
            Map<Long, Map<Long, Long>> watchedFlows,
            long consumersUnmet) {
    }

    /**
     * The way from a supplier to a receiver.
     *
     * @param cables  the numbers of its cables, in order
     * @param loss    what it loses
     * @param limited whether any of its cables limits it
     */
    private record Route(int[] cables, int loss, boolean limited) {
    }

    public FlowResult distribute() {
        return distribute(Set.of());
    }

    /**
     * Shares the tick's energy out, and for each cable in {@code watched} keeps what crossed it toward each of its
     * neighbours: only for those, so a grid nobody watches pays nothing for it.
     */
    public FlowResult distribute(final Set<Long> watched) {
        final Map<Long, Long> supplyLeft = new LinkedHashMap<>();
        final Map<Long, Long> demandLeft = new LinkedHashMap<>();
        // What the consumers alone asked for: a store's room to fill is no demand going unmet.
        final Map<Long, Long> consumersAsked = new LinkedHashMap<>();
        long totalSupply = 0L;
        long totalDemand = 0L;
        for (final Map.Entry<Long, IEnergyNode> entry : this.nodes.entrySet()) {
            final IEnergyNode node = entry.getValue();
            final EnergyNodeRole role = node.role();
            if (role.canSupply()) {
                final long supply = Math.max(0L, node.supply());
                if (supply > 0) {
                    supplyLeft.put(entry.getKey(), supply);
                    totalSupply = saturatingAdd(totalSupply, supply);
                }
            }
            if (role.canConsume()) {
                final long demand = Math.max(0L, node.demand());
                if (demand > 0) {
                    demandLeft.put(entry.getKey(), demand);
                    totalDemand = saturatingAdd(totalDemand, demand);
                    if (role == EnergyNodeRole.CONSUMER) {
                        consumersAsked.put(entry.getKey(), demand);
                    }
                }
            }
        }
        if (totalSupply == 0L || totalDemand == 0L) {
            return new FlowResult(totalSupply, totalDemand, 0L, Map.of(), Map.of(), 0L, Map.of(), Map.of(),
                    unmet(consumersAsked, Map.of()));
        }

        final Tally tally = new Tally(supplyLeft, demandLeft, watched);
        tally.round(EnergyNodeRole.GENERATOR, EnergyNodeRole.CONSUMER);
        tally.round(EnergyNodeRole.GENERATOR, EnergyNodeRole.STORAGE);
        tally.round(EnergyNodeRole.STORAGE, EnergyNodeRole.CONSUMER);

        for (final Map.Entry<Long, Long> sent : tally.sent.entrySet()) {
            this.nodes.get(sent.getKey()).onSupplied(sent.getValue());
        }
        for (final Map.Entry<Long, Long> got : tally.delivered.entrySet()) {
            this.nodes.get(got.getKey()).onConsumed(got.getValue());
        }
        return new FlowResult(totalSupply, totalDemand, tally.totalDelivered,
                Map.copyOf(tally.delivered), tally.cableUsage(), tally.totalLost, Map.copyOf(tally.sent),
                Map.copyOf(tally.watchedFlows), unmet(consumersAsked, tally.delivered));
    }

    /* What the consumers asked for and were not given, each counted by what it alone was short. */
    private static long unmet(final Map<Long, Long> asked, final Map<Long, Long> delivered) {
        long missing = 0L;
        for (final Map.Entry<Long, Long> one : asked.entrySet()) {
            missing = saturatingAdd(missing, Math.max(0L, one.getValue() - delivered.getOrDefault(one.getKey(), 0L)));
        }
        return missing;
    }

    /* The ways from source to every node it reaches, worked out once while the shape lasts. */
    private Map<Long, Route> routesFrom(final long source) {
        return this.routes.computeIfAbsent(source, this::findRoutes);
    }

    /*
     * Least loss first, then fewest cables, then the lower position, so the way picked is the same on every run. Only
     * cables are passed through: every other node is where a way ends, and a node right beside the source with no
     * cable between them is not reached at all, so no way ever skips a cable's limit.
     */
    private Map<Long, Route> findRoutes(final long source) {
        final Map<Long, long[]> best = new HashMap<>();
        final Map<Long, Long> parent = new HashMap<>();
        final PriorityQueue<long[]> queue = new PriorityQueue<>(NEAREST);
        best.put(source, new long[] {0L, 0L});
        queue.add(new long[] {0L, 0L, source});
        final Map<Long, Route> found = new LinkedHashMap<>();
        while (!queue.isEmpty()) {
            final long[] step = queue.poll();
            final long pos = step[2];
            final long[] known = best.get(pos);
            if (known[0] != step[0] || known[1] != step[1]) {
                continue;
            }
            if (pos != source && this.nodes.containsKey(pos)) {
                found.put(pos, routeTo(parent, source, pos, (int) step[0]));
                continue;
            }
            for (final long next : this.adjacency.getOrDefault(pos, List.of())) {
                final IEnergyCable cable = this.cables.get(next);
                if (cable == null && (pos == source || !this.nodes.containsKey(next))) {
                    continue;
                }
                final long loss = cable == null ? step[0] : EnergyLoss.along((int) step[0], cable.loss());
                final long hops = step[1] + 1;
                final long[] before = best.get(next);
                if (before == null || loss < before[0] || loss == before[0] && hops < before[1]) {
                    best.put(next, new long[] {loss, hops});
                    parent.put(next, pos);
                    queue.add(new long[] {loss, hops, next});
                }
            }
        }
        return found;
    }

    private Route routeTo(final Map<Long, Long> parent, final long source, final long target, final int loss) {
        final List<Long> path = new ArrayList<>();
        boolean limited = false;
        long current = parent.get(target);
        while (current != source) {
            final IEnergyCable cable = this.cables.get(current);
            path.add(current);
            limited |= cable.maxThroughput() != Long.MAX_VALUE;
            current = parent.get(current);
        }
        Collections.reverse(path);
        final int[] steps = new int[path.size()];
        for (int i = 0; i < steps.length; i++) {
            steps[i] = this.numbers.get(path.get(i));
        }
        return new Route(steps, loss, limited);
    }

    private static long saturatingAdd(final long a, final long b) {
        final long sum = a + b;
        return sum < 0 ? Long.MAX_VALUE : sum;
    }

    /* What one tick gives and takes, kept across its three rounds. */
    private final class Tally {

        private final Map<Long, Long> supplyLeft;
        private final Map<Long, Long> demandLeft;
        /* By each cable's number: what it still carries this tick, what crossed it, and a pass's ways through it. */
        private final long[] left;
        private final long[] used;
        private final int[] ways;
        private final Map<Long, Long> sent = new LinkedHashMap<>();
        private final Map<Long, Long> delivered = new LinkedHashMap<>();
        private final Set<Long> watched;
        private final Map<Long, Map<Long, Long>> watchedFlows = new HashMap<>();
        private long totalDelivered;
        private long totalLost;

        private Tally(final Map<Long, Long> supplyLeft, final Map<Long, Long> demandLeft, final Set<Long> watched) {
            this.supplyLeft = supplyLeft;
            this.demandLeft = demandLeft;
            this.watched = watched;
            final IEnergyCable[] all = EnergyFlowGraph.this.cableOf;
            this.left = new long[all.length];
            this.used = new long[all.length];
            this.ways = new int[all.length];
            for (int i = 0; i < all.length; i++) {
                this.left[i] = all[i].maxThroughput();
            }
        }

        /* What crossed each cable that anything crossed, by its position. */
        private Map<Long, Long> cableUsage() {
            final Map<Long, Long> out = new HashMap<>();
            for (int i = 0; i < this.used.length; i++) {
                if (this.used[i] > 0) {
                    out.put(EnergyFlowGraph.this.cableAt[i], this.used[i]);
                }
            }
            return Map.copyOf(out);
        }

        private void round(final EnergyNodeRole from, final EnergyNodeRole to) {
            for (final Map.Entry<Long, Long> supplier : this.supplyLeft.entrySet()) {
                final long source = supplier.getKey();
                if (supplier.getValue() > 0 && EnergyFlowGraph.this.nodes.get(source).role() == from) {
                    give(source, to);
                }
            }
        }

        /*
         * Shares are worked out from each way's limit before any energy moves, so a clamp to what a shared cable still
         * carries can leave energy unsent that another receiver could take. The rest is split again among the ways
         * that still carry; every pass that clamps fills at least one way, so the passes end.
         */
        private void give(final long source, final EnergyNodeRole to) {
            final Map<Long, Route> reached = routesFrom(source);
            boolean again;
            do {
                again = giveOnce(source, reached, to);
            } while (again && this.supplyLeft.get(source) > 0);
        }

        /* One split of what the supplier has left; whether a clamp cut a share, so another pass may place the rest. */
        private boolean giveOnce(final long source, final Map<Long, Route> reached, final EnergyNodeRole to) {
            final Map<Long, Long> wants = new LinkedHashMap<>();
            final Map<Long, Long> caps = new HashMap<>();
            for (final Map.Entry<Long, Long> receiver : this.demandLeft.entrySet()) {
                if (receiver.getValue() <= 0) {
                    continue;
                }
                final Route route = reached.get(receiver.getKey());
                if (route == null || route.loss() == EnergyLoss.WHOLE
                        || EnergyFlowGraph.this.nodes.get(receiver.getKey()).role() != to) {
                    continue;
                }
                final long cap = carries(route);
                if (cap > 0) {
                    wants.put(receiver.getKey(), EnergyLoss.toSend(receiver.getValue(), route.loss()));
                    caps.put(receiver.getKey(), cap);
                }
            }
            if (wants.isEmpty()) {
                return false;
            }
            final boolean shared = shareCables(reached, wants.keySet(), caps);
            final Map<Long, Long> shares = ProportionalSplitter.split(this.supplyLeft.get(source), wants, caps);
            long given = 0L;
            boolean clamped = false;
            for (final Long receiver : wants.keySet()) {
                final Route route = reached.get(receiver);
                /*
                 * Clamped to what the way still carries: the shares were worked out from each way's limit before any
                 * energy moved, and two ways through one cable would otherwise send more than it carries together.
                 */
                final long share = shares.getOrDefault(receiver, 0L);
                final long amount = Math.min(share, carries(route));
                clamped |= amount < share;
                if (amount <= 0) {
                    continue;
                }
                final int[] steps = route.cables();
                for (int i = 0; i < steps.length; i++) {
                    final int cable = steps[i];
                    if (this.left[cable] != Long.MAX_VALUE) {
                        this.left[cable] -= amount;
                    }
                    this.used[cable] = saturatingAdd(this.used[cable], amount);
                    if (!this.watched.isEmpty() && this.watched.contains(EnergyFlowGraph.this.cableAt[cable])) {
                        final long next = i + 1 < steps.length ? EnergyFlowGraph.this.cableAt[steps[i + 1]] : receiver;
                        this.watchedFlows.computeIfAbsent(EnergyFlowGraph.this.cableAt[cable], key -> new HashMap<>())
                                .merge(next, amount, EnergyFlowGraph::saturatingAdd);
                    }
                }
                final long arrived = EnergyLoss.delivered(amount, route.loss());
                this.demandLeft.merge(receiver, -arrived, Long::sum);
                this.delivered.merge(receiver, arrived, EnergyFlowGraph::saturatingAdd);
                this.totalDelivered = saturatingAdd(this.totalDelivered, arrived);
                this.totalLost = saturatingAdd(this.totalLost, amount - arrived);
                given += amount;
            }
            if (given > 0) {
                this.supplyLeft.merge(source, -given, Long::sum);
                this.sent.merge(source, given, EnergyFlowGraph::saturatingAdd);
            }
            return (clamped || shared) && given > 0;
        }

        /*
         * Brings each receiver's cap down to its fair part of every limited cable its way shares with the other ways of
         * this pass, the cable's room split evenly among the ways through it, so the first receiver in order never
         * takes all of a cable the others need too; whether any cap came down, so the room one leaves is offered again.
         */
        private boolean shareCables(final Map<Long, Route> reached, final Set<Long> receivers,
                                    final Map<Long, Long> caps) {
            for (final Long receiver : receivers) {
                final Route route = reached.get(receiver);
                if (route.limited()) {
                    for (final int cable : route.cables()) {
                        this.ways[cable]++;
                    }
                }
            }
            boolean cut = false;
            for (final Long receiver : receivers) {
                final Route route = reached.get(receiver);
                if (!route.limited()) {
                    continue;
                }
                long fair = Long.MAX_VALUE;
                for (final int cable : route.cables()) {
                    final long carries = this.left[cable];
                    if (carries != Long.MAX_VALUE) {
                        fair = Math.min(fair, Math.max(1L, carries / this.ways[cable]));
                    }
                }
                if (fair < caps.get(receiver)) {
                    caps.put(receiver, fair);
                    cut = true;
                }
            }
            // Counted for this pass alone: only what it touched goes back to none, never every cable of the grid.
            for (final Long receiver : receivers) {
                final Route route = reached.get(receiver);
                if (route.limited()) {
                    for (final int cable : route.cables()) {
                        this.ways[cable] = 0;
                    }
                }
            }
            return cut;
        }

        /* The most the way still carries: the least any of its cables has left this tick. */
        private long carries(final Route route) {
            if (route.cables().length == 0) {
                return 0L;
            }
            if (!route.limited()) {
                return Long.MAX_VALUE;
            }
            long least = Long.MAX_VALUE;
            for (final int cable : route.cables()) {
                least = Math.min(least, this.left[cable]);
            }
            return least;
        }
    }
}
