/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.jstech.core.client.light.LightCubes;
import dev.jstech.core.light.LightCube;
import dev.jstech.core.model.BakedGeometry;
import dev.jstech.core.model.ModelPose;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * What stands still, drawn under a shader pack. A pack draws the game's models with programs of its own, which nothing
 * of the Core's can stand in for, so its things cannot be drawn many at once there ({@link KitInstancing}): their faces
 * would be handed over again each frame, one by one. Those of the things that stand still ({@link KitStills}) are laid
 * into shapes kept on the graphics card instead, one for every sixteen blocks each way, as the game keeps the land's,
 * and drawn from there with the pack's own program; a shape is laid again only when a thing in it changes its look or
 * its light, comes or goes.
 */
final class KitStillRegions {

    /* The shapes, by the section of the world their things stand in. */
    private static final Long2ObjectMap<Region> REGIONS = new Long2ObjectOpenHashMap<>();
    /* How many shapes are laid in one frame at most, so walking into a hall of cabinets costs no frame its time. */
    private static final int LAID_A_FRAME = 4;
    private static final int BUFFER = 1 << 16;
    /* A shape nothing was drawn in for this many frames is let go, looked for once in as many. */
    private static final int KEPT_FRAMES = 1200;

    @Nullable
    private static ClientLevel world;
    private static long tidiedAt;
    private static long laidIn;
    private static int laid;

    private KitStillRegions() {
    }

    /**
     * Draws {@code still}, what stands still of {@code entity}, with the shape of its place in the world; whether it
     * was, or is to be drawn alone, before its shape has been laid with it. Only for a block entity
     * {@link PackShapes#takes}.
     *
     * @param poses where the entity's block stands, before the model is stood in it
     * @param stand stands the model in its block
     * @param facing what of the block turns the model, so one turned round is laid again
     */
    static boolean take(final BlockEntity entity, final KitModel still, final Object facing, final int light,
                        final int overlay, final PoseStack poses, final Consumer<PoseStack> stand) {
        if (!layable(still)) {
            return false;
        }
        final ClientLevel level = Minecraft.getInstance().level;
        if (world != level) {
            forget();
            world = level;
        }
        final long section = SectionPos.asLong(entity.getBlockPos());
        final Region region = REGIONS.computeIfAbsent(section, key -> new Region());
        poses.pushPose();
        stand.accept(poses);
        final LightCube cube = LightCubes.on(poses.last().pose(), still.bounds(), light);
        poses.popPose();
        return region.take(entity, new Thing(still, facing, light, cube, overlay, stand));
    }

    /** Lets the shapes go once no pack draws the world, or the world is another. On the render thread, each frame. */
    static void tidy() {
        if (REGIONS.isEmpty()) {
            return;
        }
        if (!PackShapes.wanted() || world != Minecraft.getInstance().level) {
            forget();
            return;
        }
        final long now = KitClock.frame();
        if (now - tidiedAt >= KEPT_FRAMES) {
            tidiedAt = now;
            REGIONS.values().removeIf(region -> {
                final boolean unseen = now - region.askedIn > KEPT_FRAMES;
                if (unseen) {
                    region.close();
                }
                return unseen;
            });
        }
    }

    /** Lets every shape go, as the models are read again. On the render thread. */
    static void forget() {
        REGIONS.values().forEach(Region::close);
        REGIONS.clear();
        world = null;
    }

    /* Whether a still half's faces, each of which can be kept as it is, are drawn as they are and nothing over them. */
    private static boolean layable(final KitModel still) {
        return !still.definition().translucent() && KitLayers.of(still.id()).isEmpty();
    }

    /* Whether one more shape may be laid this frame. */
    private static boolean mayLay() {
        final long frame = KitClock.frame();
        if (laidIn != frame) {
            laidIn = frame;
            laid = 0;
        }
        return laid++ < LAID_A_FRAME;
    }

    /**
     * A thing as it stands in a shape.
     *
     * @param still   what stands still of it
     * @param facing  what of its block turns it
     * @param light   the light on it
     * @param cube    the light of the lamps around it on each of its sides, or none
     * @param overlay the colour over it
     * @param stand   stands its model in its block
     */
    private record Thing(KitModel still, Object facing, int light, @Nullable LightCube cube, int overlay,
                         Consumer<PoseStack> stand) {

        /* Whether it would be laid as {@code other} is: how it is stood follows from the way it faces. */
        private boolean alike(final Thing other) {
            return this.still == other.still && this.light == other.light && this.overlay == other.overlay
                    && Objects.equals(this.cube, other.cube) && Objects.equals(this.facing, other.facing);
        }
    }

    /* The things standing still in one section of the world, and the shape they were last laid in. */
    private static final class Region {

        /* The place the shape is laid from. */
        private BlockPos origin = PackShapes.origin();
        private final Map<BlockEntity, Thing> things = new LinkedHashMap<>();
        /* The things the shape holds, as they were when it was laid. */
        private final Map<BlockEntity, Thing> held = new LinkedHashMap<>();
        private final Map<RenderType, VertexBuffer> shapes = new LinkedHashMap<>();
        /* The frame something changed in, or none; the shape is laid again from the next one on. */
        private long changedIn = NEVER;
        /* The last frame a thing of it was in sight. */
        private long askedIn = NEVER;
        /* The last view it was drawn for, so the things after the first of a view draw it no more. */
        private long drawnIn = NEVER;
        private final Matrix4f drawnFor = new Matrix4f();

        private static final long NEVER = -1;

        /* Whether {@code thing} is in the shape, which is drawn for this view if it was not yet. */
        private boolean take(final BlockEntity entity, final Thing thing) {
            final Thing known = this.things.get(entity);
            final boolean changed = known == null || !known.alike(thing);
            if (changed) {
                this.things.put(entity, thing);
            }
            // Laid from a place shapes no longer stand from, it is drawn from there until its turn to be laid again.
            if ((changed || !this.origin.equals(PackShapes.origin())) && this.changedIn == NEVER) {
                this.changedIn = KitClock.frame();
            }
            // One gone from the world is never seen again to say so, and must not stand where it stood.
            final boolean gone = this.askedIn != KitClock.frame()
                    && this.things.keySet().removeIf(BlockEntity::isRemoved);
            this.askedIn = KitClock.frame();
            if (gone || this.changedIn != NEVER && this.changedIn != KitClock.frame() && mayLay()) {
                lay();
            }
            if (!this.held.containsKey(entity)) {
                return false;
            }
            draw();
            KitTally.kept();
            return true;
        }

        private void draw() {
            final Matrix4f view = RenderSystem.getModelViewMatrix();
            if (this.drawnIn == KitClock.frame() && this.drawnFor.equals(view)) {
                return;
            }
            this.drawnIn = KitClock.frame();
            this.drawnFor.set(view);
            PackShapes.draw(this.shapes, this.origin);
        }

        private void lay() {
            close();
            this.changedIn = NEVER;
            this.origin = PackShapes.origin();
            this.held.putAll(this.things);
            final Map<RenderType, List<Laying>> byType = new LinkedHashMap<>();
            this.things.forEach((entity, thing) -> {
                for (final BakedGeometry.Part part : thing.still().geometry().partsOf(0)) {
                    final ResourceLocation texture = thing.still().texture(part.texture());
                    byType.computeIfAbsent(KitRenderTypes.cutout(texture, thing.still().definition().cracks()),
                            key -> new ArrayList<>()).add(new Laying(entity.getBlockPos(), thing, part));
                }
            });
            byType.forEach((type, faces) -> {
                try (ByteBufferBuilder room = new ByteBufferBuilder(BUFFER)) {
                    // Begun as the world is drawn, so a pack that keeps more for each corner keeps it here too.
                    final BufferBuilder corners = new BufferBuilder(room, VertexFormat.Mode.QUADS,
                            DefaultVertexFormat.NEW_ENTITY);
                    faces.forEach(face -> face.lay(corners, this.origin));
                    final MeshData shape = corners.build();
                    if (shape != null) {
                        final VertexBuffer kept = new VertexBuffer(VertexBuffer.Usage.STATIC);
                        kept.bind();
                        kept.upload(shape);
                        VertexBuffer.unbind();
                        this.shapes.put(type, kept);
                    }
                }
            });
        }

        private void close() {
            this.shapes.values().forEach(VertexBuffer::close);
            this.shapes.clear();
            this.held.clear();
        }
    }

    /* Some faces of one thing, to be laid in a shape. */
    private record Laying(BlockPos pos, Thing thing, BakedGeometry.Part part) {

        private void lay(final BufferBuilder corners, final BlockPos origin) {
            final PoseStack poses = new PoseStack();
            poses.translate(this.pos.getX() - origin.getX(), this.pos.getY() - origin.getY(),
                    this.pos.getZ() - origin.getZ());
            this.thing.stand().accept(poses);
            final float size = KitRenderer.PIXEL * this.thing.still().scale();
            poses.scale(size, size, size);
            KitRenderer.emit(corners, poses.last(), this.part.vertices(), this.part.vertices().length,
                    this.part.glow() ? LightTexture.FULL_BRIGHT : this.thing.light(),
                    this.part.glow() ? null : this.thing.cube(), this.thing.overlay(), TextureFrames.STILL, 0,
                    ModelPose.UNTINTED);
        }
    }
}
