/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.cpu;

import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.Microarchitectures;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The rest of Integra's Celer line, the cheapest processor of each socket, from the last on Socket 370 to the G6900
 * that ended it, and the plain Processor 300 sold in its place after (computers/docs/design/new-parts.md). A Celer is
 * the die of the line above it with less of it left on, under a plain aluminium lid: its recipe is ranked among the
 * Celers of its socket alone, so it stays the cheapest whatever else its socket has.
 */
public final class CelerProcessors {

    public static final DeferredItem<Item> CPU_INTEGRA_CELER_1_3 = cpu("cpu_integra_celer_1_3",
            new CpuSpec(HardwareEra.LEGACY, CpuSocketId.SOCKET_370, 1, 1300, 32, false)
                    .on(Microarchitectures.P6, "Tualatin"))
            .named("Integra Celer 1.3").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_440 = cpu("cpu_integra_celer_440",
            new CpuSpec(HardwareEra.TRANSITION, CpuSocketId.LGA_775, 1, 2000, 35, false)
                    .on(Microarchitectures.CENTRO, "Conroe-L"))
            .named("Integra Celer 440").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_E3400 = cpu("cpu_integra_celer_e3400",
            new CpuSpec(HardwareEra.TRANSITION, CpuSocketId.LGA_775, 2, 2600, 65, false)
                    .on(Microarchitectures.CENTRO, "Wolfdale"))
            .named("Integra Celer E3400").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G1101 = cpu("cpu_integra_celer_g1101",
            new CpuSpec(HardwareEra.TRANSITION, CpuSocketId.LGA_1156, 2, 2260, 73, false)
                    .on(Microarchitectures.WESTMERE, "Clarkdale"))
            .named("Integra Celer G1101").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G1610 = cpu("cpu_integra_celer_g1610",
            new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_1155, 2, 2600, 55, false)
                    .on(Microarchitectures.IVY_BRIDGE, ""))
            .named("Integra Celer G1610").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G1820 = cpu("cpu_integra_celer_g1820",
            new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_1150, 2, 2700, 53, false)
                    .on(Microarchitectures.HASWELL, ""))
            .named("Integra Celer G1820").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G3930 = cpu("cpu_integra_celer_g3930",
            new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1151, 2, 2900, 51, false)
                    .on(Microarchitectures.KABY_LAKE, ""))
            .named("Integra Celer G3930").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G4900 = cpu("cpu_integra_celer_g4900",
            new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1151, 2, 3100, 54, false)
                    .on(Microarchitectures.COFFEE_LAKE, ""))
            .named("Integra Celer G4900").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G5905 = cpu("cpu_integra_celer_g5905",
            new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1200, 2, 3500, 58, false)
                    .on(Microarchitectures.COMET_LAKE, ""))
            .named("Integra Celer G5905").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CELER_G6900 = cpu("cpu_integra_celer_g6900",
            new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1700, 2, 3400, 46, false)
                    .on(Microarchitectures.ALDER_LAKE, ""))
            .named("Integra Celer G6900").register();
    /** What Integra sells at the bottom of its line since the Celer name was retired: no name but Processor. */
    public static final DeferredItem<Item> CPU_INTEGRA_PROCESSOR_300 = cpu("cpu_integra_processor_300",
            new CpuSpec(HardwareEra.ADVANCED, CpuSocketId.LGA_1700, 2, 3900, 46, false)
                    .on(Microarchitectures.RAPTOR_LAKE, "").withSmt())
            .named("Integra Processor 300").register();

    private static final List<DeferredItem<Item>> ALL = List.of(CPU_INTEGRA_CELER_1_3, CPU_INTEGRA_CELER_440,
            CPU_INTEGRA_CELER_E3400, CPU_INTEGRA_CELER_G1101, CPU_INTEGRA_CELER_G1610, CPU_INTEGRA_CELER_G1820,
            CPU_INTEGRA_CELER_G3930, CPU_INTEGRA_CELER_G4900, CPU_INTEGRA_CELER_G5905, CPU_INTEGRA_CELER_G6900,
            CPU_INTEGRA_PROCESSOR_300);

    private CelerProcessors() {
    }

    /** Loads the processors, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }

    /** Whether the part {@code id} is one of these, ranked apart from the rest of its socket's. */
    public static boolean has(final String id) {
        return ALL.stream().anyMatch(cpu -> cpu.getId().getPath().equals(id));
    }
}
