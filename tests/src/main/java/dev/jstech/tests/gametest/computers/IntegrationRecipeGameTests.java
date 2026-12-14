/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The blocks J's Computers makes for other mods (computers/docs/CREATE.md and AE2_AND_REFINED_STORAGE.md) are made at
 * the Vintage Electronics Workbench while their mod is installed, and exist only then. AE2 and Refined Storage are in
 * every run of the tests; Create only with {@code -PwithCreate}, and without it this checks that its blocks are not.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class IntegrationRecipeGameTests {

    private static final String ARENA = "empty";

    private IntegrationRecipeGameTests() {
    }

    /**
     * Each block for another mod exists, and has one recipe, exactly while that mod is installed, and every ingredient
     * of it names something there is: the other mod's part comes through a tag that is empty without that mod.
     */
    @GameTest(template = ARENA)
    public static void blocksForOtherMods_existAndAreMadeExactlyWhileTheirModIsInstalled(
            final GameTestHelper helper) {
        final Map<String, String> blocks = new LinkedHashMap<>();
        blocks.put("rotational_interface", CreateIntegration.MOD_ID);
        blocks.put("rotational_scanner", CreateIntegration.MOD_ID);
        blocks.put("station_monitor", CreateIntegration.MOD_ID);
        blocks.put("portable_computational_interface", CreateIntegration.MOD_ID);
        blocks.put("logistics_uplink", CreateIntegration.MOD_ID);
        blocks.put("me_computational_interface", Ae2Computers.MOD.modid());
        blocks.put("refined_computational_interface", RefinedComputers.MOD.modid());
        final RegistryAccess access = helper.getLevel().registryAccess();
        for (final Map.Entry<String, String> entry : blocks.entrySet()) {
            final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, entry.getKey());
            final boolean installed = ModList.get().isLoaded(entry.getValue());
            helper.assertTrue(BuiltInRegistries.BLOCK.containsKey(id) == installed, id + " exists exactly with "
                    + entry.getValue() + (installed ? " installed" : " absent"));
            if (!installed) {
                continue;
            }
            final Item made = BuiltInRegistries.BLOCK.get(id).asItem();
            final List<Recipe<?>> recipes = new ArrayList<>();
            for (final RecipeHolder<?> holder : helper.getLevel().getRecipeManager().getRecipes()) {
                if (holder.value().getResultItem(access).is(made)) {
                    recipes.add(holder.value());
                }
            }
            helper.assertTrue(recipes.size() == 1, made + " has " + recipes.size() + " recipes with "
                    + entry.getValue() + " installed");
            for (final Recipe<?> recipe : recipes) {
                for (final Ingredient ingredient : recipe.getIngredients()) {
                    helper.assertTrue(ingredient.getItems().length > 0, made + " asks for something there is not");
                }
            }
        }
        helper.succeed();
    }
}
