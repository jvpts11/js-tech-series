/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.card;
import static dev.jstech.computers.PartItems.gpu;

import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Microarchitectures;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Exa's graphics, compute and neural processor cards (computers/docs/design/new-parts.md), by their real or
 * extrapolated dates. Each card says its chip's matrix factor, which grows with its tensor units; the compute cards
 * light no monitor, and Envya's link by EVLink, their memory pooled. The neural processor cards sold in 2026, the
 * first of their houses, are the Advanced's.
 */
public final class ExaGraphics {
    // The graphics cards, Envya's Vertex RTX 60 and on and Velocion's Radiance RX 10000 and on.
    public static final DeferredItem<Item> GPU_VERTEX_RTX_6090 = gpu("gpu_vertex_rtx_6090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 24576, 32768, 600)
                    .on(Microarchitectures.RUBIN, "GR202", 2200).matrixOf(3))
            .named("Envya Vertex RTX 6090").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_6080 = gpu("gpu_vertex_rtx_6080",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 15360, 24576, 380)
                    .on(Microarchitectures.RUBIN, "GR203", 2250).matrixOf(3))
            .named("Envya Vertex RTX 6080").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_6070 = gpu("gpu_vertex_rtx_6070",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 7680, 18432, 250)
                    .on(Microarchitectures.RUBIN, "GR204", 2300).matrixOf(3))
            .named("Envya Vertex RTX 6070").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_6060 = gpu("gpu_vertex_rtx_6060",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 4608, 12288, 150)
                    .on(Microarchitectures.RUBIN, "GR206", 2400).matrixOf(3))
            .named("Envya Vertex RTX 6060").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_7090 = gpu("gpu_vertex_rtx_7090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 39168, 49152, 600)
                    .on(Microarchitectures.FEYNMAN, "GF202", 2300).matrixOf(4))
            .named("Envya Vertex RTX 7090").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_7070 = gpu("gpu_vertex_rtx_7070",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 10496, 24576, 275)
                    .on(Microarchitectures.FEYNMAN, "GF204", 2400).matrixOf(4))
            .named("Envya Vertex RTX 7070").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_7060 = gpu("gpu_vertex_rtx_7060",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 4992, 16384, 170)
                    .on(Microarchitectures.FEYNMAN, "GF206", 2500).matrixOf(4))
            .named("Envya Vertex RTX 7060").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_8090 = gpu("gpu_vertex_rtx_8090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 62336, 65536, 650)
                    .on(Microarchitectures.DIRAC, "GD202", 2400).matrixOf(4))
            .named("Envya Vertex RTX 8090").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_8070 = gpu("gpu_vertex_rtx_8070",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 16768, 32768, 300)
                    .on(Microarchitectures.DIRAC, "GD204", 2500).matrixOf(4))
            .named("Envya Vertex RTX 8070").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_9090 = gpu("gpu_vertex_rtx_9090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 80768, 98304, 700)
                    .on(Microarchitectures.NOETHER, "GN202", 2450).matrixOf(5))
            .named("Envya Vertex RTX 9090").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_10090 = gpu("gpu_vertex_rtx_10090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 104704, 98304, 700)
                    .on(Microarchitectures.PLANCK, "GP202", 2500).matrixOf(5))
            .named("Envya Vertex RTX 10090").register();
    public static final DeferredItem<Item> GPU_VERTEX_RTX_11090 = gpu("gpu_vertex_rtx_11090",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 135808, 131072, 700)
                    .on(Microarchitectures.BORN, "GB202", 2550).matrixOf(6))
            .named("Envya Vertex RTX 11090").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_10900_XT = gpu("gpu_radiance_rx_10900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 9856, 36864, 450)
                    .on(Microarchitectures.RDNA_5, "AT0", 2400).matrixOf(4))
            .named("Velocion Radiance RX 10900 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_10700_XT = gpu("gpu_radiance_rx_10700_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 6144, 24576, 320)
                    .on(Microarchitectures.RDNA_5, "AT2", 2500).matrixOf(4))
            .named("Velocion Radiance RX 10700 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_10600_XT = gpu("gpu_radiance_rx_10600_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_5_0, 3072, 16384, 180)
                    .on(Microarchitectures.RDNA_5, "AT3", 2700).matrixOf(4))
            .named("Velocion Radiance RX 10600 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_11900_XT = gpu("gpu_radiance_rx_11900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 15232, 49152, 450)
                    .on(Microarchitectures.RDNA_6, "AT0-6", 2500).matrixOf(5))
            .named("Velocion Radiance RX 11900 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_11700_XT = gpu("gpu_radiance_rx_11700_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 4416, 24576, 320)
                    .on(Microarchitectures.RDNA_6, "AT2-6", 2600).matrixOf(5))
            .named("Velocion Radiance RX 11700 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_12900_XT = gpu("gpu_radiance_rx_12900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 23296, 65536, 500)
                    .on(Microarchitectures.RDNA_7, "AT0-7", 2600).matrixOf(5))
            .named("Velocion Radiance RX 12900 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_13900_XT = gpu("gpu_radiance_rx_13900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 29056, 98304, 550)
                    .on(Microarchitectures.RDNA_8, "AT0-8", 2650).matrixOf(6))
            .named("Velocion Radiance RX 13900 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_14900_XT = gpu("gpu_radiance_rx_14900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 36288, 98304, 600)
                    .on(Microarchitectures.RDNA_9, "AT0-9", 2700).matrixOf(6))
            .named("Velocion Radiance RX 14900 XT").register();
    public static final DeferredItem<Item> GPU_RADIANCE_RX_15900_XT = gpu("gpu_radiance_rx_15900_xt",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 45312, 131072, 650)
                    .on(Microarchitectures.RDNA_10, "AT0-10", 2750).matrixOf(7))
            .named("Velocion Radiance RX 15900 XT").register();

    // The compute cards, with no video outputs: Envya's Tessera and Velocion's Radiance MI.
    public static final DeferredItem<Item> GPU_TESSERA_R200 = gpu("gpu_tessera_r200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 28672, 294912, 1800)
                    .on(Microarchitectures.RUBIN, "GR100", 1800).matrixOf(28).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera R200").register();
    public static final DeferredItem<Item> GPU_TESSERA_R300 = gpu("gpu_tessera_r300",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 57344, 1048576, 3600)
                    .on(Microarchitectures.RUBIN, "GR300", 1800).matrixOf(28).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera R300").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI455X = gpu("gpu_radiance_mi455x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 24576, 442368, 2300)
                    .on(Microarchitectures.CDNA_5, "MI455", 2400).matrixOf(30).computeOnly())
            .named("Velocion Radiance MI455X").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI500X = gpu("gpu_radiance_mi500x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 31488, 589824, 2600)
                    .on(Microarchitectures.CDNA_6, "MI500", 2500).matrixOf(36).computeOnly())
            .named("Velocion Radiance MI500X").register();
    public static final DeferredItem<Item> GPU_TESSERA_F200 = gpu("gpu_tessera_f200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 72448, 1572864, 4200)
                    .on(Microarchitectures.FEYNMAN, "GF100", 1850).matrixOf(32).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera F200").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI600X = gpu("gpu_radiance_mi600x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 38272, 786432, 3000)
                    .on(Microarchitectures.CDNA_7, "MI600", 2500).matrixOf(45).computeOnly())
            .named("Velocion Radiance MI600X").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI700X = gpu("gpu_radiance_mi700x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 46592, 1048576, 3400)
                    .on(Microarchitectures.CDNA_8, "MI700", 2550).matrixOf(52).computeOnly())
            .named("Velocion Radiance MI700X").register();
    public static final DeferredItem<Item> GPU_TESSERA_D200 = gpu("gpu_tessera_d200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 117888, 2359296, 4800)
                    .on(Microarchitectures.DIRAC, "GD100", 1900).matrixOf(37).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera D200").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI800X = gpu("gpu_radiance_mi800x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 55296, 1310720, 3600)
                    .on(Microarchitectures.CDNA_9, "MI800", 2600).matrixOf(61).computeOnly())
            .named("Velocion Radiance MI800X").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI900X = gpu("gpu_radiance_mi900x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 63488, 1572864, 3800)
                    .on(Microarchitectures.CDNA_10, "MI900", 2600).matrixOf(71).computeOnly())
            .named("Velocion Radiance MI900X").register();
    public static final DeferredItem<Item> GPU_TESSERA_N200 = gpu("gpu_tessera_n200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 169728, 3670016, 5200)
                    .on(Microarchitectures.NOETHER, "GN100", 2000).matrixOf(42).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera N200").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI1000X = gpu("gpu_radiance_mi1000x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 84992, 2097152, 4000)
                    .on(Microarchitectures.CDNA_11, "MI1000", 2650).matrixOf(88).computeOnly())
            .named("Velocion Radiance MI1000X").register();
    public static final DeferredItem<Item> GPU_TESSERA_P200 = gpu("gpu_tessera_p200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 252416, 6291456, 5600)
                    .on(Microarchitectures.PLANCK, "GP100", 2050).matrixOf(43).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera P200").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI1100X = gpu("gpu_radiance_mi1100x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 118784, 2621440, 4200)
                    .on(Microarchitectures.CDNA_12, "MI1100", 2700).matrixOf(96).computeOnly())
            .named("Velocion Radiance MI1100X").register();
    public static final DeferredItem<Item> GPU_TESSERA_BN200 = gpu("gpu_tessera_bn200",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 341760, 8388608, 6000)
                    .on(Microarchitectures.BORN, "GBN100", 2100).matrixOf(44).linking(GpuLink.EVLINK).computeOnly())
            .named("Envya Tessera BN200").register();
    public static final DeferredItem<Item> GPU_RADIANCE_MI1200X = gpu("gpu_radiance_mi1200x",
            new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 146432, 3145728, 4400)
                    .on(Microarchitectures.CDNA_13, "MI1200", 2750).matrixOf(110).computeOnly())
            .named("Velocion Radiance MI1200X").register();

    // The neural processor cards of the AI Servers, by house: Doodle's TPX, Amazone's Trainium, Midsoft's Maia.
    public static final DeferredItem<Item> NPU_DOODLE_TPX_7 = card("npu_doodle_tpx_7",
            new NpuCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_6_0, 4614, 196608, 1000), HardwareEra.ADVANCED)
            .named("Doodle TPX 7 Ironwood").register();
    public static final DeferredItem<Item> NPU_DOODLE_TPX_8T = card("npu_doodle_tpx_8t",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 9200, 294912, 1100), HardwareEra.EXA)
            .named("Doodle TPX 8t Sunfish").register();
    public static final DeferredItem<Item> NPU_DOODLE_TPX_8I = card("npu_doodle_tpx_8i",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 6000, 294912, 800), HardwareEra.EXA)
            .named("Doodle TPX 8i Zebrafish").register();
    public static final DeferredItem<Item> NPU_AMAZONE_TRAINIUM_3 = card("npu_amazone_trainium_3",
            new NpuCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_6_0, 2520, 147456, 700), HardwareEra.ADVANCED)
            .named("Amazone Trainium 3").register();
    public static final DeferredItem<Item> NPU_AMAZONE_TRAINIUM_4 = card("npu_amazone_trainium_4",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 7500, 294912, 900), HardwareEra.EXA)
            .named("Amazone Trainium 4").register();
    public static final DeferredItem<Item> NPU_MIDSOFT_MAIA_200 = card("npu_midsoft_maia_200",
            new NpuCardSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_6_0, 5000, 221184, 900), HardwareEra.ADVANCED)
            .named("Midsoft Maia 200").register();
    public static final DeferredItem<Item> NPU_DOODLE_TPX_9 = card("npu_doodle_tpx_9",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 21000, 589824, 1300), HardwareEra.EXA)
            .named("Doodle TPX 9").register();
    public static final DeferredItem<Item> NPU_AMAZONE_TRAINIUM_5 = card("npu_amazone_trainium_5",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_7_0, 20000, 589824, 1200), HardwareEra.EXA)
            .named("Amazone Trainium 5").register();
    public static final DeferredItem<Item> NPU_DOODLE_TPX_10 = card("npu_doodle_tpx_10",
            new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 55000, 1179648, 1600), HardwareEra.EXA)
            .named("Doodle TPX 10").register();
    /*
     * The Tallas HX1: one model cast into its silicon at the lithography, which it serves very fast on little power
     * and never changes (computers/docs/design/ai.md). The model rides on the card.
     */
    public static final DeferredItem<Item> TALLAS_HX1 = card("tallas_hx1", Hx1Cards.SPEC, HardwareEra.EXA)
            .named("Tallas HX1").register();

    private ExaGraphics() {
    }

    /** Loads the cards, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
