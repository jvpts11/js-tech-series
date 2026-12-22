/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.video;

import java.util.Arrays;

/**
 * One picture of a video: how bright each of its pixels is, and, for every two by two of them, how blue and how red,
 * as eyes see colour less sharply than light. Its planes are padded to whole blocks of sixteen, which is how the
 * coder works; what is past the picture's own size repeats its edge.
 */
public final class VideoFrame {

    /** The side of a block the coder works by, in pixels. */
    static final int BLOCK = 16;

    private final int width;
    private final int height;
    private final int stride;
    private final int rows;
    private final byte[] luma;
    private final byte[] blue;
    private final byte[] red;

    /**
     * A black picture.
     *
     * @throws IllegalArgumentException for a size no video has: nothing, odd, or past {@link VideoShape#MOST_SIDE}
     */
    public VideoFrame(final int width, final int height) {
        if (!VideoShape.holds(width, height)) {
            throw new IllegalArgumentException("no video is " + width + " by " + height);
        }
        this.width = width;
        this.height = height;
        this.stride = (width + BLOCK - 1) / BLOCK * BLOCK;
        this.rows = (height + BLOCK - 1) / BLOCK * BLOCK;
        this.luma = new byte[stride * rows];
        this.blue = new byte[stride * rows / 4];
        this.red = new byte[stride * rows / 4];
        clear();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** How many bytes there are from one row of {@link #luma()} to the next; its colour planes have half that. */
    public int stride() {
        return stride;
    }

    /** How many rows {@link #luma()} has; its colour planes have half as many. */
    public int rows() {
        return rows;
    }

    /** How bright each pixel is, row by row from the top, the array itself. */
    public byte[] luma() {
        return luma;
    }

    /** How blue each two by two of them are, 128 for no colour, the array itself. */
    public byte[] blue() {
        return blue;
    }

    /** How red, the same. */
    public byte[] red() {
        return red;
    }

    /** Makes it black. */
    public void clear() {
        Arrays.fill(luma, (byte) 0);
        Arrays.fill(blue, (byte) 128);
        Arrays.fill(red, (byte) 128);
    }

    /** Repeats the picture's right and lower edges over the padding, once its own pixels are written. */
    public void pad() {
        pad(luma, stride, rows, width, height);
        pad(blue, stride / 2, rows / 2, width / 2, height / 2);
        pad(red, stride / 2, rows / 2, width / 2, height / 2);
    }

    /** The colour of the pixel at {@code (x, y)}, as {@code 0xAARRGGBB}: BT.709 over the whole range. */
    public int argb(final int x, final int y) {
        final int at = (y / 2) * (stride / 2) + x / 2;
        return VideoColour.argb(luma[y * stride + x] & 0xFF, blue[at] & 0xFF, red[at] & 0xFF);
    }

    /** Writes the picture of {@code argb}, {@link #width()} by {@link #height()} pixels row by row, and pads it. */
    public void write(final int[] argb) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                luma[y * stride + x] = (byte) VideoColour.luma(argb[y * width + x]);
            }
        }
        for (int y = 0; y < height / 2; y++) {
            for (int x = 0; x < width / 2; x++) {
                final int a = argb[2 * y * width + 2 * x];
                final int b = argb[2 * y * width + 2 * x + 1];
                final int c = argb[(2 * y + 1) * width + 2 * x];
                final int d = argb[(2 * y + 1) * width + 2 * x + 1];
                final int mixed = VideoColour.mix(a, b, c, d);
                blue[y * stride / 2 + x] = (byte) VideoColour.blue(mixed);
                red[y * stride / 2 + x] = (byte) VideoColour.red(mixed);
            }
        }
        pad();
    }

    /** Makes it the same picture as {@code other}, which has its size. */
    public void copy(final VideoFrame other) {
        if (other.width != width || other.height != height) {
            throw new IllegalArgumentException("a picture of another size");
        }
        System.arraycopy(other.luma, 0, luma, 0, luma.length);
        System.arraycopy(other.blue, 0, blue, 0, blue.length);
        System.arraycopy(other.red, 0, red, 0, red.length);
    }

    private static void pad(final byte[] plane, final int stride, final int rows, final int w, final int h) {
        if (w < stride) {
            for (int y = 0; y < h; y++) {
                Arrays.fill(plane, y * stride + w, (y + 1) * stride, plane[y * stride + w - 1]);
            }
        }
        for (int y = h; y < rows; y++) {
            System.arraycopy(plane, (h - 1) * stride, plane, y * stride, stride);
        }
    }
}
