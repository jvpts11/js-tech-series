/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import dev.jstech.computers.storage.StorageKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Which bench patterns are recipes of the game. A pattern is text in a file and data on a card, both of which a player
 * may write as they like, so what it says it makes is held to the game's own recipes before it makes it: one that no
 * recipe agrees with is passed over, and kept, since a datapack may bring its recipe back. And what a run leaves in
 * the grid beside what it makes: the empty buckets of a cake, the hammer a recipe only uses.
 */
public final class BenchRecipes {

    private static final int SIDE = 3;
    private static final int MOST_KNOWN = 4_096;

    /*
     * What was found of the grids asked about last: a plan asks about the same few many times over. Guarded, as a
     * plan is worked out off the server's thread and reads what a run leaves here.
     */
    private static final Map<Asked, Found> KNOWN =
            Collections.synchronizedMap(new LinkedHashMap<Asked, Found>(16, 0.75F, true) {
                @Override
                protected boolean removeEldestEntry(final Map.Entry<Asked, Found> eldest) {
                    return size() > MOST_KNOWN;
                }
            });

    private BenchRecipes() {
    }

    /** What is asked of the game's recipes: what lies in each cell, and what it is said to make, and how many. */
    private record Asked(List<StorageKey> cells, StorageKey result, int count) {

        static Asked of(final CraftingPattern pattern) {
            final List<StorageKey> cells = new ArrayList<>(CraftingPattern.GRID_SIZE);
            pattern.grid().forEach(cell -> cells.add(cell.isEmpty() ? null : StorageKey.of(cell)));
            return new Asked(cells, StorageKey.of(pattern.result()), pattern.result().getCount());
        }
    }

    /** What was found: what the recipe makes, nothing when none agrees, and what one run of it leaves in the grid. */
    private record Found(ItemStack makes, Map<StorageKey, Long> leaves) {

        static final Found NOTHING = new Found(ItemStack.EMPTY, Map.of());
    }

    /** Forgets what was found when the recipes are read again or the server stops. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                forget();
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> forget());
    }

    /** Forgets what was found: the recipes changed. */
    public static void forget() {
        KNOWN.clear();
    }

    /** The patterns of {@code patterns} that are recipes, each as {@link #real(Level, CraftingPattern)} gives it. */
    public static List<CraftingPattern> real(@Nullable final Level level, final List<CraftingPattern> patterns) {
        final List<CraftingPattern> out = new ArrayList<>(patterns.size());
        for (final CraftingPattern pattern : patterns) {
            final CraftingPattern real = real(level, pattern);
            if (real != null) {
                out.add(real);
            }
        }
        return out;
    }

    /**
     * {@code pattern} when some recipe of the crafting table makes of its grid what it says, else null. Where the
     * recipe's result carries other data than the pattern was written with, as after a mod changed its item, it is the
     * recipe's that the pattern makes.
     */
    @Nullable
    public static CraftingPattern real(@Nullable final Level level, final CraftingPattern pattern) {
        if (level == null || level.isClientSide()) {
            return pattern;
        }
        for (int cell = 0; cell < CraftingPattern.GRID_SIZE; cell++) {
            // A cell is written with one of the items its tag stands for: another would be checked and not used.
            final TagKey<Item> tag = AnyTagResolver.tagOf(pattern.anyTagAt(cell));
            final ItemStack written = pattern.grid().get(cell);
            if (tag != null && !written.isEmpty() && !written.is(tag)) {
                return null;
            }
        }
        final Found found = found(level, pattern);
        final ItemStack makes = found.makes();
        if (makes.isEmpty()) {
            return null;
        }
        if (ItemStack.isSameItemSameComponents(makes, pattern.result())) {
            return pattern;
        }
        final CraftingPattern real =
                new CraftingPattern(pattern.grid(), makes, pattern.anyTags(), pattern.name(), pattern.note());
        KNOWN.putIfAbsent(Asked.of(real), found);
        return real;
    }

    /**
     * What one run of {@code pattern}, a recipe already held to the game's, leaves in the grid beside what it makes,
     * as the bench it is made on by hand leaves it: by key, how many. A plan asks it off the server's thread, so it is
     * what was found when the pattern was held to its recipe, else what each of its items says it leaves.
     */
    public static Map<StorageKey, Long> leaves(final CraftingPattern pattern) {
        final Found found = KNOWN.get(Asked.of(pattern));
        if (found != null && !found.makes().isEmpty()) {
            return found.leaves();
        }
        final List<ItemStack> left = new ArrayList<>();
        for (final ItemStack cell : pattern.grid()) {
            if (!cell.isEmpty() && cell.hasCraftingRemainingItem()) {
                left.add(cell.getCraftingRemainingItem());
            }
        }
        return counted(left);
    }

    /** What {@code runs} runs of {@code pattern} need of each thing in its grid: one that stays there, only once. */
    public static Map<StorageKey, Long> needed(final CraftingPattern pattern, final long runs) {
        final Map<StorageKey, Long> left = leaves(pattern);
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        pattern.ingredientTotals().forEach((key, perRun) ->
                out.put(key, new GridUse(perRun, left.getOrDefault(key, 0L)).need(runs)));
        return out;
    }

    /** {@code pipeline} when every bench stage of it is a recipe, each as the recipe makes it, else null. */
    @Nullable
    public static MultiStagePattern real(@Nullable final Level level, final MultiStagePattern pipeline) {
        final List<MultiStagePattern.Stage> stages = new ArrayList<>(pipeline.stages().size());
        for (final MultiStagePattern.Stage stage : pipeline.stages()) {
            if (stage.bench().isEmpty()) {
                stages.add(stage);
                continue;
            }
            final CraftingPattern bench = real(level, stage.bench().get());
            if (bench == null) {
                return null;
            }
            stages.add(MultiStagePattern.Stage.bench(bench));
        }
        return new MultiStagePattern(stages, pipeline.name(), pipeline.note());
    }

    /**
     * {@code patterns}, which are recipes, with every cell that takes a tag settled against {@code stock}. One whose
     * recipe does not take what the network has the most of by that tag is planned with the item it was written with.
     */
    public static List<CraftingPattern> resolveAll(@Nullable final Level level, final List<CraftingPattern> patterns,
                                                   final Map<StorageKey, Long> stock) {
        final Map<String, ItemStack> chosen = new HashMap<>();
        final List<CraftingPattern> out = new ArrayList<>(patterns.size());
        for (final CraftingPattern pattern : patterns) {
            out.add(settled(level, pattern, chosen, stock));
        }
        return out;
    }

    /** The same for one pattern, which may be no recipe: null then. */
    @Nullable
    public static CraftingPattern resolve(@Nullable final Level level, final CraftingPattern pattern,
                                          final Map<StorageKey, Long> stock) {
        final CraftingPattern real = real(level, pattern);
        return real == null ? null : settled(level, real, new HashMap<>(), stock);
    }

    /** The same for a pipeline: null when one of its bench stages is no recipe. */
    @Nullable
    public static MultiStagePattern resolve(@Nullable final Level level, final MultiStagePattern pipeline,
                                            final Map<StorageKey, Long> stock) {
        final MultiStagePattern real = real(level, pipeline);
        if (real == null) {
            return null;
        }
        final Map<String, ItemStack> chosen = new HashMap<>();
        final List<MultiStagePattern.Stage> stages = new ArrayList<>(real.stages().size());
        for (final MultiStagePattern.Stage stage : real.stages()) {
            stages.add(stage.bench().isEmpty() ? stage
                    : MultiStagePattern.Stage.bench(settled(level, stage.bench().get(), chosen, stock)));
        }
        return new MultiStagePattern(stages, real.name(), real.note());
    }

    private static CraftingPattern settled(@Nullable final Level level, final CraftingPattern pattern,
                                           final Map<String, ItemStack> chosen, final Map<StorageKey, Long> stock) {
        if (!pattern.hasAnyTags()) {
            return pattern;
        }
        final CraftingPattern settled = real(level, pattern.resolved(
                tag -> chosen.computeIfAbsent(tag, asked -> AnyTagResolver.mostStocked(asked, stock))));
        return settled != null ? settled : pattern;
    }

    /* What the recipe that agrees with the pattern makes of its grid and leaves in it, or nothing when none does. */
    private static Found found(final Level level, final CraftingPattern pattern) {
        final Asked asked = Asked.of(pattern);
        final Found before = KNOWN.get(asked);
        if (before != null) {
            return before;
        }
        final Found found = agreeing(level, pattern);
        KNOWN.put(asked, found);
        return found;
    }

    /* Two mods may make different things of one grid, so every recipe the grid fits is asked, not only the first. */
    private static Found agreeing(final Level level, final CraftingPattern pattern) {
        final CraftingInput input = CraftingInput.of(SIDE, SIDE, pattern.grid());
        Found near = Found.NOTHING;
        for (final RecipeHolder<CraftingRecipe> recipe : level.getRecipeManager().getRecipesFor(RecipeType.CRAFTING,
                input, level)) {
            final ItemStack makes = recipe.value().assemble(input, level.registryAccess());
            if (makes.getCount() != pattern.result().getCount() || !ItemStack.isSameItem(makes, pattern.result())) {
                continue;
            }
            if (ItemStack.isSameItemSameComponents(makes, pattern.result())) {
                return new Found(makes, counted(recipe.value().getRemainingItems(input)));
            }
            if (near.makes().isEmpty()) {
                near = new Found(makes, counted(recipe.value().getRemainingItems(input)));
            }
        }
        return near;
    }

    /* {@code left}, what a run leaves cell by cell, by key and how many of each. */
    private static Map<StorageKey, Long> counted(final List<ItemStack> left) {
        final Map<StorageKey, Long> out = new LinkedHashMap<>();
        for (final ItemStack stack : left) {
            if (!stack.isEmpty()) {
                out.merge(StorageKey.of(stack), (long) stack.getCount(), Long::sum);
            }
        }
        return Collections.unmodifiableMap(out);
    }
}
