/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.guide.ManualItem;
import dev.jstech.core.integration.akashictome.AkashicTomeIntegration;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Akashic Tome, the book that holds the other books: with it installed, the tome's own recipe takes every manual of
 * the series into it, whatever the manual is called; without it, every manual is the plain item it always was.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AkashicTomeGameTests {

    private static final String ARENA = "empty";
    /* The manuals of the series: the Core's, the Computers' guide and its six books, Industrial's, Space's. */
    private static final int AT_LEAST = 10;

    private AkashicTomeGameTests() {
    }

    @GameTest(template = ARENA)
    public static void manuals_goIntoTheTomeWhenItIsInstalled(final GameTestHelper helper) {
        final List<Item> manuals = BuiltInRegistries.ITEM.stream().filter(item -> item instanceof ManualItem)
                .toList();
        helper.assertTrue(manuals.size() >= AT_LEAST, "every mod's manuals are there: " + manuals.size());
        if (!AkashicTomeIntegration.isLoaded()) {
            for (final Item manual : manuals) {
                helper.assertTrue(manual.getClass() == ManualItem.class,
                        "without Akashic Tome, " + key(manual) + " is a plain manual: " + manual.getClass());
            }
            helper.succeed();
            return;
        }
        final Item tome = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("akashictome", "tome"));
        final RecipeHolder<?> attach = helper.getLevel().getRecipeManager()
                .byKey(ResourceLocation.fromNamespaceAndPath("akashictome", "attachment")).orElse(null);
        helper.assertTrue(attach != null && attach.value() instanceof CraftingRecipe, "the tome's own recipe is there");
        final CraftingRecipe recipe = (CraftingRecipe) attach.value();
        for (final Item manual : manuals) {
            final CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(tome), new ItemStack(manual)));
            helper.assertTrue(recipe.matches(input, helper.getLevel()), key(manual) + " goes into the tome");
        }
        helper.succeed();
    }

    private static String key(final Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }
}
