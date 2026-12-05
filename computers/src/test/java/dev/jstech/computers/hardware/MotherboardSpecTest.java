/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MotherboardSpecTest {

    @Test
    void hasOnBoardAudio_fromTheTransitionOn() {
        assertTrue(board(HardwareEra.TRANSITION).hasOnBoardAudio());
        assertTrue(board(HardwareEra.STANDARD).hasOnBoardAudio());
        assertTrue(board(HardwareEra.ADVANCED).hasOnBoardAudio());
    }

    @Test
    void hasOnBoardAudio_notBeforeTheTransition() {
        assertFalse(board(HardwareEra.VINTAGE).hasOnBoardAudio());
        assertFalse(board(HardwareEra.LEGACY).hasOnBoardAudio());
    }

    @Test
    void hasBuiltInWifi_onAnAllInOnesBoardFromTheLegacyOn() {
        final FormFactor allInOne = new FormFactor("jsc:test_all_in_one", "Test", true, true);
        assertTrue(board(allInOne, HardwareEra.LEGACY).hasBuiltInWifi());
        assertTrue(board(allInOne, HardwareEra.ADVANCED).hasBuiltInWifi());
        assertFalse(board(allInOne, HardwareEra.VINTAGE).hasBuiltInWifi());
    }

    @Test
    void hasBuiltInWifi_notOnABoardThatTakesACard() {
        assertFalse(board(HardwareEra.STANDARD).hasBuiltInWifi());
        assertFalse(board(new FormFactor("jsc:test_server", "Test", true), HardwareEra.STANDARD).hasBuiltInWifi());
    }

    @Test
    void constructor_refusesNoMemoryGeneration() {
        assertThrows(IllegalArgumentException.class, () -> new MotherboardSpec(FormFactor.ATX,
                HardwareEra.TRANSITION, CpuSocketId.LGA_775, 1, Set.of(), 4, PcieGeneration.PCIE_1_0, 2, 4));
    }

    private static MotherboardSpec board(final Era era) {
        return board(FormFactor.ATX, era);
    }

    private static MotherboardSpec board(final FormFactor formFactor, final Era era) {
        return new MotherboardSpec(formFactor, era, CpuSocketId.LGA_775, 1, Set.of(RamGeneration.DDR2), 4,
                PcieGeneration.PCIE_1_0, 2, 4);
    }
}
