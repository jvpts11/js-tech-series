/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import org.jetbrains.annotations.Nullable;

/**
 * A picture as it is shown, a colour to every dot, read from either kind of picture file: the one a paint program
 * writes, whose dots name colours of the computers' one palette ({@link PixImage}), and the one that brings a palette
 * of its own, up to 255 colours chosen for that picture, which the ready-made websites come with. A paint program opens
 * the second too, each colour the nearest it has.
 *
 * <p>This class is pure and carries no Minecraft dependency.
 *
 * @param argb the dots, row after row, 0 where nothing is painted
 */
public record ColourPicture(int width, int height, int[] argb) {

    /** What a file with a palette of its own starts with. */
    public static final String MAGIC = "JSPIX2";

    private static final int OPAQUE = 0xFF000000;
    private static final int CHANNELS = 3;

    /** Whether {@code text} starts as a picture file of either kind does. */
    public static boolean is(@Nullable final String text) {
        return text != null && (text.startsWith(PixImage.MAGIC) || text.startsWith(MAGIC));
    }

    /** Reads a picture, or null when the text is not one. */
    @Nullable
    public static ColourPicture decode(@Nullable final String text) {
        if (text == null || !text.startsWith(MAGIC)) {
            return of(PixImage.decode(text));
        }
        final String[] lines = text.split("\n", 4);
        if (lines.length < 4) {
            return null;
        }
        final String[] size = lines[1].trim().split(" ");
        if (size.length != 2) {
            return null;
        }
        final int width;
        final int height;
        try {
            width = Integer.parseInt(size[0]);
            height = Integer.parseInt(size[1]);
        } catch (final NumberFormatException notASize) {
            return null;
        }
        final byte[] palette = PixImage.decodePixels(lines[2].trim());
        final byte[] dots = PixImage.decodePixels(lines[3].trim());
        if (width < 1 || height < 1 || width > PixImage.MAX_SIDE || height > PixImage.MAX_SIDE || palette == null
                || dots == null || dots.length != width * height) {
            return null;
        }
        final int[] argb = new int[dots.length];
        for (int i = 0; i < dots.length; i++) {
            // The first colour of the file is number one: zero is a dot nobody painted.
            final int at = ((dots[i] & 0xFF) - 1) * CHANNELS;
            if (at >= 0 && at + 2 < palette.length) {
                argb[i] = OPAQUE | (palette[at] & 0xFF) << 16 | (palette[at + 1] & 0xFF) << 8 | palette[at + 2] & 0xFF;
            }
        }
        return new ColourPicture(width, height, argb);
    }

    /** The picture in the computers' own palette, each colour the nearest in it. */
    PixImage nearest() {
        final PixImage out = new PixImage(width, height);
        for (int i = 0; i < argb.length; i++) {
            if (argb[i] != 0) {
                out.set(i % width, i / width, PixImage.nearest(argb[i]));
            }
        }
        return out;
    }

    @Nullable
    private static ColourPicture of(@Nullable final PixImage image) {
        if (image == null) {
            return null;
        }
        final int[] argb = new int[image.width() * image.height()];
        for (int i = 0; i < argb.length; i++) {
            final int colour = image.get(i % image.width(), i / image.width());
            argb[i] = PixImage.isTransparent(colour) ? 0 : PixImage.colourOf(colour);
        }
        return new ColourPicture(image.width(), image.height(), argb);
    }
}
