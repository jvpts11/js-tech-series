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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.registry.ComputingComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * A Seismic Map as the hand holds it and a frame hangs it: its parchment with the survey's picture on it, as the game's
 * own map shows; in a slot, on the ground and without a picture, its flat icon.
 */
public final class SeismicMapItemRenderer extends BlockEntityWithoutLevelRenderer {

    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/item/seismic_map.png");
    private static @Nullable SeismicMapItemRenderer made;

    private SeismicMapItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** What the game asks a Seismic Map's item for to be drawn this way; the renderer is made the first time. */
    public static IClientItemExtensions extensions() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (made == null) {
                    made = new SeismicMapItemRenderer();
                }
                return made;
            }
        };
    }

    /** Draws {@code picture} upright round the pose's middle, {@code wide} blocks across, facing the viewer. */
    static void sheet(final PoseStack poses, final MultiBufferSource buffers, final ResourceLocation picture,
                      final float wide, final int light) {
        quad(buffers.getBuffer(RenderType.entityCutoutNoCull(picture)), poses, -wide / 2.0F, wide / 2.0F, 0.0F, -1,
                light, 0);
    }

    @Override
    public void renderByItem(final ItemStack stack, final ItemDisplayContext context, final PoseStack poses,
                             final MultiBufferSource buffers, final int light, final int overlay) {
        final String map = context == ItemDisplayContext.GUI || context == ItemDisplayContext.GROUND ? null
                : stack.get(ComputingComponents.SEISMIC_MAP.get());
        final ResourceLocation picture = map == null ? null : SeismicMapPicture.of(map);
        // The picture carries its parchment and sheet round it, so one square draws the whole map.
        quad(buffers.getBuffer(RenderType.entityCutoutNoCull(picture == null ? ICON : picture)), poses, 0F, 1F, 0.5F,
                -1, light, overlay);
    }

    /* A square from {@code from} to {@code to} on the item's face at depth {@code z}, of {@code colour}. */
    private static void quad(final VertexConsumer vc, final PoseStack poses, final float from, final float to,
                             final float z, final int colour, final int light, final int overlay) {
        final PoseStack.Pose pose = poses.last();
        vertex(vc, pose, from, from, z, 0F, 1F, colour, light, overlay);
        vertex(vc, pose, to, from, z, 1F, 1F, colour, light, overlay);
        vertex(vc, pose, to, to, z, 1F, 0F, colour, light, overlay);
        vertex(vc, pose, from, to, z, 0F, 0F, colour, light, overlay);
    }

    private static void vertex(final VertexConsumer vc, final PoseStack.Pose pose, final float x, final float y,
                               final float z, final float u, final float v, final int colour, final int light,
                               final int overlay) {
        vc.addVertex(pose, x, y, z).setColor(colour).setUv(u, v)
                .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay).setLight(light)
                .setNormal(pose, 0F, 0F, 1F);
    }
}
