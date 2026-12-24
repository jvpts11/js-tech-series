/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.workshop.WorkshopCard;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.jstechseries.tier.IndustrialTier;
import org.junit.jupiter.api.Test;

/* The cards made for more than one bus go in the slots of those buses, and in no other's. */
class AnyBusCardTest {

    @Test
    void workshopCard_goesInPciAgpAndExpressSlotsAlone() {
        final WorkshopCardSpec card = new WorkshopCardSpec(WorkshopCard.FURNACE, 15);
        assertTrue(fitsFromPciOn(card));
        assertFalse(card.fits(PcieGeneration.ISA), "the Vintage's slots are ISA");
        assertFalse(card.fits(PcieGeneration.SBUS), "Sun's SBus takes its own cards alone");
    }

    @Test
    void pciCraftingCard_goesInPciAgpAndExpressSlotsAlone() {
        final CraftingCardSpec card = new CraftingCardSpec(HardwareEra.LEGACY, IndustrialTier.T2, PcieGeneration.PCI,
                1.2, 4, 20);
        assertTrue(fitsFromPciOn(card));
        assertFalse(card.fits(PcieGeneration.ISA));
        assertFalse(card.fits(PcieGeneration.SBUS));
    }

    @Test
    void expressCraftingCard_keepsToItsOwnBus() {
        final CraftingCardSpec card = new CraftingCardSpec(HardwareEra.STANDARD, IndustrialTier.T3,
                PcieGeneration.PCIE_3_0, 1.5, 8, 40);
        assertTrue(card.fits(PcieGeneration.PCIE_1_0) && card.fits(PcieGeneration.PCIE_5_0));
        assertFalse(card.fits(PcieGeneration.PCI));
        assertFalse(card.fits(PcieGeneration.SBUS));
    }

    private static boolean fitsFromPciOn(final IExpansionCardSpec card) {
        return card.fits(PcieGeneration.PCI) && card.fits(PcieGeneration.AGP_8X) && card.fits(PcieGeneration.PCIE_3_0);
    }
}
