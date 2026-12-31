/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Every window of the desktop draws its items through {@code DesktopItems}, which keeps them at the window's own
 * depth. The game's own call lifts an item in front of everything drawn near it, so a window that makes it shows its
 * items over the windows in front of it; nothing but reading the sources tells the two apart.
 */
class DesktopItemsUsedTest {

    private static final Path WINDOWS = Path.of("src", "main", "java", "dev", "jstech", "computers", "client", "os");
    private static final String RAW_CALL = ".renderItem(";
    /* The helper itself, and the disc creator's picture, an item drawn several times its size over its own box. */
    private static final Set<String> MAY = Set.of("DesktopItems.java", "EasyDiscCreatorPrompt.java");

    @Test
    void windows_drawNoItemWithTheGamesOwnCall() {
        final List<String> found = new ArrayList<>();
        for (final Path file : sources()) {
            if (MAY.contains(file.getFileName().toString())) {
                continue;
            }
            final List<String> lines = lines(file);
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).contains(RAW_CALL)) {
                    found.add(WINDOWS.relativize(file) + ":" + (i + 1));
                }
            }
        }
        assertTrue(found.isEmpty(), () -> "draw these through DesktopItems: " + String.join(", ", found));
    }

    @Test
    void windows_areFoundFromTheTestDirectory() {
        assertFalse(sources().isEmpty(), "the sources are read from " + WINDOWS.toAbsolutePath());
    }

    private static List<Path> sources() {
        if (!Files.isDirectory(WINDOWS)) {
            return List.of();
        }
        try (Stream<Path> walk = Files.walk(WINDOWS)) {
            return walk.filter(path -> path.toString().endsWith(".java")).sorted().toList();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static List<String> lines(final Path file) {
        try {
            return Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
