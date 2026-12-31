/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import java.util.List;

/**
 * How letters are written.
 *
 * @param size   in points, one of {@link #SIZES}
 * @param colour as {@code 0xRRGGBB}, or {@link #INK} for the page's own ink
 */
public record TextStyle(TextFace face, int size, boolean bold, boolean italic, boolean underline, boolean outline,
                        boolean shadow, int colour) {

    /** The sizes a letter may have, as the menus list them. */
    public static final List<Integer> SIZES = List.of(9, 10, 12, 14, 18, 24, 36);
    /** The size of words nobody chose one for. */
    public static final int USUAL = 12;
    /** The page's own ink, whatever it is. */
    public static final int INK = -1;
    public static final TextStyle PLAIN = new TextStyle(TextFace.SANS, USUAL, false, false, false, false, false, INK);

    public TextStyle {
        size = nearest(size);
        colour = colour < 0 ? INK : colour & 0xFFFFFF;
    }

    /** Whether nothing about it is but as a page of plain text is. */
    public boolean plain() {
        return this.equals(PLAIN);
    }

    public TextStyle withFace(final TextFace value) {
        return new TextStyle(value, this.size, this.bold, this.italic, this.underline, this.outline, this.shadow,
                this.colour);
    }

    public TextStyle withSize(final int value) {
        return new TextStyle(this.face, value, this.bold, this.italic, this.underline, this.outline, this.shadow,
                this.colour);
    }

    public TextStyle withBold(final boolean value) {
        return new TextStyle(this.face, this.size, value, this.italic, this.underline, this.outline, this.shadow,
                this.colour);
    }

    public TextStyle withItalic(final boolean value) {
        return new TextStyle(this.face, this.size, this.bold, value, this.underline, this.outline, this.shadow,
                this.colour);
    }

    public TextStyle withUnderline(final boolean value) {
        return new TextStyle(this.face, this.size, this.bold, this.italic, value, this.outline, this.shadow,
                this.colour);
    }

    public TextStyle withOutline(final boolean value) {
        return new TextStyle(this.face, this.size, this.bold, this.italic, this.underline, value, this.shadow,
                this.colour);
    }

    public TextStyle withShadow(final boolean value) {
        return new TextStyle(this.face, this.size, this.bold, this.italic, this.underline, this.outline, value,
                this.colour);
    }

    public TextStyle withColour(final int value) {
        return new TextStyle(this.face, this.size, this.bold, this.italic, this.underline, this.outline, this.shadow,
                value);
    }

    /** The same letters in the same face, size and colour with none of the rest, as Plain Text makes them. */
    public TextStyle withoutMarks() {
        return new TextStyle(this.face, this.size, false, false, false, false, false, this.colour);
    }

    private static int nearest(final int size) {
        int best = SIZES.getFirst();
        for (final int one : SIZES) {
            if (Math.abs(one - size) < Math.abs(best - size)) {
                best = one;
            }
        }
        return best;
    }
}
