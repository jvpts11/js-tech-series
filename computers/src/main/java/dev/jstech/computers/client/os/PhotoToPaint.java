/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.core.client.audio.media.MediaCache;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/**
 * A photograph a portable took, made a picture Paint draws on: brought down to the largest canvas Paint has, its shape
 * kept, each pixel the nearest of Paint's colours. The photograph itself is left as it is.
 */
final class PhotoToPaint {

    private PhotoToPaint() {
    }

    /**
     * Hands {@code ready} the photograph the PNG file holding {@code content} names, as a picture of Paint's, once it
     * has come and been made one; null when the file names none, or it does not read.
     */
    static void open(final String content, final Consumer<PixImage> ready) {
        final RecordingFile file = RecordingFile.read(content);
        if (file == null) {
            ready.accept(null);
            return;
        }
        MediaCache.fetch(file.media(), kept -> CompletableFuture
                .supplyAsync(() -> read(kept), Util.backgroundExecutor())
                .thenAcceptAsync(ready, Minecraft.getInstance()));
    }

    @Nullable
    private static PixImage read(final Path file) {
        try (InputStream in = Files.newInputStream(file); NativeImage photo = NativeImage.read(in)) {
            final int side = Math.max(photo.getWidth(), photo.getHeight());
            final int most = Math.min(PixImage.MAX_SIDE, side);
            final int width = Math.max(1, photo.getWidth() * most / side);
            final int height = Math.max(1, photo.getHeight() * most / side);
            try (NativeImage small = new NativeImage(width, height, false)) {
                photo.resizeSubRectTo(0, 0, photo.getWidth(), photo.getHeight(), small);
                final PixImage picture = new PixImage(width, height);
                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {
                        final int abgr = small.getPixelRGBA(x, y);
                        // The game keeps its pictures' colours the other way round.
                        picture.set(x, y, PixImage.nearest((abgr & 0xFF) << 16 | abgr & 0xFF00 | abgr >> 16 & 0xFF));
                    }
                }
                return picture;
            }
        } catch (final IOException | IllegalArgumentException unreadable) {
            return null;
        }
    }
}
