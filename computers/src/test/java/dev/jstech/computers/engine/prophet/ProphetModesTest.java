/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import org.junit.jupiter.api.Test;

class ProphetModesTest {

    @Test
    void mode_isToldByItsWordAndNotByHowItReads() {
        assertTrue(ProphetModes.readWrite(received(ProphetDbTexts.MODE_READ_WRITE)));
        assertTrue(ProphetModes.readOnly(received(ProphetDbTexts.MODE_READ_ONLY)));
        assertFalse(ProphetModes.readOnly(received(ProphetDbTexts.MODE_READ_WRITE)));
        assertFalse(ProphetModes.readWrite(received(ProphetDbTexts.MODE_READ_ONLY)));
    }

    @Test
    void mode_ofACatalogueThatIsShutIsNeither() {
        assertFalse(ProphetModes.readWrite(received(ProphetDbTexts.MODE_MOUNTED)));
        assertFalse(ProphetModes.readOnly(received(ProphetDbTexts.MODE_CLOSED)));
        assertFalse(ProphetModes.readWrite(Text.EMPTY));
    }

    /* The word as a client has it: its key came over the network, and its English did not. */
    private static Text received(final TextKey key) {
        return TextKey.of(key.key(), key.key()).text();
    }
}
