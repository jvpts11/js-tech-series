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
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.notebook.ChargerBrick;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookShape;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a notebook charger (computers/docs/design/power.md): its brick as its own model, and its cord lying along the
 * desk from the brick's front to the port in the side of the notebook it is plugged into.
 */
@PaletteHolder
public final class NotebookChargerRenderer implements BlockEntityRenderer<NotebookChargerBlockEntity> {

    /* The brick, drawn as its own model. */
    private final BlockEntityRenderer<NotebookChargerBlockEntity> brick;

    /* A cord's half width, how high its middle is over the desk, and the pieces it is drawn in. */
    private static final double HALF = 0.02;
    private static final double LIFT = 0.021;
    private static final int PIECES = 20;
    /* How far it runs before it turns, at either end, and how far aside one that comes round its brick goes. */
    private static final double STRAIGHT = 0.3;
    private static final double ROUND = 0.45;
    /* Its plug: how far it stands out of the port, and half as wide as it is. */
    private static final double PLUG = 0.07;
    private static final double PLUG_HALF = 0.026;
    /* A port's middle over the desk the notebook stands on. */
    private static final double PORT_UP = 0.028;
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

    /*
     * The cord along the desk, in block space: straight out of the brick's front, then round to the notebook's nearer
     * side and straight into the port there, with its plug in it.
     */
    private static void drawCord(final NotebookChargerBlockEntity charger, final NotebookBlockEntity notebook,
                                 final PoseStack poses, final MultiBufferSource buffers, final int light) {
        final Vec3 ahead = Vec3.atLowerCornerOf(charger.getBlockState().getValue(HorizontalDirectionalBlock.FACING)
                .getNormal());
        final Vec3 start = new Vec3(0.5, LIFT, 0.5)
                .add(ahead.scale(ChargerBrick.of(charger.era()).halfLong() / SIXTEENTHS));
        final Port port = portOf(charger, notebook);
        final Vec3 plug = port.at().add(port.out().scale(PLUG));
        final Vec3 way = plug.subtract(start).multiply(1, 0, 1);
        /*
         * A brick that faces away from the notebook has its cord come round its side, and not back over it: it leaves
         * the front leaning to the side the notebook is on.
         */
        final Vec3 aside = new Vec3(-ahead.z, 0, ahead.x);
        final double turn = way.dot(ahead) < 0 ? way.dot(aside) < 0 ? -ROUND : ROUND : 0.0;
        final Vec3 leaving = start.add(ahead.scale(STRAIGHT)).add(aside.scale(turn));
        final Vec3 coming = plug.add(port.out().scale(STRAIGHT));
        final TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(PLAIN);
        final VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
        final List<Integer> cords = CORDS.get().byEra();
        final int colour = cords.get(Math.min(HardwareEra.seriesLevel(charger.era()), cords.size() - 1));
        final Strand strand = new Strand(out, poses, sprite, colour, light);
        final List<Vec3> points = new ArrayList<>();
        for (int k = 0; k <= PIECES; k++) {
            points.add(along(start, leaving, coming, plug, k / (double) PIECES));
        }
        /*
         * Two pieces that meet share the edge between them, square to the way from the piece before to the one after:
         * each ending square to itself, they left a sliver of the desk showing on the outside of every bend.
         */
        for (int k = 1; k <= PIECES; k++) {
            strand.piece(points.get(k - 1), points.get(k), across(points, k - 1), across(points, k), HALF);
        }
        final Vec3 straight = side(plug, port.at());
        strand.piece(plug, port.at(), straight, straight, PLUG_HALF);
    }

    /* Which way is across the cord at its point {@code k}. */
    private static Vec3 across(final List<Vec3> points, final int k) {
        return side(points.get(Math.max(0, k - 1)), points.get(Math.min(points.size() - 1, k + 1)));
    }

    /* To the right of the way from one point to another, along the desk. */
    private static Vec3 side(final Vec3 from, final Vec3 to) {
        return new Vec3(-(to.z - from.z), 0, to.x - from.x).normalize();
    }

    /* A point of the curve from {@code a} to {@code d} that leaves toward {@code b} and comes in from {@code c}. */
    private static Vec3 along(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d, final double t) {
        final double left = 1 - t;
        return a.scale(left * left * left).add(b.scale(3 * left * left * t)).add(c.scale(3 * left * t * t))
                .add(d.scale(t * t * t));
    }

    /*
     * The port the cord goes into, from the charger's block: on the notebook's side nearer the charger, where its
     * base draws its first port, which is a quarter of the way in from the left as each side is looked at.
     */
    private static Port portOf(final NotebookChargerBlockEntity charger, final NotebookBlockEntity notebook) {
        final BlockState state = notebook.getBlockState();
        final BlockPos to = notebook.getBlockPos().subtract(charger.getBlockPos());
        final NotebookDock dock = state.getValue(NotebookBlock.DOCK);
        final NotebookShape shape = notebook.model().shape();
        final Vec3 front = Vec3.atLowerCornerOf(state.getValue(HorizontalDirectionalBlock.FACING).getNormal());
        final Vec3 right = new Vec3(-front.z, 0, front.x);
        final double forward = dock.forward((float) (shape.depth() / 2.0)) / SIXTEENTHS;
        final Vec3 middle = new Vec3(to.getX() + 0.5, to.getY() + dock.height() / SIXTEENTHS + PORT_UP,
                to.getZ() + 0.5).add(front.scale(forward));
        final boolean onRight = new Vec3(0.5, 0, 0.5).subtract(middle).dot(right) >= 0;
        final Vec3 outward = onRight ? right : right.scale(-1);
        final double along = shape.depth() / 4.0 / SIXTEENTHS * (onRight ? -1 : 1);
        return new Port(middle.add(outward.scale(shape.width() / 2.0 / SIXTEENTHS)).add(front.scale(along)), outward);
    }

    /* Where a cord's plug goes in, and which way is out of it. */
    private record Port(Vec3 at, Vec3 out) {
    }

    /* A cord being drawn, piece by piece: its top and its two sides, which are what is ever seen of one on a desk. */
    private record Strand(VertexConsumer out, PoseStack poses, TextureAtlasSprite sprite, int colour, int light) {

        /* A piece from one point to another, its ends across {@code first} and {@code last}. */
        void piece(final Vec3 from, final Vec3 to, final Vec3 first, final Vec3 last, final double half) {
            final Vec3 near = first.scale(half);
            final Vec3 far = last.scale(half);
            final Vec3 up = new Vec3(0, half, 0);
            quad(from.subtract(near).add(up), from.add(near).add(up), to.add(far).add(up), to.subtract(far).add(up),
                    new Vec3(0, 1, 0));
            quad(from.add(near).add(up), from.add(near).subtract(up), to.add(far).subtract(up), to.add(far).add(up),
                    first);
            quad(from.subtract(near).subtract(up), from.subtract(near).add(up), to.subtract(far).add(up),
                    to.subtract(far).subtract(up), first.scale(-1));
        }

        private void quad(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d, final Vec3 normal) {
            vertex(a, sprite.getU0(), sprite.getV0(), normal);
            vertex(b, sprite.getU1(), sprite.getV0(), normal);
            vertex(c, sprite.getU1(), sprite.getV1(), normal);
            vertex(d, sprite.getU0(), sprite.getV1(), normal);
        }

        private void vertex(final Vec3 at, final float u, final float v, final Vec3 normal) {
            out.addVertex(poses.last().pose(), (float) at.x, (float) at.y, (float) at.z).setColor(colour).setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(poses.last(), (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }

    /** The cords' colours, one an era, as each era's brick. */
    private record Cords(int vintage, int legacy, int transition, int standard, int advanced, int exa) {

        List<Integer> byEra() {
            return List.of(vintage, legacy, transition, standard, advanced, exa);
        }
    }
}
