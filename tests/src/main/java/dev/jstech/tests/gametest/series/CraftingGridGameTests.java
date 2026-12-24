/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.series;

import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * No two crafting table recipes of the series are the same grid. The game gives one result for a grid, the first it
 * finds, so of two that ask for the same things in the same places one can never be made, and which of them it is
 * changes from one game to the next.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CraftingGridGameTests {

    private static final Set<String> OURS = Set.of("jscore", "jsc", "jsindustrial", "jsspace");

    private CraftingGridGameTests() {
    }

    @GameTest(template = "empty")
    public static void shapedRecipes_neverAskForTheSameGrid(final GameTestHelper helper) {
        // By their outline, the places filled and the places empty: only recipes of one outline can be the same grid.
        final Map<String, List<Grid>> byOutline = new HashMap<>();
        for (final RecipeHolder<CraftingRecipe> held : helper.getLevel().getRecipeManager()
                .getAllRecipesFor(RecipeType.CRAFTING)) {
            if (OURS.contains(held.id().getNamespace()) && held.value() instanceof ShapedRecipe shaped) {
                final Grid grid = new Grid(held.id(), shaped.getWidth(), shaped.getIngredients());
                byOutline.computeIfAbsent(grid.outline(), any -> new ArrayList<>()).add(grid);
            }
        }
        final List<String> clashes = new ArrayList<>();
        for (final List<Grid> alike : byOutline.values()) {
            for (int i = 0; i < alike.size(); i++) {
                for (final Grid other : alike.subList(i + 1, alike.size())) {
                    if (alike.get(i).meets(other)) {
                        clashes.add(alike.get(i).id() + " and " + other.id());
                    }
                }
            }
        }
        // One turned about its middle is the same grid to the game: those are looked for by their mirrored outline.
        for (final List<Grid> alike : byOutline.values()) {
            for (final Grid grid : alike) {
                final Grid mirrored = grid.mirrored();
                for (final Grid other : byOutline.getOrDefault(mirrored.outline(), List.of())) {
                    if (grid.id().compareTo(other.id()) < 0 && mirrored.meets(other)
                            && !clashes.contains(grid.id() + " and " + other.id())
                            && !clashes.contains(other.id() + " and " + grid.id())) {
                        clashes.add(grid.id() + " and " + other.id());
                    }
                }
            }
        }
        helper.assertTrue(clashes.isEmpty(), "the same grid makes two things: " + clashes);
        helper.succeed();
    }

    /** A shaped recipe's grid: its name, how wide it is, and what each place takes, row by row. */
    private record Grid(ResourceLocation id, int width, List<Ingredient> cells) {

        String outline() {
            final StringBuilder out = new StringBuilder().append(width).append(':');
            this.cells.forEach(cell -> out.append(cell.isEmpty() ? '.' : 'x'));
            return out.toString();
        }

        Grid mirrored() {
            final List<Ingredient> turned = new ArrayList<>(this.cells);
            for (int i = 0; i < turned.size(); i++) {
                turned.set(i, this.cells.get(i / this.width * this.width + this.width - 1 - i % this.width));
            }
            return new Grid(this.id, this.width, turned);
        }

        /* Whether some items laid out would be both: every place takes something the other's takes too. */
        boolean meets(final Grid other) {
            for (int i = 0; i < this.cells.size(); i++) {
                final Ingredient mine = this.cells.get(i);
                final Ingredient theirs = other.cells.get(i);
                if (!mine.isEmpty() && Arrays.stream(mine.getItems()).noneMatch(theirs)) {
                    return false;
                }
            }
            return true;
        }
    }
}
