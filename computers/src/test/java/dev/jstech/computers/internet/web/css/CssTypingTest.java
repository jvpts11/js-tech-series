/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.edit.CodeRuns;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CssTypingTest {

    private static final List<String> SHEET = List.of(
            "/* the bar", "   and more */ .bar {", "    background: #1d1d1f;", "    padding: 8px 14px;",
            "    border: 1px solid white; color: #fff", "}", "p { color: red; }", "a:hover { width: 10px }");

    @Test
    void colours_tellSelectorsPropertiesValuesAndComments() {
        final List<CodeRuns.Span> spans = CssTyping.colours(SHEET);
        assertTrue(spans.contains(new CodeRuns.Span(1, 1, 10, CodeRuns.Ink.COMMENT)));
        assertTrue(spans.contains(new CodeRuns.Span(2, 1, 14, CodeRuns.Ink.COMMENT)), "a comment goes on: " + spans);
        assertTrue(spans.contains(new CodeRuns.Span(2, 16, 4, CodeRuns.Ink.NAME)), "the rule's name: " + spans);
        assertTrue(spans.contains(new CodeRuns.Span(3, 5, 10, CodeRuns.Ink.KEYWORD)), "a property: " + spans);
        assertTrue(spans.contains(new CodeRuns.Span(3, 17, 7, CodeRuns.Ink.TEXT)), "its value: " + spans);
        assertTrue(spans.contains(new CodeRuns.Span(7, 1, 1, CodeRuns.Ink.NAME)), "a rule on one line: " + spans);
        assertTrue(spans.contains(new CodeRuns.Span(8, 1, 7, CodeRuns.Ink.NAME)), "its colon is no property: " + spans);
    }

    @Test
    void samples_areTheColoursTheLinesGive() {
        assertEquals(Map.of(3, 0xFF1D1D1F, 5, 0xFFFFFFFF, 7, 0xFFFF0000), CssTyping.samples(SHEET));
    }

    @Test
    void is_goesByTheFilesName() {
        assertTrue(CssTyping.is("Users/dev/shop/Site.CSS"));
        assertFalse(CssTyping.is("Pages/Index.blz"));
    }
}
