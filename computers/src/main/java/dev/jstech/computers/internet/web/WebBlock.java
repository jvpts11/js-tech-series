/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import java.util.List;

/**
 * A block of a page, one under the other (computers/docs/design/internet.md): a heading, a paragraph, an item of a
 * list, a rule, a table, or text kept as it was written.
 */
public sealed interface WebBlock permits WebBlock.Heading, WebBlock.Paragraph, WebBlock.Item, WebBlock.Rule,
        WebBlock.Table, WebBlock.Preformatted {

    /** A heading, {@code h1} the largest. */
    record Heading(int level, List<WebInline> inlines) implements WebBlock {

        public Heading {
            level = Math.max(1, Math.min(3, level));
            inlines = List.copyOf(inlines);
        }
    }

    /** A paragraph, or the loose text between blocks. */
    record Paragraph(List<WebInline> inlines) implements WebBlock {

        public Paragraph {
            inlines = List.copyOf(inlines);
        }
    }

    /**
     * An item of a list.
     *
     * @param depth  how deep the list is, 1 for one inside no other
     * @param number its number in a numbered list, 0 in a list of bullets
     */
    record Item(int depth, int number, List<WebInline> inlines) implements WebBlock {

        public Item {
            depth = Math.max(1, depth);
            inlines = List.copyOf(inlines);
        }
    }

    /** A line across the page. */
    record Rule() implements WebBlock {
    }

    /** A table: its rows, each a list of cells, each cell what flows in it. {@code header} marks a heading row. */
    record Table(List<Row> rows) implements WebBlock {

        public Table {
            rows = List.copyOf(rows);
        }

        /** The most cells any row has. */
        public int columns() {
            int most = 0;
            for (final Row row : rows) {
                most = Math.max(most, row.cells().size());
            }
            return most;
        }

        /** A row of a table. */
        public record Row(boolean header, List<List<WebInline>> cells) {

            public Row {
                cells = cells.stream().map(List::copyOf).toList();
            }
        }
    }

    /** Text kept line for line, in a fixed-width type. */
    record Preformatted(List<String> lines) implements WebBlock {

        public Preformatted {
            lines = List.copyOf(lines);
        }
    }
}
