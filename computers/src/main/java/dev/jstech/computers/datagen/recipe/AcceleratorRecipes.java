/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.BenchItems.aluminiumPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.caseFan;
import static dev.jstech.computers.datagen.recipe.BenchItems.chip;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperFoil;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.coreItem;
import static dev.jstech.computers.datagen.recipe.BenchItems.grid;
import static dev.jstech.computers.datagen.recipe.BenchItems.item;
import static dev.jstech.computers.datagen.recipe.BenchItems.join;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.memory;
import static dev.jstech.computers.datagen.recipe.BenchItems.rows;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelRod;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.of;

import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ExaParts;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.SeriesAlloys;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.material.Forms;
import java.util.List;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * What computes for models and for queries at the bench (computers/docs/design/recipes.md, "AI and the QPU"): the
 * compute cards, each by its real module's count of dies and its memory; the neural processor cards by house; the
 * Tallas HX1, the chip its model was cast in on a card; and the quantum computer's modules and blocks.
 */
final class AcceleratorRecipes {

    /* The compute cards of the Advanced and the Exa: each with its dies and its memory, chips or HBM4 stacks. */
    private static final List<Card> COMPUTE = List.of(
            new Card("gpu_tessera_b200", HardwareEra.ADVANCED, "blackwell", 2, 48),
            new Card("gpu_tessera_b300", HardwareEra.ADVANCED, "blackwell", 2, 64),
            new Card("gpu_radiance_mi355x", HardwareEra.ADVANCED, "cdna_4", 8, 64),
            new Card("gpu_tessera_r200", HardwareEra.EXA, "rubin", 2, 8),
            new Card("gpu_tessera_r300", HardwareEra.EXA, "rubin", 4, 29),
            new Card("gpu_tessera_f200", HardwareEra.EXA, "feynman", 4, 24),
            new Card("gpu_tessera_d200", HardwareEra.EXA, "dirac", 6, 18),
            new Card("gpu_tessera_n200", HardwareEra.EXA, "noether", 6, 28),
            new Card("gpu_tessera_p200", HardwareEra.EXA, "planck", 6, 24),
            new Card("gpu_tessera_bn200", HardwareEra.EXA, "born", 6, 32),
            new Card("gpu_radiance_mi455x", HardwareEra.EXA, "cdna_5", 8, 12),
            new Card("gpu_radiance_mi500x", HardwareEra.EXA, "cdna_6", 8, 16),
            new Card("gpu_radiance_mi600x", HardwareEra.EXA, "cdna_7", 10, 12),
            new Card("gpu_radiance_mi700x", HardwareEra.EXA, "cdna_8", 10, 16),
            new Card("gpu_radiance_mi800x", HardwareEra.EXA, "cdna_9", 12, 10),
            new Card("gpu_radiance_mi900x", HardwareEra.EXA, "cdna_10", 12, 12),
            new Card("gpu_radiance_mi1000x", HardwareEra.EXA, "cdna_11", 18, 8),
            new Card("gpu_radiance_mi1100x", HardwareEra.EXA, "cdna_12", 18, 10),
            new Card("gpu_radiance_mi1200x", HardwareEra.EXA, "cdna_13", 18, 12));
    /* The neural processor cards, each house's by its strength, a die more for each stronger one of its era. */
    private static final List<Card> NEURAL = List.of(
            new Card("npu_amazone_trainium_3", HardwareEra.ADVANCED, "trainium", 1, 36),
            new Card("npu_doodle_tpx_7", HardwareEra.ADVANCED, "tpx", 1, 48),
            new Card("npu_midsoft_maia_200", HardwareEra.ADVANCED, "maia", 1, 54),
            new Card("npu_doodle_tpx_8i", HardwareEra.EXA, "tpx", 1, 8),
            new Card("npu_doodle_tpx_8t", HardwareEra.EXA, "tpx", 2, 8),
            new Card("npu_doodle_tpx_9", HardwareEra.EXA, "tpx", 3, 9),
            new Card("npu_doodle_tpx_10", HardwareEra.EXA, "tpx", 4, 9),
            new Card("npu_amazone_trainium_4", HardwareEra.EXA, "trainium", 1, 8),
            new Card("npu_amazone_trainium_5", HardwareEra.EXA, "trainium", 2, 9));
    /* The quantum modules, with their qubit chips: one for every 128 logical qubits, each at least one more. */
    private static final List<Module> QUANTUM = List.of(new Module("qpu_kookaburra", 1), new Module("qpu_cockatoo", 2),
            new Module("qpu_starling", 3), new Module("qpu_kestrel", 5), new Module("qpu_blue_jay", 16),
            new Module("qpu_peregrine", 32), new Module("qpu_albatross", 63));

    private AcceleratorRecipes() {
    }

    static void write(final RecipeOutput output) {
        for (final Card card : COMPUTE) {
            final boolean exa = card.era().isAtLeast(HardwareEra.EXA);
            made(output, card.era(), item(card.id()), join(new Object[] {
                chip(ChainChips.GRAPHICS, card.era(), card.die()), card.dies()}, memoryOf(card), passives(card.era()),
                    exa ? new Object[] {copperPlate(), 1} : new Object[] {aluminiumPlate(), 1, caseFan(card.era()), 1},
                    new Object[] {Items.GOLD_NUGGET, 1}));
        }
        for (final Card card : NEURAL) {
            made(output, card.era(), item(card.id()), join(new Object[] {
                chip(ChainChips.PROCESSORS, card.era(), card.die()), card.dies()}, memoryOf(card),
                    passives(card.era()), new Object[] {copperPlate(), 1, Items.GOLD_NUGGET, 1}));
        }
        final Era e = HardwareEra.EXA;
        made(output, e, item("tallas_hx1"), chip(ChainChips.PROCESSORS, e, "hx1"), 1, board(e), 1,
                ChainParts.CERAMIC_CAPACITOR.get(), 4, copperFoil(), 2, aluminiumPlate(), 1, Items.GOLD_NUGGET, 1);
        quantum(output);
    }

    /** Whether the card {@code id} is one written here, by its own dies rather than by its rank among its kind. */
    static boolean writes(final String id) {
        return COMPUTE.stream().anyMatch(card -> card.id().equals(id));
    }

    /*
     * The quantum modules, their qubit chips on copper with the coax and its attenuators; and the quantum computer's
     * blocks: the chandelier's gilded plates, the dilution refrigerator with its compressor's motors and its water,
     * and the control electronics' boards.
     */
    private static void quantum(final RecipeOutput output) {
        final Era e = HardwareEra.EXA;
        final Item capacitor = ChainParts.CERAMIC_CAPACITOR.get();
        for (final Module module : QUANTUM) {
            made(output, e, item(module.id()), ChainChips.QUBITS.getFirst().chip().get(), module.chips(), copperPlate(),
                    1, copperWire(), 8, capacitor, 4, controller(e), 1);
        }
        made(output, e, QuantumDevices.CHANDELIER.get(), Items.GOLD_NUGGET, 8, copperPlate(), 4, copperFoil(), 8,
                capacitor, 4, steelRod(), 4);
        made(output, e, QuantumDevices.DILUTION_REFRIGERATOR.get(), of(SeriesAlloys.STAINLESS_STEEL, Forms.PLATE), 4,
                coreItem("copper_pipe"), 6, ChainParts.ELECTRIC_MOTOR.get(), 2, ChainParts.TRANSFORMER.get(), 2,
                ChainMachineBlocks.LIQUID_INLET.get(), 1, ChainMachineBlocks.LIQUID_OUTLET.get(), 1);
        made(output, e, QuantumDevices.CONTROL_ELECTRONICS.get(), steelPlate(), 4, board(e), 2, controller(e), 4,
                copperWire(), 8, caseFan(e), 2);
        // Its console, as every machine's: the Machine Terminal over a block of its own.
        grid(output, QuantumDevices.COMPUTER.get(), 1, rows("T", "E"), 'T', ChainParts.MACHINE_TERMINAL.get(), 'E',
                QuantumDevices.CONTROL_ELECTRONICS.get());
    }

    /* What a card of {@code era} carries besides its dies and memory: its capacitors, its inductors, its board. */
    private static Object[] passives(final Era era) {
        return new Object[] {ChainParts.TANTALUM_CAPACITOR.get(), 2, ChainParts.CERAMIC_CAPACITOR.get(), 4,
            ChainParts.INDUCTOR.get(), 2, board(era), 1};
    }

    /* The card's memory: its era's chips in the Advanced, HBM4 stacks in the Exa. */
    private static Object[] memoryOf(final Card card) {
        return new Object[] {card.era().isAtLeast(HardwareEra.EXA) ? ExaParts.HBM4_STACK.get() : memory(card.era()),
            card.memory()};
    }

    private static Item copperPlate() {
        return of(Element.COPPER, Forms.PLATE);
    }

    /* A card: its id, its era, its die's path, how many dies it takes and how much memory, in chips or stacks. */
    private record Card(String id, Era era, String die, int dies, int memory) {
    }

    /* A quantum module: its id and its qubit chips. */
    private record Module(String id, int chips) {
    }
}
