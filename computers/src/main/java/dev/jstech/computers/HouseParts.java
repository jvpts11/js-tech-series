/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.board;
import static dev.jstech.computers.PartItems.cpu;
import static dev.jstech.computers.PartItems.gpu;

import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.HouseBoards;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.hardware.Microarchitectures;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.SlotWidth;
import dev.jstech.computers.registry.OwnHardware;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Sun's, Prophet's and Pakard's processors and boards (computers/docs/design/new-parts.md): SPARC from the SuperSPARK's
 * MBus modules to the M8, and Integra's Itanic from Merced to Kittson, on the boards their houses made for them. The
 * workstations' boards are ATX or EATX, the rack servers' EEB and the Mainframes' cells MTX, so each goes in the
 * machine its real one stood in.
 */
public final class HouseParts {
    // Sun's and Prophet's SPARC processors: the modules, then the sockets of the T and M lines.
    public static final DeferredItem<Item> CPU_SUN_SUPERSPARK_60 = cpu("cpu_sun_superspark_60",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V8, CpuSocketId.MBUS, 1, 60, 15, false)
                    .on(Microarchitectures.SUPERSPARK, "Viking"))
            .named("Sun SuperSPARK 60").register();
    public static final DeferredItem<Item> CPU_SUN_SUPERSPARK_II_85 = cpu("cpu_sun_superspark_ii_85",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V8, CpuSocketId.MBUS, 1, 85, 16, false)
                    .on(Microarchitectures.SUPERSPARK_II, "Voyager"))
            .named("Sun SuperSPARK-II 85").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_I_167 = cpu("cpu_sun_ultraspark_i_167",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V9, CpuSocketId.UPA, 1, 167, 30, false)
                    .on(Microarchitectures.ULTRASPARK_I, "Spitfire"))
            .named("Sun UltraSPARK I 167").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_II_300 = cpu("cpu_sun_ultraspark_ii_300",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V9, CpuSocketId.UPA, 1, 300, 25, false)
                    .on(Microarchitectures.ULTRASPARK_II, "Blackbird"))
            .named("Sun UltraSPARK II 300").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_II_400 = cpu("cpu_sun_ultraspark_ii_400",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V9, CpuSocketId.UPA, 1, 400, 23, false)
                    .on(Microarchitectures.ULTRASPARK_II, "Sapphire-Black"))
            .named("Sun UltraSPARK II 400").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_II_I_440 = cpu("cpu_sun_ultraspark_ii_i_440",
            new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V9, CpuSocketId.UPA, 1, 440, 20, false)
                    .on(Microarchitectures.ULTRASPARK_II, "Sabre"))
            .named("Sun UltraSPARK IIi 440").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_III_750 = cpu("cpu_sun_ultraspark_iii_750",
            new CpuSpec(HardwareEra.LEGACY, Isas.SPARC_V9, CpuSocketId.FIREPLANE, 1, 750, 70, false)
                    .on(Microarchitectures.ULTRASPARK_III, "Cheetah"))
            .named("Sun UltraSPARK III 750").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_III_CU_900 = cpu("cpu_sun_ultraspark_iii_cu_900",
            new CpuSpec(HardwareEra.LEGACY, Isas.SPARC_V9, CpuSocketId.FIREPLANE, 1, 900, 65, false)
                    .on(Microarchitectures.ULTRASPARK_III, "Cheetah+"))
            .named("Sun UltraSPARK III Cu 900").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_III_CU_1200 = cpu("cpu_sun_ultraspark_iii_cu_1200",
            new CpuSpec(HardwareEra.LEGACY, Isas.SPARC_V9, CpuSocketId.FIREPLANE, 1, 1200, 55, false)
                    .on(Microarchitectures.ULTRASPARK_III, "Cheetah+"))
            .named("Sun UltraSPARK III Cu 1200").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_III_I_1593 = cpu("cpu_sun_ultraspark_iii_i_1593",
            new CpuSpec(HardwareEra.LEGACY, Isas.SPARC_V9, CpuSocketId.MPGA_959, 1, 1593, 52, false)
                    .on(Microarchitectures.ULTRASPARK_III, "Jalapeno"))
            .named("Sun UltraSPARK IIIi 1593").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_T1_1000 = cpu("cpu_sun_ultraspark_t1_1000",
            new CpuSpec(HardwareEra.TRANSITION, Isas.SPARC_V9, CpuSocketId.LGA_1933, 8, 1000, 72, false)
                    .on(Microarchitectures.NIAGARA, "Niagara").withSmt())
            .named("Sun UltraSPARK T1 1000").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_T1_1400 = cpu("cpu_sun_ultraspark_t1_1400",
            new CpuSpec(HardwareEra.TRANSITION, Isas.SPARC_V9, CpuSocketId.LGA_1933, 8, 1400, 72, false)
                    .on(Microarchitectures.NIAGARA, "Niagara").withSmt())
            .named("Sun UltraSPARK T1 1400").register();
    public static final DeferredItem<Item> CPU_SUN_ULTRASPARK_T2_1400 = cpu("cpu_sun_ultraspark_t2_1400",
            new CpuSpec(HardwareEra.TRANSITION, Isas.SPARC_V9, CpuSocketId.LGA_1831, 8, 1400, 95, false)
                    .on(Microarchitectures.NIAGARA_2, "Niagara 2").withSmt())
            .named("Sun UltraSPARK T2 1400").register();
    public static final DeferredItem<Item> CPU_PROPHET_SPARC_T4_3000 = cpu("cpu_prophet_sparc_t4_3000",
            new CpuSpec(HardwareEra.STANDARD, Isas.SPARC_V9, CpuSocketId.SPARC_T, 8, 3000, 120, false)
                    .on(Microarchitectures.S3, "T4").withSmt())
            .named("Prophet SPARC T4 3000").register();
    public static final DeferredItem<Item> CPU_PROPHET_SPARC_T5_3600 = cpu("cpu_prophet_sparc_t5_3600",
            new CpuSpec(HardwareEra.STANDARD, Isas.SPARC_V9, CpuSocketId.SPARC_T, 16, 3600, 140, false)
                    .on(Microarchitectures.S3_PLUS, "T5").withSmt())
            .named("Prophet SPARC T5 3600").register();
    public static final DeferredItem<Item> CPU_PROPHET_SPARC_M7_4130 = cpu("cpu_prophet_sparc_m7_4130",
            new CpuSpec(HardwareEra.STANDARD, Isas.SPARC_V9, CpuSocketId.SPARC_M, 32, 4130, 250, false)
                    .on(Microarchitectures.S4, "M7").withSmt())
            .named("Prophet SPARC M7 4130").register();
    public static final DeferredItem<Item> CPU_PROPHET_SPARC_M8_5060 = cpu("cpu_prophet_sparc_m8_5060",
            new CpuSpec(HardwareEra.ADVANCED, Isas.SPARC_V9, CpuSocketId.SPARC_M, 32, 5060, 300, false)
                    .on(Microarchitectures.S5, "M8").withSmt())
            .named("Prophet SPARC M8 5060").register();

    // Integra's Itanic, Merced to Kittson.
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_733 = cpu("cpu_integra_itanic_733",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC418, 1, 733, 116, false)
                    .on(Microarchitectures.MERCED, "Merced"))
            .named("Integra Itanic 733").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_800 = cpu("cpu_integra_itanic_800",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC418, 1, 800, 130, false)
                    .on(Microarchitectures.MERCED, "Merced"))
            .named("Integra Itanic 800").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_900 = cpu("cpu_integra_itanic_2_900",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC611, 1, 900, 130, false)
                    .on(Microarchitectures.MCKINLEY, "McKinley"))
            .named("Integra Itanic 2 900").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_1000 = cpu("cpu_integra_itanic_2_1000",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC611, 1, 1000, 130, false)
                    .on(Microarchitectures.MCKINLEY, "McKinley"))
            .named("Integra Itanic 2 1000").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_1300 = cpu("cpu_integra_itanic_2_1300",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC611, 1, 1300, 130, false)
                    .on(Microarchitectures.MADISON, "Madison"))
            .named("Integra Itanic 2 1300").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_1500 = cpu("cpu_integra_itanic_2_1500",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC611, 1, 1500, 130, false)
                    .on(Microarchitectures.MADISON, "Madison"))
            .named("Integra Itanic 2 1500").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_1600 = cpu("cpu_integra_itanic_2_1600",
            new CpuSpec(HardwareEra.LEGACY, Isas.IA_64, CpuSocketId.PAC611, 1, 1600, 130, false)
                    .on(Microarchitectures.MADISON, "Madison 9M"))
            .named("Integra Itanic 2 1600").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_9050 = cpu("cpu_integra_itanic_2_9050",
            new CpuSpec(HardwareEra.TRANSITION, Isas.IA_64, CpuSocketId.PAC611, 2, 1600, 104, false)
                    .on(Microarchitectures.MONTECITO, "Montecito").withSmt())
            .named("Integra Itanic 2 9050").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_2_9150M = cpu("cpu_integra_itanic_2_9150m",
            new CpuSpec(HardwareEra.TRANSITION, Isas.IA_64, CpuSocketId.PAC611, 2, 1660, 104, false)
                    .on(Microarchitectures.MONTVALE, "Montvale").withSmt())
            .named("Integra Itanic 2 9150M").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_9350 = cpu("cpu_integra_itanic_9350",
            new CpuSpec(HardwareEra.TRANSITION, Isas.IA_64, CpuSocketId.LGA_1248, 4, 1730, 185, false)
                    .on(Microarchitectures.TUKWILA, "Tukwila").withSmt())
            .named("Integra Itanic 9350").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_9540 = cpu("cpu_integra_itanic_9540",
            new CpuSpec(HardwareEra.STANDARD, Isas.IA_64, CpuSocketId.LGA_1248, 8, 2130, 170, false)
                    .on(Microarchitectures.POULSON, "Poulson").withSmt())
            .named("Integra Itanic 9540").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_9560 = cpu("cpu_integra_itanic_9560",
            new CpuSpec(HardwareEra.STANDARD, Isas.IA_64, CpuSocketId.LGA_1248, 8, 2530, 170, false)
                    .on(Microarchitectures.POULSON, "Poulson").withSmt())
            .named("Integra Itanic 9560").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_9740 = cpu("cpu_integra_itanic_9740",
            new CpuSpec(HardwareEra.ADVANCED, Isas.IA_64, CpuSocketId.LGA_1248, 8, 2130, 170, false)
                    .on(Microarchitectures.KITTSON, "Kittson").withSmt())
            .named("Integra Itanic 9740").register();
    public static final DeferredItem<Item> CPU_INTEGRA_ITANIC_9760 = cpu("cpu_integra_itanic_9760",
            new CpuSpec(HardwareEra.ADVANCED, Isas.IA_64, CpuSocketId.LGA_1248, 8, 2660, 170, false)
                    .on(Microarchitectures.KITTSON, "Kittson").withSmt())
            .named("Integra Itanic 9760").register();

    /*
     * Sun's SBus graphics cards, the SPARKstations' and the Ultra 1's picture: the CG3, a plain frame buffer of eight
     * bits; the GX, accelerated; the TurboGX, the faster GX under a small sink; and the ZX, the 3D card of 24 bits.
     */
    public static final DeferredItem<Item> GPU_SUN_CG3 = gpu("gpu_sun_cg3",
            new GpuSpec(HardwareEra.VINTAGE, PcieGeneration.SBUS, 1, 1, 5).on(Microarchitectures.VGA, "CG3", 25))
            .named("Sun CG3").register();
    public static final DeferredItem<Item> GPU_SUN_GX = gpu("gpu_sun_gx",
            new GpuSpec(HardwareEra.VINTAGE, PcieGeneration.SBUS, 1, 1, 8).on(Microarchitectures.VGA, "CG6", 33))
            .named("Sun GX").register();
    public static final DeferredItem<Item> GPU_SUN_TURBOGX = gpu("gpu_sun_turbogx",
            new GpuSpec(HardwareEra.VINTAGE, PcieGeneration.SBUS, 1, 2, 10).on(Microarchitectures.VGA, "CG6", 40))
            .named("Sun TurboGX").register();
    public static final DeferredItem<Item> GPU_SUN_ZX = gpu("gpu_sun_zx",
            new GpuSpec(HardwareEra.VINTAGE, PcieGeneration.SBUS, 2, 4, 20).on(Microarchitectures.RENDITION, "Leo",
                    40))
            .named("Sun ZX").register();

    /*
     * The small graphics cards of the servers, whose boards have x8 slots and no wider one: a card with an edge that
     * short, enough memory for the screens of its era and little else. The XVR-300 is Sun's own; the others are the
     * plain cards every house sold beside its servers.
     */
    public static final DeferredItem<Item> GPU_SUN_XVR_300 = gpu("gpu_sun_xvr_300",
            new GpuSpec(HardwareEra.TRANSITION, PcieGeneration.PCIE_1_0, 4, 128, 24)
                    .on(Microarchitectures.R300, "RV370", 400).wide(SlotWidth.X8))
            .named("Sun XVR-300").register();
    public static final DeferredItem<Item> GPU_FLAREPRO_2270 = gpu("gpu_flarepro_2270",
            new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_2_0, 80, 512, 15)
                    .on(Microarchitectures.TERASCALE, "RV810", 600).wide(SlotWidth.X8))
            .named("Velocion FlarePro 2270").register();
    public static final DeferredItem<Item> GPU_FLAREPRO_WX_2100 = gpu("gpu_flarepro_wx_2100",
            new GpuSpec(HardwareEra.ADVANCED, PcieGeneration.PCIE_3_0, 512, 2048, 35)
                    .on(Microarchitectures.GCN, "Lexa", 1219).wide(SlotWidth.X8))
            .named("Velocion FlarePro WX 2100").register();

    /*
     * Their boards, each the house's own, assembled on a jig of its own. The workstations' are closed hardware: each
     * takes the form of the one machine it goes in (HouseBoards). The SPARKstation 1's and 5's carry their processor
     * soldered where a socket would be, the SPARC 25 of the Sun-4c and the microSPARK II 110.
     */
    public static final DeferredItem<Item> SUN_BOARD_SUN4C =
            board("sun_board_sun4c", MotherboardSpec.grouped(HouseBoards.SUN_SPARKSTATION_1, HardwareEra.VINTAGE,
                    CpuSocketId.SOLDERED, 1, Set.of(RamGeneration.SIMM), 8, 2,
                    ExpansionSlotGroup.legacy(3, PcieGeneration.SBUS))
                    .withSoldered(new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V7, CpuSocketId.SOLDERED, 1, 25, 5,
                            false).on(Microarchitectures.SPARC_V7_DESIGN, "")))
                    .named("Sun Sun-4c Board").register();
    public static final DeferredItem<Item> SUN_BOARD_SPARKSTATION_5 =
            board("sun_board_sparkstation_5", MotherboardSpec.grouped(HouseBoards.SUN_SPARKSTATION_5,
                    HardwareEra.VINTAGE, CpuSocketId.SOLDERED, 1, Set.of(RamGeneration.SIMM), 8, 2,
                    ExpansionSlotGroup.legacy(3, PcieGeneration.SBUS))
                    .withSoldered(new CpuSpec(HardwareEra.VINTAGE, Isas.SPARC_V8, CpuSocketId.SOLDERED, 1, 110, 6,
                            false).on(Microarchitectures.MICROSPARK_II, "Swift")))
                    .named("Sun SPARKstation 5 Board").register();
    public static final DeferredItem<Item> SUN_BOARD_MBUS =
            board("sun_board_mbus", MotherboardSpec.grouped(HouseBoards.SUN_SPARKSTATION_20, HardwareEra.VINTAGE,
                    CpuSocketId.MBUS, 4, Set.of(RamGeneration.SIMM), 8, 2,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.SBUS)))
                    .named("Sun MBus Board").register();
    public static final DeferredItem<Item> SUN_BOARD_UPA =
            board("sun_board_upa", MotherboardSpec.grouped(HouseBoards.SUN_ULTRA_1, HardwareEra.VINTAGE,
                    CpuSocketId.UPA, 2, Set.of(RamGeneration.SIMM), 8, 2,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.SBUS)))
                    .named("Sun UPA Board").register();
    public static final DeferredItem<Item> SUN_BOARD_PCI =
            board("sun_board_pci", MotherboardSpec.grouped(HouseBoards.SUN_ULTRA_60, HardwareEra.VINTAGE,
                    CpuSocketId.UPA, 2, Set.of(RamGeneration.SDRAM), 16, 2,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.PCI)))
                    .named("Sun PCI Board").register();
    public static final DeferredItem<Item> SUN_BOARD_GIGAPLANE =
            board("sun_board_gigaplane", MotherboardSpec.grouped(HouseBoards.SUN_ENTERPRISE_450, HardwareEra.VINTAGE,
                    CpuSocketId.UPA, 4, Set.of(RamGeneration.SDRAM), 20, 8,
                    ExpansionSlotGroup.legacy(10, PcieGeneration.PCI)))
                    .named("Sun Gigaplane Board").register();
    public static final DeferredItem<Item> SUN_BOARD_STARFLARE =
            board("sun_board_starflare", MotherboardSpec.grouped(HouseBoards.SUN_STARFLARE, HardwareEra.VINTAGE,
                    CpuSocketId.UPA, 4, Set.of(RamGeneration.SDRAM), 16, 0,
                    ExpansionSlotGroup.legacy(2, PcieGeneration.SBUS)))
                    .named("Sun Starflare System Board").register();
    public static final DeferredItem<Item> SUN_BOARD_FIREPLANE =
            board("sun_board_fireplane", MotherboardSpec.grouped(HouseBoards.SUN_BLADE_1000, HardwareEra.LEGACY,
                    CpuSocketId.FIREPLANE, 2, Set.of(RamGeneration.SDRAM), 8, 2,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.PCI)))
                    .named("Sun Fireplane Board").register();
    public static final DeferredItem<Item> SUN_BOARD_FIREPLANE_8 =
            board("sun_board_fireplane_8", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.LEGACY,
                    CpuSocketId.FIREPLANE, 8, Set.of(RamGeneration.SDRAM), 32, 6,
                    ExpansionSlotGroup.legacy(9, PcieGeneration.PCI)))
                    .named("Sun Fireplane Board (8-way)").register();
    public static final DeferredItem<Item> SUN_BOARD_IIII =
            board("sun_board_iiii", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.LEGACY,
                    CpuSocketId.MPGA_959, 2, Set.of(RamGeneration.DDR), 8, 4,
                    ExpansionSlotGroup.legacy(3, PcieGeneration.PCI)))
                    .named("Sun IIIi Board").register();
    public static final DeferredItem<Item> SUN_BOARD_NIAGARA =
            board("sun_board_niagara", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.TRANSITION,
                    CpuSocketId.LGA_1933, 1, Set.of(RamGeneration.DDR2), 16, 4,
                    ExpansionSlotGroup.of(3, PcieGeneration.PCIE_1_0, SlotWidth.X8),
                    ExpansionSlotGroup.legacy(2, PcieGeneration.PCI)))
                    .named("Sun Niagara Board").register();
    public static final DeferredItem<Item> SUN_BOARD_NIAGARA_2 =
            board("sun_board_niagara_2", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.TRANSITION,
                    CpuSocketId.LGA_1831, 1, Set.of(RamGeneration.DDR2), 16, 8,
                    ExpansionSlotGroup.of(6, PcieGeneration.PCIE_1_0, SlotWidth.X8)))
                    .named("Sun Niagara 2 Board").register();
    public static final DeferredItem<Item> PROPHET_BOARD_SPARC_T =
            board("prophet_board_sparc_t", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.STANDARD,
                    CpuSocketId.SPARC_T, 2, Set.of(RamGeneration.DDR3), 16, 8,
                    ExpansionSlotGroup.of(6, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Prophet SPARC T Board").register();
    public static final DeferredItem<Item> PROPHET_BOARD_SPARC_M7 =
            board("prophet_board_sparc_m7", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.STANDARD,
                    CpuSocketId.SPARC_M, 8, Set.of(RamGeneration.DDR4), 64, 8,
                    ExpansionSlotGroup.of(8, PcieGeneration.PCIE_3_0, SlotWidth.X8)))
                    .named("Prophet SPARC M7 Board").register();
    public static final DeferredItem<Item> PROPHET_BOARD_SPARC_M =
            board("prophet_board_sparc_m", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.ADVANCED,
                    CpuSocketId.SPARC_M, 8, Set.of(RamGeneration.DDR4), 64, 8,
                    ExpansionSlotGroup.of(8, PcieGeneration.PCIE_3_0, SlotWidth.X8)))
                    .named("Prophet SPARC M Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_I2000 =
            board("pakard_board_i2000", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.LEGACY,
                    CpuSocketId.PAC418, 2, Set.of(RamGeneration.SDRAM), 16, 2,
                    ExpansionSlotGroup.legacy(6, PcieGeneration.PCI)))
                    .named("Pakard i2000 Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_ZX1 =
            board("pakard_board_zx1", MotherboardSpec.grouped(HouseBoards.PAKARD_ZX1, HardwareEra.LEGACY,
                    CpuSocketId.PAC611, 2, Set.of(RamGeneration.DDR), 12, 4,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.PCI)))
                    .named("Pakard zx1 Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_SX1000_CELL =
            board("pakard_board_sx1000_cell", MotherboardSpec.grouped(HouseBoards.PAKARD_HYPERDOME,
                    HardwareEra.LEGACY,
                    CpuSocketId.PAC611, 4, Set.of(RamGeneration.DDR), 32, 0,
                    ExpansionSlotGroup.legacy(4, PcieGeneration.PCI)))
                    .named("Pakard sx1000 Cell Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_ZX2 =
            board("pakard_board_zx2", MotherboardSpec.grouped(HouseBoards.PAKARD_ZX2, HardwareEra.TRANSITION,
                    CpuSocketId.PAC611, 2, Set.of(RamGeneration.DDR2), 8, 4,
                    ExpansionSlotGroup.of(2, PcieGeneration.PCIE_1_0, SlotWidth.X8),
                    ExpansionSlotGroup.legacy(2, PcieGeneration.PCI)))
                    .named("Pakard zx2 Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_SX2000_CELL =
            board("pakard_board_sx2000_cell", MotherboardSpec.grouped(HouseBoards.PAKARD_HYPERDOME,
                    HardwareEra.TRANSITION,
                    CpuSocketId.PAC611, 4, Set.of(RamGeneration.DDR2), 32, 0,
                    ExpansionSlotGroup.of(4, PcieGeneration.PCIE_1_0, SlotWidth.X8),
                    ExpansionSlotGroup.legacy(2, PcieGeneration.PCI)))
                    .named("Pakard sx2000 Cell Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_BOXBORO =
            board("pakard_board_boxboro", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.TRANSITION,
                    CpuSocketId.LGA_1248, 2, Set.of(RamGeneration.DDR3), 24, 8,
                    ExpansionSlotGroup.of(6, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard Boxboro Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_HYPERDOME_2_CELL =
            board("pakard_board_hyperdome_2_cell", MotherboardSpec.grouped(HouseBoards.PAKARD_HYPERDOME_2,
                    HardwareEra.TRANSITION,
                    CpuSocketId.LGA_1248, 4, Set.of(RamGeneration.DDR3), 32, 0,
                    ExpansionSlotGroup.of(4, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard Hyperdome 2 Cell Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_I4 =
            board("pakard_board_i4", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.STANDARD,
                    CpuSocketId.LGA_1248, 2, Set.of(RamGeneration.DDR3), 24, 8,
                    ExpansionSlotGroup.of(6, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard i4 Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_HYPERDOME_2_I4_CELL =
            board("pakard_board_hyperdome_2_i4_cell", MotherboardSpec.grouped(HouseBoards.PAKARD_HYPERDOME_2,
                    HardwareEra.STANDARD,
                    CpuSocketId.LGA_1248, 4, Set.of(RamGeneration.DDR3), 32, 0,
                    ExpansionSlotGroup.of(4, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard Hyperdome 2 i4 Cell Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_I6 =
            board("pakard_board_i6", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.ADVANCED,
                    CpuSocketId.LGA_1248, 2, Set.of(RamGeneration.DDR3), 24, 8,
                    ExpansionSlotGroup.of(6, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard i6 Board").register();
    public static final DeferredItem<Item> PAKARD_BOARD_HYPERDOME_2_I6_CELL =
            board("pakard_board_hyperdome_2_i6_cell", MotherboardSpec.grouped(HouseBoards.PAKARD_HYPERDOME_2,
                    HardwareEra.ADVANCED,
                    CpuSocketId.LGA_1248, 4, Set.of(RamGeneration.DDR3), 32, 0,
                    ExpansionSlotGroup.of(4, PcieGeneration.PCIE_2_0, SlotWidth.X8)))
                    .named("Pakard Hyperdome 2 i6 Cell Board").register();

    static {
        // Until their own models are drawn, a house's board inside a case looks as a board of its form and era does.
        // The boards of Sun's workstations, Pakard's zx6000 and the houses' Mainframes have their own, each drawn for
        // its machine's inside.
        OwnHardware.drawnAs("sun_board_gigaplane", "motherboard_at_vintage");
        OwnHardware.drawnAs("pakard_board_i2000", "motherboard_eatx_legacy_604");
    }

    private HouseParts() {
    }

    /** Loads the processors and boards, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
