/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UrlCodingTest {

    /* Written with escapes so the source stays plain ASCII: "naive" with a diaeresis, and the angstrom. */
    private static final String NAIVE = "na\u00efve";
    private static final String ANGSTROM = "\u00c5ngstr\u00f6m";

    @Test
    void encode_keepsPlainLettersAndCodesTheRestAsUtf8() {
        assertEquals("na%C3%AFve", UrlCoding.encode(NAIVE));
        assertEquals("a-b_c.d~e", UrlCoding.encode("a-b_c.d~e"));
        assertEquals("two%20words%2Bplus", UrlCoding.encode("two words+plus"));
    }

    @Test
    void decode_readsUtf8BytesBack() {
        assertEquals(NAIVE, UrlCoding.decode("na%C3%AFve"));
        assertEquals(NAIVE, UrlCoding.decode("na%c3%afve"));
    }

    @Test
    void decode_keepsAPlusSign() {
        assertEquals("a+b", UrlCoding.decode("a+b"));
    }

    @Test
    void decode_leavesABrokenEscapeAsItIs() {
        assertEquals("100%", UrlCoding.decode("100%"));
        assertEquals("%G1", UrlCoding.decode("%G1"));
    }

    @Test
    void decode_keepsCharactersBeyondTheFirstPlaneWhole() {
        final String note = new String(Character.toChars(0x1D11E));
        assertEquals("a" + note, UrlCoding.decode("a" + note));
    }

    @Test
    void decodeForm_readsAPlusAsASpace() {
        assertEquals(NAIVE + " idea", UrlCoding.decodeForm("na%C3%AFve+idea"));
    }

    @Test
    void decode_undoesEncode() {
        final String text = ANGSTROM + " & " + NAIVE + ": 100% (ok?)";
        assertEquals(text, UrlCoding.decode(UrlCoding.encode(text)));
    }
}
