/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanRight;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialUpServerTest {

    @Test
    void off_answersNoOneAndOffersSeeTakeSendAndCall() {
        assertFalse(DialUpServer.OFF.allow());
        assertTrue(DialUpServer.OFF.rights().allows(WanRight.SEE));
        assertTrue(DialUpServer.OFF.rights().allows(WanRight.CALL));
        assertFalse(DialUpServer.OFF.rights().allows(WanRight.CRAFT));
        assertFalse(DialUpServer.OFF.rights().relay());
    }

    @Test
    void admits_anyPasswordWhenNoneIsSet() {
        assertTrue(DialUpServer.OFF.admits("whatever"));
        assertFalse(DialUpServer.OFF.withPassword("secret").admits("wrong"));
        assertTrue(DialUpServer.OFF.withPassword("secret").admits("secret"));
    }

    @Test
    void rights_keepThePortSwitchOn() {
        assertTrue(DialUpServer.OFF.withRights(PortSettings.of(0)).rights().on());
    }
}
