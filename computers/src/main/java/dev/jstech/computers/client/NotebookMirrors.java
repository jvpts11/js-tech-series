/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.Notebooks;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.notebook.NotebookMirrorPayload;
import dev.jstech.computers.notebook.NotebookModel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The client's picture of the notebooks its player carries, kept as the server tells it: the machine a carried
 * notebook's desktop reads, as a desk computer's reads its block.
 */
public final class NotebookMirrors {

    private NotebookMirrors() {
    }

    /** Takes in what the server says a notebook {@code player} carries is now. */
    public static void accept(final NotebookMirrorPayload payload, final Player player) {
        final NotebookModel model = NotebookCatalogue.byId(payload.model()).orElse(null);
        if (model == null) {
            return;
        }
        final Level level = player.level();
        NotebookBlockEntity mirror = NotebookMachines.mirror(new NotebookId(payload.notebook()));
        if (mirror == null || mirror.getLevel() != level || mirror.model() != model) {
            mirror = NotebookBlockEntity.carried(Notebooks.block(model).defaultBlockState(), level);
        }
        mirror.handleUpdateTag(payload.state(), level.registryAccess());
        mirror.carriedBy(player);
        NotebookMachines.mirrored(mirror);
    }
}
