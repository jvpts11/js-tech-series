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
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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
        final Path folder = CreatePaths.UPLOADED_SCHEMATICS_DIR.resolve(owner).normalize();
        final Path into = folder.resolve(file).normalize();
        // A name that would climb out of the owner's folder is refused, as Create refuses such an upload.
        if (!into.startsWith(CreatePaths.UPLOADED_SCHEMATICS_DIR.normalize()) || !into.startsWith(folder)) {
            return false;
        }
        try {
            Files.createDirectories(folder);
            NbtIo.writeCompressed(tag, into);
            return true;
        } catch (final IOException e) {
            LOGGER.warn("AutodeckCAD could not keep the schematic {} for {}", file, owner, e);
            return false;
        }
    }

    @Override
    public ItemStack item(final Level level, final String file, final String owner) {
        return SchematicItem.create(level, file, owner);
    }
}
