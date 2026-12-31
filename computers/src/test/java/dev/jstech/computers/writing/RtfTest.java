/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RtfTest {

    private static final String TEXT = "Quarry, Day 128\n\n  64 rails {made} \\ done\nâncora Σ#";

    @Test
    void write_isReadBackAsItWas() {
        final RichText rich = RichText.of(TEXT, TextStyle.PLAIN)
                .styled(0, 15, one -> one.withBold(true).withSize(24).withColour(0x1A4A9A))
                .styled(17, 22, one -> one.withFace(TextFace.MONO).withUnderline(true).withItalic(true))
                .styled(22, 24, one -> one.withOutline(true).withShadow(true).withColour(0xC04A3A))
                .aligned(0, 0, TextAlign.CENTER).aligned(3, 3, TextAlign.RIGHT);
        final Rtf.Page back = Rtf.read(Rtf.write(new Rtf.Page(TEXT, rich)));
        assertEquals(TEXT, back.text());
        assertEquals(rich, back.rich());
    }

    @Test
    void write_beginsAsTheFormatDoes() {
        final String written = Rtf.write(new Rtf.Page("a", RichText.of("a", TextStyle.PLAIN)));
        assertTrue(Rtf.is(written));
        assertTrue(written.endsWith("}"));
        assertFalse(Rtf.is("a"));
    }

    @Test
    void read_anEmptyPageIsEmpty() {
        final Rtf.Page back = Rtf.read(Rtf.write(new Rtf.Page("", RichText.of("", TextStyle.PLAIN))));
        assertEquals("", back.text());
        assertTrue(back.rich().plain());
    }

    @Test
    void read_endsAStyleWithItsGroup() {
        final Rtf.Page page = Rtf.read("{\\rtf1\\ansi {\\b bold} plain}");
        assertEquals("bold plain", page.text());
        assertTrue(page.rich().styleAt(3).bold());
        assertFalse(page.rich().styleAt(4).bold());
    }

    @Test
    void read_passesOverWhatIsNoneOfThePage() {
        final Rtf.Page page = Rtf.read("{\\rtf1{\\info{\\author Kai}}{\\*\\generator Word 97;}{\\stylesheet{\\s0 Normal;}}"
                + "\\pard\\sa200 Rails\\par first}");
        assertEquals("Rails\nfirst", page.text());
    }

    @Test
    void read_knowsLettersByTheirNumbers() {
        assertEquals("caf\u00e9 \u2014 ok", Rtf.read("{\\rtf1 caf\\'e9 \\u8212? ok}").text());
    }

    @Test
    void read_aFileCutShortGivesWhatThereIs() {
        assertEquals("half a wo", Rtf.read("{\\rtf1 half a wo").text());
        assertEquals("", Rtf.read("{\\rtf1\\").text());
    }
}
