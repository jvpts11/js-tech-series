/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.audio;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Locale;

/**
 * The cover Soundfoundry makes for an album whose recording brings none: two colours picked by its name, a dark one
 * filling the square and a light one on its diagonal, a shade over both and its initials, on a computer and on a
 * portable alike.
 *
 * @param dark     what fills the square
 * @param light    what fills its diagonal
 * @param shade    what is laid over both
 * @param ink      the colour of the initials
 * @param initials the first letters of the name's first two words, or empty when it starts with none
 */
@PaletteHolder
public record MadeCover(int dark, int light, int shade, int ink, String initials) {

    /** The pairs of colours, {@code jsc:app/soundfoundry_covers}. */
    private static final Palette<Covers> COVERS = Palettes.declare(JsComputers.MODID, "app/soundfoundry_covers",
            new Covers(0xFF7A1F1A, 0xFFB8331F, 0xFF5A1010, 0xFFC0392B, 0xFF7C3A0A, 0xFFE8892B, 0xFF23304F,
                    0xFF3A6AE0, 0xFF1B2A3A, 0xFF2F5A8A, 0xFF1F4A4A, 0xFF3A8A7A, 0xFF3A1F4A, 0xFF7A3AA8,
                    0xFF2F3A14, 0xFF6A8A2A, 0x1F000000, 0xFFFFFFFF));
    private static final int PAIRS = 8;

    /** The cover made for the album or the song called {@code name}. */
    public static MadeCover of(final String name) {
        final Covers covers = COVERS.get();
        final int pair = Math.floorMod(name.toLowerCase(Locale.ROOT).hashCode(), PAIRS);
        return new MadeCover(covers.dark(pair), covers.light(pair), covers.shade(), covers.ink(), initialsOf(name));
    }

    private static String initialsOf(final String name) {
        final StringBuilder out = new StringBuilder();
        for (final String word : name.strip().split("[\\s\\-_]+")) {
            if (!word.isEmpty() && out.length() < 2 && Character.isLetterOrDigit(word.charAt(0))) {
                out.append(Character.toUpperCase(word.charAt(0)));
            }
        }
        return out.toString();
    }

    /**
     * The colours of the covers: eight pairs, a dark one filling the square and a light one on its diagonal, then the
     * shade laid over it and the colour of the initials.
     */
    private record Covers(int dark0, int light0, int dark1, int light1, int dark2, int light2, int dark3, int light3,
                          int dark4, int light4, int dark5, int light5, int dark6, int light6, int dark7, int light7,
                          int shade, int ink) {

        int dark(final int pair) {
            return switch (pair) {
                case 1 -> dark1;
                case 2 -> dark2;
                case 3 -> dark3;
                case 4 -> dark4;
                case 5 -> dark5;
                case 6 -> dark6;
                case 7 -> dark7;
                default -> dark0;
            };
        }

        int light(final int pair) {
            return switch (pair) {
                case 1 -> light1;
                case 2 -> light2;
                case 3 -> light3;
                case 4 -> light4;
                case 5 -> light5;
                case 6 -> light6;
                case 7 -> light7;
                default -> light0;
            };
        }
    }
}
