/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.internet.web.WebBlock;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.WebPage;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What the player filled in on a page's forms (computers/docs/design/internet.md): each field's text, each box ticked,
 * each list's choice, and which field has the typing; sent as a form sends it, its fields' names and values in one
 * line, in the query for a GET and the body for a POST.
 */
public final class FormState {

    private final Map<WebInline.Field, String> values = new IdentityHashMap<>();
    private final Map<WebInline.Field, Boolean> ticked = new IdentityHashMap<>();
    @Nullable
    private WebInline.Field typing;

    /** The longest text a field holds. */
    static final int MOST_TEXT = 200;

    /** A new page: its fields as it brings them. */
    void reset() {
        values.clear();
        ticked.clear();
        typing = null;
    }

    public String value(final WebInline.Field field) {
        return values.getOrDefault(field, field.value());
    }

    public boolean ticked(final WebInline.Field field) {
        return ticked.getOrDefault(field, field.checked());
    }

    @Nullable
    public WebInline.Field typing() {
        return typing;
    }

    void type(@Nullable final WebInline.Field field) {
        typing = field;
    }

    /** A click on a field: a text field takes the typing, a box is ticked or not, a list goes to its next choice. */
    void clicked(final WebInline.Field field) {
        switch (field.kind()) {
            case TEXT, PASSWORD, TEXTAREA -> typing = field;
            case CHECKBOX -> ticked.put(field, !ticked(field));
            case SELECT -> {
                final List<String> options = field.options();
                if (!options.isEmpty()) {
                    final int at = options.indexOf(value(field));
                    values.put(field, options.get((at + 1) % options.size()));
                }
            }
            default -> {
            }
        }
    }

    /** A character typed into the field that has the typing. */
    void typed(final char c) {
        if (typing != null && c >= ' ') {
            final String now = value(typing);
            if (now.length() < MOST_TEXT) {
                values.put(typing, now + c);
            }
        }
    }

    /** The last character of the field that has the typing taken away. */
    void erase() {
        if (typing != null) {
            final String now = value(typing);
            values.put(typing, now.isEmpty() ? "" : now.substring(0, now.length() - 1));
        }
    }

    /**
     * The form's fields as a form sends them, {@code name=value&...}, with the button pressed among them; a box not
     * ticked sends nothing, as a browser's does.
     */
    String encoded(final WebPage page, final int form, @Nullable final WebInline.Field pressed) {
        final StringBuilder out = new StringBuilder();
        for (final WebInline.Field field : fieldsOf(page, form)) {
            final boolean sent = switch (field.kind()) {
                case CHECKBOX -> ticked(field);
                case SUBMIT -> field == pressed;
                default -> true;
            };
            if (sent && !field.name().isEmpty()) {
                if (!out.isEmpty()) {
                    out.append('&');
                }
                out.append(encode(field.name())).append('=').append(encode(value(field)));
            }
        }
        return out.toString();
    }

    /** The fields of the form {@code form}, in the page's order. */
    static List<WebInline.Field> fieldsOf(final WebPage page, final int form) {
        final List<WebInline.Field> out = new ArrayList<>();
        for (final WebBlock block : page.blocks()) {
            for (final WebInline inline : inlinesOf(block)) {
                if (inline instanceof WebInline.Field field && field.form() == form) {
                    out.add(field);
                }
            }
        }
        return out;
    }

    private static List<WebInline> inlinesOf(final WebBlock block) {
        return switch (block) {
            case WebBlock.Heading heading -> heading.inlines();
            case WebBlock.Paragraph paragraph -> paragraph.inlines();
            case WebBlock.Item item -> item.inlines();
            case WebBlock.Table table -> table.rows().stream().flatMap(r -> r.cells().stream())
                    .flatMap(List::stream).toList();
            default -> List.of();
        };
    }

    private static String encode(final String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }
}
