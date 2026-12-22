/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class SoukLabelTest {

    @Test
    void read_givesBackWhatWasWritten() {
        for (final SoukSite.PayoutKind kind : SoukSite.PayoutKind.values()) {
            final SoukLabel label = new SoukLabel(kind, 412);
            assertEquals(label, SoukLabel.read(label.written()));
        }
    }

    @Test
    void read_isNullForALabelNoSiteWrote() {
        assertNull(SoukLabel.read(""));
        assertNull(SoukLabel.read("rent"));
        assertNull(SoukLabel.read("opensouk:sale"));
        assertNull(SoukLabel.read("opensouk:sale:seven"));
    }
}
