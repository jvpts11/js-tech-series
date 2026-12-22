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
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.ColdkeyData;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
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
 * A Vaultis Coldkey as the hand holds it (computers/docs/design/teracoin.md, "The cold wallet"): the device big, its
 * screen lit with its name, its address and the balance it last saw; in a slot, on the ground and in a frame, its flat
 * icon.
 */
@PaletteHolder
public final class ColdkeyItemRenderer extends BlockEntityWithoutLevelRenderer {

    /** The letters lit on the device's dark screen. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "item/vaultis_coldkey",
            new Colours(0xFFE8EEF2));
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/item/vaultis_coldkey.png");
    private static final ResourceLocation HELD = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/item/vaultis_coldkey_held.png");
    /* The big device is 16 texels by 9; its screen from (1.8, 2.5) to (9.8, 6.8) of them, from its top left. */
    private static final float TALL = 9F / 16F;
    private static final float SCREEN_X = 1.8F / 16F;
    private static final float SCREEN_TOP = 2.5F / 16F;
    private static final float SCREEN_W = 8F / 16F;
    /* Three lines of the font on the screen, with a little room round them. */
    private static final float LINE_PITCH = 10F;
    private static @Nullable ColdkeyItemRenderer made;

    private ColdkeyItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** What the game asks a Coldkey's item for to be drawn this way; the renderer is made the first time. */
    public static IClientItemExtensions extensions() {
        return new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (made == null) {
                    made = new ColdkeyItemRenderer();
                }
                return made;
            }
        };
    }

    /** The colour of the letters on a Coldkey's screen, for the wallet's drawing of it too. */
    public static int lit() {
        return PALETTE.get().lit();
    }

    @Override
    public void renderByItem(final ItemStack stack, final ItemDisplayContext context, final PoseStack poses,
                             final MultiBufferSource buffers, final int light, final int overlay) {
        final boolean hand = context.firstPerson() || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND
                || context == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if (!hand) {
            quad(buffers.getBuffer(RenderType.entityCutoutNoCull(ICON)), poses, 0F, 0F, 1F, 1F, light, overlay);
            return;
        }
        // The device big, its height its own, centred where the icon would be.
        final float bottom = (1F - TALL) / 2F;
        quad(buffers.getBuffer(RenderType.entityCutoutNoCull(HELD)), poses, 0F, bottom, 1F, bottom + TALL, light,
                overlay);
        final Font font = Minecraft.getInstance().font;
        final List<String> lines = lines(stack.getHoverName().getString(), ColdkeyItem.data(stack));
        float widest = 1F;
        for (final String line : lines) {
            widest = Math.max(widest, font.width(line));
        }
        final float scale = SCREEN_W * 0.9F / Math.max(widest, LINE_PITCH * lines.size() * 1.9F);
        poses.pushPose();
        // The screen's top left, a little in from it; the font draws down and right, so y is flipped.
        poses.translate(SCREEN_X + SCREEN_W * 0.05F, bottom + TALL - SCREEN_TOP - 0.01F, 0.501F);
        poses.scale(scale, -scale, scale);
        for (int i = 0; i < lines.size(); i++) {
            font.drawInBatch(lines.get(i), 0F, i * LINE_PITCH, lit(), false, poses.last().pose(), buffers,
                    Font.DisplayMode.NORMAL, 0, light);
        }
        poses.popPose();
    }

    /* The screen's lines: the name it goes by, its address shortened and the balance it last saw. */
    private static List<String> lines(final String name, final Optional<ColdkeyData> data) {
        if (data.isEmpty()) {
            return List.of(name, GameText.resolve(ColdkeyItem.SCREEN_UNSET));
        }
        return List.of(name, TeracoinAddress.shortForm(data.get().address()),
                Trc.format(data.get().lastSeen(), 2) + " " + Coin.TRC.symbol());
    }

    /* A rectangle from ({@code x0}, {@code y0}) to ({@code x1}, {@code y1}) on the item's face, its texture whole. */
    private static void quad(final VertexConsumer vc, final PoseStack poses, final float x0, final float y0,
                             final float x1, final float y1, final int light, final int overlay) {
        final PoseStack.Pose pose = poses.last();
        vertex(vc, pose, x0, y0, 0F, 1F, light, overlay);
        vertex(vc, pose, x1, y0, 1F, 1F, light, overlay);
        vertex(vc, pose, x1, y1, 1F, 0F, light, overlay);
        vertex(vc, pose, x0, y1, 0F, 0F, light, overlay);
    }

    private static void vertex(final VertexConsumer vc, final PoseStack.Pose pose, final float x, final float y,
                               final float u, final float v, final int light, final int overlay) {
        vc.addVertex(pose, x, y, 0.5F).setColor(-1).setUv(u, v)
                .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay).setLight(light)
                .setNormal(pose, 0F, 0F, 1F);
    }

    /** The letters lit on the device's screen. */
    private record Colours(int lit) {
    }
}
