/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Which end of an scp line is another computer's. */
class ScpPathTest {

    @Test
    void parse_readsTheHostBeforeTheColon() {
        assertEquals(new ScpPath("srv-web", "/etc/hosts"), ScpPath.parse("srv-web:/etc/hosts"));
        assertEquals(new ScpPath("backup.old-iron.com", "notes"), ScpPath.parse("steve@backup.old-iron.com:notes"));
        assertEquals(new ScpPath("srv-web", ""), ScpPath.parse("srv-web:"));
    }

    @Test
    void parse_leavesThisComputersOwnPathsAlone() {
        assertEquals(new ScpPath("", "shop.asm"), ScpPath.parse("shop.asm"));
        assertEquals(new ScpPath("", "C:\\work\\shop.asm"), ScpPath.parse("C:\\work\\shop.asm"));
        assertEquals(new ScpPath("", "./a:b"), ScpPath.parse("./a:b"));
        assertEquals(new ScpPath("", "."), ScpPath.parse("."));
    }

    @Test
    void parse_takesAnIpv6AddressInBrackets() {
        assertEquals(new ScpPath("fd00:1::7", "notes"), ScpPath.parse("[fd00:1::7]:notes"));
        assertEquals(new ScpPath("fd00:1::7", "/tmp"), ScpPath.parse("steve@[fd00:1::7]:/tmp"));
    }
}
