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
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * The Crypto Shop Terminal in the world (computers/docs/design/teracoin.md, "The Crypto Shop Terminal"): the kiosk as
 * approved, two blocks tall, drawn from its lower block, and its name on the little screen of its topper, so a player
 * tells a network's terminals apart.
 */
@PaletteHolder
public final class CryptoShopTerminalRenderer implements IKitExtras<CryptoShopTerminalBlockEntity> {

    /** The name lit on the topper's screen. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "block/crypto_shop_terminal",
            new Colours(0xFF39D6C4));
    /* The topper's screen in the model, in pixels: its middle across, its middle up, and its face's depth. */
    private static final float SCREEN_Y = 30.5F;
    private static final float SCREEN_Z = -3.02F;
    private static final float SCREEN_W = 9.0F;
    private static final float PIXEL = 1.0F / 16.0F;
    /* The fewest letters' width the name is sized for, so a short name is not drawn huge. */
    private static final int LEAST_WIDTH = 36;

    private CryptoShopTerminalRenderer() {
    }

    public static BlockEntityRenderer<CryptoShopTerminalBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<CryptoShopTerminalBlockEntity>look(ComputingLooks.CRYPTO_SHOP_TERMINAL)
                .extras(new CryptoShopTerminalRenderer()).build();
    }

    @Override
    public void draw(final CryptoShopTerminalBlockEntity terminal, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final Font font = Minecraft.getInstance().font;
        final String name = terminal.terminalName().toUpperCase(Locale.ROOT);
        final int width = Math.max(LEAST_WIDTH, font.width(name));
        final float scale = SCREEN_W * PIXEL / width;
        poses.pushPose();
        poses.translate(0, SCREEN_Y * PIXEL, SCREEN_Z * PIXEL);
        poses.mulPose(Axis.YP.rotationDegrees(180));
        poses.scale(scale, -scale, scale);
        font.drawInBatch(name, -font.width(name) / 2.0F, -4.0F, PALETTE.get().name(), false, poses.last().pose(),
                buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        poses.popPose();
    }

    /** The name lit on the topper's screen. */
    private record Colours(int name) {
    }
}
