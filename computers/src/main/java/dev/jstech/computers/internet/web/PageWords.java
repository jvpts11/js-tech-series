/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * What a page says, without how it looks (computers/docs/design/internet.md), as a browser prints it: a line for each
 * of its headings, paragraphs, list entries and table rows.
 */
public final class PageWords {

    private static final String CELL = "  |  ";

    private PageWords() {
    }

    /** The words of {@code page}, a block to a line. */
    public static String of(final WebPage page) {
        final List<String> lines = new ArrayList<>();
        if (page.look() != null) {
            // Laid out by its styles, it has no blocks to go by: its words in the order they stand.
            lines.add(said(page.inlines()));
        }
        for (final WebBlock block : page.blocks()) {
            switch (block) {
                case WebBlock.Heading heading -> {
                    lines.add("");
                    lines.add(said(heading.inlines()));
                }
                case WebBlock.Paragraph paragraph -> lines.add(said(paragraph.inlines()));
                case WebBlock.Item item -> lines.add("  ".repeat(Math.max(0, item.depth()))
                        + (item.number() > 0 ? item.number() + ". " : "- ") + said(item.inlines()));
                case WebBlock.Table table -> table.rows().forEach(row -> lines.add(row.cells().stream()
                        .map(PageWords::said).collect(Collectors.joining(CELL))));
                case WebBlock.Rule rule -> lines.add("---");
                case WebBlock.Preformatted kept -> lines.addAll(kept.lines());
            }
        }
        return String.join("\n", lines).strip();
    }

    private static String said(final List<WebInline> inlines) {
        final StringBuilder out = new StringBuilder();
        for (final WebInline inline : inlines) {
            switch (inline) {
                case WebInline.Span span -> out.append(span.text());
                case WebInline.Picture picture -> out.append(picture.alt());
                case WebInline.Field field -> out.append('[').append(field.value()).append(']');
            }
        }
        return out.toString().strip();
    }
}
