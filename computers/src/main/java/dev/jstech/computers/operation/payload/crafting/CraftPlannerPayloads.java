/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.crafting;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.CraftPlannerApp;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.ICraftPlanning;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CraftPlanPayload;
import dev.jstech.computers.operation.payload.CraftPlannerPayload;
import dev.jstech.computers.operation.payload.RequestCraftPlannerPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static dev.jstech.computers.operation.payload.crafting.CraftingPayloads.dispatchCraftCatalog;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

/**
 * The Craft Planner's payloads: the tree of what a craft needs, step by step.
 */
public final class CraftPlannerPayloads {

    /* How many times a short plan is planned again with what it still lacks before it is drawn as it stands. */
    private static final int TOP_UP_PASSES = 3;

    private CraftPlannerPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestCraftPlannerPayload.TYPE, RequestCraftPlannerPayload.STREAM_CODEC,
                ComputerAccess.machine(RequestCraftPlannerPayload::host), CraftPlannerPayloads::handleRequestCraftPlanner);
        registrar.playToClient(CraftPlannerPayload.TYPE, CraftPlannerPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(CraftPlannerPayloads::handleCraftPlanner));
    }

    private static void handleRequestCraftPlanner(final RequestCraftPlannerPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        final var host = niHost(player, level, payload.host(), payload.monitorPos());
        if (host == null) {
            return;
        }
        // A computer on no network is told it has nothing to craft, rather than left waiting for an answer.
        if (payload.target().isEmpty()) {
            dispatchCraftCatalog(player, host.networkUuid(), level);
        } else {
            PacketDistributor.sendToPlayer(player, collectCraftPlanner(level, host.networkUuid(),
                    payload.target().get(), Math.max(1, payload.quantity())));
        }
    }

    private static void handleCraftPlanner(final CraftPlannerPayload payload, final Player player) {
        CraftPlannerApp.accept(payload);
    }

    /** Runs the recursive planner for the Craft Planner: feasibility, the ordered stages, and the raw bill. */
    private static CraftPlannerPayload collectCraftPlanner(final ServerLevel level, final @Nullable NetworkUuid net,
                                                           final StorageKey key, final long quantity) {
        final MainframeBlockEntity mf = net == null ? null : resolveMainframe(level, net);
        // A craft's plan is the network's engine's to make: with none running there is nothing to show.
        final ICraftPlanning planner = mf == null ? null : mf.networkOperations().planner();
        if (planner == null) {
            return new CraftPlannerPayload(key, quantity, false, false, 0L, 0L, List.of(), List.of(), List.of());
        }
        final var patterns = mf.networkPatterns();
        final var machines = mf.networkProcessingPatterns();
        // What the order may draw on: the network's stock, and what the networks federated with it hold for its orders.
        final Map<StorageKey, Long> stock = FederatedSupply.withHoldings(mf.networkIndex().snapshot(),
                FederatedSupply.offer(mf));
        final var plan = planner.plan(key, quantity, patterns, machines, stock);
        final var whole = wholePlan(planner, plan, key, quantity, patterns, machines, stock);
        if (whole.steps().isEmpty()) {
            return new CraftPlannerPayload(key, quantity, false, false, 0L, 0L, List.of(), List.of(), List.of());
        }
        final long maxFeasible = planner.maxFeasible(key, quantity, patterns, machines, stock);
        final List<CraftPlannerPayload.Stage> stages = new ArrayList<>();
        for (final var step : whole.steps()) {
            if (stages.size() >= CraftPlannerPayload.MAX_STAGES) {
                break;
            }
            stages.add(new CraftPlannerPayload.Stage(step.resultText(), step.isMachine(), step.runs(),
                    step.produced()));
        }
        final List<CraftPlanPayload.Row> ingredients = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> e : whole.rawConsumption().entrySet()) {
            if (ingredients.size() >= CraftPlannerPayload.MAX_INGREDIENTS) {
                break;
            }
            ingredients.add(new CraftPlanPayload.Row(e.getKey(), e.getValue(),
                    stock.getOrDefault(e.getKey(), 0L)));
        }
        final List<CraftPlannerPayload.TreeNode> tree = new ArrayList<>();
        treeWalk(key, Math.max(1, quantity), 0, patterns, machines, tree, new HashSet<>());
        return new CraftPlannerPayload(key, quantity, true, plan.feasible(), plan.produced(),
                maxFeasible, stages, ingredients, tree);
    }

    /*
     * The plan drawn whole: one the stock falls short of is planned again as if the network held the raw materials it
     * lacks, so each stage shows all its runs and each ingredient what the plan needs against what the network holds.
     * A raw material is one no pattern on the network makes; a short part the network makes is planned, not stocked.
     */
    private static CraftPlanner.Plan wholePlan(final ICraftPlanning planner, final CraftPlanner.Plan plan,
                                               final StorageKey key, final long quantity,
                                               final List<CraftingPattern> patterns,
                                               final List<ProcessingPattern> machines,
                                               final Map<StorageKey, Long> stock) {
        CraftPlanner.Plan whole = plan;
        final Map<StorageKey, Long> topped = new HashMap<>(stock);
        for (int pass = 0; pass < TOP_UP_PASSES && !whole.feasible(); pass++) {
            boolean added = false;
            for (final Map.Entry<StorageKey, Long> lacking : whole.missing().entrySet()) {
                if (!lacking.getKey().equals(key) && !makes(lacking.getKey(), patterns, machines)) {
                    topped.merge(lacking.getKey(), lacking.getValue(), Long::sum);
                    added = true;
                }
            }
            if (!added) {
                break;
            }
            whole = planner.plan(key, quantity, patterns, machines, topped);
        }
        return whole;
    }

    /* Whether a bench or a machine pattern on the network makes {@code key}. */
    private static boolean makes(final StorageKey key, final List<CraftingPattern> patterns,
                                 final List<ProcessingPattern> machines) {
        for (final CraftingPattern pattern : patterns) {
            if (StorageKey.of(pattern.result()).equals(key)) {
                return true;
            }
        }
        for (final ProcessingPattern machine : machines) {
            final var output = machine.primaryOutput();
            if (output != null && output.key().equals(key)) {
                return true;
            }
        }
        return false;
    }

    /** Recursively expands one recipe path (crafting preferred, then a machine) into a pre-order tree. */
    private static void treeWalk(final StorageKey key, final long need, final int depth,
            final List<CraftingPattern> patterns,
            final List<ProcessingPattern> machines,
            final List<CraftPlannerPayload.TreeNode> out, final Set<StorageKey> visiting) {
        if (out.size() >= CraftPlannerPayload.MAX_TREE || depth > 6) {
            return;
        }
        Map<StorageKey, Long> inputs = null;
        ProcessingPattern machine = null;
        long perRun = 1;
        for (final var cp : patterns) {
            if (StorageKey.of(cp.result()).equals(key)) {
                inputs = cp.ingredientTotals();
                perRun = Math.max(1, cp.result().getCount());
                break;
            }
        }
        if (inputs == null) {
            for (final var pp : machines) {
                final var o = pp.primaryOutput();
                if (o != null && o.key().equals(key)) {
                    machine = pp;
                    inputs = pp.ingredientTotals();
                    perRun = Math.max(1, o.amount());
                    break;
                }
            }
        }
        final boolean craftable = inputs != null;
        // By its key: a liquid or gas ingredient has no item stack, and an empty one cannot be sent.
        out.add(new CraftPlannerPayload.TreeNode(depth, key, need, craftable));
        if (!craftable || !visiting.add(key)) {
            return;
        }
        final long runs = Math.max(1, Sizes.ceilDiv(need, perRun));
        for (final Map.Entry<StorageKey, Long> e : inputs.entrySet()) {
            // A machine's kept input is needed only once for every few runs it lasts.
            final long under = machine != null ? machine.need(e.getKey(), runs) : Sizes.times(e.getValue(), runs);
            treeWalk(e.getKey(), under, depth + 1, patterns, machines, out, visiting);
        }
        visiting.remove(key);
    }
}
