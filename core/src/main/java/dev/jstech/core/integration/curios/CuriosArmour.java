/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.integration.curios;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.client.model.kit.KitArmorModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

/** Armour drawn with a model of the Core's, worn in a Curios slot: drawn there as in its own slot. */
final class CuriosArmour implements ICurioRenderer {

    /** Tells Curios of every such piece registered. */
    static void start() {
        KitArmorModel.pieces().forEach(item -> CuriosRendererRegistry.register(item, CuriosArmour::new));
    }

    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
            final ItemStack stack, final SlotContext slotContext, final PoseStack matrixStack,
            final RenderLayerParent<T, M> renderLayerParent, final MultiBufferSource renderTypeBuffer,
            final int light, final float limbSwing, final float limbSwingAmount, final float partialTicks,
            final float ageInTicks, final float netHeadYaw, final float headPitch) {
        if (renderLayerParent.getModel() instanceof HumanoidModel<?> body) {
            KitArmorModel.drawOn(stack, slotContext.entity(), body, matrixStack, light);
        }
    }
}
