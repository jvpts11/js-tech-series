/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

/**
 * What a video is: how wide and how tall its pictures are, and the most of them there are in a second. Both sides are
 * even, as its colour is kept once for every two by two pixels.
 *
 * @param width  its pictures' width, in pixels
 * @param height their height
 * @param rate   the most pictures a second it shows; one taken by a game that slowed down shows fewer in places
 */
public record VideoShape(int width, int height, int rate) {

    /** The longest side a video may have: a 4K screen's, and as much again for one on its side. */
    public static final int MOST_SIDE = 4096;
    /** The most pictures a second a video may say it shows. */
    public static final int MOST_RATE = 240;

    /** @throws IllegalArgumentException for a size or a rate no video has */
    public VideoShape {
        if (!holds(width, height) || rate < 1 || rate > MOST_RATE) {
            throw new IllegalArgumentException("no video is " + width + " by " + height + " at " + rate);
        }
    }

    /** Whether a video may have pictures of that size. */
    public static boolean holds(final int width, final int height) {
        return width >= 2 && height >= 2 && width <= MOST_SIDE && height <= MOST_SIDE && (width & 1) == 0
                && (height & 1) == 0;
    }

    /**
     * The largest picture of the shape {@code across} by {@code down} that a source of that size holds and that has no
     * more rows than {@code mostRows}: never larger than what it is taken from. Its width comes out a multiple of
     * eight, as a graphics card hands pictures over, and its height even.
     */
    public static VideoShape within(final int sourceWidth, final int sourceHeight, final int across, final int down,
                                    final int mostRows, final int rate) {
        int height = Math.min(Math.min(sourceHeight, sourceWidth * down / across), mostRows);
        int width = height * across / down;
        if (width > MOST_SIDE) {
            width = MOST_SIDE;
            height = width * down / across;
        }
        return new VideoShape(Math.max(8, width & ~7), Math.max(2, height & ~1), rate);
    }
}
