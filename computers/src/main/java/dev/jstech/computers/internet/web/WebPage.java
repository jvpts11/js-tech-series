/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A page as a browser holds it (computers/docs/design/internet.md): its title, its blocks in order, and its forms,
 * read from the simple HTML the servers' programs write. One that says how it looks, to a browser that knows it, comes
 * as the boxes it is made of in place of its blocks.
 *
 * @param title  what the window's title and the tab show; empty when the page has none
 * @param blocks the blocks, top to bottom; none for one with a look
 * @param forms  the page's forms, by the index their fields carry
 * @param look   the whole page as boxes with their looks, or null for one drawn as the browser draws any
 */
public record WebPage(String title, List<WebBlock> blocks, List<Form> forms, @Nullable WebBox.Holder look) {

    /** A page with nothing on it. */
    public static final WebPage EMPTY = new WebPage("", List.of(), List.of(), null);

    public WebPage {
        Objects.requireNonNull(title, "title");
        blocks = List.copyOf(blocks);
        forms = List.copyOf(forms);
    }

    /** Everything that flows on the page, its words, its fields and its pictures, in the page's order. */
    public List<WebInline> inlines() {
        final List<WebInline> out = new ArrayList<>();
        if (look != null) {
            gather(look, out);
        }
        for (final WebBlock block : blocks) {
            switch (block) {
                case WebBlock.Heading heading -> out.addAll(heading.inlines());
                case WebBlock.Paragraph paragraph -> out.addAll(paragraph.inlines());
                case WebBlock.Item item -> out.addAll(item.inlines());
                case WebBlock.Table table -> table.rows().forEach(row -> row.cells().forEach(out::addAll));
                case WebBlock.Rule rule -> {
                }
                case WebBlock.Preformatted kept -> {
                }
            }
        }
        return out;
    }

    /** The addresses of the pictures the page shows, as it writes them, each once, grounds' among them. */
    public Set<String> pictures() {
        final Set<String> out = new LinkedHashSet<>();
        if (look != null) {
            grounds(look, out);
        }
        for (final WebInline inline : inlines()) {
            if (inline instanceof WebInline.Picture picture && !picture.src().isBlank()) {
                out.add(picture.src());
            }
        }
        return out;
    }

    /** The form {@code index} names, or null when the page has no such form. */
    @Nullable
    public Form form(final int index) {
        return index >= 0 && index < forms.size() ? forms.get(index) : null;
    }

    private static void gather(final WebBox box, final List<WebInline> out) {
        switch (box) {
            case WebBox.Holder holder -> {
                if (holder.mark() instanceof WebInline.Picture mark) {
                    out.add(mark);
                }
                holder.inside().forEach(one -> gather(one, out));
            }
            case WebBox.Leaf leaf -> out.add(leaf.inline());
            case WebBox.Break end -> {
            }
        }
    }

    private static void grounds(final WebBox box, final Set<String> out) {
        final String picture = box.style().box().ground().picture();
        if (!picture.isBlank()) {
            out.add(picture);
        }
        if (box instanceof WebBox.Holder holder) {
            holder.inside().forEach(one -> grounds(one, out));
        }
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
