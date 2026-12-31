/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.monitor.HoloMapLayout;
import dev.jstech.core.bigblock.IBigBlock;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.KeptScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.LayerView;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * One kind of machine as a hologram stands it: the block it is in the world, a whole cabinet for one of several blocks,
 * turned to whoever stands before the plinth. Made once and drawn wherever a machine of the kind stands, a large one
 * larger than a small one but by less than it is, so that both can be read.
 */
final class HoloMachine implements AutoCloseable {

    private final ViewportScene scene = new ViewportScene();
    private final KeptScenePaint paint = new KeptScenePaint();
    /* The low corner of the blocks it takes, and how many it takes across, in height and in depth. */
    private final int[] low = {0, 0, 0};
    private final int[] span = {1, 1, 1};

    /* A machine's front in the volume: a plinth looks away from whoever stands before it, and so does its volume. */
    private static final Direction FRONT = Direction.NORTH;

    HoloMachine(final BlockState state, final boolean off) {
        final BlockState turned = state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, FRONT) : state;
        this.scene.put(0, 0, 0, turned, off ? CellLook.GHOST : CellLook.NORMAL);
        if (state.getBlock() instanceof IBigBlock cabinet) {
            final int[] high = {0, 0, 0};
            for (final BlockPos part : cabinet.footprint(BlockPos.ZERO, FRONT)) {
                final int[] at = {part.getX(), part.getY(), part.getZ()};
                for (int axis = 0; axis < at.length; axis++) {
                    this.low[axis] = Math.min(this.low[axis], at[axis]);
                    high[axis] = Math.max(high[axis], at[axis]);
                }
            }
            for (int axis = 0; axis < high.length; axis++) {
                this.span[axis] = high[axis] - this.low[axis] + 1;
            }
        }
    }

    /** What a unit of the volume holds of it: how much smaller than itself it is drawn. */
    double scale() {
        final int most = Math.max(this.span[0], Math.max(this.span[1], this.span[2]));
        return HoloMapLayout.size(most) / most;
    }

    /** How wide it is drawn, in the volume's units. */
    double wide() {
        return this.span[0] * this.scale();
    }

    double tall() {
        return this.span[1] * this.scale();
    }

    double deep() {
        return this.span[2] * this.scale();
    }

    /** Draws it with the middle of its foot at ({@code x}, {@code y}, {@code z}) and {@code larger} than it stands. */
    void draw(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final ViewportLook look,
              final double x, final double y, final double z, final double larger, final double seconds) {
        final float scale = (float) (this.scale() * larger);
        pose.pushPose();
        pose.translate(x, y, z);
        pose.scale(scale, scale, scale);
        pose.translate(-this.low[0] - this.span[0] / 2.0, -this.low[1], -this.low[2] - this.span[2] / 2.0);
        this.paint.paint(pose, buffers, this.scene, look, LayerView.ALL, seconds);
        pose.popPose();
    }

    @Override
    public void close() {
        this.paint.close();
    }
}
