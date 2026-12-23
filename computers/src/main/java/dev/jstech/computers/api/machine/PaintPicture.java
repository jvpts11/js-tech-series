/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.os.fs.PixImage;
import java.util.Arrays;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * A picture as the computers' paint programs keep it, a file ending in {@code .pix}: at most {@link #MOST_SIDE}
 * pixels a side, in the {@code 256} colours of their palette. The desktops hang one as their wallpaper, and every
 * program that shows pictures shows it.
 */
@ApiStatus.Experimental
public final class PaintPicture {

    private final PixImage image;

    /** The most pixels a side has. */
    public static final int MOST_SIDE = PixImage.MAX_SIDE;
    /** What its file's name ends with, the dot left out. */
    public static final String EXTENSION = PixImage.EXTENSION;
    /* A pixel less opaque than half is one nobody sees. */
    private static final int SEEN = 128;

    private PaintPicture(final PixImage image) {
        this.image = image;
    }

    /**
     * The picture of {@code argb}, row by row from the top left, each colour taken to the nearest of the palette's. One
     * larger than a paint program takes is brought down to fit, each pixel the mean of those it stands for, and keeps
     * its proportions.
     *
     * @throws IllegalArgumentException when {@code argb} is not {@code width} by {@code height} pixels
     */
    public static PaintPicture of(final int width, final int height, final int[] argb) {
        if (width < 1 || height < 1 || (long) width * height != argb.length) {
            throw new IllegalArgumentException("not a picture of " + width + " by " + height + ": " + argb.length);
        }
        final int longest = Math.max(width, height);
        final int across = longest <= MOST_SIDE ? width : Math.max(1, width * MOST_SIDE / longest);
        final int down = longest <= MOST_SIDE ? height : Math.max(1, height * MOST_SIDE / longest);
        final PixImage image = new PixImage(across, down);
        for (int y = 0; y < down; y++) {
            for (int x = 0; x < across; x++) {
                image.set(x, y, mean(argb, width, (int) ((long) x * width / across),
                        (int) ((long) (x + 1) * width / across), (int) ((long) y * height / down),
                        (int) ((long) (y + 1) * height / down)));
            }
        }
        return new PaintPicture(image);
    }

    /** The picture a file holds, or empty when what it holds is no picture. */
    public static Optional<PaintPicture> read(final String content) {
        return Optional.ofNullable(PixImage.decode(content)).map(PaintPicture::new);
    }

    /** What its file holds. */
    public String file() {
        return image.encode();
    }

    public int width() {
        return image.width();
    }

    public int height() {
        return image.height();
    }

    /** Its pixels, row by row from the top left, each opaque or wholly clear. */
    public int[] argb() {
        final int[] out = new int[image.width() * image.height()];
        Arrays.setAll(out, at -> PixImage.colourOf(image.get(at % image.width(), at / image.width())));
        return out;
    }

    /* The palette's colour nearest the mean of a block of pixels; nought, the clear one, when most of it is clear. */
    private static int mean(final int[] argb, final int width, final int x0, final int x1, final int y0,
                            final int y1) {
        long alpha = 0;
        long red = 0;
        long green = 0;
        long blue = 0;
        int count = 0;
        for (int y = y0; y < Math.max(y1, y0 + 1); y++) {
            for (int x = x0; x < Math.max(x1, x0 + 1); x++) {
                final int pixel = argb[y * width + x];
                final int seen = pixel >>> 24;
                alpha += seen;
                red += (long) (pixel >> 16 & 0xFF) * seen;
                green += (long) (pixel >> 8 & 0xFF) * seen;
                blue += (long) (pixel & 0xFF) * seen;
                count++;
            }
        }
        if (alpha < (long) SEEN * count) {
            return 0;
        }
        return PixImage.nearest((int) (red / alpha) << 16 | (int) (green / alpha) << 8 | (int) (blue / alpha));
    }
}
