/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.MonitorBlockEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/**
 * The monitors a notebook drives through its dock, as the player's game knows them: those linked to it within its
 * peripheral cables' reach, nearest first. Read from the chunks round it, as a dock's window asks once a second.
 */
public final class NotebookDisplays {

    private NotebookDisplays() {
    }

    /** The monitors linked to the notebook at {@code notebook}, within {@code reach} blocks, nearest first. */
    public static List<MonitorBlockEntity> linked(final Level level, final BlockPos notebook, final int reach) {
        final List<MonitorBlockEntity> found = new ArrayList<>();
        for (int cx = SectionPos.blockToSectionCoord(notebook.getX() - reach);
             cx <= SectionPos.blockToSectionCoord(notebook.getX() + reach); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(notebook.getZ() - reach);
                 cz <= SectionPos.blockToSectionCoord(notebook.getZ() + reach); cz++) {
                if (!(level.getChunk(cx, cz, ChunkStatus.FULL, false) instanceof LevelChunk chunk)) {
                    continue;
                }
                for (final BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (entity instanceof MonitorBlockEntity monitor && notebook.equals(monitor.ownerPos())) {
                        found.add(monitor);
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(m -> m.getBlockPos().distSqr(notebook)));
        return found;
    }
}
