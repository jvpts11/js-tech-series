/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.connect;

import com.mojang.logging.LogUtils;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A block model's faces as the Core reads them to see which textures it draws, outside any level and with no data of
 * its block. A model of another mod that cannot be read so, as Create's copycat blocks, which draw only what they copy
 * and have nothing to copy here, reads as drawing nothing: it is left as it is, never the end of the game's reload.
 */
final class ModelFaces {

    private static final Logger LOGGER = LogUtils.getLogger();
    /* The blocks whose model was said to be unreadable; models are read on the reload's own threads. */
    private static final Set<Block> TOLD = ConcurrentHashMap.newKeySet();

    private ModelFaces() {
    }

    /** The faces {@code model} draws of {@code state} on {@code side}, or none when it cannot say so here. */
    static List<BakedQuad> of(final BakedModel model, final BlockState state, final @Nullable Direction side,
                              final RandomSource random) {
        try {
            return model.getQuads(state, side, random, ModelData.EMPTY, null);
        } catch (final RuntimeException unreadable) {
            // Said once of a block: asked of every side of every state of it, a pack of mods wrote thousands of lines.
            if (TOLD.add(state.getBlock())) {
                LOGGER.debug("The model of {} draws nothing the Core can read outside a level: {}", state, unreadable
                        .toString());
            }
            return List.of();
        }
    }
}
