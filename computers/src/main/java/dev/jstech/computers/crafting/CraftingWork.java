/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.Sizes;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * How much work a recipe is to the Crafting Computer that runs it, at its bench or on a machine it drives
 * (computers/docs/design/autocrafting.md): the items it handles, each weighing what the parts of its era weigh. A
 * later era's parts weigh about as much more as that era's computers are faster, so a computer makes the parts of its
 * own era at about the pace the Vintage's made theirs, and those of the eras before it at once.
 *
 * <p>An item's era is the item tag it carries ({@code jsc:era/vintage} to {@code jsc:era/exa}, the earliest when it
 * carries several), so a pack or another mod says what its own items weigh by tagging them. One with no tag takes the
 * latest era among what it is made of, and weighs as the Vintage's when none of that carries one either.
 */
public final class CraftingWork {

    /** What the server's setting multiplies the weights by when nothing says otherwise. */
    public static final double DEFAULT_SCALE = 1.0;
    /* What handling one item of a recipe of each era weighs, the Vintage's one. */
    private static final EraTable<Integer> WEIGHTS = EraTable.ofFive(1, 12, 250, 1_000, 5_000)
            .from(HardwareEra.EXA, 25_000);
    private static final long LIGHTEST = 1L;
    private static final Map<Era, TagKey<Item>> TAGS = new ConcurrentHashMap<>();
    private static volatile double scale = DEFAULT_SCALE;

    private CraftingWork() {
    }

    /** Sets what the weights are multiplied by; at 0 every recipe weighs as the Vintage's. */
    public static void setScale(final double scale) {
        CraftingWork.scale = Double.isNaN(scale) ? DEFAULT_SCALE : Math.max(0.0, scale);
    }

    /** What handling one item of a recipe of {@code era} weighs, never less than one; one with no era, the least. */
    public static long weightOf(@Nullable final Era era) {
        final Integer weight = era == null ? null : WEIGHTS.get(era);
        return weight == null ? LIGHTEST : Math.max(LIGHTEST, Math.round(weight * scale));
    }

    /** The weight of what a step of a plan handles. */
    public static long weightOf(final CraftPlanner.Step step) {
        final ProcessingPattern machine = step.machine();
        return machine != null ? weightOf(machine) : weightOf(step.pattern());
    }

    /** The weight of what the bench recipe {@code pattern} handles. */
    public static long weightOf(final CraftingPattern pattern) {
        return weightOf(eraOf(List.of(StorageKey.of(pattern.result())), pattern.ingredientTotals().keySet()));
    }

    /** The weight of what the machine recipe {@code pattern} handles, the tools it lends its machine with it. */
    public static long weightOf(final ProcessingPattern pattern) {
        final ProcessingPattern.ProcessingOutput primary = pattern.primaryOutput();
        return weightOf(eraOf(primary == null ? List.of() : List.of(primary.key()), pattern.inputKeys()));
    }

    /** The items one run of {@code step} handles: a bench's full cells, or what a machine is fed, in whole items. */
    public static long itemsPerRun(final CraftPlanner.Step step) {
        final ProcessingPattern machine = step.machine();
        return machine == null ? Math.max(1L, step.pattern().filledCells()) : itemsPerRun(machine);
    }

    /** The items one run of {@code machine} is fed, a bucket of a fluid or a gas counting as one, never below one. */
    public static long itemsPerRun(final ProcessingPattern machine) {
        long weight = 0L;
        for (final ProcessingPattern.ProcessingInput in : machine.inputs()) {
            if (!in.kept()) {
                weight = Sizes.plus(weight, in.key().weight(in.amount()));
            }
        }
        return Math.max(1L, Sizes.ceilDiv(weight, StorageKey.MB_EQ_PER_ITEM));
    }

    /** The work one run of {@code step} is. */
    public static long ofRun(final CraftPlanner.Step step) {
        return Sizes.times(itemsPerRun(step), weightOf(step));
    }

    /** The work the whole of {@code plan} is. */
    public static long of(final CraftPlanner.Plan plan) {
        long work = 0L;
        for (final CraftPlanner.Step step : plan.steps()) {
            work = Sizes.plus(work, Sizes.times(step.runs(), ofRun(step)));
        }
        return work;
    }

    /**
     * The work each thing {@code plan} makes takes for one of it, that of what it is made of with it: a branch's work
     * is that times how many of it there are. What the plan takes from stock is no work.
     */
    public static Map<StorageKey, Double> perPiece(final CraftPlanner.Plan plan) {
        final Map<StorageKey, Long> made = new HashMap<>();
        for (final CraftPlanner.Step step : plan.steps()) {
            made.merge(step.resultKey(), step.produced(), Long::sum);
        }
        final Map<StorageKey, Double> whole = new HashMap<>();
        // The steps stand after the ones that make what they use, so what is under each is known when it is reached.
        for (final CraftPlanner.Step step : plan.steps()) {
            double work = (double) step.runs() * ofRun(step);
            final Map<StorageKey, Long> used = step.machine() != null ? step.machine().ingredientTotals()
                    : step.pattern().ingredientTotals();
            for (final Map.Entry<StorageKey, Long> use : used.entrySet()) {
                final long taken = plan.rawConsumption().getOrDefault(use.getKey(), 0L);
                final long here = made.getOrDefault(use.getKey(), 0L);
                if (here > 0L) {
                    final double madeShare = here / (double) (here + taken);
                    work += (double) use.getValue() * step.runs() * madeShare * whole.getOrDefault(use.getKey(), 0.0);
                }
            }
            whole.merge(step.resultKey(), work / Math.max(1L, made.get(step.resultKey())), Double::sum);
        }
        return whole;
    }

    /** The era of what {@code results} are, by their tags; where they carry none, the latest of {@code ingredients}. */
    @Nullable
    private static Era eraOf(final Collection<StorageKey> results, final Collection<StorageKey> ingredients) {
        for (final StorageKey result : results) {
            final Era era = tagged(result);
            if (era != null) {
                return era;
            }
        }
        Era latest = null;
        for (final StorageKey ingredient : ingredients) {
            final Era era = tagged(ingredient);
            if (era != null && (latest == null || Eras.position(era) > Eras.position(latest))) {
                latest = era;
            }
        }
        return latest;
    }

    /* The earliest era whose tag {@code key} carries; null for a thing with none, or one that is no item. */
    @Nullable
    private static Era tagged(final StorageKey key) {
        if (!key.isItem()) {
            return null;
        }
        for (final Era era : Eras.ordered()) {
            if (key.item().builtInRegistryHolder().is(TAGS.computeIfAbsent(era, CraftingWork::tagOf))) {
                return era;
            }
        }
        return null;
    }

    private static TagKey<Item> tagOf(final Era era) {
        return TagKey.create(Registries.ITEM,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, ComputingContent.eraTag(era)));
    }
}
