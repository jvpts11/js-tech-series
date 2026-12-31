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
import dev.jstech.core.log.CoreLogs;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.slf4j.Logger;

/**
 * What stands in a 3D view's cells beyond the blocks the game draws from a model alone: the block entities of those
 * drawn by a renderer, a computer, a chest, a machine of any mod, made for the view and holding what the scene says
 * they hold; and each block's own outline, so a monitor is framed as the monitor it is and not as a whole cube. Both
 * are made once for the scene's cells and again only when those change.
 *
 * <p>A block entity made here is given the world the player is in, since many renderers ask it for the time, and is
 * never added to that world.
 */
final class ViewportBodies {

    private final Map<BlockPos, BlockEntity> bodies = new HashMap<>();
    private final Long2ObjectMap<List<AABB>> outlines = new Long2ObjectOpenHashMap<>();
    private @Nullable ViewportScene madeOf;
    private int madeFor;
    private @Nullable LayerView outlinedWith;

    private static final Logger LOGGER = CoreLogs.INTERFACE.logger();
    private static final List<AABB> WHOLE = List.of(new AABB(0, 0, 0, 1, 1, 1));

    /**
     * Makes the block entities of {@code scene}'s cells, unless they were already made for the cells as they are, and
     * forgets the outlines read with other layers shown, since a block of a layer peeled away reads as air.
     */
    void ensure(final ViewportScene scene, final LayerView layers) {
        if (!layers.equals(this.outlinedWith)) {
            this.outlinedWith = layers;
            this.outlines.clear();
        }
        if (this.madeOf == scene && this.madeFor == scene.cellRevision()) {
            return;
        }
        this.madeOf = scene;
        this.madeFor = scene.cellRevision();
        this.bodies.clear();
        this.outlines.clear();
        final Minecraft game = Minecraft.getInstance();
        if (game.level == null) {
            return;
        }
        for (final Long2ObjectMap.Entry<ViewportScene.Cell> entry : scene.cells().long2ObjectEntrySet()) {
            final ViewportScene.Cell cell = entry.getValue();
            if (cell.look() == CellLook.MUST_BE_EMPTY || cell.look() == CellLook.UNKNOWN
                    || !(cell.state().getBlock() instanceof EntityBlock maker)) {
                continue;
            }
            final BlockPos pos = BlockPos.of(entry.getLongKey());
            try {
                final BlockEntity body = maker.newBlockEntity(pos, cell.state());
                if (body != null && game.getBlockEntityRenderDispatcher().getRenderer(body) != null) {
                    body.setLevel(game.level);
                    load(body, cell.data(), game.level.registryAccess());
                    this.bodies.put(pos, body);
                }
            } catch (final RuntimeException e) {
                // A block of any mod may refuse to stand outside a world: it is then shown as its outline.
                LOGGER.warn("A 3D view could not make the block entity of {}", cell.state(), e);
            }
        }
    }

    /** Whether the block at {@code pos} is drawn by its renderer. */
    boolean draws(final BlockPos pos) {
        return this.bodies.containsKey(pos);
    }

    /** Draws those of {@code shown} that have a renderer, in full light; one that fails is shown as its outline after. */
    void draw(final List<BlockPos> shown, final PoseStack pose, final MultiBufferSource buffers) {
        for (final BlockPos pos : shown) {
            final BlockEntity body = this.bodies.get(pos);
            final BlockEntityRenderer<BlockEntity> renderer = body == null ? null
                    : Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(body);
            if (renderer == null) {
                continue;
            }
            pose.pushPose();
            pose.translate(pos.getX(), pos.getY(), pos.getZ());
            try {
                renderer.render(body, 0.0F, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            } catch (final RuntimeException e) {
                LOGGER.warn("A 3D view could not draw {}", body.getBlockState(), e);
                this.bodies.remove(pos);
            }
            pose.popPose();
        }
    }

    /** The boxes the block at {@code pos} is made of, within its cell or past it, from the cell's own corner. */
    List<AABB> outline(final ViewportLevel level, final BlockPos pos) {
        return this.outlines.computeIfAbsent(pos.asLong(), key -> outlineOf(level, pos));
    }

    /** Whether the block at {@code pos} fills its cell. */
    boolean fills(final ViewportLevel level, final BlockPos pos) {
        return this.outline(level, pos) == WHOLE;
    }

    private static List<AABB> outlineOf(final ViewportLevel level, final BlockPos pos) {
        final BlockState state = level.getBlockState(pos);
        try {
            final VoxelShape shape = state.getShape(level, pos);
            return shape.isEmpty() || Block.isShapeFullBlock(shape) ? WHOLE : new ArrayList<>(shape.toAabbs());
        } catch (final RuntimeException e) {
            LOGGER.warn("A 3D view could not read the shape of {}", state, e);
            return WHOLE;
        }
    }

    /*
     * Gives a block entity what its cell says it holds, read both as what the block keeps and as what a server sends a
     * client about it, since many renderers draw from the second.
     */
    private static void load(final BlockEntity body, @Nullable final CompoundTag data,
                             final HolderLookup.Provider registries) {
        if (data != null && !data.isEmpty()) {
            body.loadWithComponents(data, registries);
            body.handleUpdateTag(data, registries);
        }
    }
}
