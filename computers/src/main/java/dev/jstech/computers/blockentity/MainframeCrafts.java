/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftRouting;
import dev.jstech.computers.crafting.CraftingDispatch;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.ICraftIo;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkMultiStageOperation;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.quantum.QuantumAsk;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.BranchPlanner;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.Sizes;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What the network can make, and the making of it.
 *
 * <p>Making something is the one thing the network does that is not a straight move. It has to find out what
 * on the network knows how to make the thing, decide which of several ways to do it, work out what that needs
 * and whether any of it has to be made first, and then run the result as one or many Operations that may
 * outlive whoever asked. That is a subject of its own, and it used to be a thousand lines down the middle of
 * the machine that owns the network, among the wiring and the readouts.
 *
 * <p>There is one way in for everybody: a terminal, a window and a program all ask the same thing and get the
 * same answer, which is why the choice between a machine recipe, a pipeline and a recursive plan is made here
 * and nowhere else.
 */
final class MainframeCrafts {

    private final MainframeBlockEntity mainframe;

    MainframeCrafts(final MainframeBlockEntity mainframe) {
        this.mainframe = mainframe;
    }

    /** Where the network's Crafting Computers are, which is where any making of anything happens. */
    List<BlockPos> craftingComputers() {
        return positionsOf(true);
    }

    /** Where the network's supercomputers are, which is what lets several crafts run at once. */
    List<BlockPos> supercomputers() {
        return positionsOf(false);
    }

    /**
     * The network's parallel craft-slot capacity from its online supercomputers, as {@code [used, total]}.
     * The Tasks view uses it to show how many crafts can run at once and how many are currently running.
     */
    int[] craftSlots() {
        int used = 0;
        int total = 0;
        for (final BlockPos pos : supercomputers()) {
            if (mainframe.getLevel() != null
                    && Loaded.blockEntity(mainframe.getLevel(), pos) instanceof HbwInterfaceBlockEntity sc
                    && sc.clusterOnline()) {
                total += (int) sc.parallelCrafts();
                used += sc.craftSlotsInUse();
            }
        }
        return new int[] {used, total};
    }

    /** Every bench pattern the network's running Crafting Computers hold that is a recipe of the game. */
    List<CraftingPattern> patterns() {
        final List<CraftingPattern> patterns = new ArrayList<>();
        for (final CraftingComputerBlockEntity cc : runningComputers()) {
            patterns.addAll(cc.romPatterns());
        }
        return BenchRecipes.real(mainframe.getLevel(), patterns);
    }

    /** The plain machine (processing) patterns on the network, for the recursive craft planner. */
    List<ProcessingPattern> processingPatterns() {
        final List<ProcessingPattern> machines = new ArrayList<>();
        for (final NetworkRecipe recipe : machineRecipes()) {
            recipe.proc().ifPresent(machines::add);
        }
        return machines;
    }

    /** Every machine recipe (processing / multi-stage) the network's running Crafting Computers hold. */
    List<NetworkRecipe> machineRecipes() {
        final List<NetworkRecipe> recipes = new ArrayList<>();
        for (final CraftingComputerBlockEntity cc : runningComputers()) {
            recipes.addAll(cc.machineRecipes());
        }
        return recipes;
    }

    /** The network's bench patterns with {@code preferred} first (when it is one of them, or given at all). */
    List<CraftingPattern> patternsPreferring(@Nullable final CraftingPattern preferred) {
        final List<CraftingPattern> all = patterns();
        if (preferred == null) {
            return all;
        }
        final List<CraftingPattern> ordered = new ArrayList<>(all.size() + 1);
        ordered.add(preferred);
        for (final CraftingPattern pattern : all) {
            if (!pattern.equals(preferred)) {
                ordered.add(pattern);
            }
        }
        return ordered;
    }

    /**
     * Every recipe on the network that makes {@code key}, in a stable order: the machine recipes first
     * (processing and multi-stage, in the order the Crafting Interfaces hold them), then each bench pattern with
     * that result. A craft dialog lists these so the player can pick one, and the index into this list is what a
     * craft request names; the list only changes when an interface or a card's ROM does.
     */
    List<NetworkRecipe> recipesFor(final StorageKey key) {
        final List<NetworkRecipe> out = new ArrayList<>();
        for (final NetworkRecipe recipe : machineRecipes()) {
            if (key.equals(recipe.resultKey()) && recipe.usesMachine()) {
                out.add(recipe);
            }
        }
        for (final CraftingPattern pattern : patterns()) {
            if (key.equals(StorageKey.of(pattern.result()))) {
                out.add(NetworkRecipe.ofBench(pattern));
            }
        }
        return out;
    }

    /**
     * Whether anything on the network produces {@code key}: a bench pattern in a card's ROM, or a machine
     * recipe in a Crafting Interface, by its result or by anything else its machine gives (a chip of one class off a
     * Packaging Line), as the planner makes it. The cheap answer a prompt needs at once, before the plan is made.
     */
    boolean anythingMakes(final StorageKey key) {
        for (final CraftingPattern pattern : patterns()) {
            if (key.equals(StorageKey.of(pattern.result()))) {
                return true;
            }
        }
        for (final NetworkRecipe recipe : machineRecipes()) {
            if (key.equals(recipe.resultKey()) || recipe.proc().map(machine -> machine.outputs().stream()
                    .anyMatch(output -> key.equals(output.key()))).orElse(false)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether the network has a multi-stage recipe whose end result is {@code key}, so a caller can offer the
     * player the choice between the pipeline and the flat, recursively-planned path.
     */
    boolean hasMultiStageRecipe(final StorageKey key) {
        for (final NetworkRecipe recipe : machineRecipes()) {
            if (key.equals(recipe.resultKey()) && recipe.multi().isPresent()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Plans and runs a recursive craft of {@code key}, with one extra pattern beside the network's own.
     *
     * <p>The extra one is for a pipeline's bench stage, which carries its own pattern and has to be makeable
     * even where that pattern was never loaded into any card's ROM on the network.
     */
    @Nullable
    NetworkCraftOperation craft(final StorageKey key, final long demand, final boolean partial,
                                final String requesterLabel, @Nullable final CraftingPattern extraPattern) {
        if (!canCraft(demand)) {
            return null;
        }
        final Map<StorageKey, Long> stock = mainframe.networkIndex().planningStock(null);
        /*
         * A cell that accepts a tag is settled here, against what the network holds right now, so the planner
         * and the craft itself only ever see exact items.
         */
        final List<CraftingPattern> patterns = resolvedPatterns(stock);
        final CraftingPattern extra = extraPattern == null ? null
                : BenchRecipes.resolve(mainframe.getLevel(), extraPattern, stock);
        if (extra != null && !patterns.contains(extra)) {
            patterns.add(extra);
        }
        // Machine patterns take part in the plan: an ingredient no bench makes may come out of a machine.
        final CraftPlanning.Planned planned =
                CraftPlanning.plan(key, demand, partial, patterns, processingPatterns(), stock);
        if (planned == null) {
            return null; // nothing on the network makes it, or not enough of it for a full request
        }
        return plannedCraft(key, demand, planned.plan(), requesterLabel, extra);
    }

    /**
     * Runs an already-made plan as a craft. The record keeps the ORIGINAL request: a scaled-down partial run
     * settles as COMPLETED_PARTIAL showing produced vs requested, exactly what the player asked to see.
     */
    @Nullable
    NetworkCraftOperation plannedCraft(final StorageKey key, final long demand, final CraftPlanner.Plan plan,
                                       final String requesterLabel,
                                       @Nullable final CraftingPattern extraPattern) {
        return plannedCraft(key, demand, plan, requesterLabel, extraPattern, CraftRouting.NONE);
    }

    /** The same, carried out the way {@code routing} says: where from, and how much at once. */
    @Nullable
    NetworkCraftOperation plannedCraft(final StorageKey key, final long demand, final CraftPlanner.Plan plan,
                                       final String requesterLabel, @Nullable final CraftingPattern extraPattern,
                                       final CraftRouting routing) {
        return plannedCraft(UUID.randomUUID(), key, demand, plan, requesterLabel, extraPattern, routing);
    }

    /** The same, run under the id {@code id}: that of the order it was asked for as, which it goes on under. */
    @Nullable
    NetworkCraftOperation plannedCraft(final UUID id, final StorageKey key, final long demand,
                                       final CraftPlanner.Plan plan, final String requesterLabel,
                                       @Nullable final CraftingPattern extraPattern, final CraftRouting routing) {
        if (!canCraft(demand) || plan.steps().isEmpty()
                || !(mainframe.getLevel() instanceof ServerLevel serverLevel)) {
            return null;
        }
        final NetworkCraftOperation operation = new NetworkCraftOperation(
                serverLevel, mainframe.networkUuid(), key, demand, plan, mainframe.networkIndex(),
                id, craftingComputers(), supercomputers(),
                requesterLabel, extraPattern, mainframe, routing);
        mainframe.takeOn(operation);
        return operation;
    }

    /**
     * A craft whose plan an engine works out with a planner of its own, on a virtual thread, listed as pending
     * meanwhile. Nothing comes back where nothing on the network makes it at all, or no craft can run here.
     *
     * @param ask     what a quantum computer answers of the search first, or null when none is asked
     * @param capture captures on the server's thread, as the planning starts, what it reads, and gives the planning
     */
    @Nullable
    PendingCraftOperation planAsyncWith(final StorageKey key, final long demand, final boolean partial,
                                        final String label, @Nullable final QuantumAsk ask,
                                        final Supplier<Supplier<CraftPlanning.Routed>> capture,
                                        @Nullable final Consumer<NetworkCraftOperation> delivered) {
        if (!canCraft(demand) || !anythingMakes(key)) {
            return null;
        }
        final PendingCraftOperation pending = new PendingCraftOperation(mainframe, key, demand, partial, label);
        // What was held for the request being made stays the request's own under the craft it becomes.
        mainframe.networkIndex().handLocks().keepSpending(pending.operationId());
        // Short where the engine finds no plan, the core plans on what the federated networks give its orders too.
        final FederatedSupply.Offer offer = FederatedSupply.offer(mainframe);
        if (!offer.isEmpty()) {
            final Map<StorageKey, Long> stock = mainframe.networkIndex().planningStock(pending.operationId());
            final List<CraftingPattern> patterns = resolvedPatterns(stock);
            final List<ProcessingPattern> machines = processingPatterns();
            pending.fallBackOn(new FederatedSupply.Fallback(patterns, machines, stock, offer));
            pending.shareOutBy(BranchPlanner.of(mainframe, patterns, machines, stock));
        }
        mainframe.takeOn(pending);
        final Runnable plan = () -> {
            if (!pending.isDone()) {
                // The engine reads the stock as the order does: what was held for it is there for it to plan on.
                pending.start(mainframe.dispatch(),
                        mainframe.networkIndex().handLocks().spendingAs(pending.operationId(), capture), delivered);
            }
        };
        if (ask == null) {
            plan.run();
        } else {
            ask.thenPlan(() -> !pending.isDone(), plan);
        }
        return pending;
    }

    /** The bench patterns as a plan reads them now: a cell that accepts a tag settled against {@code stock}. */
    List<CraftingPattern> resolvedPatterns(final Map<StorageKey, Long> stock) {
        return BenchRecipes.resolveAll(mainframe.getLevel(), patterns(), stock);
    }

    /**
     * Runs a machine recipe: the dispatcher gives the job a Crafting Interface that holds the pattern, the job feeds
     * that interface's machine and its outputs come back through the Receiving Buses, until {@code demand} of the
     * primary output is produced or the pattern times out.
     *
     * <p>With an {@code io} the step draws from and returns to that instead of the network. A recursive craft
     * passes its own pool there so its machine steps pipeline through the pool, concurrent and race-free,
     * rather than through the shared network.
     */
    @Nullable
    NetworkProcessingOperation machineRun(final ProcessingPattern pattern, final long demand,
                                          final String requesterLabel, @Nullable final ICraftIo io,
                                          @Nullable final StorageKey counted) {
        if (!canCraft(demand) || !(mainframe.getLevel() instanceof ServerLevel serverLevel)) {
            return null;
        }
        final NetworkProcessingOperation operation = new NetworkProcessingOperation(
                serverLevel, mainframe.networkUuid(), pattern, demand, craftingComputers(),
                UUID.randomUUID(), requesterLabel, io, counted);
        mainframe.takeOn(operation);
        return operation;
    }

    /** Runs a multi-stage recipe: an ordered pipeline of bench/processing stages, one at a time. */
    @Nullable
    NetworkMultiStageOperation pipeline(final MultiStagePattern pattern, final long demand,
                                        final String requesterLabel) {
        if (!canCraft(demand)) {
            return null;
        }
        // Bench stages that accept a tag are settled against stock now, the way a plain craft's are.
        final MultiStagePattern resolved =
                BenchRecipes.resolve(mainframe.getLevel(), pattern, mainframe.networkIndex().snapshot());
        if (resolved == null) {
            return null; // a bench stage no recipe of the game agrees with makes nothing
        }
        final NetworkMultiStageOperation operation =
                new NetworkMultiStageOperation(mainframe, resolved, demand, requesterLabel);
        mainframe.takeOn(operation);
        return operation;
    }

    /**
     * The one craft entry point every surface routes a request through, so all of them behave the same.
     *
     * <p>If a machine recipe on the network produces {@code key} directly, that recipe runs, as a processing
     * run or as a pipeline; otherwise a recursive bench-and-machine craft is planned. Where a machine recipe's
     * own inputs are not all in stock, the whole tree runs as one craft with the machine as a step; a tree that does
     * not close fails, saying what raw thing it is short of, or with {@code partial} makes what it can.
     *
     * <p>{@code preferMultiStage} decides which wins where a thing can be made BOTH by a pipeline and by
     * composing the individual step patterns: true runs the pipeline; false lets the recursive planner build
     * the tree from the flat patterns.
     */
    @Nullable
    INetworkOperation request(final StorageKey key, final long demand, final boolean partial,
                              final String label, @Nullable final Runnable onSettle,
                              final boolean preferMultiStage) {
        for (final NetworkRecipe recipe : machineRecipes()) {
            if (!key.equals(recipe.resultKey())) {
                continue;
            }
            if (recipe.proc().isPresent()) {
                final INetworkOperation op = runProcessing(recipe.proc().get(), key, demand, partial, label, false);
                settle(op, onSettle);
                return op;
            }
            if (recipe.multi().isPresent() && preferMultiStage) {
                final NetworkMultiStageOperation op = pipeline(recipe.multi().get(), demand, label);
                if (op != null && onSettle != null) {
                    op.onSettle(onSettle);
                }
                return op;
            }
        }
        /*
         * No machine makes it directly (or a pipeline was declined): plan a recursive bench-and-machine craft.
         * The planning runs off the tick; the request is listed as pending until the plan lands.
         */
        final PendingCraftOperation op = planAsync(key, demand, partial, label, null);
        if (op != null && onSettle != null) {
            op.onSettle(onSettle);
        }
        return op;
    }

    /**
     * The same, with the recipe the player picked out of {@link #recipesFor}.
     *
     * <p>An index nobody offered falls back to choosing for them, which is what a stale window sends.
     */
    @Nullable
    INetworkOperation request(final StorageKey key, final long demand, final boolean partial,
                              final String label, @Nullable final Runnable onSettle, final int recipe) {
        final List<NetworkRecipe> recipes = recipesFor(key);
        if (recipe < 0 || recipe >= recipes.size()) {
            return request(key, demand, partial, label, onSettle, true);
        }
        final NetworkRecipe chosen = recipes.get(recipe);
        final INetworkOperation op;
        if (chosen.proc().isPresent()) {
            op = runProcessing(chosen.proc().get(), key, demand, partial, label, true);
        } else if (chosen.multi().isPresent()) {
            op = pipeline(chosen.multi().get(), demand, label);
        } else {
            op = planAsync(key, demand, partial, label, chosen.bench().orElse(null));
        }
        settle(op, onSettle);
        return op;
    }

    /** Plans a recursive craft on a virtual thread, {@code bench} the only way the result itself is made when given. */
    @Nullable
    PendingCraftOperation planAsync(final StorageKey key, final long demand, final boolean partial,
                                    final String label, @Nullable final CraftingPattern bench) {
        return planAsync(UUID.randomUUID(), key, demand, partial, label, bench, null);
    }

    /**
     * Plans the rest of the order {@code id} again after a restart, as an order is planned, making what it can of it:
     * under the id it always had, which whoever waits for it, pauses it or stops it still knows it by.
     */
    @Nullable
    PendingCraftOperation planAgain(final UUID id, final StorageKey key, final long demand, final String label) {
        return planAsync(id, key, demand, true, label, null, null);
    }

    /**
     * Plans a recursive craft on a virtual thread, under the id {@code id}. Where the player picked how the result
     * itself is made, {@code bench} or {@code machine}, that is the only way the plan makes it; everything under it,
     * and the result where nobody picked, is made the first way that covers it.
     *
     * <p>The request shows at once as a pending craft; when the plan lands, the real craft takes over with the
     * level and the settle callback given meanwhile. Nothing comes back only where nothing on the network makes it
     * at all, or no craft can run here.
     */
    @Nullable
    private PendingCraftOperation planAsync(final UUID id, final StorageKey key, final long demand,
                                            final boolean partial, final String label,
                                            @Nullable final CraftingPattern bench,
                                            @Nullable final ProcessingPattern machine) {
        if (!canCraft(demand) || !anythingMakes(key)) {
            return null;
        }
        final List<ProcessingPattern> machines = CraftPlanning.machinesFor(key, bench, machine, processingPatterns());
        final PendingCraftOperation pending = new PendingCraftOperation(mainframe, key, demand, partial, label, id);
        /*
         * What was held for the request being made is the request's own: it plans on it as on what is free, and goes
         * on spending it under the craft it becomes. Read as missing, it was brought from a federated network again.
         */
        mainframe.networkIndex().handLocks().keepSpending(pending.operationId());
        final Map<StorageKey, Long> stock = mainframe.networkIndex().planningStock(pending.operationId());
        final List<CraftingPattern> patterns = BenchRecipes.resolveAll(mainframe.getLevel(),
                CraftPlanning.benchesFor(key, bench, machine, patterns()), stock);
        pending.fallBackOn(fallback(patterns, machines, stock));
        pending.shareOutBy(BranchPlanner.of(mainframe, patterns, machines, stock));
        mainframe.takeOn(pending);
        final QuantumAsk ask = QuantumAsk.of(mainframe, key, label, patterns, machines);
        if (ask == null) {
            pending.start(mainframe.dispatch(), patterns, machines, stock, null);
            return pending;
        }
        /*
         * A quantum computer has the search first; the plan is then made on what the network holds by that time, the
         * cells that take a tag settled against it anew: what the network had the most of may be gone by then.
         */
        ask.thenPlan(() -> !pending.isDone(), () -> {
            if (!pending.isDone()) {
                final Map<StorageKey, Long> now = mainframe.networkIndex().planningStock(pending.operationId());
                final List<CraftingPattern> settled = BenchRecipes.resolveAll(mainframe.getLevel(),
                        CraftPlanning.benchesFor(key, bench, machine, patterns()), now);
                pending.fallBackOn(fallback(settled, machines, now));
                pending.shareOutBy(BranchPlanner.of(mainframe, settled, machines, now));
                ask.readOver(settled, machines);
                pending.start(mainframe.dispatch(), settled, machines, now, ask);
            }
        });
        return pending;
    }

    /*
     * What a craft that falls short here plans from with what the federated networks give its orders, captured now;
     * none when no network lets this one fill or craft for its orders.
     */
    @Nullable
    private FederatedSupply.Fallback fallback(final List<CraftingPattern> patterns,
                                              final List<ProcessingPattern> machines,
                                              final Map<StorageKey, Long> stock) {
        final FederatedSupply.Offer offer = FederatedSupply.offer(mainframe);
        return offer.isEmpty() ? null : new FederatedSupply.Fallback(patterns, machines, stock, offer);
    }

    /**
     * Runs a processing recipe for {@code demand} of {@code key}: the bare machine run where the network stocks every
     * input the whole demand takes and one machine runs the recipe, else the whole tree as one craft, the machine
     * making the result where the player {@code picked} it. Where more than one machine runs the recipe, the craft
     * shares the runs among them, as it shares any machine step: two Deposition Chambers of one recipe each take half
     * the wafers, where a bare run went to one and left the other idle. So it does where a supercomputer is ready,
     * which puts every Crafting Computer of the network at a craft. A tree that does not close is never cut down
     * to a run of its last step that starves for what nothing makes: it fails saying what raw thing it is short of, or
     * with {@code partial} makes what it can.
     */
    @Nullable
    private INetworkOperation runProcessing(final ProcessingPattern machine, final StorageKey key, final long demand,
                                            final boolean partial, final String label, final boolean picked) {
        if (inputsInStock(machine, demand)) {
            if (!sharedAmongMachines(machine, demand) && craftSlots()[1] == 0) {
                // It counts what was asked for, which may be what the machine gives beside its result, or by chance.
                return machineRun(machine, demand, label, null, key);
            }
            return planAsync(UUID.randomUUID(), key, demand, partial, label, null, machine);
        }
        return planAsync(UUID.randomUUID(), key, demand, partial, label, null, picked ? machine : null);
    }

    /* Whether {@code demand} takes more than one run of {@code machine} and more than one machine runs it. */
    private boolean sharedAmongMachines(final ProcessingPattern machine, final long demand) {
        final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
        final long runs = Sizes.ceilDiv(demand, primary == null ? 1 : Math.max(1, primary.amount()));
        return runs > 1 && mainframe.getLevel() instanceof ServerLevel serverLevel
                && CraftingDispatch.machinesFor(serverLevel, mainframe.craftingComputerPositions(), machine) > 1;
    }

    /**
     * Whether the network currently stocks every input a processing run producing {@code quantity} would use, free of
     * what running operations hold reserved: what another craft reserved is that craft's, and an order counting on it
     * plans to make its own instead.
     */
    private boolean inputsInStock(final ProcessingPattern machine, final long quantity) {
        if (!(mainframe.getLevel() instanceof ServerLevel serverLevel) || mainframe.networkUuid() == null) {
            return true;
        }
        final NetworkStorage storage = NetworkStorage.of(serverLevel, mainframe.networkUuid());
        final ProcessingPattern.ProcessingOutput primary = machine.primaryOutput();
        final long runs = Sizes.ceilDiv(quantity, primary == null ? 1 : Math.max(1, primary.amount()));
        for (final StorageKey key : machine.inputKeys()) {
            if (storage.count(key) - mainframe.networkIndex().reserved(key) < machine.need(key, runs)) {
                return false;
            }
        }
        return true;
    }

    /** Hooks {@code onSettle} onto whichever kind of craft operation came out, when there is one to hook. */
    private static void settle(@Nullable final INetworkOperation op, @Nullable final Runnable onSettle) {
        if (op == null || onSettle == null) {
            return;
        }
        if (op instanceof NetworkCraftOperation craft) {
            craft.onSettle(onSettle);
        } else if (op instanceof NetworkProcessingOperation processing) {
            processing.onSettle(onSettle);
        } else if (op instanceof NetworkMultiStageOperation multi) {
            multi.onSettle(onSettle);
        } else if (op instanceof PendingCraftOperation pending) {
            pending.onSettle(onSettle);
        }
    }

    /**
     * Whether this Mainframe can take a craft on at all.
     *
     * <p>Without a booted system the dispatcher never ticks, so an Operation submitted here would sit forever
     * holding what the caller already took out of the world. Refusing lets a caller give it back.
     */
    private boolean canCraft(final long demand) {
        return mainframe.isRunning() && mainframe.hasOs() && mainframe.getLevel() instanceof ServerLevel
                && mainframe.networkUuid() != null && demand > 0;
    }

    /** The Crafting Computers on the network that are switched on, which are the only ones that can make. */
    private List<CraftingComputerBlockEntity> runningComputers() {
        final List<CraftingComputerBlockEntity> out = new ArrayList<>();
        for (final BlockPos pos : craftingComputers()) {
            if (mainframe.getLevel() != null
                    && Loaded.blockEntity(mainframe.getLevel(), pos) instanceof CraftingComputerBlockEntity cc
                    && cc.isRunning()) {
                out.add(cc);
            }
        }
        return out;
    }

    private List<BlockPos> positionsOf(final boolean craftingComputers) {
        if (mainframe.networkUuid() == null || !(mainframe.getLevel() instanceof ServerLevel serverLevel)) {
            return List.of();
        }
        final NetworkSystem network = NetworkSystem.get(serverLevel);
        final List<BlockPos> positions = new ArrayList<>();
        if (craftingComputers) {
            for (final var node : network.craftingComputersOf(mainframe.networkUuid())) {
                positions.add(BlockPos.of(node.pos()));
            }
        } else {
            for (final var node : network.supercomputersOf(mainframe.networkUuid())) {
                positions.add(BlockPos.of(node.pos()));
            }
        }
        return positions;
    }
}
