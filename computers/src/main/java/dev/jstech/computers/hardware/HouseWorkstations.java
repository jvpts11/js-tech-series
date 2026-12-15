/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Sun's and Pakard's workstations (computers/docs/design/computers.md), each drawn from the real machine it parodies:
 * the SPARKstations 1, 5 and 20 and the Ultra 1, Sun's pizza boxes of the Vintage; the Ultra 60, the Vintage's tower;
 * the Blade 1000, the Legacy's; and Pakard's zx6000, its Itanic tower of the Legacy.
 *
 * <p>A pizza box's power switch is at its back, low on the right as the back is seen; a tower's button is on its front
 * where its model draws it. The bays are where each front draws its drives: the Ultra 1's CD tray in its bezel, the
 * SPARKstation 5's and 20's beside their floppy, the Ultra 60's two behind its door, the Blade 1000's in its silver
 * strip, the zx6000's under its silver band. How much heat each case carries away is a first estimate, to tune in
 * play.
 */
public final class HouseWorkstations {

    /* A pizza box's switch at its back, low on the right as the back is seen. */
    private static final FrontArea SWITCH_BEHIND = new FrontArea(50, 57, 56, 61);

    public static final HouseWorkstation SPARKSTATION_1 = new HouseWorkstation("sun_sparkstation_1",
            HardwareEra.VINTAGE, HouseBoards.SUN_SPARKSTATION_1, true, "SPARKSTATION", SWITCH_BEHIND, List.of(),
            1, 1, true, 8, 3, 2, 1, 40);
    public static final HouseWorkstation SPARKSTATION_5 = new HouseWorkstation("sun_sparkstation_5",
            HardwareEra.VINTAGE, HouseBoards.SUN_SPARKSTATION_5, true, "SPARKSTATION", SWITCH_BEHIND,
            List.of(new FrontArea(42, 57, 52, 61)), 1, 1, true, 8, 3, 2, 1, 50);
    public static final HouseWorkstation SPARKSTATION_20 = new HouseWorkstation("sun_sparkstation_20",
            HardwareEra.VINTAGE, HouseBoards.SUN_SPARKSTATION_20, true, "SPARKSTATION", SWITCH_BEHIND,
            List.of(new FrontArea(42, 49, 58, 53)), 4, 2, false, 8, 4, 2, 1, 70);
    public static final HouseWorkstation ULTRA_1 = new HouseWorkstation("sun_ultra_1", HardwareEra.VINTAGE,
            HouseBoards.SUN_ULTRA_1, true, "ULTRA", SWITCH_BEHIND, List.of(new FrontArea(36, 43, 58, 49)),
            2, 1, false, 8, 4, 2, 1, 90);
    public static final HouseWorkstation ULTRA_60 = new HouseWorkstation("sun_ultra_60", HardwareEra.VINTAGE,
            HouseBoards.SUN_ULTRA_60, false, "ULTRA", new FrontArea(28, 52, 36, 56),
            List.of(new FrontArea(8, 8, 56, 15), new FrontArea(8, 15, 56, 22)), 2, 1, false, 16, 4, 2, 2, 160);
    public static final HouseWorkstation BLADE_1000 = new HouseWorkstation("sun_blade_1000", HardwareEra.LEGACY,
            HouseBoards.SUN_BLADE_1000, false, "BLADE", new FrontArea(8, 8, 16, 12),
            List.of(new FrontArea(8, 13, 22, 17)), 2, 1, false, 8, 4, 2, 2, 200);
    public static final HouseWorkstation ZX6000 = new HouseWorkstation("pakard_zx6000", HardwareEra.LEGACY,
            HouseBoards.PAKARD_ZX1, false, "ZX", new FrontArea(50, 10, 56, 16),
            List.of(new FrontArea(8, 24, 44, 28)), 2, 1, false, 12, 4, 4, 2, 220);
    /** Every one of them, in the order of their years. */
    public static final List<HouseWorkstation> ALL = List.of(SPARKSTATION_1, SPARKSTATION_5, SPARKSTATION_20, ULTRA_1,
            ULTRA_60, BLADE_1000, ZX6000);

    private HouseWorkstations() {
    }

    /** The workstation drawn as {@code model}, or null when none is. */
    @Nullable
    public static HouseWorkstation byModel(final String model) {
        return ALL.stream().filter(machine -> machine.model().equals(model)).findFirst().orElse(null);
    }
}
