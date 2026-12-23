/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.MediaDevices;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;

/**
 * Joins the devices other mods bring to the block entity types this mod's own have, once every block is registered.
 */
public final class BroughtDevices {

    private BroughtDevices() {
    }

    /** The mod's listener on the event. */
    public static void joinTheirEntities(final BlockEntityTypeAddBlocksEvent event) {
        event.modify(ComputingModule.PRINTER_BE.get(), blocks(block -> block instanceof PrinterBlock));
        event.modify(MediaDevices.SCANNER_BE.get(), blocks(block -> block instanceof ScannerBlock));
        // The block itself and none made from it: those have an entity of their own.
        event.modify(ComputingModule.MONITOR_BE.get(), blocks(block -> block.getClass() == MonitorBlock.class));
        event.modify(MainframeModules.BROUGHT_BE.get(),
                blocks(block -> block instanceof MainframeModuleBlock module && module.own() != null));
    }

    private static Block[] blocks(final Predicate<Block> which) {
        return BuiltInRegistries.BLOCK.stream().filter(which).toArray(Block[]::new);
    }
}
