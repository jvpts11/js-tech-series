/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web.css;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CssSheetTest {

    @Test
    void parse_readsColoursAsTheWebWritesThem() {
        assertEquals(OptionalInt.of(0xFFFFCC00), CssColor.parse("#fc0"));
        assertEquals(OptionalInt.of(0xFF1D1D1F), CssColor.parse(" #1D1d1f "));
        assertEquals(OptionalInt.of(0x80102030), CssColor.parse("#10203080"));
        assertEquals(OptionalInt.of(0xFF010203), CssColor.parse("rgb(1, 2, 3)"));
        assertEquals(OptionalInt.of(0x80FF0000), CssColor.parse("rgba(255,0,0,.5)"));
        assertEquals(OptionalInt.of(0xFFFFA500), CssColor.parse("Orange"));
        assertEquals(OptionalInt.of(0), CssColor.parse("transparent"));
        assertTrue(CssColor.parse("#12").isEmpty(), "two digits are no colour");
        assertTrue(CssColor.parse("blurple").isEmpty(), "a colour nobody named");
        assertEquals(OptionalInt.of(0xFFFFCC00), CssColor.attribute("ffcc00"), "an old page leaves the sign out");
    }

    @Test
    void of_theRuleThatSaysMoreCountsOverTheRest() {
        final CssSheet sheet = CssSheet.parse("""
                /* the cards */
                .card { color: red; padding: 4px }
                p { color: blue; margin: 1px }
                p.card { padding: 9px }
                #top { color: green }
                """);
        assertEquals(Map.of("color", "red", "padding", "9px", "margin", "1px"),
                sheet.of(new Fake("p", "", Set.of("card"), 1, null)));
        assertEquals("green", sheet.of(new Fake("p", "top", Set.of("card"), 1, null)).get("color"));
        assertEquals("blue", sheet.of(new Fake("p", "", Set.of(), 1, null)).get("color"));
    }

    @Test
    void of_whatStandsInsideAndRightInsideAreToldApart() {
        final CssSheet sheet = CssSheet.parse("""
                .bar a { color: white }
                ul > li { margin: 2px }
                tr:nth-child(even) td { background: #eee }
                li:first-child { color: red }
                """);
        final Fake bar = new Fake("div", "", Set.of("bar"), 1, null);
        final Fake inner = new Fake("span", "", Set.of(), 1, bar);
        assertEquals(Map.of("color", "white"), sheet.of(new Fake("a", "", Set.of(), 1, inner)));
        assertTrue(sheet.of(new Fake("a", "", Set.of(), 1, null)).isEmpty(), "a link outside the bar");
        final Fake list = new Fake("ul", "", Set.of(), 1, null);
        assertEquals(Map.of("margin", "2px"), sheet.of(new Fake("li", "", Set.of(), 2, list)));
        assertTrue(sheet.of(new Fake("li", "", Set.of(), 2, inner)).isEmpty(), "an item in something else");
        assertEquals("red", sheet.of(new Fake("li", "", Set.of(), 1, inner)).get("color"));
        assertTrue(sheet.of(new Fake("td", "", Set.of(), 1, new Fake("tr", "", Set.of(), 3, null))).isEmpty());
        assertEquals("#eee", sheet.of(new Fake("td", "", Set.of(), 1, new Fake("tr", "", Set.of(), 4, null)))
                .get("background"));
    }

    @Test
    void parse_passesOverWhatItDoesNotKnow() {
        final CssSheet sheet = CssSheet.parse("""
                @import url("other.css");
                a:hover { color: red }
                @media (max-width: 600px) { a { color: green } b { color: green } }
                a[href] { color: green }
                a, b { color: blue }
                i { color: """);
        assertEquals(2, sheet.rules().size() - sheet.rules().stream().filter(rule -> rule.says().isEmpty()).count());
        assertEquals("blue", sheet.of(new Fake("a", "", Set.of(), 1, null)).get("color"));
        assertEquals("blue", sheet.of(new Fake("b", "", Set.of(), 1, null)).get("color"));
    }

    @Test
    void declarations_keepAnAddressWithASemicolonWhole() {
        assertEquals(Map.of("background", "url(a;b.pix) #fff", "color", "red"),
                CssSheet.declarations("background: url(a;b.pix) #fff; color: red !important;;"));
    }

    @Test
    void done_writesAStyleOut() {
        final Style style = made("""
                font-size: 32px; font-weight: bold; color: #ff0000; border-left: 3px solid; padding: 2px 4px 6px;
                margin: 0 auto; background: url('stars.pix') #000018; text-shadow: 1px 1px #222222; width: 50%""");
        assertEquals(2.0f, style.words().size());
        assertTrue(style.words().bold());
        assertEquals(0xFFFF0000, style.words().ink());
        assertEquals(0xFF222222, style.words().shadow());
        assertEquals(new Style.Sides(0, 0, 0, 2), style.box().border(), "three pixels of the web are a point and a half");
        assertEquals(0xFFFF0000, style.box().edges().left(), "an edge with no colour has its text's");
        assertEquals(new Style.Sides(1, 2, 3, 2), style.box().padding());
        assertTrue(style.box().autoLeft() && style.box().autoRight());
        assertEquals(new Style.Ground(0xFF000018, 0xFF000018, false, "stars.pix", true), style.box().ground());
        assertEquals(150, style.box().width().of(300, 0));
    }

    @Test
    void done_readsAGradientFromEitherEnd() {
        assertEquals(new Style.Ground(0xFFFFFFFF, 0xFF000000, false, "", true),
                made("background: linear-gradient(#fff, #000)").box().ground());
        assertEquals(new Style.Ground(0xFFFFFFFF, 0xFF000000, true, "", true),
                made("background: linear-gradient(to right, #fff, #000)").box().ground());
        assertEquals(new Style.Ground(0xFF000000, 0xFFFFFFFF, false, "", true),
                made("background: linear-gradient(to top, #fff 10%, #000)").box().ground());
    }

    @Test
    void done_readsAGridsColumnsAndARowsShares() {
        final Style grid = made("display: grid; grid-template-columns: 100px repeat(2, 1fr) 2fr; gap: 8px");
        assertEquals(Style.Display.GRID, grid.flow().display());
        assertEquals(List.of(Length.points(50.0f), new Length(1.0f, Length.Unit.SHARE),
                new Length(1.0f, Length.Unit.SHARE), new Length(2.0f, Length.Unit.SHARE)), grid.flow().columns());
        assertEquals(4, grid.flow().gap());
        assertEquals(1.0f, made("flex: 1").flow().grow());
        assertEquals(Length.points(60.0f), made("flex: 0 0 120px").box().width());
        assertEquals(Style.Display.BLOCK, made("flex-direction: column; display: flex").flow().display());
    }

    private static Style made(final String text) {
        return new StyleMaker(Style.Words.PLAIN, Style.Display.BLOCK).take(CssSheet.declarations(text)).done();
    }

    /** An element for a selector to be tried on. */
    private record Fake(String tag, String id, Set<String> classes, int place, Fake around)
            implements CssSelector.IStyled {
    }
}
