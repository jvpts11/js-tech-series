/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class SearchPagesTest {

    private static final SearchPages.Site WIKI = new SearchPages.Site("wiki", "BlockWiki",
            "Iron Ore is the ore most of the world is made with. Diamond lies deeper than iron.");
    private static final SearchPages.Site SHOP = new SearchPages.Site("shop", "Diamond Shop", "Buy and sell.");
    private static final SearchPages.Site MIRROR = new SearchPages.Site("mirror", "", "");
    private static final List<SearchPages.Site> ALL = List.of(WIKI, SHOP, MIRROR);

    @Test
    void found_putsTheSiteNamedByTheWordBeforeTheOneThatSaysIt() {
        assertEquals(List.of(SHOP, WIKI), SearchPages.found("Diamond", ALL));
    }

    @Test
    void found_wantsEveryWord() {
        assertEquals(List.of(WIKI), SearchPages.found("diamond iron", ALL));
        assertTrue(SearchPages.found("diamond emerald", ALL).isEmpty());
    }

    @Test
    void found_knowsASiteThatSaysNothingByItsName() {
        assertEquals(List.of(MIRROR), SearchPages.found("mirr", ALL));
    }

    @Test
    void page_leadsToEachSiteAndShowsTheWordsRoundTheOneFound() {
        final String page = SearchPages.page("deeper", ALL);
        assertTrue(page.contains("<a href=\"http://wiki/\">BlockWiki</a>"), page);
        assertTrue(page.contains("lies deeper than iron"), page);
        assertFalse(page.contains("http://shop/"), page);
    }

    @Test
    void page_listsTheSitesThereAreWhenNoneIsFound() {
        final String page = SearchPages.page("emerald", ALL);
        assertTrue(page.contains("http://wiki/") && page.contains("http://shop/") && page.contains("http://mirror/"),
                page);
    }

    @Test
    void page_writesOutWhatWasAskedSoItIsNoMarkOfThePage() {
        final String page = SearchPages.page("<b>\"x\"&", ALL);
        assertFalse(page.contains("<b>"), page);
        assertTrue(page.contains("&lt;b&gt;&quot;x&quot;&amp;"), page);
    }

    @Test
    void page_ofNothingAskedIsTheFrontPageWithItsBox() {
        final String page = SearchPages.page("  ", ALL);
        assertTrue(page.contains("<form action=\"/search\">") && page.contains("name=\"q\""), page);
        assertFalse(page.contains("http://wiki/"), page);
    }

    @Test
    void mosaiksPages_listTheSitesByName() {
        final String page = MosaikPages.page("/whats-new.html", ALL);
        assertTrue(page.indexOf("http://mirror/") < page.indexOf("http://shop/")
                && page.indexOf("http://shop/") < page.indexOf("http://wiki/"), page);
        assertTrue(MosaikPages.page("/", List.of()).contains("href=\"manual/\""));
    }
}
