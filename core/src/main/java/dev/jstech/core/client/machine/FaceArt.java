/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.core.client.model.kit.ItemPictures;
import dev.jstech.core.machine.FaceLayers;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.ItemPiece;
import dev.jstech.core.model.ItemRelief;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

/**
 * A machine's face as drawn by its mod: the still picture of the machine, as large as the face, and over it the layers
 * that move as it works, cut from a sheet of them, with the very items it works, dot for dot as their pictures are.
 *
 * @param still  the picture of the machine
 * @param sheet  the sheet the layers are cut from
 * @param layers what of it moves, and when
 */
@ApiStatus.Experimental
public record FaceArt(ResourceLocation still, ResourceLocation sheet, FaceLayers layers) {

    private static final int CHANNEL = 0xFF;
    private static final float FULL = 255.0F;
    private static final int WHITE = 0xFFFFFF;
    /* An item's size on the face, half of it, and what of a block's side shows: its middle, its rim left out. */
    private static final int ITEM = 16;
    private static final int HALF = ITEM / 2;
    private static final int BLOCK_FROM = 2;
    private static final int BLOCK_TO = 14;
    private static final int QUARTER = 90;
    /* How strong the edge of light and the edge of shade of a block's piece are. */
    private static final int LIT_TOP = 89;
    private static final int LIT_LEFT = 51;
    private static final int DARK_FOOT = 128;
    private static final int DARK_RIGHT = 102;

    public FaceArt {
        Objects.requireNonNull(still, "still");
        Objects.requireNonNull(sheet, "sheet");
        Objects.requireNonNull(layers, "layers");
    }

    /** Draws the face at {@code work}, its top left at ({@code x}, {@code y}) on the screen. */
    public void draw(final GuiGraphics g, final int x, final int y, final FaceWork work) {
        g.blit(this.still, x, y, 0, 0, MachineScreenLayout.FACE_WIDTH, MachineScreenLayout.FACE_HEIGHT,
                MachineScreenLayout.FACE_WIDTH, MachineScreenLayout.FACE_HEIGHT);
        final AbstractTexture cut = Minecraft.getInstance().getTextureManager().getTexture(this.sheet);
        GlStateManager._bindTexture(cut.getId());
        final int sheetWidth = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        final int sheetHeight = GlStateManager._getTexLevelParameter(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        for (final FaceLayers.Layer layer : this.layers.layers()) {
            if (!layer.mode().isEmpty() && !layer.mode().equals(work.channels().mode())) {
                continue;
            }
            final double time = layer.once() ? work.once() : work.time();
            if (layer.items()) {
                final ItemStack item = work.channels().item(layer.channel());
                if (!item.isEmpty()) {
                    this.layers.itemsAt(layer, work.stage(), time).forEach(at -> item(g, item, x + at.x(), y + at.y(),
                            at.piece(), at.quarters()));
                }
                continue;
            }
            this.layers.cellAt(layer, work.stage(), time).ifPresent(at -> cell(g, at, x, y, layer, work.channels(),
                    sheetWidth, sheetHeight));
        }
    }

    private void cell(final GuiGraphics g, final FaceLayers.CellAt at, final int x, final int y,
                      final FaceLayers.Layer layer, final WorkChannels channels, final int sheetWidth,
                      final int sheetHeight) {
        final int colour = layer.channel().isEmpty() ? WHITE : channels.colour(layer.channel(), WHITE);
        // What is drawn so far goes first: this is drawn at once, in a colour and a light of its own.
        g.flush();
        RenderSystem.enableBlend();
        if (layer.light()) {
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        } else {
            RenderSystem.defaultBlendFunc();
        }
        g.setColor((colour >>> 16 & CHANNEL) / FULL, (colour >>> 8 & CHANNEL) / FULL, (colour & CHANNEL) / FULL, 1.0F);
        g.blit(this.sheet, x + at.x(), y + at.y(), at.cell().x(), at.cell().y(), at.cell().w(), at.cell().h(),
                sheetWidth, sheetHeight);
        g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    /*
     * An item, or a piece of one, its whole's middle at ({@code x}, {@code y}), dot for dot: a block's shows the middle
     * of its side, cut out by an edge of light and one of shade. One with no picture of its own is drawn as in a slot.
     */
    private static void item(final GuiGraphics g, final ItemStack stack, final int x, final int y,
                             final ItemPiece piece, final int quarters) {
        final Optional<ItemPictures.Drawn> drawn = ItemPictures.of(stack);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        if (drawn.isEmpty()) {
            if (piece == ItemPiece.WHOLE || piece == ItemPiece.CUT_1 || piece == ItemPiece.BIT_1) {
                final float size = piece == ItemPiece.WHOLE ? 1.0F : 0.5F;
                g.pose().scale(size, size, 1.0F);
                g.renderItem(stack, -HALF, -HALF);
            }
            g.pose().popPose();
            return;
        }
        g.pose().mulPose(new Quaternionf().rotationZ(quarters * QUARTER * Mth.DEG_TO_RAD));
        final ItemRelief.Picture picture = drawn.get().picture();
        final boolean block = picture.cube();
        final int left = block ? Math.clamp(piece.left(ITEM), BLOCK_FROM, BLOCK_TO) : piece.left(ITEM);
        final int top = block ? Math.clamp(piece.top(ITEM), BLOCK_FROM, BLOCK_TO) : piece.top(ITEM);
        final int right = block ? Math.clamp(piece.right(ITEM), BLOCK_FROM, BLOCK_TO) : piece.right(ITEM);
        final int bottom = block ? Math.clamp(piece.bottom(ITEM), BLOCK_FROM, BLOCK_TO) : piece.bottom(ITEM);
        final float dots = picture.side() / (float) ITEM;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(drawn.get().sheet(), left - HALF, top - HALF, right - left, bottom - top,
                drawn.get().left() + left * dots, drawn.get().top() + top * dots, Math.round((right - left) * dots),
                Math.round((bottom - top) * dots), ItemPictures.SHEET, ItemPictures.SHEET);
        RenderSystem.disableBlend();
        g.pose().popPose();
        if (block) {
            edge(g, x, y, new int[] {left - HALF, top - HALF, right - HALF, bottom - HALF}, quarters);
        }
    }

    /* The lit top and left and the shaded foot and right of a block's piece, where the light is however it turned. */
    private static void edge(final GuiGraphics g, final int x, final int y, final int[] box, final int quarters) {
        int[] turned = box;
        for (int i = 0; i < Math.floorMod(quarters, 4); i++) {
            turned = new int[] {-turned[3], turned[0], -turned[1], turned[2]};
        }
        final int left = x + turned[0];
        final int top = y + turned[1];
        final int right = x + turned[2];
        final int bottom = y + turned[3];
        MachineArt.hline(g, left, right, top, LIT_TOP << 24 | WHITE);
        MachineArt.vline(g, left, top + 1, bottom, LIT_LEFT << 24 | WHITE);
        MachineArt.hline(g, left, right, bottom - 1, DARK_FOOT << 24);
        MachineArt.vline(g, right - 1, top, bottom - 1, DARK_RIGHT << 24);
    }
}
