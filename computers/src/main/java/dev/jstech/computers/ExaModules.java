/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.psu;
import static dev.jstech.computers.PartItems.qpu;
import static dev.jstech.computers.PartItems.ram;

import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The Exa's memory modules, power supplies and quantum processor modules (computers/docs/design/new-parts.md): DDR5
 * on its first boards, the non-binary 48 and 96 GB modules, the RDIMMs to 512 GB and the MRDIMMs, then DDR6, and the
 * DDR6-PIM modules, which compute; the PowerTitan supplies of the desks and the power-shelf modules of the server
 * racks; the modules of qubit chips the quantum computer's chandelier holds (computers/docs/design/quantum.md).
 */
public final class ExaModules {
    // The memory: DDR5 on the first boards, the non-binary modules and the big RDIMMs and MRDIMMs, then DDR6.
    public static final DeferredItem<Item> RAM_DDR5_49152 = ram("ram_ddr5_49152",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 12288L, 14))
            .named("Stratix Layer DDR5-49152").register();
    public static final DeferredItem<Item> RAM_DDR5_98304 = ram("ram_ddr5_98304",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 24576L, 16))
            .named("Stratix Layer DDR5-98304").register();
    public static final DeferredItem<Item> RAM_DDR5_262144_RDIMM = ram("ram_ddr5_262144_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 65536L, 24))
            .named("Stratix Layer DDR5-262144 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR5_MR12800_MRDIMM = ram("ram_ddr5_mr12800_mrdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 32768L, 28))
            .named("Stratix Layer DDR5-MR12800 MRDIMM").register();
    public static final DeferredItem<Item> RAM_DDR5_524288_RDIMM = ram("ram_ddr5_524288_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 131072L, 30))
            .named("Stratix Layer DDR5-524288 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR6_65536 = ram("ram_ddr6_65536",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 16384L, 14))
            .named("Stratix Layer DDR6-65536").register();
    public static final DeferredItem<Item> RAM_DDR6_131072 = ram("ram_ddr6_131072",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 32768L, 18))
            .named("Stratix Layer DDR6-131072").register();
    public static final DeferredItem<Item> RAM_DDR6_262144_RDIMM = ram("ram_ddr6_262144_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 65536L, 26))
            .named("Stratix Layer DDR6-262144 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR6_524288_RDIMM = ram("ram_ddr6_524288_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 131072L, 32))
            .named("Stratix Layer DDR6-524288 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR6_1048576_RDIMM = ram("ram_ddr6_1048576_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 262144L, 40))
            .named("Stratix Layer DDR6-1048576 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR6_2097152_RDIMM = ram("ram_ddr6_2097152_rdimm",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 524288L, 48))
            .named("Stratix Layer DDR6-2097152 RDIMM").register();
    public static final DeferredItem<Item> RAM_DDR6_PIM_131072 = ram("ram_ddr6_pim_131072",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 32768L, 30))
            .named("Stratix Layer DDR6-PIM 131072").register();
    public static final DeferredItem<Item> RAM_DDR6_PIM_524288 = ram("ram_ddr6_pim_524288",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 131072L, 44))
            .named("Stratix Layer DDR6-PIM 524288").register();
    // The CXL memory expanders, drives of memory for a CXL Memory Pool's trays.
    public static final DeferredItem<Item> RAM_CXL_DDR5_262144_E3S = ram("ram_cxl_ddr5_262144_e3s",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR5, 65536L, 25, RamForm.E3_S))
            .named("Stratix Layer CXL DDR5-262144 (E3.S)").register();
    public static final DeferredItem<Item> RAM_CXL_DDR6_1048576_E3S = ram("ram_cxl_ddr6_1048576_e3s",
            new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 262144L, 38, RamForm.E3_S))
            .named("Stratix Layer CXL DDR6-1048576 (E3.S)").register();
    /** The modules that compute: a query's in-memory steps run in them (computers/docs/design/databases.md). */
    public static final List<DeferredItem<Item>> PIM_MODULES = List.of(RAM_DDR6_PIM_131072, RAM_DDR6_PIM_524288);

    // The supplies: the desks' PowerTitan and the server racks' power-shelf modules, two units each.
    public static final DeferredItem<Item> PSU_1600T = psu("psu_1600t", HardwareEra.EXA,
            new PsuSpec(1600, 94, false, 150, 1))
            .named("MF PowerTitan 1600T").register();
    public static final DeferredItem<Item> PSU_2200T = psu("psu_2200t", HardwareEra.EXA,
            new PsuSpec(2200, 94, false, 150, 1))
            .named("MF PowerTitan 2200T").register();
    public static final DeferredItem<Item> PSU_5500T = psu("psu_5500t", HardwareEra.EXA,
            new PsuSpec(5500, 96, false, 300, 2))
            .named("MF ServerPSU 5500T (Redundant)").register();
    public static final DeferredItem<Item> PSU_12000T = psu("psu_12000t", HardwareEra.EXA,
            new PsuSpec(12000, 96, false, 300, 2))
            .named("MF ServerPSU 12000T (Redundant)").register();
    public static final DeferredItem<Item> PSU_33000T = psu("psu_33000t", HardwareEra.EXA,
            new PsuSpec(33000, 97, false, 300, 2))
            .named("MF ServerPSU 33000T (Redundant)").register();

    // The quantum processor modules, after IMB's roadmap: the quantum computer is the Exa's, so all are.
    public static final DeferredItem<Item> QPU_KOOKABURRA = qpu("qpu_kookaburra",
            new QpuSpec(HardwareEra.EXA, 24, 1000000L, 25000))
            .named("IMB Kookaburra").register();
    public static final DeferredItem<Item> QPU_COCKATOO = qpu("qpu_cockatoo",
            new QpuSpec(HardwareEra.EXA, 48, 5000000L, 30000))
            .named("IMB Cockatoo").register();
    public static final DeferredItem<Item> QPU_STARLING = qpu("qpu_starling",
            new QpuSpec(HardwareEra.EXA, 200, 100000000L, 60000))
            .named("IMB Starling").register();
    public static final DeferredItem<Item> QPU_KESTREL = qpu("qpu_kestrel",
            new QpuSpec(HardwareEra.EXA, 630, 316000000L, 90000))
            .named("IMB Kestrel").register();
    public static final DeferredItem<Item> QPU_BLUE_JAY = qpu("qpu_blue_jay",
            new QpuSpec(HardwareEra.EXA, 2000, 1000000000L, 150000))
            .named("IMB Blue Jay").register();
    public static final DeferredItem<Item> QPU_PEREGRINE = qpu("qpu_peregrine",
            new QpuSpec(HardwareEra.EXA, 4000, 3000000000L, 220000))
            .named("IMB Peregrine").register();
    public static final DeferredItem<Item> QPU_ALBATROSS = qpu("qpu_albatross",
            new QpuSpec(HardwareEra.EXA, 8000, 10000000000L, 320000))
            .named("IMB Albatross").register();

    private ExaModules() {
    }

    /** Loads the modules and supplies, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
