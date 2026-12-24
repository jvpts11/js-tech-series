/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * A file of what a reader keeps in the manuals, held to never lose what was in it: it is written whole or not at all,
 * and one that cannot be made sense of is copied beside itself before anything is written over it.
 */
final class ReaderFile {

    private static final String PARTIAL = ".partial";
    private static final String UNREADABLE = ".unreadable";

    private ReaderFile() {
    }

    /**
     * What the file holds: nothing when there is no file yet, and nothing when it is spoiled, a copy of it kept.
     *
     * @throws IOException when it is there and cannot be read now, another program holding it: nobody knows what is in
     *                     it then, and nothing may be written over it
     */
    static JsonObject read(final Path file) throws IOException {
        if (!Files.exists(file)) {
            return new JsonObject();
        }
        final String text = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        try {
            final JsonElement all = JsonParser.parseString(text);
            if (all.isJsonObject()) {
                return all.getAsJsonObject();
            }
        } catch (final JsonParseException cutShort) {
            // Kept beside itself below, for whoever wants to save something of it by hand.
        }
        if (!text.isBlank()) {
            keepCopy(file);
        }
        return new JsonObject();
    }

    /** Writes {@code all} into a file beside {@code file} first, then over it in one move. */
    static void write(final Path file, final JsonObject all) throws IOException {
        final Path partial = file.resolveSibling(file.getFileName() + PARTIAL);
        Files.createDirectories(file.getParent());
        Files.write(partial, all.toString().getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (final AtomicMoveNotSupportedException notOnThisDisk) {
            Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** Copies the file beside itself, over no copy kept before. */
    static void keepCopy(final Path file) throws IOException {
        Path kept = file.resolveSibling(file.getFileName() + UNREADABLE);
        for (int n = 1; Files.exists(kept); n++) {
            kept = file.resolveSibling(file.getFileName() + UNREADABLE + "." + n);
        }
        Files.copy(file, kept);
    }
}
