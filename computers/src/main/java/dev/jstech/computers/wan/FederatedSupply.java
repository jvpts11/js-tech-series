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
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What an order brings in from the networks its own is federated with (computers/docs/design/network.md): once its own
 * stock and patterns leave it short, what it lacks is filled, in the order of the ports, from the stock of the networks
 * that let it fill its orders there, and what none holds is made on one that lets it have things crafted for its
 * orders, then fetched. After them come the other mods' networks one of ours is joined to ({@link IForeignSupply}):
 * Create's logistics, AE2's and Refined Storage's. The order goes ahead at once and waits for its ingredients while
 * they come.
 */
@TextHolder
public final class FederatedSupply {

    private static final TextKey FETCH_ROW = TextKey.of("jsc.wan.supply.fetch", "%s from %s");
    private static final TextKey CRAFT_ROW = TextKey.of("jsc.wan.supply.craft", "%s at %s");
    private static final TextKey NOT_REACHED = TextKey.of("jsc.wan.supply.not_reached",
            "%s is not reached now: what the order needed from it did not come");
    private static final TextKey SHORT = TextKey.of("jsc.wan.supply.short",
            "%s made %s of the %s the order needed");

    private static final TextKey PART_OF = TextKey.of("jsc.wan.supply.part_of", "part of CRAFT %s");

    private FederatedSupply() {
    }

    /** How the log names who asked for a part of the craft {@code order}: the craft, by the short id its row shows. */
    public static String partOf(final UUID order) {
        return GameText.resolve(PART_OF.with(ShortId.of(order.toString())));
    }

    /**
     * Has the first network {@code home}'s is federated with, in the order of the ports, that crafts for its orders and
     * makes {@code key} make {@code amount} of it, brought over into {@code home}'s storage as it is made: an order of
     * something nothing on {@code home}'s network makes. Null when no such network makes it.
     */
    @Nullable
    public static FederatedOperation craftThere(final MainframeBlockEntity home, final StorageKey key,
                                                final long amount) {
        if (!(home.getLevel() instanceof ServerLevel level) || home.networkUuid() == null) {
            return null;
        }
        for (final Source source : offer(home).sources()) {
            if (source.path() != null && source.makes().contains(key)) {
                return home.submitFederated(FederatedOperation.craftFor(level, source.path(), key, amount,
                        new NetworkStorageSink(level, home.networkUuid())), OperationPriority.DEFAULT);
            }
        }
        return null;
    }

    /**
     * Has the first of the other mods' networks {@code home}'s is joined to that makes {@code key} make {@code amount}
     * of it, brought into {@code home}'s storage as it comes: an order of something neither {@code home}'s network nor
     * one it is federated with makes. Null when none of them makes it.
     */
    @Nullable
    public static ForeignCraftOperation craftForeign(final MainframeBlockEntity home, final StorageKey key,
                                                     final long amount) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return null;
        }
        for (final IForeignSupply foreign : ForeignSupplies.of(level).of(network, level.getGameTime())) {
            if (foreign.makes().contains(key)) {
                return home.submitForeign(new ForeignCraftOperation(foreign, key, amount,
                        new NetworkStorageSink(level, network)), OperationPriority.DEFAULT);
            }
        }
        return null;
    }

    /**
     * Whether an order of {@code key} that nothing on {@code home}'s network makes has anywhere to go: a federated
     * network that crafts for its orders and makes it, or another mod's network joined to this one that does. Asked
     * before an order is taken, so that one nobody can make is refused with the reason and never started.
     */
    public static boolean madeElsewhere(final MainframeBlockEntity home, final StorageKey key) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return false;
        }
        for (final FederationPath path : WanFederation.of(level).inPortOrder(network, level.getGameTime())) {
            if (!path.allows(WanRight.CRAFT_FOR)) {
                continue;
            }
            final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
            if (far != null && far.networkOperations().planner() != null && far.anythingMakes(key)) {
                return true;
            }
        }
        for (final IForeignSupply foreign : ForeignSupplies.of(level).of(network, level.getGameTime())) {
            if (foreign.makes().contains(key)) {
                return true;
            }
        }
        return false;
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
            // Known by the network's own name, as every other row of an order names it, not by its gateway's.
            sources.add(new Source(path, FederatedSends.nameOf(level, path.target()),
                    fill ? Map.copyOf(far.networkIndex().snapshot()) : Map.of(), craftFor ? madeOn(far) : Set.of(),
                    null));
        }
        for (final IForeignSupply foreign : ForeignSupplies.of(level).of(network, level.getGameTime())) {
            sources.add(new Source(null, foreign.name(), Map.copyOf(foreign.stock()), Set.copyOf(foreign.makes()),
                    foreign));
        }
        return new Offer(List.copyOf(sources));
    }

    /**
     * {@code stock} with what every network of {@code offer} holds and lets this one fill its orders from added to it:
     * what an order can count on, which a plan shown before the order is made counts on too.
     */
    public static Map<StorageKey, Long> withHoldings(final Map<StorageKey, Long> stock, final Offer offer) {
        if (offer.isEmpty()) {
            return stock;
        }
        final Map<StorageKey, Long> reach = new HashMap<>(stock);
        for (final Source source : offer.sources()) {
            source.stock().forEach((key, amount) -> reach.merge(key, amount, Long::sum));
        }
        return reach;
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
     * @param path    the way there; null for another mod's network
     * @param name    what it is called
     * @param stock   what it holds, when it lets this one fill its orders from it; empty when not
     * @param makes   what it can craft, when it lets this one have things crafted there for its orders; empty when not
     * @param foreign another mod's network, drawn on through the block joining it; null for a federated one
     */
    public record Source(@Nullable FederationPath path, String name, Map<StorageKey, Long> stock,
                         Set<StorageKey> makes, @Nullable IForeignSupply foreign) {

        /** A network of the federation, reached by {@code path}: no other mod's. */
        public Source(final FederationPath path, final String name, final Map<StorageKey, Long> stock,
                      final Set<StorageKey> makes) {
            this(path, name, stock, makes, null);
        }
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
     * from a network's stock, or a craft there whose result is brought over as it is made. On the main thread.
     */
    public static final class Run {

        private final List<Step> steps = new ArrayList<>();

        /**
         * Starts bringing {@code imports}, through the network {@code home}'s Mainframe runs, into {@code into}: the
         * order's own pool, where no other order takes them.
         */
        public Run(final MainframeBlockEntity home, final List<Import> imports, final IDataSink into) {
            this(home, imports, into, "");
        }

        /**
         * The same for the order {@code order} ({@link #partOf}), which each of its Operations names in the log: a row
         * of five sticks beside the forty that were asked for read as an order of its own.
         */
        public Run(final MainframeBlockEntity home, final List<Import> imports, final IDataSink into,
                   final String order) {
            for (final Import wanted : imports) {
                steps.add(new Step(home, wanted, into, order));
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
     * One import on its way: made there and brought over as it is made, or fetched from what the network holds. A
     * fetch that comes short, another order having taken some of it meanwhile, has the rest made there when that
     * network makes it; what a craft there made and could not hand over straight away, it fetches. A few rounds at
     * most, and then the import fails for what it still lacks.
     */
    private static final class Step {

        private final MainframeBlockEntity home;
        private final Import wanted;
        private final IDataSink into;
        /* The order it is a part of, as the log names it; empty for none. */
        private final String order;
        /* The craft there and the fetch, each the one under way or the last one, for the order's rows. */
        @Nullable
        private FederatedOperation crafting;
        @Nullable
        private FederatedOperation fetching;
        @Nullable
        private FederatedOperation underway;
        /* What comes from another mod's network, brought by the block joining it, when it is from one. */
        @Nullable
        private IForeignSupply.Delivery delivery;
        private boolean delivering;
        /* What has come of it so far, by the crafts there and by the fetches that are over. */
        private long carried;
        private long fetchedSoFar;
        /* Whether what it does next is having it made there, rather than fetching it. */
        private boolean craftNext;
        private int rounds;
        private boolean fetched;
        @Nullable
        private OperationFailure why;

        /* The most crafts and fetches one import starts, for one other orders keep taking from under it. */
        private static final int MOST_ROUNDS = 4;

        private Step(final MainframeBlockEntity home, final Import wanted, final IDataSink into,
                     final String order) {
            this.home = home;
            this.wanted = wanted;
            this.into = into;
            this.order = order;
            this.craftNext = wanted.made();
        }

        private void tick() {
            if (fetched || why != null || !(home.getLevel() instanceof ServerLevel)) {
                return;
            }
            final IForeignSupply foreign = wanted.source().foreign();
            if (foreign != null) {
                deliver(foreign);
                return;
            }
            final ServerLevel level = (ServerLevel) home.getLevel();
            if (underway == null) {
                if (rounds >= MOST_ROUNDS) {
                    why = OperationFailure.of(SHORT, wanted.source().name(), String.valueOf(carried + fetchedSoFar),
                            String.valueOf(wanted.amount()));
                    return;
                }
                rounds++;
                underway = start(level, craftNext);
                return;
            }
            if (!underway.isDone()) {
                return;
            }
            final boolean wasCraft = underway == crafting;
            final long got = wasCraft ? underway.broughtOver() : underway.toRecord().moved();
            final long leftThere = wasCraft ? Math.max(0L, underway.madeThere() - got) : 0L;
            if (wasCraft) {
                carried += got;
            } else {
                fetchedSoFar += got;
            }
            final FederatedOperation over = underway;
            underway = null;
            if (amount() <= 0L) {
                fetched = true;
            } else if (wasCraft && leftThere > 0L) {
                craftNext = false; // made there and left in its storage: fetched from there
            } else if (!wasCraft && wanted.source().makes().contains(wanted.key())) {
                craftNext = true; // the network had less than it held when the order was planned: the rest made there
            } else {
                why = wasCraft ? OperationFailure.of(SHORT, wanted.source().name(), String.valueOf(got),
                        String.valueOf(amount() + got)) : over.note();
            }
        }

        /* How much of it is still to come. */
        private long amount() {
            return wanted.amount() - carried - fetchedSoFar;
        }

        /*
         * Brings it from another mod's network: asked once, then carried on by the block joining it until it is all
         * here, or that network falls short or goes, when the import fails.
         */
        private void deliver(final IForeignSupply foreign) {
            if (!delivering) {
                delivering = true;
                delivery = foreign.bring(wanted.key(), wanted.amount(), wanted.made(), into);
                if (delivery == null) {
                    why = OperationFailure.of(NOT_REACHED, wanted.source().name());
                }
                return;
            }
            final IForeignSupply.Delivery going = delivery;
            if (going == null) {
                return;
            }
            going.tick();
            fetchedSoFar = going.brought();
            if (amount() <= 0L) {
                fetched = true;
            } else if (going.done()) {
                why = going.failure() != null ? going.failure() : OperationFailure.of(SHORT,
                        wanted.source().name(), String.valueOf(going.brought()), String.valueOf(wanted.amount()));
            }
        }

        /* The Operation of its next stage, started; null, and the import failed, when its network is not reached. */
        @Nullable
        private FederatedOperation start(final ServerLevel level, final boolean craft) {
            final FederationPath path = WanFederation.of(level).path(home.networkUuid(),
                    wanted.source().path().target(), level.getGameTime()).orElse(null);
            final FederatedOperation op = path == null ? null : craft
                    ? FederatedOperation.craftFor(level, path, wanted.key(), amount(), into)
                    : crafting != null
                    ? FederatedOperation.fetchMade(level, path, wanted.key(), amount(), into)
                    : FederatedOperation.fill(level, path, wanted.key(), amount(), into);
            final FederatedOperation started = op == null ? null
                    : home.submitFederated(op.askedFor(order), OperationPriority.DEFAULT);
            if (started == null) {
                why = OperationFailure.of(NOT_REACHED, wanted.source().name());
            } else if (craft) {
                crafting = started;
            } else {
                fetching = started;
            }
            return started;
        }

        private void cancel() {
            if (underway != null && !underway.isDone()) {
                underway.cancel();
            }
            if (delivery != null && !delivery.done()) {
                delivery.cancel();
            }
        }

        private void rows(final List<OperationRecord.SubRow> rows) {
            final String item = wanted.key().displayName().getString();
            final String there = wanted.source().name();
            if (wanted.source().foreign() != null) {
                final byte state = why != null ? OperationRecord.SubRow.SUB_FAILED : fetched
                        ? OperationRecord.SubRow.SUB_COMPLETED : delivering ? OperationRecord.SubRow.SUB_STREAMING
                        : OperationRecord.SubRow.SUB_PENDING;
                rows.add(new OperationRecord.SubRow(GameText.resolve((wanted.made() ? CRAFT_ROW : FETCH_ROW)
                        .with(item, there)), wanted.amount(), fetchedSoFar, state, wanted.made()
                        ? OperationRecord.TYPE_CRAFT : OperationRecord.TYPE_FETCH));
                return;
            }
            if (crafting != null || wanted.made()) {
                rows.add(new OperationRecord.SubRow(GameText.resolve(CRAFT_ROW.with(item, there)), wanted.amount(),
                        carried + (underway != null && underway == crafting ? crafting.broughtOver() : 0L),
                        state(crafting), OperationRecord.TYPE_CRAFT));
            }
            if (fetching != null || !wanted.made()) {
                rows.add(new OperationRecord.SubRow(GameText.resolve(FETCH_ROW.with(item, there)), wanted.amount(),
                        fetchedSoFar + (underway != null && underway == fetching ? fetching.toRecord().moved() : 0L),
                        state(fetching), OperationRecord.TYPE_FETCH));
            }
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
