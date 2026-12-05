/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgramKindTest {

    @Test
    void launchedFromDesktop_isAnAppOrAHybrid() {
        assertTrue(ProgramKind.APP.launchedFromDesktop());
        assertTrue(ProgramKind.HYBRID.launchedFromDesktop(), "a hybrid's panel is opened from the desktop");
        assertFalse(ProgramKind.SERVICE.launchedFromDesktop());
        assertFalse(ProgramKind.DESKTOP_ENVIRONMENT.launchedFromDesktop());
        assertFalse(ProgramKind.OPERATING_SPACE.launchedFromDesktop());
        assertFalse(ProgramKind.NETWORK_ENGINE.launchedFromDesktop());
    }

    @Test
    void runsInBackground_isAServiceOrAnEngine() {
        assertTrue(ProgramKind.SERVICE.runsInBackground());
        assertTrue(ProgramKind.NETWORK_ENGINE.runsInBackground());
        assertFalse(ProgramKind.HYBRID.runsInBackground(), "a hybrid keeps a window where there is a desktop");
        assertFalse(ProgramKind.APP.runsInBackground());
    }
}
