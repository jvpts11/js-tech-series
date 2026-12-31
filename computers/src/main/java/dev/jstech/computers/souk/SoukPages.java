/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.internet.web.PlainSite;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * OpenSouk's pages in the HTML its server answers with, for a phone's browser and for whatever reads the site as text.
 * A computer's browser draws the pages itself. Pure.
 */
@TextHolder
public final class SoukPages {

    private static final String SITE = "OpenSouk";
    private static final String GREEN = "#0f7b6c";
    private static final Pattern ITEM_ID = Pattern.compile("\\b[a-z0-9_.-]+:([a-z0-9_./-]+)");
    private static final TextKey SEARCH = TextKey.of("jsc.site.souk.search", "Search");
    private static final TextKey ITEMS = TextKey.of("jsc.site.souk.items", "Items");
    private static final TextKey FILES = TextKey.of("jsc.site.souk.files", "Files");
    private static final TextKey OTHER = TextKey.of("jsc.site.souk.other", "Anything else");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.site.souk.not_found", "Not found");
    private static final TextKey CHECK_OUT = TextKey.of("jsc.site.souk.check_out", "Check out");
    private static final TextKey SELL = TextKey.of("jsc.site.souk.sell", "Sell");
    private static final TextKey ORDERS = TextKey.of("jsc.site.souk.orders", "My orders");
    private static final TextKey JOIN = TextKey.of("jsc.site.souk.join", "Join");
    private static final TextKey SIGN_IN = TextKey.of("jsc.site.souk.sign_in", "Sign in");
    private static final TextKey ADMIN = TextKey.of("jsc.site.souk.admin", "Site admin");
    private static final TextKey MESSAGES = TextKey.of("jsc.site.souk.messages", "Messages");
    private static final TextKey PROFILE = TextKey.of("jsc.site.souk.profile", "Profile");
    private static final TextKey WALLETS = TextKey.of("jsc.site.souk.wallets", "Wallets");
    private static final TextKey SELLING = TextKey.of("jsc.site.souk.selling", "Selling");
    private static final TextKey SECURITY = TextKey.of("jsc.site.souk.security", "Security");
    private static final TextKey ON_A_COMPUTER = TextKey.of("jsc.site.souk.on_a_computer",
            "To buy, to sell and to see your orders, open OpenSouk in a computer's browser.");
    private static final TextKey NO_PAGE = TextKey.of("jsc.site.souk.no_page", "There is no such page here.");
    private static final CountText SELLERS = new CountText(TextKey.of("jsc.site.souk.sellers.one", "%s seller"),
            TextKey.of("jsc.site.souk.sellers", "%s sellers"));
    private static final CountText LISTINGS = new CountText(TextKey.of("jsc.site.souk.listings.one", "%s listing"),
            TextKey.of("jsc.site.souk.listings", "%s listings"));
    private static final TextKey NOTHING_YET =
            TextKey.of("jsc.site.souk.nothing_yet", "Nothing is for sale here yet.");
    /* What was searched for. */
    private static final TextKey NOTHING_FOR = TextKey.of("jsc.site.souk.nothing_for", "Nothing for \"%s\".");
    /* The file's name. */
    private static final TextKey A_FILE = TextKey.of("jsc.site.souk.a_file", "A file: %s");
    private static final TextKey CLOSED = TextKey.of("jsc.site.souk.closed", "Not for sale any more.");
    private static final TextKey ARRIVING = TextKey.of("jsc.site.souk.arriving", "On its way to the site.");
    private static final TextKey ON_SALE = TextKey.of("jsc.site.souk.on_sale", "On sale.");
    /* How many copies are left, and how many there were. */
    private static final TextKey COPIES_LEFT =
            TextKey.of("jsc.site.souk.copies_left", "On sale, %s of %s copies left.");
    private static final TextKey SOLD_BY = TextKey.of("jsc.site.souk.sold_by", "Sold by %s");
    private static final TextKey STARS = TextKey.of("jsc.site.souk.stars", "%s of 5 stars");

    private SoukPages() {
    }

    /** The page {@code path} of {@code site}: a listing whole, or what there is to buy, to look through and search. */
    public static String html(final SoukPath path, final SoukSite site) {
        final PlainSite page = new PlainSite(title(path, site), SITE, GREEN)
                .search(path.browses() ? path.query() : "", SEARCH.text())
                .links(new PlainSite.Link("/items", ITEMS.text()), new PlainSite.Link("/files", FILES.text()),
                        new PlainSite.Link("/other", OTHER.text()));
        final SoukSite.Listing listing = path.page() == SoukPath.Page.LISTING
                || path.page() == SoukPath.Page.CHECKOUT ? site.listing(path.number()) : null;
        if (listing != null) {
            return listing(page, listing, site.account(listing.seller())).html();
        }
        if (!path.browses()) {
            return page.quiet((path.page() == SoukPath.Page.MISSING || path.number() > 0 ? NO_PAGE : ON_A_COMPUTER)
                    .text()).html();
        }
        final List<SoukSite.Listing> found = site.browse(path.page().kind(), path.query());
        page.quiet(SELLERS.of(site.accounts().size()), LISTINGS.of(site.openListings()));
        if (found.isEmpty()) {
            page.words(path.query().isEmpty() ? NOTHING_YET.text() : NOTHING_FOR.with(path.query()));
        }
        for (final SoukSite.Listing one : found) {
            page.card(SoukPath.listing(one.id()).target(), one.title(), Trc.money(one.price()) + " TRC", one.seller());
        }
        return page.html();
    }

    /** What the page {@code path} on {@code site} is called, before the site's name; empty for its first page. */
    public static Text title(final SoukPath path, final SoukSite site) {
        return switch (path.page()) {
            case HOME -> Text.literal(path.query());
            case ITEMS -> ITEMS.text();
            case FILES -> FILES.text();
            case OTHER -> OTHER.text();
            case LISTING -> {
                final SoukSite.Listing listing = site.listing(path.number());
                yield listing == null ? NOT_FOUND.text() : Text.literal(listing.title());
            }
            case CHECKOUT -> CHECK_OUT.text();
            case SELL -> SELL.text();
            case ORDERS -> ORDERS.text();
            case JOIN -> JOIN.text();
            case SIGN_IN -> SIGN_IN.text();
            case ADMIN -> ADMIN.text();
            case MESSAGES -> MESSAGES.text();
            case PROFILE -> PROFILE.text();
            case WALLETS -> WALLETS.text();
            case SELLING -> SELLING.text();
            case SECURITY -> SECURITY.text();
            case MISSING -> NOT_FOUND.text();
        };
    }

    /* A listing's page: what it costs, what is sold, what is left of it, who sells it and what they say of it. */
    private static PlainSite listing(final PlainSite page, final SoukSite.Listing listing,
                                     @Nullable final SoukSite.Account seller) {
        page.heading(listing.title()).mark(Trc.money(listing.price()) + " TRC");
        page.words(switch (listing.kind()) {
            case ITEM -> Text.literal(listing.count() + " x " + named(listing.item()));
            case FILE -> A_FILE.with(listing.fileName());
            case OTHER -> Text.EMPTY;
        }).words(listing.text());
        page.quiet(standing(listing));
        final int rating = seller == null ? 0 : seller.ratingTenths();
        if (rating > 0) {
            page.quiet(SOLD_BY.with(listing.seller()), STARS.with(rating / 10 + "." + rating % 10));
        } else {
            page.quiet(SOLD_BY.with(listing.seller()));
        }
        return page.quiet(ON_A_COMPUTER.text());
    }

    private static Text standing(final SoukSite.Listing listing) {
        if (listing.closed()) {
            return CLOSED.text();
        }
        if (listing.arriving()) {
            return ARRIVING.text();
        }
        return listing.copies() > 0 ? COPIES_LEFT.with(listing.copies() - listing.sold(), listing.copies())
                : ON_SALE.text();
    }

    /* An item by the words of the id in its saved form: "iron ingot" for minecraft:iron_ingot. */
    private static String named(final String item) {
        final Matcher id = ITEM_ID.matcher(item);
        return id.find() ? id.group(1).replace('_', ' ') : item;
    }
}
