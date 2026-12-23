/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.scan;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;

/**
 * The flatbed scanners, one for each era, each the scanner of its day (computers/docs/design/peripherals.md): how long
 * each takes over a page, 8, 4, 2, 1 and half a second from the Vintage on. The seconds are estimates, to settle in
 * play.
 *
 * <p>One another mod brings is made as its block is; this mod's own are the constants here. Pure (no Minecraft
 * imports) so the pace is unit-testable.
 *
 * @param serializedName the name it is known by
 * @param era            its era
 * @param pageTicks      how many ticks it takes over a page
 */
public record ScannerModel(String serializedName, Era era, int pageTicks) implements IStableName {

    public static final ScannerModel PAKARD_SCANJOT = new ScannerModel("pakard_scanjot", HardwareEra.VINTAGE, 160);
    public static final ScannerModel EPSILON_PERFECTA_1240U = new ScannerModel("epsilon_perfecta_1240u",
            HardwareEra.LEGACY, 80);
    public static final ScannerModel PAKARD_SCANJOT_G4050 = new ScannerModel("pakard_scanjot_g4050",
            HardwareEra.TRANSITION, 40);
    public static final ScannerModel EPSILON_PERFECTA_V600 = new ScannerModel("epsilon_perfecta_v600",
            HardwareEra.STANDARD, 20);
    public static final ScannerModel EPSILON_PERFECTA_V39 = new ScannerModel("epsilon_perfecta_v39",
            HardwareEra.ADVANCED, 10);
    public static final ScannerModel EPSILON_PERFECTA_V39_II = new ScannerModel("epsilon_perfecta_v39_ii",
            HardwareEra.EXA, 5);
    /** This mod's own, the oldest first. */
    public static final List<ScannerModel> OWN = List.of(PAKARD_SCANJOT, EPSILON_PERFECTA_1240U, PAKARD_SCANJOT_G4050,
            EPSILON_PERFECTA_V600, EPSILON_PERFECTA_V39, EPSILON_PERFECTA_V39_II);
    /** Ticks in a second, for a page's pace in words. */
    private static final int TICKS_A_SECOND = 20;

    /** How many seconds a page takes, as its window says it. */
    public double pageSeconds() {
        return (double) pageTicks / TICKS_A_SECOND;
    }

    /** The scanner of {@code era}; an era after the Exa has the Exa's. */
    public static ScannerModel of(final Era era) {
        ScannerModel found = PAKARD_SCANJOT;
        for (final ScannerModel model : OWN) {
            if (model.era.isAtMost(era)) {
                found = model;
            }
        }
        return found;
    }
}
