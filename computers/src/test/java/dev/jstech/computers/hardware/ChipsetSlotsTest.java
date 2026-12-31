/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ChipsetSlotsTest {

    @Test
    void server_leavesOutAGroupOfNoSlots() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.server(PcieGeneration.PCIE_3_0, 4, 2, 0);

        assertEquals(2, groups.length);
        assertEquals(4, groups[0].count());
        assertEquals(SlotWidth.X8, groups[1].wired());
    }

    @Test
    void pciAndIsa_leavesOutABusWithNoSlots() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.pciAndIsa(4, 0);

        assertEquals(1, groups.length);
        assertEquals(PcieGeneration.PCI, groups[0].bus());
    }

    @Test
    void desktop_givesTheTwoVideoSlotsOnePairOfLanes() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.desktop(PcieGeneration.PCIE_2_0, true, 1, 1);

        assertEquals(4, groups.length);
        assertEquals(groups[0].pair(), groups[2].pair());
        assertTrue(groups[0].pair() > 0);
        assertEquals(SlotWidth.X16, groups[2].width());
        assertEquals(SlotWidth.X8, groups[2].wired());
        assertEquals(PcieGeneration.PCI, groups[3].bus());
    }

    @Test
    void desktop_putsAnX1SlotBetweenTheTwoVideoSlots() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.desktop(PcieGeneration.PCIE_3_0, true, 2, 0);

        assertEquals(SlotWidth.X16, groups[0].width());
        assertEquals(SlotWidth.X1, groups[1].width());
        assertEquals(SlotWidth.X16, groups[2].width());
        assertEquals(SlotWidth.X1, groups[3].width());
    }

    @Test
    void modern_wiresTheSecondX16WithFourLanesFromTheChipset() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.modern(PcieGeneration.PCIE_5_0, PcieGeneration.PCIE_4_0, 2);

        assertEquals(SlotWidth.X1, groups[1].width());
        assertEquals(SlotWidth.X4, groups[2].wired());
        assertEquals(PcieGeneration.PCIE_4_0, groups[2].bus());
        assertEquals(SlotWidth.X1, groups[3].width());
    }

    @Test
    void linked_sharesTheFirstTwoX16SlotsAcrossAnX1() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.linked(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0);

        assertEquals(4, groups.length);
        assertEquals(groups[0].pair(), groups[2].pair());
        assertTrue(groups[0].pair() > 0);
        assertEquals(SlotWidth.X1, groups[1].width());
        assertEquals(PcieGeneration.PCIE_5_0, groups[1].bus());
        assertEquals(SlotWidth.X8, groups[2].wired());
        assertEquals(PcieGeneration.PCIE_6_0, groups[2].bus());
    }

    @Test
    void linked_wiresTheThirdX16WithFourLanesFromTheChipset() {
        final ExpansionSlotGroup third = ChipsetSlots.linked(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0)[3];

        assertEquals(SlotWidth.X16, third.width());
        assertEquals(SlotWidth.X4, third.wired());
        assertEquals(PcieGeneration.PCIE_5_0, third.bus());
        assertEquals(0, third.pair());
    }

    @Test
    void workstation_hasSevenSlotsWithTheX4OnTheChipset() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.workstation(PcieGeneration.PCIE_6_0, PcieGeneration.PCIE_5_0);

        int slots = 0;
        for (final ExpansionSlotGroup group : groups) {
            slots += group.count();
        }
        assertEquals(7, slots);
        assertEquals(3, groups[0].count());
        assertEquals(SlotWidth.X8, groups[1].wired());
        assertEquals(SlotWidth.X8, groups[2].width());
        assertEquals(SlotWidth.X4, groups[3].width());
        assertEquals(PcieGeneration.PCIE_5_0, groups[3].bus());
    }

    @Test
    void serverWithX8_putsTheEightLaneSlotsAfterTheFullOnes() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.serverWithX8(PcieGeneration.PCIE_7_0, 6, 2);

        assertEquals(2, groups.length);
        assertEquals(6, groups[0].count());
        assertEquals(SlotWidth.X16, groups[0].width());
        assertEquals(SlotWidth.X8, groups[1].width());
        assertEquals(SlotWidth.X8, groups[1].wired());
    }

    @Test
    void mining_takesEveryCardOnARiser() {
        final ExpansionSlotGroup[] groups = ChipsetSlots.mining(PcieGeneration.PCIE_3_0, 6);

        assertEquals(1, groups.length);
        assertEquals(6, groups[0].count());
        assertEquals(SlotWidth.X1, groups[0].width());
        assertTrue(groups[0].riser());
    }
}
