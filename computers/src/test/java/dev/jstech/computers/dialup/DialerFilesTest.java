/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DialerFilesTest {

    private static final String WVDIAL = """
            [Dialer Defaults]
            Modem = /dev/ttyS1
            Baud = 115200
            Phone = 555-0142
            Username = steve
            Password = secret

            ; a second network, its own number, the same account
            [Dialer lighthouse]
            Phone = 555-0198
            """;
    private static final String PPP = """
            default:
             set device /dev/cuau0
             set speed 115200
             set authname steve
            # the Ores network
            ores:
             set phone 555-0142
             set authkey "secret word"
            """;

    @Test
    void wvdial_readsTheDefaultsSection() {
        assertEquals(Optional.of(new DialerFiles.Dialer("555-0142", "steve", "secret")),
                DialerFiles.wvdial(WVDIAL, DialerFiles.DEFAULTS));
    }

    @Test
    void wvdial_readsASectionOverTheDefaults() {
        assertEquals(Optional.of(new DialerFiles.Dialer("555-0198", "steve", "secret")),
                DialerFiles.wvdial(WVDIAL, "Lighthouse"));
    }

    @Test
    void wvdial_findsNoSectionTheFileLacks() {
        assertTrue(DialerFiles.wvdial(WVDIAL, "nowhere").isEmpty());
        assertTrue(DialerFiles.wvdial("", DialerFiles.DEFAULTS).isEmpty());
    }

    @Test
    void ppp_readsALabelOverTheDefaultOneAndUnquotes() {
        assertEquals(Optional.of(new DialerFiles.Dialer("555-0142", "steve", "secret word")),
                DialerFiles.ppp(PPP, "ores"));
    }

    @Test
    void ppp_findsNoLabelTheFileLacks() {
        assertTrue(DialerFiles.ppp(PPP, "lighthouse").isEmpty());
    }
}
