/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.bus;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of a Logistics Uplink's window that a bus's window does not already have. */
@TextHolder
final class UplinkTexts {

    static final TextKey TITLE = TextKey.of("jsc.uplink.screen.title", "LOGISTICS UPLINK");
    static final TextKey TAB_STOCK = TextKey.of("jsc.uplink.screen.tab_stock", "CREATE STOCK");
    static final TextKey NO_NETWORK = TextKey.of("jsc.uplink.screen.no_network", "No network");
    static final TextKey DATA_CABLE = TextKey.of("jsc.uplink.screen.data_cable", "data cable");
    static final TextKey UPLINK = TextKey.of("jsc.uplink.screen.uplink", "Uplink");
    static final TextKey THIS_BLOCK = TextKey.of("jsc.uplink.screen.this_block", "this block");
    static final TextKey PACKAGER = TextKey.of("jsc.uplink.screen.packager", "Packager");
    static final TextKey ADDRESS_OF = TextKey.of("jsc.uplink.screen.address_of", "address %s");
    static final TextKey NO_PACKAGER = TextKey.of("jsc.uplink.screen.no_packager", "none at its face");
    static final TextKey FACTORY_FLOOR = TextKey.of("jsc.uplink.screen.factory_floor", "Factory floor");
    static final TextKey BY_STOCK_LINK = TextKey.of("jsc.uplink.screen.by_stock_link", "by its Stock Link");
    static final TextKey SHOWS_CREATE = TextKey.of("jsc.uplink.screen.shows_create", "SHOWS CREATE");
    static final TextKey EVERYTHING = TextKey.of("jsc.uplink.screen.everything", "EVERYTHING");
    static final TextKey KEEP_NOTE = TextKey.of("jsc.uplink.screen.keep_note", "of each, never sent away");
    static final TextKey ORDERS = TextKey.of("jsc.uplink.screen.orders", "ORDERS");
    static final TextKey TAKE_THEM = TextKey.of("jsc.uplink.screen.take_them", "TAKE THEM");
    static final TextKey REFUSE = TextKey.of("jsc.uplink.screen.refuse", "REFUSE");
    static final TextKey FOR_CRAFTS = TextKey.of("jsc.uplink.screen.for_crafts", "FOR CRAFTS");
    static final TextKey ORDER_FROM_CREATE = TextKey.of("jsc.uplink.screen.order_from_create", "ORDER FROM CREATE");
    static final TextKey NEVER = TextKey.of("jsc.uplink.screen.never", "NEVER");
    static final TextKey CONFIGURE_HINT = TextKey.of("jsc.uplink.screen.configure_hint",
            "Stand a Create Packager against the item face and put a Stock Link on it, as on a chest: what this shows "
                    + "becomes stock of that logistics network.");
    static final TextKey FLOOR = TextKey.of("jsc.uplink.screen.floor", "FACTORY FLOOR");
    static final TextKey FLOOR_NOTE = TextKey.of("jsc.uplink.screen.floor_note",
            "what Create's logistics network holds, not counting ours");
    static final TextKey ORDER = TextKey.of("jsc.uplink.screen.order", "ORDER");
    static final TextKey ORDER_NOTE = TextKey.of("jsc.uplink.screen.order_note",
            "Pick an item above. It comes to this Packager's address, and is unpacked into the network.");
    static final TextKey PACKED = TextKey.of("jsc.uplink.screen.packed", "packed for %s");
    static final TextKey UNPACKED = TextKey.of("jsc.uplink.screen.unpacked", "unpacked, from %s");
    static final TextKey ORDERED = TextKey.of("jsc.uplink.screen.ordered", "ordered from Create");
    static final TextKey ARRIVED = TextKey.of("jsc.uplink.screen.arrived", "arrived from Create");
    static final TextKey KEPT_BACK = TextKey.of("jsc.uplink.screen.kept_back", "kept back");
    static final TextKey REFUSED = TextKey.of("jsc.uplink.screen.refused", "could not be ordered");
    static final TextKey STATUS_FAILED = TextKey.of("jsc.uplink.screen.status_failed", "FAILED");
    static final TextKey ACTIVITY_NOTE = TextKey.of("jsc.uplink.screen.activity_note",
            "Each package is an Operation: the terminal and the Network Manager list the same log.");
    static final TextKey ADDRESS = TextKey.of("jsc.uplink.screen.address", "ADDRESS");
    static final TextKey IQL = TextKey.of("jsc.uplink.screen.iql", "IQL");
    static final TextKey SIGMA = TextKey.of("jsc.uplink.screen.sigma", "SIGMA");
    static final TextKey SOFTWARE_NOTE = TextKey.of("jsc.uplink.screen.software_note",
            "Everything here can also be set in CONFIGURE.");

    private UplinkTexts() {
    }
}
