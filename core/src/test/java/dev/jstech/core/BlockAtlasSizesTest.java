/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every texture the game stitches into its atlas of blocks, those of blocks and of items, has sides that are multiples
 * of 16. The game makes the smaller pictures it draws from afar for the whole atlas or for none of it, as many times
 * halved as its least picture allows: one lamp of 4 by 4 leaves every block of every mod sparkling at a distance. A
 * texture that is no block's nor item's, drawn by its own name, belongs under {@code textures/model}.
 */
class BlockAtlasSizesTest {

    private static final List<String> MODULES = List.of("core", "computers", "industrial", "space");
    private static final int LEAST = 16;
    /* Where a PNG says how wide and how tall it is. */
    private static final int SIZE_AT = 16;

    @Test
    void texturesOfTheAtlas_haveSidesThatAreMultiplesOfSixteen() {
        final Path root = root();
        final List<String> small = new ArrayList<>();
        int read = 0;
        for (final String module : MODULES) {
            for (final Path file : pictures(root.resolve(module).resolve("src/main/resources/assets"))) {
                final int[] frame = frame(file);
                read++;
                if (frame[0] % LEAST != 0 || frame[1] % LEAST != 0) {
                    small.add(root.relativize(file) + " is " + frame[0] + " by " + frame[1]);
                }
            }
        }
        assertTrue(read > 0, "no texture was found to check");
        assertTrue(small.isEmpty(), "enlarge these a whole number of times, or move them to textures/model:\n"
                + String.join("\n", small));
    }

    private static List<Path> pictures(final Path assets) {
        if (!Files.isDirectory(assets)) {
            return List.of();
        }
        try (Stream<Path> walk = Files.walk(assets)) {
            return walk.filter(file -> {
                final String name = file.toString().replace('\\', '/');
                return name.endsWith(".png")
                        && (name.contains("/textures/block/") || name.contains("/textures/item/"));
            }).toList();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* How wide and how tall a picture is, one frame of it when it moves: a square of its lesser side unless it says. */
    private static int[] frame(final Path file) {
        final Path meta = file.resolveSibling(file.getFileName() + ".mcmeta");
        try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
            in.skipNBytes(SIZE_AT);
            final int width = in.readInt();
            final int height = in.readInt();
            final JsonObject moving = !Files.exists(meta) ? null : JsonParser.parseString(Files.readString(meta,
                    StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("animation");
            if (moving == null) {
                return new int[] {width, height};
            }
            final int side = Math.min(width, height);
            return new int[] {moving.has("width") ? moving.get("width").getAsInt() : side,
                    moving.has("height") ? moving.get("height").getAsInt() : side};
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The repository, found from wherever the tests run. */
    private static Path root() {
        Path at = Path.of("").toAbsolutePath();
        while (at != null && !Files.exists(at.resolve("settings.gradle"))) {
            at = at.getParent();
        }
        return at;
    }
}
