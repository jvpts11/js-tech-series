/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PageLayoutTest {

    @Test
    void lay_wrapsWordsAtTheWidth() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read("<p>aaaa bbbb cccc</p>"), 60, new Fixed());
        final List<PageLayout.Piece> text = texts(laid);
        assertEquals(2, text.size());
        assertEquals("aaaa bbbb ", text.get(0).text());
        assertEquals("cccc", text.get(1).text());
        assertTrue(text.get(1).y() > text.get(0).y());
    }

    @Test
    void lay_cutsAWordWiderThanTheLine() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read("<p>abcdefghijkl</p>"), 30, new Fixed());
        final List<PageLayout.Piece> text = texts(laid);
        assertEquals(List.of("abcde", "fghij", "kl"), text.stream().map(PageLayout.Piece::text).toList());
        for (final PageLayout.Piece piece : text) {
            assertTrue(piece.x() + piece.width() <= 30);
        }
    }

    @Test
    void lay_indentsListItemsUnderTheirMarks() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read("<ol><li>one</li></ol>"), 200, new Fixed());
        final PageLayout.Piece mark = laid.pieces().stream()
                .filter(p -> p.role() == PageLayout.Role.MARKER).findFirst().orElseThrow();
        assertEquals("1.", mark.text());
        assertEquals(PageLayout.INDENT, texts(laid).getFirst().x());
        assertTrue(mark.x() + mark.width() < PageLayout.INDENT);
    }

    @Test
    void lay_putsTableCellsSideBySideUnderTheirFrames() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read(
                "<table><tr><td>a</td><td>b</td></tr></table>"), 200, new Fixed());
        final List<PageLayout.Piece> text = texts(laid);
        assertEquals(PageLayout.CELL_PAD, text.get(0).x());
        assertEquals(100 + PageLayout.CELL_PAD, text.get(1).x());
        assertEquals(PageLayout.Role.CELL, laid.pieces().getFirst().role());
    }

    @Test
    void at_findsTheLinkAndTheFieldButNotPlainText() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read(
                "<p>go <a href=\"/x\">there</a></p><form><input name=q></form>"), 300, new Fixed());
        final PageLayout.Piece link = texts(laid).get(1);
        assertNotNull(laid.at(link.x() + 1, link.y() + 1));
        assertNull(laid.at(1, link.y() + 1));
        final PageLayout.Piece field = laid.pieces().stream()
                .filter(p -> p.role() == PageLayout.Role.FIELD).findFirst().orElseThrow();
        assertEquals(field, laid.at(field.x() + 1, field.y() + 1));
    }

    @Test
    void lay_givesTheHeightOfEverything() {
        final PageLayout.Laid laid = PageLayout.lay(HtmlReader.read("<h1>A</h1><p>b</p>"), 100, new Fixed());
        assertTrue(laid.height() >= 20 + 10);
    }

    private static List<PageLayout.Piece> texts(final PageLayout.Laid laid) {
        return laid.pieces().stream().filter(p -> p.role() == PageLayout.Role.TEXT).toList();
    }

    /* Six pixels a character, lines of ten, headings twice as tall; fields eighty wide. */
    private static final class Fixed implements IPageMetrics {

        @Override
        public int width(final String text, final WebInline.Span style, final int heading) {
            return text.length() * 6;
        }

        @Override
        public int lineHeight(final int heading) {
            return heading > 0 ? 20 : 10;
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
