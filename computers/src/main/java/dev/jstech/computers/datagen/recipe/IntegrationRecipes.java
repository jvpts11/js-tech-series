/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.glassLens;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.pvc;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.jstechseries.energy.PortableEnergyInterfaces;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

/**
 * The blocks J's Computers makes for other mods (computers/docs/CREATE.md and AE2_AND_REFINED_STORAGE.md), each made
 * from the Vintage era on at its Electronics Workbench: the part of its mod that makes it what it is, with the etched
 * board and the controller chip every device of a computer has. Each recipe loads only while its mod is installed, as
 * the block shows in the creative tab only then.
 */
final class IntegrationRecipes {

    private IntegrationRecipes() {
    }

    static void write(final RecipeOutput output) {
        final Era v = HardwareEra.VINTAGE;
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final RecipeOutput create = output.withConditions(new ModLoadedCondition(CreateIntegration.MOD_ID));
        // The body and the shaft of a motor of Create's, the shaft turned by the electric motor when a program drives.
        made(create, v, IntegrationBlocks.ROTATIONAL_INTERFACE.get(), theirs(IntegrationPartTags.ANDESITE_CASING), 1,
                theirs(IntegrationPartTags.SHAFT), 1, motor, 1, board(v), 1, controller(v), 1);
        // In line on the kinetic network by its shaft, reading stress and capacity as Create's Stressometer does.
        made(create, v, IntegrationBlocks.ROTATIONAL_SCANNER.get(), theirs(IntegrationPartTags.SHAFT), 1,
                theirs(IntegrationPartTags.STRESSOMETER), 1, pvc(), 1, board(v), 1, controller(v), 1);
        // Of the trains' casing, the Display Link that reads a station, and the lens it turns to the station.
        made(create, v, IntegrationBlocks.STATION_MONITOR.get(), theirs(IntegrationPartTags.TRAIN_CASING), 1,
                theirs(IntegrationPartTags.DISPLAY_LINK), 1, glassLens(), 1, board(v), 1, controller(v), 1);
        // The casing of the Portable Storage Interface it is modelled on, the motor that pushes its connector out, and
        // the copper of the connector's contacts.
        made(create, v, IntegrationBlocks.PCI.get(), theirs(IntegrationPartTags.ANDESITE_CASING), 1, motor, 1,
                copperWire(), 2, board(v), 1, controller(v), 1);
        // Its sisters for energy, the Core's: the same casing and motor, their connectors wired in copper, with J's
        // Energy's two bars or FE's socket in redstone.
        interfaces(create, PortableEnergyInterfaces.JE, "i i", motor);
        interfaces(create, PortableEnergyInterfaces.FE, "rir", motor);
        // The Stock Link that joins Create's logistics network, in a steel case.
        made(create, v, IntegrationBlocks.LOGISTICS_UPLINK.get(), theirs(IntegrationPartTags.STOCK_LINK), 1,
                steelPlate(), 1, board(v), 1, controller(v), 1);
        // Each bridge's one face is its mod's own interface; the board and the chip are its data port's side.
        made(output.withConditions(new ModLoadedCondition(Ae2Computers.MOD.modid())), v,
                IntegrationBlocks.ME_INTERFACE.get(), theirs(IntegrationPartTags.ME_INTERFACE), 1, steelPlate(), 1,
                board(v), 1, controller(v), 1);
        made(output.withConditions(new ModLoadedCondition(RefinedComputers.MOD.modid())), v,
                IntegrationBlocks.REFINED_INTERFACE.get(), theirs(IntegrationPartTags.RS_INTERFACE), 1, steelPlate(), 1,
                board(v), 1, controller(v), 1);
    }

    /* A portable energy interface at the Crafting Table, {@code contacts} what is on its face over its casing. */
    private static void interfaces(final RecipeOutput output, final ItemLike made, final String contacts,
                                   final Item motor) {
        final ShapedRecipeBuilder shaped = ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, made)
                .pattern(contacts).pattern("cAc").pattern(" M ")
                .define('i', Items.COPPER_INGOT).define('c', copperWire())
                .define('A', theirs(IntegrationPartTags.ANDESITE_CASING)).define('M', motor);
        if (contacts.indexOf('r') >= 0) {
            shaped.define('r', Items.REDSTONE);
        }
        shaped.unlockedBy("has_it", InventoryChangeTrigger.TriggerInstance.hasItems(motor))
                .save(output, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "crafting/"
                        + BuiltInRegistries.ITEM.getKey(made.asItem()).getPath()));
    }

    /* The other mod's part, by the tag that names it while that mod is installed. */
    private static Ingredient theirs(final IntegrationPartTags.Part part) {
        return Ingredient.of(part.tag());
    }
}
