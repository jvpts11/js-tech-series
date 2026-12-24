/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.Portables;
import dev.jstech.core.client.live.ILivePainter;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Draws a portable in a hand and on the ground as its model, held as the game holds an item (its item model says
 * how, higher and smaller than a flat item), its screen lit with what it shows at a glance: its start, then its lock.
 * In a slot and a frame it is its flat icon, which the game draws without this.
 */
public final class PortableItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final float HALF_TURN = 180.0F;

    private static @Nullable PortableItemRenderer made;

    private PortableItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** What the game asks a portable's item for to be drawn this way; the renderer is made the first time. */
    public static IClientItemExtensions extensions() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (made == null) {
                    made = new PortableItemRenderer();
                }
                return made;
            }

            /* A device whose screen is held up, on, is lifted before the chest: in both hands for a tablet. */
            @Override
            @Nullable
            public HumanoidModel.ArmPose getArmPose(final LivingEntity entity, final InteractionHand hand,
                                                    final ItemStack stack) {
                if (!(stack.getItem() instanceof PortableItem item) || !Portables.isOn(stack)
                        || Portables.shown(stack).closedAt() != PortableShown.HELD_UP) {
                    return null;
                }
                return (item.model().kind().twoHanded() ? PortableArmPoses.HELD_UP_IN_BOTH_HANDS
                        : PortableArmPoses.HELD_UP).getValue();
            }
        };
    }

    @Override
    public void renderByItem(final ItemStack stack, final ItemDisplayContext context, final PoseStack poses,
                             final MultiBufferSource buffers, final int light, final int overlay) {
        if (!(stack.getItem() instanceof PortableItem item)) {
            return;
        }
        final UUID id = Portables.id(stack);
        // Only a device on, and in a hand, lights its screen: on the ground it lies dark.
        final boolean lit = id != null && Portables.isOn(stack) && context != ItemDisplayContext.GROUND;
        final ILivePainter painter = lit ? (g, width, height, partialTick) -> MobileDisplay.paint(g, stack,
                item.model(), null, -1.0, -1.0) : null;
        final double distance = lit ? distance(stack, context, poses) : 0.0;
        poses.pushPose();
        poses.translate(0.5F, 0.0F, 0.5F);
        // The model's front looks north; a held item shows the face a flat item's picture is on, its south.
        poses.mulPose(Axis.YP.rotationDegrees(HALF_TURN));
        PortableBodies.draw(stack, item.model(), context, poses, buffers, light, overlay, new Glance(id), painter,
                distance);
        poses.popPose();
    }

    /*
     * How far the device is seen from, squared, in blocks: nothing for the player's own, which is before their eyes
     * wherever it is drawn, and for one in another's hand how far the pose is from the camera, which the game draws
     * everything in the world from.
     */
    private static double distance(final ItemStack stack, final ItemDisplayContext context, final PoseStack poses) {
        final LocalPlayer player = Minecraft.getInstance().player;
        if (context.firstPerson() || player != null && (player.getMainHandItem() == stack
                || player.getOffhandItem() == stack)) {
            return 0.0;
        }
        return poses.last().pose().getTranslation(new Vector3f()).lengthSquared();
    }

    /* The picture a device shows at a glance, one for each device. */
    private record Glance(@Nullable UUID device) {
    }
}
