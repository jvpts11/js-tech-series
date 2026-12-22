/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

/**
 * The titles of OpenSouk's pages in the HTML its server answers with, for whatever reads the site as text: the
 * site's own words, as a website's are. A browser draws the pages itself, in its player's language. Pure.
 */
public final class SoukPages {

    private static final String SITE = "OpenSouk";

    private SoukPages() {
    }

    /** The title of the page {@code path} on {@code site}. */
    public static String title(final SoukPath path, final SoukSite site) {
        final String page = switch (path.page()) {
            case HOME -> path.query().isEmpty() ? "" : path.query();
            case ITEMS -> "Items";
            case FILES -> "Files";
            case OTHER -> "Anything else";
            case LISTING -> {
                final SoukSite.Listing listing = site.listing(path.number());
                yield listing == null ? "Not found" : listing.title();
            }
            case CHECKOUT -> "Check out";
            case SELL -> "Sell";
            case ORDERS -> "My orders";
            case JOIN -> "Join";
            case SIGN_IN -> "Sign in";
            case ADMIN -> "Site admin";
            case MESSAGES -> "Messages";
            case PROFILE -> "Profile";
            case WALLETS -> "Wallets";
            case SELLING -> "Selling";
            case SECURITY -> "Security";
            case MISSING -> "Not found";
        };
        return page.isEmpty() ? SITE : page + " - " + SITE;
    }
}
