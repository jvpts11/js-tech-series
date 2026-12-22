/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.accessories;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.client.model.kit.KitArmorModel;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Armour drawn with a model of the Core's, worn in an Accessories slot: drawn there as in its own slot. */
final class AccessoriesArmour implements AccessoryRenderer {

    /** Tells Accessories of every such piece registered. */
    static void start() {
        KitArmorModel.pieces().forEach(item ->
                AccessoriesRendererRegistry.registerRenderer(item, AccessoriesArmour::new));
    }

    @Override
    public <M extends LivingEntity> void render(
            final ItemStack stack, final SlotReference reference, final PoseStack matrices,
            final EntityModel<M> model, final MultiBufferSource multiBufferSource, final int light,
            final float limbSwing, final float limbSwingAmount, final float partialTicks, final float ageInTicks,
            final float netHeadYaw, final float headPitch) {
        if (model instanceof HumanoidModel<?> body) {
            KitArmorModel.drawOn(stack, reference.entity(), body, matrices, light);
        }
    }
}
