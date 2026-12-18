/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModemModelTest {

    @Test
    void agreed_runsACallAtTheSlowerModem() {
        assertEquals(ModemModel.SMARTMODEM_2400B, ModemModel.agreed(ModemModel.ACCURA_V92,
                ModemModel.SMARTMODEM_2400B));
        assertEquals(ModemModel.ACCURA_56K, ModemModel.agreed(ModemModel.ACCURA_56K, ModemModel.ACCURA_V92));
    }

    @Test
    void lagTicks_roundsTheLagUpToWholeTicks() {
        assertEquals(4, ModemModel.ACCURA_56K.lagTicks());
        assertEquals(3, ModemModel.ACCURA_V92.lagTicks());
        assertEquals(6, ModemModel.SMARTMODEM_2400B.lagTicks());
    }

    @Test
    void models_getFasterAndConnectAsTheirTimes() {
        assertTrue(ModemModel.SMARTMODEM_2400B.ticksPerItem() > ModemModel.ACCURA_56K.ticksPerItem());
        assertTrue(ModemModel.ACCURA_56K.ticksPerItem() > ModemModel.ACCURA_V92.ticksPerItem());
        assertTrue(ModemModel.ACCURA_56K.connectTicks() > ModemModel.ACCURA_V92.connectTicks());
    }
}
