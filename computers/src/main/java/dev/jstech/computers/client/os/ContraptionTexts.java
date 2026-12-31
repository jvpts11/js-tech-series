/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Contraption Manager's window says. */
@TextHolder
final class ContraptionTexts {

    static final TextKey TITLE = TextKey.of("jsc.contraption_manager.title", "Contraption Manager");
    static final TextKey FIND = TextKey.of("jsc.contraption_manager.find", "Find one");
    static final TextKey IN_REACH = TextKey.of("jsc.contraption_manager.in_reach", "IN REACH");
    static final TextKey OUT_OF_REACH = TextKey.of("jsc.contraption_manager.out_of_reach", "OUT OF REACH");
    static final TextKey NEEDS = TextKey.of("jsc.contraption_manager.needs",
            "It needs a Wi-Fi card aboard, or an interface it stops at.");
    static final TextKey NONE = TextKey.of("jsc.contraption_manager.none",
            "Nothing that moves is in reach. Put a computer of this network aboard one, or an interface one works.");
    static final TextKey ABOARD = TextKey.of("jsc.contraption_manager.aboard", "Aboard");
    static final TextKey CONTROLS = TextKey.of("jsc.contraption_manager.controls", "Controls");
    static final TextKey RULES = TextKey.of("jsc.contraption_manager.rules", "Rules");
    static final TextKey STOP_ALL = TextKey.of("jsc.contraption_manager.stop_all", "Stop all");
    static final TextKey RENAME = TextKey.of("jsc.contraption_manager.rename", "Rename");
    static final TextKey FORGET = TextKey.of("jsc.contraption_manager.forget", "Forget it");
    static final TextKey GONE = TextKey.of("jsc.contraption_manager.gone",
            "%s is out of reach. Its panel and its rules are kept for when it comes back.");

    // aboard
    static final TextKey TURN_IT = TextKey.of("jsc.contraption_manager.turn_it", "Turn it by hand");
    static final TextKey READING_IT = TextKey.of("jsc.contraption_manager.reading_it", "Reading its blocks...");
    static final TextKey HEIGHT = TextKey.of("jsc.contraption_manager.height", "Height");
    static final TextKey BLOCKS = TextKey.of("jsc.contraption_manager.blocks", "blocks");
    static final TextKey SPEED = TextKey.of("jsc.contraption_manager.speed", "Speed");
    static final TextKey BLOCKS_A_SECOND = TextKey.of("jsc.contraption_manager.blocks_a_second", "blocks/s");
    static final TextKey TURNS_A_MINUTE = TextKey.of("jsc.contraption_manager.turns_a_minute", "RPM");
    static final TextKey HEADING = TextKey.of("jsc.contraption_manager.heading", "Heading");
    static final TextKey DEGREES = TextKey.of("jsc.contraption_manager.degrees", "%s degrees");
    static final TextKey CARRIES = TextKey.of("jsc.contraption_manager.carries", "Carries");
    static final TextKey OF_ITEMS = TextKey.of("jsc.contraption_manager.of_items", "of %s items");
    static final TextKey NO_ROOM = TextKey.of("jsc.contraption_manager.no_room", "no containers");
    static final TextKey KINETIC = TextKey.of("jsc.contraption_manager.kinetic", "Kinetic network");
    static final TextKey OF_SU = TextKey.of("jsc.contraption_manager.of_su", "%s of %s su");
    static final TextKey NO_KINETICS = TextKey.of("jsc.contraption_manager.no_kinetics",
            "A Rotational Interface aboard would read it");
    static final TextKey THINGS = TextKey.of("jsc.contraption_manager.things", "%s things aboard");
    static final TextKey ONE_THING = TextKey.of("jsc.contraption_manager.one_thing", "1 thing aboard");
    static final TextKey HULL = TextKey.of("jsc.contraption_manager.hull", "%s hull blocks left out");
    static final TextKey OF_15 = TextKey.of("jsc.contraption_manager.of_15", "%s of 15");
    static final TextKey RPM = TextKey.of("jsc.contraption_manager.rpm", "%s RPM");
    static final TextKey ON = TextKey.of("jsc.contraption_manager.on", "on");
    static final TextKey OFF = TextKey.of("jsc.contraption_manager.off", "off");
    static final TextKey GIVES = TextKey.of("jsc.contraption_manager.gives", "It gives a signal of %s");
    static final TextKey TURNS = TextKey.of("jsc.contraption_manager.turns", "It turns at %s RPM");
    static final TextKey STANDS_ON = TextKey.of("jsc.contraption_manager.stands_on", "It is on");
    static final TextKey STANDS_OFF = TextKey.of("jsc.contraption_manager.stands_off", "It is off");
    static final TextKey STOWED = TextKey.of("jsc.contraption_manager.stowed", "%s items stowed");
    static final TextKey ADD = TextKey.of("jsc.contraption_manager.add", "Add to the panel");
    static final TextKey TAKE_OFF = TextKey.of("jsc.contraption_manager.take_off", "Take off the panel");
    static final TextKey HOLD = TextKey.of("jsc.contraption_manager.hold", "Hold");

    // controls
    static final TextKey PANEL_LINE = TextKey.of("jsc.contraption_manager.panel_line",
            "A panel of what can be worked. Drag a thing from Aboard to add it.");
    static final TextKey PANEL_EMPTY = TextKey.of("jsc.contraption_manager.panel_empty",
            "Nothing is on the panel yet. In Aboard, drag a thing onto the word Controls, or press Add to the panel.");
    static final TextKey EDIT = TextKey.of("jsc.contraption_manager.edit", "Edit");
    static final TextKey DONE = TextKey.of("jsc.contraption_manager.done", "Done");
    static final TextKey SIGNAL = TextKey.of("jsc.contraption_manager.signal", "signal");
    static final TextKey RPM_WORD = TextKey.of("jsc.contraption_manager.rpm_word", "RPM");
    static final TextKey OF_256 = TextKey.of("jsc.contraption_manager.of_256", "of 256");
    static final TextKey BACK = TextKey.of("jsc.contraption_manager.back", "Back");
    static final TextKey STOP = TextKey.of("jsc.contraption_manager.stop", "Stop");
    static final TextKey AHEAD = TextKey.of("jsc.contraption_manager.ahead", "Ahead");
    static final TextKey SWITCH_ON = TextKey.of("jsc.contraption_manager.switch_on", "On");
    static final TextKey SWITCH_OFF = TextKey.of("jsc.contraption_manager.switch_off", "Off");
    static final TextKey AS_SWITCH = TextKey.of("jsc.contraption_manager.as_switch", "As a switch");
    static final TextKey AS_SLIDER = TextKey.of("jsc.contraption_manager.as_slider", "As a slider");
    static final TextKey CLIMBS = TextKey.of("jsc.contraption_manager.climbs", "climbs");
    static final TextKey SINKS = TextKey.of("jsc.contraption_manager.sinks", "sinks");
    static final TextKey LEVEL = TextKey.of("jsc.contraption_manager.level", "holds level");
    static final TextKey TEN_MINUTES = TextKey.of("jsc.contraption_manager.ten_minutes", "last 10 minutes");
    static final TextKey BLOCKS_HIGH = TextKey.of("jsc.contraption_manager.blocks_high", "%s blocks");
    static final TextKey RULES_ON = TextKey.of("jsc.contraption_manager.rules_on", "%s on");
    static final TextKey NOT_ABOARD = TextKey.of("jsc.contraption_manager.not_aboard", "not aboard");

    // rules
    static final TextKey WHEN = TextKey.of("jsc.contraption_manager.when", "When");
    static final TextKey DO = TextKey.of("jsc.contraption_manager.do", "do");
    static final TextKey NEW_RULE = TextKey.of("jsc.contraption_manager.new_rule", "New rule");
    static final TextKey AS_SIGMA = TextKey.of("jsc.contraption_manager.as_sigma", "Write them as Sigma");
    static final TextKey SCRIPTS = TextKey.of("jsc.contraption_manager.scripts", "Sigma scripts");
    static final TextKey RULES_LINE = TextKey.of("jsc.contraption_manager.rules_line",
            "Each acts once, as what it looks at comes to be so. The Mainframe minds them while it runs.");
    static final TextKey NO_RULES = TextKey.of("jsc.contraption_manager.no_rules",
            "It does nothing by itself yet. A rule sets something aboard when its height, its speed, its load or"
                    + " another thing reaches a value.");
    static final TextKey IF_HEIGHT = TextKey.of("jsc.contraption_manager.if.height", "Height");
    static final TextKey IF_SPEED = TextKey.of("jsc.contraption_manager.if.speed", "Speed");
    static final TextKey IF_STRESS = TextKey.of("jsc.contraption_manager.if.stress", "Stress %");
    static final TextKey IF_LOAD = TextKey.of("jsc.contraption_manager.if.load", "Load %");
    static final TextKey UNDER = TextKey.of("jsc.contraption_manager.if.under", "under");
    static final TextKey OVER = TextKey.of("jsc.contraption_manager.if.over", "over");
    static final TextKey IS = TextKey.of("jsc.contraption_manager.if.is", "is");
    static final TextKey SUBJECT = TextKey.of("jsc.contraption_manager.rule.subject", "%s %s %s");
    static final TextKey ACT = TextKey.of("jsc.contraption_manager.rule.act", "%s to %s");
    static final TextKey AND_DO = TextKey.of("jsc.contraption_manager.rule.and_do", "and also");
    static final TextKey DROP = TextKey.of("jsc.contraption_manager.rule.drop", "Take it out");
    static final TextKey NO_WORKS = TextKey.of("jsc.contraption_manager.rule.no_works",
            "Nothing aboard can be set: a rule needs a Redstone or Rotational Interface there.");

    private static final TextKey NORTH = TextKey.of("jsc.contraption_manager.north", "North");
    private static final TextKey NORTHEAST = TextKey.of("jsc.contraption_manager.northeast", "Northeast");
    private static final TextKey EAST = TextKey.of("jsc.contraption_manager.east", "East");
    private static final TextKey SOUTHEAST = TextKey.of("jsc.contraption_manager.southeast", "Southeast");
    private static final TextKey SOUTH = TextKey.of("jsc.contraption_manager.south", "South");
    private static final TextKey SOUTHWEST = TextKey.of("jsc.contraption_manager.southwest", "Southwest");
    private static final TextKey WEST = TextKey.of("jsc.contraption_manager.west", "West");
    private static final TextKey NORTHWEST = TextKey.of("jsc.contraption_manager.northwest", "Northwest");
    /** The headings an eighth of a turn apart, from the north round by the east. */
    static final TextKey[] COMPASS = {NORTH, NORTHEAST, EAST, SOUTHEAST, SOUTH, SOUTHWEST, WEST, NORTHWEST};

    private ContraptionTexts() {
    }
}
