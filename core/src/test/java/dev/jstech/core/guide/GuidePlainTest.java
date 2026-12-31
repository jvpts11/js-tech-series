/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GuidePlainTest {

    @Test
    void of_writesAnEntryAsWordsAndKeepsTheShapeOfItsListsAndCode() {
        final GuideEntry entry = new GuideEntry("jsc:page", "jsc:section", 0, "title", "", List.of(), List.of(
                new GuideBlock.Paragraph("first"), new GuideBlock.Heading("head"),
                new GuideBlock.Steps(List.of("one", "two")), new GuideBlock.Note("note"),
                new GuideBlock.Listing("Shop.sgs", "sigma", List.of("class Shop {", "}")),
                new GuideBlock.Define("term", "definition")));

        assertEquals("""
                # A page

                It stands first, by the server.

                ## How

                1. Do one.
                2. Do two.

                Mind it.

                ```Shop.sgs
                class Shop {
                }
                ```

                Rack: where servers stand""", GuidePlain.of(entry, new Words(Map.of("title", "A page", "first",
                "It stands first, by the [server](jsc:server).", "head", "How", "one", "Do one.", "two", "Do two.",
                "note", "Mind it.", "term", "Rack", "definition", "where servers stand"))));
    }

    /** The sentences of a page, and nothing of how they are drawn. */
    private record Words(Map<String, String> all) implements IGuideText {

        @Override
        public String text(final String key, final Object... args) {
            return all.getOrDefault(key, key);
        }

        @Override
        public int width(final String text, final TextSize size) {
            return text.length();
        }

        @Override
        public int recipeCount(final String type, final String output) {
            return 0;
        }

        @Override
        public String amount(final long value, final String unit) {
            return value + " " + unit;
        }
    }
}
