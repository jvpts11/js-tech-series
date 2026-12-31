/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.DesktopItems;
import dev.jstech.computers.client.os.PixTexture;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import dev.jstech.computers.os.fs.ColourPicture;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

/**
 * The pictures of the page a browser shows (computers/docs/design/internet.md), by their addresses as the page writes
 * them: an item's or a block's own from the game, and the files its server sent, kept until the page is left.
 */
public final class PagePictures {

    private final Map<String, PixTexture> came = new HashMap<>();

    private static final Set<PagePictures> KEPT = Collections.newSetFromMap(new WeakHashMap<>());
    /** The side of an item's or a block's picture, in its own dots. */
    static final int GAME_SIDE = 16;

    public PagePictures() {
        KEPT.add(this);
    }

    /** Takes a picture the server sent; false for one that is none, whose words stay in its place. */
    public boolean accept(final BrowsePicturePayload payload) {
        final ColourPicture image = ColourPicture.decode(payload.picture());
        if (image == null) {
            return false;
        }
        final PixTexture before = came.put(payload.src(), PixTexture.of(image));
        if (before != null) {
            before.release();
        }
        return true;
    }

    /** Lets go of them all: the page is left. */
    public void forget() {
        came.values().forEach(PixTexture::release);
        came.clear();
    }

    /** Lets go of every page's, the world left. */
    public static void forgetAll() {
        KEPT.forEach(PagePictures::forget);
    }

    /** The size a picture has of itself. */
    public IPageMetrics.Size size(final String src) {
        if (WebInline.Picture.ofTheGame(src)) {
            return new IPageMetrics.Size(GAME_SIDE, GAME_SIDE);
        }
        final PixTexture texture = came.get(src);
        return texture == null ? IPageMetrics.UNKNOWN : new IPageMetrics.Size(texture.width(), texture.height());
    }

    /** The texture of a picture a server sent, or null while it has not come. */
    @Nullable
    PixTexture sent(final String src) {
        return came.get(src);
    }

    /** Draws a picture into a box; false when there is nothing to draw, for its words to be written there. */
    public boolean draw(final GuiGraphics g, final String src, final int x, final int y, final int w, final int h) {
        if (src.startsWith(WebInline.ITEM)) {
            final Item item = itemOf(src);
            if (item == Items.AIR) {
                return false;
            }
            final float scale = Math.min(w, h) / (float) GAME_SIDE;
            g.pose().pushPose();
            g.pose().translate(x + (w - GAME_SIDE * scale) / 2.0f, y + (h - GAME_SIDE * scale) / 2.0f, 0);
            g.pose().scale(scale, scale, 1.0f);
            DesktopItems.item(g, new ItemStack(item), 0, 0);
            g.pose().popPose();
            return true;
        }
        if (src.startsWith(WebInline.BLOCK)) {
            final TextureAtlasSprite face = faceOf(src);
            if (face == null) {
                return false;
            }
            g.blit(x, y, 0, w, h, face);
            return true;
        }
        final PixTexture texture = came.get(src);
        if (texture == null) {
            return false;
        }
        texture.draw(g, x, y, w, h);
        return true;
    }

    /** The item an address names, or air for none. */
    static Item itemOf(final String src) {
        final ResourceLocation id = ResourceLocation.tryParse(src.substring(WebInline.ITEM.length()).strip());
        return id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
    }

    /** The face a block shows, as its own model names it; null for an address that names no block. */
    @Nullable
    static TextureAtlasSprite faceOf(final String src) {
        final ResourceLocation id = ResourceLocation.tryParse(src.substring(WebInline.BLOCK.length()).strip());
        final Block block = id == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(id);
        return block == Blocks.AIR ? null : Minecraft.getInstance().getBlockRenderer().getBlockModelShaper()
                .getParticleIcon(block.defaultBlockState());
    }

    /** The addresses of the files that came, for the client tests. */
    public List<String> cameFrom() {
        return List.copyOf(came.keySet());
    }
}
