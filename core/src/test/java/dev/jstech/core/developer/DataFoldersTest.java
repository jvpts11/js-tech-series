/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.developer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DataFoldersTest {

    @Test
    void refilling_isFalseWhileEveryFolderHoldsWhatItDid(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 3);

        assertFalse(new DataFolders(List.of(data)).refilling());
    }

    @Test
    void refilling_isTrueWhileABuildHasEmptiedAFolderAndUntilItIsFull(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 3);
        final DataFolders folders = new DataFolders(List.of(data, folderOf(root, "jscore", 2)));

        deleteFiles(data);
        assertTrue(folders.refilling());
        Files.writeString(data.resolve("recipe_0.json"), "{}");
        assertTrue(folders.refilling());
        Files.writeString(data.resolve("recipe_1.json"), "{}");
        Files.writeString(data.resolve("recipe_2.json"), "{}");
        assertFalse(folders.refilling());
    }

    @Test
    void refilling_takesAFolderThatIsGoneForAnEmptiedOne(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 2);
        final DataFolders folders = new DataFolders(List.of(data));

        deleteFiles(data);
        Files.delete(data);

        assertTrue(folders.refilling());
    }

    @Test
    void read_takesTheFilesNowThereAsTheFull(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 3);
        final DataFolders folders = new DataFolders(List.of(data));
        Files.delete(data.resolve("recipe_2.json"));

        folders.read();

        assertFalse(folders.refilling());
    }

    @Test
    void refilling_countsTheFilesOfFoldersWithin(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 1);
        final Path deeper = Files.createDirectories(data.resolve("advancement").resolve("network"));
        Files.writeString(deeper.resolve("deadlock.json"), "{}");
        Files.writeString(deeper.resolve("first_packet.json"), "{}");
        final DataFolders folders = new DataFolders(List.of(data));

        deleteFiles(deeper);

        assertTrue(folders.refilling());
    }

    /** A file or two gone from a folder of many is what somebody deleted, which nothing waits for. */
    @Test
    void refilling_isFalseForAFewFilesDeletedOutOfMany(@TempDir final Path root) throws IOException {
        final Path data = folderOf(root, "jsc", 40);
        final DataFolders folders = new DataFolders(List.of(data));

        Files.delete(data.resolve("recipe_7.json"));
        assertFalse(folders.refilling());
        for (int i = 10; i < 20; i++) {
            Files.delete(data.resolve("recipe_" + i + ".json"));
        }
        assertTrue(folders.refilling(), "eleven gone at once are a build's");
    }

    /* A data folder named {@code name} under {@code root}, holding {@code files} recipes. */
    private static Path folderOf(final Path root, final String name, final int files) throws IOException {
        final Path folder = Files.createDirectories(root.resolve(name).resolve("data"));
        for (int i = 0; i < files; i++) {
            Files.writeString(folder.resolve("recipe_" + i + ".json"), "{}");
        }
        return folder;
    }

    private static void deleteFiles(final Path folder) throws IOException {
        try (Stream<Path> files = Files.list(folder)) {
            for (final Path file : files.toList()) {
                Files.delete(file);
            }
        }
    }
}
