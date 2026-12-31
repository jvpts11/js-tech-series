/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class OwnImageTest {

    @Test
    void read_givesBackWhatWasWritten() {
        final OwnImage image = new OwnImage("shop", "1.0", "Steve", 12L, "app", 80, List.of("Shop.exe", "open late"),
                List.of("app/Shop.exe", "etc/price list.txt"), 4_321L);
        assertEquals(image, OwnImage.read(image.write()).orElseThrow());
    }

    @Test
    void read_refusesWhatIsNoManifest() {
        assertTrue(OwnImage.read("name shop\ntag 1.0\n").isEmpty());
        assertTrue(OwnImage.read("").isEmpty());
    }

    @Test
    void ref_takesANameWithATagOrTheLatest() {
        assertEquals("shop:latest", OwnImage.ref("Shop").orElseThrow().whole());
        assertEquals("shop:1.0", OwnImage.ref("shop:1.0").orElseThrow().whole());
        assertTrue(OwnImage.ref("shop:").isEmpty());
        assertTrue(OwnImage.ref("../shop:1").isEmpty());
    }
}
