/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.block.PrinterBlock;
import dev.jstech.computers.block.ScannerBlock;
import dev.jstech.computers.item.BroughtRackUnitItem;
import dev.jstech.computers.printer.PrinterModel;
import dev.jstech.computers.scan.ScannerModel;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.ItemBuilder;
import dev.jstech.core.content.ModContent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * The devices mods bring of their own: monitors, printers, scanners, units for the racks and modules for the
 * Mainframes. Each is declared with J's Core's content kit starting from here, with everything it has as a device
 * already said; the mod names it, puts it in its tab and registers it, and it links to a computer, opens its screen and
 * works as this mod's own do.
 *
 * <pre>{@code
 * static final BlockEntry<? extends Block> PLOTTER = OwnDevices.printer(CONTENT, "plotter",
 *         new OwnPrinter(HardwareEra.STANDARD, PrinterModel.Sheet.PLAIN, PrinterModel.Ink.CLEAN, 200, "plotter",
 *                 PLOTTER_NAME, rl("plotter")))
 *         .named("Lab Plotter").register();
 * }</pre>
 */
public final class OwnDevices {

    private OwnDevices() {
    }

    /** Starts the block of {@code printer} in {@code content}. */
    public static BlockBuilder<? extends Block> printer(final ModContent content, final String id,
                                                        final OwnPrinter printer) {
        final PrinterModel model = PrinterModel.brought(content.modid() + ":" + id, printer.era(), printer.sheet(),
                printer.ink(), printer.pageTicks(), printer.queueName(), printer.name());
        return PrinterBlock.declared(content, id, model, drawn(printer.model(), ComputingLooks.printer(printer.era())));
    }

    /** Starts the block of {@code scanner} in {@code content}. */
    public static BlockBuilder<? extends Block> scanner(final ModContent content, final String id,
                                                        final OwnScanner scanner) {
        return ScannerBlock.declared(content, id,
                new ScannerModel(content.modid() + ":" + id, scanner.era(), Math.max(1, scanner.pageTicks())),
                drawn(scanner.model(), ComputingLooks.scanner(scanner.era())));
    }

    /** Starts the block of {@code monitor} in {@code content}, drawn from the models {@code monitor/<id>}. */
    public static BlockBuilder<? extends Block> monitor(final ModContent content, final String id,
                                                        final OwnMonitor monitor) {
        return MonitorBlock.declared(content, id, MonitorKind.brought(content.modid() + ":" + id, monitor.era(),
                monitor.tube(), monitor.build(), monitor.rim(), edges(monitor.glass()), edges(monitor.button())), id);
    }

    /** Starts the item of {@code unit} in {@code content}, which the racks of its era and the later ones seat. */
    public static ItemBuilder<? extends Item> rackUnit(final ModContent content, final String id,
                                                       final OwnRackUnit unit) {
        return content.item(id, properties -> new BroughtRackUnitItem(properties, unit));
    }

    /** Starts the block of {@code module} in {@code content}, which docks on the Mainframes of its style. */
    public static BlockBuilder<? extends Block> mainframeModule(final ModContent content, final String id,
                                                                final OwnMainframeModule module) {
        return MainframeModules.declared(content, id, module);
    }

    /* The model of the mod's own by its whole name, or this mod's of that name. */
    private static String drawn(@Nullable final ResourceLocation own, final String ours) {
        return own == null ? ours : own.toString();
    }

    private static int[] edges(final OwnMonitor.Area area) {
        return new int[] {area.left(), area.top(), area.right(), area.bottom()};
    }
}
