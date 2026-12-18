/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.List;
import java.util.Objects;

/**
 * What flows in a line of a page (computers/docs/design/internet.md): a run of text in its style, a form's field, or
 * a picture. A browser lays them left to right and wraps them at its window's width.
 */
public sealed interface WebInline permits WebInline.Span, WebInline.Field, WebInline.Picture {

    /**
     * Text in one style.
     *
     * @param text   the words, its spaces already collapsed as a browser collapses them
     * @param bold   inside {@code b} or {@code strong}
     * @param italic inside {@code i} or {@code em}
     * @param code   inside {@code code} or {@code tt}, in a fixed-width type
     * @param href   the link it is part of, or empty for none
     */
    record Span(String text, boolean bold, boolean italic, boolean code, String href) implements WebInline {

        public Span {
            Objects.requireNonNull(text, "text");
            href = href == null ? "" : href;
        }

        /** Whether it is part of a link. */
        public boolean link() {
            return !href.isEmpty();
        }
    }

    /**
     * A form's field, which the browser draws and the player fills in.
     *
     * @param kind    what kind of field
     * @param form    which of the page's forms it belongs to, or -1 for none
     * @param name    the name it is sent by
     * @param value   what it holds as the page comes, or the button's words, or what a ticked box sends
     * @param checked whether a box comes ticked
     * @param options a list's choices, empty for the other kinds
     * @param size    how many characters wide a text field is drawn
     */
    record Field(Kind kind, int form, String name, String value, boolean checked, List<String> options, int size)
            implements WebInline {

        public Field {
            Objects.requireNonNull(kind, "kind");
            name = name == null ? "" : name;
            value = value == null ? "" : value;
            options = List.copyOf(options);
        }

        /** What kind of field. */
        public enum Kind {
            TEXT,
            PASSWORD,
            HIDDEN,
            CHECKBOX,
            SUBMIT,
            TEXTAREA,
            SELECT
        }
    }

    /**
     * A picture.
     *
     * @param src    where it is fetched from
     * @param alt    the words shown in its place while it is not drawn
     * @param width  its width in the page's pixels, 0 when the page says none
     * @param height its height, 0 when the page says none
     */
    record Picture(String src, String alt, int width, int height) implements WebInline {

        public Picture {
            src = src == null ? "" : src;
            alt = alt == null ? "" : alt;
        }
    }
}
