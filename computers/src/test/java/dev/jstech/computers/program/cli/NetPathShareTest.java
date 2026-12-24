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

/** That a network path never leaves the folder its share gave away, however many steps up are written in it. */
class NetPathShareTest {

    private static final String SHARED = "C:\\pub";

    @Test
    void parse_followsStepsUpInsideTheShare() {
        assertEquals("a.txt", NetPath.parse("//lab/pub/notes/../a.txt").rest());
        assertEquals("notes/a.txt", NetPath.parse("/net/lab/pub/./notes//a.txt").rest());
    }

    @Test
    void parse_stopsStepsUpAtTheSharesRoot() {
        assertEquals("FRAMES/system.ini", NetPath.parse("\\\\lab\\pub\\..\\..\\FRAMES\\system.ini").rest());
        assertEquals("", NetPath.parse("//lab/pub/notes/../../../..").rest());
        assertEquals("pub", NetPath.parse("//lab/pub/..").share());
    }

    @Test
    void remotePath_isNeverAboveTheFolderShared() {
        assertEquals("C:\\pub\\wallets\\ana.wallet",
                NetPath.parse("\\\\lab\\pub\\..\\wallets\\ana.wallet").remotePath(SHARED));
        assertEquals(SHARED, NetPath.parse("\\\\lab\\pub\\..").remotePath(SHARED));
    }

    @Test
    void newNetPath_readsItsRestTheSameWay() {
        assertEquals("keys.txt", new NetPath("lab", "pub", "../keys.txt").rest());
        assertEquals("", new NetPath("lab", "pub", "..").rest());
    }
}
