/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.blockentity.NotebookDockBlockEntity;
import dev.jstech.core.client.model.kit.KitAnimations;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.content.GeoLook;
import dev.jstech.core.model.ModelDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Draws a notebook dock as its own model (computers/docs/design/peripherals.md): standing empty, and under a notebook
 * set on it, where the notebook's renderer asks for it.
 */
public final class NotebookDockRenderer {

    private NotebookDockRenderer() {
    }

    /** The renderer of the docks standing empty. */
    public static BlockEntityRenderer<NotebookDockBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<NotebookDockBlockEntity>look(ComputingLooks.NOTEBOOK_DOCK).build();
    }

    /**
     * Draws {@code dock}'s model for {@code holder}, a notebook standing on it, where the pose stands now: the
     * notebook's placed frame, its block's corner.
     */
    public static void drawUnder(final BlockEntity holder, final NotebookDock dock, final PoseStack poses,
                                 final MultiBufferSource buffers, final int light, final int overlay) {
        final GeoLook<NotebookDockBlockEntity> look = ComputingLooks.NOTEBOOK_DOCK;
        KitModels.look(look.modelFile(dock.path()), look.textureFile(dock.path()), look.animationFile())
                .ifPresent(model -> KitRenderer.draw(KitAnimations.part(holder, "dock", model),
                        ModelDefinition.Variant.NONE, holder, poses, buffers, light, overlay, null, holder.getLevel(),
                        true));
    }
}
