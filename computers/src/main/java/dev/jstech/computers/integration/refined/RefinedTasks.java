/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.refined;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.refinedmods.refinedstorage.api.autocrafting.Ingredient;
import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.PatternLayout;
import com.refinedmods.refinedstorage.api.autocrafting.PatternType;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskId;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskSnapshot;
import com.refinedmods.refinedstorage.api.autocrafting.task.TaskState;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.resource.list.MutableResourceList;
import com.refinedmods.refinedstorage.api.resource.list.MutableResourceListImpl;
import com.refinedmods.refinedstorage.api.resource.list.ResourceList;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.storage.PlayerActor;
import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * How a Refined Computational Interface keeps the Refined Storage crafting tasks that run through it across a save:
 * a task asked of our network lives in the interface's node, and the items it holds would be lost with it. Each task
 * is written as Refined Storage describes it, every pattern and every count it holds; what only its window shows (the
 * name of the last place it sent to) is left out.
 */
final class RefinedTasks {

    private static final Codec<ResourceKey> KEY = ResourceCodecs.CODEC.xmap(key -> key,
            key -> (PlatformResourceKey) key);
    private static final Codec<Counted> COUNTED = RecordCodecBuilder.create(i -> i.group(
            KEY.fieldOf("Key").forGetter(Counted::key),
            Codec.LONG.fieldOf("Amount").forGetter(Counted::amount)
    ).apply(i, Counted::new));
    private static final Codec<ResourceList> LIST = COUNTED.listOf().xmap(RefinedTasks::list,
            RefinedTasks::listed);
    private static final Codec<Map<ResourceKey, Long>> AMOUNTS = COUNTED.listOf().xmap(RefinedTasks::amounts,
            RefinedTasks::counted);
    private static final Codec<Ingredient> INGREDIENT = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("Amount").forGetter(Ingredient::amount),
            KEY.listOf().fieldOf("Inputs").forGetter(Ingredient::inputs)
    ).apply(i, Ingredient::new));
    private static final Codec<PatternLayout> LAYOUT = RecordCodecBuilder.create(i -> i.group(
            INGREDIENT.listOf().fieldOf("Ingredients").forGetter(PatternLayout::ingredients),
            ResourceCodecs.AMOUNT_CODEC.listOf().fieldOf("Outputs").forGetter(PatternLayout::outputs),
            ResourceCodecs.AMOUNT_CODEC.listOf().fieldOf("Byproducts").forGetter(PatternLayout::byproducts),
            Codec.STRING.xmap(PatternType::valueOf, PatternType::name).fieldOf("Type").forGetter(PatternLayout::type)
    ).apply(i, PatternLayout::new));
    private static final Codec<Pattern> PATTERN = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.fieldOf("Id").forGetter(Pattern::id),
            LAYOUT.fieldOf("Layout").forGetter(Pattern::layout)
    ).apply(i, Pattern::new));
    private static final Codec<TaskSnapshot.InternalPatternSnapshot> INTERNAL = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("Original").forGetter(TaskSnapshot.InternalPatternSnapshot::originalIterationsRemaining),
            Codec.LONG.fieldOf("Remaining").forGetter(TaskSnapshot.InternalPatternSnapshot::iterationsRemaining)
    ).apply(i, TaskSnapshot.InternalPatternSnapshot::new));
    private static final Codec<ExternalPatternSink.Result> SINK_RESULT = Codec.STRING.xmap(
            ExternalPatternSink.Result::valueOf, ExternalPatternSink.Result::name);
    private static final Codec<TaskSnapshot.ExternalPatternSnapshot> EXTERNAL = RecordCodecBuilder.create(i -> i.group(
            LIST.fieldOf("Expected").forGetter(TaskSnapshot.ExternalPatternSnapshot::expectedOutputs),
            LIST.fieldOf("Simulated").forGetter(TaskSnapshot.ExternalPatternSnapshot::simulatedIterationInputs),
            Codec.LONG.fieldOf("Original")
                    .forGetter(TaskSnapshot.ExternalPatternSnapshot::originalIterationsToSendToSink),
            Codec.LONG.fieldOf("ToSend").forGetter(TaskSnapshot.ExternalPatternSnapshot::iterationsToSendToSink),
            Codec.LONG.fieldOf("Received").forGetter(TaskSnapshot.ExternalPatternSnapshot::iterationsReceived),
            Codec.BOOL.fieldOf("Intercepted")
                    .forGetter(TaskSnapshot.ExternalPatternSnapshot::interceptedAnythingSinceLastStep),
            SINK_RESULT.optionalFieldOf("LastResult")
                    .forGetter(external -> Optional.ofNullable(external.lastSinkResult()))
    ).apply(i, (expected, simulated, original, toSend, received, intercepted, last) ->
            new TaskSnapshot.ExternalPatternSnapshot(expected, simulated, original, toSend, received, intercepted,
                    last.orElse(null), null)));
    private static final Codec<Slot> SLOT = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("Index").forGetter(Slot::index),
            AMOUNTS.fieldOf("Amounts").forGetter(Slot::amounts)
    ).apply(i, Slot::new));
    private static final Codec<TaskSnapshot.PatternSnapshot> STEP = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.fieldOf("Root").forGetter(TaskSnapshot.PatternSnapshot::root),
            PATTERN.fieldOf("Pattern").forGetter(TaskSnapshot.PatternSnapshot::pattern),
            SLOT.listOf().xmap(RefinedTasks::bySlot, RefinedTasks::slots).fieldOf("Ingredients")
                    .forGetter(TaskSnapshot.PatternSnapshot::ingredients),
            INTERNAL.optionalFieldOf("Internal").forGetter(step -> Optional.ofNullable(step.internalPattern())),
            EXTERNAL.optionalFieldOf("External").forGetter(step -> Optional.ofNullable(step.externalPattern()))
    ).apply(i, (root, pattern, ingredients, internal, external) -> new TaskSnapshot.PatternSnapshot(root, pattern,
            ingredients, internal.orElse(null), external.orElse(null))));
    private static final Codec<TaskSnapshot> TASK = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.xmap(TaskId::new, TaskId::id).fieldOf("Id").forGetter(TaskSnapshot::id),
            KEY.fieldOf("Resource").forGetter(TaskSnapshot::resource),
            Codec.LONG.fieldOf("Amount").forGetter(TaskSnapshot::amount),
            Codec.STRING.optionalFieldOf("Player").forGetter(task -> task.actor() instanceof PlayerActor player
                    ? Optional.of(player.name()) : Optional.empty()),
            Codec.BOOL.fieldOf("Notify").forGetter(TaskSnapshot::notifyActor),
            Codec.LONG.fieldOf("Started").forGetter(TaskSnapshot::startTime),
            STEP.listOf().xmap(RefinedTasks::steps, steps -> List.copyOf(steps.values())).fieldOf("Steps")
                    .forGetter(TaskSnapshot::patterns),
            STEP.listOf().fieldOf("Completed").forGetter(TaskSnapshot::completedPatterns),
            LIST.fieldOf("Required").forGetter(TaskSnapshot::initialRequirements),
            LIST.fieldOf("Held").forGetter(TaskSnapshot::internalStorage),
            Codec.STRING.xmap(TaskState::valueOf, TaskState::name).fieldOf("State").forGetter(TaskSnapshot::state),
            Codec.BOOL.fieldOf("Cancelled").forGetter(TaskSnapshot::cancelled)
    ).apply(i, (id, resource, amount, player, notify, started, steps, completed, required, held, state, cancelled) ->
            new TaskSnapshot(id, resource, amount, player.<Actor>map(PlayerActor::new).orElse(Actor.EMPTY), notify,
                    started, steps, completed, required, held, state, cancelled)));

    private RefinedTasks() {
    }

    /** The task written down, or empty when it cannot be. */
    static Optional<Tag> write(final TaskSnapshot task, final HolderLookup.Provider registries) {
        return TASK.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), task).result();
    }

    /** The task read back, or empty when what was written no longer reads (a mod's item gone, say). */
    static Optional<TaskSnapshot> read(final Tag written, final HolderLookup.Provider registries) {
        return TASK.parse(RegistryOps.create(NbtOps.INSTANCE, registries), written).result();
    }

    private static ResourceList list(final List<Counted> counted) {
        final MutableResourceList list = MutableResourceListImpl.create();
        for (final Counted one : counted) {
            if (one.amount() > 0L) {
                list.add(one.key(), one.amount());
            }
        }
        return list;
    }

    private static List<Counted> listed(final ResourceList list) {
        final List<Counted> counted = new ArrayList<>();
        for (final ResourceKey key : list.getAll()) {
            counted.add(new Counted(key, list.get(key)));
        }
        return counted;
    }

    private static Map<ResourceKey, Long> amounts(final List<Counted> counted) {
        final Map<ResourceKey, Long> amounts = new LinkedHashMap<>();
        for (final Counted one : counted) {
            amounts.put(one.key(), one.amount());
        }
        return amounts;
    }

    private static List<Counted> counted(final Map<ResourceKey, Long> amounts) {
        final List<Counted> counted = new ArrayList<>();
        amounts.forEach((key, amount) -> counted.add(new Counted(key, amount)));
        return counted;
    }

    private static Map<Integer, Map<ResourceKey, Long>> bySlot(final List<Slot> slots) {
        final Map<Integer, Map<ResourceKey, Long>> ingredients = new LinkedHashMap<>();
        for (final Slot slot : slots) {
            ingredients.put(slot.index(), slot.amounts());
        }
        return ingredients;
    }

    private static List<Slot> slots(final Map<Integer, Map<ResourceKey, Long>> ingredients) {
        final List<Slot> slots = new ArrayList<>();
        ingredients.forEach((index, amounts) -> slots.add(new Slot(index, amounts)));
        return slots;
    }

    private static Map<Pattern, TaskSnapshot.PatternSnapshot> steps(final List<TaskSnapshot.PatternSnapshot> steps) {
        final Map<Pattern, TaskSnapshot.PatternSnapshot> byPattern = new LinkedHashMap<>();
        for (final TaskSnapshot.PatternSnapshot step : steps) {
            byPattern.put(step.pattern(), step);
        }
        return byPattern;
    }

    /* A count of one resource, as a list of them is written. */
    private record Counted(ResourceKey key, long amount) {
    }

    /* An ingredient's slot of a step, with what it holds of each resource. */
    private record Slot(int index, Map<ResourceKey, Long> amounts) {
    }
}
