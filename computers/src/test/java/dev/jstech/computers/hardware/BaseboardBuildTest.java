/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/* An AI Server's eight cards sit on its GPU baseboard: the slots of the server's own board are none of their matter. */
class BaseboardBuildTest {

    private static final int CARDS = 8;
    private static final int CARD_MB = 8_388_608;

    @Test
    void onBaseboard_runsEightFullCardsOnABoardWithFourFullSlots() {
        final ComputerBuild inSlots = exaServer(PcieGeneration.PCIE_8_0);
        assertFalse(inSlots.validate().valid(), "two of them would sit in slots too narrow for them");

        final ComputerBuild onBaseboard = inSlots.onBaseboard();

        assertTrue(onBaseboard.validate().valid(), () -> "all eight run: " + onBaseboard.validate().problems());
        assertEquals(CARDS * CARD_MB, onBaseboard.effectiveVramMb(), "and their memory is pooled whole");
    }

    @Test
    void onBaseboard_stillRunsAtTheBusOfTheBoard() {
        assertEquals(CARDS * CARD_MB / 2, exaServer(PcieGeneration.PCIE_7_0).onBaseboard().effectiveVramMb(),
                "a board of the generation before holds newer cards to half");
    }

    private static ComputerBuild exaServer(final PcieGeneration bus) {
        final MotherboardSpec board = MotherboardSpec.grouped(FormFactor.EEB, HardwareEra.EXA, CpuSocketId.SP9, 2,
                Set.of(RamGeneration.DDR6), 48, 8, ChipsetSlots.serverWithX8(bus, 4, 2));
        final CpuSpec cpu = new CpuSpec(HardwareEra.EXA, CpuSocketId.SP9, 64, 3_500, 500, false);
        final RamSpec memory = new RamSpec(HardwareEra.EXA, RamGeneration.DDR6, 16_384L, 14);
        final GpuSpec card = new GpuSpec(HardwareEra.EXA, PcieGeneration.PCIE_8_0, 341_760, CARD_MB, 6_000);
        return new ComputerBuild(board, List.of(cpu), Collections.nCopies(CARDS, card), List.of(memory),
                new PsuSpec(12_000, 94, true));
    }
}
