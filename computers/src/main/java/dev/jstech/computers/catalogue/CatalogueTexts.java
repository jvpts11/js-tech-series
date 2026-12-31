/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the software catalogue and its deliveries say to a player. */
@TextHolder
public final class CatalogueTexts {

    /** The house that sends the catalogue. */
    public static final TextKey HOUSE = TextKey.of("jsc.catalogue.house", "Crate & Byte");
    public static final TextKey TITLE = TextKey.of("jsc.catalogue.title", "Software Catalogue");

    static final TextKey OPEN_IT = TextKey.of("jsc.catalogue.open_it", "Use it to read it and send an order");
    static final TextKey PARCEL_HOLDS = TextKey.of("jsc.catalogue.parcel_holds", "Use it to open it");
    static final TextKey PARCEL_EMPTY = TextKey.of("jsc.catalogue.parcel_empty", "There is nothing in it");
    static final TextKey PARCEL_MORE = TextKey.of("jsc.catalogue.parcel_more", "and %s more");

    static final TextKey SENT_NOW = TextKey.of("jsc.catalogue.sent_now", "Order sent. It is coming down now.");
    static final CountText SENT = new CountText(
            TextKey.of("jsc.catalogue.sent.one", "Order sent. It lands in about %s minute."),
            TextKey.of("jsc.catalogue.sent.many", "Order sent. It lands in about %s minutes."));
    static final TextKey NOT_ENOUGH = TextKey.of("jsc.catalogue.not_enough",
            "You do not carry enough to pay for that.");
    static final TextKey NO_ORDERS = TextKey.of("jsc.catalogue.no_orders",
            "The catalogue takes no orders in this world.");
    static final TextKey COMING = TextKey.of("jsc.catalogue.coming", "Your order from Crate & Byte is coming down.");
    static final TextKey COMING_AT = TextKey.of("jsc.catalogue.coming_at",
            "Your order from Crate & Byte is coming down at %s %s %s.");
    static final TextKey LANDED = TextKey.of("jsc.catalogue.landed", "A parcel from Crate & Byte has arrived.");
    static final TextKey WAITS = TextKey.of("jsc.catalogue.waits",
            "Your order from Crate & Byte waits for you to be under an open sky.");
    static final TextKey FOR_ANOTHER = TextKey.of("jsc.catalogue.for_another", "This parcel is for %s.");
    static final TextKey SOMEBODY = TextKey.of("jsc.catalogue.somebody", "somebody else");

    private CatalogueTexts() {
    }
}
