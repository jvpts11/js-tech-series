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
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.operation.NetworkStorageSink;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What an order brings in from the networks its own is federated with (computers/docs/design/network.md): once its own
 * stock and patterns leave it short, what it lacks is filled, in the order of the ports, from the stock of the networks
 * that let it fill its orders there, and what none holds is made on one that lets it have things crafted for its
 * orders, then fetched. The order goes ahead at once and waits for its ingredients while they come.
 */
@TextHolder
public final class FederatedSupply {

    private static final TextKey FETCH_ROW = TextKey.of("jsc.wan.supply.fetch", "%s from %s");
    private static final TextKey CRAFT_ROW = TextKey.of("jsc.wan.supply.craft", "%s at %s");
    private static final TextKey NOT_REACHED = TextKey.of("jsc.wan.supply.not_reached",
            "%s is not reached now: what the order needed from it did not come");
    private static final TextKey SHORT = TextKey.of("jsc.wan.supply.short",
            "%s made %s of the %s the order needed");

    private FederatedSupply() {
    }

    /**
     * What the networks {@code home}'s is federated with give its orders now, each in the order of the ports: the stock
     * of those that let it fill its orders, and what those that craft for its orders can make. Empty when none lets it.
     */
    public static Offer offer(final MainframeBlockEntity home) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return Offer.NONE;
        }
        final List<Source> sources = new ArrayList<>();
        for (final FederationPath path : WanFederation.of(level).inPortOrder(network, level.getGameTime())) {
            final boolean fill = path.allows(WanRight.FILL);
            final boolean craftFor = path.allows(WanRight.CRAFT_FOR);
            final MainframeBlockEntity far = fill || craftFor ? DataWires.mainframeOf(level, path.target()) : null;
            if (far == null) {
                continue;
            }
            sources.add(new Source(path, WanFederation.farName(level, path),
                    fill ? Map.copyOf(far.networkIndex().snapshot()) : Map.of(), craftFor ? madeOn(far) : Set.of()));
        }
        return new Offer(List.copyOf(sources));
    }

    /**
     * The plan of {@code demand} of {@code key} drawing on {@code offer} where {@code stock} and the patterns leave it
     * short, and what it brings in; null when it is not short, or still is. Reads only what it is given, so it runs
     * off the main thread.
     */
    @Nullable
    public static Supplied plan(final StorageKey key, final long demand, final List<CraftingPattern> patterns,
                                final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock,
                                final Offer offer) {
        final CraftPlanner.Plan local = CraftPlanner.plan(key, demand, patterns, machines, stock);
        // A plan short of every ingredient has no step at all, and is the very one most in need of the others' stock.
        if (offer.isEmpty() || local.feasible()) {
            return null;
        }
        final Map<StorageKey, Long> reach = new HashMap<>(stock);
        // From their stock first: whatever it falls short of that a network holds and lets it fill its orders from.
        for (final StorageKey lacking : local.missing().keySet()) {
            final long held = held(offer, lacking);
            if (held > 0L) {
                reach.merge(lacking, held, Long::sum);
            }
        }
        CraftPlanner.Plan plan = CraftPlanner.plan(key, demand, patterns, machines, reach);
        // Then made there: what it still falls short of and a network can craft for its orders.
        if (!plan.feasible()) {
            for (final Map.Entry<StorageKey, Long> lacking : plan.missing().entrySet()) {
                if (made(offer, lacking.getKey())) {
                    reach.merge(lacking.getKey(), lacking.getValue(), Long::sum);
                }
            }
            plan = CraftPlanner.plan(key, demand, patterns, machines, reach);
        }
        if (!plan.feasible()) {
            return null;
        }
        final List<Import> imports = imports(plan, stock, offer);
        return imports == null || imports.isEmpty() ? null
                : new Supplied(new CraftPlanning.Planned(plan, demand), imports);
    }

    /*
     * What {@code far}'s network can make for an order: what each of its recipes makes, and all else a machine recipe
     * gives each run beside its result, as a Packaging Line gives a chip's plain dies and each class of them, which its
     * planner makes the same way. Nothing where no engine runs there to make anything.
     */
    private static Set<StorageKey> madeOn(final MainframeBlockEntity far) {
        if (far.networkOperations().planner() == null) {
            return Set.of();
        }
        final Set<StorageKey> made = new HashSet<>();
        for (final CraftingPattern bench : far.networkPatterns()) {
            made.add(StorageKey.of(bench.result()));
        }
        for (final NetworkRecipe recipe : far.networkMachineRecipes()) {
            final StorageKey result = recipe.resultKey();
            if (result != null) {
                made.add(result);
            }
            recipe.proc().ifPresent(machine -> machine.outputs().forEach(output -> made.add(output.key())));
        }
        return Set.copyOf(made);
    }

    /* How much of {@code key} the networks that let it fill its orders hold. */
    private static long held(final Offer offer, final StorageKey key) {
        long held = 0L;
        for (final Source source : offer.sources()) {
            held += source.stock().getOrDefault(key, 0L);
        }
        return held;
    }

    /* Whether a network that crafts for its orders can make {@code key}. */
    private static boolean made(final Offer offer, final StorageKey key) {
        for (final Source source : offer.sources()) {
            if (source.makes().contains(key)) {
                return true;
            }
        }
        return false;
    }

    /*
     * What the plan takes beyond {@code stock}, brought in: from each network's stock in the order of the ports, then
     * made on the first that can make it. Null when something cannot be had, which the plan said it could.
     */
    @Nullable
    private static List<Import> imports(final CraftPlanner.Plan plan, final Map<StorageKey, Long> stock,
                                        final Offer offer) {
        final List<Import> imports = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> use : plan.rawConsumption().entrySet()) {
            final StorageKey key = use.getKey();
            long need = use.getValue() - stock.getOrDefault(key, 0L);
            for (final Source source : offer.sources()) {
                final long there = Math.min(need, source.stock().getOrDefault(key, 0L));
                if (there > 0L) {
                    imports.add(new Import(source, key, there, false));
                    need -= there;
                }
            }
            for (final Source source : offer.sources()) {
                if (need > 0L && source.makes().contains(key)) {
                    imports.add(new Import(source, key, need, true));
                    need = 0L;
                }
            }
            if (need > 0L) {
                return null;
            }
        }
        return imports;
    }

    /**
     * What the federated networks give an order: each network it may draw on, in the order of the ports.
     *
     * @param sources the networks, port 1's first
     */
    public record Offer(List<Source> sources) {

        /** Nothing: no network lets this one fill or craft for its orders. */
        public static final Offer NONE = new Offer(List.of());

        public boolean isEmpty() {
            return sources.isEmpty();
        }
    }

    /**
     * One network an order may draw on.
     *
     * @param path  the way there
     * @param name  what it is called
     * @param stock what it holds, when it lets this one fill its orders from it; empty when not
     * @param makes what it can craft, when it lets this one have things crafted there for its orders; empty when not
     */
    public record Source(FederationPath path, String name, Map<StorageKey, Long> stock, Set<StorageKey> makes) {
    }

    /**
     * One thing an order brings in.
     *
     * @param source the network it comes from
     * @param key    what it is
     * @param amount how much
     * @param made   whether that network makes it first, or holds it
     */
    public record Import(Source source, StorageKey key, long amount, boolean made) {
    }

    /**
     * A plan that draws on federated networks, and what it brings in.
     *
     * @param planned the plan
     * @param imports what comes in from where
     */
    public record Supplied(CraftPlanning.Planned planned, List<Import> imports) {
    }

    /**
     * What an order plans from when its own network leaves it short, captured on the main thread with what the
     * federated networks offer, for the plan to be made off it.
     *
     * @param patterns the bench patterns
     * @param machines the machine patterns
     * @param stock    what the network holds
     * @param offer    what the federated networks give
     */
    public record Fallback(List<CraftingPattern> patterns, List<ProcessingPattern> machines,
                           Map<StorageKey, Long> stock, Offer offer) {

        /** The plan of {@code demand} of {@code key} drawing on the federated networks, or null. */
        @Nullable
        public Supplied plan(final StorageKey key, final long demand) {
            return FederatedSupply.plan(key, demand, patterns, machines, stock, offer);
        }
    }

    /**
     * The Operations bringing an order's imports in, all at once, while the order waits for its ingredients: a fetch
     * from a network's stock, or a craft there and then a fetch of what it made. On the main thread.
     */
    public static final class Run {

        private final List<Step> steps = new ArrayList<>();

        /** Starts bringing {@code imports} into the network {@code home}'s Mainframe runs. */
        public Run(final MainframeBlockEntity home, final List<Import> imports) {
            for (final Import wanted : imports) {
                steps.add(new Step(home, wanted));
            }
            tick();
        }

        /** Carries each import on, starting what comes next once what came before is over. */
        public void tick() {
            for (final Step step : steps) {
                step.tick();
            }
        }

        /** Whether everything it brings in is here. */
        public boolean over() {
            for (final Step step : steps) {
                if (!step.fetched) {
                    return false;
                }
            }
            return true;
        }

        /** Why an import failed, which the order fails for; null while none has. */
        @Nullable
        public OperationFailure failure() {
            for (final Step step : steps) {
                if (step.why != null) {
                    return step.why;
                }
            }
            return null;
        }

        /** Stops what is still on its way; what was on a line goes back where it came from. */
        public void cancel() {
            for (final Step step : steps) {
                step.cancel();
            }
        }

        /** The order's rows for its imports: a craft there, then its fetch, or a fetch alone. */
        public List<OperationRecord.SubRow> rows() {
            final List<OperationRecord.SubRow> rows = new ArrayList<>();
            for (final Step step : steps) {
                step.rows(rows);
            }
            return rows;
        }
    }

    /*
     * One import on its way: made there first when it is made, then fetched. One fetched from what the network held
     * that comes short of it, another order having taken some of it meanwhile, has the rest made there when that
     * network makes it, as it would have had it held none.
     */
    private static final class Step {

        private final MainframeBlockEntity home;
        private final Import wanted;
        @Nullable
        private FederatedOperation crafting;
        @Nullable
        private FederatedOperation fetching;
        private long madeThere;
        private boolean fetched;
        /* What came of it before a fetch fell short and the rest was had made there. */
        private long fetchedBefore;
        private boolean madeForShortfall;
        @Nullable
        private OperationFailure why;

        private Step(final MainframeBlockEntity home, final Import wanted) {
            this.home = home;
            this.wanted = wanted;
        }

        private void tick() {
            if (fetched || why != null || !(home.getLevel() instanceof ServerLevel level)) {
                return;
            }
            if (made() && madeThere < amount()) {
                if (crafting == null) {
                    crafting = start(level, true);
                } else if (crafting.isDone()) {
                    madeThere = crafting.toRecord().moved();
                    if (madeThere < amount()) {
                        why = OperationFailure.of(SHORT, wanted.source().name(), String.valueOf(madeThere),
                                String.valueOf(amount()));
                    }
                }
                return;
            }
            if (fetching == null) {
                fetching = start(level, false);
            } else if (fetching.isDone()) {
                final long got = fetching.toRecord().moved();
                if (got >= amount()) {
                    fetched = true;
                } else if (!made() && wanted.source().makes().contains(wanted.key())) {
                    fetchedBefore += got;
                    madeForShortfall = true;
                    fetching = null;
                } else {
                    why = fetching.note();
                }
            }
        }

        /* Whether it is made there before it is fetched: as planned, or for what the network no longer held. */
        private boolean made() {
            return wanted.made() || madeForShortfall;
        }

        /* How much of it is still to come, made and fetched from now on. */
        private long amount() {
            return wanted.amount() - fetchedBefore;
        }

        /* The Operation of its next stage, started; null, and the import failed, when its network is not reached. */
        @Nullable
        private FederatedOperation start(final ServerLevel level, final boolean craft) {
            final FederationPath path = WanFederation.of(level).path(home.networkUuid(),
                    wanted.source().path().target(), level.getGameTime()).orElse(null);
            final FederatedOperation op = path == null ? null : craft
                    ? FederatedOperation.craftFor(level, path, wanted.key(), amount())
                    : made()
                    ? FederatedOperation.fetchMade(level, path, wanted.key(), amount(),
                            new NetworkStorageSink(level, home.networkUuid()))
                    : FederatedOperation.fill(level, path, wanted.key(), amount(),
                            new NetworkStorageSink(level, home.networkUuid()));
            final FederatedOperation started = op == null ? null
                    : home.submitFederated(op, OperationPriority.DEFAULT);
            if (started == null) {
                why = OperationFailure.of(NOT_REACHED, wanted.source().name());
            }
            return started;
        }

        private void cancel() {
            for (final FederatedOperation op : new FederatedOperation[] {crafting, fetching}) {
                if (op != null && !op.isDone()) {
                    op.cancel();
                }
            }
        }

        private void rows(final List<OperationRecord.SubRow> rows) {
            final String item = wanted.key().displayName().getString();
            final String there = wanted.source().name();
            if (made()) {
                rows.add(new OperationRecord.SubRow(GameText.resolve(CRAFT_ROW.with(item, there)), amount(),
                        crafting == null ? 0L : crafting.toRecord().moved(), state(crafting),
                        OperationRecord.TYPE_CRAFT));
            }
            rows.add(new OperationRecord.SubRow(GameText.resolve(FETCH_ROW.with(item, there)), wanted.amount(),
                    fetchedBefore + (fetching == null ? 0L : fetching.toRecord().moved()), state(fetching),
                    OperationRecord.TYPE_FETCH));
        }

        /* How a stage stands: not begun, going, done, or failed. */
        private byte state(@Nullable final FederatedOperation stage) {
            if (stage == null) {
                return why != null ? OperationRecord.SubRow.SUB_FAILED : OperationRecord.SubRow.SUB_PENDING;
            }
            if (!stage.isDone()) {
                return OperationRecord.SubRow.SUB_STREAMING;
            }
            return stage.toRecord().status() == OperationRecord.STATUS_COMPLETED
                    ? OperationRecord.SubRow.SUB_COMPLETED : OperationRecord.SubRow.SUB_FAILED;
        }
    }
}
