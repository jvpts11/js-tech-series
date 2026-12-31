/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;

/**
 * The colours a page's style writes (computers/docs/design/internet.md): {@code #rgb}, {@code #rrggbb},
 * {@code #rrggbbaa}, {@code rgb(1, 2, 3)}, {@code rgba(1, 2, 3, 0.5)}, {@code transparent}, and the names the web has
 * for the common ones.
 */
public final class CssColor {

    /** A colour nothing is seen of. */
    public static final int CLEAR = 0;
    /** Black, which is what a page writes in until it says another colour, and the full alpha of any other. */
    public static final int BLACK = 0xFF000000;

    private static final int OPAQUE = BLACK;
    private static final Map<String, Integer> NAMES = names();

    private CssColor() {
    }

    /** The colour {@code text} writes, as opaque or see-through ARGB; empty when it writes none. */
    public static OptionalInt parse(final String text) {
        final String said = text.strip().toLowerCase(Locale.ROOT);
        if (said.isEmpty()) {
            return OptionalInt.empty();
        }
        if ("transparent".equals(said)) {
            return OptionalInt.of(CLEAR);
        }
        if (said.charAt(0) == '#') {
            return hex(said.substring(1));
        }
        if (said.startsWith("rgb(") || said.startsWith("rgba(")) {
            return channels(said);
        }
        final Integer named = NAMES.get(said);
        return named == null ? OptionalInt.empty() : OptionalInt.of(OPAQUE | named);
    }

    /**
     * The colour an old page's attribute writes, whose number sign may have been left out: {@code bgcolor=ffcc00}.
     */
    public static OptionalInt attribute(final String text) {
        final OptionalInt said = parse(text);
        return said.isPresent() || text.isBlank() ? said : hex(text.strip().toLowerCase(Locale.ROOT));
    }

    private static OptionalInt hex(final String digits) {
        final String whole = switch (digits.length()) {
            case 3 -> twice(digits) + "ff";
            case 4 -> twice(digits);
            case 6 -> digits + "ff";
            case 8 -> digits;
            default -> "";
        };
        if (whole.isEmpty()) {
            return OptionalInt.empty();
        }
        long value = 0;
        for (int i = 0; i < whole.length(); i++) {
            final int digit = Character.digit(whole.charAt(i), 16);
            if (digit < 0) {
                return OptionalInt.empty();
            }
            value = value << 4 | digit;
        }
        // Written red, green, blue, alpha; kept alpha first.
        return OptionalInt.of((int) (value >>> 8 | (value & 0xFF) << 24));
    }

    private static String twice(final String digits) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < digits.length(); i++) {
            out.append(digits.charAt(i)).append(digits.charAt(i));
        }
        return out.toString();
    }

    private static OptionalInt channels(final String said) {
        final int close = said.indexOf(')');
        final String[] parts = said.substring(said.indexOf('(') + 1, close < 0 ? said.length() : close)
                .replace('/', ',').trim().split("[,\\s]+");
        if (parts.length < 3) {
            return OptionalInt.empty();
        }
        int out = 0;
        for (int i = 0; i < 3; i++) {
            final float value = number(parts[i], 255.0f);
            if (Float.isNaN(value)) {
                return OptionalInt.empty();
            }
            out = out << 8 | Math.clamp(Math.round(value), 0, 255);
        }
        final float alpha = parts.length > 3 ? number(parts[3], 1.0f) : 1.0f;
        return Float.isNaN(alpha) ? OptionalInt.empty()
                : OptionalInt.of(Math.clamp(Math.round(alpha * 255.0f), 0, 255) << 24 | out);
    }

    private static float number(final String text, final float whole) {
        final boolean percent = text.endsWith("%");
        try {
            final float value = Float.parseFloat(percent ? text.substring(0, text.length() - 1) : text);
            return percent ? value * whole / 100.0f : value;
        } catch (final NumberFormatException notANumber) {
            return Float.NaN;
        }
    }

    private static Map<String, Integer> names() {
        final Map<String, Integer> out = new HashMap<>();
        out.put("black", 0x000000);
        out.put("silver", 0xC0C0C0);
        out.put("gray", 0x808080);
        out.put("grey", 0x808080);
        out.put("white", 0xFFFFFF);
        out.put("maroon", 0x800000);
        out.put("red", 0xFF0000);
        out.put("purple", 0x800080);
        out.put("fuchsia", 0xFF00FF);
        out.put("magenta", 0xFF00FF);
        out.put("green", 0x008000);
        out.put("lime", 0x00FF00);
        out.put("olive", 0x808000);
        out.put("yellow", 0xFFFF00);
        out.put("navy", 0x000080);
        out.put("blue", 0x0000FF);
        out.put("teal", 0x008080);
        out.put("aqua", 0x00FFFF);
        out.put("cyan", 0x00FFFF);
        out.put("orange", 0xFFA500);
        out.put("orangered", 0xFF4500);
        out.put("gold", 0xFFD700);
        out.put("pink", 0xFFC0CB);
        out.put("hotpink", 0xFF69B4);
        out.put("crimson", 0xDC143C);
        out.put("tomato", 0xFF6347);
        out.put("salmon", 0xFA8072);
        out.put("brown", 0xA52A2A);
        out.put("chocolate", 0xD2691E);
        out.put("tan", 0xD2B48C);
        out.put("beige", 0xF5F5DC);
        out.put("ivory", 0xFFFFF0);
        out.put("khaki", 0xF0E68C);
        out.put("violet", 0xEE82EE);
        out.put("indigo", 0x4B0082);
        out.put("lavender", 0xE6E6FA);
        out.put("turquoise", 0x40E0D0);
        out.put("skyblue", 0x87CEEB);
        out.put("lightblue", 0xADD8E6);
        out.put("steelblue", 0x4682B4);
        out.put("royalblue", 0x4169E1);
        out.put("dodgerblue", 0x1E90FF);
        out.put("midnightblue", 0x191970);
        out.put("darkblue", 0x00008B);
        out.put("darkred", 0x8B0000);
        out.put("darkgreen", 0x006400);
        out.put("darkorange", 0xFF8C00);
        out.put("lightgreen", 0x90EE90);
        out.put("limegreen", 0x32CD32);
        out.put("forestgreen", 0x228B22);
        out.put("seagreen", 0x2E8B57);
        out.put("lightgray", 0xD3D3D3);
        out.put("lightgrey", 0xD3D3D3);
        out.put("darkgray", 0xA9A9A9);
        out.put("darkgrey", 0xA9A9A9);
        out.put("dimgray", 0x696969);
        out.put("dimgrey", 0x696969);
        out.put("whitesmoke", 0xF5F5F5);
        out.put("slategray", 0x708090);
        out.put("darkslategray", 0x2F4F4F);
        return out;
    }
}
