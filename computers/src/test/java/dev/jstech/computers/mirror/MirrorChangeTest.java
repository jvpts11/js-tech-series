/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MirrorChangeTest {

    @Test
    void read_givesBackWhatWriteKept() {
        final MirrorChange change = new MirrorChange(291, 612, 38, MirrorChange.How.UPLOADED, "Debian 12 (DVD-ROM)");
        assertEquals(change, MirrorChange.read(change.write()));
    }

    @Test
    void read_aLineThatIsNotOne_isNone() {
        assertEquals(MirrorChange.NONE, MirrorChange.read("not a change"));
        assertEquals(MirrorChange.NONE, MirrorChange.read("1\t2\t3\tSTOLEN\tx"));
    }
}
