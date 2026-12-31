/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.item.SeismicMapItem;
import dev.jstech.computers.registry.ComputingComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * A Seismic Map in the hand of whoever looks through their own eyes (computers/docs/design/servers-and-racks.md): held
 * square in front of them with both hands, brought up as they look down, as the game's own map is; with something in
 * the other hand, small on the side of the hand that has it.
 */
public final class SeismicMapInHand {

    /* How far before the eyes the map is, and how far down it hangs while it is not looked at. */
    private static final float AWAY = -0.72F;
    private static final float LOW = 0.04F;
    private static final float RISES = -0.5F;
    private static final float DROPS = -1.2F;
    private static final float LEANS = -85.0F;
    /* The map's width, in blocks, before its picture is made as large as two hands hold it. */
    private static final float SHEET = 0.42F;
    private static final float TWO_HANDS = 2.0F;
    /* The player looks at it whole from this many degrees down, less a little. */
    private static final float LOOKED_AT = 45.0F;
    private static final float LITTLE = 0.1F;

    private SeismicMapInHand() {
    }

    /** Draws the map this way from now on, once, from the client's set-up. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(RenderHandEvent.class, SeismicMapInHand::onHand);
    }

    private static void onHand(final RenderHandEvent event) {
        final ItemStack held = event.getItemStack();
        final LocalPlayer player = Minecraft.getInstance().player;
        final String map = held.getItem() instanceof SeismicMapItem ? held.get(ComputingComponents.SEISMIC_MAP.get())
                : null;
        final ResourceLocation picture = map == null || player == null ? null : SeismicMapPicture.of(map);
        if (picture == null) {
            return;
        }
        event.setCanceled(true);
        final PoseStack poses = event.getPoseStack();
        poses.pushPose();
        if (event.getHand() == InteractionHand.MAIN_HAND && player.getOffhandItem().isEmpty()) {
            twoHands(player, poses, event.getMultiBufferSource(), event.getPackedLight(),
                    event.getInterpolatedPitch(), event.getEquipProgress(), event.getSwingProgress());
        } else {
            final HumanoidArm arm = event.getHand() == InteractionHand.MAIN_HAND ? player.getMainArm()
                    : player.getMainArm().getOpposite();
            oneHand(poses, arm == HumanoidArm.RIGHT ? 1 : -1, event.getEquipProgress(), event.getSwingProgress());
        }
        SeismicMapItemRenderer.sheet(poses, event.getMultiBufferSource(), picture, SHEET, event.getPackedLight());
        poses.popPose();
    }

    /* Square in front, between the two hands, brought up the further down the player looks. */
    private static void twoHands(final LocalPlayer player, final PoseStack poses, final MultiBufferSource buffers,
                                 final int light, final float pitch, final float equip, final float swing) {
        final float root = Mth.sqrt(swing);
        poses.translate(0.0F, Mth.sin(swing * Mth.PI) / 10.0F, -0.4F * Mth.sin(root * Mth.PI));
        final float up = up(pitch);
        poses.translate(0.0F, LOW + equip * DROPS + up * RISES, AWAY);
        poses.mulPose(Axis.XP.rotationDegrees(up * LEANS));
        if (!player.isInvisible()) {
            poses.pushPose();
            poses.mulPose(Axis.YP.rotationDegrees(90.0F));
            hand(player, poses, buffers, light, HumanoidArm.RIGHT);
            hand(player, poses, buffers, light, HumanoidArm.LEFT);
            poses.popPose();
        }
        poses.mulPose(Axis.XP.rotationDegrees(Mth.sin(root * Mth.PI) * 20.0F));
        poses.scale(TWO_HANDS, TWO_HANDS, TWO_HANDS);
    }

    /* On the side of the hand that has it, and swung with it. */
    private static void oneHand(final PoseStack poses, final int side, final float equip, final float swing) {
        poses.translate(side * 0.5F, -0.2F + equip * DROPS, -0.75F);
        final float root = Mth.sqrt(swing);
        final float over = Mth.sin(root * Mth.PI);
        poses.translate(side * -0.5F * over, 0.4F * Mth.sin(root * Mth.TWO_PI) - 0.3F * over,
                -0.3F * Mth.sin(swing * Mth.PI));
        poses.mulPose(Axis.XP.rotationDegrees(over * -45.0F));
        poses.mulPose(Axis.YP.rotationDegrees(side * over * -30.0F));
    }

    /* One of the player's own arms, reaching the map's lower corner on its side. */
    private static void hand(final LocalPlayer player, final PoseStack poses, final MultiBufferSource buffers,
                             final int light, final HumanoidArm arm) {
        if (!(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player)
                instanceof PlayerRenderer renderer)) {
            return;
        }
        final float side = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poses.pushPose();
        poses.mulPose(Axis.YP.rotationDegrees(92.0F));
        poses.mulPose(Axis.XP.rotationDegrees(45.0F));
        poses.mulPose(Axis.ZP.rotationDegrees(side * -41.0F));
        poses.translate(side * 0.3F, -1.1F, 0.45F);
        if (arm == HumanoidArm.RIGHT) {
            renderer.renderRightHand(poses, buffers, light, player);
        } else {
            renderer.renderLeftHand(poses, buffers, light, player);
        }
        poses.popPose();
    }

    /* How far up the map is brought for a player looking {@code pitch} degrees down, from 0 to 1, eased. */
    private static float up(final float pitch) {
        final float level = Mth.clamp(1.0F - pitch / LOOKED_AT + LITTLE, 0.0F, 1.0F);
        return 0.5F - Mth.cos(level * Mth.PI) * 0.5F;
    }
}
