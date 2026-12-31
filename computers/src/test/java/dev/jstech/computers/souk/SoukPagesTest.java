/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.PageWords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoukPagesTest {

    private SoukSite site;

    @BeforeEach
    void open() {
        this.site = new SoukSite("srv");
    }

    @Test
    void title_namesTheListingShown() {
        this.site.join("Steve", "h", "trc1qsteve", 1L);
        final SoukSite.Listing listed = this.list("64 Diamonds");

        assertEquals("64 Diamonds", SoukPages.title(SoukPath.listing(listed.id()), this.site).english());
        assertEquals("Not found", SoukPages.title(SoukPath.listing(99), this.site).english());
        assertEquals("My orders", SoukPages.title(SoukPath.of(SoukPath.Page.ORDERS), this.site).english());
    }

    @Test
    void html_ofTheFirstPageSaysWhatThereIsToBuy() {
        assertEquals("OpenSouk", HtmlReader.read(SoukPages.html(SoukPath.home(), this.site)).title());
        assertTrue(this.said(SoukPath.home()).contains("0 sellers, 0 listings"), this.said(SoukPath.home()));
        assertTrue(this.said(SoukPath.home()).contains("Nothing is for sale here yet."));

        this.site.join("Steve", "h", "trc1qsteve", 1L);
        this.list("64 Diamonds");

        final String said = this.said(SoukPath.home());
        assertTrue(said.contains("1 seller, 1 listing"), said);
        assertFalse(said.contains("Nothing is for sale"), said);
    }

    @Test
    void html_ofAPageOnlyAComputerHasSaysSo() {
        final String said = this.said(SoukPath.of(SoukPath.Page.ORDERS));

        assertTrue(said.contains("open OpenSouk in a computer's browser"), said);
        assertEquals("My orders - OpenSouk", HtmlReader.read(SoukPages.html(SoukPath.of(SoukPath.Page.ORDERS), this.site))
                .title());
    }

    private String said(final SoukPath path) {
        return PageWords.of(HtmlReader.read(SoukPages.html(path, this.site)));
    }

    private SoukSite.Listing list(final String title) {
        return this.site.list("Steve", SoukSite.Kind.ITEM, title, "", 1L, "", 64, "", "", 0, 1L);
    }
}
