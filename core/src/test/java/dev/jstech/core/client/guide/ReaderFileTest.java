/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReaderFileTest {

    private static final String NAME = "manual_marks.json";
    private static final String CUT_SHORT = "{\"mod:guide\": {\"notes\": [\"the pump leaks";

    @Test
    void read_aFileThatIsNotThereYetHoldsNothing(@TempDir final Path folder) throws IOException {
        assertEquals(0, ReaderFile.read(folder.resolve(NAME)).size());
    }

    @Test
    void write_whatIsWrittenReadsBackAndLeavesNothingBesideIt(@TempDir final Path folder) throws IOException {
        final Path file = folder.resolve("jstech").resolve(NAME);
        ReaderFile.write(file, holding("first"));
        ReaderFile.write(file, holding("second"));
        assertEquals("second", ReaderFile.read(file).get("mod:guide").getAsString());
        try (Stream<Path> beside = Files.list(file.getParent())) {
            assertEquals(1, beside.count(), "the file alone, its half written copy moved over it");
        }
    }

    @Test
    void read_aSpoiledFileIsCopiedBesideItselfBeforeItIsWrittenOver(@TempDir final Path folder) throws IOException {
        final Path file = folder.resolve(NAME);
        final Path kept = folder.resolve(NAME + ".unreadable");
        Files.writeString(file, CUT_SHORT, StandardCharsets.UTF_8);
        assertEquals(0, ReaderFile.read(file).size());
        ReaderFile.write(file, holding("anew"));
        assertEquals(CUT_SHORT, Files.readString(kept, StandardCharsets.UTF_8), "what a reader wrote is still there");
    }

    @Test
    void read_aSecondSpoiledFileTakesNoCopyOfTheFirst(@TempDir final Path folder) throws IOException {
        final Path file = folder.resolve(NAME);
        Files.writeString(file, CUT_SHORT, StandardCharsets.UTF_8);
        ReaderFile.read(file);
        Files.writeString(file, "[]", StandardCharsets.UTF_8);
        ReaderFile.read(file);
        assertEquals(CUT_SHORT, Files.readString(folder.resolve(NAME + ".unreadable"), StandardCharsets.UTF_8));
        assertTrue(Files.exists(folder.resolve(NAME + ".unreadable.1")), "the second has a copy of its own");
    }

    @Test
    void read_anEmptyFileIsNotKept(@TempDir final Path folder) throws IOException {
        final Path file = folder.resolve(NAME);
        Files.writeString(file, "", StandardCharsets.UTF_8);
        assertEquals(0, ReaderFile.read(file).size());
        assertFalse(Files.exists(folder.resolve(NAME + ".unreadable")), "there was nothing in it to keep");
    }

    private static JsonObject holding(final String text) {
        final JsonObject all = new JsonObject();
        all.addProperty("mod:guide", text);
        return all;
    }
}
