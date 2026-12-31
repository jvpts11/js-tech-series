/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.BenchItems.aluminiumPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.aluminiumSheet;
import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.glassLens;
import static dev.jstech.computers.datagen.recipe.BenchItems.grid;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.pvc;
import static dev.jstech.computers.datagen.recipe.BenchItems.rows;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelRod;
import static dev.jstech.computers.datagen.recipe.BenchItems.titaniumPlate;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.ingot;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.mouldedFor;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.nugget;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.of;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.SeriesAlloys;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.material.Forms;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * The blocks of the chain's machines and the benches (computers/docs/design/recipes.md, "The benches" and "The blocks
 * of the machines"): the five casings by duty, the entries and the energy, the terminal and the peripheral port,
 * and each machine's working blocks, made of what the real one has. What is mechanical is made at the Crafting Table,
 * what is electronic at the bench of its era, by hand and by that era's Electronics Assembly Line.
 */
final class MachineBlockRecipes {

    private static final int CASINGS = 4;

    private MachineBlockRecipes() {
    }

    static void write(final RecipeOutput output) {
        benches(output);
        casings(output);
        entries(output);
        steps(output);
        chipFactory(output);
        assemblyLines(output);
        exaMachines(output);
        largeScalePrinter(output);
        coolingPlant(output);
        largeMachines(output);
        terminals(output);
    }

    /*
     * Every machine's own terminal, at a crafting table: the Machine Terminal over the first block of that machine no
     * other machine is built of, so the terminal says which machine it forms.
     */
    private static void terminals(final RecipeOutput output) {
        for (final ChainMachine machine : ChainMachines.all()) {
            grid(output, ChainMachines.terminalOf(machine).get(), 1, rows("T", "B"), 'T',
                    ChainParts.MACHINE_TERMINAL.get(), 'B', block(ChainMachines.keyBlock(machine)));
        }
    }

    /* The Vintage bench at the Crafting Table, and each next bench at the bench of the era before. */
    private static void benches(final RecipeOutput output) {
        grid(output, ChainBenches.VINTAGE.get(), 1, rows("OOO", "ITP", "ICI"), 'O', Items.OAK_PLANKS,
                'I', Items.IRON_INGOT, 'T', Items.CRAFTING_TABLE, 'P', Items.GLASS_PANE, 'C', Items.COPPER_INGOT);
        made(output, HardwareEra.VINTAGE, ChainBenches.LEGACY.get(), ChainBenches.VINTAGE.get(), 1, steelPlate(), 4,
                board(HardwareEra.LEGACY), 1, controller(HardwareEra.LEGACY), 1, ChainParts.TRANSFORMER.get(), 1,
                pvc(), 1);
        made(output, HardwareEra.LEGACY, ChainBenches.TRANSITION.get(), ChainBenches.LEGACY.get(), 1, steelPlate(),
                4, board(HardwareEra.TRANSITION), 1, controller(HardwareEra.TRANSITION), 1,
                ChainParts.ELECTRIC_MOTOR.get(), 1, ChainParts.LCD_SCREEN.get(), 1, pvc(), 1);
        made(output, HardwareEra.TRANSITION, ChainBenches.STANDARD.get(), ChainBenches.TRANSITION.get(), 1,
                aluminiumPlate(), 4, board(HardwareEra.STANDARD), 1, controller(HardwareEra.STANDARD), 1,
                of(SeriesCompounds.CALCIUM_FLUORIDE, Forms.LENS), 2, pvc(), 1);
        made(output, HardwareEra.STANDARD, ChainBenches.ADVANCED.get(), ChainBenches.STANDARD.get(), 1,
                aluminiumPlate(), 4, board(HardwareEra.ADVANCED), 1, controller(HardwareEra.ADVANCED), 1,
                ChainParts.LED.get(), 8, ChainParts.SELF_LIT_PANEL.get(), 1);
        // The Exa's in titanium, with the two lenses of its microscope.
        made(output, HardwareEra.ADVANCED, ChainBenches.EXA.get(), ChainBenches.ADVANCED.get(), 1, titaniumPlate(), 4,
                board(HardwareEra.EXA), 1, controller(HardwareEra.EXA), 1, ChainParts.LED.get(), 8,
                ChainParts.SELF_LIT_PANEL.get(), 1, glassLens(), 2);
    }

    /* The five casings, each for the work it stands, four a recipe. */
    private static void casings(final RecipeOutput output) {
        grid(output, block("machine_casing"), CASINGS, rows("ZIZ", "I I", "ZIZ"), 'Z', ingot(Element.ZINC),
                'I', Items.IRON_INGOT);
        grid(output, block("refractory_casing"), CASINGS, rows("BIB", "IBI", "BIB"), 'B', Items.BRICK,
                'I', Items.IRON_INGOT);
        grid(output, block("lined_casing"), CASINGS, rows("IGI", "G G", "IGI"), 'I', Items.IRON_INGOT,
                'G', Items.GLASS);
        grid(output, block("vacuum_casing"), CASINGS, rows("CSC", "S S", "CSC"), 'C', Items.COPPER_INGOT,
                'S', of(SeriesAlloys.STAINLESS_STEEL, Forms.PLATE));
        grid(output, block("clean_room_casing"), CASINGS, rows("AFA", "F F", "AFA"), 'A', aluminiumPlate(),
                'F', ChainParts.GLASS_FIBRE.get());
    }

    /* The entries and the energy, the same for every machine: a mouth up takes in, a mouth down gives out. */
    private static void entries(final RecipeOutput output) {
        grid(output, block("item_inlet"), 2, rows("I I", "I I", " I "), 'I', Items.IRON_INGOT);
        grid(output, block("item_outlet"), 2, rows(" I ", "I I", "I I"), 'I', Items.IRON_INGOT);
        grid(output, block("liquid_inlet"), 2, rows("C C", "C C", " C "), 'C', Items.COPPER_INGOT);
        grid(output, block("liquid_outlet"), 2, rows(" C ", "C C", "C C"), 'C', Items.COPPER_INGOT);
        grid(output, block("gas_inlet"), 1, rows("I", "L"), 'I', Items.IRON_INGOT, 'L', block("liquid_inlet"));
        grid(output, block("gas_outlet"), 1, rows("I", "L"), 'I', Items.IRON_INGOT, 'L', block("liquid_outlet"));
        grid(output, block("power_entry"), 1, rows(" C ", "CIC", " C "), 'C', Items.COPPER_INGOT,
                'I', Items.IRON_INGOT);
        made(output, HardwareEra.VINTAGE, ChainParts.MACHINE_TERMINAL.get(), Items.IRON_INGOT, 2,
                Items.COPPER_INGOT, 2, Items.REDSTONE, 2, Items.GLASS, 1);
        // Wired with bare copper, never a finished cable: a cable's jacket is moulded by the moulder this port is a
        // block of, so a port that took one could never be made first.
        made(output, HardwareEra.VINTAGE, block("peripheral_port"), Items.IRON_INGOT, 2,
                of(Element.COPPER, Forms.WIRE), 4, board(HardwareEra.VINTAGE), 1, controller(HardwareEra.VINTAGE), 1);
        // The data port of the one machine on the network, the quantum computer: light in and out of its casing.
        made(output, HardwareEra.EXA, block("data_port"), Items.IRON_INGOT, 2, ChainParts.OPTICAL_FIBRE.get(), 2,
                ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 1, board(HardwareEra.EXA), 1,
                controller(HardwareEra.EXA), 1);
    }

    /* The working blocks of the Vintage machines' first two steps, from vanilla things and from the first metals. */
    private static void steps(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item rc = block("refractory_casing").asItem();
        final Item lc = block("lined_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        grid(output, block("crusher_roll"), 1, rows("NIN", "ICI", "NIN"), 'N', ingot(Element.MANGANESE),
                'I', Items.IRON_INGOT, 'C', mc);
        grid(output, block("crusher_drive"), 1, rows(" C ", "BMB"), 'C', mc, 'B', Items.IRON_BLOCK, 'M', motor);
        grid(output, block("grinder_drum"), 1, rows("INI", "NCN", "INI"), 'I', Items.IRON_INGOT,
                'N', Items.IRON_NUGGET, 'C', mc);
        grid(output, block("grinder_drive"), 1, rows(" C ", " M ", "III"), 'C', mc, 'M', motor, 'I', Items.IRON_INGOT);
        grid(output, block("induction_furnace_coil"), 1, rows("UUU", "URU", "UUU"), 'U', Items.COPPER_INGOT,
                'R', rc);
        made(output, HardwareEra.VINTAGE, block("induction_furnace_capacitor_bank"), mc, 1, Items.COPPER_INGOT, 4,
                ingot(Element.TIN), 4);
        grid(output, block("electrolytic_cell_cell_stack"), 1, rows("UPU", "PLP", "UPU"), 'U', Items.COPPER_INGOT,
                'P', ingot(Element.LEAD), 'L', lc);
        grid(output, block("rolling_mill_mill_housing"), 1, rows("III", "ICI", " M "), 'I', Items.IRON_INGOT,
                'C', mc, 'M', motor);
        grid(output, block("rolling_mill_work_roll"), 1, rows("NIN", "ICI", "NIN"), 'N', ingot(Element.NICKEL),
                'I', Items.IRON_INGOT, 'C', mc);
        grid(output, block("rolling_mill_roller_table"), 1, rows("III", " C ", "III"), 'I', Items.IRON_INGOT,
                'C', mc);
        grid(output, block("wire_drawer_capstan"), 1, rows("D", "C", "M"), 'D', Items.DIAMOND, 'C', mc, 'M', motor);
        grid(output, block("coke_oven_oven_chamber"), 1, rows("BBB", "BRB", "BBB"), 'B', Items.BRICK, 'R', rc);
        grid(output, block("coke_oven_oven_door"), 1, rows(" I ", "IRI", " I "), 'I', Items.IRON_INGOT, 'R', rc);
        grid(output, block("coke_oven_standpipe"), 1, rows("I", "I", "R"), 'I', Items.IRON_INGOT, 'R', rc);
        grid(output, block("chemical_reactor_vessel"), 1, rows("IGI", "GLG", "IGI"), 'I', Items.IRON_INGOT,
                'G', Items.GLASS, 'L', lc);
        grid(output, block("chemical_reactor_agitator"), 1, rows("M", "L", "I"), 'M', motor, 'L', lc,
                'I', Items.IRON_INGOT);
        final Item rod = of(SeriesAlloys.STEEL, Forms.ROD);
        final Item wire = of(Element.COPPER, Forms.WIRE);
        final Item plate = steelPlate();
        grid(output, block("coil_winder_winding_head"), 1, rows("MCR"), 'M', motor, 'C', mc, 'R', rod);
        grid(output, block("coil_winder_supply_spool"), 1, rows("WRW", "WCW", " R "), 'W', wire, 'R', rod, 'C', mc);
        grid(output, block("ceramic_kiln_kiln_chamber"), 1, rows("AWA", "WRW", "AWA"),
                'A', of(SeriesCompounds.ALUMINA, Forms.DUST), 'W', wire, 'R', rc);
        grid(output, block("ceramic_kiln_kiln_car"), 1, rows(" R ", "III", "I I"), 'R', rc, 'I', Items.IRON_INGOT);
        grid(output, block("laminator_hot_platen"), 1, rows("PPP", "WCW", " P "), 'P', plate, 'W', wire, 'C', mc);
        grid(output, block("laminator_press_crown"), 1, rows("PMP", "PCP"), 'P', plate, 'M', motor, 'C', mc);
        grid(output, block("board_etcher_spray_tunnel"), 1, rows("VVV", " L ", " M "), 'V', pvc(), 'L', lc,
                'M', motor);
        grid(output, block("board_etcher_etchant_sump"), 1, rows(" L ", "V V", "VVV"), 'L', lc, 'V', pvc());
        grid(output, block("siemens_reactor_bell"), 1, rows("PGP", "PRP"), 'P', plate, 'G', Items.GLASS, 'R', rc);
        grid(output, block("siemens_reactor_base_plate"), 1, rows("WTW", "WRW"), 'W', wire,
                'T', ChainParts.TRANSFORMER.get(), 'R', rc);
        grid(output, block("crystal_puller_hot_zone"), 1, rows("KGK", "KRK"), 'K', of(SeriesCompounds.COKE,
                Forms.LUMP), 'G', Items.GLASS, 'R', rc);
        grid(output, block("crystal_puller_pull_chamber"), 1, rows("M", "S", "R"), 'M', motor, 'S', rod, 'R', rc);
        grid(output, block("wafer_saw_wire_spool"), 1, rows("SMS", " C "), 'S', rod, 'M', motor, 'C', mc);
        grid(output, block("wafer_saw_wire_web"), 1, rows("SDS", " C "), 'S', rod, 'D', Items.DIAMOND, 'C', mc);
    }

    /* The working blocks of the chip factory, the Vintage machines' third step. */
    private static void chipFactory(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item vc = block("vacuum_casing").asItem();
        final Item cc = block("clean_room_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item coil = ChainParts.COPPER_COIL.get();
        final Item transformer = ChainParts.TRANSFORMER.get();
        final Item alumina = of(SeriesCompounds.ALUMINA, Forms.DUST);
        final Item plate = steelPlate();
        final Item stainless = of(SeriesAlloys.STAINLESS_STEEL, Forms.PLATE);
        final Item glassLens = of(SeriesCompounds.GLASS, Forms.LENS);
        final Item fluorideLens = of(SeriesCompounds.CALCIUM_FLUORIDE, Forms.LENS);
        final Item molybdenum = of(Element.MOLYBDENUM, Forms.PLATE);
        final Item siliconWafer = of(Element.SILICON, Forms.WAFER);
        grid(output, block("optical_polisher_polishing_lap"), 1, rows("A A", " C ", " M "), 'A', alumina, 'C', mc,
                'M', motor);
        grid(output, block("optical_polisher_draw_tower"), 1, rows("O", "C", "M"), 'O', coil, 'C', mc, 'M', motor);
        grid(output, block("air_separation_unit_compressor"), 1, rows("PMP", "PVP", " M "), 'P', plate, 'M', motor,
                'V', vc);
        grid(output, block("air_separation_unit_adsorber"), 1, rows("PAP", " V ", " A "), 'P', plate, 'A', alumina,
                'V', vc);
        grid(output, block("air_separation_unit_column"), 1, rows(" A ", "AVA", " A "), 'A', aluminiumPlate(),
                'V', vc);
        grid(output, block("air_separation_unit_vaporizer"), 1, rows("S S", "SVS"), 'S', of(Element.ALUMINIUM,
                Forms.SHEET), 'V', vc);
        grid(output, block("display_line_fill_chamber"), 1, rows("GGG", "GV ", " M "), 'G', Items.GLASS, 'V', vc,
                'M', motor);
        grid(output, block("display_line_gantry"), 1, rows("MSM", " V "), 'M', motor, 'S',
                of(SeriesAlloys.STEEL, Forms.ROD), 'V', vc);
        // Its own deflection coils and viewing glass, its test pattern from the board: never a finished tube screen,
        // which only the Display Line the stand is a block of makes.
        made(output, HardwareEra.VINTAGE, block("display_line_test_stand"), vc, 1, board(HardwareEra.VINTAGE), 1,
                coil, 2, Items.GLASS, 2);
        grid(output, block("lithography_wafer_stage"), 1, rows(" M ", "GCG", "G G"), 'M', motor,
                'G', Items.POLISHED_GRANITE, 'C', cc);
        grid(output, block("lithography_glass_optics"), 1, rows(" L ", "LCL", " L "), 'L', glassLens, 'C', cc);
        grid(output, block("lithography_fluoride_optics"), 1, rows(" L ", "LCL", " L "), 'L', fluorideLens,
                'C', cc);
        grid(output, block("lithography_mirror_optics"), 1, rows("OSO", "OCO", " S "), 'O', molybdenum,
                'S', siliconWafer, 'C', cc);
        // The mercury light's lamp is its arc tube, the mercury sealed in it at the Display Line.
        grid(output, block("lithography_mercury_lamp"), 1, rows("GHG", " C ", " T "), 'G', Items.GLASS,
                'H', ChainParts.MERCURY_ARC_TUBE.get(), 'C', cc, 'T', transformer);
        // Each era's light is made at the bench of the era before, of that era's parts: the era's own bench takes
        // its own chips, which only its own station makes.
        made(output, HardwareEra.VINTAGE, block("lithography_krf_laser"), cc, 1, transformer, 2, glassLens, 2,
                board(HardwareEra.VINTAGE), 1);
        made(output, HardwareEra.LEGACY, block("lithography_arf_laser"), cc, 1, transformer, 2, fluorideLens, 2,
                board(HardwareEra.LEGACY), 1);
        made(output, HardwareEra.STANDARD, block("lithography_euv_source"), cc, 1, transformer, 2, molybdenum, 2,
                ingot(Element.TIN), 1, board(HardwareEra.STANDARD), 1);
        grid(output, block("plasma_etcher_etch_chamber"), 1, rows("GOG", " V ", " T "), 'G', Items.GLASS, 'O', coil,
                'V', vc, 'T', transformer);
        grid(output, block("ion_implanter_analyzer_magnet"), 1, rows("IOI", "OVO", "IOI"), 'I', Items.IRON_INGOT,
                'O', coil, 'V', vc);
        grid(output, block("ion_implanter_end_station"), 1, rows("SMS", " V "), 'S', stainless, 'M', motor, 'V', vc);
        grid(output, block("deposition_chamber_sputter_chamber"), 1, rows("SOS", " V ", " T "), 'S', stainless,
                'O', coil, 'V', vc, 'T', transformer);
        made(output, HardwareEra.VINTAGE, block("packaging_line_wire_bonder"), mc, 1, motor, 1,
                board(HardwareEra.VINTAGE), 1, ChainParts.GOLD_BONDING_WIRE.get(), 1);
        grid(output, block("packaging_line_mould_press"), 1, rows(" M ", "PCP", "PPP"), 'M', motor, 'P', plate,
                'C', mc);
        grid(output, block("prebuilder_case_lift"), 1, rows("R R", " C ", " M "), 'R', of(SeriesAlloys.STEEL,
                Forms.ROD), 'C', mc, 'M', motor);
        grid(output, block("prebuilder_parts_tray"), 1, rows("PPP", " C "), 'P', plate, 'C', mc);
        // The robot arm's shoulder joint is under its own cover, moulded of a PVC sheet.
        final ItemLike arm = block("prebuilder_robot_arm");
        made(output, HardwareEra.VINTAGE, arm, mc, 1, motor, 2, board(HardwareEra.VINTAGE), 1,
                mouldedFor(output, arm, pvc(), 1), 1);
        grid(output, block("preinstaller_cradle"), 1, rows("P P", " C "), 'P', plate, 'C', mc);
        grid(output, block("preinstaller_board_fixture"), 1, rows("G G", "PCP"), 'G', Items.GOLD_NUGGET, 'P', plate,
                'C', mc);
        made(output, HardwareEra.VINTAGE, block("preinstaller_console"), mc, 1, ChainParts.TUBE_SCREEN.get(), 1,
                board(HardwareEra.VINTAGE), 1);
        made(output, HardwareEra.VINTAGE, block("preinstaller_disk_dock"), mc, 1, board(HardwareEra.VINTAGE), 1,
                of(Element.COPPER, Forms.WIRE), 4);
        // The Injection Moulder: the clamp's platens and tie bars on its hydraulic pump, the injection unit's hopper
        // and heater bands on its screw drive.
        grid(output, block("injection_moulder_clamp"), 1, rows("PRP", "RCR", " M "), 'P', plate, 'R',
                of(SeriesAlloys.STEEL, Forms.ROD), 'C', mc, 'M', motor);
        grid(output, block("injection_moulder_injection_unit"), 1, rows(" H ", "OCO", " M "), 'H', Items.HOPPER,
                'O', coil, 'C', mc, 'M', motor);
    }

    /*
     * The Electronics Assembly Lines: the feeder bank of every era and the Vintage's and Legacy's wave solder at the
     * Crafting Table; each era's placement head at its bench, the Vintage's with its lens and each later one with the
     * era before's etched board and controller chip, its camera; each reflow oven from the Transition at its era's
     * bench with the era before's etched board.
     */
    private static void assemblyLines(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        grid(output, block("assembly_feeder_bank"), 1, rows("PPP", "MCM"), 'P', steelPlate(), 'M', motor, 'C', mc);
        grid(output, block("assembly_wave_solder"), 1, rows("TTT", " C ", "TMT"), 'T', ingot(Element.TIN), 'C', mc,
                'M', motor);
        made(output, HardwareEra.VINTAGE, block("assembly_vintage_placement_head"), mc, 1, motor, 2,
                board(HardwareEra.VINTAGE), 1, of(SeriesCompounds.GLASS, Forms.LENS), 1);
        for (int i = 1; i < ChainParts.ERAS.size(); i++) {
            final Era era = ChainParts.ERAS.get(i);
            final Era before = ChainParts.ERAS.get(i - 1);
            made(output, era, block("assembly_" + era.path() + "_placement_head"), mc, 1, motor, 2, board(before), 1,
                    controller(before), 1);
            if (era == HardwareEra.EXA) {
                // The Exa's oven in titanium, its nitrogen bottle on its side.
                made(output, era, block("assembly_exa_reflow_oven"), mc, 1, of(Element.COPPER, Forms.WIRE), 4, motor,
                        1, board(before), 1, titaniumPlate(), 1);
            } else if (!era.isAtMost(HardwareEra.LEGACY)) {
                made(output, era, block("assembly_" + era.path() + "_reflow_oven"), mc, 1,
                        of(Element.COPPER, Forms.WIRE), 4, motor, 1, board(before), 1);
            }
        }
        // The arm at the Exa line's end: three motors in its joints and its camera's lens.
        made(output, HardwareEra.EXA, block("assembly_robot_cell"), mc, 1, motor, 3, steelRod(), 2,
                controller(HardwareEra.ADVANCED), 1, glassLens(), 1);
    }

    /*
     * The blocks of the machines that make the Exa's parts: the station's mirrors of molybdenum on silicon, capped with
     * ruthenium; the bonder's head, plasma chamber and oven; and the draw tower's furnace, laser gauge, coaters,
     * capstan and winder. Those with a board of their own are made at the Advanced bench, before any Exa part is.
     */
    private static void exaMachines(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item cc = block("clean_room_casing").asItem();
        final Item rc = block("refractory_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item coil = ChainParts.COPPER_COIL.get();
        final Item wire = of(Element.COPPER, Forms.WIRE);
        final Era advanced = HardwareEra.ADVANCED;
        grid(output, block("lithography_high_na_optics"), 1, rows("MWM", "RCR", "MWM"),
                'M', of(Element.MOLYBDENUM, Forms.PLATE), 'W', of(Element.SILICON, Forms.WAFER),
                'R', nugget(Element.RUTHENIUM), 'C', cc);
        made(output, advanced, block("hybrid_bonder_bond_head"), cc, 1, motor, 2, glassLens(), 2,
                Items.POLISHED_GRANITE, 2, board(advanced), 1);
        // Its electrodes of aluminium tell it from the Plasma Etcher's chamber, which has windows.
        grid(output, block("hybrid_bonder_plasma_chamber"), 1, rows("AOA", " V ", " T "), 'A', aluminiumPlate(),
                'O', coil, 'V', block("vacuum_casing"), 'T', ChainParts.TRANSFORMER.get());
        grid(output, block("hybrid_bonder_anneal_oven"), 1, rows("WGW", "WRW"), 'W', wire, 'G', Items.GLASS, 'R', rc);
        grid(output, block("fibre_draw_tower_draw_furnace"), 1, rows("OCO", "ORO"), 'O', coil,
                'C', of(SeriesCompounds.COKE, Forms.LUMP), 'R', rc);
        grid(output, block("fibre_draw_tower_coater"), 1, rows("LGL", " M "), 'L', ChainParts.LED.get(),
                'G', Items.GLASS, 'M', mc);
        grid(output, block("fibre_draw_tower_capstan"), 1, rows("SES", " M "), 'S', steelPlate(), 'E', motor, 'M', mc);
        grid(output, block("fibre_draw_tower_winder"), 1, rows("RER", " M ", "R R"), 'R', steelRod(), 'E', motor,
                'M', mc);
        made(output, advanced, block("fibre_draw_tower_diameter_gauge"), mc, 1, glassLens(), 2, board(advanced), 1,
                controller(advanced), 1, ChainParts.LED.get(), 1);
    }

    /*
     * The Large Scale Printer: its mechanical blocks at the Crafting Table, the rollers and motor that pull the paper,
     * the ink tanks (PVC) with their pump, the heated glue pot (a coil) and its press; its Print Unit at the Legacy
     * bench, the heads a controller chip each.
     */
    private static void largeScalePrinter(final RecipeOutput output) {
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        grid(output, block("large_scale_printer_paper_feeder"), 1, rows("PPP", "RMR", "PPP"), 'P', steelPlate(),
                'R', steelRod(), 'M', motor);
        grid(output, block("large_scale_printer_inking_unit"), 1, rows("VVV", "RMR", "PPP"), 'V', pvc(),
                'R', steelRod(), 'M', motor, 'P', steelPlate());
        grid(output, block("large_scale_printer_perfect_binder"), 1, rows("PCP", "RMR", "PPP"), 'P', steelPlate(),
                'C', ChainParts.COPPER_COIL.get(), 'R', steelRod(), 'M', motor);
        made(output, HardwareEra.LEGACY, block("large_scale_printer_print_unit"), steelPlate(), 4,
                board(HardwareEra.LEGACY), 1, controller(HardwareEra.LEGACY), 4, motor, 1);
    }

    /*
     * The datacenter's cooling plant's parts at the Crafting Table: the tower's basin in steel, its louvres of
     * aluminium slats, its fill of PVC film as a real tower's, its fan's aluminium blades on a motor; the chiller's
     * evaporator lagged with wool, its condenser's copper tubes, its compressor driven by a motor.
     */
    private static void coolingPlant(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        grid(output, block("cooling_tower_basin"), 1, rows("P P", "PCP"), 'P', steelPlate(), 'C', mc);
        grid(output, block("cooling_tower_louvre"), 4, rows("AAA", "BCB", "AAA"), 'A', aluminiumPlate(),
                'B', Items.IRON_BARS, 'C', mc);
        grid(output, block("cooling_tower_fill"), 2, rows("VVV", "VCV", "VVV"), 'V', pvc(), 'C', mc);
        grid(output, block("cooling_tower_fan"), 1, rows("A A", " M ", "PCP"), 'A', aluminiumPlate(), 'M', motor,
                'P', steelPlate(), 'C', mc);
        grid(output, block("chiller_evaporator"), 1, rows("WWW", "UCU", "WWW"), 'W', Items.WHITE_WOOL,
                'U', Items.COPPER_INGOT, 'C', mc);
        grid(output, block("chiller_condenser"), 1, rows("UUU", "PCP", "UUU"), 'U', Items.COPPER_INGOT,
                'P', steelPlate(), 'C', mc);
        // The copper lines its refrigerant comes and goes by tell it from the Laminator's press.
        grid(output, block("chiller_compressor"), 1, rows("PMP", "UCU"), 'P', steelPlate(), 'M', motor,
                'U', Items.COPPER_INGOT, 'C', mc);
        // The Dry Cooler's: the copper tubes in their aluminium fins, the fan and its motor, the copper header.
        grid(output, block("dry_cooler_coil"), 1, rows("ACA", "AMA", "ACA"), 'A', aluminiumSheet(),
                'C', Items.COPPER_INGOT, 'M', mc);
        grid(output, block("dry_cooler_fan"), 1, rows("AMA", " C "), 'A', aluminiumPlate(), 'M', motor, 'C', mc);
        grid(output, block("dry_cooler_header"), 1, rows("UUU", "PCP"), 'U', Items.COPPER_INGOT, 'P', steelPlate(),
                'C', mc);
        // The CDU whole: its four ports, its two pumps' motors, its cabinet.
        grid(output, CoolingPlant.CDU.get(), 1, rows("IPO", "MCM", "IPO"), 'I', block("liquid_inlet"),
                'P', steelPlate(), 'O', block("liquid_outlet"), 'M', motor, 'C', mc);
    }

    /*
     * The Large Prebuilder's and the Large Preinstaller's own blocks, out of the small ones' and of what those are
     * made of: beams and rails of steel, the heavy arm's four motors under two of the small arm's covers, the tables
     * of its trays and the docks of its lifts, the scanner's lenses; the shelves of the disk docks, the lift's rods
     * and motors, the head's three connectors, and the console's two tubes and its keyboard.
     */
    private static void largeMachines(final RecipeOutput output) {
        final Item mc = block("machine_casing").asItem();
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item plate = steelPlate();
        final Item rod = steelRod();
        final Era vintage = HardwareEra.VINTAGE;
        grid(output, block("gantry_beam"), 1, rows("PPP", " C ", "RRR"), 'P', plate, 'C', mc, 'R', rod);
        made(output, vintage, block("heavy_robot_arm"), plate, 2, motor, 4, rod, 4, board(vintage), 1,
                MouldedParts.of("prebuilder_robot_arm").item().get(), 2);
        grid(output, block("kitting_table"), 1, rows("YYY", "PCP"), 'Y', block("prebuilder_parts_tray"), 'P', plate,
                'C', mc);
        grid(output, block("assembly_rail"), 1, rows("RRR", "PCP", "RRR"), 'R', rod, 'P', plate, 'C', mc);
        grid(output, block("chassis_dock"), 1, rows("LML", " C "), 'L', block("prebuilder_case_lift"), 'M', motor,
                'C', mc);
        made(output, vintage, block("scanner_bar"), mc, 1, glassLens(), 4, rod, 2, board(vintage), 1);
        grid(output, block("media_library"), 1, rows("DDD", "PCP"), 'D', block("preinstaller_disk_dock"), 'P', plate,
                'C', mc);
        grid(output, block("disc_lift"), 1, rows("R R", "MCM", "R R"), 'R', rod, 'M', motor, 'C', mc);
        made(output, vintage, block("plug_head"), mc, 1, MainframeModules.CONNECTOR.get(), 3, motor, 1,
                board(vintage), 1);
        made(output, vintage, block("console_tower"), plate, 2, ChainParts.TUBE_SCREEN.get(), 2,
                MainframeModules.CONSOLE_KEYBOARD.get(), 1, board(vintage), 2);
    }

    private static ItemLike block(final String id) {
        return ChainMachineBlocks.byId(id).get();
    }
}
