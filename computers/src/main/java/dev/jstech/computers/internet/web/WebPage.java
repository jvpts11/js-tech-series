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
import org.jetbrains.annotations.Nullable;

/**
 * A page as a browser holds it (computers/docs/design/internet.md): its title, its blocks in order, and its forms,
 * read from the simple HTML the servers' programs write.
 *
 * @param title  what the window's title and the tab show; empty when the page has none
 * @param blocks the blocks, top to bottom
 * @param forms  the page's forms, by the index their fields carry
 */
public record WebPage(String title, List<WebBlock> blocks, List<Form> forms) {

    /** A page with nothing on it. */
    public static final WebPage EMPTY = new WebPage("", List.of(), List.of());

    public WebPage {
        Objects.requireNonNull(title, "title");
        blocks = List.copyOf(blocks);
        forms = List.copyOf(forms);
    }

    /** The form {@code index} names, or null when the page has no such form. */
    @Nullable
    public Form form(final int index) {
        return index >= 0 && index < forms.size() ? forms.get(index) : null;
    }

    /**
     * A form: where its fields are sent and how.
     *
     * @param action the URL it is sent to, as written; empty for the page itself
     * @param post   whether it is sent as a POST (a GET puts the fields in the query)
     */
    public record Form(String action, boolean post) {

        public Form {
            action = action == null ? "" : action;
        }
    }
}
