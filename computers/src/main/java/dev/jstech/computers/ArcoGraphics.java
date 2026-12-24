/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.gpu;

import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Microarchitectures;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Integra's graphics cards, the Arcos (computers/docs/design/new-parts.md): the Alchemists and the Battlemages, of the
 * desk, of the workstation (the Pro's, with more memory for the watt) and of the edge (the E's, with no fan, for
 * machines that never stop), and the Exa's by the designs Integra has named, then by two it has not. Every one has
 * matrix units, so each serves a model for its price.
 */
public final class ArcoGraphics {

    // The Advanced's: the Alchemists of 2022 and 2023, then the Battlemages.
    public static final DeferredItem<Item> GPU_ARCO_A310 = gpu("gpu_arco_a310",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 768, 4096, 75)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G11", 2000))
            .named("Integra Arco A310").register();
    public static final DeferredItem<Item> GPU_ARCO_A380 = gpu("gpu_arco_a380",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 1024, 6144, 75)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G11", 2000))
            .named("Integra Arco A380").register();
    public static final DeferredItem<Item> GPU_ARCO_A580 = gpu("gpu_arco_a580",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 3072, 8192, 185)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G10", 1700))
            .named("Integra Arco A580").register();
    public static final DeferredItem<Item> GPU_ARCO_A750 = gpu("gpu_arco_a750",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 3584, 8192, 225)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G10", 2050))
            .named("Integra Arco A750").register();
    public static final DeferredItem<Item> GPU_ARCO_A770 = gpu("gpu_arco_a770",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 4096, 16384, 225)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G10", 2100))
            .named("Integra Arco A770").register();
    public static final DeferredItem<Item> GPU_ARCO_B570 = gpu("gpu_arco_b570",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 2304, 10240, 150)
                    .on(Microarchitectures.BATTLEMAGE, "BMG-G21", 2500))
            .named("Integra Arco B570").register();
    public static final DeferredItem<Item> GPU_ARCO_B580 = gpu("gpu_arco_b580",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 2560, 12288, 190)
                    .on(Microarchitectures.BATTLEMAGE, "BMG-G21", 2670))
            .named("Integra Arco B580").register();

    // The workstation's, with more memory and fewer watts than the desk's of the same chip.
    public static final DeferredItem<Item> GPU_ARCO_PRO_A40 = gpu("gpu_arco_pro_a40",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 1024, 6144, 50)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G11", 1500))
            .named("Integra Arco Pro A40").register();
    public static final DeferredItem<Item> GPU_ARCO_PRO_A60 = gpu("gpu_arco_pro_a60",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 2048, 12288, 130)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G12", 1900))
            .named("Integra Arco Pro A60").register();
    public static final DeferredItem<Item> GPU_ARCO_PRO_B50 = gpu("gpu_arco_pro_b50",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_5_0, 2048, 16384, 70)
                    .on(Microarchitectures.BATTLEMAGE, "BMG-G21", 1700))
            .named("Integra Arco Pro B50").register();
    public static final DeferredItem<Item> GPU_ARCO_PRO_B60 = gpu("gpu_arco_pro_b60",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_5_0, 2560, 24576, 200)
                    .on(Microarchitectures.BATTLEMAGE, "BMG-G21", 2400))
            .named("Integra Arco Pro B60").register();
    public static final DeferredItem<Item> GPU_ARCO_PRO_B70 = gpu("gpu_arco_pro_b70",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_5_0, 4096, 32768, 230)
                    .on(Microarchitectures.BATTLEMAGE, "BMG-G31", 2280))
            .named("Integra Arco Pro B70").register();

    // The edge's, made to run for years in a closed box: twice the memory and no fan of their own.
    public static final DeferredItem<Item> GPU_ARCO_A580E = gpu("gpu_arco_a580e",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 3072, 16384, 185)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G10", 1700))
            .named("Integra Arco A580E").register();
    public static final DeferredItem<Item> GPU_ARCO_A750E = gpu("gpu_arco_a750e",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_4_0, 3584, 16384, 225)
                    .on(Microarchitectures.ALCHEMIST, "ACM-G10", 2050))
            .named("Integra Arco A750E").register();

    // The Exa's: Celestial and Druid, which Integra has named, and two designs after them.
    public static final DeferredItem<Item> GPU_ARCO_C580 = gpu("gpu_arco_c580",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 3072, 16384, 190)
                    .on(Microarchitectures.CELESTIAL, "CLS-G21", 2750).matrixOf(4))
            .named("Integra Arco C580").register();
    public static final DeferredItem<Item> GPU_ARCO_C770 = gpu("gpu_arco_c770",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 6144, 24576, 300)
                    .on(Microarchitectures.CELESTIAL, "CLS-G31", 2700).matrixOf(4))
            .named("Integra Arco C770").register();
    public static final DeferredItem<Item> GPU_ARCO_D580 = gpu("gpu_arco_d580",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 4096, 24576, 200)
                    .on(Microarchitectures.DRUID, "DRD-G21", 2850).matrixOf(5))
            .named("Integra Arco D580").register();
    public static final DeferredItem<Item> GPU_ARCO_D770 = gpu("gpu_arco_d770",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 10240, 32768, 320)
                    .on(Microarchitectures.DRUID, "DRD-G31", 2800).matrixOf(5))
            .named("Integra Arco D770").register();
    public static final DeferredItem<Item> GPU_ARCO_E770 = gpu("gpu_arco_e770",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 15360, 49152, 340)
                    .on(Microarchitectures.ENCHANTER, "ENC-G31", 2850).matrixOf(6))
            .named("Integra Arco E770").register();
    public static final DeferredItem<Item> GPU_ARCO_F770 = gpu("gpu_arco_f770",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 22528, 65536, 360)
                    .on(Microarchitectures.FAMILIAR, "FAM-G31", 2900).matrixOf(7))
            .named("Integra Arco F770").register();

    private static final String ID = "gpu_arco_";

    private ArcoGraphics() {
    }

    /** Loads the cards, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }

    /** The line of the card {@code id}, or the desk's for one that is no Arco. */
    public static Line lineOf(final String id) {
        if (id.startsWith(ID + "pro_")) {
            return Line.WORKSTATION;
        }
        return id.startsWith(ID) && id.endsWith("e") ? Line.EDGE : Line.DESK;
    }

    /** What a card is made for, each line built its own way and ranked by itself. */
    public enum Line {
        /** An aluminium heatsink and a fan. */
        DESK,
        /** A copper heatsink, as cards are that work the whole day in a workstation. */
        WORKSTATION,
        /** A heatsink twice as large and no fan to wear out. */
        EDGE
    }
}
