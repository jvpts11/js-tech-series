/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * Which page of OpenSouk an address shows (computers/docs/design/teracoin.md, "OpenSouk"): the listings at {@code /},
 * one kind of them at {@code /items}, {@code /files} or {@code /other}, a search at {@code /?q=}, a listing at
 * {@code /listing/208}, its check-out at {@code /checkout/208}, and {@code /sell}, {@code /orders}, {@code /join},
 * {@code /signin}, {@code /admin}, {@code /messages} and the account's pages under {@code /account}. Pure.
 *
 * @param page   the page
 * @param number the listing a listing's or a check-out's page is of, else 0
 * @param query  the search typed, or the account a message is written to
 */
public record SoukPath(Page page, int number, String query) {

    private static final String LISTING_PATH = "/listing/";
    private static final String CHECKOUT_PATH = "/checkout/";

    public SoukPath {
        query = query == null ? "" : query;
    }

    /** The page {@code target} (a URL's path and query) shows. */
    public static SoukPath of(final String target) {
        final int mark = target.indexOf('?');
        final String path = (mark < 0 ? target : target.substring(0, mark)).toLowerCase(Locale.ROOT);
        final String query = mark < 0 ? "" : value(target.substring(mark + 1));
        final String bare = path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1) : path;
        if (bare.startsWith(LISTING_PATH) || bare.startsWith(CHECKOUT_PATH)) {
            final boolean listing = bare.startsWith(LISTING_PATH);
            final int number = number(bare.substring((listing ? LISTING_PATH : CHECKOUT_PATH).length()));
            return number <= 0 ? new SoukPath(Page.HOME, 0, "")
                    : new SoukPath(listing ? Page.LISTING : Page.CHECKOUT, number, "");
        }
        for (final Page page : Page.values()) {
            if (page.path.equals(bare)) {
                return new SoukPath(page, 0, query);
            }
        }
        return new SoukPath(bare.isEmpty() || "/".equals(bare) ? Page.HOME : Page.MISSING, 0, query);
    }

    /** The path and query of this page, as an address ends. */
    public String target() {
        final String path = switch (page) {
            case LISTING -> LISTING_PATH + number;
            case CHECKOUT -> CHECKOUT_PATH + number;
            default -> page.path;
        };
        return query.isEmpty() ? path : path + "?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }

    /** The home page, every listing. */
    public static SoukPath home() {
        return new SoukPath(Page.HOME, 0, "");
    }

    /** The page {@code page}. */
    public static SoukPath of(final Page page) {
        return new SoukPath(page, 0, "");
    }

    /** The page of the listing {@code number}. */
    public static SoukPath listing(final int number) {
        return new SoukPath(Page.LISTING, number, "");
    }

    /** The check-out of the listing {@code number}. */
    public static SoukPath checkout(final int number) {
        return new SoukPath(Page.CHECKOUT, number, "");
    }

    /** The search for {@code text}. */
    public static SoukPath search(final String text) {
        return new SoukPath(Page.HOME, 0, text.trim());
    }

    /** Whether the page lists listings: the home page, a kind of them, or a search. */
    public boolean browses() {
        return page == Page.HOME || page == Page.ITEMS || page == Page.FILES || page == Page.OTHER;
    }

    /** Whether the page is one of the account's own. */
    public boolean account() {
        return page.path.startsWith("/account");
    }

    private static int number(final String text) {
        try {
            return Integer.parseInt(text);
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /* The value of the query's q, or of to for a message, decoded. */
    private static String value(final String query) {
        for (final String pair : query.split("&")) {
            final int eq = pair.indexOf('=');
            if (eq > 0 && ("q".equals(pair.substring(0, eq)) || "to".equals(pair.substring(0, eq)))) {
                return URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8);
            }
        }
        return "";
    }

    /** OpenSouk's pages, each at its path. */
    public enum Page {
        HOME("/"),
        ITEMS("/items"),
        FILES("/files"),
        OTHER("/other"),
        LISTING("/listing/"),
        CHECKOUT("/checkout/"),
        SELL("/sell"),
        ORDERS("/orders"),
        JOIN("/join"),
        SIGN_IN("/signin"),
        ADMIN("/admin"),
        MESSAGES("/messages"),
        PROFILE("/account"),
        WALLETS("/account/wallets"),
        SELLING("/account/selling"),
        SECURITY("/account/security"),
        /** An address the site has no page at. */
        MISSING("/missing");

        private final String path;

        Page(final String path) {
            this.path = path;
        }

        /** The kind of listing the page lists, or null for every kind. */
        @Nullable
        public SoukSite.Kind kind() {
            return switch (this) {
                case ITEMS -> SoukSite.Kind.ITEM;
                case FILES -> SoukSite.Kind.FILE;
                case OTHER -> SoukSite.Kind.OTHER;
                default -> null;
            };
        }
    }
}
