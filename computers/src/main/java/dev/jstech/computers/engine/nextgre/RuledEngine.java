/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.nextgre;

import dev.jstech.computers.api.planner.IPlannerRule;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftRouting;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.PendingCraftOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.engine.EngineCapability;
import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.engine.ICraftPlanning;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.util.Loaded;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * An engine another mod brings with a planner of its own (computers/docs/design/api.md): the plans a craft could run
 * on are made and timed as NextgreIQL's are, and the mod's planner says what each costs, or sets it aside. Everything
 * else it is asked it answers as the network always has.
 */
public final class RuledEngine implements INetworkEngine {

    private final EngineDef def;
    private final IPlannerRule planner;

    /* A craft with no hints, which is all an engine of another mod's reads. */
    private static final NextgreStatement PLAIN = new NextgreStatement(false, false, "", List.of());

    public RuledEngine(final EngineDef def, final IPlannerRule planner) {
        this.def = def;
        this.planner = planner;
    }

    @Override
    public EngineDef def() {
        return def;
    }

    @Override
    public IqlEngine.Outcome query(final MainframeBlockEntity core, final IIqlView caller, final String statement,
                                   final int rowLimit) {
        return new IqlEngine(core, caller, rowLimit, def.offers(EngineCapability.PROCEDURES_AND_VIEWS))
                .run(statement);
    }

    @Override
    @Nullable
    public INetworkOperation craft(final MainframeBlockEntity core, final CraftRequest request) {
        // A recipe the player picked, or a pipeline the asker wants, is the player's plan, not the engine's.
        if (request.recipe() != CraftRequest.ANY_RECIPE
                || request.preferMultiStage() && core.hasMultiStageRecipe(request.key())
                || !(core.getLevel() instanceof ServerLevel level) || core.networkUuid() == null) {
            return INetworkEngine.super.craft(core, request);
        }
        final World world = World.of(level, core);
        final NextgrePlanner.Inputs in = inputs(world, request.key(), request.demand(), request.partial(),
                world.patterns(), world.machines(), world.stock());
        final PendingCraftOperation pending = core.submitEnginePlannedCraft(request.key(), request.demand(),
                request.partial(), request.label(), null, () -> () -> {
                    final NextgrePlanner.Candidate best = NextgrePlanner.weigh(in).best();
                    return best == null ? CraftPlanning.Routed.none(CraftPlanning.lacking(in.key(), in.quantity(),
                                    in.patterns(), in.machines(), in.stock()))
                            : new CraftPlanning.Routed(new CraftPlanning.Planned(best.plan(), best.target()),
                                    best.routing());
                }, null);
        if (pending != null && request.onSettle() != null) {
            pending.onSettle(request.onSettle());
        }
        return pending;
    }

    @Override
    public ICraftPlanning planner(final MainframeBlockEntity core) {
        if (!(core.getLevel() instanceof ServerLevel level) || core.networkUuid() == null) {
            return planner();
        }
        // Read once here, on the server's thread: a preview is weighed on a virtual thread, which reads no world.
        final World world = World.of(level, core);
        return new ICraftPlanning() {

            @Override
            public CraftPlanner.Plan plan(final StorageKey key, final long quantity,
                                          final List<CraftingPattern> patterns,
                                          final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock) {
                final NextgrePlanner.Candidate best = NextgrePlanner.weigh(inputs(world, key, quantity, false,
                        patterns, machines, stock)).best();
                return best != null ? best.plan()
                        : ICraftPlanning.REFERENCE.plan(key, quantity, patterns, machines, stock);
            }

            @Override
            public long maxFeasible(final StorageKey key, final long quantity, final List<CraftingPattern> patterns,
                                    final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock) {
                final NextgrePlanner.Candidate best = NextgrePlanner.weigh(inputs(world, key, quantity, true,
                        patterns, machines, stock)).best();
                return best != null ? best.target()
                        : ICraftPlanning.REFERENCE.maxFeasible(key, quantity, patterns, machines, stock);
            }
        };
    }

    private NextgrePlanner.Inputs inputs(final World world, final StorageKey key, final long quantity,
                                         final boolean partial, final List<CraftingPattern> patterns,
                                         final List<ProcessingPattern> machines, final Map<StorageKey, Long> stock) {
        return new NextgrePlanner.Inputs(key, quantity, partial, patterns, machines, stock, world.sources(),
                world.benchSpeed(), world.lanes(), Map.of(), Set.of(), PLAIN, CraftRouting.NONE, List.of(planner),
                List.of(), List.of());
    }

    /** What a weighing reads of the network, taken on the server's thread. */
    private record World(List<CraftingPattern> patterns, List<ProcessingPattern> machines,
                         Map<StorageKey, Long> stock, Map<StorageKey, List<NextgrePlanner.Source>> sources,
                         long benchSpeed, int lanes) {

        private static World of(final ServerLevel level, final MainframeBlockEntity core) {
            final Map<StorageKey, Long> stock = core.networkIndex().snapshot();
            final List<CraftingPattern> patterns = core.resolvedNetworkPatterns(stock);
            final List<ProcessingPattern> machines = core.networkProcessingPatterns();
            final Set<StorageKey> used = new HashSet<>();
            patterns.forEach(pattern -> used.addAll(pattern.ingredientTotals().keySet()));
            machines.forEach(machine -> used.addAll(machine.ingredientTotals().keySet()));
            final Map<StorageKey, List<NextgrePlanner.Source>> sources = new HashMap<>();
            for (final StorageKey ingredient : used) {
                sources.put(ingredient, NextgreEngine.sourcesOf(level, core, ingredient));
            }
            long benchSpeed = 0L;
            int lanes = 0;
            for (final BlockPos pos : core.craftingComputerPositions()) {
                if (Loaded.blockEntity(level, pos) instanceof CraftingComputerBlockEntity bench && bench.canCraft()) {
                    benchSpeed += bench.craftingThroughput();
                    lanes += bench.craftingThreads();
                }
            }
            return new World(patterns, machines, stock, sources, benchSpeed, lanes);
        }
    }
}
