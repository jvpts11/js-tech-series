/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/* Cards that link over the bus by themselves, with no bridge anybody put across them, keep a queue each. */
class BridgelessLinkQueuesTest {

    @Test
    void parallelQueues_cardsLinkedWithNoBridge_takeOneEach() {
        final ComputerBuild build = withCards(6);
        final LinkedGraphics linked = build.linkedGraphics();

        assertNotNull(linked, "the cards link by themselves");
        assertEquals(4, linked.cards().size(), "four of them, as many as the link reaches");
        assertEquals(3, build.graphics().size(), "one group and two cards on their own");
        assertEquals(7, build.parallelQueues(), "the processor's queue and one for each of the six cards");
    }

    @Test
    void queueSpeeds_cardsLinkedWithNoBridge_runEachAtItsOwn() {
        final ComputerBuild build = withCards(2);
        final long[] speeds = QueueSpeeds.of(build);

        assertEquals(3, speeds.length);
        final long alone = Math.max(1L, Math.min(build.totalCapacity(), build.gpus().getFirst().power()));
        assertEquals(alone, speeds[1]);
        assertEquals(alone, speeds[2]);
    }

    private static ComputerBuild withCards(final int cards) {
        final GpuSpec card = new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2304, 8192, 150)
                .on(Microarchitectures.GCN, "Polaris 10", 1120).linking(GpuLink.CROSSWIRE_XDMA);
        final MotherboardSpec board = new MotherboardSpec(FormFactor.MTX, HardwareEra.STANDARD, CpuSocketId.LGA_2011,
                4, Set.of(RamGeneration.DDR3), 24, PcieGeneration.PCIE_3_0, 10, 4);
        final CpuSpec cpu = new CpuSpec(HardwareEra.STANDARD, CpuSocketId.LGA_2011, 8, 3500, 130, false);
        final RamSpec ram = new RamSpec(HardwareEra.STANDARD, RamGeneration.DDR3, 2048, 15);
        return new ComputerBuild(board, List.of(cpu), Collections.<IExpansionCardSpec>nCopies(cards, card),
                List.of(ram), new PsuSpec(3000, 90));
    }
}
