/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import java.util.Locale;
import java.util.Optional;

/**
 * A length a page's style writes (computers/docs/design/internet.md), kept in the points the screen is drawn in or as a
 * part of what there is. Two of the web's pixels are one point, so a window as wide as a desktop is about a thousand
 * pixels wide, as a real one was; what a tag's own attribute says is in points already.
 *
 * @param value how much
 * @param unit  of what
 */
public record Length(float value, Unit unit) {

    /** Nothing said: as much as it takes. */
    public static final Length AUTO = new Length(0.0f, Unit.AUTO);
    /** How many points a pixel of the web is. */
    public static final float PIXEL = 0.5f;
    /** The size of a page's common text, in the web's pixels. */
    public static final float TEXT = 16.0f;
    /* A length an attribute gives, already in points, is written with this after it. */
    private static final String POINTS = "u";
    private static final float PIXELS_A_PRINTERS_POINT = 4.0f / 3.0f;

    /**
     * The length {@code text} writes; empty for one that is none.
     *
     * @param size the size of the text it stands in, against the common one, which {@code em} goes by
     */
    public static Optional<Length> parse(final String text, final float size) {
        final String said = text.strip().toLowerCase(Locale.ROOT);
        if ("auto".equals(said)) {
            return Optional.of(AUTO);
        }
        int end = 0;
        while (end < said.length() && (Character.isDigit(said.charAt(end)) || said.charAt(end) == '.'
                || end == 0 && (said.charAt(end) == '-' || said.charAt(end) == '+'))) {
            end++;
        }
        final float number;
        try {
            number = Float.parseFloat(said.substring(0, end));
        } catch (final NumberFormatException notANumber) {
            return Optional.empty();
        }
        return switch (said.substring(end)) {
            case "px", "" -> Optional.of(points(number * PIXEL));
            case POINTS -> Optional.of(points(number));
            case "em" -> Optional.of(points(number * TEXT * size * PIXEL));
            case "rem" -> Optional.of(points(number * TEXT * PIXEL));
            case "pt" -> Optional.of(points(number * PIXELS_A_PRINTERS_POINT * PIXEL));
            case "%", "vw" -> Optional.of(new Length(number, Unit.PERCENT));
            case "fr" -> Optional.of(new Length(number, Unit.SHARE));
            default -> Optional.empty();
        };
    }

    /** What an old tag's attribute says, which is a number of points or a part of what there is: "120" or "50%". */
    public static String attribute(final String said) {
        return said.strip().endsWith("%") ? said.strip() : said.strip().replace("px", "") + POINTS;
    }

    public static Length points(final float value) {
        return new Length(value, Unit.POINTS);
    }

    /** Whether it says how much. */
    public boolean set() {
        return unit != Unit.AUTO;
    }

    /** It in points, {@code whole} being all there is; {@code otherwise} when it does not say. */
    public int of(final int whole, final int otherwise) {
        return switch (unit) {
            case POINTS -> Math.round(value);
            case PERCENT -> Math.round(value * whole / 100.0f);
            case SHARE, AUTO -> otherwise;
        };
    }

    /** What a length is a number of. */
    public enum Unit {
        AUTO,
        POINTS,
        PERCENT,
        /** A share of what the other columns leave. */
        SHARE
    }
}
