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

    /** The width of {@code text} in the span's style, at a heading's size ({@code heading} 0 for body text). */
    int width(String text, WebInline.Span style, int heading);

    /** The height of a line of text, at a heading's size (0 for body text). */
    int lineHeight(int heading);

    /** The width of a form's field as the browser draws it. */
    int fieldWidth(WebInline.Field field);

    /** The height of a form's field as the browser draws it. */
    int fieldHeight(WebInline.Field field);
}
