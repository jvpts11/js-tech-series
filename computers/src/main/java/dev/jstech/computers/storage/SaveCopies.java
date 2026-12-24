/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.storage;

import com.mojang.logging.LogUtils;
import dev.jstech.core.persistence.SaveFiles;
import dev.jstech.core.persistence.SaveLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.server.level.ServerLevel;
import org.slf4j.Logger;

/**
 * The copies kept of a world's saved files another version of the mod wrote, before this one writes over them. One a
 * newer version wrote is kept as {@link SaveFiles} keeps it; one an older version wrote is kept too, since that
 * version, put back, would read this one's file and save it again without what it does not know. With the copy the
 * world can go back to what it was.
 */
public final class SaveCopies {

    private static final Logger LOGGER = LogUtils.getLogger();

    private SaveCopies() {
    }

    /** Where the copy of {@code name} as version {@code version} of its layout, an older one, left it is kept. */
    public static Path olderCopy(final ServerLevel level, final String name, final int version) {
        final Path saved = SaveFiles.file(level, name);
        return saved.resolveSibling(name + ".older-v" + version + ".dat");
    }

    /**
     * Keeps a copy of {@code name}, found saved in version {@code found} of {@code layout}, when that is not today's.
     * Made once: a copy already there is the one to keep.
     */
    public static void keep(final ServerLevel level, final String name, final SaveLayout layout, final int found) {
        if (layout.isNewer(found)) {
            SaveFiles.keepNewerCopy(level, name, found);
            return;
        }
        final Path saved = SaveFiles.file(level, name);
        final Path copy = olderCopy(level, name, found);
        if (found == layout.version() || Files.exists(copy) || !Files.isRegularFile(saved)) {
            return;
        }
        try {
            Files.copy(saved, copy);
            LOGGER.info("{} was saved by an older version of the mod; the file as that version left it is kept as {}",
                    saved.getFileName(), copy.getFileName());
        } catch (final IOException cannotCopy) {
            LOGGER.error("{} was saved by an older version of the mod and could not be copied aside before it is "
                    + "saved again: {}", saved.getFileName(), cannotCopy.getMessage());
        }
    }
}
