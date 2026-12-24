/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftingPattern;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * Recipes of the crafting table a test makes up. The network crafts a bench pattern only when a recipe of the game
 * agrees with it, so a test of the crafting engine over patterns no mod has gives the running game their recipes first.
 */
public final class TestRecipes {

    private static final String NAMESPACE = "jstests_bench";
    private static final int SIDE = 3;
    private static final AtomicInteger COUNT = new AtomicInteger();

    private TestRecipes() {
    }

    /** Gives {@code pattern}'s recipe to the game of {@code level} and answers the pattern. */
    public static CraftingPattern known(final ServerLevel level, final CraftingPattern pattern) {
        add(level, List.of(pattern));
        return pattern;
    }

    /** Gives the game of {@code level} the recipe of each of {@code patterns}, beside every one it has. */
    public static void add(final ServerLevel level, final Collection<CraftingPattern> patterns) {
        final RecipeManager manager = level.getRecipeManager();
        final List<RecipeHolder<?>> all = new ArrayList<>(manager.getRecipes());
        for (final CraftingPattern pattern : patterns) {
            all.add(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(NAMESPACE,
                    "made_up_" + COUNT.incrementAndGet()), shaped(pattern)));
        }
        manager.replaceRecipes(all);
        BenchRecipes.forget();
    }

    private static ShapedRecipe shaped(final CraftingPattern pattern) {
        // The input is cut to what its cells hold, as a recipe's own pattern is.
        final CraftingInput input = CraftingInput.of(SIDE, SIDE, pattern.grid());
        final NonNullList<Ingredient> cells = NonNullList.withSize(input.size(), Ingredient.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            final ItemStack cell = input.getItem(i);
            if (!cell.isEmpty()) {
                cells.set(i, Ingredient.of(cell.copyWithCount(1)));
            }
        }
        return new ShapedRecipe("", CraftingBookCategory.MISC, new ShapedRecipePattern(input.width(), input.height(),
                cells, Optional.empty()), pattern.result().copy());
    }
}
