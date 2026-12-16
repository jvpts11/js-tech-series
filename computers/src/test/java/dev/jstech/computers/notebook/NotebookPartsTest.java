/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.junit.jupiter.api.Test;

class NotebookPartsTest {

    @Test
    void chargerWatts_isEachErasCharger() {
        final List<Era> eras = List.of(HardwareEra.VINTAGE, HardwareEra.LEGACY, HardwareEra.TRANSITION,
                HardwareEra.STANDARD, HardwareEra.ADVANCED, HardwareEra.EXA);
        assertEquals(List.of(45, 72, 90, 65, 100, 140), eras.stream().map(NotebookParts::chargerWatts).toList());
    }

    @Test
    void memoryGeneration_isTheOneOfItsYear() {
        assertEquals(RamGeneration.EDO, NotebookParts.memoryGeneration(1996));
        assertEquals(RamGeneration.SDRAM, NotebookParts.memoryGeneration(1997));
        assertEquals(RamGeneration.DDR, NotebookParts.memoryGeneration(2002));
        assertEquals(RamGeneration.DDR2, NotebookParts.memoryGeneration(2008));
        assertEquals(RamGeneration.DDR3, NotebookParts.memoryGeneration(2009));
        assertEquals(RamGeneration.DDR4, NotebookParts.memoryGeneration(2015));
        assertEquals(RamGeneration.DDR5, NotebookParts.memoryGeneration(2030));
    }

    @Test
    void wifiCard_isACardWhereTheRealOnesTookOne() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final boolean expected = model.era().isAtLeast(HardwareEra.LEGACY) && !model.memory().soldered()
                    && (model.year() <= 2019 || model.modular());
            assertEquals(expected, NotebookParts.wifiCard(model), model.id());
        }
    }

    @Test
    void wifiCard_isNoneOnTheVintagesAndBuiltInOnTheThinOnes() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            if (model.era().equals(HardwareEra.VINTAGE) || model.memory().soldered()) {
                assertFalse(NotebookParts.wifiCard(model), model.id());
            }
        }
    }

    @Test
    void expansionBays_areFourOnAFormworkAndNoneElsewhere() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(model.modular() ? NotebookParts.EXPANSION_BAYS : 0, NotebookParts.expansionBays(model),
                    model.id());
        }
    }

    @Test
    void board_seatsItsGraphicsAndItsWifiCard() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final MotherboardSpec board = NotebookParts.board(model);
            assertEquals(NotebookParts.wifiCard(model) ? 2 : 1, board.pcieSlots(), model.id());
            assertEquals(NotebookParts.formFactor(model), board.formFactor(), model.id());
        }
    }

    @Test
    void board_countsWhatIsSolderedAmongItsSeats() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            final MotherboardSpec board = NotebookParts.board(model);
            assertEquals(model.memory().seats() + NotebookParts.solderedMemory(model).size(), board.ramSlots(),
                    model.id());
            assertEquals(model.diskSeats() + NotebookParts.solderedDisks(model), board.diskSlots(), model.id());
        }
    }

    @Test
    void computer_seatsItsSolderedDisksAfterTheOnesThatSwap() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(model.diskSeats() + NotebookParts.solderedDisks(model),
                    NotebookParts.computer(model).parts().disks(), model.id());
        }
    }

    @Test
    void solderedDisks_countsTheDrivesSolderedToTheBoard() {
        assertEquals(1, NotebookParts.solderedDisks(NotebookCatalogue.byId("russet_air_q1").orElseThrow()));
        assertEquals(0, NotebookParts.solderedDisks(NotebookCatalogue.byId("imb_thinkpack_t40").orElseThrow()));
    }

    @Test
    void board_seatsANotebooksSoDimms() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(RamForm.SO_DIMM, NotebookParts.board(model).formFactor().memory(), model.id());
        }
    }

    @Test
    void board_ofANotebookWithSolderedMemory_isMade() {
        final NotebookModel air = NotebookCatalogue.byId("russet_air").orElseThrow();
        assertTrue(air.memory().soldered());
        assertEquals(1, NotebookParts.board(air).ramSlots());
    }

    @Test
    void seatTiers_isOneTierForEachDiskSeat() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(model.diskSeats(), NotebookParts.seatTiers(model).size(), model.id());
        }
    }

    @Test
    void computer_seatsAWifiCardWhereTheNotebookTakesOne() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertEquals(NotebookParts.wifiCard(model) ? 1 : 0, NotebookParts.computer(model).parts().cards(),
                    model.id());
        }
    }

    @Test
    void processor_keepsTheCatalogueCoresAndClock() {
        for (final NotebookModel model : NotebookCatalogue.ALL) {
            assertTrue(NotebookParts.processor(model).cores() >= 1, model.id());
            assertEquals(model.processor().mhz(), NotebookParts.processor(model).freqMhz(), model.id());
        }
    }
}
