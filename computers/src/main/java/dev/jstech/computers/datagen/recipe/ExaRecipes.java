/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.BenchItems.aluminiumSheet;
import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.caseFan;
import static dev.jstech.computers.datagen.recipe.BenchItems.chip;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperFoil;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.coreItem;
import static dev.jstech.computers.datagen.recipe.BenchItems.glassLens;
import static dev.jstech.computers.datagen.recipe.BenchItems.item;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.memory;
import static dev.jstech.computers.datagen.recipe.BenchItems.part;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.titaniumPlate;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.kind;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.of;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.recipe;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.ExaParts;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesAlloys;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingKind;
import dev.jstech.core.material.Forms;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The Exa's own parts and the rack units only its racks have (computers/docs/design/recipes.md): the memory stacked and
 * the optics packaged at the Hybrid Bonder, the hollow-core fibre drawn on its tower from the capillaries it draws
 * first, the microLED screens at the Display Line, the waveguides at the Optical Polisher, and the CXL units and the
 * immersion tank at the bench.
 */
final class ExaRecipes {

    /* What a drawing of hollow-core fibre takes of the furnace's helium, in millibuckets. */
    private static final long HELIUM = 100;

    private ExaRecipes() {
    }

    static void write(final RecipeOutput output) {
        final Era e = HardwareEra.EXA;
        bonded(output, e);
        fibre(output);
        light(output, e);
        rack(output, e);
    }

    private static void bonded(final RecipeOutput output, final Era e) {
        final ProcessingKind bonder = kind("hybrid_bonder");
        final ChainRecipeItems.Saved hbm = recipe(bonder, "hbm4_stack");
        hbm.builder().input(memory(e), 12).input(controller(e), 1).input(copperFoil(), 2)
                .output(ExaParts.HBM4_STACK.get(), 1);
        hbm.save(output);
        // Its logic die, which sorts and joins in the memory, is the hashing die's kind of small core, many times.
        final ChainRecipeItems.Saved pim = recipe(bonder, "pim_stack");
        pim.builder().input(memory(e), 4).input(chip(ChainChips.HASHING, e, ""), 1).input(copperFoil(), 1)
                .output(ExaParts.PIM_STACK.get(), 1);
        pim.save(output);
        final ChainRecipeItems.Saved optic = recipe(bonder, "co_packaged_optic");
        optic.builder().input(ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 2).input(controller(e), 1)
                .input(ChainParts.OPTICAL_FIBRE.get(), 2).output(ExaParts.CO_PACKAGED_OPTIC.get(), 1);
        optic.save(output);
    }

    /* Glass drawn to capillaries, sixteen of them stacked in a tube, and the stack drawn to fibre under helium. */
    private static void fibre(final RecipeOutput output) {
        final ProcessingKind tower = kind("fibre_draw_tower");
        final ChainRecipeItems.Saved capillary = recipe(tower, "silica_capillary");
        capillary.builder().input(Items.GLASS, 4).output(ExaParts.SILICA_CAPILLARY.get(), 16);
        capillary.save(output);
        final ChainRecipeItems.Saved preform = recipe(tower, "hollow_core_preform");
        preform.builder().input(ExaParts.SILICA_CAPILLARY.get(), 16).input(Items.GLASS, 2)
                .output(ExaParts.HOLLOW_CORE_PREFORM.get(), 1);
        preform.save(output);
        final ChainRecipeItems.Saved drawn = recipe(tower, "hollow_core_fibre");
        drawn.builder().input(ExaParts.HOLLOW_CORE_PREFORM.get(), 1)
                .input(of(SeriesCompounds.EPOXY_RESIN, Forms.PLATE), 1)
                .matterInput(Elements.of(Element.HELIUM), HELIUM).output(ExaParts.HOLLOW_CORE_FIBRE.get(), 32);
        drawn.save(output);
    }

    /* The microLED screens and projectors, their LEDs moved whole from the wafer they grew on, and the waveguides. */
    private static void light(final RecipeOutput output, final Era e) {
        final ProcessingKind display = kind("display_line");
        final Item leds = ledWafer();
        final ChainRecipeItems.Saved screen = recipe(display, "microled_screen");
        screen.builder().input(Items.GLASS, 2).input(of(SeriesAlloys.INDIUM_TIN_OXIDE, Forms.FOIL), 1).input(leds, 1)
                .input(controller(e), 1).output(ExaParts.MICROLED_SCREEN.get(), 1);
        screen.save(output);
        final ChainRecipeItems.Saved projector = recipe(display, "microled_projector");
        projector.builder().input(leds, 1).input(glassLens(), 1).input(controller(e), 1)
                .output(ExaParts.MICROLED_PROJECTOR.get(), 1);
        projector.save(output);
        final ChainRecipeItems.Saved waveguide = recipe(kind("optical_polisher"), "ar_waveguide");
        waveguide.builder().input(Items.GLASS, 2).input(of(Element.TITANIUM, Forms.SHEET), 1)
                .output(ExaParts.AR_WAVEGUIDE.get(), 1);
        waveguide.save(output);
    }

    /*
     * The CXL units, their modules and cards put in by the player; and the immersion tank, stainless steel and glass
     * round its heat exchanger, a pump at each end.
     */
    private static void rack(final RecipeOutput output, final Era e) {
        final Item pcie = part("expansion_slot_pcie");
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item pipe = coreItem("copper_pipe");
        final Item stainless = of(SeriesAlloys.STAINLESS_STEEL, Forms.PLATE);
        made(output, e, item("cxl_switch"), steelPlate(), 2, board(e), 2, controller(e), 4, pcie, 8, caseFan(e), 2,
                copperWire(), 4);
        made(output, e, item("cxl_memory_pool"), steelPlate(), 4, board(e), 1, controller(e), 2,
                part("memory_slot_ddr6"), 16, caseFan(e), 2);
        made(output, e, item("accelerator_pool"), steelPlate(), 4, board(e), 1, controller(e), 2, pcie, 8, caseFan(e),
                4, part("power_eps"), 4);
        made(output, e, ExaParts.IMMERSION_HEAT_EXCHANGER.get(), pipe, 6, aluminiumSheet(), 4, stainless, 2, motor, 1);
        made(output, e, item("immersion_tank"), stainless, 12, Items.GLASS, 6,
                ExaParts.IMMERSION_HEAT_EXCHANGER.get(), 1, motor, 2, pipe, 4, board(e), 1, controller(e), 1,
                titaniumPlate(), 4);
    }

    /* The finished wafer of gallium nitride LEDs, before the Packaging Line cuts it. */
    private static Item ledWafer() {
        return ChipWafers.all().stream().filter(wafers -> wafers.made().get() == ChainParts.LED.get()).findFirst()
                .orElseThrow(() -> new IllegalStateException("no wafer of LEDs")).at(ChipWafers.Step.FINISHED).get();
    }
}
