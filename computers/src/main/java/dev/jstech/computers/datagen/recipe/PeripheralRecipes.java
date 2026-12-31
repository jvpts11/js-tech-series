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
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperFoil;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.glassLens;
import static dev.jstech.computers.datagen.recipe.BenchItems.item;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.memory;
import static dev.jstech.computers.datagen.recipe.BenchItems.ofEra;
import static dev.jstech.computers.datagen.recipe.BenchItems.part;
import static dev.jstech.computers.datagen.recipe.BenchItems.plastic;
import static dev.jstech.computers.datagen.recipe.BenchItems.polycarbonate;
import static dev.jstech.computers.datagen.recipe.BenchItems.pvc;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelRod;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelSheet;
import static dev.jstech.computers.datagen.recipe.BenchItems.titaniumPlate;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.dust;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.mouldedFor;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.nugget;
import static dev.jstech.computers.datagen.recipe.ChainRecipeItems.of;

import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ExaParts;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.SeriesAlloys;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.material.Forms;
import java.util.List;
import java.util.Map;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * The peripherals and the media (computers/docs/design/recipes.md, "Peripherals and media"), each at the bench of its
 * era: the monitors, the printers, the drives and the Dock Station, the speakers, the Redstone Interfaces, the hubs,
 * the Pattern Encoders and the Network Gateway, and the writable media. The media pressed with their content are
 * never made: they are found, bought and copied onto the blank ones.
 */
final class PeripheralRecipes {

    /* The drive each era's Pattern Encoder writes its era's medium with; the Standard's writes a USB stick. */
    private static final Map<Era, String> ENCODER_DRIVES = Map.of(HardwareEra.VINTAGE, "floppy_drive",
            HardwareEra.LEGACY, "internal_cd_drive", HardwareEra.TRANSITION, "internal_dvd_drive",
            HardwareEra.ADVANCED, "internal_blu_ray_drive", HardwareEra.EXA, "internal_blu_ray_drive");

    private PeripheralRecipes() {
    }

    static void write(final RecipeOutput output) {
        monitors(output);
        printers(output);
        drives(output);
        speakers(output);
        devices(output);
        media(output);
        seismic(output);
    }

    /*
     * The seismic survey: a Geophone is a spike of steel under a coil on a ferrite magnet, in its polycarbonate case,
     * as a real one is; the Seismic Survey Station its line of eight, the two motors that drive its reaction mass, its
     * steel skid and frame, its recorder (etched boards, controller chips) and the disk it records the survey on.
     */
    private static void seismic(final RecipeOutput output) {
        made(output, HardwareEra.STANDARD, item("geophone"), ChainParts.COPPER_COIL.get(), 1,
                ChainParts.FERRITE.get(), 1, steelRod(), 1, polycarbonate(), 1);
        made(output, HardwareEra.STANDARD, item("seismic_survey_station"), item("geophone"), 8,
                ChainParts.ELECTRIC_MOTOR.get(), 2, steelPlate(), 10, board(HardwareEra.STANDARD), 2,
                controller(HardwareEra.STANDARD), 2, item("disk_hdd_1t"), 1);
    }

    /*
     * The Display Line's screen of its era, an etched board and the monitor's own bezel, moulded of 2 PVC sheets
     * (Vintage) or 2 polycarbonate. The Vintage tubes differ by their phosphor: white (the tube's own zinc sulfide),
     * green (doped with copper), amber (with manganese), and the CGA's colours (both, behind a steel shadow mask),
     * which the Legacy's colour tube has.
     */
    private static void monitors(final RecipeOutput output) {
        final Era v = HardwareEra.VINTAGE;
        final Era l = HardwareEra.LEGACY;
        final Item tube = ChainParts.TUBE_SCREEN.get();
        final Item copper = nugget(Element.COPPER);
        final Item manganese = dust(Element.MANGANESE);
        made(output, v, item("mono_i_monitor"), tube, 1, board(v), 1, bezel(output, "mono_i_monitor", pvc()), 1);
        made(output, v, item("vintage_monitor"), tube, 1, board(v), 1, bezel(output, "vintage_monitor", pvc()), 1,
                copper, 1);
        made(output, v, item("amber_monitor"), tube, 1, board(v), 1, bezel(output, "amber_monitor", pvc()), 1,
                manganese, 1);
        made(output, v, item("cga_monitor"), tube, 1, board(v), 1, bezel(output, "cga_monitor", pvc()), 1,
                steelSheet(), 1, copper, 1, manganese, 1);
        made(output, l, item("legacy_monitor"), tube, 1, board(l), 1, bezel(output, "legacy_monitor",
                polycarbonate()), 1, steelSheet(), 1, copper, 1, manganese, 1);
        made(output, HardwareEra.TRANSITION, item("transition_monitor"), ChainParts.LCD_SCREEN.get(), 1,
                board(HardwareEra.TRANSITION), 1, bezel(output, "transition_monitor", polycarbonate()), 1);
        made(output, HardwareEra.STANDARD, item("monitor"), ChainParts.LED_SCREEN.get(), 1,
                board(HardwareEra.STANDARD), 1, bezel(output, "monitor", polycarbonate()), 1);
        made(output, HardwareEra.ADVANCED, item("color_monitor"), ChainParts.SELF_LIT_PANEL.get(), 1,
                board(HardwareEra.ADVANCED), 1, bezel(output, "color_monitor", polycarbonate()), 1);
        // Quince's displays: the era's monitor framed in aluminium, each with its own moulded polycarbonate bezel.
        made(output, l, item("quince_legacy_monitor"), tube, 1, board(l), 1, bezel(output, "quince_legacy_monitor",
                polycarbonate()), 1, aluminiumPlate(), 2, steelSheet(), 1, copper, 1, manganese, 1);
        made(output, HardwareEra.TRANSITION, item("quince_transition_monitor"), ChainParts.LCD_SCREEN.get(), 1,
                board(HardwareEra.TRANSITION), 1, bezel(output, "quince_transition_monitor", polycarbonate()), 1,
                aluminiumPlate(), 2);
        made(output, HardwareEra.STANDARD, item("quince_standard_monitor"), ChainParts.LED_SCREEN.get(), 1,
                board(HardwareEra.STANDARD), 1, bezel(output, "quince_standard_monitor", polycarbonate()), 1,
                aluminiumPlate(), 2);
        made(output, HardwareEra.ADVANCED, item("quince_advanced_monitor"), ChainParts.SELF_LIT_PANEL.get(), 1,
                board(HardwareEra.ADVANCED), 1, bezel(output, "quince_advanced_monitor", polycarbonate()), 1,
                aluminiumPlate(), 2);
        // A touch monitor is the monitor with its touch layer (an indium tin oxide foil), cover glass and controller.
        final Item touchLayer = of(SeriesAlloys.INDIUM_TIN_OXIDE, Forms.FOIL);
        made(output, HardwareEra.STANDARD, item("touch_monitor"), item("monitor"), 1, touchLayer, 1,
                Items.GLASS_PANE, 1, controller(HardwareEra.STANDARD), 1);
        made(output, HardwareEra.ADVANCED, item("advanced_touch_monitor"), item("color_monitor"), 1, touchLayer, 1,
                Items.GLASS_PANE, 1, controller(HardwareEra.ADVANCED), 1);
        // The Exa's: a microLED screen in titanium; the touch one of it as the others are; and the hologram's plinth,
        // its emitter's blue and green lasers and its red one, their lenses and its frame memory.
        final Era e = HardwareEra.EXA;
        made(output, e, item("exa_monitor"), ExaParts.MICROLED_SCREEN.get(), 1, board(e), 1, titaniumPlate(), 2,
                controller(e), 1);
        made(output, e, item("exa_touch_monitor"), item("exa_monitor"), 1, touchLayer, 1, Items.GLASS_PANE, 1,
                controller(e), 1);
        made(output, e, item("holographic_monitor"), ChainParts.GALLIUM_NITRIDE_LASER_DIODE.get(), 2,
                ChainParts.ALGAINP_LASER_DIODE.get(), 1, glassLens(), 4, controller(e), 2, memory(e), 4, board(e), 1,
                titaniumPlate(), 2);
        // The glasses: two waveguides and their projectors, the cameras' lenses, a cell and their titanium arms.
        made(output, e, item("ar_glasses"), ExaParts.AR_WAVEGUIDE.get(), 2, ExaParts.MICROLED_PROJECTOR.get(), 2,
                controller(e), 1, memory(e), 2, ChainParts.LITHIUM_ION_CELL.get(), 1,
                of(Element.TITANIUM, Forms.ROD), 2, glassLens(), 2);
    }

    /*
     * Each the printer of its kind: the dot matrix's 9-pin head (solenoids, copper coils) on its carriage rails; the
     * inkjets' heads (a controller chip each) and the photo printer's little screen; the laser printer's laser, its
     * drum (an aluminium plate) and its fuser's heater (a copper coil); the ink tank printer's tanks.
     */
    private static void printers(final RecipeOutput output) {
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        final Item coil = ChainParts.COPPER_COIL.get();
        made(output, HardwareEra.VINTAGE, item("vintage_printer"), pvc(), 2, motor, 2, coil, 2, steelRod(), 2,
                board(HardwareEra.VINTAGE), 1);
        made(output, HardwareEra.LEGACY, item("legacy_printer"), polycarbonate(), 2, motor, 2,
                controller(HardwareEra.LEGACY), 1, steelRod(), 1, board(HardwareEra.LEGACY), 1);
        made(output, HardwareEra.TRANSITION, item("transition_printer"), polycarbonate(), 2, motor, 2,
                controller(HardwareEra.TRANSITION), 2, ChainParts.LCD_SCREEN.get(), 1, board(HardwareEra.TRANSITION),
                1);
        made(output, HardwareEra.STANDARD, item("printer"), polycarbonate(), 2, motor, 2,
                ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 1, aluminiumPlate(), 1, coil, 1,
                board(HardwareEra.STANDARD), 1);
        for (final Era era : List.of(HardwareEra.ADVANCED, HardwareEra.EXA)) {
            made(output, era, ofEra(era, "printer"), polycarbonate(), 3, motor, 2, controller(era), 1,
                    ChainParts.LED.get(), 1, board(era), 1);
        }
    }

    /*
     * A drive in a case of its own: an optical one its motor, a lens, the laser diode of its era and an etched board;
     * the floppy its motor, a magnetic head, an etched board and its bezel, moulded of a PVC sheet. The Dock Station's
     * trays are a SATA port for each disk size and an M.2 slot, with its USB bridge. The scanner its glass, a lens, its
     * sensor and controller (2 controller chips), the carriage's motor, its lamp (a cold cathode lamp, an LED from the
     * Standard), its board and its box; the Vinyl RW Drive its platter (a steel plate) and motor and its cutting head
     * (a magnetic head driven by a copper coil); the Extended CD Drive, as the real duplicator towers, its eight drives
     * (one reads, seven write) and, from the Transition, its little screen.
     */
    private static void drives(final RecipeOutput output) {
        final Item motor = ChainParts.ELECTRIC_MOTOR.get();
        made(output, HardwareEra.VINTAGE, item("floppy_drive"), motor, 1, ChainParts.MAGNETIC_HEAD.get(), 1,
                board(HardwareEra.VINTAGE), 1, mouldedFor(output, item("floppy_drive"), pvc(), 1), 1);
        made(output, HardwareEra.LEGACY, item("cd_drive"), motor, 1, glassLens(), 1,
                ChainParts.GALLIUM_ARSENIDE_LASER_DIODE.get(), 1, board(HardwareEra.LEGACY), 1, polycarbonate(), 1);
        made(output, HardwareEra.TRANSITION, item("dvd_drive"), motor, 1, glassLens(), 1,
                ChainParts.ALGAINP_LASER_DIODE.get(), 1, board(HardwareEra.TRANSITION), 1, polycarbonate(), 1);
        made(output, HardwareEra.ADVANCED, item("blu_ray_drive"), motor, 1, glassLens(), 1,
                ChainParts.GALLIUM_NITRIDE_LASER_DIODE.get(), 1, board(HardwareEra.ADVANCED), 1, polycarbonate(), 1);
        made(output, HardwareEra.STANDARD, item("dock_station"), polycarbonate(), 2, board(HardwareEra.STANDARD), 1,
                controller(HardwareEra.STANDARD), 1, part("storage_sata"), 2, part("storage_m2"), 1);
        final Item head = ChainParts.MAGNETIC_HEAD.get();
        final Item coil = ChainParts.COPPER_COIL.get();
        for (final Era era : ChainParts.ERAS) {
            final Item lamp = era.isAtMost(HardwareEra.TRANSITION) ? ChainParts.COLD_CATHODE_LAMP.get()
                    : ChainParts.LED.get();
            made(output, era, ofEra(era, "scanner"), Items.GLASS_PANE, 1, glassLens(), 1, controller(era), 2, motor,
                    1, lamp, 1, board(era), 1, plastic(era), 1);
            made(output, era, ofEra(era, "vinyl_rw_drive"), steelPlate(), 1, motor, 1, head, 1, coil, 1, board(era),
                    1, plastic(era), 1);
        }
        made(output, HardwareEra.LEGACY, item("legacy_extended_cd_drive"), item("internal_cd_drive"), 8,
                steelPlate(), 4, board(HardwareEra.LEGACY), 1, controller(HardwareEra.LEGACY), 2);
        made(output, HardwareEra.TRANSITION, item("transition_extended_cd_drive"), item("internal_dvd_drive"), 8,
                steelPlate(), 4, board(HardwareEra.TRANSITION), 1, controller(HardwareEra.TRANSITION), 2,
                ChainParts.LCD_SCREEN.get(), 1);
        for (final Era era : List.of(HardwareEra.ADVANCED, HardwareEra.EXA)) {
            made(output, era, ofEra(era, "extended_cd_drive"), item("internal_blu_ray_drive"), 8, steelPlate(), 4,
                    board(era), 1, controller(era), 2, ChainParts.LED_SCREEN.get(), 1);
        }
    }

    /*
     * A speaker: its voice coil (a copper coil), its magnet (ferrite, as real speaker magnets are), its paper cone and
     * its box; a powered one its amplifier (the era's etched board). The Inspira's satellites take the cable to their
     * subwoofer, which holds the amplifier and two drivers.
     */
    private static void speakers(final RecipeOutput output) {
        final Item coil = ChainParts.COPPER_COIL.get();
        final Item ferrite = ChainParts.FERRITE.get();
        // A computer's powered speaker, its amplifier on an etched board.
        made(output, HardwareEra.LEGACY, item("legacy_speaker"), coil, 1, ferrite, 1, Items.PAPER, 1, polycarbonate(),
                1, board(HardwareEra.LEGACY), 1);
        made(output, HardwareEra.TRANSITION, item("transition_speaker"), coil, 1, ferrite, 1, Items.PAPER, 1,
                polycarbonate(), 1, copperWire(), 2);
        made(output, HardwareEra.TRANSITION, item("transition_subwoofer"), coil, 2, ferrite, 2, Items.PAPER, 2,
                polycarbonate(), 2, board(HardwareEra.TRANSITION), 1);
        made(output, HardwareEra.STANDARD, item("speaker"), coil, 1, ferrite, 1, Items.PAPER, 1, aluminiumPlate(), 1,
                board(HardwareEra.STANDARD), 1);
        for (final Era era : List.of(HardwareEra.ADVANCED, HardwareEra.EXA)) {
            made(output, era, ofEra(era, "speaker"), coil, 1, ferrite, 1, Items.PAPER, 1, polycarbonate(), 1,
                    board(era), 1);
        }
        // The Sun Ray: a board with its network and display controllers and a card reader, in a case on a foot; its
        // smart card, a controller in a plastic card.
        made(output, HardwareEra.LEGACY, item("sun_ray"), board(HardwareEra.LEGACY), 1, controller(HardwareEra.LEGACY),
                2, polycarbonate(), 2, copperWire(), 1);
        made(output, HardwareEra.LEGACY, item("smart_card"), controller(HardwareEra.LEGACY), 1, polycarbonate(), 1);
    }

    /*
     * The Redstone Interface: redstone, the lens of the face it reads through, its board and box. A hub: the Vintage's
     * switch box, then the hub chip and a copper wire for each port it adds. A Pattern Encoder: its board and
     * controller and the drive of its era's writable medium; the Standard's the USB port, a copper foil and its
     * controller. The Network Gateway: its board, controller, box and the serial line.
     */
    private static void devices(final RecipeOutput output) {
        for (final Era era : ChainParts.ERAS) {
            made(output, era, item(era.path() + "_redstone_interface"), Items.REDSTONE, 1, glassLens(), 1, board(era),
                    1, plastic(era), 1);
        }
        made(output, HardwareEra.VINTAGE, item("vintage_hub"), steelPlate(), 1, steelRod(), 1, copperWire(), 2,
                board(HardwareEra.VINTAGE), 1);
        hub(output, HardwareEra.LEGACY, polycarbonate(), 4);
        hub(output, HardwareEra.TRANSITION, polycarbonate(), 4);
        hub(output, HardwareEra.STANDARD, polycarbonate(), 7);
        hub(output, HardwareEra.ADVANCED, aluminiumPlate(), 7);
        hub(output, HardwareEra.EXA, titaniumPlate(), 7);
        for (final Era era : ChainParts.ERAS) {
            if (era == HardwareEra.STANDARD) {
                made(output, era, ofEra(era, "pattern_encoder"), board(era), 1, controller(era), 2, plastic(era), 2,
                        copperFoil(), 1);
            } else {
                made(output, era, ofEra(era, "pattern_encoder"), board(era), 1, controller(era), 1, plastic(era), 2,
                        item(ENCODER_DRIVES.get(era)), 1);
            }
        }
        made(output, HardwareEra.VINTAGE, item("network_gateway"), board(HardwareEra.VINTAGE), 1,
                controller(HardwareEra.VINTAGE), 1, pvc(), 2, copperWire(), 2);
    }

    private static void hub(final RecipeOutput output, final Era era, final Item box, final int ports) {
        made(output, era, item(era.path() + "_hub"), box, 1, board(era), 1, controller(era), 1, copperWire(), ports);
    }

    /*
     * The floppy disk is its film in a PVC case. A rewritable disc is the blank disc and its reflector, with the
     * phase-change layer the real ones have (silver for the CD-RW's, silver and indium for the DVD-RW's, germanium for
     * the BD-RE's); a DVD is two discs bonded. A USB stick is memory chips by its size, its controller, board, case and
     * plug. A tape is its film (PVC) and its magnetic coat (iron oxide on the reel and the DLT, metal particles on the
     * LTO-3, barium ferrite after) in a cartridge with, from the LTO, its memory chip.
     */
    private static void media(final RecipeOutput output) {
        final Item blank = ChainParts.BLANK_DISC.get();
        made(output, HardwareEra.VINTAGE, item("floppy_disk"), ChainParts.FLOPPY_FILM.get(), 1, pvc(), 1);
        // The CD-RW's recording layer lies between zinc sulfide dielectrics.
        made(output, HardwareEra.LEGACY, item("cd_rw"), blank, 1, of(Element.ALUMINIUM, Forms.FOIL), 1,
                dust(Element.SILVER), 1, of(SeriesCompounds.ZINC_SULFIDE, Forms.DUST), 1);
        made(output, HardwareEra.TRANSITION, item("dvd_rw"), blank, 2, of(Element.ALUMINIUM, Forms.FOIL), 1,
                dust(Element.SILVER), 1, dust(Element.INDIUM), 1);
        made(output, HardwareEra.ADVANCED, item("bd_re"), blank, 1, of(Element.SILVER, Forms.FOIL), 1,
                dust(Element.GERMANIUM), 1);
        // The sticks, twice the memory chips for twice the room, and the 64G of the next era in an aluminium case.
        made(output, HardwareEra.STANDARD, item("usb_flash_drive_8g"), memory(HardwareEra.STANDARD), 1,
                controller(HardwareEra.STANDARD), 1, board(HardwareEra.STANDARD), 1, polycarbonate(), 1, copperFoil(),
                1);
        made(output, HardwareEra.STANDARD, item("usb_flash_drive_16g"), memory(HardwareEra.STANDARD), 2,
                controller(HardwareEra.STANDARD), 1, board(HardwareEra.STANDARD), 1, polycarbonate(), 1, copperFoil(),
                1);
        made(output, HardwareEra.STANDARD, item("usb_flash_drive"), memory(HardwareEra.STANDARD), 4,
                controller(HardwareEra.STANDARD), 1, board(HardwareEra.STANDARD), 1, polycarbonate(), 1, copperFoil(),
                2);
        made(output, HardwareEra.ADVANCED, item("usb_flash_drive_64g"), memory(HardwareEra.ADVANCED), 1,
                controller(HardwareEra.ADVANCED), 1, board(HardwareEra.ADVANCED), 1, of(Element.ALUMINIUM, Forms.PLATE),
                1, copperFoil(), 2);
        // An open reel's tape is wound on a metal reel; a DLT's tape is cobalt-doped iron oxide.
        made(output, HardwareEra.VINTAGE, item("tape_reel"), pvc(), 2, dust(Element.IRON), 1,
                of(Element.ALUMINIUM, Forms.SHEET), 1);
        made(output, HardwareEra.VINTAGE, item("blank_vinyl_record"), pvc(), 2, Items.PAPER, 1);
        made(output, HardwareEra.LEGACY, item("dlt_tape"), pvc(), 2, dust(Element.IRON), 1, polycarbonate(), 1,
                dust(Element.COBALT), 1);
        made(output, HardwareEra.TRANSITION, item("lto3_tape"), pvc(), 2, dust(Element.IRON), 2, polycarbonate(), 1,
                memory(HardwareEra.TRANSITION), 1);
        made(output, HardwareEra.STANDARD, item("lto6_tape"), pvc(), 2, ChainParts.FERRITE.get(), 1, polycarbonate(),
                1, memory(HardwareEra.STANDARD), 1);
        made(output, HardwareEra.ADVANCED, item("lto9_tape"), pvc(), 2, ChainParts.FERRITE.get(), 2, polycarbonate(),
                1, memory(HardwareEra.ADVANCED), 1);
        made(output, HardwareEra.EXA, item("lto10_tape"), pvc(), 2, ChainParts.FERRITE.get(), 3, polycarbonate(),
                1, memory(HardwareEra.EXA), 1);
    }

    /* The monitor {@code monitor}'s bezel, moulded of two sheets of {@code plastic}. */
    private static Item bezel(final RecipeOutput output, final String monitor, final Item plastic) {
        return mouldedFor(output, item(monitor), plastic, 2);
    }
}
