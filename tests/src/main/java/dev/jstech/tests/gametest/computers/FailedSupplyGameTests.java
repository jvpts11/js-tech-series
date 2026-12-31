/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.registry.FailedSupplyIngredient;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A power supply that failed is broken down for its metal in the Crusher (computers/docs/design/power.md), and one that
 * still gives never is, whatever it has worn.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FailedSupplyGameTests {

    private static final String ARENA = "empty";
    private static final String SCRAP = "scrap_from_";

    private FailedSupplyGameTests() {
    }

    @GameTest(template = ARENA)
    public static void crusher_takesOnlyASupplyThatFailed(final GameTestHelper helper) {
        final Item supply = ComputingModule.PSU_650G.get();
        final FailedSupplyIngredient wanted = new FailedSupplyIngredient(supply);
        helper.assertFalse(wanted.test(new ItemStack(supply)), "a new supply is no scrap");
        final ItemStack worn = new ItemStack(supply);
        PsuConditions.set(worn, new PsuCondition(1.0F, List.of(0.9F)));
        helper.assertFalse(wanted.test(worn), "nor is a worn one that still gives");
        helper.assertTrue(wanted.test(FailedSupplyIngredient.failed(supply)), "a failed one is");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void crusher_hasARecipeForEveryRealSupply(final GameTestHelper helper) {
        final List<String> named = helper.getLevel().getRecipeManager().getRecipes().stream()
                .map(RecipeHolder::id).filter(id -> id.getPath().contains(SCRAP)).map(Object::toString).toList();
        helper.assertTrue(named.stream().anyMatch(id -> id.endsWith(SCRAP
                        + ComputingModule.PSU_650G.getId().getPath())) && named.size() > 5,
                "the supplies that can be broken down; got " + named);
        helper.succeed();
    }
}
