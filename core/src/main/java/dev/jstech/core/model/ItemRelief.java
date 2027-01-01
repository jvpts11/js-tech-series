/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import java.util.BitSet;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * An item as a model carries it on its bones: its picture one dot thick, as the game drops it on the ground, or a
 * block as its cube; whole, or one of the pieces it is broken or cut in. Worked out as the faces of a model's part
 * ({@link BakedGeometry}), about the middle of the piece, sixteen pixels to the whole item. Pure.
 */
@ApiStatus.Internal
public final class ItemRelief {

    /** How long a block's side is beside a picture's: a cube of the size a picture is looks far bigger than it. */
    public static final float BLOCK = 0.68F;

    private static final int PIXELS = 16;
    /* How far inside a dot its corners read the picture, in dots, so nothing beside the picture shows at its rim. */
    private static final float INSET = 0.01F;
    private static final int[][] WAYS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    private final FloatList corners = new FloatList();
    private final Picture picture;
    private final ItemPiece piece;
    private final float middleX;
    private final float middleY;
    private final float size;

    private ItemRelief(final Picture picture, final ItemPiece piece, final float size) {
        this.picture = picture;
        this.piece = piece;
        this.middleX = (piece.left(picture.side()) + piece.right(picture.side())) / 2.0F;
        this.middleY = (piece.top(picture.side()) + piece.bottom(picture.side())) / 2.0F;
        this.size = size * PIXELS / picture.side();
    }

    /** The faces of {@code piece} of {@code picture}, {@link BakedGeometry#STRIDE} numbers a corner. */
    public static float[] of(final Picture picture, final ItemPiece piece) {
        if (picture.cube()) {
            return new ItemRelief(picture, piece, BLOCK).cube();
        }
        return new ItemRelief(picture, piece, 1.0F).flat();
    }

    private float[] cube() {
        final int n = this.picture.side();
        final float a = this.piece.left(n);
        final float b = this.piece.top(n);
        final float c = this.piece.right(n);
        final float d = this.piece.bottom(n);
        final float h = n / 2.0F;
        face(0, 0, 1, a, b, h, a, b, a, d, h, a, d, c, d, h, c, d, c, b, h, c, b);
        face(0, 0, -1, c, b, -h, a, b, c, d, -h, a, d, a, d, -h, c, d, a, b, -h, c, b);
        face(1, 0, 0, c, b, h, 0, b, c, d, h, 0, d, c, d, -h, n, d, c, b, -h, n, b);
        face(-1, 0, 0, a, b, -h, 0, b, a, d, -h, 0, d, a, d, h, n, d, a, b, h, n, b);
        // Its top's picture lies under its side's.
        face(0, 1, 0, a, b, -h, a, n, a, b, h, a, 2 * n, c, b, h, c, 2 * n, c, b, -h, c, n);
        face(0, -1, 0, a, d, h, a, n, a, d, -h, a, 2 * n, c, d, -h, c, 2 * n, c, d, h, c, n);
        return this.corners.toArray();
    }

    private float[] flat() {
        final int n = this.picture.side();
        final float a = this.piece.left(n);
        final float b = this.piece.top(n);
        final float c = this.piece.right(n);
        final float d = this.piece.bottom(n);
        final float half = n / (2.0F * PIXELS);
        face(0, 0, 1, a, b, half, a, b, a, d, half, a, d, c, d, half, c, d, c, b, half, c, b);
        face(0, 0, -1, c, b, -half, c, b, c, d, -half, c, d, a, d, -half, a, d, a, b, -half, a, b);
        for (final int[] way : WAYS) {
            for (int line = 0; line < n; line++) {
                rim(way[0], way[1], line, half);
            }
        }
        return this.corners.toArray();
    }

    /*
     * The outline along one line of dots, seen from ({@code dx}, {@code dy}): a strip for each run of dots with
     * nothing beside them that way, each strip the colour of the dots it is the side of.
     */
    private void rim(final int dx, final int dy, final int line, final float half) {
        final int n = this.picture.side();
        int at = 0;
        while (at < n) {
            if (!bare(dx, dy, line, at)) {
                at++;
                continue;
            }
            int end = at + 1;
            while (end < n && bare(dx, dy, line, end)) {
                end++;
            }
            final float edge = line + (dx + dy > 0 ? 1 : 0);
            final float middle = line + 0.5F;
            // Its corners go round the way that has it face out, whichever side it is on.
            final float near = (dx - dy) * half;
            if (dx != 0) {
                face(dx, 0, 0, edge, at, near, middle, at, edge, end, near, middle, end, edge, end, -near, middle, end,
                        edge, at, -near, middle, at);
            } else {
                face(0, -dy, 0, at, edge, -near, at, middle, at, edge, near, at, middle, end, edge, near, end, middle,
                        end, edge, -near, end, middle);
            }
            at = end;
        }
    }

    /* Whether dot {@code at} of the line is there, and the one beside it the way looked from is not. */
    private boolean bare(final int dx, final int dy, final int line, final int at) {
        final int x = dx != 0 ? line : at;
        final int y = dx != 0 ? at : line;
        return there(x, y) && !there(x + dx, y + dy);
    }

    private boolean there(final int x, final int y) {
        final int n = this.picture.side();
        return x >= this.piece.left(n) && x < this.piece.right(n) && y >= this.piece.top(n)
                && y < this.piece.bottom(n) && this.picture.solid(x, y);
    }

    /* Four corners, each its place in dots of the picture (x right, y down, z to the viewer) and where it reads it. */
    private void face(final float nx, final float ny, final float nz, final float... four) {
        float middleU = 0;
        float middleV = 0;
        for (int i = 0; i < four.length; i += 5) {
            middleU += four[i + 3] / 4;
            middleV += four[i + 4] / 4;
        }
        for (int i = 0; i < four.length; i += 5) {
            this.corners.add((four[i] - this.middleX) * this.size);
            this.corners.add((this.middleY - four[i + 1]) * this.size);
            this.corners.add(four[i + 2] * this.size);
            this.corners.add(this.picture.u(inside(four[i + 3], middleU)));
            this.corners.add(this.picture.v(inside(four[i + 4], middleV)));
            this.corners.add(nx);
            this.corners.add(ny);
            this.corners.add(nz);
        }
    }

    private static float inside(final float at, final float middle) {
        return at + Math.signum(middle - at) * INSET;
    }

    /**
     * An item's picture on a sheet of them: a square of dots, and for a block its top's under its side's.
     *
     * @param side  how many dots its side has
     * @param cube  whether it is a block's
     * @param solid which dots are there, row by row; all of a block's are
     * @param left  where it begins on the sheet, across, from 0 to 1
     * @param top   where it begins on the sheet, down, from 0 to 1
     * @param dot   how much of the sheet a dot is, from 0 to 1
     */
    public record Picture(int side, boolean cube, BitSet solid, float left, float top, float dot) {

        public Picture {
            solid = (BitSet) Objects.requireNonNull(solid, "solid").clone();
        }

        /** Whether there is a dot at ({@code x}, {@code y}). */
        public boolean solid(final int x, final int y) {
            return x >= 0 && y >= 0 && x < this.side && y < this.side && (this.cube || this.solid.get(y * this.side
                    + x));
        }

        private float u(final float x) {
            return this.left + x * this.dot;
        }

        private float v(final float y) {
            return this.top + y * this.dot;
        }
    }
}
