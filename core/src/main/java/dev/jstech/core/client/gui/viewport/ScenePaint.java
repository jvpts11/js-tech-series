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
 * Paints a 3D view's scene straight into the world, as a block entity's renderer draws: a holographic monitor's volume,
 * a projector's guide. The same scene model and the same painter as a view in a window, so what a window shows and what
 * stands in the world are drawn alike; only a look that keeps no meshes (flat, wireframe, hologram) is meant for it,
 * and a scene of real blocks is for {@link KeptScenePaint}.
 */
@ApiStatus.Experimental
public final class ScenePaint {

    private ScenePaint() {
    }

    /** Paints {@code scene} in {@code look}, its layers as {@code layers} says, at {@code seconds} on the clock. */
    public static void paint(final PoseStack pose, final MultiBufferSource.BufferSource buffers,
                             final ViewportScene scene, final ViewportLook look, final LayerView layers,
                             final double seconds) {
        try (ViewportPainter painter = new ViewportPainter()) {
            painter.set(scene, look, layers, null, seconds);
            painter.paint(pose, buffers);
        }
    }
}
