/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.viewport;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

/**
 * The blocks of a 3D view drawn whole and textured, built once into buffers on the graphics card and after that only
 * drawn, so a drawing of a whole building turns under the pointer as smoothly as a single block. Built again only
 * when a cell or the layers shown change; the translucent ones are left out, drawn afresh each time so they stay
 * sorted however the view is turned.
 */
final class ViewportMeshes implements AutoCloseable {

    private final Map<RenderType, VertexBuffer> meshes = new LinkedHashMap<>();
    private List<BlockPos> sortedLater = List.of();
    private long builtFor = Long.MIN_VALUE;

    /** What every block's random choice of model is made with, so a view looks the same each time it is drawn. */
    private static final long SEED = 42L;

    /** Builds the meshes of {@code placed} for {@code key}, unless they were already built for it. */
    void ensure(final long key, final ViewportLevel level, final List<BlockPos> placed) {
        if (this.builtFor == key) {
            return;
        }
        this.close();
        final Map<RenderType, ByteBufferBuilder> memory = new LinkedHashMap<>();
        final Map<RenderType, BufferBuilder> builders = new LinkedHashMap<>();
        try {
            this.sortedLater = List.copyOf(blocks(level, placed, new PoseStack(), type -> builders.computeIfAbsent(type,
                    kind -> {
                        final ByteBufferBuilder bytes = new ByteBufferBuilder(kind.bufferSize());
                        memory.put(kind, bytes);
                        return new BufferBuilder(bytes, kind.mode(), kind.format());
                    }), type -> !type.sortOnUpload));
            builders.forEach((type, builder) -> {
                final MeshData mesh = builder.build();
                if (mesh != null) {
                    final VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    buffer.bind();
                    buffer.upload(mesh);
                    VertexBuffer.unbind();
                    this.meshes.put(type, buffer);
                }
            });
        } finally {
            memory.values().forEach(ByteBufferBuilder::close);
        }
        this.builtFor = key;
    }

    /** Draws the kept meshes, seen through {@code pose}, then the translucent blocks afresh into {@code into}. */
    void draw(final PoseStack pose, final ViewportLevel level, final Function<RenderType, VertexConsumer> into) {
        final Matrix4f seen = new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose());
        this.meshes.forEach((type, mesh) -> {
            type.setupRenderState();
            mesh.bind();
            mesh.drawWithShader(seen, RenderSystem.getProjectionMatrix(), RenderSystem.getShader());
            VertexBuffer.unbind();
            type.clearRenderState();
        });
        blocks(level, this.sortedLater, pose, into, type -> type.sortOnUpload);
    }

    @Override
    public void close() {
        this.meshes.values().forEach(VertexBuffer::close);
        this.meshes.clear();
        this.sortedLater = List.of();
        this.builtFor = Long.MIN_VALUE;
    }

    /**
     * The models of the blocks at {@code placed}, in each kind of layer {@code which} takes, shaded by the blocks round
     * them: into the buffer {@code into} gives for each kind. The places with a layer left out are given back.
     */
    static List<BlockPos> blocks(final ViewportLevel level, final List<BlockPos> placed, final PoseStack pose,
                                 final Function<RenderType, VertexConsumer> into, final Predicate<RenderType> which) {
        final List<BlockPos> left = new ArrayList<>();
        final BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        final RandomSource random = RandomSource.create();
        for (final BlockPos pos : placed) {
            final BlockState state = level.getBlockState(pos);
            if (state.getRenderShape() != RenderShape.MODEL) {
                continue;
            }
            final BakedModel model = dispatcher.getBlockModel(state);
            final ModelData data = model.getModelData(level, pos, state, ModelData.EMPTY);
            pose.pushPose();
            pose.translate(pos.getX(), pos.getY(), pos.getZ());
            random.setSeed(SEED);
            boolean skipped = false;
            for (final RenderType type : model.getRenderTypes(state, random, data)) {
                if (!which.test(type)) {
                    skipped = true;
                    continue;
                }
                random.setSeed(SEED);
                dispatcher.renderBatched(state, pos, level, pose, into.apply(type), true, random, data, type);
            }
            pose.popPose();
            if (skipped) {
                left.add(pos);
            }
        }
        return left;
    }
}
