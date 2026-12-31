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

/** What the Weather program says. */
@TextHolder
final class WeatherTexts {

    static final TextKey TITLE = TextKey.of("jsc.weather.title", "Weather");
    static final TextKey TITLE_OF = TextKey.of("jsc.weather.title_of", "Weather: %s");
    static final TextKey FORECAST = TextKey.of("jsc.weather.tab.forecast", "Forecast");
    static final TextKey TODAY = TextKey.of("jsc.weather.tab.today", "Today");
    static final TextKey SETTINGS = TextKey.of("jsc.weather.tab.settings", "Settings");
    static final TextKey NEXT_DAYS = TextKey.of("jsc.weather.next_days", "The next %s days");
    static final TextKey NEXT_DAY = TextKey.of("jsc.weather.next_day", "The next day");
    static final TextKey NEXT_HOURS = TextKey.of("jsc.weather.next_hours", "The next %s hours");
    static final TextKey NEXT_HOUR = TextKey.of("jsc.weather.next_hour", "The next hour");
    static final TextKey DAY = TextKey.of("jsc.weather.day", "Day %s");
    static final TextKey SURE = TextKey.of("jsc.weather.sure", "sure  %s%%");
    static final TextKey REACH_TITLE = TextKey.of("jsc.weather.reach_title",
            "How far it sees depends on the computer that works it out:");
    static final TextKey ON_ALONE = TextKey.of("jsc.weather.on_alone", "On a computer alone");
    static final TextKey ON_SERVER = TextKey.of("jsc.weather.on_server", "On a server");
    static final TextKey ON_NODES = TextKey.of("jsc.weather.on_nodes", "On a supercomputer of %s nodes");
    static final TextKey ON_MOST = TextKey.of("jsc.weather.on_most", "On %s nodes");
    static final TextKey ON_OWN_NODES = TextKey.of("jsc.weather.on_own_nodes", "On %s, %s nodes");
    static final TextKey ON_OWN_NODE = TextKey.of("jsc.weather.on_own_node", "On %s, 1 node");
    static final TextKey HOURS_AHEAD = TextKey.of("jsc.weather.hours_ahead", "%s hours ahead");
    static final TextKey ONE_DAY_AHEAD = TextKey.of("jsc.weather.one_day_ahead", "1 day ahead");
    static final TextKey DAYS_AHEAD = TextKey.of("jsc.weather.days_ahead", "%s days ahead");
    static final TextKey AS_HERE = TextKey.of("jsc.weather.as_here", "%s, as here");
    static final TextKey THUNDER_NOTE = TextKey.of("jsc.weather.thunder_note",
            "Thunder on day %s: tridents with Channeling, and charged creepers.");
    static final TextKey SITE_NOTE = TextKey.of("jsc.weather.site_note",
            "A site on the network can show it too, from the same forecast.");
    static final TextKey HELD = TextKey.of("jsc.weather.held",
            "The weather is held still in this world: it will stay as it is.");
    static final TextKey COMPUTED_ON = TextKey.of("jsc.weather.computed_on",
            "Computed on %s by job %s, nodes: %s, %s");
    static final TextKey COMPUTED_ALONE = TextKey.of("jsc.weather.computed_alone", "Computed on this computer alone");
    static final TextKey COMPUTED_SERVER = TextKey.of("jsc.weather.computed_server", "Computed on this server");
    static final TextKey NEXT_RUN = TextKey.of("jsc.weather.next_run", "Next run in %s min");
    static final TextKey WHEN_ASKED = TextKey.of("jsc.weather.when_asked", "Runs when asked");
    static final TextKey ASKING = TextKey.of("jsc.weather.asking", "Asking the network");
    // Today
    static final TextKey TODAY_TITLE = TextKey.of("jsc.weather.today_title", "Today and tonight");
    static final TextKey FROM = TextKey.of("jsc.weather.from", "From");
    static final TextKey TO = TextKey.of("jsc.weather.to", "To");
    static final TextKey SKY = TextKey.of("jsc.weather.sky", "Sky");
    static final TextKey SURE_COLUMN = TextKey.of("jsc.weather.sure_column", "Sure");
    static final TextKey SKY_CLEAR = TextKey.of("jsc.weather.sky.clear", "Clear");
    static final TextKey SKY_RAIN = TextKey.of("jsc.weather.sky.rain", "Rain");
    static final TextKey SKY_THUNDER = TextKey.of("jsc.weather.sky.thunder", "Thunder");
    static final TextKey PERCENT = TextKey.of("jsc.weather.percent", "%s%%");
    static final TextKey EVENTS = TextKey.of("jsc.weather.events", "World events it sees coming");
    static final TextKey EVENT_LINE = TextKey.of("jsc.weather.event_line", "%s: day %s, %s to day %s, %s");
    static final TextKey NO_EVENTS = TextKey.of("jsc.weather.no_events", "None in what it sees.");
    // Settings
    static final TextKey SETTINGS_TITLE = TextKey.of("jsc.weather.settings_title", "How the network works it out");
    static final TextKey ON_MACHINE = TextKey.of("jsc.weather.on_machine", "Supercomputer");
    static final TextKey NODES = TextKey.of("jsc.weather.nodes", "Nodes");
    static final TextKey AUTO = TextKey.of("jsc.weather.auto", "Run on its own");
    static final TextKey EVERY = TextKey.of("jsc.weather.every", "Every (minutes)");
    static final TextKey RUN_NOW = TextKey.of("jsc.weather.run_now", "Run now");
    static final TextKey SAVE = TextKey.of("jsc.weather.save", "Save");
    static final TextKey NO_NETWORK = TextKey.of("jsc.weather.no_network",
            "On no network, this computer works it out alone.");
    static final TextKey SETTINGS_NOTE = TextKey.of("jsc.weather.settings_note",
            "A run is a WEATHER job in the Slurry queue: more nodes see further, up to ten days.");

    private WeatherTexts() {
    }
}
