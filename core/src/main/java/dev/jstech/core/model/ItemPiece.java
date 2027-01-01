/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * What is shown of an item a machine works: all of it, one of the three pieces it breaks in, or one of its quarters.
 * Measured on its picture, whatever number of dots that has. Pure.
 */
@ApiStatus.Experimental
public enum ItemPiece {
    WHOLE(0, 0, 16, 16),
    CUT_1(0, 0, 8, 9),
    CUT_2(8, 0, 16, 9),
    CUT_3(0, 9, 16, 16),
    BIT_1(0, 0, 8, 8),
    BIT_2(8, 0, 16, 8),
    BIT_3(0, 8, 8, 16),
    BIT_4(8, 8, 16, 16);

    private final int left;
    private final int top;
    private final int right;
    private final int bottom;
    /* The side of the picture the pieces are measured on above. */
    private static final float PIXELS = 16.0F;

    ItemPiece(final int left, final int top, final int right, final int bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
    }

    /** The piece a model's bone names, {@code cut1} to {@code cut3} or {@code bit1} to {@code bit4}; "" the whole. */
    public static Optional<ItemPiece> named(final String name) {
        return switch (name) {
            case "" -> Optional.of(WHOLE);
            case "cut1" -> Optional.of(CUT_1);
            case "cut2" -> Optional.of(CUT_2);
            case "cut3" -> Optional.of(CUT_3);
            case "bit1" -> Optional.of(BIT_1);
            case "bit2" -> Optional.of(BIT_2);
            case "bit3" -> Optional.of(BIT_3);
            case "bit4" -> Optional.of(BIT_4);
            default -> Optional.empty();
        };
    }

    /** The piece a screen's file counts as {@code number}: 0 the whole, 1 to 3 the cuts, 4 to 7 the quarters. */
    public static Optional<ItemPiece> numbered(final int number) {
        return switch (number) {
            case 0 -> Optional.of(WHOLE);
            case 1 -> Optional.of(CUT_1);
            case 2 -> Optional.of(CUT_2);
            case 3 -> Optional.of(CUT_3);
            case 4 -> Optional.of(BIT_1);
            case 5 -> Optional.of(BIT_2);
            case 6 -> Optional.of(BIT_3);
            case 7 -> Optional.of(BIT_4);
            default -> Optional.empty();
        };
    }

    /** Its left on a picture of {@code side} dots, whole dots. */
    public int left(final int side) {
        return Math.round(this.left * side / PIXELS);
    }

    /** Its top. */
    public int top(final int side) {
        return Math.round(this.top * side / PIXELS);
    }

    /** Its right, the first dot past it. */
    public int right(final int side) {
        return Math.round(this.right * side / PIXELS);
    }

    /** Its bottom, the first dot past it. */
    public int bottom(final int side) {
        return Math.round(this.bottom * side / PIXELS);
    }
}
