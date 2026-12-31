/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import dev.jstech.core.gui.viewport.LayerView;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LightChunk;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;

/**
 * A 3D view's scene as the game's block drawing reads a world: the blocks of the cells shown, in full light under an
 * ordinary sky, so a block's model hides the faces it shares with its neighbours and shades its sides as the world
 * does. It holds no block entities: those a renderer draws are the view's own ({@link ViewportBodies}).
 */
final class ViewportLevel implements BlockAndTintGetter {

    private final ViewportScene scene;
    private final LayerView layers;
    private final LevelLightEngine light;

    private static final int FULL = 15;
    private static final int NO_TINT = -1;

    ViewportLevel(final ViewportScene scene, final LayerView layers) {
        this.scene = scene;
        this.layers = layers;
        this.light = new LevelLightEngine(new NoChunks(this), false, false);
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(final BlockPos pos) {
        final ViewportScene.Cell cell = this.scene.cell(pos.getX(), pos.getY(), pos.getZ());
        if (cell == null || cell.look() == CellLook.MUST_BE_EMPTY || cell.look() == CellLook.UNKNOWN
                || this.layers.show(pos.getY()) == LayerView.Show.HIDDEN) {
            return Blocks.AIR.defaultBlockState();
        }
        return cell.state();
    }

    @Override
    public FluidState getFluidState(final BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public float getShade(final Direction direction, final boolean shade) {
        return shade ? shadeOf(direction) : 1.0F;
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.light;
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
        final Minecraft game = Minecraft.getInstance();
        if (game.level == null) {
            return NO_TINT;
        }
        final Biome plains = game.level.registryAccess().registryOrThrow(Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS).value();
        return resolver.getColor(plains, pos.getX(), pos.getZ());
    }

    @Override
    public int getHeight() {
        return 4096;
    }

    @Override
    public int getMinBuildHeight() {
        return -2048;
    }

    /** The shading the game gives each side of a block under an ordinary sky. */
    static float shadeOf(final Direction direction) {
        return switch (direction) {
            case DOWN -> 0.5F;
            case UP -> 1.0F;
            case NORTH, SOUTH -> 0.8F;
            case WEST, EAST -> 0.6F;
        };
    }

    /** The chunks the light engine is handed: none, since a view keeps no light of its own. */
    private record NoChunks(BlockGetter level) implements LightChunkGetter {

        @Nullable
        @Override
        public LightChunk getChunkForLighting(final int x, final int z) {
            return null;
        }

        @Override
        public BlockGetter getLevel() {
            return this.level;
        }

        @Override
        public void onLightUpdate(final LightLayer layer, final SectionPos pos) {
            // A view's light never changes.
        }
    }
}
