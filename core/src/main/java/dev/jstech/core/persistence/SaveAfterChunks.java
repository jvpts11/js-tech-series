/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * Saved data written while a dimension is being saved is written again once it is. The game writes a dimension's saved
 * data first and its chunks after: what a block entity, an entity or a save listener puts into saved data as the
 * dimension is saved would wait for the next save, and a world closed at once would lose it. So once a dimension is
 * saved its saved data is written again, and the overworld's, where the stores of a whole save live. Only what changed
 * since is written.
 */
public final class SaveAfterChunks {

    private SaveAfterChunks() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        // Last, after every other listener that writes something down as the dimension is saved.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LevelEvent.Save.class, SaveAfterChunks::onSave);
    }

    private static void onSave(final LevelEvent.Save event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        level.getDataStorage().save();
        final ServerLevel overworld = level.getServer().overworld();
        if (overworld != level) {
            overworld.getDataStorage().save();
        }
    }
}
