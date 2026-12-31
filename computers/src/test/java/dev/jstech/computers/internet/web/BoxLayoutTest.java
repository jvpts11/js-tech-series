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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.internet.web.PageLayout.Piece;
import dev.jstech.computers.internet.web.PageLayout.Role;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class BoxLayoutTest {

    @Test
    void read_onlyWhatTheBrowserKnowsGivesAPageALook() {
        final String plain = "<h1>Ores</h1><p>Words</p>";
        final String old = "<body bgcolor=ffcc00><p>Words</p></body>";
        final String styled = "<style>p { color: red }</style><p>Words</p>";
        assertNull(HtmlReader.read(plain, "", WebLook.STYLES).look());
        assertNotNull(HtmlReader.read(styled, "", WebLook.STYLES).look());
        assertNull(HtmlReader.read(styled, "", WebLook.COLOURS).look(), "a browser that knows no style draws it plain");
        assertEquals(0xFFFFCC00, laid(old, WebLook.COLOURS, 300).ground().colour());
        assertEquals(0, laid(old, WebLook.WORDS, 300).ground().colour(), "and one of the first ones knows no colour");
    }

    @Test
    void read_keepsTitleFormsAndFields() {
        final WebPage page = HtmlReader.read("""
                <html><head><title>Mine  Shop</title><link rel="stylesheet" href="/Site.css"></head><body>
                <form action="/buy" method="post"><input name=item value="iron"><select name=many><option>1<option
                selected>8</select><button name=go class=buy>Add to <b>cart</b></button></form></body></html>""",
                ".buy { background: blue }", WebLook.STYLES);
        assertEquals("Mine Shop", page.title());
        assertEquals(List.of(new WebPage.Form("/buy", true)), page.forms());
        final List<WebInline.Field> fields = page.inlines().stream().filter(WebInline.Field.class::isInstance)
                .map(WebInline.Field.class::cast).toList();
        assertEquals(List.of("iron", "8", "Add to cart"), fields.stream().map(WebInline.Field::value).toList());
        assertTrue(fields.stream().allMatch(field -> field.form() == 0));
    }

    @Test
    void lay_paddingBorderAndMarginMakeRoomRoundTheWords() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } .a { background: #111; padding: 8px 12px; border: 2px solid red; margin: 20px }""",
                "<div class=a>Hello</div>", 200);
        final Piece box = only(laid, Role.BOX);
        final Piece words = only(laid, Role.TEXT);
        assertEquals(List.of(10, 10, 180, 20), List.of(box.x(), box.y(), box.width(), box.height()));
        assertEquals(10 + 1 + 6, words.x());
        assertEquals(10 + 1 + 4, words.y());
        assertEquals(40, laid.height());
    }

    @Test
    void lay_marginsOfTwoBlocksAreTheLargerOfThem() {
        final PageLayout.Laid laid = styled("body { margin: 0 } p { margin: 10px 0 } .far { margin: 40px 0 }",
                "<p>one</p><p class=far>two</p><p>three</p>", 200);
        assertEquals(List.of(5, 35, 65), texts(laid).stream().map(Piece::y).toList());
    }

    @Test
    void lay_aRowSharesItsRoomAndStandsItsThingsAsTallAsEachOther() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } .row { display: flex; gap: 20px } .card { flex: 1; background: #fff }""",
                "<div class=row><div class=card>a</div><div class=card>b<br>c</div><div class=card>d</div></div>", 320);
        final List<Piece> cards = of(laid, Role.BOX);
        assertEquals(List.of(0, 110, 220), cards.stream().map(Piece::x).toList());
        assertEquals(List.of(100, 100, 100), cards.stream().map(Piece::width).toList());
        assertEquals(List.of(20, 20, 20), cards.stream().map(Piece::height).toList());
    }

    @Test
    void lay_aRowPutsWhatIsLeftWhereItIsTold() {
        final String page = "<div class=row><b>ab</b><i>cd</i></div>";
        final String base = "body { margin: 0 } .row { display: flex; ";
        assertEquals(List.of(0, 12), starts(styled(base + "}", page, 100)));
        assertEquals(List.of(0, 88), starts(styled(base + "justify-content: space-between }", page, 100)));
        assertEquals(List.of(76, 88), starts(styled(base + "justify-content: flex-end }", page, 100)));
        assertEquals(List.of(0, 88), starts(styled(base + "} i { margin-left: auto }", page, 100)));
    }

    @Test
    void lay_aRowThatWrapsGoesOnUnderItself() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } .row { display: flex; flex-wrap: wrap; gap: 8px } .card { width: 80px }""",
                "<div class=row><div class=card>a</div><div class=card>b</div><div class=card>c</div></div>", 90);
        assertEquals(List.of(0, 44, 0), starts(laid));
        assertEquals(List.of(0, 0, 14), texts(laid).stream().map(Piece::y).toList());
    }

    @Test
    void lay_aGridKeepsItsColumns() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } .g { display: grid; grid-template-columns: 40px 1fr 1fr; gap: 20px }""",
                "<div class=g><p>a</p><p>b</p><p>c</p><p>d</p></div>", 200);
        assertEquals(List.of(0, 30, 120, 0), starts(laid));
    }

    @Test
    void lay_aTableFitsItsColumnsToItsWordsAndAlignsItsCells() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } table { width: 100% } td { padding: 0 } .n { text-align: right; width: 60px }""",
                "<table><tr><td>Iron ingot<td class=n>4<tr><td>Coal<td class=n>12</table>", 200);
        final List<Piece> words = texts(laid);
        assertEquals(List.of("Iron ingot", "4", "Coal", "12"), words.stream().map(Piece::text).toList());
        assertEquals(List.of(0, 194, 0, 188), starts(laid));
        assertEquals(List.of(0, 0, 10, 10), words.stream().map(Piece::y).toList());
    }

    @Test
    void lay_aCellOverSeveralColumnsTakesThemAll() {
        final PageLayout.Laid laid = laid("""
                <body><table border=1 cellpadding=2 cellspacing=0><tr><td colspan=2>Head<tr><td>aaaa<td>bbbb
                </table></body>""", WebLook.COLOURS, 300);
        final List<Piece> cells = of(laid, Role.BOX).stream().skip(1).toList();
        assertEquals(3, cells.size());
        assertEquals(cells.get(1).width() + cells.get(2).width(), cells.getFirst().width());
        assertTrue(of(laid, Role.BOX).getFirst().width() < 100, "a table is no wider than it needs");
    }

    @Test
    void lay_aCellIsNeverNarrowerThanItsWordAndStandsWhereItsRowSays() {
        final PageLayout.Laid laid = laid("""
                <body text=ffffff><table cellpadding=0 cellspacing=0><tr valign=top><td width=6>Hardness<td>3<br>4
                </table><input name=a></body>""", WebLook.COLOURS, 300);
        final List<Piece> words = texts(laid);
        assertEquals(List.of("Hardness", "3", "4"), words.stream().map(piece -> piece.text().strip()).toList());
        assertEquals(words.getFirst().y(), words.get(1).y(), "the row stands its cells' words at the top");
        assertEquals(words.getFirst().x() + 48, words.get(1).x());
        assertEquals(0, of(laid, Role.FIELD).getFirst().look().words().ink(), "a field is written as its browser does");
    }

    @Test
    void read_aFieldOfSeveralLinesKeepsThem() {
        final WebPage page = HtmlReader.read("<body bgcolor=red><textarea name=t>one\ntwo</textarea></body>", "",
                WebLook.STYLES);
        assertEquals("one\ntwo", ((WebInline.Field) page.inlines().getFirst()).value());
    }

    @Test
    void lay_theOldTagsStandThingsInTheMiddle() {
        final PageLayout.Laid laid = laid("""
                <body><center><font size=6 color=ff0000>Hi</font><table width=50%><tr><td>a</table></center></body>""",
                WebLook.COLOURS, 212);
        final Piece title = texts(laid).getFirst();
        assertEquals(2.0f, title.look().words().size());
        assertEquals(0xFFFF0000, title.look().words().ink());
        assertEquals(106, title.x() + title.width() / 2);
        assertEquals(56 + 1, texts(laid).get(1).x(), "a table half as wide as the page, in the middle of it");
    }

    @Test
    void lay_smallBoxesStandInALineAndTurnToTheNext() {
        final PageLayout.Laid laid = styled("""
                body { margin: 0 } .tag { display: inline-block; padding: 2px 8px; background: #ddd }""",
                "see <span class=tag>debian</span> <span class=tag>caves</span> now", 90);
        final List<Piece> tags = of(laid, Role.BOX);
        assertEquals(List.of(24, 0), tags.stream().map(Piece::x).toList());
        assertEquals(List.of(44, 38), tags.stream().map(Piece::width).toList());
        assertEquals(List.of(0, 12), tags.stream().map(Piece::y).toList());
    }

    @Test
    void lay_whiteSpaceIsOneSpaceAcrossTags() {
        final PageLayout.Laid laid = styled("body { margin: 0 }", "<p>  one <b> two</b>\n <i>three</i>&nbsp;&nbsp;x</p>",
                400);
        assertEquals("one two three  x", String.join("", texts(laid).stream().map(Piece::text).toList()));
    }

    @Test
    void at_findsTheBoxOfALink() {
        final PageLayout.Laid laid = styled("body { margin: 0 } a { display: block; padding: 20px; background: #eee }",
                "<a href=/deals>Deals</a>", 200);
        assertEquals("/deals", laid.at(150, 3).inline().href());
        assertNull(laid.at(150, 60));
    }

    @Test
    void lay_aPictureKeepsItsShape() {
        final PageLayout.Laid laid = styled("img { width: 64px } .t { height: 20px; width: auto }",
                "<a href=/x><img src=a.pix></a><img class=t src=a.pix>", 300);
        final List<Piece> pictures = of(laid, Role.PICTURE);
        assertEquals(List.of(32, 10), pictures.stream().map(Piece::width).toList());
        assertEquals(List.of(32, 10), pictures.stream().map(Piece::height).toList());
        assertEquals("/x", pictures.getFirst().inline().href());
    }

    @Test
    void pictures_namesTheGroundsAndTheImagesOnce() {
        final WebPage page = HtmlReader.read("""
                <body background=stars.pix><img src=me.pix><img src=item:minecraft:coal><img src=me.pix></body>""", "",
                WebLook.COLOURS);
        assertEquals(Set.of("stars.pix", "me.pix", "item:minecraft:coal"), page.pictures());
    }

    @Test
    void lay_aPageOfTablesInTablesIsLaidInNoTime() {
        final StringBuilder page = new StringBuilder("<style>td { padding: 1px }</style>");
        for (int i = 0; i < 200; i++) {
            page.append("<table><tr><td>a<td><div style='display: flex'>");
        }
        page.append("<i>deep</i>");
        final PageLayout.Laid laid = Assertions.assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> laid(page.toString(), WebLook.STYLES, 300));
        assertFalse(laid.pieces().isEmpty());
    }

    private static PageLayout.Laid styled(final String sheet, final String body, final int width) {
        return laid("<style>" + sheet + "</style>" + body, WebLook.STYLES, width);
    }

    private static PageLayout.Laid laid(final String html, final WebLook look, final int width) {
        return PageLayout.lay(HtmlReader.read(html, "", look), width, new Fixed());
    }

    private static List<Piece> of(final PageLayout.Laid laid, final Role role) {
        return laid.pieces().stream().filter(piece -> piece.role() == role).toList();
    }

    private static List<Piece> texts(final PageLayout.Laid laid) {
        return of(laid, Role.TEXT);
    }

    private static List<Integer> starts(final PageLayout.Laid laid) {
        return texts(laid).stream().map(Piece::x).toList();
    }

    private static Piece only(final PageLayout.Laid laid, final Role role) {
        final List<Piece> found = of(laid, role);
        assertEquals(1, found.size());
        return found.getFirst();
    }

    /* Six points a letter and lines of ten, by the size of the text. */
    private static final class Fixed implements IPageMetrics {

        @Override
        public int width(final String text, final WebInline.Span style, final int heading) {
            return widthAt(text, style, 1.0f);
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
