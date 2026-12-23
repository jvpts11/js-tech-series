/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.machine.ProcessingRecipeBuilder;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestPress;
import java.util.Arrays;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** How a processing recipe finds the slots that hold its items and the tanks that hold its fluids. */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProcessingRecipeGameTests {

    private static final String ARENA = "empty";

    private ProcessingRecipeGameTests() {
    }

    @GameTest(template = ARENA)
    public static void tanksFor_backtracksWhenAnEarlierInputTookTheTankALaterOneNeeds(final GameTestHelper helper) {
        final ProcessingRecipe recipe = ProcessingRecipeBuilder.of(TestPress.PRESSING)
                .fluidInput(Fluids.WATER, 100).fluidInput(Fluids.WATER, 500)
                .output(Items.STONE, 1).build();
        final ProcessingInput input = new ProcessingInput(List.of(),
                List.of(new FluidStack(Fluids.WATER, 1_000), new FluidStack(Fluids.WATER, 200)));

        final int[] tanks = recipe.tanksFor(input);

        helper.assertTrue(tanks != null && tanks[0] == 1 && tanks[1] == 0,
                "the small input goes to the small tank so the large one fits the large tank");
        helper.succeed();
    }

    /*
     * A recipe that takes more of a thing than a stack asks for it twice, each in a slot of its own; only a slot whose
     * machine's upgrades let it hold more than a stack serves both, and only with enough for both.
     */
    @GameTest(template = ARENA)
    public static void matches_servesTwoInputsFromASlotThatHoldsMoreThanAStack(final GameTestHelper helper) {
        final ProcessingRecipe recipe = ProcessingRecipeBuilder.of(TestPress.PRESSING)
                .input(Items.IRON_INGOT, 64).input(Items.IRON_INGOT, 16).output(Items.STONE, 1).build();

        helper.assertTrue(matches(helper, recipe, 64, 16), "a stack and the rest in two slots");
        helper.assertTrue(matches(helper, recipe, 80), "all of it in one slot that holds more than a stack");
        helper.assertFalse(matches(helper, recipe, 79), "one short in that slot");
        helper.assertFalse(matches(helper, recipe, 64), "a plain stack, which serves only one of them");
        helper.succeed();
    }

    private static boolean matches(final GameTestHelper helper, final ProcessingRecipe recipe, final int... held) {
        final List<ItemStack> slots = Arrays.stream(held).mapToObj(count -> new ItemStack(Items.IRON_INGOT, count))
                .toList();
        return recipe.matches(new ProcessingInput(slots, List.of()), helper.getLevel());
    }
}
