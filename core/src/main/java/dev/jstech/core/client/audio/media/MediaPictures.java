/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.audio.media;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.core.JsCore;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.log.CoreLogs;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.slf4j.Logger;

/**
 * The pictures the server's store keeps, as textures a screen draws: fetched once, read off the game's thread, and
 * brought to a size a screen shows, as a camera's is many times larger than any glass it is looked at on. The ones
 * looked at last stay ready; the rest are let go, and read again when they are asked for.
 */
public final class MediaPictures {

    /** The longest side one is kept at. */
    public static final int SIDE = 1024;

    private static final Logger LOGGER = CoreLogs.MEDIA.logger();
    /* How many stay ready. */
    private static final int KEPT = 12;
    private static final Map<String, Shown> READY = new LinkedHashMap<>(KEPT, 0.75F, true);
    private static final Set<String> COMING = new HashSet<>();
    private static long made;

    private MediaPictures() {
    }

    /**
     * A picture as a texture.
     *
     * @param width  how wide it is, no more than {@link #SIDE}
     * @param height how tall
     */
    public record Shown(ResourceLocation texture, int width, int height) {
    }

    /** The picture {@code media}, or null while it is on its way or when it is none. */
    @Nullable
    public static Shown of(final MediaId media) {
        final Shown ready = READY.get(media.hash());
        if (ready == null && COMING.add(media.hash())) {
            MediaCache.fetch(media, file -> CompletableFuture.supplyAsync(() -> read(file), Util.backgroundExecutor())
                    .thenAcceptAsync(image -> keep(media.hash(), image), Minecraft.getInstance()));
        }
        return ready;
    }

    /** Lets all of them go, as the player leaves the server. */
    public static void clear() {
        READY.values().forEach(MediaPictures::release);
        READY.clear();
        COMING.clear();
    }

    private static void keep(final String hash, @Nullable final NativeImage image) {
        // One that came after the player left, or that is no picture, is not kept; the latter is not asked again.
        if (image == null) {
            return;
        }
        if (!COMING.remove(hash)) {
            image.close();
            return;
        }
        final ResourceLocation name = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "media_picture/" + made++);
        final int width = image.getWidth();
        final int height = image.getHeight();
        final DynamicTexture texture = new DynamicTexture(image);
        texture.setFilter(true, false);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        Minecraft.getInstance().getTextureManager().register(name, texture);
        READY.put(hash, new Shown(name, width, height));
        final Iterator<Shown> oldest = READY.values().iterator();
        while (READY.size() > KEPT && oldest.hasNext()) {
            release(oldest.next());
            oldest.remove();
        }
    }

    private static void release(final Shown shown) {
        Minecraft.getInstance().getTextureManager().release(shown.texture());
    }

    /* The picture in {@code file}, no larger than is kept, or null when it does not read. */
    @Nullable
    private static NativeImage read(final Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            final NativeImage whole = NativeImage.read(in);
            final int side = Math.max(whole.getWidth(), whole.getHeight());
            if (side <= SIDE) {
                return whole;
            }
            final NativeImage small = new NativeImage(Math.max(1, whole.getWidth() * SIDE / side),
                    Math.max(1, whole.getHeight() * SIDE / side), false);
            whole.resizeSubRectTo(0, 0, whole.getWidth(), whole.getHeight(), small);
            whole.close();
            return small;
        } catch (final IOException | IllegalArgumentException unreadable) {
            LOGGER.warn("Could not read a picture: {}", unreadable.getMessage());
            return null;
        }
    }
}
