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
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Exa's processors (computers/docs/design/new-parts.md), by their real or extrapolated dates: Integra's Centro
 * Ultra and Velocion's Awayken on the desks, the Threadkiller and the Servo w at the workstations, the Epic and the
 * Servo in the servers. Every one carries a neural processor, a server's at half a desktop's; the low-power efficiency
 * cores of Integra's SoC tile are counted with its efficiency cores, and a chip of efficiency cores only is written as
 * performance cores of its design.
 */
public final class ExaProcessors {
    // Desktop (Integra Centro Ultra, Velocion Awayken)
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C5_4650K = cpu("cpu_integra_centro_ultra_c5_4650k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 8, 3900, 125, false)
                    .on(Microarchitectures.NOVA_LAKE, "Nova Lake-S")
                    .withEfficiencyCores(12, 3100, Microarchitectures.ARCTIC_WOLF).withNpu(52))
            .named("Integra Centro Ultra c5 4650K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C7_4870K = cpu("cpu_integra_centro_ultra_c7_4870k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 14, 3700, 150, false)
                    .on(Microarchitectures.NOVA_LAKE, "Nova Lake-S")
                    .withEfficiencyCores(24, 3000, Microarchitectures.ARCTIC_WOLF).withNpu(63))
            .named("Integra Centro Ultra c7 4870K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_4970K = cpu("cpu_integra_centro_ultra_c9_4970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 16, 3600, 150, false)
                    .on(Microarchitectures.NOVA_LAKE, "Nova Lake-S")
                    .withEfficiencyCores(32, 2900, Microarchitectures.ARCTIC_WOLF).withNpu(74))
            .named("Integra Centro Ultra c9 4970K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_4990KX_BLLC =
            cpu("cpu_integra_centro_ultra_c9_4990kx_bllc",
                    new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 16, 3500, 175, false)
                    .on(Microarchitectures.NOVA_LAKE, "Nova Lake-S")
                    .withEfficiencyCores(32, 2800, Microarchitectures.ARCTIC_WOLF).withNpu(74))
            .named("Integra Centro Ultra c9 4990KX bLLC").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C7_5870K = cpu("cpu_integra_centro_ultra_c7_5870k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 16, 3800, 150, false)
                    .on(Microarchitectures.RAZOR_LAKE, "Razor Lake-S")
                    .withEfficiencyCores(32, 3000, Microarchitectures.RAZOR_LAKE_E).withNpu(128))
            .named("Integra Centro Ultra c7 5870K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_5970K = cpu("cpu_integra_centro_ultra_c9_5970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 20, 3700, 150, false)
                    .on(Microarchitectures.RAZOR_LAKE, "Razor Lake-S")
                    .withEfficiencyCores(44, 2900, Microarchitectures.RAZOR_LAKE_E).withNpu(150))
            .named("Integra Centro Ultra c9 5970K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_5990KX_BLLC =
            cpu("cpu_integra_centro_ultra_c9_5990kx_bllc",
                    new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_1954, 20, 3600, 175, false)
                    .on(Microarchitectures.RAZOR_LAKE, "Razor Lake-S")
                    .withEfficiencyCores(44, 2800, Microarchitectures.RAZOR_LAKE_E).withNpu(150))
            .named("Integra Centro Ultra c9 5990KX bLLC").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C7_6870K = cpu("cpu_integra_centro_ultra_c7_6870k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2178, 20, 3900, 150, false)
                    .on(Microarchitectures.HAMMER_LAKE, "Hammer Lake-S")
                    .withEfficiencyCores(36, 3100, Microarchitectures.HAMMER_LAKE_E).withNpu(255))
            .named("Integra Centro Ultra c7 6870K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_6970K = cpu("cpu_integra_centro_ultra_c9_6970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2178, 24, 3800, 150, false)
                    .on(Microarchitectures.HAMMER_LAKE, "Hammer Lake-S")
                    .withEfficiencyCores(48, 3000, Microarchitectures.HAMMER_LAKE_E).withNpu(300))
            .named("Integra Centro Ultra c9 6970K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C5_7650K = cpu("cpu_integra_centro_ultra_c5_7650k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2400, 14, 4100, 125, false)
                    .on(Microarchitectures.JUNIPER_LAKE, "Juniper Lake-S")
                    .withEfficiencyCores(24, 3300, Microarchitectures.JUNIPER_LAKE_E).withNpu(315))
            .named("Integra Centro Ultra c5 7650K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_7970K = cpu("cpu_integra_centro_ultra_c9_7970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2400, 28, 3900, 150, false)
                    .on(Microarchitectures.JUNIPER_LAKE, "Juniper Lake-S")
                    .withEfficiencyCores(60, 3100, Microarchitectures.JUNIPER_LAKE_E).withNpu(450))
            .named("Integra Centro Ultra c9 7970K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_8970K = cpu("cpu_integra_centro_ultra_c9_8970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2650, 32, 3950, 150, false)
                    .on(Microarchitectures.SPRUCE_LAKE, "Spruce Lake-S")
                    .withEfficiencyCores(68, 3150, Microarchitectures.SPRUCE_LAKE_E).withNpu(600))
            .named("Integra Centro Ultra c9 8970K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C5_8650K = cpu("cpu_integra_centro_ultra_c5_8650k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2650, 16, 4150, 125, false)
                    .on(Microarchitectures.SPRUCE_LAKE, "Spruce Lake-S")
                    .withEfficiencyCores(28, 3350, Microarchitectures.SPRUCE_LAKE_E).withNpu(420))
            .named("Integra Centro Ultra c5 8650K").register();
    public static final DeferredItem<Item> CPU_INTEGRA_CENTRO_ULTRA_C9_9970K = cpu("cpu_integra_centro_ultra_c9_9970k",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_2900, 36, 4000, 150, false)
                    .on(Microarchitectures.LARCH_LAKE, "Larch Lake-S")
                    .withEfficiencyCores(76, 3200, Microarchitectures.LARCH_LAKE_E).withNpu(800))
            .named("Integra Centro Ultra c9 9970K").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_5_10600X = cpu("cpu_velocion_awayken_5_10600x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM5, 6, 4600, 105, false)
                    .on(Microarchitectures.WAY_6, "Olympic Ridge").withSmt().withNpu(52))
            .named("Velocion Awayken 5 10600X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_7_10800X3D = cpu("cpu_velocion_awayken_7_10800x3d",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM5, 12, 4300, 120, false)
                    .on(Microarchitectures.WAY_6, "Olympic Ridge").withSmt().withNpu(63))
            .named("Velocion Awayken 7 10800X3D").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_10900X = cpu("cpu_velocion_awayken_9_10900x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM5, 12, 4500, 120, false)
                    .on(Microarchitectures.WAY_6, "Olympic Ridge").withSmt().withNpu(63))
            .named("Velocion Awayken 9 10900X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_10950X = cpu("cpu_velocion_awayken_9_10950x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM5, 16, 4400, 170, false)
                    .on(Microarchitectures.WAY_6, "Olympic Ridge").withSmt().withNpu(74))
            .named("Velocion Awayken 9 10950X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_10990X3D = cpu("cpu_velocion_awayken_9_10990x3d",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM5, 24, 4100, 170, false)
                    .on(Microarchitectures.WAY_6, "Olympic Ridge").withSmt().withNpu(74))
            .named("Velocion Awayken 9 10990X3D").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_7_11700X = cpu("cpu_velocion_awayken_7_11700x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM6, 12, 4700, 105, false)
                    .on(Microarchitectures.WAY_7, "Cascade Ridge").withSmt().withNpu(128))
            .named("Velocion Awayken 7 11700X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_11900X = cpu("cpu_velocion_awayken_9_11900x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM6, 16, 4600, 120, false)
                    .on(Microarchitectures.WAY_7, "Cascade Ridge").withSmt().withNpu(150))
            .named("Velocion Awayken 9 11900X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_11990X3D = cpu("cpu_velocion_awayken_9_11990x3d",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM6, 32, 4200, 170, false)
                    .on(Microarchitectures.WAY_7, "Cascade Ridge").withSmt().withNpu(150))
            .named("Velocion Awayken 9 11990X3D").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_7_12700X = cpu("cpu_velocion_awayken_7_12700x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM6, 16, 4800, 105, false)
                    .on(Microarchitectures.WAY_8, "Aurora Ridge").withSmt().withNpu(255))
            .named("Velocion Awayken 7 12700X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_12990X3D = cpu("cpu_velocion_awayken_9_12990x3d",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM6, 40, 4200, 170, false)
                    .on(Microarchitectures.WAY_8, "Aurora Ridge").withSmt().withNpu(300))
            .named("Velocion Awayken 9 12990X3D").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_13990X = cpu("cpu_velocion_awayken_9_13990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM7, 48, 4200, 170, false)
                    .on(Microarchitectures.WAY_9, "Teton Ridge").withSmt().withNpu(450))
            .named("Velocion Awayken 9 13990X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_7_13700X = cpu("cpu_velocion_awayken_7_13700x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM7, 24, 4900, 105, false)
                    .on(Microarchitectures.WAY_9, "Teton Ridge").withSmt().withNpu(382))
            .named("Velocion Awayken 7 13700X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_14990X = cpu("cpu_velocion_awayken_9_14990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM7, 56, 4250, 170, false)
                    .on(Microarchitectures.WAY_10, "Denali Ridge").withSmt().withNpu(600))
            .named("Velocion Awayken 9 14990X").register();
    public static final DeferredItem<Item> CPU_VELOCION_AWAYKEN_9_15990X = cpu("cpu_velocion_awayken_9_15990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.AM8, 64, 4300, 170, false)
                    .on(Microarchitectures.WAY_11, "Rainier Ridge").withSmt().withNpu(800))
            .named("Velocion Awayken 9 15990X").register();

    // Workstation and HEDT (Velocion Threadkiller, Integra Servo w)
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_10970X = cpu("cpu_velocion_threadkiller_10970x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR5, 48, 3700, 350, false)
                    .on(Microarchitectures.WAY_6, "").withSmt().withNpu(63))
            .named("Velocion Threadkiller 10970X").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_10990X = cpu("cpu_velocion_threadkiller_10990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR5, 96, 3300, 350, false)
                    .on(Microarchitectures.WAY_6, "").withSmt().withNpu(74))
            .named("Velocion Threadkiller 10990X").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_10995WX = cpu("cpu_velocion_threadkiller_10995wx",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR5, 144, 2700, 400, false)
                    .on(Microarchitectures.WAY_6, "").withSmt().withNpu(74))
            .named("Velocion Threadkiller 10995WX").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_11990X = cpu("cpu_velocion_threadkiller_11990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR6, 128, 3300, 400, false)
                    .on(Microarchitectures.WAY_7, "").withSmt().withNpu(128))
            .named("Velocion Threadkiller 11990X").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_11995WX = cpu("cpu_velocion_threadkiller_11995wx",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR6, 192, 2800, 450, false)
                    .on(Microarchitectures.WAY_7, "").withSmt().withNpu(150))
            .named("Velocion Threadkiller 11995WX").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_12995WX = cpu("cpu_velocion_threadkiller_12995wx",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR6, 256, 2900, 450, false)
                    .on(Microarchitectures.WAY_8, "").withSmt().withNpu(300))
            .named("Velocion Threadkiller 12995WX").register();
    public static final DeferredItem<Item> CPU_VELOCION_THREADKILLER_13995WX = cpu("cpu_velocion_threadkiller_13995wx",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.STR7, 320, 3000, 500, false)
                    .on(Microarchitectures.WAY_9, "").withSmt().withNpu(450))
            .named("Velocion Threadkiller 13995WX").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_W9_5990X = cpu("cpu_integra_servo_w9_5990x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 96, 2600, 400, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids-WS").withNpu(85))
            .named("Integra Servo w9 5990X").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_W9_5995X = cpu("cpu_integra_servo_w9_5995x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 128, 2400, 450, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids-WS").withNpu(100))
            .named("Integra Servo w9 5995X").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_W9_6995X = cpu("cpu_integra_servo_w9_6995x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 160, 2700, 450, false)
                    .on(Microarchitectures.CORAL_RAPIDS, "Coral Rapids-WS").withSmt().withNpu(210))
            .named("Integra Servo w9 6995X").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_W9_8995X = cpu("cpu_integra_servo_w9_8995x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_10500, 256, 3000, 500, false)
                    .on(Microarchitectures.TOPAZ_RAPIDS, "Topaz Rapids-WS").withSmt().withNpu(520))
            .named("Integra Servo w9 8995X").register();

    // Server (Velocion Epic, Integra Servo)
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATA_6_288E = cpu("cpu_integra_servo_plata_6_288e",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_7529, 288, 2000, 450, false)
                    .on(Microarchitectures.DARKMONT, "Clearwater Forest").withNpu(18))
            .named("Integra Servo Plata 6+ 288E").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATA_6_144E = cpu("cpu_integra_servo_plata_6_144e",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_7529, 144, 2300, 300, false)
                    .on(Microarchitectures.DARKMONT, "Clearwater Forest").withNpu(18))
            .named("Integra Servo Plata 6+ 144E").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_7256 = cpu("cpu_integra_servo_platina_7256",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 256, 2300, 650, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids").withNpu(18))
            .named("Integra Servo Platina 7256").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_7192 = cpu("cpu_integra_servo_platina_7192",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 192, 2400, 500, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids").withNpu(18))
            .named("Integra Servo Platina 7192").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_ORO_7128 = cpu("cpu_integra_servo_oro_7128",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 128, 2800, 400, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids").withNpu(18))
            .named("Integra Servo Oro 7128").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATA_7064 = cpu("cpu_integra_servo_plata_7064",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 64, 3200, 300, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids").withNpu(18))
            .named("Integra Servo Plata 7064").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_BRONZO_7032F = cpu("cpu_integra_servo_bronzo_7032f",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 32, 3800, 270, false)
                    .on(Microarchitectures.DIAMOND_RAPIDS, "Diamond Rapids").withNpu(18))
            .named("Integra Servo Bronzo 7032F").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9996 = cpu("cpu_velocion_epic_9996",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 256, 2550, 600, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9996").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9846 = cpu("cpu_velocion_epic_9846",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 168, 2850, 500, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9846").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9756 = cpu("cpu_velocion_epic_9756",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 128, 2700, 500, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9756").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9656 = cpu("cpu_velocion_epic_9656",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 96, 3100, 400, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9656").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9476F = cpu("cpu_velocion_epic_9476f",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 48, 3900, 360, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9476F").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9176F = cpu("cpu_velocion_epic_9176f",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 16, 4700, 320, false)
                    .on(Microarchitectures.WAY_6, "Venice").withSmt().withNpu(18))
            .named("Velocion Epic 9176F").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9876X = cpu("cpu_velocion_epic_9876x",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 96, 3000, 400, false)
                    .on(Microarchitectures.WAY_6, "Venice-X").withSmt().withNpu(18))
            .named("Velocion Epic 9876X").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9997 = cpu("cpu_velocion_epic_9997",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 384, 2500, 700, false)
                    .on(Microarchitectures.WAY_7, "Florence").withSmt().withNpu(25))
            .named("Velocion Epic 9997").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9957 = cpu("cpu_velocion_epic_9957",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 192, 3000, 500, false)
                    .on(Microarchitectures.WAY_7, "Florence").withSmt().withNpu(25))
            .named("Velocion Epic 9957").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9737F = cpu("cpu_velocion_epic_9737f",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP7, 64, 4100, 400, false)
                    .on(Microarchitectures.WAY_7, "Florence").withSmt().withNpu(25))
            .named("Velocion Epic 9737F").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_8320 = cpu("cpu_integra_servo_platina_8320",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 320, 2300, 700, false)
                    .on(Microarchitectures.CORAL_RAPIDS, "Coral Rapids").withSmt().withNpu(25))
            .named("Integra Servo Platina 8320").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_ORO_8128 = cpu("cpu_integra_servo_oro_8128",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_9324, 128, 3000, 400, false)
                    .on(Microarchitectures.CORAL_RAPIDS, "Coral Rapids").withSmt().withNpu(25))
            .named("Integra Servo Oro 8128").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9998 = cpu("cpu_velocion_epic_9998",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP8, 512, 2400, 800, false)
                    .on(Microarchitectures.WAY_8, "Ravenna").withSmt().withNpu(52))
            .named("Velocion Epic 9998").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9958 = cpu("cpu_velocion_epic_9958",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP8, 256, 3000, 600, false)
                    .on(Microarchitectures.WAY_8, "Ravenna").withSmt().withNpu(52))
            .named("Velocion Epic 9958").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_9400 = cpu("cpu_integra_servo_platina_9400",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_10200, 400, 2500, 800, false)
                    .on(Microarchitectures.RUBY_RAPIDS, "Ruby Rapids").withSmt().withNpu(52))
            .named("Integra Servo Platina 9400").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_9576E = cpu("cpu_integra_servo_platina_9576e",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_10200, 576, 2000, 500, false)
                    .on(Microarchitectures.CEDAR_FOREST, "Cedar Forest").withNpu(38))
            .named("Integra Servo Platina 9576E").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_9999 = cpu("cpu_velocion_epic_9999",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP8, 640, 2500, 900, false)
                    .on(Microarchitectures.WAY_9, "Verona").withSmt().withNpu(92))
            .named("Velocion Epic 9999").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_10996 = cpu("cpu_velocion_epic_10996",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP9, 768, 2600, 1000, false)
                    .on(Microarchitectures.WAY_10, "Padua").withSmt().withNpu(130))
            .named("Velocion Epic 10996").register();
    public static final DeferredItem<Item> CPU_INTEGRA_SERVO_PLATINA_11640 = cpu("cpu_integra_servo_platina_11640",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.LGA_11000, 640, 2800, 1000, false)
                    .on(Microarchitectures.OPAL_RAPIDS, "Opal Rapids").withSmt().withNpu(130))
            .named("Integra Servo Platina 11640").register();
    public static final DeferredItem<Item> CPU_VELOCION_EPIC_11996 = cpu("cpu_velocion_epic_11996",
            new CpuSpec(HardwareEra.EXA, CpuSocketId.SP9, 896, 2700, 1100, false)
                    .on(Microarchitectures.WAY_11, "Bologna").withSmt().withNpu(175))
            .named("Velocion Epic 11996").register();

    private ExaProcessors() {
    }

    /** Loads the processors, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
