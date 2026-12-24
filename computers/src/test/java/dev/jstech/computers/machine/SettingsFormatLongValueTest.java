/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class SettingsFormatLongValueTest {

    @Test
    void read_takesARegistryValueOfAnyLength() {
        final String letters = "a \\\\ b".repeat(8_000);
        final String text = SettingsFormat.REGISTRY.write("", "Logger", Map.of("speed", "fast"))
                .replace("fast", letters);
        assertEquals(Map.of("speed", letters.replace("\\\\", "\\")), SettingsFormat.REGISTRY.read(text, "Logger"));
    }

    @Test
    void read_passesOverALongValueNeverClosed() {
        final String text = SettingsFormat.REGISTRY.write("", "Logger", Map.of("speed", "fast"))
                .replace("fast\"", "a".repeat(40_000));
        assertEquals(Map.of(), SettingsFormat.REGISTRY.read(text, "Logger"));
    }
}
