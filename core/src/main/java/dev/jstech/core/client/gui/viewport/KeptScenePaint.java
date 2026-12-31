/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.gui.viewport.LayerView;
import net.minecraft.client.renderer.MultiBufferSource;
import org.jetbrains.annotations.ApiStatus;

/**
 * Paints one 3D view's scene into the world frame after frame, keeping between them what it made: the meshes of the
 * blocks' models and the block entities drawn by their renderers. For a scene of real blocks, which {@link ScenePaint}
 * would make anew at every frame. Whoever makes one closes it.
 */
@ApiStatus.Experimental
public final class KeptScenePaint implements AutoCloseable {

    private final ViewportPainter painter = new ViewportPainter();

    /** Paints {@code scene} in {@code look}, its layers as {@code layers} says, at {@code seconds} on the clock. */
    public void paint(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final ViewportScene scene,
                      final ViewportLook look, final LayerView layers, final double seconds) {
        this.painter.set(scene, look, layers, null, seconds);
        this.painter.paint(pose, buffers);
    }

    @Override
    public void close() {
        this.painter.close();
    }
}
