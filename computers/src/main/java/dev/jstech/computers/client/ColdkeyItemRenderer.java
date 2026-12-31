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
            "textures/model/coldkey/vaultis_coldkey_held.png");
    /* The big device is 16 texels by 9; its screen from (1.8, 2.5) to (9.8, 6.8) of them, from its top left. */
    private static final float TALL = 9F / 16F;
    private static final float SCREEN_X = 1.8F / 16F;
    private static final float SCREEN_TOP = 2.5F / 16F;
    private static final float SCREEN_W = 8F / 16F;
    /* Three lines of the font on the screen, with a little room round them. */
    private static final float LINE_PITCH = 10F;
    /* The device's picture in texels, where its plug meets its body, and how big it is in a port beside a stick. */
    private static final float TEXELS = 16F;
    private static final float HIGH = 9F;
    private static final float JOINT = 13F;
    private static final float PORT_SCALE = 0.32F;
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

    /**
     * Draws a Coldkey plugged into a USB port, the pose standing at the middle of the port with +x into it, y across
     * and its screen up on -z: its body out of the case, its plug inside, as long as a flash drive is.
     */
    static void plugged(final PoseStack poses, final MultiBufferSource buffers, final int light, final int overlay) {
        final VertexConsumer vc = buffers.getBuffer(RenderType.entityCutoutNoCull(HELD));
        poses.pushPose();
        poses.scale(PORT_SCALE, PORT_SCALE, PORT_SCALE);
        // Its middle is half a texel under the middle of its picture, whose top row is its two buttons.
        poses.translate(-JOINT / TEXELS, 0F, 0F);
        slab(vc, poses, new float[] {0F, 1F, JOINT, 8F}, 1.5F, light, overlay);
        slab(vc, poses, new float[] {JOINT, 3F, 15F, 6F}, 0.5F, light, overlay);
        slab(vc, poses, new float[] {2.5F, 0F, 4F, 1F}, 0.75F, light, overlay);
        slab(vc, poses, new float[] {7.5F, 0F, 9F, 1F}, 0.75F, light, overlay);
        poses.popPose();
    }

    /*
     * A piece of the device lying in a port: the rectangle {@code cut} of its picture, in texels from its top left,
     * on its two broad faces, {@code half} of them thick to each side, its edges in the picture's own border.
     */
    private static void slab(final VertexConsumer vc, final PoseStack poses, final float[] cut, final float half,
                             final int light, final int overlay) {
        final PoseStack.Pose pose = poses.last();
        final float x0 = cut[0] / TEXELS;
        final float x1 = cut[2] / TEXELS;
        final float y0 = (cut[1] - HIGH / 2F) / TEXELS;
        final float y1 = (cut[3] - HIGH / 2F) / TEXELS;
        final float z = half / TEXELS;
        final float[] uv = {cut[0] / TEXELS, cut[1] / HIGH, cut[2] / TEXELS, cut[3] / HIGH};
        final float[] rim = {uv[0], uv[1], uv[0] + 1F / 64F, uv[1] + 1F / 36F};
        side(vc, pose, new float[][] {{x0, y0, -z}, {x1, y0, -z}, {x1, y1, -z}, {x0, y1, -z}}, uv, light, overlay);
        side(vc, pose, new float[][] {{x0, y0, z}, {x1, y0, z}, {x1, y1, z}, {x0, y1, z}}, rim, light, overlay);
        side(vc, pose, new float[][] {{x0, y0, -z}, {x0, y0, z}, {x0, y1, z}, {x0, y1, -z}}, rim, light, overlay);
        side(vc, pose, new float[][] {{x1, y0, -z}, {x1, y0, z}, {x1, y1, z}, {x1, y1, -z}}, rim, light, overlay);
        side(vc, pose, new float[][] {{x0, y0, -z}, {x1, y0, -z}, {x1, y0, z}, {x0, y0, z}}, rim, light, overlay);
        side(vc, pose, new float[][] {{x0, y1, -z}, {x1, y1, -z}, {x1, y1, z}, {x0, y1, z}}, rim, light, overlay);
    }

    /* One face of a piece, its corners round it from the picture's top left. */
    private static void side(final VertexConsumer vc, final PoseStack.Pose pose, final float[][] corners,
                             final float[] uv, final int light, final int overlay) {
        final float[][] at = {{uv[0], uv[1]}, {uv[2], uv[1]}, {uv[2], uv[3]}, {uv[0], uv[3]}};
        for (int i = 0; i < corners.length; i++) {
            vc.addVertex(pose, corners[i][0], corners[i][1], corners[i][2]).setColor(-1).setUv(at[i][0], at[i][1])
                    .setOverlay(overlay == 0 ? OverlayTexture.NO_OVERLAY : overlay).setLight(light)
                    .setNormal(pose, 0F, 0F, -1F);
        }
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
