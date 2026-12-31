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

/** What Visual Paradox says of a drawing of a server room. */
@TextHolder
final class ParadoxHallTexts {

    static final TextKey HEAT = TextKey.of("jsc.paradox.hall.heat", "Heat");
    static final TextKey ROWS = TextKey.of("jsc.paradox.hall.rows", "Rows");
    static final TextKey WATTS_OF = TextKey.of("jsc.paradox.hall.watts_of", "%s of %s W");
    static final TextKey ROWS_OF = TextKey.of("jsc.paradox.hall.rows_of", "%s of %s");
    static final TextKey WATTS = TextKey.of("jsc.paradox.hall.watts", "%s W");
    static final TextKey AT_FULL = TextKey.of("jsc.paradox.hall.at_full", "runs at full");
    static final TextKey RUNS_AT = TextKey.of("jsc.paradox.hall.runs_at", "runs at %s");
    static final TextKey RACK_DRAWN = TextKey.of("jsc.paradox.hall.rack_drawn", "%s, drawn");
    static final TextKey TOO_HOT = TextKey.of("jsc.paradox.hall.too_hot", "%s gets too hot");
    static final TextKey TOO_HOT_SAYS = TextKey.of("jsc.paradox.hall.too_hot.says",
            "What is in it makes %s W, and it takes away %s.");
    static final TextKey ADD_COOLING = TextKey.of("jsc.paradox.hall.add_cooling", "Add a Cooling Unit");
    static final TextKey NO_ROOM = TextKey.of("jsc.paradox.hall.no_room", "There is no row free in it");
    static final TextKey THE_HALL = TextKey.of("jsc.paradox.hall.the_hall", "The hall");
    static final TextKey ENERGY = TextKey.of("jsc.paradox.hall.energy", "Energy");
    static final TextKey UPS_LASTS = TextKey.of("jsc.paradox.hall.ups_lasts", "UPS lasts");
    static final TextKey MINUTES = TextKey.of("jsc.paradox.hall.minutes", "%s min");
    static final TextKey NO_UPS = TextKey.of("jsc.paradox.hall.no_ups", "no UPS");
    static final TextKey FOR_PROJECTOR = TextKey.of("jsc.paradox.hall.for_projector", "For the projector");
    static final TextKey UNCOOLED = TextKey.of("jsc.paradox.hall.uncooled", "Trying: what cools the racks has stopped");
    static final TextKey KEEPS_COOL = TextKey.of("jsc.paradox.hall.keeps_cool", "Every rack keeps cool");
    static final CountText RACKS_STAND = new CountText(TextKey.of("jsc.paradox.hall.racks_stand.one", "%s rack stands"),
            TextKey.of("jsc.paradox.hall.racks_stand.many", "%s racks stand"));
    static final CountText ARE_DRAWN = new CountText(TextKey.of("jsc.paradox.hall.are_drawn.one", "%s, %s is drawn"),
            TextKey.of("jsc.paradox.hall.are_drawn.many", "%s, %s are drawn"));
    static final TextKey MOUNT = TextKey.of("jsc.paradox.hall.mount", "Mount something");
    static final TextKey UNMOUNT = TextKey.of("jsc.paradox.hall.unmount", "Take %s out");
    static final TextKey DRAWS = TextKey.of("jsc.paradox.hall.draws", "Draws, in watts");
    static final TextKey PICK_RACK = TextKey.of("jsc.paradox.hall.pick_rack", "Pick the rack it goes in first");
    static final TextKey NO_RACKS = TextKey.of("jsc.paradox.hall.no_racks", "The network has no racks");

    private ParadoxHallTexts() {
    }
}
