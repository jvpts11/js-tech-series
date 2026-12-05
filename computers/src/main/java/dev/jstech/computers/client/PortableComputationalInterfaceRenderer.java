/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlockEntity;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

/**
 * A Portable Computational Interface's connector, as the approved design draws it (computers/docs/design/
 * implementation.md, "Create"): as Create's Portable Storage Interface pushes its head out of its face to meet
 * another, this one pushes out a rectangular connector, the cable's rubber boot behind it with the kind's colour band,
 * up to the middle of the gap; docked, a steel clip closes over the joint. In, its mating face sits in the mouth;
 * out, the mouth behind it is dark, as the block's face draws it. Everything is drawn in sixteenths of a block out of
 * the face, turned to the way the block faces.
 */
@PaletteHolder
public final class PortableComputationalInterfaceRenderer
        implements BlockEntityRenderer<PortableComputationalInterfaceBlockEntity> {

    /** The colour band of each kind of cable a connector carries: none, access, backbone, long distance, HPC, USB. */
    private static final Palette<Kinds> KINDS = Palettes.declare(JsComputers.MODID, "block/pci_kinds",
            new Kinds(0xFF8C9298, 0xFF60A0E2, 0xFF5FE07A, 0xFFE87828, 0xFFB860DE, 0xFFECC03C, 0xFFFFFFFF));

    /* The parts' sections across the face, in sixteenths: (left, right, bottom, top) as seen facing it. */
    private static final float[] FLANGE = {3, 13, 5, 11};
    private static final float[] HOOD = {4, 12, 5.5F, 10.5F};
    private static final float[] BOOT = {5.5F, 10.5F, 6.5F, 9.5F};
    private static final float[] BAND = {5.3F, 10.7F, 6.3F, 9.7F};
    private static final float[] CLIP_TOP = {6.5F, 9.5F, 11, 11.7F};
    private static final float[] CLIP_SIDE = {13, 13.7F, 6.5F, 9.5F};
    /* How deep the flange and the hood are, and half the clip's length, in sixteenths. */
    private static final float FLANGE_DEEP = 2;
    private static final float HOOD_DEEP = 6;
    private static final float CLIP_HALF = 1.5F;
    /* How far proud of the face the mating face sits while the connector is in, so the two never fight. */
    private static final float MOUTH_LIFT = 0.02F;
    /* How the game lights a block's faces: its top, its sides across and along, its bottom. */
    private static final float TOP = 1.0F;
    private static final float ACROSS = 0.8F;
    private static final float ALONG = 0.6F;
    private static final float BOTTOM = 0.5F;
    private static final float SIXTEENTH = 1 / 16F;

    public PortableComputationalInterfaceRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(final PortableComputationalInterfaceBlockEntity face, final float partialTick,
                       final PoseStack poses, final MultiBufferSource buffers, final int given, final int overlay) {
        /*
         * The connector stands out of the block, in the air before its face. Aboard a Create train it is given the
         * light inside its own block, none for a solid cube, and was drawn black: it takes the light around it.
         */
        final int light = KitBlockEntityRenderer.lightAround(face.getLevel(), face.getBlockPos(), given);
        /* In, its mating face sits in the mouth, a hair proud of the face so the two never fight. */
        final float reach = Math.max(MOUTH_LIFT, face.drawnReach(partialTick));
        final VertexConsumer consumer = buffers.getBuffer(RenderType.solid());
        poses.pushPose();
        poses.translate(0.5, 0.5, 0.5);
        turnTo(poses, face.getBlockState().getValue(BlockStateProperties.FACING));
        final PoseStack.Pose pose = poses.last();
        final Kinds kinds = KINDS.get();
        final int plain = kinds.plain();
        final float hoodBack = Math.max(0, reach - FLANGE_DEEP - HOOD_DEEP);
        if (hoodBack > 0) {
            box(consumer, pose, light, new Part(0, hoodBack, BOOT), sprite("pci_boot"), plain, null);
            box(consumer, pose, light, new Part(Math.max(0, hoodBack - 1), hoodBack, BAND), sprite("pci_flange"),
                    kinds.of(face.kind()), null);
        }
        final float hood1 = Math.max(0, reach - FLANGE_DEEP);
        if (hood1 > hoodBack) {
            box(consumer, pose, light, new Part(hoodBack, hood1, HOOD), sprite("pci_hood"), plain, null);
        }
        box(consumer, pose, light, new Part(hood1, reach, FLANGE), sprite("pci_flange"), plain,
                sprite("pci_mating"));
        if (face.docked()) {
            box(consumer, pose, light, new Part(reach - CLIP_HALF, reach, CLIP_TOP), sprite("pci_clip"), plain, null);
            box(consumer, pose, light, new Part(reach - CLIP_HALF, reach, CLIP_SIDE), sprite("pci_clip"), plain,
                    null);
        }
        poses.popPose();
    }

    @Override
    public int getViewDistance() {
        return 64;
    }

    /* Turns the pose so that out of the face is +X, as the parts are given. */
    private static void turnTo(final PoseStack poses, final Direction facing) {
        switch (facing) {
            case WEST -> poses.mulPose(Axis.YP.rotationDegrees(180));
            case NORTH -> poses.mulPose(Axis.YP.rotationDegrees(90));
            case SOUTH -> poses.mulPose(Axis.YP.rotationDegrees(-90));
            case UP -> poses.mulPose(Axis.ZP.rotationDegrees(90));
            case DOWN -> poses.mulPose(Axis.ZP.rotationDegrees(-90));
            default -> {
            }
        }
    }

    /*
     * A box over {@code part}, its faces cut from {@code sprite} a texel a sixteenth and tinted by {@code tint}; its
     * outer end shows the whole of {@code end} as it is, the connector's mating face, when there is one.
     */
    private static void box(final VertexConsumer consumer, final PoseStack.Pose pose, final int light,
                            final Part part, final TextureAtlasSprite sprite, final int tint,
                            final @Nullable TextureAtlasSprite end) {
        final float[] section = part.section();
        final float x0 = 0.5F + part.out0() * SIXTEENTH;
        final float x1 = 0.5F + part.out1() * SIXTEENTH;
        final float z0 = (section[0] - 8) * SIXTEENTH;
        final float z1 = (section[1] - 8) * SIXTEENTH;
        final float y0 = (section[2] - 8) * SIXTEENTH;
        final float y1 = (section[3] - 8) * SIXTEENTH;
        final float length = part.out1() - part.out0();
        final float across = section[1] - section[0];
        final float high = section[3] - section[2];
        quad(consumer, pose, light, tint, TOP, 0, 1, 0, sprite, length, across,
                x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
        quad(consumer, pose, light, tint, BOTTOM, 0, -1, 0, sprite, length, across,
                x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0);
        quad(consumer, pose, light, tint, ACROSS, 0, 0, 1, sprite, length, high,
                x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1);
        quad(consumer, pose, light, tint, ACROSS, 0, 0, -1, sprite, length, high,
                x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0);
        if (end != null) {
            quad(consumer, pose, light, KINDS.get().plain(), ALONG, 1, 0, 0, end, 16, 16,
                    x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1);
        } else {
            quad(consumer, pose, light, tint, ALONG, 1, 0, 0, sprite, across, high,
                    x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1);
        }
        if (part.out0() <= 0) {
            return;
        }
        quad(consumer, pose, light, tint, ALONG, -1, 0, 0, sprite, across, high,
                x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0);
    }

    /*
     * One face: four corners from its top left going clockwise as seen from outside, the sprite's first {@code u} by
     * {@code v} texels across it. They are handed to the game the other way round, counter-clockwise, which is the
     * side a solid face is drawn from: handed over as given, every face looked inwards and the box was drawn inside
     * out, its near sides missing and its far ones showing through.
     */
    private static void quad(final VertexConsumer consumer, final PoseStack.Pose pose, final int light,
                             final int tint, final float shade, final float nx, final float ny, final float nz,
                             final TextureAtlasSprite sprite, final float u, final float v, final float... corners) {
        final float u0 = sprite.getU0();
        final float u1 = sprite.getU(Math.min(1F, u / 16F));
        final float v0 = sprite.getV0();
        final float v1 = sprite.getV(Math.min(1F, v / 16F));
        final float[][] uvs = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        final int r = (int) ((tint >> 16 & 0xFF) * shade);
        final int g = (int) ((tint >> 8 & 0xFF) * shade);
        final int b = (int) ((tint & 0xFF) * shade);
        for (int k = 3; k >= 0; k--) {
            consumer.addVertex(pose, corners[k * 3], corners[k * 3 + 1], corners[k * 3 + 2]).setColor(r, g, b, 255)
                    .setUv(uvs[k][0], uvs[k][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }

    /* A part: from {@code out0} to {@code out1} sixteenths out of the face, over {@code section} across it. */
    private record Part(float out0, float out1, float[] section) {
    }

    private static TextureAtlasSprite sprite(final String name) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "block/integration/" + name));
    }

    /**
     * The colour bands of the kinds of cable.
     *
     * @param none         no cable: a plain grey
     * @param access       the access line
     * @param backbone     the backbone line
     * @param longDistance the long-distance line
     * @param hpc          the HPC interconnect
     * @param peripheral   the peripheral cable
     * @param plain        what leaves a part's texture as it is
     */
    private record Kinds(int none, int access, int backbone, int longDistance, int hpc, int peripheral, int plain) {

        int of(final int kind) {
            return switch (kind) {
                case PortableComputationalInterfaceBlockEntity.ACCESS -> access;
                case PortableComputationalInterfaceBlockEntity.BACKBONE -> backbone;
                case PortableComputationalInterfaceBlockEntity.LONG_DISTANCE -> longDistance;
                case PortableComputationalInterfaceBlockEntity.HPC -> hpc;
                case PortableComputationalInterfaceBlockEntity.PERIPHERAL -> peripheral;
                default -> none;
            };
        }
    }
}
