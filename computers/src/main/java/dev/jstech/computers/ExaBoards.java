/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.board;

import dev.jstech.computers.hardware.ChipsetSlots;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Exa's motherboards (computers/docs/design/new-parts.md): the desks' boards on PCI Express 5.0 to 8.0, made
 * for two linked cards; the workstations' with seven slots; the servers' and the Mainframes' with x16 slots for
 * their accelerators and x8 ones for their network and storage cards.
 */
public final class ExaBoards {

    // The desks' boards: two linked cards at x8 each, a third x16 slot wired x4 from the chipset.
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_1954 =
            board("motherboard_atx_exa_1954", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.LGA_1954, 1, Set.of(RamGeneration.DDR5), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_5_0, PcieGeneration.PCIE_4_0)))
                    .named("MF ATX Exa Motherboard (LGA 1954)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_AM5 =
            board("motherboard_atx_exa_am5", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.AM5, 1, Set.of(RamGeneration.DDR5), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_5_0, PcieGeneration.PCIE_4_0)))
                    .named("MF ATX Exa Motherboard (AM5)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_AM6 =
            board("motherboard_atx_exa_am6", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.AM6, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)))
                    .named("MF ATX Exa Motherboard (AM6)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_2178 =
            board("motherboard_atx_exa_2178", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.LGA_2178, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)))
                    .named("MF ATX Exa Motherboard (LGA 2178)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_2400 =
            board("motherboard_atx_exa_2400", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.LGA_2400, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_7_0, PcieGeneration.PCIE_6_0)))
                    .named("MF ATX Exa Motherboard (LGA 2400)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_AM7 =
            board("motherboard_atx_exa_am7", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.AM7, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_7_0, PcieGeneration.PCIE_6_0)))
                    .named("MF ATX Exa Motherboard (AM7)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_2650 =
            board("motherboard_atx_exa_2650", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.LGA_2650, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_7_0, PcieGeneration.PCIE_6_0)))
                    .named("MF ATX Exa Motherboard (LGA 2650)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_2900 =
            board("motherboard_atx_exa_2900", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.LGA_2900, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_8_0, PcieGeneration.PCIE_7_0)))
                    .named("MF ATX Exa Motherboard (LGA 2900)").register();
    public static final DeferredItem<Item> MOTHERBOARD_ATX_EXA_AM8 =
            board("motherboard_atx_exa_am8", MotherboardSpec.grouped(FormFactor.ATX, HardwareEra.EXA,
                    CpuSocketId.AM8, 1, Set.of(RamGeneration.DDR6), 4, 4,
                    ChipsetSlots.linked(PcieGeneration.PCIE_8_0, PcieGeneration.PCIE_7_0)))
                    .named("MF ATX Exa Motherboard (AM8)").register();

    // The workstations' boards, one or two processors.
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_STR5 =
            board("motherboard_eatx_exa_str5", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.STR5, 1, Set.of(RamGeneration.DDR5), 8, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_5_0, PcieGeneration.PCIE_4_0)))
                    .named("MF EATX Exa WS Motherboard (sTR5)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_9324 =
            board("motherboard_eatx_exa_9324", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.LGA_9324, 1, Set.of(RamGeneration.DDR5), 8, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)))
                    .named("MF EATX Exa WS Motherboard (LGA 9324)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_STR6 =
            board("motherboard_eatx_exa_str6", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.STR6, 1, Set.of(RamGeneration.DDR6), 8, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_7_0, PcieGeneration.PCIE_6_0)))
                    .named("MF EATX Exa WS Motherboard (sTR6)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_STR7 =
            board("motherboard_eatx_exa_str7", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.STR7, 1, Set.of(RamGeneration.DDR6), 8, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_8_0, PcieGeneration.PCIE_7_0)))
                    .named("MF EATX Exa WS Motherboard (sTR7)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_10500 =
            board("motherboard_eatx_exa_10500", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.LGA_10500, 1, Set.of(RamGeneration.DDR6), 8, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_8_0, PcieGeneration.PCIE_7_0)))
                    .named("MF EATX Exa WS Motherboard (LGA 10500)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_DUAL_SP7 =
            board("motherboard_eatx_exa_dual_sp7", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.SP7, 2, Set.of(RamGeneration.DDR5), 16, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)))
                    .named("MF EATX Exa WS Motherboard (2x SP7)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EATX_EXA_DUAL_9324 =
            board("motherboard_eatx_exa_dual_9324", MotherboardSpec.grouped(FormFactor.EATX, HardwareEra.EXA,
                    CpuSocketId.LGA_9324, 2, Set.of(RamGeneration.DDR5), 16, 6,
                    ChipsetSlots.workstation(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)))
                    .named("MF EATX Exa WS Motherboard (2x LGA 9324)").register();

    // The servers' boards, two processors.
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_SP7 =
            board("motherboard_eeb_exa_dual_sp7", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.SP7, 2, Set.of(RamGeneration.DDR5), 32, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_6_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x SP7)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_9324 =
            board("motherboard_eeb_exa_dual_9324", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.LGA_9324, 2, Set.of(RamGeneration.DDR5), 32, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_6_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x LGA 9324)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_7529 =
            board("motherboard_eeb_exa_dual_7529", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.LGA_7529, 2, Set.of(RamGeneration.DDR5), 24, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_5_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x LGA 7529)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_SP8 =
            board("motherboard_eeb_exa_dual_sp8", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.SP8, 2, Set.of(RamGeneration.DDR6), 32, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_7_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x SP8)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_10200 =
            board("motherboard_eeb_exa_dual_10200", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.LGA_10200, 2, Set.of(RamGeneration.DDR6), 32, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_7_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x LGA 10200)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_SP9 =
            board("motherboard_eeb_exa_dual_sp9", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.SP9, 2, Set.of(RamGeneration.DDR6), 48, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_8_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x SP9)").register();
    public static final DeferredItem<Item> MOTHERBOARD_EEB_EXA_DUAL_11000 =
            board("motherboard_eeb_exa_dual_11000", MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA,
                    CpuSocketId.LGA_11000, 2, Set.of(RamGeneration.DDR6), 48, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_8_0, 4, 2)))
                    .named("MF EEB-A Exa Server Board (2x LGA 11000)").register();

    // The Mainframes' boards, four processors.
    public static final DeferredItem<Item> MOTHERBOARD_MTX_EXA_QUAD_SP7 =
            board("motherboard_mtx_exa_quad_sp7", MotherboardSpec.grouped(FormFactor.MTX, HardwareEra.EXA,
                    CpuSocketId.SP7, 4, Set.of(RamGeneration.DDR5), 64, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_6_0, 6, 2)))
                    .named("MF MTX-A Exa Motherboard (4x SP7)").register();
    public static final DeferredItem<Item> MOTHERBOARD_MTX_EXA_QUAD_9324 =
            board("motherboard_mtx_exa_quad_9324", MotherboardSpec.grouped(FormFactor.MTX, HardwareEra.EXA,
                    CpuSocketId.LGA_9324, 4, Set.of(RamGeneration.DDR5), 64, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_6_0, 6, 2)))
                    .named("MF MTX-A Exa Motherboard (4x LGA 9324)").register();
    public static final DeferredItem<Item> MOTHERBOARD_MTX_EXA_QUAD_SP8 =
            board("motherboard_mtx_exa_quad_sp8", MotherboardSpec.grouped(FormFactor.MTX, HardwareEra.EXA,
                    CpuSocketId.SP8, 4, Set.of(RamGeneration.DDR6), 96, 8,
                    ChipsetSlots.serverWithX8(PcieGeneration.PCIE_7_0, 6, 2)))
                    .named("MF MTX-A Exa Motherboard (4x SP8)").register();

    private ExaBoards() {
    }

    /** Loads the motherboards, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
