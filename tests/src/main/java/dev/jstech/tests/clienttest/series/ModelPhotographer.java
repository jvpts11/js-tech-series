/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.series;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.api.client.GpuSurface;
import dev.jstech.core.client.model.kit.SceneRenderer;
import java.util.Collection;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Vector3f;

/**
 * Takes a picture of what stands at some places of the player's world, by itself, in full light and with nothing behind
 * it: the blocks' own models and their block entities through their renderers, as the game draws both. Seen from the
 * north and above, three quarters on, as large as the picture holds.
 */
final class ModelPhotographer implements BlockAndTintGetter, SceneRenderer.IScenePainter {

    private final ClientLevel level;
    private final Set<BlockPos> places;

    /** A picture's side, in pixels. */
    static final int SIDE = 640;
    private static final int FULL = 15;
    private static final long SEED = 42L;
    private static final float YAW = 215.0F;
    private static final float PITCH = 27.0F;
    /* How much of the picture the places' own box fills: a model may reach out of its blocks. */
    private static final float FILLS = 0.8F;

    private ModelPhotographer(final ClientLevel level, final Collection<BlockPos> places) {
        this.level = level;
        this.places = Set.copyOf(places);
    }

    /** The picture of what stands at {@code places}, which whoever asks closes. On the thread that draws. */
    static NativeImage of(final ClientLevel level, final Collection<BlockPos> places) {
        final ModelPhotographer painter = new ModelPhotographer(level, places);
        final GpuSurface surface = new GpuSurface(SIDE, SIDE);
        try {
            SceneRenderer.draw(surface, painter.view(), painter);
            final NativeImage image = new NativeImage(SIDE, SIDE, false);
            surface.target().bindRead();
            image.downloadTexture(0, false);
            surface.target().unbindRead();
            image.flipY();
            return image;
        } finally {
            surface.close();
        }
    }

    @Override
    public void paint(final PoseStack pose, final MultiBufferSource.BufferSource buffers) {
        final BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        final RandomSource random = RandomSource.create();
        for (final BlockPos pos : this.places) {
            final BlockState state = this.getBlockState(pos);
            pose.pushPose();
            pose.translate(pos.getX(), pos.getY(), pos.getZ());
            final BlockEntity entity = this.getBlockEntity(pos);
            if (state.getRenderShape() == RenderShape.MODEL) {
                final BakedModel model = dispatcher.getBlockModel(state);
                final ModelData data = model.getModelData(this, pos, state,
                        entity == null ? ModelData.EMPTY : entity.getModelData());
                random.setSeed(SEED);
                for (final RenderType type : model.getRenderTypes(state, random, data)) {
                    random.setSeed(SEED);
                    dispatcher.renderBatched(state, pos, this, pose, buffers.getBuffer(type), true, random, data,
                            type);
                }
            }
            if (entity != null) {
                draw(entity, pose, buffers);
            }
            pose.popPose();
        }
    }

    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.places.contains(pos) ? this.level.getBlockEntity(pos) : null;
    }

    @Override
    public BlockState getBlockState(final BlockPos pos) {
        return this.places.contains(pos) ? this.level.getBlockState(pos) : Blocks.AIR.defaultBlockState();
    }

    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public float getShade(final Direction direction, final boolean shade) {
        return this.level.getShade(direction, shade);
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.level.getLightEngine();
    }

    @Override
    public int getBrightness(final LightLayer layer, final BlockPos pos) {
        return FULL;
    }

    @Override
    public int getRawBrightness(final BlockPos pos, final int darkened) {
        return FULL;
    }

    @Override
    public int getBlockTint(final BlockPos pos, final ColorResolver resolver) {
        return this.level.getBlockTint(pos, resolver);
    }

    @Override
    public int getHeight() {
        return this.level.getHeight();
    }

    @Override
    public int getMinBuildHeight() {
        return this.level.getMinBuildHeight();
    }

    /* The places' box at the middle of the picture, as large as {@link #FILLS} of it. */
    private SceneRenderer.View view() {
        final BlockPos first = this.places.iterator().next();
        final BlockPos.MutableBlockPos low = first.mutable();
        final BlockPos.MutableBlockPos high = first.mutable();
        for (final BlockPos pos : this.places) {
            low.set(Math.min(low.getX(), pos.getX()), Math.min(low.getY(), pos.getY()),
                    Math.min(low.getZ(), pos.getZ()));
            high.set(Math.max(high.getX(), pos.getX()), Math.max(high.getY(), pos.getY()),
                    Math.max(high.getZ(), pos.getZ()));
        }
        final double[] middle = {(low.getX() + high.getX() + 1) / 2.0, (low.getY() + high.getY() + 1) / 2.0,
            (low.getZ() + high.getZ() + 1) / 2.0};
        final SceneRenderer.View one = SceneRenderer.View.of(middle, YAW, PITCH, 1.0F);
        float reach = 0.0F;
        for (int corner = 0; corner < 8; corner++) {
            final Vector3f at = SceneRenderer.project(one, 0, 0, (corner & 1) == 0 ? low.getX() : high.getX() + 1,
                    (corner & 2) == 0 ? low.getY() : high.getY() + 1, (corner & 4) == 0 ? low.getZ()
                            : high.getZ() + 1, new Vector3f());
            reach = Math.max(reach, Math.max(Math.abs(at.x()), Math.abs(at.y())));
        }
        return SceneRenderer.View.of(middle, YAW, PITCH, SIDE * FILLS / (2.0F * reach));
    }

    private static void draw(final BlockEntity entity, final PoseStack pose, final MultiBufferSource buffers) {
        final BlockEntityRenderer<BlockEntity> renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher()
                .getRenderer(entity);
        if (renderer != null) {
            renderer.render(entity, 0.0F, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
    }
}
