/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.glasses;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/**
 * Where a point of the world is on the screen this frame, for what the augmented reality glasses write over it: the
 * world's own view, kept as it was last drawn.
 */
final class ScreenPoints {

    private final Matrix4f view = new Matrix4f();
    private Vec3 eye = Vec3.ZERO;
    private boolean known;

    /* A point nearer the eye than this, or behind it, is nowhere on the screen. */
    private static final float NEAR = 0.05F;

    /** The world was drawn through {@code camera} by {@code modelView} and the projection now set. */
    void drawn(final Camera camera, final Matrix4f modelView) {
        view.set(RenderSystem.getProjectionMatrix()).mul(modelView);
        eye = camera.getPosition();
        known = true;
    }

    /** Where {@code point} is, in the GUI's pixels across and down, or null when it is behind the eye. */
    @Nullable
    double[] of(final Vec3 point) {
        if (!known) {
            return null;
        }
        final Vector4f clip = new Vector4f((float) (point.x - eye.x), (float) (point.y - eye.y),
                (float) (point.z - eye.z), 1.0F).mul(view);
        if (clip.w() < NEAR) {
            return null;
        }
        final Minecraft minecraft = Minecraft.getInstance();
        final double across = (clip.x() / clip.w() + 1.0) / 2.0 * minecraft.getWindow().getGuiScaledWidth();
        final double down = (1.0 - clip.y() / clip.w()) / 2.0 * minecraft.getWindow().getGuiScaledHeight();
        return new double[] {across, down};
    }
}
