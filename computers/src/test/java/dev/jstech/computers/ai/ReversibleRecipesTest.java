/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ReversibleRecipesTest {

    private static final String BLOCK = "minecraft:iron_block";
    private static final String INGOT = "minecraft:iron_ingot";
    private static final String NUGGET = "minecraft:iron_nugget";

    @Test
    void unit_measuresAChainInItsSmallestForm() {
        final ReversibleRecipes recipes = new ReversibleRecipes();
        recipes.pair(BLOCK, INGOT, 9L);
        recipes.pair(INGOT, NUGGET, 9L);
        assertEquals(new ReversibleRecipes.Unit(NUGGET, 81L), recipes.unit(BLOCK), "a block is 81 nuggets");
        assertEquals(new ReversibleRecipes.Unit(NUGGET, 9L), recipes.unit(INGOT));
        assertEquals(new ReversibleRecipes.Unit(NUGGET, 1L), recipes.unit(NUGGET));
    }

    @Test
    void unit_isTheSameWhicheverOrderThePairsCameIn() {
        final ReversibleRecipes recipes = new ReversibleRecipes();
        recipes.pair(INGOT, NUGGET, 9L);
        recipes.pair(BLOCK, INGOT, 9L);
        assertEquals(new ReversibleRecipes.Unit(NUGGET, 81L), recipes.unit(BLOCK));
        assertEquals(18L, recipes.baseUnits(INGOT, 2L));
    }

    @Test
    void pair_leavesOutALoopAndAnItemInNoChainIsItsOwnBase() {
        final ReversibleRecipes recipes = new ReversibleRecipes();
        recipes.pair(BLOCK, INGOT, 9L);
        recipes.pair(INGOT, BLOCK, 9L);
        assertEquals(new ReversibleRecipes.Unit(INGOT, 1L), recipes.unit(INGOT), "the loop was left out");
        assertNull(recipes.baseOf("minecraft:diamond"));
        assertEquals(INGOT, recipes.baseOf(BLOCK));
    }
}
