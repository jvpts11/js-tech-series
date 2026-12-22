/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SoukPagesTest {

    @Test
    void title_namesTheListingShown() {
        final SoukSite site = new SoukSite("srv");
        site.join("Steve", "h", "trc1qsteve", 1L);
        final SoukSite.Listing listed = site.list("Steve", SoukSite.Kind.ITEM, "64 Diamonds", "", 1L, "", 64, "", "",
                0, 1L);

        assertEquals("64 Diamonds - OpenSouk", SoukPages.title(SoukPath.listing(listed.id()), site));
        assertEquals("Not found - OpenSouk", SoukPages.title(SoukPath.listing(99), site));
    }

    @Test
    void title_ofTheHomePageIsTheSitesName() {
        assertEquals("OpenSouk", SoukPages.title(SoukPath.home(), new SoukSite("srv")));
        assertEquals("My orders - OpenSouk", SoukPages.title(SoukPath.of(SoukPath.Page.ORDERS), new SoukSite("srv")));
    }
}
