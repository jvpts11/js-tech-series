/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.glasses;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.glasses.GlassesViewPayload.BusMove;
import dev.jstech.core.cable.BundleShape;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The cables round a wearer of augmented reality glasses lit by kind, each line in its own colour, faint through what
 * hides them, and what the buses move sliding along them (computers/docs/design/peripherals.md).
 */
@PaletteHolder
final class CableSight {

    private final List<CableBlockEntity> near = new ArrayList<>();
    /* When the cables near were last looked for, or -1 for not since they were lit. */
    private long scannedAt = -1L;
    private boolean lit;

    /** The colour of each kind of line, as the approved picture lit them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "glasses/cables",
            new Colours(0xFFFFBE5A, 0xFF78FFF0, 0xFFC08CFF, 0xFFFF7A9C, 0xFF9DFF7A, 0xFFB8C8D8));
    /* How far cables are lit, in blocks, how many blocks of them at most, and how often they are looked for. */
    private static final double REACH = 24.0;
    private static final int MOST = 1_000;
    private static final long SCAN_EVERY = 20L;
    private static final int CHUNK = 16;
    /* How far out from a cable its light stands, in pixels of the block, and the wider, fainter one round it. */
    private static final double SKIN = 0.2;
    private static final double HALO = 0.9;
    private static final int THROUGH = 0x46;
    private static final int GLOW = 0x50;
    private static final int OPAQUE = 0xF0;
    private static final float PIXEL = 1.0F / 16.0F;
    /* How long an item takes along the cable of its bus, in milliseconds, and how large it is drawn. */
    private static final long SLIDES = 700L;
    private static final float ITEM = 0.35F;
    private static final float FROM_BUS = 0.75F;

    /** Lights the cables, or puts them out; whether they are lit now. */
    boolean toggle() {
        final boolean light = !lit;
        out();
        lit = light;
        return lit;
    }

    void out() {
        lit = false;
        near.clear();
        scannedAt = -1L;
    }

    /** The colour the wire {@code wire} is lit in: its line's. */
    static int colourOf(final Wire wire) {
        final Colours c = COLOURS.get();
        final DataLink link = DataWires.linkOf(wire);
        if (link == null) {
            return c.other();
        }
        return switch (link.line()) {
            case ACCESS -> c.access();
            case BACKBONE -> c.backbone();
            case HPC -> c.compute();
            case LONG_DISTANCE -> c.distance();
            case CRAFTING -> c.crafting();
        };
    }

    /** Draws the light of the cables near, the camera at {@code eye}. */
    void draw(final ClientLevel level, final Vec3 eye, final PoseStack poses) {
        if (!lit) {
            return;
        }
        look(level, eye);
        poses.pushPose();
        poses.translate(-eye.x, -eye.y, -eye.z);
        final Matrix4f pose = poses.last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        // Faint through the floor and the walls that hide them, then lit where they are seen, with a glow round them.
        RenderSystem.disableDepthTest();
        lights(pose, SKIN, THROUGH);
        RenderSystem.enableDepthTest();
        lights(pose, HALO, GLOW);
        lights(pose, SKIN, OPAQUE);
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        poses.popPose();
    }

    /** Draws what the buses moved, told {@code since} milliseconds ago, sliding between each bus and its cable. */
    static void moves(final List<BusMove> moves, final long since, final ClientLevel level, final Vec3 eye,
                      final PoseStack poses, final MultiBufferSource.BufferSource buffers) {
        final float along = (float) (since % SLIDES) / SLIDES;
        for (final BusMove move : moves) {
            final Item item = BuiltInRegistries.ITEM.get(move.item());
            if (item == Items.AIR) {
                continue;
            }
            // Into the network it leaves the bus's face for the middle of the cable, and out of it the other way.
            final float out = FROM_BUS * (move.into() ? 1.0F - along : along);
            final Direction face = move.face();
            final BlockPos at = move.cable();
            poses.pushPose();
            poses.translate(at.getX() + 0.5 + face.getStepX() * out - eye.x,
                    at.getY() + 0.5 + face.getStepY() * out - eye.y, at.getZ() + 0.5 + face.getStepZ() * out - eye.z);
            poses.scale(ITEM, ITEM, ITEM);
            Minecraft.getInstance().getItemRenderer().renderStatic(new ItemStack(item), ItemDisplayContext.FIXED,
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poses, buffers, level, 0);
            poses.popPose();
        }
        if (!moves.isEmpty()) {
            buffers.endBatch();
        }
    }

    /* A box of light round each piece of each cable near, {@code out} pixels proud of it. */
    private void lights(final Matrix4f pose, final double out, final int alpha) {
        final BufferBuilder quads = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_COLOR);
        for (final CableBlockEntity cable : near) {
            if (cable.isRemoved()) {
                continue;
            }
            final BlockPos at = cable.getBlockPos();
            final BundleShape shape = cable.shape();
            for (int strand = 0; strand < cable.wires().size(); strand++) {
                final int colour = alpha << 24 | colourOf(cable.wires().get(strand)) & 0xFFFFFF;
                for (final BundleShape.Box box : shape.reach(strand)) {
                    box(quads, pose, (float) (at.getX() + (box.minX() - out) * PIXEL),
                            (float) (at.getY() + (box.minY() - out) * PIXEL),
                            (float) (at.getZ() + (box.minZ() - out) * PIXEL),
                            (float) (at.getX() + (box.maxX() + out) * PIXEL),
                            (float) (at.getY() + (box.maxY() + out) * PIXEL),
                            (float) (at.getZ() + (box.maxZ() + out) * PIXEL), colour);
                }
            }
        }
        final MeshData mesh = quads.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
    }

    private static void box(final BufferBuilder quads, final Matrix4f pose, final float x0, final float y0,
                            final float z0, final float x1, final float y1, final float z1, final int colour) {
        quad(quads, pose, colour, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(quads, pose, colour, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(quads, pose, colour, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        quad(quads, pose, colour, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        quad(quads, pose, colour, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        quad(quads, pose, colour, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void quad(final BufferBuilder quads, final Matrix4f pose, final int colour,
                             final float... corners) {
        for (int n = 0; n < corners.length; n += 3) {
            quads.addVertex(pose, corners[n], corners[n + 1], corners[n + 2]).setColor(colour);
        }
    }

    /* The cables near, looked for once a second. */
    private void look(final ClientLevel level, final Vec3 eye) {
        final long now = level.getGameTime();
        if (scannedAt >= 0L && now >= scannedAt && now - scannedAt < SCAN_EVERY) {
            return;
        }
        scannedAt = now;
        near.clear();
        final ChunkPos middle = new ChunkPos(BlockPos.containing(eye));
        final int chunks = (int) Math.ceil(REACH / CHUNK);
        for (int x = -chunks; x <= chunks; x++) {
            for (int z = -chunks; z <= chunks; z++) {
                final LevelChunk chunk = level.getChunkSource().getChunkNow(middle.x + x, middle.z + z);
                if (chunk == null) {
                    continue;
                }
                for (final BlockEntity entity : chunk.getBlockEntities().values()) {
                    if (near.size() < MOST && entity instanceof CableBlockEntity cable
                            && Vec3.atCenterOf(cable.getBlockPos()).distanceToSqr(eye) <= REACH * REACH) {
                        near.add(cable);
                    }
                }
            }
        }
    }

    /**
     * The colours the lines are lit in.
     *
     * @param access   the access line
     * @param backbone the backbone
     * @param compute  the high compute line
     * @param distance the long distance line
     * @param crafting the crafting line
     * @param other    any other cable: power, pipes, peripherals
     */
    private record Colours(int access, int backbone, int compute, int distance, int crafting, int other) {
    }
}
