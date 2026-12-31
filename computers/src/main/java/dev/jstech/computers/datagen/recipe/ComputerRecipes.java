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
import static dev.jstech.computers.datagen.recipe.BenchItems.bay;
import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.caseFan;
import static dev.jstech.computers.datagen.recipe.BenchItems.chip;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperFoil;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.coreItem;
import static dev.jstech.computers.datagen.recipe.BenchItems.index;
import static dev.jstech.computers.datagen.recipe.BenchItems.item;
import static dev.jstech.computers.datagen.recipe.BenchItems.join;
import static dev.jstech.computers.datagen.recipe.BenchItems.lightPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.madeOn;
import static dev.jstech.computers.datagen.recipe.BenchItems.ofEra;
import static dev.jstech.computers.datagen.recipe.BenchItems.part;
import static dev.jstech.computers.datagen.recipe.BenchItems.polycarbonate;
import static dev.jstech.computers.datagen.recipe.BenchItems.populated;
import static dev.jstech.computers.datagen.recipe.BenchItems.pvc;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelRod;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelSheet;
import static dev.jstech.computers.datagen.recipe.BenchItems.titaniumPlate;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.mouldedFor;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.BoardJigs;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import dev.jstech.computers.hardware.QuinceMachines;
import dev.jstech.computers.registry.EmptyComputerIngredient;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import java.util.Map;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * The computers (computers/docs/design/recipes.md, "Computers"): each desk case, empty, with its metals and its front;
 * the Crafting Computer and the Cluster Management Computer as the empty Personal Computer of the same case with its
 * era's card in it for good; Quince's logic boards and desk machines by the design's own tables; and the server room:
 * the chassis and the servers, the supercomputer's nodes and racks, the rack units, the machines placed whole and the
 * HBW Interface; and Teracoin's hardware: the mining risers, the Mining Computers, the ASICs and the 3D printers.
 */
final class ComputerRecipes {

    /* Each era's Crafting Card and the card that makes a Cluster Management Computer of a Personal Computer. */
    private static final List<String> CRAFTING_CARDS = List.of("crafting_card_isa", "crafting_card_pci",
            "crafting_card_t2", "crafting_card_pcie3", "crafting_card_t4", "crafting_card_t4");
    private static final List<String> CLUSTER_CARDS = List.of("serial_console_card", "management_nic",
            "management_nic", "fabric_host_adapter", "fabric_dpu", "fabric_dpu");
    /* The drives each chassis takes from the rack's bays, by era from the Vintage, and how many U it stands. */
    private static final List<Chassis> CHASSIS = List.of(new Chassis("server", 1, new int[] {1, 2, 4, 3, 4, 4}),
            new Chassis("storage_server", 2, new int[] {4, 4, 6, 8, 10, 10}),
            new Chassis("compute_server", 2, new int[] {1, 1, 1, 1, 1, 1}));
    /* The makers' own Mainframes made at their era's bench beside the era's own; the Exa's own is IMB's. */
    private static final Map<Era, String> HOUSE_MAINFRAMES = Map.of(HardwareEra.VINTAGE, "starflare_mainframe",
            HardwareEra.LEGACY, "hyperdome_mainframe", HardwareEra.TRANSITION, "hyperdome_2_mainframe");
    /* The makers' own WAN gateways, by the era whose bench makes them. */
    private static final Map<Era, List<String>> HOUSE_GATEWAYS = Map.of(HardwareEra.VINTAGE, List.of("sun_netra_t1"),
            HardwareEra.LEGACY, List.of("sun_netra_240", "pakard_integrum_cx2600"),
            HardwareEra.TRANSITION, List.of("sun_netra_t2000", "pakard_integrum_cx2620"),
            HardwareEra.STANDARD, List.of("prophet_netra_sparc_t4_1", "pakard_integrum_cx2800_i2"),
            HardwareEra.ADVANCED, List.of("prophet_netra_sparc_s7_2", "pakard_integrum_cx2800_i6"));

    private ComputerRecipes() {
    }

    static void write(final RecipeOutput output) {
        deskComputers(output);
        quinceBoards(output);
        quinceMachines(output);
        serverRoom(output);
        teracoin(output);
    }

    /*
     * Each case gives the Personal Computer of its look: its metals and its front, the era's etched board (the panel
     * with the power switch and the lights), two copper wires and its own bezel, moulded of a sheet of PVC to the
     * Legacy and of polycarbonate after. Of the same case, the Crafting and the Cluster Management Computers take the
     * empty one and their card.
     */
    private static void deskComputers(final RecipeOutput output) {
        computer(output, HardwareEra.VINTAGE, "vintage_", steelPlate(), 6);
        computer(output, HardwareEra.LEGACY, "legacy_", steelPlate(), 6, aluminiumPlate(), 2);
        computer(output, HardwareEra.TRANSITION, "transition_", steelPlate(), 4, aluminiumPlate(), 4);
        computer(output, HardwareEra.STANDARD, "", steelPlate(), 4, aluminiumPlate(), 4);
        computer(output, HardwareEra.STANDARD, "high_performance_", steelPlate(), 4, aluminiumPlate(), 4,
                steelSheet(), 2);
        computer(output, HardwareEra.STANDARD, "aesthetic_", steelPlate(), 4, aluminiumPlate(), 4, Items.GLASS_PANE, 2);
        computer(output, HardwareEra.ADVANCED, "advanced_", steelPlate(), 4, aluminiumPlate(), 4);
        computer(output, HardwareEra.ADVANCED, "advanced_high_performance_", steelPlate(), 4, aluminiumPlate(), 4,
                steelSheet(), 2);
        computer(output, HardwareEra.ADVANCED, "advanced_aesthetic_", steelPlate(), 4, aluminiumPlate(), 4,
                Items.GLASS_PANE, 2);
        computer(output, HardwareEra.EXA, "exa_", steelPlate(), 4, titaniumPlate(), 4);
        computer(output, HardwareEra.EXA, "exa_high_performance_", steelPlate(), 4, titaniumPlate(), 4, steelSheet(),
                2);
        computer(output, HardwareEra.EXA, "exa_aesthetic_", steelPlate(), 4, titaniumPlate(), 4, Items.GLASS_PANE, 2);
        // The Workstation Computers: a PC's case grown for two processors, eight modules and four disks.
        workstation(output, HardwareEra.VINTAGE, "vintage_");
        workstation(output, HardwareEra.LEGACY, "legacy_");
        workstation(output, HardwareEra.TRANSITION, "transition_");
        workstation(output, HardwareEra.STANDARD, "");
        workstation(output, HardwareEra.ADVANCED, "advanced_");
        workstation(output, HardwareEra.EXA, "exa_");
        for (final HouseWorkstation machine : HouseWorkstations.ALL) {
            houseWorkstation(output, machine);
        }
        for (final FloorServer model : FloorServers.ALL) {
            floorServer(output, model);
        }
    }

    /*
     * A Floor Server, its case alone (its server's board and parts go in at its assembly): ten steel plates and four
     * of its era's light metal for the case lying on the floor, five of the era's case fans for its wall of fans, two
     * of its etched boards, six copper wires, two aluminium sheets for the drive cage, and its own bezel, moulded of a
     * sheet of PVC to the Legacy and of two of polycarbonate after.
     */
    private static void floorServer(final RecipeOutput output, final FloorServer model) {
        final Era era = model.era();
        final Item block = item(model.model());
        final int sheets = era.isAtMost(HardwareEra.LEGACY) ? 1 : 2;
        made(output, era, block, steelPlate(), 10, lightPlate(era), 4, caseFan(era), 5, board(era), 2,
                copperWire(), 6, aluminiumSheet(), 2, mouldedFor(output, block, bezelPlastic(era), sheets), 1);
    }

    /*
     * A Workstation Computer: more steel than the era's PC and its light metal, the era's etched board, four copper
     * wires, two of the era's case fans, and its own bezel, moulded of a sheet of PVC to the Legacy and of two of
     * polycarbonate after.
     */
    private static void workstation(final RecipeOutput output, final Era era, final String look) {
        final Item workstation = item(look + "workstation_computer");
        final int sheets = era.isAtMost(HardwareEra.LEGACY) ? 1 : 2;
        made(output, era, workstation, steelPlate(), 6, lightPlate(era), 4, board(era), 1, copperWire(), 4,
                caseFan(era), 2, mouldedFor(output, workstation, bezelPlastic(era), sheets), 1);
    }

    /*
     * One of Sun's or Pakard's workstations, its case alone (its board and parts come apart): its steel, three in a
     * pizza box a quarter block high, four in the Ultra 1, a desktop half a block high, six in a tower; the era's
     * etched board, two copper wires, its case fans and its own bezel, moulded of a sheet of PVC.
     */
    private static void houseWorkstation(final RecipeOutput output, final HouseWorkstation machine) {
        final Era era = machine.era();
        final Item block = item(machine.model());
        final int steel = machine.pizza() ? (machine == HouseWorkstations.ULTRA_1 ? 4 : 3) : 6;
        made(output, era, block, steelPlate(), steel, board(era), 1, copperWire(), 2, caseFan(era), machine.fans(),
                mouldedFor(output, block, bezelPlastic(era), 1), 1);
    }

    private static void computer(final RecipeOutput output, final Era era, final String look,
                                 final Object... metals) {
        final Item pc = item(look + "personal_computer");
        made(output, era, pc, join(metals, front(output, era, pc)));
        made(output, era, item(look + "crafting_computer"), empty(pc), 1, item(CRAFTING_CARDS.get(index(era))), 1);
        made(output, era, item(look + "cluster_management_computer"), empty(pc), 1,
                item(CLUSTER_CARDS.get(index(era))), 1);
    }

    /*
     * Quince's logic boards, by the motherboards' rule with the numbers of the real machines of each year, each
     * assembled on its own jig.
     */
    private static void quinceBoards(final RecipeOutput output) {
        final Era v = HardwareEra.VINTAGE;
        final Era l = HardwareEra.LEGACY;
        final Era t = HardwareEra.TRANSITION;
        final Era s = HardwareEra.STANDARD;
        final Era a = HardwareEra.ADVANCED;
        logicBoard(output, v, "russet_128k",populated(v), 1, part("socket_quince_dip64"), 1,
                part("memory_slot_simm"), 4, part("storage_ide"), 1, part("power_at"), 1);
        logicBoard(output, l, "qrusset_g3",populated(l), 1, part("socket_quince_card"), 1,
                part("memory_slot_sdram"), 2, part("storage_ide"), 1, part("power_atx20"), 1);
        logicBoard(output, l, "power_g4",populated(l), 2, part("socket_quince_card"), 2,
                part("memory_slot_ddr"), 4, part("storage_ide"), 2, part("power_atx20"), 1, part("power_eps"), 2,
                part("expansion_slot_agp"), 1, part("expansion_slot_pci"), 4);
        logicBoard(output, l, "qserve_legacy",populated(l), 2, part("socket_quince_card"), 2,
                part("memory_slot_ddr"), 4, part("expansion_slot_pci"), 2, part("storage_ide"), 2,
                part("power_atx20"), 1, part("power_eps"), 2);
        logicBoard(output, t, "pro_2006",populated(t), 2, part("socket_lga_771"), 2,
                part("memory_slot_ddr2"), 8, part("expansion_slot_pcie"), 4, part("storage_sata"), 4,
                part("power_atx24"), 1, part("power_eps"), 2);
        logicBoard(output, t, "qrusset_white",populated(t), 1, part("socket_lga_775"), 1,
                part("memory_slot_ddr2"), 2, part("storage_sata"), 1, part("power_atx24"), 1);
        logicBoard(output, t, "qserve_transition",populated(t), 2, part("socket_lga_771"), 2,
                part("memory_slot_ddr2"), 8, part("expansion_slot_pcie"), 2, part("storage_sata"), 3,
                part("power_atx24"), 1, part("power_eps"), 2);
        logicBoard(output, t, "mainframe_t",populated(t), 2, part("socket_lga_771"), 4,
                part("memory_slot_ddr2"), 16, part("expansion_slot_pcie"), 6, part("storage_sata"), 4,
                part("power_atx24"), 1, part("power_eps"), 4);
        logicBoard(output, s, "qrusset_thin",populated(s), 1, part("socket_lga_1155"), 1,
                part("memory_slot_ddr3"), 4, part("storage_sata"), 1, part("power_atx24"), 1);
        logicBoard(output, s, "pro_2019",populated(s), 2, part("socket_lga_2011"), 1,
                part("memory_slot_ddr3"), 4, part("expansion_slot_pcie"), 2, part("storage_sata"), 1,
                part("power_atx24"), 1);
        logicBoard(output, s, "qserve_standard",populated(s), 2, part("socket_lga_2011"), 2,
                part("memory_slot_ddr3"), 12, part("expansion_slot_pcie"), 2, part("storage_sata"), 3,
                part("power_atx24"), 1, part("power_eps"), 2);
        logicBoard(output, s, "mainframe_s",populated(s), 2, part("socket_lga_2011"), 4,
                part("memory_slot_ddr3"), 32, part("expansion_slot_pcie"), 6, part("storage_sata"), 4,
                part("power_atx24"), 1, part("power_eps"), 4);
        logicBoard(output, a, "russet_studio",populated(a), 1, part("socket_quince_q"), 1,
                part("memory_slot_ddr5"), 2, part("storage_m2"), 1, part("power_atx24"), 1);
        logicBoard(output, a, "qrusset_colour",populated(a), 1, part("socket_quince_q"), 1,
                part("storage_m2"), 1, part("power_atx24"), 1);
        logicBoard(output, a, "qserve_advanced",populated(a), 2, part("socket_quince_q"), 1,
                part("memory_slot_ddr5"), 8, part("expansion_slot_pcie"), 2, part("storage_m2"), 4,
                part("power_atx24"), 1);
        logicBoard(output, a, "mainframe_a",populated(a), 2, part("socket_quince_q"), 4,
                part("memory_slot_ddr5"), 32, part("expansion_slot_pcie"), 6, part("storage_m2"), 4,
                part("power_atx24"), 1, part("power_eps"), 4);
    }

    /*
     * Quince's desk machines by the cases' rule, with the real machine's materials and, in an all-in-one, the era's
     * screen. A machine sold in several colours is made in its first, and its first, empty, dyed into the others.
     */
    private static void quinceMachines(final RecipeOutput output) {
        final Item wire = copperWire();
        made(output, HardwareEra.VINTAGE, item("russet_128k"), pvc(), 5, ChainParts.TUBE_SCREEN.get(), 1,
                board(HardwareEra.VINTAGE), 1, wire, 2);
        made(output, HardwareEra.LEGACY, item("qrusset_g3_bondi"), polycarbonate(), 4, ChainParts.TUBE_SCREEN.get(),
                1, board(HardwareEra.LEGACY), 1, wire, 2, pvc(), 1);
        made(output, HardwareEra.LEGACY, item("russet_power_g4"), steelPlate(), 4, polycarbonate(), 2,
                board(HardwareEra.LEGACY), 1, wire, 2, pvc(), 1);
        made(output, HardwareEra.TRANSITION, item("russet_pro_t"), aluminiumPlate(), 6, aluminiumSheet(), 2,
                board(HardwareEra.TRANSITION), 1, wire, 2, polycarbonate(), 1);
        made(output, HardwareEra.TRANSITION, item("qrusset_white"), polycarbonate(), 5, ChainParts.LCD_SCREEN.get(),
                1, board(HardwareEra.TRANSITION), 1, wire, 2);
        made(output, HardwareEra.STANDARD, item("qrusset_thin"), aluminiumPlate(), 4, ChainParts.LED_SCREEN.get(), 1,
                Items.GLASS_PANE, 1, board(HardwareEra.STANDARD), 1, wire, 2, polycarbonate(), 1);
        made(output, HardwareEra.STANDARD, item("russet_pro_s"), aluminiumPlate(), 4, steelRod(), 2,
                board(HardwareEra.STANDARD), 1, wire, 2, polycarbonate(), 1);
        made(output, HardwareEra.ADVANCED, item("russet_studio"), aluminiumPlate(), 6, board(HardwareEra.ADVANCED), 1,
                wire, 2, polycarbonate(), 1);
        made(output, HardwareEra.ADVANCED, item("qrusset_colour_blue"), aluminiumPlate(), 4,
                ChainParts.SELF_LIT_PANEL.get(), 1, Items.GLASS_PANE, 1, board(HardwareEra.ADVANCED), 1, wire, 2,
                polycarbonate(), 1);
        // Its other colours are its first dyed at a crafting table, empty, so no dye eats a computer's parts.
        final List<Item> flavourDyes = List.of(Items.BLUE_DYE, Items.RED_DYE, Items.LIME_DYE, Items.PURPLE_DYE,
                Items.ORANGE_DYE);
        for (int i = 1; i < QuinceMachines.G3_FLAVOURS.size(); i++) {
            dyed(output, item("qrusset_g3_bondi"), flavourDyes.get(i - 1),
                    item("qrusset_g3_" + QuinceMachines.G3_FLAVOURS.get(i)));
        }
        final List<Item> colourDyes = List.of(Items.GREEN_DYE, Items.PINK_DYE, Items.LIGHT_GRAY_DYE,
                Items.YELLOW_DYE, Items.ORANGE_DYE, Items.PURPLE_DYE);
        for (int i = 1; i < QuinceMachines.COLOURS.size(); i++) {
            dyed(output, item("qrusset_colour_blue"), colourDyes.get(i - 1),
                    item("qrusset_colour_" + QuinceMachines.COLOURS.get(i)));
        }
        // Its Crafting Computers: the Russet Pros' boards seat three cards and the Studio's none, a Crafting
        // Computer's four.
        quinceCraftingComputer(output, HardwareEra.TRANSITION, "russet_pro_t", "pro_2006", 1);
        quinceCraftingComputer(output, HardwareEra.STANDARD, "russet_pro_s", "pro_2019", 1);
        quinceCraftingComputer(output, HardwareEra.ADVANCED, "russet_studio", "russet_studio", 4);
    }

    /*
     * One of Quince's Crafting Computers as the others are made, the empty desk {@code machine} whose case it wears
     * with its era's Crafting Card in it for good; and its own board, that machine's {@code board} with the
     * {@code slots} PCIe slots it lacks, on that board's jig as every board is.
     */
    private static void quinceCraftingComputer(final RecipeOutput output, final Era era, final String machine,
                                               final String board, final int slots) {
        made(output, era, item(machine + "_crafting_computer"), empty(item(machine)), 1,
                item(CRAFTING_CARDS.get(index(era))), 1);
        madeOn(output, era, item("quince_board_crafting_" + board), BoardJigs.ofQuince(board).item().get(),
                item("quince_board_" + board), 1, part("expansion_slot_pcie"), slots);
    }

    /* Quince's logic board {@code board}, "russet_128k", of {@code ingredients}, assembled on its own jig. */
    private static void logicBoard(final RecipeOutput output, final Era era, final String board,
                                   final Object... ingredients) {
        madeOn(output, era, item("quince_board_" + board), BoardJigs.ofQuince(board).item().get(), ingredients);
    }

    /* {@code into} at a crafting table: {@code computer}, empty, and {@code dye}. */
    private static void dyed(final RecipeOutput output, final Item computer, final Item dye, final Item into) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, into).requires(empty(computer)).requires(dye)
                .unlockedBy("has_it", InventoryChangeTrigger.TriggerInstance.hasItems(computer))
                .save(output, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "crafting/"
                        + BuiltInRegistries.ITEM.getKey(into).getPath()));
    }

    /*
     * The server room. A chassis is two steel plates for every U, an aluminium front, the desk cases' front with its
     * own bezel and the connectors of the drives it takes from the rack's bays; a server, its chassis with two of its
     * era's case fans for every U and its rails, two steel rods. A rack's door is a bezel moulded of a sheet, a
     * mainframe's of two, of the desk cases' plastic. The rest each at its era's bench.
     */
    /*
     * Teracoin's hardware (computers/docs/design/teracoin.md): a mining riser its small board with a PCIe x16 slot, the
     * USB cable to the x1 adapter (copper wire, more of it each era, and a PVC jacket) and the adapter's gold edge; a
     * Mining Computer an open frame of steel rods and plates with its panel and its wires. An ASIC is built as the real
     * one: three hashboards of Blockwright's hashing chips of its era, the control board's controller, its fans and its
     * supply inside (a transformer for every 300 W it draws), in an aluminium case. A 3D printer is the real one's
     * parts: the Prosa an aluminium frame, smooth rods, five stepper motors, its heater (a copper coil), the spring
     * steel sheet and its screen; the Rattan a closed steel box with its glass door, four steppers, the belt that is
     * its bed (PVC), its heater and its light.
     */
    private static void teracoin(final RecipeOutput output) {
        final List<Era> mining = List.of(HardwareEra.TRANSITION, HardwareEra.STANDARD, HardwareEra.ADVANCED,
                HardwareEra.EXA);
        final int[] wires = {2, 3, 4, 4};
        final int[] rods = {8, 12, 16, 16};
        final int[] plates = {2, 4, 4, 4};
        for (int i = 0; i < mining.size(); i++) {
            final Era era = mining.get(i);
            made(output, era, item("mining_riser_" + era.path()), board(era), 1, part("expansion_slot_pcie"), 1,
                    copperWire(), wires[i], pvc(), 1, Items.GOLD_NUGGET, 1);
            made(output, era, item("mining_computer_" + era.path()), steelRod(), rods[i], steelPlate(), plates[i],
                    board(era), 1, copperWire(), 2);
        }
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item coil = ChainParts.COPPER_COIL.get();
        final Item transformer = ChainParts.TRANSFORMER.get();
        final Era standard = HardwareEra.STANDARD;
        final Era advanced = HardwareEra.ADVANCED;
        made(output, standard, item("asic_forge_s1"), aluminiumPlate(), 2, board(standard), 3,
                chip(ChainChips.HASHING, standard, ""), 12, controller(standard), 1, caseFan(standard), 2, transformer,
                5, copperWire(), 4);
        made(output, advanced, item("asic_forge_a2"), aluminiumPlate(), 2, board(advanced), 3,
                chip(ChainChips.HASHING, advanced, ""), 16, controller(advanced), 1, caseFan(advanced), 4, transformer,
                11, copperWire(), 4);
        made(output, standard, item("prosa_i3_mk3"), aluminiumPlate(), 2, steelRod(), 4, motor, 5, board(standard), 1,
                controller(standard), 1, coil, 1, steelPlate(), 1, ChainParts.LCD_SCREEN.get(), 1);
        made(output, advanced, item("rattan_lab_x1"), steelPlate(), 4, Items.GLASS_PANE, 2, motor, 4, pvc(), 1,
                board(advanced), 1, controller(advanced), 1, coil, 1, ChainParts.LED.get(), 1);
        // The cold wallet: a small screen on its board, its controller holding the key, in a polycarbonate case.
        final Era transition = HardwareEra.TRANSITION;
        made(output, transition, item("vaultis_coldkey"), ChainParts.LCD_SCREEN.get(), 1, board(transition), 1,
                controller(transition), 1, polycarbonate(), 1, copperFoil(), 1);
        // The shop's kiosk: its payment terminal, a reader and PIN pad on a board, then the kiosk round it.
        made(output, standard, ChainParts.PAYMENT_TERMINAL.get(), ChainParts.LCD_SCREEN.get(), 1, board(standard), 1,
                controller(standard), 1, ChainParts.COPPER_COIL.get(), 1, polycarbonate(), 1);
        made(output, standard, item("crypto_shop_terminal"), steelPlate(), 6, ComputingModule.TOUCH_MONITOR.get(), 1,
                ChainParts.PAYMENT_TERMINAL.get(), 1, board(standard), 1, controller(standard), 1,
                Items.GOLD_NUGGET, 2);
    }

    private static void serverRoom(final RecipeOutput output) {
        final Item rod = steelRod();
        final Item wire = copperWire();
        for (final Era era : ChainParts.ERAS) {
            for (final Chassis chassis : CHASSIS) {
                final Item made = ofEra(era, chassis.id() + "_case");
                made(output, era, made, join(new Object[] {steelPlate(), 2 * chassis.units(), lightPlate(era), 1},
                        front(output, era, made), bays(era, chassis.drives()[index(era)])));
                made(output, era, ofEra(era, chassis.id()), made, 1, caseFan(era), 2 * chassis.units(), rod, 2);
            }
            final Item rack = ofEra(era, "server_rack");
            made(output, era, rack, steelPlate(), 12, rod, 4, caseFan(era), 2, board(era), 1, bay(era), 8,
                    mouldedFor(output, rack, bezelPlastic(era), 1), 1);
            made(output, era, ofEra(era, "kvm_switch"), steelPlate(), 2, board(era), 1, controller(era), 1, wire, 4);
            final Item mainframe = ofEra(era, "mainframe");
            made(output, era, mainframe, steelPlate(), 12, lightPlate(era), 4, caseFan(era), 4, board(era), 2, wire,
                    8, mouldedFor(output, mainframe, bezelPlastic(era), 2), 1);
            // About half of what the Mainframe's cabinet takes, with its own door.
            final Item subframe = ofEra(era, "subframe");
            made(output, era, subframe, steelPlate(), 6, lightPlate(era), 2, caseFan(era), 2, board(era), 1, wire, 4,
                    mouldedFor(output, subframe, bezelPlastic(era), 1), 1);
            made(output, era, ofEra(era, "wan_gateway"), steelPlate(), 16, lightPlate(era), 4, caseFan(era), 4,
                    board(era), 2, wire, 8, controller(era), 4);
        }
        final Era s = HardwareEra.STANDARD;
        final Era a = HardwareEra.ADVANCED;
        made(output, s, item("supercomputer_node"), join(new Object[] {steelPlate(), 4, aluminiumPlate(), 1},
                front(s), new Object[] {part("storage_sata"), 1, caseFan(s), 4, rod, 2}));
        made(output, a, item("advanced_supercomputer_node"), join(new Object[] {steelPlate(), 8, aluminiumPlate(), 1},
                front(a), new Object[] {part("storage_sata"), 2, caseFan(a), 4, rod, 2}));
        final Era e = HardwareEra.EXA;
        made(output, e, item("exa_supercomputer_node"), join(new Object[] {steelPlate(), 8, titaniumPlate(), 1},
                front(e), new Object[] {bay(e), 2, caseFan(e), 4, rod, 2}));
        for (final Era era : List.of(s, a, e)) {
            made(output, era, ofEra(era, "supercomputer_rack"), steelPlate(), 12, rod, 4, caseFan(era), 4,
                    board(era), 1, bay(era), 8, ChainParts.LED.get(), 4, coreItem("copper_pipe"), 2);
            made(output, era, ofEra(era, "fibre_optic_interface"), steelPlate(), 2, board(era), 1, controller(era),
                    1, ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 2, ChainParts.OPTICAL_FIBRE.get(),
                    era == s ? 2 : 4);
            made(output, era, ofEra(era, "hbw_interface"), steelPlate(), 2, board(era), 1, controller(era), 2,
                    part("expansion_slot_pcie"), 6, ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 2,
                    ChainParts.OPTICAL_FIBRE.get(), 2);
        }
        aiRacks(output, rod, wire);
        made(output, s, item("drive_shelf"), steelPlate(), 4, board(s), 1, part("storage_sata"), 10, caseFan(s), 2);
        for (final Era era : List.of(HardwareEra.TRANSITION, s, a)) {
            final Item mainframe = item("quince_mainframe_" + era.path());
            made(output, era, mainframe, aluminiumPlate(), 16, caseFan(era), 4, board(era), 2, wire, 8,
                    Items.GLASS_PANE, 2, mouldedFor(output, mainframe, polycarbonate(), 2), 1);
            // Quince's gateway is the era's gateway in aluminium, its moulded bezel its own, as the Mainframe's is.
            final Item gateway = item("quince_wan_gateway_" + era.path());
            made(output, era, gateway, aluminiumPlate(), 20, caseFan(era), 4, board(era), 2, wire, 8,
                    controller(era), 4, Items.GLASS_PANE, 2, mouldedFor(output, gateway, polycarbonate(), 2), 1);
        }
        // The makers' own Mainframes are their era's Mainframe in their own dress, their bezels of polycarbonate.
        for (final Map.Entry<Era, String> house : HOUSE_MAINFRAMES.entrySet()) {
            final Era era = house.getKey();
            final Item mainframe = item(house.getValue());
            made(output, era, mainframe, steelPlate(), 12, aluminiumPlate(), 4, caseFan(era), 4, board(era), 2, wire,
                    8, mouldedFor(output, mainframe, polycarbonate(), 2), 1);
        }
        // Their gateways are the era's gateway, two steel plates fewer for the maker's own bezel.
        for (final Map.Entry<Era, List<String>> house : HOUSE_GATEWAYS.entrySet()) {
            final Era era = house.getKey();
            for (final String id : house.getValue()) {
                final Item gateway = item(id);
                made(output, era, gateway, steelPlate(), 14, aluminiumPlate(), 4, caseFan(era), 4, board(era), 2,
                        wire, 8, controller(era), 4,
                        mouldedFor(output, gateway, bezelPlastic(era), era.isAtLeast(HardwareEra.TRANSITION) ? 2 : 1),
                        1);
            }
        }
        // A qServe is a 1U of aluminium: its chassis, then the chassis with its fans and its rails, as a server is.
        final int[] qserveDrives = {0, 4, 3, 3, 4};
        for (final Era era : List.of(HardwareEra.LEGACY, HardwareEra.TRANSITION, s, a)) {
            final Item chassis = item("qserve_" + era.path() + "_case");
            made(output, era, chassis, join(new Object[] {aluminiumPlate(), 3}, front(era),
                    bays(era, qserveDrives[index(era)])));
            made(output, era, item("qserve_" + era.path()), chassis, 1, caseFan(era), 2, rod, 2);
        }
        // Pakard's NS16200 is made as a qServe is, its 2U chassis in aluminium with its two drives' ports, and a
        // second etched board: the logic that runs in step with its partner is there twice. That board is also what
        // keeps its chassis out of the qServe's, which would otherwise take its whole list and a drive's port more.
        final Era t = HardwareEra.TRANSITION;
        final Item ns16200Case = item("pakard_ns16200_case");
        made(output, t, ns16200Case, join(new Object[] {aluminiumPlate(), 3, board(t), 2, copperWire(), 2,
                bezelPlastic(t), 1}, bays(t, 2)));
        made(output, t, item("pakard_ns16200"), ns16200Case, 1, caseFan(t), 2, rod, 2);
    }

    /* The desk cases' front: the era's etched board, two copper wires and {@code product}'s own bezel. */
    private static Object[] front(final RecipeOutput output, final Era era, final Item product) {
        return new Object[] {board(era), 1, copperWire(), 2, mouldedFor(output, product, bezelPlastic(era), 1), 1};
    }

    /* The front of a case with no bezel of its own, a supercomputer node's or a qServe's: the bezel's sheet, loose. */
    private static Object[] front(final Era era) {
        return new Object[] {board(era), 1, copperWire(), 2, bezelPlastic(era), 1};
    }

    /* The plastic of the desk cases' bezels: PVC to the Legacy, polycarbonate after. */
    private static Item bezelPlastic(final Era era) {
        return era.isAtMost(HardwareEra.LEGACY) ? pvc() : polycarbonate();
    }

    /* The connectors of {@code drives} bays: an IDE header for every two to the Legacy, one for each after. */
    private static Object[] bays(final Era era, final int drives) {
        return new Object[] {bay(era), era.isAtMost(HardwareEra.LEGACY) ? (drives + 1) / 2 : drives};
    }

    /*
     * The AI Racks and their units, of the Standard and the Advanced, on their benches (computers/docs/design/ai.md):
     * the AI Server built as every server is, its case first and then what cools it, the two together the AI Server's
     * whole recipe; the rack's water through a Liquid Inlet and a Liquid Outlet, the same as the machines'.
     */
    private static void aiRacks(final RecipeOutput output, final Item rod, final Item wire) {
        final Item inlet = ChainMachineBlocks.LIQUID_INLET.get().asItem();
        final Item outlet = ChainMachineBlocks.LIQUID_OUTLET.get().asItem();
        final Item pipe = coreItem("copper_pipe");
        for (final Era era : List.of(HardwareEra.STANDARD, HardwareEra.ADVANCED, HardwareEra.EXA)) {
            final boolean standard = era.equals(HardwareEra.STANDARD);
            final Item serverCase = ofEra(era, "ai_server_case");
            made(output, era, serverCase, steelPlate(), 4, board(era), 2, controller(era), 2,
                    part("expansion_slot_pcie"), 8, part("power_eps"), 4);
            made(output, era, ofEra(era, "ai_server"), serverCase, 1, standard ? caseFan(era) : pipe, standard ? 4 : 2);
            made(output, era, ofEra(era, "gpu_interconnect_switch"), steelPlate(), 2, board(era), 1, controller(era), 8,
                    wire, 8, caseFan(era), 2);
            made(output, era, ofEra(era, "rack_cdu"), steelPlate(), 2, pipe, 4, ChainParts.ELECTRIC_MOTOR.get(), 2,
                    board(era), 1, controller(era), 1, inlet, 1, outlet, 1);
            made(output, era, ofEra(era, "ai_power_shelf"), steelPlate(), 2, ChainParts.TRANSFORMER.get(), 6,
                    controller(era), 1, wire, 8, board(era), 1);
            made(output, era, ofEra(era, "high_compute_switch"), steelPlate(), 2, board(era), 1, controller(era), 4,
                    copperFoil(), 8, caseFan(era), 2);
            made(output, era, ofEra(era, "ai_rack"), steelPlate(), 12, rod, 4, board(era), 1, pipe, 4, inlet, 1,
                    outlet, 1, ChainParts.LED.get(), 4);
        }
        // The Cerebrum CS-3: its wafer-scale engine in a water-cooled frame, the water through an inlet and outlet.
        final Era advanced = HardwareEra.ADVANCED;
        made(output, advanced, ComputingModule.CEREBRUM_CS3.get(), chip(ChainChips.PROCESSORS, advanced, "wse_3"), 1,
                steelPlate(), 8, pipe, 4, inlet, 1, outlet, 1, controller(advanced), 4, board(advanced), 2,
                ChainParts.TRANSFORMER.get(), 4, ChainParts.OPTICAL_FIBRE.get(), 4);
    }

    private static Ingredient empty(final Item computer) {
        return new EmptyComputerIngredient(computer).toVanilla();
    }

    /* A server chassis: its id, the U it stands and the drives it takes by era. */
    private record Chassis(String id, int units, int[] drives) {
    }
}
