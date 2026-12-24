/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.crafting;

import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.crafting.RecipeChoice;
import dev.jstech.computers.engine.ICraftPlanning;
import dev.jstech.computers.operation.payload.CraftPlanPayload;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.Sizes;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The arithmetic of a craft plan: the recipe choices, how many runs a machine recipe needs, what it yields and how
 * long it takes.
 */
public final class CraftPlanMath {

    private CraftPlanMath() {
    }

    /**
     * Every recipe that makes {@code key}, described for the craft dialog's cards: name, kind, machines, stages,
     * time, and the direct inputs for {@code quantity} against the stock, with whether each input that is
     * short can be crafted by something else on the network. Planned the way the network's engine plans.
     */
    static List<RecipeChoice> recipeChoices(
            final ServerLevel level, final MainframeBlockEntity mainframe, final ICraftPlanning planner,
            final List<NetworkRecipe> recipes, final StorageKey key,
            final long quantity, final List<ProcessingPattern> machines,
            final Map<StorageKey, Long> stock) {
        final List<RecipeChoice> out = new ArrayList<>();
        for (final var recipe : recipes) {
            if (out.size() >= CraftPlanPayload.MAX_OPTIONS) {
                break;
            }
            final String kind;
            final List<Text> machineNames = new ArrayList<>();
            final List<CraftPlanPayload.Row> rows;
            final int estimate;
            final int stages;
            boolean feasible;
            if (recipe.usesMachine()) {
                final MachinePlan plan = planMachineRecipe(recipe, quantity, stock);
                if (plan == null) {
                    /*
                     * Still a card, one that cannot deliver: a card left out would shift every card after it, and the
                     * one the player picks would run another recipe than the one it shows.
                     */
                    out.add(new RecipeChoice(recipe.displayText(), recipe.proc().isPresent()
                            ? RecipeChoice.KIND_PROCESSING : RecipeChoice.KIND_MULTI_STAGE, List.of(), 1, 0,
                            List.of(), false));
                    continue;
                }
                rows = plan.rows();
                estimate = plan.estimateTicks();
                stages = plan.stages();
                feasible = plan.feasible();
                if (recipe.proc().isPresent()) {
                    kind = RecipeChoice.KIND_PROCESSING;
                    machineNames.add(RecipeChoice.MACHINE.text());
                } else {
                    kind = RecipeChoice.KIND_MULTI_STAGE;
                    for (final var stage : recipe.multi().get().stages()) {
                        machineNames.add(stage.proc().isPresent()
                                ? RecipeChoice.MACHINE.text() : RecipeChoice.BENCH.text());
                    }
                }
            } else {
                kind = RecipeChoice.KIND_BENCH;
                final CraftingPattern bench = recipe.bench().get();
                final long runs = Sizes.ceilDiv(quantity, Math.max(1, bench.result().getCount()));
                rows = new ArrayList<>();
                for (final var in : BenchRecipes.needed(bench, runs).entrySet()) {
                    rows.add(new CraftPlanPayload.Row(in.getKey(), in.getValue(),
                            Math.min(stock.getOrDefault(in.getKey(), 0L), in.getValue())));
                }
                // Planned the way a craft of this card is, with this pattern the only one making the result.
                final var plan = planner.plan(key, quantity,
                        CraftPlanning.benchesFor(key, bench, null, mainframe.networkPatterns()),
                        CraftPlanning.machinesFor(key, bench, null, machines), stock);
                estimate = estimateTicks(level, mainframe, plan);
                stages = Math.max(1, plan.steps().size());
                feasible = plan.feasible();
            }
            final List<RecipeChoice.Input> inputs = new ArrayList<>();
            boolean shortCraftable = true;
            for (final CraftPlanPayload.Row row : rows) {
                if (inputs.size() >= CraftPlanPayload.MAX_INPUTS) {
                    break;
                }
                final StorageKey inputKey = row.key();
                final boolean craftable = mainframe.anythingMakes(inputKey);
                if (!row.satisfied() && !craftable) {
                    shortCraftable = false;
                }
                inputs.add(new RecipeChoice.Input(GameText.of(row.name()), row.need(),
                        stock.getOrDefault(inputKey, 0L), craftable));
            }
            // A processing run whose short inputs something makes runs as one tree, so it is feasible after all.
            if (!feasible && recipe.proc().isPresent() && shortCraftable) {
                final ProcessingPattern proc = recipe.proc().get();
                feasible = planner.plan(key, quantity,
                        CraftPlanning.benchesFor(key, null, proc, mainframe.networkPatterns()),
                        CraftPlanning.machinesFor(key, null, proc, machines), stock).feasible();
            }
            out.add(new RecipeChoice(recipe.displayText(), kind, machineNames, stages,
                    estimate, inputs, feasible));
        }
        return out;
    }

    /** A plan preview: the raw-ingredient rows (need vs have), whether it is feasible, and how many are. */
    record PlanPreview(CraftPlanner.Plan plan,
                       List<CraftPlanPayload.Row> rows, boolean feasible, long maxFeasible) {
    }

    /** Plans {@code quantity} of {@code key} the engine's way and shapes the dialog's rows; pure over its inputs. */
    static PlanPreview planPreview(final ICraftPlanning planner, final StorageKey key, final long quantity,
                                   final List<CraftingPattern> patterns,
                                   final List<ProcessingPattern> machines,
                                   final Map<StorageKey, Long> stock) {
        final var plan = planner.plan(key, quantity, patterns, machines, stock);
        // Raw-ingredient rows: total needed (consumed + still missing) vs what the network has.
        final Map<StorageKey, Long> need = new LinkedHashMap<>(plan.rawConsumption());
        plan.missing().forEach((k, v) -> need.merge(k, v, Long::sum));
        final List<CraftPlanPayload.Row> rows = new ArrayList<>();
        for (final var entry : need.entrySet()) {
            if (rows.size() >= CraftPlanPayload.MAX_ROWS) {
                break;
            }
            // A fluid, a chemical or matter is a row as an item is: the key names it and counts its stock.
            rows.add(new CraftPlanPayload.Row(entry.getKey(), entry.getValue(),
                    Math.min(stock.getOrDefault(entry.getKey(), 0L), entry.getValue())));
        }
        final boolean feasible = plan.feasible();
        final long maxFeasible = feasible ? quantity
                : planner.maxFeasible(key, quantity, patterns, machines, stock);
        return new PlanPreview(plan, List.copyOf(rows), feasible, maxFeasible);
    }

    /**
     * The same, as the order itself will be made: on the network's stock and what the networks it is federated with,
     * and another mod's joined to it, hold and let it fill its orders from; and, where that is still short, on what
     * they make for its orders. A plan that only another network makes whole is shown whole, as the order goes through.
     */
    static PlanPreview planPreview(final ICraftPlanning planner, final StorageKey key, final long quantity,
                                   final List<CraftingPattern> patterns, final List<ProcessingPattern> machines,
                                   final Map<StorageKey, Long> stock, final FederatedSupply.Offer offer) {
        final PlanPreview reached = planPreview(planner, key, quantity, patterns, machines,
                FederatedSupply.withHoldings(stock, offer));
        if (reached.feasible() || offer.isEmpty()) {
            return reached;
        }
        final FederatedSupply.Supplied supplied = FederatedSupply.plan(key, quantity, patterns, machines, stock, offer);
        if (supplied == null) {
            return reached;
        }
        final Map<StorageKey, Long> brought = new HashMap<>(stock);
        for (final FederatedSupply.Import in : supplied.imports()) {
            brought.merge(in.key(), in.amount(), Long::sum);
        }
        final CraftPlanner.Plan plan = supplied.planned().plan();
        final List<CraftPlanPayload.Row> rows = new ArrayList<>();
        for (final var entry : plan.rawConsumption().entrySet()) {
            if (rows.size() >= CraftPlanPayload.MAX_ROWS) {
                break;
            }
            rows.add(new CraftPlanPayload.Row(entry.getKey(), entry.getValue(),
                    Math.min(brought.getOrDefault(entry.getKey(), 0L), entry.getValue())));
        }
        return new PlanPreview(plan, List.copyOf(rows), true, quantity);
    }

    static int estimateTicks(final ServerLevel level, final MainframeBlockEntity mainframe,
                             final CraftPlanner.Plan plan) {
        long units = 0;
        long machineTicks = 0;
        for (final var step : plan.steps()) {
            units = Sizes.plus(units, Sizes.times(step.runs(), step.unitsPerRun()));
            if (step.isMachine()) {
                machineTicks += step.machine().timeoutTicks();
            }
        }
        long rate = 0;
        for (final BlockPos pos : mainframe.craftingComputerPositions()) {
            if (Loaded.blockEntity(level, pos)
                    instanceof CraftingComputerBlockEntity cc
                    && cc.canCraft()) {
                rate = Math.max(rate, cc.craftingThroughput());
            }
        }
        if (rate <= 0) {
            return 0;
        }
        // A plan too large to finish in a number of ticks the count holds reads as the longest it can say.
        return (int) Math.min(Integer.MAX_VALUE, Math.max(1L, Sizes.plus(Sizes.ceilDiv(units, rate), machineTicks)));
    }

    /** A machine recipe's plan for the request popup: direct rows (need vs have), feasibility, max, estimate, stages. */
    record MachinePlan(List<CraftPlanPayload.Row> rows, boolean feasible, long maxFeasible,
                       int estimateTicks, boolean plainMachine, int stages) {
    }

    /**
     * Plans {@code quantity} of a machine-made result from the direct inputs of its recipe: a processing
     * pattern's inputs over the runs its primary output needs, or a multi-stage pipeline's FIRST stage inputs
     * over that stage's demand (later stages consume what earlier ones make). Returns null when the recipe is a
     * bench one or an empty pipeline, so the bench planner handles it.
     */
    @Nullable
    static MachinePlan planMachineRecipe(final NetworkRecipe recipe,
                                         final long quantity, final Map<StorageKey, Long> stock) {
        final ProcessingPattern first;
        final long firstDemand;
        int estimate;
        final int stages;
        if (recipe.proc().isPresent()) {
            first = recipe.proc().get();
            firstDemand = quantity;
            estimate = first.timeoutTicks();
            stages = 1;
        } else if (recipe.multi().isPresent() && !recipe.multi().get().stages().isEmpty()) {
            final var multi = recipe.multi().get();
            final long[] demands = multi.stageDemands(quantity);
            final var stage = multi.stages().get(0);
            firstDemand = demands[0];
            estimate = 0;
            stages = multi.stages().size();
            for (final var s : multi.stages()) {
                estimate += s.proc().map(ProcessingPattern
                        ::timeoutTicks).orElse(20);
            }
            if (stage.proc().isPresent()) {
                first = stage.proc().get();
            } else {
                // A bench-first pipeline: its raw inputs are the bench pattern's ingredients per run.
                final var bench = stage.bench().get();
                final long runs = Sizes.ceilDiv(firstDemand, Math.max(1, bench.result().getCount()));
                final List<CraftPlanPayload.Row> rows = new ArrayList<>();
                long maxRuns = Long.MAX_VALUE;
                final Map<StorageKey, Long> needed = BenchRecipes.needed(bench, runs);
                for (final var in : bench.ingredientTotals().entrySet()) {
                    final long need = needed.get(in.getKey());
                    final long have = stock.getOrDefault(in.getKey(), 0L);
                    final long covered = have / Math.max(1, in.getValue());
                    // A mould that stays in the grid is good for every run once there is one.
                    maxRuns = Math.min(maxRuns, have >= need ? Math.max(runs, covered) : covered);
                    rows.add(new CraftPlanPayload.Row(in.getKey(), need, Math.min(have, need)));
                }
                final long maxFirst = maxRuns == Long.MAX_VALUE ? 0 : maxRuns * bench.result().getCount();
                return new MachinePlan(List.copyOf(rows), maxFirst >= firstDemand,
                        Math.min(quantity, forwardYield(multi, maxFirst)), estimate, false, stages);
            }
        } else {
            return null;
        }
        final var primary = first.primaryOutput();
        final long perRun = primary == null ? 1 : Math.max(1, primary.amount());
        final long runs = Sizes.ceilDiv(firstDemand, perRun);
        final List<CraftPlanPayload.Row> rows = new ArrayList<>();
        long maxRuns = Long.MAX_VALUE;
        for (final var in : first.inputs()) {
            final long need = in.need(runs);
            final long have = stock.getOrDefault(in.key(), 0L);
            // A kept input lasts several runs, so what is held covers that many more of them.
            maxRuns = Math.min(maxRuns, Sizes.times(have / Math.max(1, in.amount()), in.lasts()));
            rows.add(new CraftPlanPayload.Row(in.key(), need, Math.min(have, need)));
        }
        final long maxFirst = maxRuns == Long.MAX_VALUE ? 0 : maxRuns * perRun;
        final long maxFinal = recipe.multi().isPresent()
                ? forwardYield(recipe.multi().get(), maxFirst) : maxFirst;
        return new MachinePlan(List.copyOf(rows), maxFirst >= firstDemand,
                Math.min(quantity, maxFinal), estimate, recipe.proc().isPresent(), stages);
    }

    /** How much of the final result a pipeline yields when its first stage produces {@code firstOutput}. */
    private static long forwardYield(final MultiStagePattern multi,
                                     final long firstOutput) {
        // Walk the stage demands for one unit of final result to get each stage's output per final unit.
        final long[] perUnit = multi.stageDemands(1);
        return perUnit.length == 0 || perUnit[0] <= 0 ? firstOutput : firstOutput / perUnit[0];
    }
}
