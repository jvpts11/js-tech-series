/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.datagen.recipe;

import static dev.jstech.computers.datagen.recipe.BenchItems.board;
import static dev.jstech.computers.datagen.recipe.BenchItems.caseFan;
import static dev.jstech.computers.datagen.recipe.BenchItems.controller;
import static dev.jstech.computers.datagen.recipe.BenchItems.copperWire;
import static dev.jstech.computers.datagen.recipe.BenchItems.coreItem;
import static dev.jstech.computers.datagen.recipe.BenchItems.item;
import static dev.jstech.computers.datagen.recipe.BenchItems.lightPlate;
import static dev.jstech.computers.datagen.recipe.BenchItems.made;
import static dev.jstech.computers.datagen.recipe.BenchItems.polycarbonate;
import static dev.jstech.computers.datagen.recipe.BenchItems.steelPlate;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Map;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;

/**
 * The Mainframe's modules (computers/docs/design/computers.md): the module port's connector and the Console Module's
 * keyboard, then for each style its Module Cabinet, whose front is that Mainframe's own bezel, and each module built on
 * it with what makes it that module. Each is made on the bench of its style's era.
 */
final class MainframeModuleRecipes {

    /*
     * The drive an era's I/O Module is built round (the Exa's, with no disc left to read, takes a second port), and
     * the monitor its Console Module is.
     */
    private static final Map<Era, String> DRIVES = Map.of(HardwareEra.VINTAGE, "floppy_drive", HardwareEra.LEGACY,
            "cd_drive", HardwareEra.TRANSITION, "dvd_drive", HardwareEra.STANDARD, "blu_ray_drive",
            HardwareEra.ADVANCED, "blu_ray_drive");
    private static final Map<Era, String> MONITORS = Map.of(HardwareEra.VINTAGE, "vintage_monitor", HardwareEra.LEGACY,
            "legacy_monitor", HardwareEra.TRANSITION, "transition_monitor", HardwareEra.STANDARD, "monitor",
            HardwareEra.ADVANCED, "advanced_touch_monitor", HardwareEra.EXA, "exa_monitor");

    private MainframeModuleRecipes() {
    }

    static void write(final RecipeOutput output) {
        final Era v = HardwareEra.VINTAGE;
        made(output, v, MainframeModules.CONNECTOR.get(), steelPlate(), 1, copperWire(), 6,
                item("ceramic_capacitor"), 2);
        made(output, v, MainframeModules.CONSOLE_KEYBOARD.get(), board(v), 1, polycarbonate(), 3, copperWire(), 2,
                steelPlate(), 1);
        for (final MainframeStyle style : MainframeStyle.values()) {
            style(output, style);
        }
    }

    /* A style's Module Cabinet and its modules, on the bench of its era. */
    private static void style(final RecipeOutput output, final MainframeStyle style) {
        final Era era = style.era();
        final Item cabinet = MainframeModules.CABINETS.get(style).get();
        made(output, era, cabinet, steelPlate(), 6, lightPlate(era), 2, caseFan(era), 1,
                MainframeModules.CONNECTOR.get(), 1, MouldedParts.of(style.cabinet()).item().get(), 1);
        final boolean lithium = era.isAtLeast(HardwareEra.ADVANCED);
        final Item port = item("peripheral_port");
        if (DRIVES.containsKey(era)) {
            made(output, era, module(MainframeModuleKind.IO, style), cabinet, 1, item(DRIVES.get(era)), 1, port, 1,
                    board(era), 1);
        } else {
            made(output, era, module(MainframeModuleKind.IO, style), cabinet, 1, port, 2, board(era), 1);
        }
        made(output, era, module(MainframeModuleKind.CONSOLE, style), cabinet, 1, item(MONITORS.get(era)), 1,
                MainframeModules.CONSOLE_KEYBOARD.get(), 1, controller(era), 1);
        made(output, era, module(MainframeModuleKind.STORAGE, style), cabinet, 1, board(era), 1, steelPlate(), 4,
                controller(era), 2, copperWire(), 6);
        made(output, era, module(MainframeModuleKind.CARD_EXPANSION, style), cabinet, 1, board(era), 2,
                controller(era), 2, caseFan(era), 2);
        made(output, era, module(MainframeModuleKind.POWER, style), cabinet, 1,
                coreItem(lithium ? "lithium_ion_cell" : "lead_acid_battery"), lithium ? 8 : 4, item("transformer"), 2,
                controller(era), 1, copperWire(), 4);
        made(output, era, module(MainframeModuleKind.TAPE_LIBRARY, style), cabinet, 1, coreItem("electric_motor"), 2,
                coreItem("magnetic_head"), 2, board(era), 1, controller(era), 1);
        made(output, era, module(MainframeModuleKind.MEMORY_EXPANSION, style), cabinet, 1, board(era), 4,
                controller(era), 2, steelPlate(), 4);
        if (MainframeModuleKind.COOLING.comesIn(style)) {
            made(output, era, module(MainframeModuleKind.COOLING, style), cabinet, 1,
                    item("pump_cover_aqualoop_360_" + era.path()), 1, coreItem("electric_motor"), 2,
                    coreItem("copper_pipe"), 6, board(era), 1);
        }
    }

    private static MainframeModuleBlock module(final MainframeModuleKind kind, final MainframeStyle style) {
        return MainframeModules.block(kind, style);
    }
}
