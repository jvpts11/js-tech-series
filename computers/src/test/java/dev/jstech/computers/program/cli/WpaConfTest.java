/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class WpaConfTest {

    private static final String KEY = "f42c6fc52df0ebef9ebb4b90b38a5f902e83fe1b135a70e23aed762e9710a12e";

    @Test
    void read_takesBackTheBlockWpaPassphraseWrites() {
        final List<WpaConf.Network> read = WpaConf.read(String.join("\n", WpaConf.block("IEEE", "password", KEY)));
        assertEquals(List.of(new WpaConf.Network("IEEE", KEY, null, false)), read);
    }

    @Test
    void read_keepsTheNetworksInTheOrderTheFileNamesThem() {
        final String text = "ctrl_interface=/var/run/wpa_supplicant\n"
                + "network={\n\tssid=\"Workshop\"\n\tpsk=\"tin-roof-7\"\n}\n"
                + "network={\n\tssid=\"Village Library\"\n\tkey_mgmt=NONE\n}\n";
        final List<WpaConf.Network> read = WpaConf.read(text);
        assertEquals(2, read.size());
        assertEquals("Workshop", read.get(0).ssid());
        assertEquals("tin-roof-7", read.get(0).passphrase());
        assertNull(read.get(0).psk());
        assertFalse(read.get(0).open());
        assertEquals("Village Library", read.get(1).ssid());
        assertTrue(read.get(1).open());
    }

    @Test
    void read_passesOverABlockWithNoSsidAndCommentedLines() {
        final String text = "network={\r\n\t#ssid=\"Hidden\"\r\n\tpsk=" + KEY + "\r\n}\r\n";
        assertTrue(WpaConf.read(text).isEmpty());
    }

    @Test
    void read_givesNothingForAnEmptyFile() {
        assertTrue(WpaConf.read("").isEmpty());
    }
}
