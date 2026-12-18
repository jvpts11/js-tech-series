/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PortSettingsTest {

    @Test
    void newPort_isOnAndOnlyLetsTheFarNetworkSee() {
        assertTrue(PortSettings.NEW.on());
        assertTrue(PortSettings.NEW.allows(WanRight.SEE));
        for (final WanRight right : WanRight.values()) {
            if (right != WanRight.SEE) {
                assertFalse(PortSettings.NEW.allows(right), right + " is off on a new port");
            }
        }
        assertFalse(PortSettings.NEW.relay());
    }

    @Test
    void ofPort_readsBackEachPortSetOnItsOwn() {
        final int first = PortSettings.newPorts(4);
        final PortSettings changed = PortSettings.NEW.with(WanRight.CRAFT, true).with(WanRight.FILL, true)
                .with(WanRight.STORE, true).withRelay(true).withOn(false);
        final int firstAfter = changed.intoFirst(first, 3);
        final int laterAfter = changed.intoLater(0, 3);
        assertEquals(changed, PortSettings.ofPort(firstAfter, laterAfter, 3));
        assertEquals(PortSettings.NEW, PortSettings.ofPort(firstAfter, laterAfter, 2), "its neighbours keep theirs");
        assertEquals(PortSettings.NEW, PortSettings.ofPort(firstAfter, laterAfter, 4));
    }

    @Test
    void ofPort_readsAGatewaySavedBeforeTheLaterSwitchesWithThemOff() {
        // Six bits a port, as every gateway was saved before the switches for orders and overflow came.
        final int saved = 0b111111 << 6 | 0b100001;
        final PortSettings second = PortSettings.ofPort(saved, 0, 2);
        assertTrue(second.see() && second.take() && second.send() && second.craft() && second.relay() && second.on());
        assertFalse(second.fill() || second.craftFor() || second.store());
        assertEquals(PortSettings.NEW, PortSettings.ofPort(saved, 0, 1));
    }

    @Test
    void ofPort_keepsTheCallSwitchOfEachPortApartFromTheRest() {
        final int first = PortSettings.newPorts(4);
        final PortSettings calling = PortSettings.NEW.with(WanRight.CALL, true);
        final int calls = calling.intoCalls(0, 2);
        assertTrue(PortSettings.ofPort(first, 0, calls, 2).allows(WanRight.CALL));
        assertEquals(PortSettings.NEW, PortSettings.ofPort(first, 0, calls, 1), "its neighbours keep theirs");
        assertEquals(PortSettings.NEW, PortSettings.ofPort(first, 0, 2), "and a gateway saved before reads it off");
        assertEquals(0, calling.with(WanRight.CALL, false).intoCalls(calls, 2), "switched off, its bit goes");
    }

    @Test
    void with_setsEveryRightAloneAndBack() {
        for (final WanRight right : WanRight.values()) {
            final PortSettings granted = PortSettings.NEW.with(right, true);
            assertTrue(granted.allows(right));
            // Taken back off, the port is new again; a new port lets the far network see.
            assertEquals(PortSettings.NEW, granted.with(right, right == WanRight.SEE));
        }
    }

    @Test
    void bits_comeBackAsTheSameSwitches() {
        for (int bits = 0; bits < 1 << PortSettings.BITS; bits++) {
            assertEquals(bits, PortSettings.of(bits).bits());
        }
    }
}
