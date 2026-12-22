/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

/**
 * Where a video's pictures are taken from: a part of a texture, its sides from 0 to 1 of it. A picture the game drew
 * itself is stored from its foot up, so its top is the larger of the two.
 *
 * @param texture the texture's number on the graphics card
 * @param across  how many of its pixels across the part is
 */
public record VideoSource(int texture, float left, float top, float right, float foot, int across) {

    /**
     * The part of the shape {@code width} by {@code height} about the middle of a texture of {@code textureWidth} by
     * {@code textureHeight} the game drew, as large as fits.
     */
    public static VideoSource middle(final int texture, final int textureWidth, final int textureHeight,
                                     final int width, final int height) {
        final double scale = Math.min((double) textureWidth / width, (double) textureHeight / height);
        final double across = width * scale;
        final double down = height * scale;
        final float left = (float) ((textureWidth - across) / 2 / textureWidth);
        final float low = (float) ((textureHeight - down) / 2 / textureHeight);
        return new VideoSource(texture, left, 1.0F - low, 1.0F - left, low, (int) Math.round(across));
    }
}
