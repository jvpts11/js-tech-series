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

/** What the panels and the menus of GNOME, KDE Plasma and Cinnamon say from the Standard on. */
@TextHolder
final class UnixTexts {

    // The groups of Plasma's launcher, and the ones Cinnamon calls otherwise.
    static final TextKey FAVORITES = TextKey.of("jsc.unix.shelf.favorites", "Favorites");
    static final TextKey ALL_APPLICATIONS = TextKey.of("jsc.unix.shelf.all_applications", "All Applications");
    static final TextKey DEVELOPMENT = TextKey.of("jsc.unix.shelf.development", "Development");
    static final TextKey GAMES = TextKey.of("jsc.unix.shelf.games", "Games");
    static final TextKey GRAPHICS = TextKey.of("jsc.unix.shelf.graphics", "Graphics");
    static final TextKey INTERNET = TextKey.of("jsc.unix.shelf.internet", "Internet");
    static final TextKey MULTIMEDIA = TextKey.of("jsc.unix.shelf.multimedia", "Multimedia");
    static final TextKey OFFICE = TextKey.of("jsc.unix.shelf.office", "Office");
    static final TextKey SYSTEM = TextKey.of("jsc.unix.shelf.system", "System");
    static final TextKey UTILITIES = TextKey.of("jsc.unix.shelf.utilities", "Utilities");
    static final TextKey ACCESSORIES = TextKey.of("jsc.unix.shelf.accessories", "Accessories");
    static final TextKey PROGRAMMING = TextKey.of("jsc.unix.shelf.programming", "Programming");
    static final TextKey SOUND_AND_VIDEO = TextKey.of("jsc.unix.shelf.sound_and_video", "Sound & Video");
    static final TextKey ADMINISTRATION = TextKey.of("jsc.unix.shelf.administration", "Administration");
    static final TextKey PREFERENCES = TextKey.of("jsc.unix.shelf.preferences", "Preferences");
    static final TextKey PLACES = TextKey.of("jsc.unix.shelf.places", "Places");
    static final TextKey RECENT_FILES = TextKey.of("jsc.unix.shelf.recent_files", "Recent Files");

    static final TextKey SEARCH = TextKey.of("jsc.unix.search", "Search");
    static final TextKey TYPE_TO_SEARCH = TextKey.of("jsc.unix.type_to_search", "Type to search");
    static final TextKey TYPE_TO_SEARCH_MORE = TextKey.of("jsc.unix.type_to_search_more", "Type to search..");
    static final TextKey NOTHING_FOUND = TextKey.of("jsc.unix.nothing_found", "Nothing goes by that name");
    static final TextKey NOTHING_HERE = TextKey.of("jsc.unix.nothing_here", "Nothing here yet");
    static final TextKey NO_WINDOWS = TextKey.of("jsc.unix.no_windows", "No open windows");

    static final TextKey LOCK = TextKey.of("jsc.unix.lock", "Lock");
    static final TextKey LOG_OUT = TextKey.of("jsc.unix.log_out", "Log Out");
    static final TextKey RESTART = TextKey.of("jsc.unix.restart", "Restart");
    static final TextKey SHUT_DOWN = TextKey.of("jsc.unix.shut_down", "Shut Down");

    // Cinnamon's places, by the names Nemo gives them.
    static final TextKey HOME = TextKey.of("jsc.unix.place.home", "Home");
    static final TextKey DESKTOP = TextKey.of("jsc.unix.place.desktop", "Desktop");
    static final TextKey COMPUTER = TextKey.of("jsc.unix.place.computer", "Computer");
    static final TextKey TRASH = TextKey.of("jsc.unix.place.trash", "Trash");

    // The clock: the day and the hour on GNOME's bar, and what stands under them when it is pressed.
    static final TextKey DAY = TextKey.of("jsc.unix.day", "Day %s");
    static final TextKey DAY_CLOCK = TextKey.of("jsc.unix.day_clock", "Day %s  %s");
    static final TextKey WEEKDAY_DAY = TextKey.of("jsc.unix.weekday_day", "%s, Day %s");
    static final TextKey TODAY = TextKey.of("jsc.unix.today", "Today");
    static final TextKey CRAFTING = TextKey.of("jsc.unix.today.crafting", "Crafting %s %s");
    static final TextKey DONE_AT = TextKey.of("jsc.unix.today.done_at", "done at %s");
    static final TextKey NO_EVENTS = TextKey.of("jsc.unix.today.nothing", "Nothing planned");
    static final TextKey NOTIFICATIONS = TextKey.of("jsc.unix.notifications", "Notifications");
    static final TextKey NO_NOTICES = TextKey.of("jsc.unix.no_notifications", "No notifications");
    static final TextKey CLEAR = TextKey.of("jsc.unix.clear", "Clear");
    static final TextKey DO_NOT_DISTURB = TextKey.of("jsc.unix.do_not_disturb", "Do Not Disturb");
    static final TextKey NOW = TextKey.of("jsc.unix.now", "now");
    static final TextKey WEEK = TextKey.of("jsc.unix.week", "MTWTFSS");

    // GNOME's quick settings, and what stands behind Plasma's arrow.
    static final TextKey WIRED = TextKey.of("jsc.unix.quick.wired", "Wired");
    static final TextKey WIFI = TextKey.of("jsc.unix.quick.wifi", "Wi-Fi");
    static final TextKey DARK_STYLE = TextKey.of("jsc.unix.quick.dark_style", "Dark Style");
    static final TextKey NIGHT_LIGHT = TextKey.of("jsc.unix.quick.night_light", "Night Light");
    static final TextKey EFFECTS = TextKey.of("jsc.unix.quick.performance", "Performance");
    static final TextKey BALANCED = TextKey.of("jsc.unix.quick.balanced", "Balanced");
    static final TextKey FASTEST = TextKey.of("jsc.unix.quick.fastest", "No effects");
    static final TextKey QUIET = TextKey.of("jsc.unix.quick.quiet", "Quiet");
    static final TextKey OFF = TextKey.of("jsc.unix.quick.off", "Off");
    static final TextKey NO_CARD = TextKey.of("jsc.unix.quick.no_card", "No card");
    static final TextKey UNPLUGGED = TextKey.of("jsc.unix.quick.unplugged", "Unplugged");
    static final TextKey CONNECTED = TextKey.of("jsc.unix.quick.connected", "Connected");
    static final TextKey IN_THE_BACKGROUND = TextKey.of("jsc.unix.quick.background", "Running in the background");
    static final TextKey STATUS = TextKey.of("jsc.unix.status", "Status");
    static final TextKey MEMORY = TextKey.of("jsc.unix.status.memory", "RAM and swap %s");

    // What the title bar's own menu does with its window.
    static final TextKey MOVE_TO_DESK = TextKey.of("jsc.unix.window.move_to_desk", "Move to Desk %s");
    static final TextKey ON_EVERY_DESK = TextKey.of("jsc.unix.window.on_every_desk", "On All Desks");
    static final TextKey ONLY_HERE = TextKey.of("jsc.unix.window.only_here", "Only on This Desk");

    private UnixTexts() {
    }
}
