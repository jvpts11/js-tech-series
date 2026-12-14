/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.PartItems.ram;

import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.registry.OwnHardware;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * The notebooks' memory modules (computers/docs/design/new-parts.md): SO-DIMMs, the short module a notebook's board
 * takes and a desk's does not, of every generation from EDO to DDR5.
 */
public final class SoDimms {
    // The SO-DIMMs, by generation from EDO to DDR5, a size up where a real one was sold.
    public static final DeferredItem<Item> SODIMM_EDO_16 = ram("sodimm_edo_16",
            new RamSpec(HardwareEra.VINTAGE, RamGeneration.EDO, 4L, 2, RamForm.SO_DIMM))
            .named("EDO SO-DIMM 16 MB").register();
    public static final DeferredItem<Item> SODIMM_SDRAM_32 = ram("sodimm_sdram_32",
            new RamSpec(HardwareEra.VINTAGE, RamGeneration.SDRAM, 8L, 3, RamForm.SO_DIMM))
            .named("SDRAM SO-DIMM 32 MB").register();
    public static final DeferredItem<Item> SODIMM_SDRAM_64 = ram("sodimm_sdram_64",
            new RamSpec(HardwareEra.VINTAGE, RamGeneration.SDRAM, 16L, 4, RamForm.SO_DIMM))
            .named("SDRAM SO-DIMM 64 MB").register();
    public static final DeferredItem<Item> SODIMM_SDRAM_128 = ram("sodimm_sdram_128",
            new RamSpec(HardwareEra.LEGACY, RamGeneration.SDRAM, 32L, 5, RamForm.SO_DIMM))
            .named("SDRAM SO-DIMM 128 MB").register();
    public static final DeferredItem<Item> SODIMM_SDRAM_256 = ram("sodimm_sdram_256",
            new RamSpec(HardwareEra.LEGACY, RamGeneration.SDRAM, 64L, 6, RamForm.SO_DIMM))
            .named("SDRAM SO-DIMM 256 MB").register();
    public static final DeferredItem<Item> SODIMM_DDR_256 = ram("sodimm_ddr_256",
            new RamSpec(HardwareEra.LEGACY, RamGeneration.DDR, 64L, 7, RamForm.SO_DIMM))
            .named("DDR SO-DIMM 256 MB").register();
    public static final DeferredItem<Item> SODIMM_DDR_512 = ram("sodimm_ddr_512",
            new RamSpec(HardwareEra.LEGACY, RamGeneration.DDR, 128L, 10, RamForm.SO_DIMM))
            .named("DDR SO-DIMM 512 MB").register();
    public static final DeferredItem<Item> SODIMM_DDR2_512 = ram("sodimm_ddr2_512",
            new RamSpec(HardwareEra.TRANSITION, RamGeneration.DDR2, 128L, 9, RamForm.SO_DIMM))
            .named("DDR2 SO-DIMM 512 MB").register();
    public static final DeferredItem<Item> SODIMM_DDR2_1024 = ram("sodimm_ddr2_1024",
            new RamSpec(HardwareEra.TRANSITION, RamGeneration.DDR2, 256L, 10, RamForm.SO_DIMM))
            .named("DDR2 SO-DIMM 1 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR2_2048 = ram("sodimm_ddr2_2048",
            new RamSpec(HardwareEra.TRANSITION, RamGeneration.DDR2, 512L, 12, RamForm.SO_DIMM))
            .named("DDR2 SO-DIMM 2 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR3_2048 = ram("sodimm_ddr3_2048",
            new RamSpec(HardwareEra.TRANSITION, RamGeneration.DDR3, 512L, 10, RamForm.SO_DIMM))
            .named("DDR3 SO-DIMM 2 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR3_4096 = ram("sodimm_ddr3_4096",
            new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR3, 1024L, 12, RamForm.SO_DIMM))
            .named("DDR3 SO-DIMM 4 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR3L_8192 = ram("sodimm_ddr3l_8192",
            new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR3, 2048L, 10, RamForm.SO_DIMM))
            .named("DDR3L SO-DIMM 8 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR4_8192 = ram("sodimm_ddr4_8192",
            new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR4, 2048L, 12, RamForm.SO_DIMM))
            .named("DDR4 SO-DIMM 8 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR4_16384 = ram("sodimm_ddr4_16384",
            new RamSpec(HardwareEra.ADVANCED, RamGeneration.DDR4, 4096L, 13, RamForm.SO_DIMM))
            .named("DDR4 SO-DIMM 16 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR5_16384 = ram("sodimm_ddr5_16384",
            new RamSpec(HardwareEra.ADVANCED, RamGeneration.DDR5, 4096L, 12, RamForm.SO_DIMM))
            .named("DDR5 SO-DIMM 16 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR5_32768 = ram("sodimm_ddr5_32768",
            new RamSpec(HardwareEra.ADVANCED, RamGeneration.DDR5, 8192L, 14, RamForm.SO_DIMM))
            .named("DDR5 SO-DIMM 32 GB").register();
    public static final DeferredItem<Item> SODIMM_DDR5_49152 = ram("sodimm_ddr5_49152",
            new RamSpec(HardwareEra.ADVANCED, RamGeneration.DDR5, 12288L, 14, RamForm.SO_DIMM))
            .named("DDR5 SO-DIMM 48 GB").register();

    static {
        // Until their own models are drawn, a SO-DIMM looks as the desk module of its generation and size does.
        OwnHardware.drawnAs("sodimm_edo_16", "ram_edo_16");
        OwnHardware.drawnAs("sodimm_sdram_32", "ram_sdram_32");
        OwnHardware.drawnAs("sodimm_sdram_64", "ram_sdram_64");
        OwnHardware.drawnAs("sodimm_sdram_128", "ram_sdram_128");
        OwnHardware.drawnAs("sodimm_sdram_256", "ram_sdram_256");
        OwnHardware.drawnAs("sodimm_ddr_256", "ram_ddr_256");
        OwnHardware.drawnAs("sodimm_ddr_512", "ram_ddr_512");
        OwnHardware.drawnAs("sodimm_ddr2_512", "ram_ddr2_512");
        OwnHardware.drawnAs("sodimm_ddr2_1024", "ram_ddr2_1024");
        OwnHardware.drawnAs("sodimm_ddr2_2048", "ram_ddr2_2048");
        OwnHardware.drawnAs("sodimm_ddr3_2048", "ram_ddr3_2048");
        OwnHardware.drawnAs("sodimm_ddr3_4096", "ram_ddr3_4096");
        OwnHardware.drawnAs("sodimm_ddr3l_8192", "ram_ddr3l_4096");
        OwnHardware.drawnAs("sodimm_ddr4_8192", "ram_ddr4_8192");
        OwnHardware.drawnAs("sodimm_ddr4_16384", "ram_ddr4_16384");
        OwnHardware.drawnAs("sodimm_ddr5_16384", "ram_ddr5_16384");
        OwnHardware.drawnAs("sodimm_ddr5_32768", "ram_ddr5_32768");
        OwnHardware.drawnAs("sodimm_ddr5_49152", "ram_ddr5_49152");
    }

    private SoDimms() {
    }

    /** Loads the modules, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }
}
