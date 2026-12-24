/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.logging.LogUtils;
import com.simibubi.create.content.schematics.SchematicItem;
import com.simibubi.create.foundation.utility.CreatePaths;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/**
 * Create's schematics, made only when Create is installed: a schematic's file written where Create's Schematic Table
 * puts an uploaded one, under its owner's name, and the Schematic item Create itself makes for it.
 */
final class CreateSchematics implements ISchematics {

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public boolean keep(final ServerLevel level, final String owner, final String file, final CompoundTag tag) {
        final Path uploads = CreatePaths.UPLOADED_SCHEMATICS_DIR.normalize();
        final Path folder = uploads.resolve(owner).normalize();
        final Path into = folder.resolve(file).normalize();
        // A name that would climb out of the owner's folder is refused, as Create refuses such an upload.
        if (!uploads.equals(folder.getParent()) || !folder.equals(into.getParent())) {
            return false;
        }
        try {
            Files.createDirectories(folder);
            NbtIo.writeCompressed(tag, into);
        } catch (final IOException e) {
            LOGGER.warn("AutodeckCAD could not keep the schematic {} for {}", file, owner, e);
            return false;
        }
        makeRoom(folder, into);
        return true;
    }

    @Override
    public ItemStack item(final Level level, final String file, final String owner) {
        return SchematicItem.create(level, file, owner);
    }

    /*
     * Lets the oldest schematics of the owner whose folder is {@code folder} go past as many as Create's own table
     * keeps for a player, {@code kept} just written always staying, so printing one drawing after another never fills
     * the server's disk. A file that cannot be let go now is with the next one printed.
     */
    private static void makeRoom(final Path folder, final Path kept) {
        final int most = AllConfigs.server().schematics.maxSchematics.get();
        try (Stream<Path> files = Files.list(folder)) {
            final List<Path> others = files.filter(file -> Files.isRegularFile(file) && !file.equals(kept))
                    .sorted(Comparator.comparingLong(file -> file.toFile().lastModified())).toList();
            for (int i = 0; i <= others.size() - most; i++) {
                Files.deleteIfExists(others.get(i));
            }
        } catch (final IOException | UncheckedIOException e) {
            LOGGER.warn("AutodeckCAD could not let the oldest schematics in {} go", folder, e);
        }
    }
}
