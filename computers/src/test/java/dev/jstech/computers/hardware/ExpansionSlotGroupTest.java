/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

class ExpansionSlotGroupTest {

    @Test
    void takes_refusesACardWiderThanTheSlot() {
        assertFalse(ExpansionSlotGroup.of(1, PcieGeneration.PCIE_3_0, SlotWidth.X1).takes(gpu()));
    }

    @Test
    void takes_holdsAWideCardOnARiser() {
        assertTrue(ExpansionSlotGroup.of(1, PcieGeneration.PCIE_3_0, SlotWidth.X1).withRisers().takes(gpu()));
    }

    @Test
    void takes_holdsACardInASlotWiredShortOfIt() {
        assertTrue(ExpansionSlotGroup.of(1, PcieGeneration.PCIE_3_0, SlotWidth.X16).wiredAs(SlotWidth.X4)
                .takes(gpu()));
    }

    @Test
    void takes_refusesACardOfAnotherBus() {
        assertFalse(ExpansionSlotGroup.legacy(1, PcieGeneration.PCI).takes(gpu()));
    }

    @Test
    void new_refusesASlotWiredWiderThanItIs() {
        assertThrows(IllegalArgumentException.class,
                () -> ExpansionSlotGroup.of(1, PcieGeneration.PCIE_3_0, SlotWidth.X4).wiredAs(SlotWidth.X8));
    }

    @Test
    void new_refusesAGroupOfNoSlots() {
        assertThrows(IllegalArgumentException.class,
                () -> ExpansionSlotGroup.of(0, PcieGeneration.PCIE_3_0, SlotWidth.X16));
    }

    private static GpuSpec gpu() {
        return new GpuSpec(HardwareEra.STANDARD, PcieGeneration.PCIE_3_0, 2048, 3072, 250);
    }
}
