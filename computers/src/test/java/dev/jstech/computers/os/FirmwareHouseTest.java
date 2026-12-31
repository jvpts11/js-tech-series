/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.HouseBoards;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirmwareHouseTest {

    private static final String X86 = "x86_64";

    @Test
    void of_isAPcsWhereNoMakerWroteItsOwn() {
        assertEquals(FirmwareHouse.PC, FirmwareHouse.of(QuinceStart.NONE, FormFactor.ATX, X86, false,
                HardwareEra.STANDARD));
        assertFalse(FirmwareHouse.PC.own());
    }

    @Test
    void of_followsTheProcessorOnSunsAndPakardsMachines() {
        assertEquals(FirmwareHouse.OPENBOOT, FirmwareHouse.of(QuinceStart.NONE, HouseBoards.SUN_ULTRA_60,
                Isas.SPARC_V9.id(), false, HardwareEra.LEGACY));
        assertEquals(FirmwareHouse.PAKARD_EFI, FirmwareHouse.of(QuinceStart.NONE, HouseBoards.PAKARD_ZX1,
                Isas.IA_64.id(), false, HardwareEra.TRANSITION));
        assertEquals(FirmwareHouse.PAKARD_CONSOLE, FirmwareHouse.of(QuinceStart.NONE, HouseBoards.PAKARD_HYPERDOME,
                Isas.IA_64.id(), false, HardwareEra.LEGACY));
        assertEquals(FirmwareHouse.PAKARD_CONSOLE, FirmwareHouse.of(QuinceStart.NONE, HouseBoards.PAKARD_HYPERDOME_2,
                Isas.IA_64.id(), false, HardwareEra.TRANSITION));
    }

    @Test
    void of_givesImbsMainframesAConsoleOfTheirAge() {
        assertEquals(FirmwareHouse.IMB_CONSOLE, FirmwareHouse.of(QuinceStart.NONE, FormFactor.EEB, X86, true,
                HardwareEra.VINTAGE));
        assertEquals(FirmwareHouse.IMB_CONSOLE, FirmwareHouse.of(QuinceStart.NONE, FormFactor.EEB, X86, true,
                HardwareEra.TRANSITION));
        assertEquals(FirmwareHouse.IMB_HMC, FirmwareHouse.of(QuinceStart.NONE, FormFactor.EEB, X86, true,
                HardwareEra.STANDARD));
        assertEquals(FirmwareHouse.IMB_HMC, FirmwareHouse.of(QuinceStart.NONE, FormFactor.EEB, X86, true,
                HardwareEra.EXA));
    }

    @Test
    void of_isQuincesOwnWhateverItsProcessor() {
        assertEquals(FirmwareHouse.QUINCE_ROM, FirmwareHouse.of(QuinceStart.ROM, FormFactor.ATX, X86, true,
                HardwareEra.VINTAGE));
        assertEquals(FirmwareHouse.QUINCE_OPEN_FIRMWARE, FirmwareHouse.of(QuinceStart.OPEN_FIRMWARE, FormFactor.ATX,
                X86, false, HardwareEra.LEGACY));
        assertEquals(FirmwareHouse.QUINCE_EFI, FirmwareHouse.of(QuinceStart.EFI, FormFactor.ATX, X86, false,
                HardwareEra.STANDARD));
        assertEquals(FirmwareHouse.QUINCE_CHIP, FirmwareHouse.of(QuinceStart.CHIP, FormFactor.ATX, X86, false,
                HardwareEra.ADVANCED));
    }

    @Test
    void hasSetup_isNotForTheRussetsRom() {
        assertFalse(FirmwareHouse.QUINCE_ROM.hasSetup());
        assertFalse(FirmwareHouse.PC.hasSetup());
        assertTrue(FirmwareHouse.OPENBOOT.hasSetup());
        assertTrue(FirmwareHouse.OPENBOOT.standsAtSetup());
        assertFalse(FirmwareHouse.QUINCE_EFI.standsAtSetup());
    }

    @Test
    void byId_readsBackEveryHouseAndAPcsForAnUnknownOne() {
        for (final FirmwareHouse house : FirmwareHouse.values()) {
            assertEquals(house, FirmwareHouse.byId(house.id()));
        }
        assertEquals(FirmwareHouse.PC, FirmwareHouse.byId(99));
    }

    @Test
    void startupSecurity_startsLessTheStricterItIs() {
        assertTrue(StartupSecurity.FULL.starts(true, true));
        assertFalse(StartupSecurity.FULL.starts(true, false));
        assertFalse(StartupSecurity.FULL.starts(false, true));
        assertTrue(StartupSecurity.REDUCED.starts(true, false));
        assertFalse(StartupSecurity.REDUCED.starts(false, false));
        assertTrue(StartupSecurity.NONE.starts(false, false));
    }

    @Test
    void startupSecurity_ofAnUnknownIdStartsAnything() {
        assertEquals(StartupSecurity.NONE, StartupSecurity.byId(99));
    }
}
