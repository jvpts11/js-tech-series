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

class HtmlReaderTest {

    @Test
    void read_takesTheTitleHeadingsAndParagraphs() {
        final WebPage page = HtmlReader.read("<html><head><title> Overworld  Supply </title></head><body>"
                + "<h1>Stock</h1><p>Iron   and\n copper.</p></body></html>");
        assertEquals("Overworld Supply", page.title());
        assertEquals(2, page.blocks().size());
        final WebBlock.Heading heading = assertInstanceOf(WebBlock.Heading.class, page.blocks().get(0));
        assertEquals(1, heading.level());
        assertEquals("Iron and copper.", words(page.blocks().get(1)));
    }

    @Test
    void read_keepsStylesAndLinksAsTheirOwnRuns() {
        final WebPage page = HtmlReader.read("<p>See <b>the <a href=\"/stock\">stock</a></b> now</p>");
        final List<WebInline> runs = ((WebBlock.Paragraph) page.blocks().getFirst()).inlines();
        final WebInline.Span link = (WebInline.Span) runs.get(2);
        assertEquals("stock", link.text());
        assertEquals("/stock", link.href());
        assertTrue(link.bold());
        assertFalse(((WebInline.Span) runs.get(0)).bold());
        assertEquals("See the stock now", words(page.blocks().getFirst()));
    }

    @Test
    void read_numbersOrderedListsAndIndentsNestedOnes() {
        final WebPage page = HtmlReader.read("<ol><li>Joining<li>Rights<ul><li>See</li></ul></li></ol>");
        final WebBlock.Item first = (WebBlock.Item) page.blocks().get(0);
        final WebBlock.Item second = (WebBlock.Item) page.blocks().get(1);
        final WebBlock.Item nested = (WebBlock.Item) page.blocks().get(2);
        assertEquals(1, first.number());
        assertEquals(2, second.number());
        assertEquals(0, nested.number());
        assertEquals(2, nested.depth());
    }

    @Test
    void read_startsAListAndATextAreaAtTheValueTheyAreGiven() {
        final WebPage page = HtmlReader.read("<form><select name=\"colour\" value=\"Blue\"><option>Red</option>"
                + "<option>Blue</option></select><textarea name=\"notes\" value=\"two ores\"></textarea></form>");
        final List<WebInline.Field> fields = page.blocks().stream()
                .filter(WebBlock.Paragraph.class::isInstance).map(WebBlock.Paragraph.class::cast)
                .flatMap(block -> block.inlines().stream()).filter(WebInline.Field.class::isInstance)
                .map(WebInline.Field.class::cast).toList();
        assertEquals(List.of("Blue", "two ores"), fields.stream().map(WebInline.Field::value).toList());
    }

    @Test
    void read_buildsTablesWithTheirHeaderRow() {
        final WebPage page = HtmlReader.read("<table><tr><th>Item</th><th>Stock</th></tr>"
                + "<tr><td>Iron</td><td>18,432</td></tr></table>");
        final WebBlock.Table table = (WebBlock.Table) page.blocks().getFirst();
        assertEquals(2, table.rows().size());
        assertTrue(table.rows().get(0).header());
        assertFalse(table.rows().get(1).header());
        assertEquals(2, table.columns());
    }

    @Test
    void read_givesFormsTheirFieldsAndHowTheyAreSent() {
        final WebPage page = HtmlReader.read("<form action=\"/order\" method=\"post\">Item <input name=item size=10>"
                + "<input type=hidden name=s value=7><input type=checkbox name=fast checked>"
                + "<select name=n><option>1<option selected>2</select><button>Order</button></form>");
        assertEquals(1, page.forms().size());
        assertTrue(page.forms().getFirst().post());
        assertEquals("/order", page.forms().getFirst().action());
        final List<WebInline> runs = ((WebBlock.Paragraph) page.blocks().getFirst()).inlines();
        final WebInline.Field item = (WebInline.Field) runs.get(1);
        assertEquals(WebInline.Field.Kind.TEXT, item.kind());
        assertEquals(10, item.size());
        assertEquals(0, item.form());
        assertTrue(((WebInline.Field) runs.get(3)).checked());
        final WebInline.Field select = (WebInline.Field) runs.get(4);
        assertEquals("2", select.value());
        assertEquals(List.of("1", "2"), select.options());
        assertEquals("Order", ((WebInline.Field) runs.get(5)).value());
    }

    @Test
    void read_hidesScriptsAndStylesAndForgivesUnknownTags() {
        final WebPage page = HtmlReader.read("<style>p{}</style><script>x<1</script><blink>Hello</blink> &amp; bye");
        assertEquals(1, page.blocks().size());
        assertEquals("Hello & bye", words(page.blocks().getFirst()));
    }

    @Test
    void read_keepsPreformattedTextLineForLine() {
        final WebPage page = HtmlReader.read("<pre>\ndeb http://mirror  main\n  next</pre>");
        final WebBlock.Preformatted kept = (WebBlock.Preformatted) page.blocks().getFirst();
        assertEquals(List.of("deb http://mirror  main", "  next"), kept.lines());
    }

    @Test
    void read_cutsAPageAtTheMostBlocks() {
        final StringBuilder html = new StringBuilder();
        for (int i = 0; i < HtmlReader.MOST_BLOCKS + 50; i++) {
            html.append("<hr>");
        }
        assertEquals(HtmlReader.MOST_BLOCKS, HtmlReader.read(html.toString()).blocks().size());
    }

    @Test
    void decode_writesOutReferences() {
        assertEquals("<a> & \"b\" 'c' A", HtmlReader.decode("&lt;a&gt; &amp; &quot;b&quot; &#39;c&#39; &#x41;"));
        assertEquals("R&D;", HtmlReader.decode("R&D;"));
    }

    private static String words(final WebBlock block) {
        final List<WebInline> runs = switch (block) {
            case WebBlock.Paragraph paragraph -> paragraph.inlines();
            case WebBlock.Heading heading -> heading.inlines();
            case WebBlock.Item item -> item.inlines();
            default -> List.of();
        };
        final StringBuilder out = new StringBuilder();
        for (final WebInline run : runs) {
            if (run instanceof WebInline.Span span) {
                out.append(span.text());
            }
        }
        return out.toString();
    }
}
