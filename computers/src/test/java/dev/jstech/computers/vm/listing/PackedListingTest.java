/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.listing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.List;
import org.junit.jupiter.api.Test;

class PackedListingTest {

    private static final int FILE = 32_767;

    @Test
    void fitted_leavesWhatFitsAndWhatIsNoListingAlone() {
        final String small = listing(3);

        assertEquals(small, PackedListing.fitted(small, FILE));
        assertEquals("a".repeat(FILE + 1), PackedListing.fitted("a".repeat(FILE + 1), FILE));
    }

    @Test
    void fitted_packsAListingTooLongForAFile() {
        final String large = listing(900);
        assertTrue(large.length() > FILE, () -> "only " + large.length());

        final String packed = PackedListing.fitted(large, FILE);

        assertTrue(packed.length() < FILE / 2, () -> packed.length() + " characters");
        assertEquals(large, PackedListing.opened(packed));
        assertEquals(packed, PackedListing.fitted(packed, FILE), "a packed one is not packed again");
    }

    @Test
    void reader_opensAPackedListingAsAnyOther() {
        final String plain = listing(40);
        final AsmReader reader = new AsmReader(PackedListing.packed(plain));

        final AsmProgram read = reader.read();

        assertFalse(reader.hasProblems(), () -> "" + reader.problems());
        assertEquals(plain, AsmWriter.write(read));
    }

    @Test
    void reader_ofADamagedOne_saysItIsNoListing() {
        final String packed = PackedListing.packed(listing(40));
        final AsmReader reader = new AsmReader(packed.substring(0, 60) + "AAAA" + packed.substring(64));

        reader.read();

        assertTrue(reader.hasProblems());
        assertEquals("", PackedListing.opened(PackedListing.HEAD + "\nnot letters of a packed one"));
    }

    @Test
    void opened_ofOneThatWouldFillTheMemory_isEmpty() {
        final String most = "a".repeat(1 << 20);

        assertEquals(most, PackedListing.opened(PackedListing.packed(most)));
        assertEquals("", PackedListing.opened(PackedListing.packed(most + "a")), "a byte more than a listing may be");
    }

    /* The listing of a program that prints as many lines. */
    private static String listing(final int lines) {
        final StringBuilder source = new StringBuilder("using System.IO.*; namespace Long; class Long {"
                + " static void Main() {\n");
        for (int n = 0; n < lines; n++) {
            source.append("Console.PrintLine(\"line ").append(n).append("\");\n");
        }
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Long.sgs",
                source.append("} }").toString())));
        assertTrue(built.ok(), () -> "" + built.diagnostics());
        return built.assembly();
    }
}
