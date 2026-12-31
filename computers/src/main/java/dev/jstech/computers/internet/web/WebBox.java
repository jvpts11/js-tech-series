/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.computers.internet.web.css.Style;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A page with a look of its own, as {@link BoxLayout} sets it out (computers/docs/design/internet.md): boxes one inside
 * another, each with its style already weighed, down to the words, the fields and the pictures.
 */
public sealed interface WebBox permits WebBox.Holder, WebBox.Leaf, WebBox.Break {

    /** How it looks. */
    Style style();

    /**
     * A box that holds others.
     *
     * @param inside what stands in it, in the page's order
     * @param mark   a list item's mark: its number, a bullet for no words, a picture, or null when it has none
     * @param span   how many of its table's columns a cell takes
     * @param href   where a click on it goes, empty for nowhere
     */
    record Holder(Style style, List<WebBox> inside, @Nullable WebInline mark, int span, String href)
            implements WebBox {

        public Holder {
            inside = List.copyOf(inside);
            span = Math.max(1, span);
        }

        /** A box round {@code inside} that is seen only by what it holds. */
        static Holder round(final Style style, final List<WebBox> inside) {
            return new Holder(style, inside, null, 1, "");
        }
    }

    /** Words, a field or a picture. */
    record Leaf(Style style, WebInline inline) implements WebBox {
    }

    /** Where a line ends because the page says so. */
    record Break(Style style) implements WebBox {
    }
}
