/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

/* What pages come with that is not as the simple HTML has it, and what a page made to stall its reader asks for. */
class WebPageEdgesTest {

    @Test
    void read_keepsALessThanWrittenInTheText() {
        assertEquals("if a < b and c > d", words(HtmlReader.read("<p>if a < b and c > d</p>").blocks().getFirst()));
        assertEquals("x<3 and 5 <", words(HtmlReader.read("<p>x<3 and 5 <</p>").blocks().getFirst()));
    }

    @Test
    void read_endsATagPastTheGreaterThanInItsQuotes() {
        final WebPage page = HtmlReader.read("<p><a title=\"a>b\" href='/x?q=\">\"'>go</a> on</p>");
        final List<WebInline> runs = ((WebBlock.Paragraph) page.blocks().getFirst()).inlines();
        assertEquals("/x?q=\">\"", ((WebInline.Span) runs.getFirst()).href());
        assertEquals("go on", words(page.blocks().getFirst()));
    }

    @Test
    void read_endsATagWithAQuoteLeftOpenAtItsFirstGreaterThan() {
        final WebPage page = HtmlReader.read("<p class=\"wide>Iron</p><p>Copper</p>");
        assertEquals("Iron", words(page.blocks().get(0)));
        assertEquals("Copper", words(page.blocks().get(1)));
    }

    @Test
    void read_keepsEveryRowOfATableAnotherStandsIn() {
        final WebPage page = HtmlReader.read("<table><tr><td>Stock</td><td>Today</td></tr><tr><td>Iron"
                + "<table><tr><td>bars</td><td>64</td></tr></table></td><td>more</td></tr>"
                + "<tr><td>Copper</td><td>32</td></tr></table><p>end</p>");
        assertEquals(4, page.blocks().size());
        final WebBlock.Table above = assertInstanceOf(WebBlock.Table.class, page.blocks().get(0));
        final WebBlock.Table inner = assertInstanceOf(WebBlock.Table.class, page.blocks().get(1));
        final WebBlock.Table below = assertInstanceOf(WebBlock.Table.class, page.blocks().get(2));
        assertEquals(List.of("Stock|Today", "Iron"), rows(above));
        assertEquals(List.of("bars|64"), rows(inner));
        assertEquals(List.of("|more", "Copper|32"), rows(below), "the row goes on under its own columns");
        assertEquals("end", words(page.blocks().get(3)));
    }

    @Test
    void read_showsNoEmptyRowsRoundATableThatFillsItsCell() {
        final WebPage page = HtmlReader.read("<table><tr><td><table><tr><td>a</td></tr></table></td></tr></table>");
        assertEquals(1, page.blocks().size());
        assertEquals(List.of("a"), rows((WebBlock.Table) page.blocks().getFirst()));
    }

    @Test
    void read_closesEveryTableLeftOpen() {
        final WebPage page = HtmlReader.read("<table><tr><td>out<table><tr><td>in");
        assertEquals(List.of("out"), rows((WebBlock.Table) page.blocks().get(0)));
        assertEquals(List.of("in"), rows((WebBlock.Table) page.blocks().get(1)));
    }

    @Test
    void read_breaksPreformattedLinesWhereTheyAreBroken() {
        final WebBlock.Preformatted kept = (WebBlock.Preformatted) HtmlReader.read(
                "<pre>line one<br>line two</pre>").blocks().getFirst();
        assertEquals(List.of("line one", "line two"), kept.lines());
    }

    @Test
    void read_keepsTheSpacesWrittenToBeKept() {
        assertEquals("  a   b", words(HtmlReader.read("<p>&nbsp;&nbsp;a&nbsp; &nbsp;b</p>").blocks().getFirst()));
    }

    @Test
    void decode_writesOutEveryCharacterThereIs() {
        assertEquals("\u20ac \u2605 " + Character.toString(0x1F600), HtmlReader.decode("&#8364; &#9733; &#x1F600;"));
        assertEquals("? ? ?", HtmlReader.decode("&#7; &#xD800; &#9999999;"));
    }

    @Test
    void lay_framesOnlyTheCellsARowHas() {
        final StringBuilder html = new StringBuilder("<table><tr>").append("<td>".repeat(4_000));
        final int rows = 1_900;
        html.append("<tr><td>".repeat(rows)).append("</table>");
        final WebPage page = HtmlReader.read(html.toString());
        final PageLayout.Laid laid = PageLayout.lay(page, 400, new Fixed());
        assertEquals(HtmlReader.MOST_COLUMNS, ((WebBlock.Table) page.blocks().getFirst()).columns());
        assertEquals(HtmlReader.MOST_COLUMNS + rows, laid.pieces().size());
        assertTrue(laid.height() > 0);
        assertFalse(laid.pieces().stream().anyMatch(piece -> piece.role() != PageLayout.Role.CELL));
    }

    /* The words of each row's cells, a bar between two. */
    private static List<String> rows(final WebBlock.Table table) {
        return table.rows().stream().map(row -> String.join("|", row.cells().stream()
                .map(WebPageEdgesTest::text).toList())).toList();
    }

    private static String words(final WebBlock block) {
        return text(((WebBlock.Paragraph) block).inlines());
    }

    private static String text(final List<WebInline> runs) {
        final StringBuilder out = new StringBuilder();
        for (final WebInline run : runs) {
            if (run instanceof WebInline.Span span) {
                out.append(span.text());
            }
        }
        return out.toString();
    }

    /* Six pixels a character, lines of ten; fields eighty wide. */
    private static final class Fixed implements IPageMetrics {

        @Override
        public int width(final String text, final WebInline.Span style, final int heading) {
            return text.length() * 6;
        }

        @Override
        public int lineHeight(final int heading) {
            return 10;
        }

        @Override
        public int widthAt(final String text, final WebInline.Span style, final float size) {
            return Math.round(text.length() * 6 * size);
        }

        @Override
        public int lineAt(final float size) {
            return Math.round(10 * size);
        }

        @Override
        public int fieldWidth(final WebInline.Field field) {
            return 80;
        }

        @Override
        public int fieldHeight(final WebInline.Field field) {
            return 12;
        }
    }
}
