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
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Draws a notebook charger (computers/docs/design/power.md): its brick as its own model, and its cord lying along the
 * desk from the brick's front to the side of the notebook it is plugged into, bowed a little as a cord lies.
 */
@PaletteHolder
public final class NotebookChargerRenderer implements BlockEntityRenderer<NotebookChargerBlockEntity> {

    /* The brick, drawn as its own model. */
    private final BlockEntityRenderer<NotebookChargerBlockEntity> brick;

    /* A cord's half width, how high it lies over the desk, how far it bows aside, and the pieces it is drawn in. */
    private static final double HALF = 0.03;
    private static final double LIFT = 0.04;
    private static final double BOW = 0.25;
    private static final int PIECES = 10;
    /* Where the cord leaves the brick, in front of its middle, and where it meets the notebook, short of its middle. */
    private static final double FRONT = 0.3;
    private static final double SIDE = 0.4;
    private static final double SIXTEENTHS = 16.0;
    private static final ResourceLocation PLAIN = ResourceLocation.withDefaultNamespace("block/white_concrete");
    /* Its cord's colour by era, Vintage to Exa: as the brick's body. */
    private static final Palette<Cords> CORDS = Palettes.declare(JsComputers.MODID, "notebook/charger_cords",
            new Cords(0xFFC9C1AE, 0xFF1E1E20, 0xFF1A1A1C, 0xFFECECEA, 0xFF1C1C1E, 0xFF8A8F96));

    private NotebookChargerRenderer(final BlockEntityRenderer<NotebookChargerBlockEntity> brick) {
        this.brick = brick;
    }

    /** The renderer of the chargers: the brick, and its cord. */
    public static BlockEntityRenderer<NotebookChargerBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return new NotebookChargerRenderer(KitBlockEntityRenderer.<NotebookChargerBlockEntity>look(
                ComputingLooks.NOTEBOOK_CHARGER).build());
    }

    @Override
    public void render(final NotebookChargerBlockEntity charger, final float partialTick, final PoseStack poses,
                       final MultiBufferSource buffers, final int light, final int overlay) {
        brick.render(charger, partialTick, poses, buffers, light, overlay);
        final NotebookBlockEntity notebook = charger.notebook();
        if (notebook != null) {
            drawCord(charger, notebook, poses, buffers, light);
        }
    }

    @Override
    public int getViewDistance() {
        return brick.getViewDistance();
    }

    /* Its cord runs out of its block to the notebook, up to its reach away. */
    @Override
    public AABB getRenderBoundingBox(final NotebookChargerBlockEntity charger) {
        return new AABB(charger.getBlockPos()).inflate(NotebookCords.REACH);
    }

    /* The cord as flat pieces along the desk, from the brick's front to the notebook's nearer side, in block space. */
    private static void drawCord(final NotebookChargerBlockEntity charger, final NotebookBlockEntity notebook,
                                 final PoseStack poses, final MultiBufferSource buffers, final int light) {
        final Direction facing = charger.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        final Vec3 start = new Vec3(0.5 + facing.getStepX() * FRONT, LIFT, 0.5 + facing.getStepZ() * FRONT);
        final BlockPos to = notebook.getBlockPos().subtract(charger.getBlockPos());
        final double raised = NotebookBlock.docked(notebook.getBlockState())
                ? notebook.getBlockState().getValue(NotebookBlock.DOCK).height() / SIXTEENTHS : 0.0;
        final Vec3 centre = new Vec3(to.getX() + 0.5, LIFT + raised, to.getZ() + 0.5);
        final Vec3 toward = start.subtract(centre).multiply(1, 0, 1).normalize();
        final Vec3 end = centre.add(toward.scale(SIDE));
        final Vec3 bend = start.add(end).scale(0.5).add(new Vec3(-toward.z, 0, toward.x).scale(BOW));
        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(PLAIN);
        final VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        final List<Integer> cords = CORDS.get().byEra();
        final int colour = cords.get(Math.min(HardwareEra.seriesLevel(charger.era()), cords.size() - 1));
        final Matrix4f matrix = poses.last().pose();
        Vec3 last = start;
        for (int k = 1; k <= PIECES; k++) {
            final double t = k / (double) PIECES;
            final Vec3 next = start.scale((1 - t) * (1 - t)).add(bend.scale(2 * t * (1 - t))).add(end.scale(t * t));
            final Vec3 side = new Vec3(-(next.z - last.z), 0, next.x - last.x).normalize().scale(HALF);
            vertex(out, matrix, poses, last.subtract(side), sprite.getU0(), sprite.getV0(), colour, light);
            vertex(out, matrix, poses, last.add(side), sprite.getU1(), sprite.getV0(), colour, light);
            vertex(out, matrix, poses, next.add(side), sprite.getU1(), sprite.getV1(), colour, light);
            vertex(out, matrix, poses, next.subtract(side), sprite.getU0(), sprite.getV1(), colour, light);
            last = next;
        }
    }

    private static void vertex(final VertexConsumer out, final Matrix4f matrix, final PoseStack poses, final Vec3 at,
                               final float u, final float v, final int colour, final int light) {
        out.addVertex(matrix, (float) at.x, (float) at.y, (float) at.z).setColor(colour).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(poses.last(), 0.0F, 1.0F, 0.0F);
    }

    /** The cords' colours, one an era, as each era's brick. */
    private record Cords(int vintage, int legacy, int transition, int standard, int advanced, int exa) {

        List<Integer> byEra() {
            return List.of(vintage, legacy, transition, standard, advanced, exa);
        }
    }
}
