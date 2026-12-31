/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What Visual Paradox says of a drawing of a network. */
@TextHolder
final class ParadoxNetworkTexts {

    // the tools
    static final TextKey COMPUTER = TextKey.of("jsc.paradox.net.computer", "Computer");
    static final TextKey RACK = TextKey.of("jsc.paradox.net.rack", "Rack");
    static final TextKey CABLE = TextKey.of("jsc.paradox.net.cable", "Cable");
    static final TextKey READ_NETWORK = TextKey.of("jsc.paradox.net.read_network", "Read network");
    static final TextKey WHAT_IF = TextKey.of("jsc.paradox.net.what_if", "What if");

    // the boxes
    static final TextKey CRAFTING = TextKey.of("jsc.paradox.net.crafting", "Crafting");
    static final TextKey DESKS = TextKey.of("jsc.paradox.net.desks", "Desks");
    static final TextKey OUTSIDE = TextKey.of("jsc.paradox.net.outside", "Outside");
    static final TextKey ON_THE_AIR = TextKey.of("jsc.paradox.net.on_the_air", "On the air");
    static final TextKey SERVERS = TextKey.of("jsc.paradox.net.servers", "Servers");
    static final TextKey NEW_RACK = TextKey.of("jsc.paradox.net.new_rack", "Rack %s");

    // the lines
    static final TextKey USED = TextKey.of("jsc.paradox.net.used", "%s, %s used");
    static final TextKey USED_SHORT = TextKey.of("jsc.paradox.net.used_short", "%s, %s");
    static final TextKey NEW_CABLE = TextKey.of("jsc.paradox.net.new_cable", "new %s");
    static final TextKey CUT = TextKey.of("jsc.paradox.net.cut", "Cut");
    static final TextKey DRAWN = TextKey.of("jsc.paradox.net.drawn", "Drawn, not built");
    static final TextKey TAKE_OUT = TextKey.of("jsc.paradox.net.take_out", "Take out the %s to %s");

    // what falls
    static final TextKey IF_CUT = TextKey.of("jsc.paradox.net.if_cut", "If it is cut");
    static final TextKey OFF_THE_NETWORK = TextKey.of("jsc.paradox.net.off_the_network", "Off the network");
    static final TextKey WHAT_STOPS = TextKey.of("jsc.paradox.net.what_stops", "What stops");
    static final TextKey NOTHING_STOPS = TextKey.of("jsc.paradox.net.nothing_stops", "nothing");
    static final TextKey NOBODY_OFF = TextKey.of("jsc.paradox.net.nobody_off", "nobody: there is another way");
    static final TextKey NO_ANSWERS = TextKey.of("jsc.paradox.net.no_answers", "no answers");
    static final TextKey OUT_OF_REACH = TextKey.of("jsc.paradox.net.out_of_reach", "Out of reach");
    static final TextKey CRAFTS = TextKey.of("jsc.paradox.net.crafts", "Crafts");
    static final CountText ITEMS = new CountText(TextKey.of("jsc.paradox.net.items.one", "%s item"),
            TextKey.of("jsc.paradox.net.items.many", "%s items"));
    static final TextKey WAITING = TextKey.of("jsc.paradox.net.waiting", "%s waiting");
    static final TextKey AND_MORE = TextKey.of("jsc.paradox.net.and_more", "and %s more");
    static final TextKey WOULD_HELP = TextKey.of("jsc.paradox.net.would_help", "What would help");
    static final CountText HELPS = new CountText(
            TextKey.of("jsc.paradox.net.helps.one", "%s block of %s from %s. With it, nothing stops."),
            TextKey.of("jsc.paradox.net.helps.many", "%s blocks of %s from %s. With them, nothing stops."));
    static final TextKey NO_HELP = TextKey.of("jsc.paradox.net.no_help",
            "Nobody knows where these machines stand.");
    static final TextKey HELPED = TextKey.of("jsc.paradox.net.helped", "With what is drawn, nothing stops.");
    static final TextKey ADD_IT = TextKey.of("jsc.paradox.net.add_it", "Add it");
    static final TextKey TRY_ANOTHER = TextKey.of("jsc.paradox.net.try_another", "Try another");
    static final TextKey TRYING = TextKey.of("jsc.paradox.net.trying", "Trying: one cable cut");
    static final TextKey NO_CABLE = TextKey.of("jsc.paradox.net.no_cable", "There is no cable to cut");

    // the network whole
    static final TextKey THIS_NETWORK = TextKey.of("jsc.paradox.net.this_network", "This network");
    static final TextKey WHAT_IT_HAS = TextKey.of("jsc.paradox.net.what_it_has", "What it has");
    static final TextKey MACHINES = TextKey.of("jsc.paradox.net.machines", "Machines");
    static final TextKey CABLES = TextKey.of("jsc.paradox.net.cables", "Cable");
    static final TextKey KEPT = TextKey.of("jsc.paradox.net.kept", "Kept");
    static final CountText BLOCKS = new CountText(TextKey.of("jsc.paradox.net.blocks.one", "%s block"),
            TextKey.of("jsc.paradox.net.blocks.many", "%s blocks"));
    static final TextKey TO_MAKE = TextKey.of("jsc.paradox.net.to_make", "To make");
    static final TextKey BUILD_IT = TextKey.of("jsc.paradox.net.build_it", "Build it");
    static final TextKey ALL_BUILT = TextKey.of("jsc.paradox.net.all_built", "nothing: all of it stands");
    static final TextKey SERVES = TextKey.of("jsc.paradox.net.serves", "It runs");
    static final TextKey GOES_THROUGH = TextKey.of("jsc.paradox.net.goes_through", "Goes through");
    static final TextKey PER_TICK = TextKey.of("jsc.paradox.net.per_tick", "%s it/t");

    // how it stands
    static final TextKey BY_HAND = TextKey.of("jsc.paradox.net.by_hand", "Drawn by hand");
    static final TextKey READ_NOW = TextKey.of("jsc.paradox.net.read_now", "Read from the network just now");
    static final CountText READ_AGO = new CountText(
            TextKey.of("jsc.paradox.net.read_ago.one", "Read from the network a minute ago"),
            TextKey.of("jsc.paradox.net.read_ago.many", "Read from the network %s minutes ago"));
    static final CountText STANDS = new CountText(TextKey.of("jsc.paradox.net.stands.one", "%s machine"),
            TextKey.of("jsc.paradox.net.stands.many", "%s machines"));

    private ParadoxNetworkTexts() {
    }
}
