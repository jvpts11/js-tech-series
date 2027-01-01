/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.jstech.core.client.instancing.Instancing;
import dev.jstech.core.model.DrawingSettings;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Drawing under a shader pack from shapes the Core keeps on the graphics card, with the pack's own programs: whether it
 * may be done now, for which block entities, and the drawing itself.
 *
 * <p>A pack works out all it tells its program anew each time it is told to draw, which for a hall of machines costs
 * more than the drawing. So the shapes of what the player sees wait until every block entity has been gone through, and
 * those painted alike are then drawn one after another, the program told once for all of them. That takes them to stand
 * from one place, {@link #origin}, which stays while the player moves about it. For the pack's shadows, which leave no
 * such moment, each is drawn as it comes.
 */
final class PackShapes {

    /* What waits to be drawn, by the way it is drawn. */
    private static final Map<RenderType, List<Waiting>> WAITING = new LinkedHashMap<>();
    /* How far the place a thing is drawn at may be from its place in the world, for the numbers' own roughness. */
    private static final float NEAR = 1.0E-2F;
    private static final float SAME = 1.0E-4F;
    /* How far the player may go from the place shapes stand from: past it their numbers would grow too coarse. */
    private static final int REACH = 512;

    private static BlockPos origin = BlockPos.ZERO;

    private PackShapes() {
    }

    /** Whether things are drawn so now: under a pack, while the player leaves drawing together on. */
    static boolean wanted() {
        return PackPhase.known() && DrawingSettings.instancing();
    }

    /**
     * Whether {@code entity}, whose block {@code poses} stands on, is drawn in the world as it is there: not in a
     * screen or a ghost, nor aboard a moving structure, nor being broken, which is drawn alone, with its cracks. Only
     * the game's own list of what is being broken tells: under a pack everything is drawn into wrappers of the shader
     * mod's.
     */
    static boolean takes(final BlockEntity entity, final PoseStack poses) {
        final Minecraft game = Minecraft.getInstance();
        final BlockPos pos = entity.getBlockPos();
        return wanted() && entity.getLevel() == game.level && inWorld(poses.last().pose(), pos)
                && !game.levelRenderer.destructionProgress.containsKey(pos.asLong());
    }

    /** The place new shapes stand from: every corner of theirs is laid as far from it as it is in the world. */
    static BlockPos origin() {
        return origin;
    }

    /** Moves the place shapes stand from after a player who has gone far from it. Each frame, before any is drawn. */
    static void settle() {
        final BlockPos camera = Minecraft.getInstance().gameRenderer.getMainCamera().getBlockPosition();
        if (camera.distManhattan(origin) > REACH) {
            origin = camera.immutable();
        }
    }

    /** Draws {@code shapes}, each the way its faces are drawn, laid from {@code from}, with the others or at once. */
    static void draw(final Map<RenderType, VertexBuffer> shapes, final BlockPos from) {
        if (Instancing.shadowPass()) {
            PackPhase.blockEntities(() -> shapes.forEach((type, shape) -> run(type, List.of(new Waiting(shape,
                    from)))));
            return;
        }
        shapes.forEach((type, shape) -> WAITING.computeIfAbsent(type, key -> new ArrayList<>())
                .add(new Waiting(shape, from)));
    }

    /** Draws what waits. Once every block entity of the frame has been gone through. */
    static void flush() {
        if (WAITING.isEmpty()) {
            return;
        }
        PackPhase.blockEntities(() -> WAITING.forEach(PackShapes::run));
        WAITING.clear();
    }

    /* Draws shapes painted one way, the program told of them once for all that stand from one place. */
    private static void run(final RenderType type, final List<Waiting> shapes) {
        type.setupRenderState();
        final ShaderInstance shader = Objects.requireNonNull(RenderSystem.getShader());
        BlockPos told = null;
        for (final Waiting waiting : shapes) {
            if (waiting.shape().isInvalid()) {
                continue;
            }
            if (!waiting.from().equals(told)) {
                if (told != null) {
                    shader.clear();
                }
                told = waiting.from();
                shader.setDefaultUniforms(VertexFormat.Mode.QUADS, standing(told), RenderSystem.getProjectionMatrix(),
                        Minecraft.getInstance().getWindow());
                shader.apply();
            }
            waiting.shape().bind();
            waiting.shape().draw();
        }
        if (told != null) {
            shader.clear();
        }
        VertexBuffer.unbind();
        type.clearRenderState();
    }

    /* The view, from {@code from}. */
    private static Matrix4f standing(final BlockPos from) {
        final Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return new Matrix4f(RenderSystem.getModelViewMatrix()).translate((float) (from.getX() - camera.x),
                (float) (from.getY() - camera.y), (float) (from.getZ() - camera.z));
    }

    /* Whether the pose stands where the block at {@code pos} is from the camera, unturned: the world being drawn. */
    private static boolean inWorld(final Matrix4f pose, final BlockPos pos) {
        final Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return Math.abs(pose.m00() - 1) < SAME && Math.abs(pose.m11() - 1) < SAME && Math.abs(pose.m22() - 1) < SAME
                && Math.abs(pose.m30() - (pos.getX() - camera.x)) < NEAR
                && Math.abs(pose.m31() - (pos.getY() - camera.y)) < NEAR
                && Math.abs(pose.m32() - (pos.getZ() - camera.z)) < NEAR;
    }

    /* A shape to be drawn, and the place it is laid from. */
    private record Waiting(VertexBuffer shape, BlockPos from) {
    }
}
