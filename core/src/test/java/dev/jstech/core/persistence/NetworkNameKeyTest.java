/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NetworkNameKeyTest {

    @Test
    void of_makesSpacesHyphensInLowerCase() {
        assertEquals("mesa-works", NetworkNameKey.of("Mesa Works"));
    }

    @Test
    void of_readsSignsAndSpacesAsOneHyphenWithNoneAtTheEnds() {
        assertEquals("mesa-works", NetworkNameKey.of("  --Mesa   Works!! "));
    }

    @Test
    void of_dropsAccents() {
        assertEquals("cafe-zurich", NetworkNameKey.of("Caf\u00e9 Z\u00fcrich"));
    }

    @Test
    void of_isEmptyForANameWithNoLetterOrDigit() {
        assertEquals("", NetworkNameKey.of("!!! ..."));
    }

    @Test
    void of_keepsDigits() {
        assertEquals("ores-2", NetworkNameKey.of("Ores 2"));
    }
}
