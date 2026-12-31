/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.core.text.ITextLanguage;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SiteWordsTest {

    private static final TextKey SOLD_BY = TextKey.of("jsc.test.sold_by", "Sold by %s");
    private static final ITextLanguage OTHER = Map.of("jsc.test.sold_by", "Vendido por %s")::get;

    @Test
    void read_saysASentenceOfTheSitesInTheReadersLanguage() {
        final String page = "<p>" + SiteWords.html(SOLD_BY.with("Al & <Bo>")) + "</p>";

        assertEquals("<p>Vendido por Al &amp; &lt;Bo&gt;</p>", SiteWords.read(page, OTHER));
    }

    @Test
    void read_leavesTheEnglishWhereTheLanguageHasNoneOfIt() {
        final String page = "<h1>" + SiteWords.html(TextKey.of("jsc.test.unknown", "Cost: $1 \\ each").text()) + "</h1>";

        assertEquals("<h1>Cost: $1 \\ each</h1>", SiteWords.read(page, OTHER));
    }

    @Test
    void html_ofDataIsTheDataAlone() {
        assertEquals("Al &amp; Bo", SiteWords.html(Text.literal("Al & Bo")));
        final String written = "<p>a page a player wrote</p>";
        assertSame(written, SiteWords.read(written, OTHER));
    }

    /** Whoever reads the page with no language to say it in, as curl and a program do, has the English. */
    @Test
    void html_isReadInEnglishByWhatDoesNotKnowTheTag() {
        final WebPage page = HtmlReader.read("<title>" + SiteWords.html(SOLD_BY.with("Al")) + "</title><p>"
                + SiteWords.html(SOLD_BY.with("Bo")) + "</p>");

        assertEquals("Sold by Al", page.title());
        assertTrue(PageWords.of(page).contains("Sold by Bo"), PageWords.of(page));
    }

    @Test
    void plainSite_saysItsNameAfterThePagesAndItsWordsApart() {
        final String page = new PlainSite(Text.literal("tools/lathe"), "KnotHub", "#24507a")
                .quiet(SOLD_BY.with("Al"), Text.literal("3 stars")).html();

        assertTrue(page.contains("<title>tools/lathe - KnotHub</title>"), page);
        assertTrue(SiteWords.read(page, OTHER).contains("Vendido por Al, 3 stars"), page);
        assertTrue(new PlainSite(Text.EMPTY, "KnotHub", "#24507a").html().contains("<title>KnotHub</title>"));
    }
}
