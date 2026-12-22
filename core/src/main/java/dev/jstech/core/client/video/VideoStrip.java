/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.core.JsCore;
import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.video.VideoDecoder;
import dev.jstech.core.video.VideoFile;
import dev.jstech.core.video.VideoFrame;
import dev.jstech.core.video.VideoIndex;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A video from end to end in one small picture: some of its pictures side by side, evenly apart, as a player shows
 * under the one it plays to go to any of it. Made off the game's thread; there is none until it is.
 */
public final class VideoStrip implements AutoCloseable {

    private final int count;
    private final int width;
    private final int height;
    @Nullable
    private ResourceLocation texture;
    private boolean closed;

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    private static long made;

    /** Makes one of {@code count} pictures, each {@code width} by {@code height}, of the video in {@code file}. */
    public VideoStrip(final Path file, final int count, final int width, final int height) {
        this.count = count;
        this.width = width;
        this.height = height;
        CompletableFuture.supplyAsync(() -> draw(file, count, width, height), Util.backgroundExecutor())
                .thenAcceptAsync(this::keep, Minecraft.getInstance());
    }

    /** Its texture, {@link #width()} by {@link #height()}, or null while it is being made. */
    @Nullable
    public ResourceLocation texture() {
        return texture;
    }

    /** How wide the whole of it is. */
    public int width() {
        return count * width;
    }

    public int height() {
        return height;
    }

    @Override
    public void close() {
        closed = true;
        if (texture != null) {
            Minecraft.getInstance().getTextureManager().release(texture);
            texture = null;
        }
    }

    private void keep(@Nullable final NativeImage image) {
        if (image == null) {
            return;
        }
        if (closed) {
            image.close();
            return;
        }
        texture = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "video_strip/" + made++);
        Minecraft.getInstance().getTextureManager().register(texture, new DynamicTexture(image));
    }

    /* The nearest whole picture to each place, which is drawn on its own, so a long video takes no longer. */
    @Nullable
    private static NativeImage draw(final Path file, final int count, final int width, final int height) {
        final NativeImage image = new NativeImage(count * width, height, false);
        try (VideoFile video = VideoFile.open(file)) {
            final VideoIndex index = video.index();
            final VideoDecoder decoder = new VideoDecoder(index.shape(), null, 1);
            int drawn = -1;
            VideoFrame frame = null;
            for (int n = 0; n < count; n++) {
                final int whole = index.wholeBefore(index.shownAt((2L * n + 1) * index.millis() / (2L * count)));
                if (whole != drawn) {
                    drawn = whole;
                    frame = decoder.decode(video.packet(whole));
                }
                put(frame, image, n * width, width, height);
            }
            return image;
        } catch (final IOException | RuntimeException unreadable) {
            LOGGER.warn("Could not draw a video's strip: {}", unreadable.getMessage());
            image.close();
            return null;
        }
    }

    /* The middle of {@code frame} of the shape of a place of the strip, brought to its size. */
    private static void put(final VideoFrame frame, final NativeImage image, final int left, final int width,
                            final int height) {
        final double scale = Math.min((double) frame.width() / width, (double) frame.height() / height);
        final double fromX = (frame.width() - width * scale) / 2;
        final double fromY = (frame.height() - height * scale) / 2;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                final int argb = frame.argb((int) (fromX + (x + 0.5) * scale), (int) (fromY + (y + 0.5) * scale));
                // The game keeps its pictures' colours the other way round.
                image.setPixelRGBA(left + x, y, FastColor.ABGR32.fromArgb32(argb));
            }
        }
    }
}
