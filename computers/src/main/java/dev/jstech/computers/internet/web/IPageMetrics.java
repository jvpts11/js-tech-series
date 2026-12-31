/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

/**
 * How big a browser draws things, for {@link PageLayout}: the width of words in a style, a line's height, a field's
 * size. Each browser gives its own (its type, its time's sizes); a test gives a fixed one.
 */
public interface IPageMetrics {

    /** The size of a picture that has none of its own to give. */
    Size UNKNOWN = new Size(32, 32);

    /** The width of {@code text} in the span's style, at a heading's size ({@code heading} 0 for body text). */
    int width(String text, WebInline.Span style, int heading);

    /** The height of a line of text, at a heading's size (0 for body text). */
    int lineHeight(int heading);

    /** The width of {@code text} in the span's style, {@code size} times as big as body text. */
    int widthAt(String text, WebInline.Span style, float size);

    /** The height of a line of text {@code size} times as big as body text. */
    int lineAt(float size);

    /** The width of a form's field as the browser draws it. */
    int fieldWidth(WebInline.Field field);

    /** The height of a form's field as the browser draws it. */
    int fieldHeight(WebInline.Field field);

    /** The size the picture at {@code src} has of itself; {@link #UNKNOWN} while it has not come. */
    default Size picture(final String src) {
        return UNKNOWN;
    }

    /** How wide and how tall something is. */
    record Size(int width, int height) {
    }
}
