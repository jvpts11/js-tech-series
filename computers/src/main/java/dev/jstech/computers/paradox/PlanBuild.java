/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.paradox;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.CraftingWork;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.OrderSpeed;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.engine.ICraftPlanning;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.payload.paradox.ParadoxBuildPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxBuildPayload.Need;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Raw;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Smelt;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Thing;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import org.jetbrains.annotations.Nullable;

/**
 * What making the things a drawing lacks takes, down to what no recipe of the network makes, and the order to make
 * them (computers/docs/design/programs.md). What is short may be smelted first where the network has a furnace to give
 * the recipe to and holds what it is smelted from.
 */
@TextHolder
public final class PlanBuild {

    private final ServerLevel level;
    private final MainframeBlockEntity mainframe;
    private final List<CraftingPattern> benches;
    private final List<ProcessingPattern> machines;
    private final Map<StorageKey, Long> stock;
    private final Map<StorageKey, Long> left;
    private final Map<StorageKey, Long> raw = new LinkedHashMap<>();
    private long work;
    private long machineTicks;

    private static final TextKey ORDERED = TextKey.of("jsc.paradox.build.ordered", "%s crafts are under way");
    private static final TextKey NOTHING = TextKey.of("jsc.paradox.build.nothing",
            "The network has no recipe for any of it");
    private static final TextKey NO_NETWORK = TextKey.of("jsc.paradox.build.no_network",
            "This computer is on no network with a running engine");
    private static final String FURNACE = BuiltInRegistries.ITEM.getKey(Items.FURNACE).toString();
    /* How many times a plan is made again with what it lacked, so what it comes down to is told whole. */
    private static final int TOP_UPS = 3;

    private PlanBuild(final ServerLevel level, final MainframeBlockEntity mainframe) {
        this.level = level;
        this.mainframe = mainframe;
        this.benches = mainframe.networkPatterns();
        this.machines = new ArrayList<>(mainframe.networkProcessingPatterns());
        this.stock = mainframe.networkIndex().snapshot();
        this.left = new HashMap<>(this.stock);
    }

    /** Answers, or carries out, what a drawing asked to have made. */
    public static ParadoxMissingPayload answer(final ServerLevel level, final IComputerTerminalHost host,
                                               @Nullable final MainframeBlockEntity mainframe,
                                               final ParadoxBuildPayload asked) {
        if (mainframe == null || mainframe.networkOperations().planner() == null) {
            return new ParadoxMissingPayload(asked.host(), asked.needs().stream()
                    .map(one -> new Thing(one.item(), one.count(), 0, false)).toList(), List.of(), 0, List.of(), false,
                    NO_NETWORK.text());
        }
        return new PlanBuild(level, mainframe).answer(host, asked);
    }

    private ParadoxMissingPayload answer(final IComputerTerminalHost host, final ParadoxBuildPayload asked) {
        final List<Thing> things = this.plan(asked.needs());
        final List<Smelt> smelts = new ArrayList<>();
        final List<NetworkRecipe> furnace = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> one : this.raw.entrySet()) {
            final ProcessingPattern recipe = one.getValue() > this.stock.getOrDefault(one.getKey(), 0L)
                    ? this.smelting(one.getKey()) : null;
            if (recipe != null) {
                smelts.add(new Smelt(one.getKey().id(), recipe.inputs().getFirst().key().id()));
                furnace.add(NetworkRecipe.ofProcessing(recipe));
            }
        }
        List<Thing> now = things;
        if (asked.smelt() && !furnace.isEmpty()) {
            // Planned again as though the furnaces held it already: what is short then is what that takes.
            furnace.forEach(one -> this.machines.add(one.proc().orElseThrow()));
            this.raw.clear();
            this.left.clear();
            this.left.putAll(this.stock);
            this.work = 0L;
            this.machineTicks = 0L;
            now = this.plan(asked.needs());
        }
        Text said = Text.EMPTY;
        if (asked.really()) {
            final PlanFloor floor = PlanFloor.of(this.level, this.mainframe.networkUuid());
            if (asked.smelt()) {
                furnace.forEach(one -> floor.put(List.of(FURNACE), one, true));
            }
            said = this.order(host, now, asked.deliver());
        }
        final double speed = OrderSpeed.of(this.level, this.mainframe).work();
        final int ticks = speed <= 0.0 ? 0
                : (int) Math.min(Integer.MAX_VALUE, Math.ceil(this.work / speed) + this.machineTicks);
        return new ParadoxMissingPayload(asked.host(), now, this.raw.entrySet().stream()
                .map(one -> new Raw(one.getKey().id(), one.getValue(), this.stock.getOrDefault(one.getKey(), 0L)))
                .toList(), ticks, smelts, asked.really(), said);
    }

    /* Each thing after the ones before it, so none is counted on twice. */
    private List<Thing> plan(final List<Need> needs) {
        final List<Thing> out = new ArrayList<>();
        for (final Need need : needs) {
            final StorageKey key = keyOf(need.item());
            if (key == null) {
                continue;
            }
            final long have = Math.min(need.count(), this.left.getOrDefault(key, 0L));
            this.left.merge(key, -have, Long::sum);
            final long lacks = need.count() - have;
            final boolean made = lacks == 0L || this.take(key, lacks);
            if (!made) {
                this.raw.merge(key, lacks, Long::sum);
            }
            out.add(new Thing(need.item(), need.count(), (int) have, made));
        }
        return out;
    }

    /* Takes what making so much of a thing uses off what is left; false when no recipe makes it. */
    private boolean take(final StorageKey key, final long amount) {
        if (!this.mainframe.anythingMakes(key) && this.machines.stream().noneMatch(one ->
                one.primaryOutput() != null && one.primaryOutput().key().equals(key))) {
            return false;
        }
        final ICraftPlanning planner = this.mainframe.networkOperations().planner();
        final Map<StorageKey, Long> counted = new HashMap<>(this.left);
        // None of the thing itself: what is asked is what making it takes.
        counted.remove(key);
        CraftPlanner.Plan plan = planner.plan(key, amount, this.benches, this.machines, counted);
        for (int pass = 0; pass < TOP_UPS && !plan.feasible() && !plan.missing().isEmpty(); pass++) {
            plan.missing().forEach((lacking, much) -> counted.merge(lacking, much, Long::sum));
            plan = planner.plan(key, amount, this.benches, this.machines, counted);
        }
        plan.rawConsumption().forEach((used, much) -> {
            this.raw.merge(used, much, Long::sum);
            this.left.merge(used, -much, (now, less) -> Math.max(0L, now + less));
        });
        this.work += CraftingWork.of(plan);
        this.machineTicks += plan.steps().stream().filter(CraftPlanner.Step::isMachine)
                .mapToLong(step -> step.machine().timeoutTicks()).sum();
        return true;
    }

    private Text order(final IComputerTerminalHost host, final List<Thing> things, final boolean deliver) {
        int under = 0;
        for (final Thing thing : things) {
            final StorageKey key = keyOf(thing.item());
            final long lacks = thing.need() - thing.have();
            if (key == null) {
                continue;
            }
            if (deliver && thing.have() > 0) {
                this.bring(host, key, thing.have());
            }
            if (lacks <= 0L || !thing.made()) {
                continue;
            }
            final INetworkOperation made = this.mainframe.networkOperations().craft(CraftRequest.of(key, lacks, true,
                    host.originLabel(MoveLabels.TERMINAL), () -> {
                        if (deliver) {
                            this.bring(host, key, lacks);
                        }
                    }));
            under += made == null ? 0 : 1;
        }
        return under == 0 ? NOTHING.text() : ORDERED.with(under);
    }

    private void bring(final IComputerTerminalHost host, final StorageKey key, final long amount) {
        this.mainframe.networkOperations().pull(key, amount, host.localStorage(),
                host.originLabel(MoveLabels.TERMINAL));
    }

    /* A furnace's recipe for a thing, from something the network holds; null for none. */
    @Nullable
    private ProcessingPattern smelting(final StorageKey key) {
        for (final RecipeHolder<SmeltingRecipe> one : this.level.getRecipeManager()
                .getAllRecipesFor(RecipeType.SMELTING)) {
            final ItemStack gives = one.value().getResultItem(this.level.registryAccess());
            if (gives.isEmpty() || !StorageKey.of(gives).equals(key)) {
                continue;
            }
            for (final ItemStack from : one.value().getIngredients().getFirst().getItems()) {
                if (this.stock.getOrDefault(StorageKey.of(from), 0L) > 0L) {
                    return new ProcessingPattern(List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(from),
                            1L)), List.of(new ProcessingPattern.ProcessingOutput(key, gives.getCount(),
                            ProcessingPattern.FULL_CHANCE)), Math.max(ProcessingPattern.DEFAULT_TIMEOUT_TICKS,
                            2 * one.value().getCookingTime()));
                }
            }
        }
        return null;
    }

    @Nullable
    private static StorageKey keyOf(final String item) {
        final ResourceLocation id = ResourceLocation.tryParse(item);
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).map(StorageKey::of).orElse(null);
    }
}
