/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.developer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * The mods' data folders, and how many files each held when the data was last read. A build empties a mod's folder
 * before it copies it back, and pauses for seconds on the way, longer than a reload waits for the files to settle:
 * data read in between lacks that mod's recipes, loot tables and advancements, and the players' progress in those
 * advancements is gone at the next save, to be made again. While a folder holds many files fewer than it did, it is
 * being filled again; a few gone are what the developer deleted, and hold up nothing.
 */
final class DataFolders {

    private final Map<Path, Integer> read = new LinkedHashMap<>();

    /** The most files gone at once that are a developer's own doing: a build takes away every one of them. */
    static final int FEW = 8;

    DataFolders(final Collection<Path> folders) {
        for (final Path folder : folders) {
            this.read.put(folder, files(folder));
        }
    }

    /** Whether any folder holds many files fewer than when the data was last read: one a build is copying back. */
    synchronized boolean refilling() {
        for (final Map.Entry<Path, Integer> folder : this.read.entrySet()) {
            final int now = files(folder.getKey());
            // Less than half of a small folder is a build at work too, however few files that is.
            if (now < folder.getValue() - FEW || 2 * now < folder.getValue()) {
                return true;
            }
        }
        return false;
    }

    /** Counts every folder's files again, as the data has just been read from them. */
    synchronized void read() {
        this.read.replaceAll((folder, count) -> files(folder));
    }

    /* The files in {@code folder} and every folder under it; none while it is not there, or is being deleted. */
    private static int files(final Path folder) {
        if (!Files.isDirectory(folder)) {
            return 0;
        }
        try (Stream<Path> tree = Files.walk(folder)) {
            return (int) tree.filter(Files::isRegularFile).count();
        } catch (final IOException | UncheckedIOException beingDeleted) {
            return 0;
        }
    }
}
