/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.fs.PixImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A wallpaper out of focus, which is what stands behind a pane of frosted glass, and the light that comes from it: the
 * two strongest colours of its halves. Each picture is read once and kept, the least seen let go.
 */
final class WallpaperFrost {

    /** The frosted picture's size: eight of the wallpaper's texels to one of its. */
    static final int WIDE = 48;
    static final int TALL = 32;

    private static final int MOST = 8;
    private static final int OPAQUE = 0xFF << 24;
    /* How light the two colours of the light are, whatever the picture's are. */
    private static final double LIT = 236.0;
    private static final Map<String, Frost> KEPT = new LinkedHashMap<>(MOST, 0.75F, true);

    private WallpaperFrost() {
    }

    /** The wallpaper {@code desktop} hangs, out of focus; null while it hangs none that can be read. */
    @Nullable
    static Frost of(final DesktopState desktop) {
        final String chosen = desktop.prefs().wallpaper();
        final PixImage own = PixWallpaper.held(desktop.hostPos(), chosen);
        if (own != null) {
            final String key = chosen + "#" + own.hashCode();
            final Frost kept = KEPT.get(key);
            return kept != null ? kept : made(key, fromOwn(own));
        }
        final ResourceLocation picture = WallpaperPainter.of(desktop, chosen).picture(WallpaperPainter.hangsDark(desktop));
        final int width = desktop.view().width();
        final int height = desktop.view().height();
        final ResourceLocation wide = IWallpaper.isWide(width, height) ? WallpaperShelf.wide(picture) : null;
        return wide == null ? of(picture) : of(wide, IWallpaper.wideShown(width, height));
    }

    /** That picture, out of focus; null when it cannot be read. */
    @Nullable
    static Frost of(final ResourceLocation picture) {
        return of(picture, 0);
    }

    /* The same of the middle of it, that many of its texels across, or of all of it for none. */
    @Nullable
    private static Frost of(final ResourceLocation picture, final int across) {
        final String key = across == 0 ? picture.toString() : picture + "#" + across;
        final Frost kept = KEPT.get(key);
        if (kept != null) {
            return kept;
        }
        final int[] cells = fromFile(picture, across);
        return cells == null ? null : made(key, cells);
    }

    /*
     * The picture's cells as a texture the graphics card smooths as it draws it large, and its light, kept from now
     * on in place of the least seen.
     */
    private static Frost made(final String key, final int[] cells) {
        while (KEPT.size() >= MOST) {
            final String oldest = KEPT.keySet().iterator().next();
            Minecraft.getInstance().getTextureManager().release(KEPT.remove(oldest).texture());
        }
        final NativeImage image = new NativeImage(WIDE, TALL, false);
        for (int y = 0; y < TALL; y++) {
            for (int x = 0; x < WIDE; x++) {
                final int cell = cells[y * WIDE + x];
                // The game keeps a pixel's red in its lowest byte and its blue in the third.
                image.setPixelRGBA(x, y, OPAQUE | (cell & 0xFF) << 16 | cell & 0xFF00 | cell >> 16 & 0xFF);
            }
        }
        final DynamicTexture texture = new DynamicTexture(image);
        texture.setFilter(true, false);
        final ResourceLocation at = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "wallpaper_frost/" + Integer.toHexString(key.hashCode()));
        Minecraft.getInstance().getTextureManager().register(at, texture);
        final Frost made = new Frost(at, strongest(cells, 0, WIDE / 2), strongest(cells, WIDE / 2, WIDE));
        KEPT.put(key, made);
        return made;
    }

    @Nullable
    private static int[] fromFile(final ResourceLocation picture, final int across) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(picture);
                NativeImage image = NativeImage.read(in)) {
            final int shown = across == 0 ? image.getWidth() : Math.min(across, image.getWidth());
            final int left = (image.getWidth() - shown) / 2;
            final int[] cells = new int[WIDE * TALL];
            for (int y = 0; y < TALL; y++) {
                for (int x = 0; x < WIDE; x++) {
                    cells[y * WIDE + x] = average(shown, image.getHeight(), x, y, (px, py) -> {
                        final int pixel = image.getPixelRGBA(left + px, py);
                        return (pixel & 0xFF) << 16 | pixel & 0xFF00 | pixel >> 16 & 0xFF;
                    });
                }
            }
            return cells;
        } catch (final IOException unreadable) {
            return null;
        }
    }

    private static int[] fromOwn(final PixImage own) {
        final int[] cells = new int[WIDE * TALL];
        for (int y = 0; y < TALL; y++) {
            for (int x = 0; x < WIDE; x++) {
                cells[y * WIDE + x] = average(own.width(), own.height(), x, y, (px, py) -> {
                    final int index = own.get(px, py);
                    return PixImage.isTransparent(index) ? 0 : PixImage.colourOf(index) & 0xFFFFFF;
                });
            }
        }
        return cells;
    }

    /* The mean colour of what one cell covers of a picture that size. */
    private static int average(final int w, final int h, final int cellX, final int cellY, final IPixels pixels) {
        final int fromX = cellX * w / WIDE;
        final int toX = Math.max(fromX + 1, (cellX + 1) * w / WIDE);
        final int fromY = cellY * h / TALL;
        final int toY = Math.max(fromY + 1, (cellY + 1) * h / TALL);
        long r = 0;
        long g = 0;
        long b = 0;
        int seen = 0;
        for (int y = fromY; y < Math.min(h, toY); y++) {
            for (int x = fromX; x < Math.min(w, toX); x++) {
                final int pixel = pixels.at(x, y);
                r += pixel >> 16 & 0xFF;
                g += pixel >> 8 & 0xFF;
                b += pixel & 0xFF;
                seen++;
            }
        }
        final int n = Math.max(1, seen);
        return (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }

    /* The colour the cells between two columns lean to, each weighed by how much colour it has, as a bright light. */
    private static int strongest(final int[] cells, final int fromX, final int toX) {
        double r = 0;
        double g = 0;
        double b = 0;
        for (int y = 0; y < TALL; y++) {
            for (int x = fromX; x < toX; x++) {
                final int cell = cells[y * WIDE + x];
                final int cr = cell >> 16 & 0xFF;
                final int cg = cell >> 8 & 0xFF;
                final int cb = cell & 0xFF;
                final double colour = Math.max(cr, Math.max(cg, cb)) - Math.min(cr, Math.min(cg, cb));
                r += cr * colour * colour;
                g += cg * colour * colour;
                b += cb * colour * colour;
            }
        }
        final double most = Math.max(r, Math.max(g, b));
        if (most <= 0) {
            final int grey = (int) LIT;
            return OPAQUE | grey << 16 | grey << 8 | grey;
        }
        return OPAQUE | (int) (r / most * LIT) << 16 | (int) (g / most * LIT) << 8 | (int) (b / most * LIT);
    }

    /** A picture's pixels, each as red, green and blue. */
    @FunctionalInterface
    private interface IPixels {
        int at(int x, int y);
    }

    /**
     * A wallpaper out of focus.
     *
     * @param texture the picture, {@link #WIDE} by {@link #TALL}
     * @param from    the light of its left half
     * @param to      the light of its right half
     */
    record Frost(ResourceLocation texture, int from, int to) {
    }
}
