/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.recipe;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.JsCore;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Writes the bench recipes of the notebooks, their keyboard, their batteries, chargers and docks
 * (computers/docs/design/new-parts.md), each on its era's Electronics Workbench, from {@link NotebookRecipeTable}; and
 * the Formwork's four expansion cards', each a module of its port. An item the table names that the series does not
 * have stops the run, so a recipe never lacks what it takes.
 */
final class NotebookRecipes {

    /* The Formwork's expansion cards: a small board of the Advanced's with its controller, in an aluminium shell. */
    private static final List<String> FORMWORK_CARDS = List.of("formwork_usb_c_card", "formwork_usb_a_card",
            "formwork_hdmi_card", "formwork_ethernet_card");

    private NotebookRecipes() {
    }

    static void write(final RecipeOutput output) {
        for (final NotebookRecipeTable.Row row : NotebookRecipeTable.ROWS) {
            final ChainRecipeItems.Saved made = recipe(BenchRecipes.bench(era(row.era())), row.made());
            for (final NotebookRecipeTable.Input input : row.inputs()) {
                made.builder().input(item(input.item()), input.count());
            }
            made.builder().output(item(row.made()), 1);
            made.save(output);
        }
        for (final String card : FORMWORK_CARDS) {
            final ChainRecipeItems.Saved made = recipe(BenchRecipes.bench(HardwareEra.ADVANCED), card);
            made.builder().input(item("etched_board_advanced"), 1).input(item("controller_chip_advanced"), 1)
                    .input(item("aluminium_plate"), 1).input(item("copper_wire"), 1).output(item(card), 1);
            made.save(output);
        }
    }

    /* The era named {@code path}. */
    private static Era era(final String path) {
        return HardwareEra.SERIES.stream().filter(era -> era.path().equals(path)).findFirst()
                .orElseThrow(() -> new IllegalStateException("no era " + path));
    }

    /* The item of the series named {@code path}: the mod's own, or J's Core's shared one. */
    private static Item item(final String path) {
        for (final String namespace : List.of(JsComputers.MODID, JsCore.MODID)) {
            final Item found = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, path));
            if (found != Items.AIR) {
                return found;
            }
        }
        throw new IllegalStateException("the notebooks' recipes name " + path + ", which the series has not");
    }
}
