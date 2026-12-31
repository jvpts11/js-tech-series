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

/** What Visual Paradox says of a plan of production. */
@TextHolder
final class ParadoxPlanTexts {

    static final TextKey STEP = TextKey.of("jsc.paradox.plan.step", "Step");
    static final TextKey FREE_STEP = TextKey.of("jsc.paradox.plan.free_step", "Free step");
    static final TextKey STORE = TextKey.of("jsc.paradox.plan.store", "Store");
    static final TextKey GOAL = TextKey.of("jsc.paradox.plan.goal", "Goal");
    static final TextKey WAYS = TextKey.of("jsc.paradox.plan.ways", "Ways");
    static final TextKey LIVE = TextKey.of("jsc.paradox.plan.live", "Live");
    static final TextKey PLAN_INSIDE = TextKey.of("jsc.paradox.plan.inside", "Another plan as a step...");

    // the canvas
    static final TextKey GOAL_IS = TextKey.of("jsc.paradox.plan.goal_is", "Goal: %s");
    static final TextKey OF_GOAL = TextKey.of("jsc.paradox.plan.of_goal", "%s of %s");
    static final TextKey KEPT = TextKey.of("jsc.paradox.plan.kept", "%s, kept");
    static final TextKey FROM_NETWORK = TextKey.of("jsc.paradox.plan.from_network", "%s, %s");
    static final TextKey NO_ENERGY = TextKey.of("jsc.paradox.plan.no_energy", "no energy");
    static final TextKey BENCH = TextKey.of("jsc.paradox.plan.bench", "bench");
    static final TextKey BY_HAND = TextKey.of("jsc.paradox.plan.by_hand", "by hand");
    static final TextKey ALL_BUSY = TextKey.of("jsc.paradox.plan.all_busy", "all busy");
    static final TextKey NONE_THERE = TextKey.of("jsc.paradox.plan.none_there", "none there");
    static final TextKey MACHINES_IN = TextKey.of("jsc.paradox.plan.machines_in", "%s machines");
    static final TextKey NOT_READ = TextKey.of("jsc.paradox.plan.not_read", "not found");

    // what it comes to
    static final TextKey THIS_PLAN = TextKey.of("jsc.paradox.plan.this_plan", "This plan");
    static final TextKey MAKES = TextKey.of("jsc.paradox.plan.makes", "Makes");
    static final TextKey A_MINUTE = TextKey.of("jsc.paradox.plan.a_minute", "a minute");
    static final TextKey TAKES = TextKey.of("jsc.paradox.plan.takes", "Takes");
    static final TextKey LEFT_OVER = TextKey.of("jsc.paradox.plan.left_over", "Left over");
    static final TextKey MACHINES = TextKey.of("jsc.paradox.plan.machines", "Machines");
    static final TextKey YOU_HAVE = TextKey.of("jsc.paradox.plan.you_have", "you have");
    static final TextKey ENERGY = TextKey.of("jsc.paradox.plan.energy", "Energy");
    static final TextKey SHORT_OF = TextKey.of("jsc.paradox.plan.short_of", "%s short: %s");
    static final TextKey WITHOUT_THEM = TextKey.of("jsc.paradox.plan.without_them", "Without them: %s");
    static final TextKey ADDS_UP = TextKey.of("jsc.paradox.plan.adds_up", "Everything adds up");
    static final TextKey NEVER = TextKey.of("jsc.paradox.plan.never", "It eats more than it makes");
    static final TextKey NO_GOAL = TextKey.of("jsc.paradox.plan.no_goal", "Say what you want: add a goal");
    static final TextKey HOLDS_BACK = TextKey.of("jsc.paradox.plan.holds_back", "%s holds the plan back");
    static final CountText SHORT = new CountText(
            TextKey.of("jsc.paradox.plan.machines_short.one", "%s machine short"),
            TextKey.of("jsc.paradox.plan.machines_short.many", "%s machines short"));
    static final TextKey RATES = TextKey.of("jsc.paradox.plan.rates", "Rates per minute");
    static final TextKey MORE = TextKey.of("jsc.paradox.plan.more", "and %s more");

    // a step
    static final TextKey FROM = TextKey.of("jsc.paradox.plan.from", "%s from %s");
    static final TextKey TIME_OF_ONE = TextKey.of("jsc.paradox.plan.time_of_one", "Time of one run");
    static final TextKey ITS_RECIPE = TextKey.of("jsc.paradox.plan.its_recipe", "Its recipe");
    static final TextKey MEASURED = TextKey.of("jsc.paradox.plan.measured", "Measured");
    static final TextKey MY_OWN = TextKey.of("jsc.paradox.plan.my_own", "My own");
    static final TextKey LAST_RUNS = TextKey.of("jsc.paradox.plan.last_runs", "last %s runs");
    static final TextKey NOT_YET = TextKey.of("jsc.paradox.plan.not_yet", "no run yet");
    static final TextKey SECONDS = TextKey.of("jsc.paradox.plan.seconds", "%s s");
    static final TextKey NEEDED = TextKey.of("jsc.paradox.plan.needed", "Needed");
    static final TextKey ON_NETWORK = TextKey.of("jsc.paradox.plan.on_network", "On the network");
    static final TextKey BUSY = TextKey.of("jsc.paradox.plan.busy", "Busy");
    static final TextKey ANOTHER_WAY = TextKey.of("jsc.paradox.plan.another_way", "Another way");
    static final TextKey FROM_A_STORE = TextKey.of("jsc.paradox.plan.from_a_store", "From a store");
    static final TextKey TIME_IT = TextKey.of("jsc.paradox.plan.time_it", "Time it now");
    static final TextKey TIMING = TextKey.of("jsc.paradox.plan.timing", "Timing, %s so far");
    static final TextKey CHANGE_STEP = TextKey.of("jsc.paradox.plan.change_step", "Change this step");
    static final TextKey TIMED_BY = TextKey.of("jsc.paradox.plan.timed_by",
            "One run was asked of the machines. It is timed as it comes back.");

    // a store
    static final TextKey IN_STORE = TextKey.of("jsc.paradox.plan.in_store", "In store now");
    static final TextKey LASTS = TextKey.of("jsc.paradox.plan.lasts", "Lasts");
    static final TextKey MAKE_IT = TextKey.of("jsc.paradox.plan.make_it", "Make it here");
    static final TextKey NOTHING_MAKES = TextKey.of("jsc.paradox.plan.nothing_makes",
            "No recipe the game tells of makes it. A free step can.");
    static final TextKey BRING_FROM = TextKey.of("jsc.paradox.plan.bring_from", "Bring some from");
    static final TextKey FROM_US = TextKey.of("jsc.paradox.plan.from_us", "our own network");
    static final TextKey HOW_MUCH = TextKey.of("jsc.paradox.plan.how_much", "a minute at the most");

    // a goal
    static final TextKey HOW_MANY = TextKey.of("jsc.paradox.plan.how_many", "How many");
    static final TextKey A_NUMBER = TextKey.of("jsc.paradox.plan.a_number", "A number");
    static final TextKey FROM_A_TABLE = TextKey.of("jsc.paradox.plan.from_a_table", "From a table");
    static final TextKey TABLE = TextKey.of("jsc.paradox.plan.table", "Table");
    static final TextKey COLUMN = TextKey.of("jsc.paradox.plan.column", "Column");
    static final TextKey WHERE = TextKey.of("jsc.paradox.plan.where", "Where");
    static final TextKey READY_IN = TextKey.of("jsc.paradox.plan.ready_in", "Ready in");
    static final TextKey MINUTES = TextKey.of("jsc.paradox.plan.minutes", "minutes");
    static final TextKey NOW_OPEN = TextKey.of("jsc.paradox.plan.now_open", "Now %s of them,");
    static final TextKey SO_MANY = TextKey.of("jsc.paradox.plan.so_many", "so %s a minute.");
    static final TextKey READ_EACH = TextKey.of("jsc.paradox.plan.read_each", "Read each minute");
    static final TextKey NO_TABLES = TextKey.of("jsc.paradox.plan.no_tables",
            "The network has no table of anybody's to read from");
    static final TextKey OPEN_PLAN = TextKey.of("jsc.paradox.plan.open_plan", "Open %s");
    static final TextKey WANTED = TextKey.of("jsc.paradox.plan.wanted", "wanted a minute");

    // live
    static final TextKey TEN_MINUTES = TextKey.of("jsc.paradox.plan.ten_minutes", "10 min");
    static final TextKey HELD_BACK = TextKey.of("jsc.paradox.plan.held_back", "Held back by");
    static final TextKey WORK_OF = TextKey.of("jsc.paradox.plan.work_of", "%s work, %s needed");
    static final TextKey BUILD_OR_FETCH = TextKey.of("jsc.paradox.plan.build_or_fetch",
            "Build %s more, or fetch %s %s");
    static final TextKey CAME_IN = TextKey.of("jsc.paradox.plan.came_in", "%s came in");
    static final TextKey LOADED_IN = TextKey.of("jsc.paradox.plan.loaded_in", "Its recipe is in it.");
    static final TextKey OF_NOW = TextKey.of("jsc.paradox.plan.of_now", "%s of %s now");
    static final TextKey NOT_SENT = TextKey.of("jsc.paradox.plan.not_sent", "Send the plan to see it work");

    // ways
    static final CountText WAYS_TITLE = new CountText(TextKey.of("jsc.paradox.ways.title.one", "%s way to make it"),
            TextKey.of("jsc.paradox.ways.title", "%s ways to make it"));
    static final TextKey WAYS_FOUND = TextKey.of("jsc.paradox.ways.found", "%s ways found");
    static final TextKey MATTERS = TextKey.of("jsc.paradox.ways.matters", "What matters most");
    static final TextKey SPEED = TextKey.of("jsc.paradox.ways.speed", "Speed");
    static final TextKey BUILDING = TextKey.of("jsc.paradox.ways.building", "Building");
    static final TextKey EVERYTHING = TextKey.of("jsc.paradox.ways.everything", "Everything here");
    static final TextKey BUILD_THEM = TextKey.of("jsc.paradox.ways.build_them", "build %s: %s");
    static final TextKey ALL_THERE = TextKey.of("jsc.paradox.ways.all_there", "every machine is there");
    static final TextKey FROM_THERE = TextKey.of("jsc.paradox.ways.from_there", "%s from %s");
    static final TextKey IT_HOLDS = TextKey.of("jsc.paradox.ways.it_holds", "it holds %s and gives it");
    static final TextKey OTHER_RECIPE = TextKey.of("jsc.paradox.ways.other_recipe", "with another recipe");
    static final TextKey ONLY_HAVE = TextKey.of("jsc.paradox.ways.only_have", "Only what I have");
    static final TextKey ONLY_HAVE_SAYS = TextKey.of("jsc.paradox.ways.only_have.says",
            "nothing to build, nothing to ask");
    static final TextKey TO_BUILD = TextKey.of("jsc.paradox.ways.to_build", "To build");
    static final TextKey OUTSIDE = TextKey.of("jsc.paradox.ways.outside", "From outside");
    static final TextKey CHOSEN = TextKey.of("jsc.paradox.ways.chosen", "Chosen");
    static final TextKey USE_THIS = TextKey.of("jsc.paradox.ways.use_this", "Use this one");

    private ParadoxPlanTexts() {
    }
}
