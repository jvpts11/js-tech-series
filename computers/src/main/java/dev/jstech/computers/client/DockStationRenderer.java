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
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.media.DockStationBlockEntity;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Draws the Dock Station: the very disk the player put in standing in its slot, by its own model, or lying under the
 * lid of the lowest step; the stick in its port; and on the front the letter each has on the computer, its bar and the
 * lamp at the end of its step lit while it is there and blinking while it is read. A disk put in comes down into its
 * slot.
 */
public final class DockStationRenderer implements IKitDriver<DockStationBlockEntity>,
        IKitExtras<DockStationBlockEntity> {

    private static final ResourceLocation LETTERS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/model/dock/letters.png");
    private static final float PIXEL = 1.0F / 16.0F;
    /* A letter of the front, in the block's pixels, and how the strip of them is laid out, in texels. */
    private static final float LETTER_W = 3.0F / 8.0F;
    private static final float LETTER_H = 5.0F / 8.0F;
    private static final int LETTERS_IN_STRIP = 26;
    private static final int LETTER_STEP = 4;
    /* The most each kind of disk is drawn at, beside its own model, and the widest it may stand in its slot. */
    private static final float[] LARGEST = {1.75F, 1.4F, 2.3F};
    private static final float[] WIDEST = {7.9F, 6.3F, 8.6F};
    /* How far over its slot a disk put in starts, in pixels, and how long it takes to come down, in ticks. */
    private static final float ABOVE = 9.0F;
    private static final float COMES_DOWN = 11.0F;

    private DockStationRenderer() {
    }

    /** The renderer of the Dock Station. */
    public static BlockEntityRenderer<DockStationBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        final DockStationRenderer drawn = new DockStationRenderer();
        return KitBlockEntityRenderer.<DockStationBlockEntity>look(ComputingLooks.DOCK_STATION)
                .driver(drawn)
                .extras(drawn)
                .build();
    }

    @Override
    public void drive(final DockStationBlockEntity dock, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final DockStationBlockEntity dock, final ModelPose pose, final double seconds) {
        final boolean linked = dock.ownerPos() != null;
        DeviceLamps.show(pose, ComputingLooks.DOCK_POWER_LAMP, linked);
        final boolean blink = DeviceLamps.blinkLit(dock.getLevel());
        for (int bay = 0; bay < DockStationBlockEntity.BAYS; bay++) {
            final boolean here = !dock.disk(bay).isEmpty();
            final boolean busy = here && linked && dock.busy(bay);
            DeviceLamps.show(pose, ComputingLooks.DOCK_IDLE_LAMPS.get(bay), here && linked && !busy);
            DeviceLamps.show(pose, ComputingLooks.DOCK_BUSY_LAMPS.get(bay), busy && blink);
            DeviceLamps.show(pose, ComputingLooks.DOCK_SIZES.get(bay), here);
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The disks in their slots, the letters over their bars, and the stick in the port, lying as its port does. */
    @Override
    public void draw(final DockStationBlockEntity dock, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        for (int bay = 0; bay < DockStationBlockEntity.BAYS; bay++) {
            final ItemStack disk = dock.disk(bay);
            if (disk.isEmpty()) {
                continue;
            }
            poses.pushPose();
            if (KitRenderer.toBone(instance, ComputingLooks.DOCK_BAYS.get(bay), poses)) {
                this.disk(dock, bay, BuiltInRegistries.ITEM.getKey(disk.getItem()), poses, buffers, light, overlay,
                        partialTick);
            }
            poses.popPose();
            poses.pushPose();
            if (KitRenderer.toBone(instance, ComputingLooks.DOCK_LETTERS.get(bay), poses)) {
                letter(dock.letter(bay), poses, buffers);
            }
            poses.popPose();
        }
        BayMedium.draw(dock.mediaSlot().getStackInSlot(0), true, instance, poses, buffers, light, overlay,
                dock.getLevel());
    }

    /*
     * A disk at its slot, its label to the front: a hard disk and a 2.5-inch one stand on the edge they plug in by, an
     * M.2 stick lies on its face, and one larger than its place is drawn at the size that fits it.
     */
    private void disk(final DockStationBlockEntity dock, final int bay, final ResourceLocation item,
                      final PoseStack poses, final MultiBufferSource buffers, final int light, final int overlay,
                      final float partialTick) {
        final boolean lies = bay == DockStationBlockEntity.BAY_NVME;
        final @Nullable float[] reach = PartModels.reach(item);
        final PartModels.@Nullable Part drawn = lies ? PartModels.part(item) : StandingDisks.of(item);
        if (reach == null || drawn == null) {
            return;
        }
        final float wide = lies ? Math.max(reach[3] - reach[0], reach[5] - reach[2]) : reach[3] - reach[0];
        final float size = Math.min(LARGEST[bay], WIDEST[bay] / Math.max(0.1F, wide));
        // The model is built as the front faces: turned half round, right is right as the player sees it.
        poses.mulPose(Axis.YP.rotationDegrees(180));
        final float middleX = (reach[0] + reach[3]) / 2;
        final float middleY = (reach[1] + reach[4]) / 2;
        if (lies) {
            // On its back, its label to be read from the front.
            poses.mulPose(Axis.YP.rotationDegrees(180));
            poses.mulPose(Axis.XP.rotationDegrees(90));
            poses.mulPose(Axis.YP.rotationDegrees(90));
            poses.scale(size, size, size);
            poses.translate(-middleX * PIXEL, -middleY * PIXEL, -(reach[2] + reach[5]) / 2 * PIXEL);
        } else {
            poses.translate(-middleX * size * PIXEL, (reach[5] * size + above(dock, bay, partialTick)) * PIXEL,
                    -middleY * size * PIXEL);
            poses.mulPose(Axis.XP.rotationDegrees(90));
            poses.scale(size, size, size);
        }
        new PartModels.Drawer(dock, false, poses, buffers, light, overlay, partialTick).draw(
                ComputingLooks.DOCK_BAYS.get(bay), drawn, null, null, false, null, null);
    }

    /* How far over its slot a disk just put in still is, in pixels: it starts fast and settles. */
    private static float above(final DockStationBlockEntity dock, final int bay, final float partialTick) {
        final float since = dock.sincePutIn(bay, partialTick) / COMES_DOWN;
        return since >= 1.0F ? 0.0F : (1.0F - since) * (1.0F - since) * ABOVE;
    }

    /* The letter of a drive, its top left corner where the pose stands, lit as the front's own. */
    private static void letter(final char letter, final PoseStack poses, final MultiBufferSource buffers) {
        final int index = letter - 'A';
        if (index < 0 || index >= LETTERS_IN_STRIP) {
            return;
        }
        poses.mulPose(Axis.YP.rotationDegrees(180));
        final float u0 = (float) index / LETTERS_IN_STRIP;
        final float u1 = u0 + 3.0F / (LETTERS_IN_STRIP * LETTER_STEP);
        final VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(LETTERS));
        final PoseStack.Pose at = poses.last();
        corner(out, at, 0, 0, u0, 0);
        corner(out, at, 0, -LETTER_H, u0, 1);
        corner(out, at, LETTER_W, -LETTER_H, u1, 1);
        corner(out, at, LETTER_W, 0, u1, 0);
    }

    private static void corner(final VertexConsumer out, final PoseStack.Pose at, final float x, final float y,
                               final float u, final float v) {
        out.addVertex(at, x * PIXEL, y * PIXEL, 0).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(at, 0, 0, 1);
    }
}
