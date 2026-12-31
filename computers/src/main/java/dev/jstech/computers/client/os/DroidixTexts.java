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

/** What Droidix's desktop on the PC says: its desk, its drawer and search, its windows, notices and settings. */
@TextHolder
final class DroidixTexts {

    // The desk.
    static final TextKey WEEKDAY = TextKey.of("jsc.droidix.weekday", "%s, Day %s");
    static final TextKey WEATHER = TextKey.of("jsc.droidix.widget.weather", "Weather");
    static final TextKey DEGREES = TextKey.of("jsc.droidix.widget.degrees", "%s C");
    static final TextKey MONDAY = TextKey.of("jsc.droidix.monday", "Monday");
    static final TextKey TUESDAY = TextKey.of("jsc.droidix.tuesday", "Tuesday");
    static final TextKey WEDNESDAY = TextKey.of("jsc.droidix.wednesday", "Wednesday");
    static final TextKey THURSDAY = TextKey.of("jsc.droidix.thursday", "Thursday");
    static final TextKey FRIDAY = TextKey.of("jsc.droidix.friday", "Friday");
    static final TextKey SATURDAY = TextKey.of("jsc.droidix.saturday", "Saturday");
    static final TextKey SUNDAY = TextKey.of("jsc.droidix.sunday", "Sunday");
    static final TextKey CLEAR = TextKey.of("jsc.droidix.clear", "Clear");
    static final TextKey CLEAR_UNTIL = TextKey.of("jsc.droidix.clear_until", "Clear until %s");
    static final TextKey RAIN = TextKey.of("jsc.droidix.rain", "Rain");
    static final TextKey RAIN_UNTIL = TextKey.of("jsc.droidix.rain_until", "Rain until %s");
    static final TextKey STORM = TextKey.of("jsc.droidix.storm", "Storm");
    static final TextKey STORM_UNTIL = TextKey.of("jsc.droidix.storm_until", "Storm until %s");
    static final TextKey IS_DOWN = TextKey.of("jsc.droidix.widget.is_down", "%s is down");
    static final TextKey ALL_UP = TextKey.of("jsc.droidix.widget.all_up", "None is down");
    static final TextKey NO_NETWORK = TextKey.of("jsc.droidix.widget.no_network", "No network");
    static final TextKey OF_DONE_AT = TextKey.of("jsc.droidix.widget.of_done_at", "of %s, done at %s");
    static final TextKey OF_STARTING = TextKey.of("jsc.droidix.widget.of_starting", "of %s, just started");
    static final TextKey NO_CRAFT = TextKey.of("jsc.droidix.widget.no_craft", "Nothing crafting");
    static final TextKey NO_HEAT = TextKey.of("jsc.droidix.widget.no_heat", "Nothing to read");
    static final TextKey TAKE_OFF = TextKey.of("jsc.droidix.widget.take_off", "Take off the desk");
    static final TextKey PUT_CLOCK = TextKey.of("jsc.droidix.widget.put_clock", "Clock");
    static final TextKey PUT_NETWORK = TextKey.of("jsc.droidix.widget.put_network", "Network");
    static final TextKey PUT_CRAFT = TextKey.of("jsc.droidix.widget.put_craft", "Crafting");
    static final TextKey PUT_HEAT = TextKey.of("jsc.droidix.widget.put_heat", "Hottest machine");

    // The drawer and the search.
    static final TextKey SEARCH = TextKey.of("jsc.desktop.droidix.search", "Search apps, files, Settings and the web");
    static final TextKey SEARCH_SHORT = TextKey.of("jsc.droidix.shelf.search", "Search");
    static final TextKey LOCK = TextKey.of("jsc.droidix.drawer.lock", "Lock");
    static final TextKey RESTART = TextKey.of("jsc.droidix.drawer.restart", "Restart");
    static final TextKey TURN_OFF = TextKey.of("jsc.droidix.drawer.turn_off", "Turn off");
    static final TextKey USED_MOST = TextKey.of("jsc.droidix.drawer.used_most", "Used most");
    static final TextKey ALL_APPS = TextKey.of("jsc.droidix.drawer.all_apps", "All apps");
    static final TextKey APP = TextKey.of("jsc.droidix.search.app", "App");
    static final TextKey OPEN = TextKey.of("jsc.droidix.search.open", "Open");
    static final TextKey SETTINGS = TextKey.of("jsc.droidix.search.settings", "Settings");
    static final TextKey FILES = TextKey.of("jsc.droidix.search.files", "Files");
    static final TextKey ON_THE_WEB = TextKey.of("jsc.droidix.search.on_the_web", "On the web");
    static final TextKey WEB_FOR = TextKey.of("jsc.droidix.search.web_for", "Search the web for %s");
    static final TextKey IN_THE_STORE = TextKey.of("jsc.droidix.search.in_the_store", "In the Store");
    static final TextKey GET = TextKey.of("jsc.droidix.search.get", "Get");
    static final TextKey FOLDER = TextKey.of("jsc.droidix.search.folder", "Folder, on the desk");
    static final TextKey FILE = TextKey.of("jsc.droidix.search.file", "On the desk");
    static final TextKey RECENT = TextKey.of("jsc.droidix.search.recent", "Opened lately");

    // Settings as the search finds them, each with what else it is looked for by.
    static final TextKey PAGE_LOOK = TextKey.of("jsc.droidix.page.look", "Display and wallpaper");
    static final TextKey PAGE_LOOK_ABOUT = TextKey.of("jsc.droidix.page.look.about", "Theme, accent, widgets");
    static final TextKey PAGE_SYSTEM = TextKey.of("jsc.droidix.page.system", "System");
    static final TextKey PAGE_SYSTEM_ABOUT = TextKey.of("jsc.droidix.page.system.about", "Processor, memory, name");
    static final TextKey PAGE_NETWORK = TextKey.of("jsc.droidix.page.network", "Network and internet");
    static final TextKey PAGE_NETWORK_ABOUT = TextKey.of("jsc.droidix.page.network.about", "Ethernet, Wi-Fi, shares");
    static final TextKey PAGE_ADDRESS = TextKey.of("jsc.droidix.page.address", "Address of this computer");
    static final TextKey PAGE_ADDRESS_ABOUT = TextKey.of("jsc.droidix.page.address.about", "Network address, gateway");
    static final TextKey PAGE_STORAGE = TextKey.of("jsc.droidix.page.storage", "Storage");
    static final TextKey PAGE_STORAGE_ABOUT = TextKey.of("jsc.droidix.page.storage.about", "Disks and what fills them");
    static final TextKey PAGE_APPS = TextKey.of("jsc.droidix.page.apps", "Apps");
    static final TextKey PAGE_APPS_ABOUT = TextKey.of("jsc.droidix.page.apps.about", "What is installed");
    static final TextKey PAGE_SOUND = TextKey.of("jsc.droidix.page.sound", "Sound");
    static final TextKey PAGE_SOUND_ABOUT = TextKey.of("jsc.droidix.page.sound.about", "Volume, speakers");
    static final TextKey PAGE_USERS = TextKey.of("jsc.droidix.page.users", "Accounts");
    static final TextKey PAGE_USERS_ABOUT = TextKey.of("jsc.droidix.page.users.about", "Who uses this computer");

    // The windows and the desks.
    static final TextKey FULL_SCREEN = TextKey.of("jsc.droidix.window.full_screen", "Full screen");
    static final TextKey LEAVE_FULL_SCREEN = TextKey.of("jsc.droidix.window.leave_full_screen", "Leave full screen");
    static final TextKey LEFT_HALF = TextKey.of("jsc.droidix.window.left_half", "Left half");
    static final TextKey RIGHT_HALF = TextKey.of("jsc.droidix.window.right_half", "Right half");
    static final TextKey KEEP_ON_TOP = TextKey.of("jsc.droidix.window.keep_on_top", "Keep on top");
    static final TextKey NEW_WINDOW = TextKey.of("jsc.droidix.window.new_window", "New window");
    static final TextKey DESK = TextKey.of("jsc.droidix.desks.desk", "Desk %s");
    static final TextKey NEW_DESK = TextKey.of("jsc.droidix.desks.new_desk", "New desk");
    static final TextKey NO_WINDOWS = TextKey.of("jsc.droidix.desks.no_windows", "No windows on this desk");

    // The notices.
    static final TextKey NOTICES = TextKey.of("jsc.droidix.notices.title", "Notices");
    static final TextKey CLEAR_NOTICES = TextKey.of("jsc.droidix.notices.clear", "Clear");
    static final TextKey NO_NOTICES = TextKey.of("jsc.droidix.notices.none", "Nothing new");
    static final TextKey NOW = TextKey.of("jsc.droidix.notices.now", "now");
    static final TextKey REPLY = TextKey.of("jsc.droidix.notices.reply", "Reply");
    static final TextKey ON_MY_WAY = TextKey.of("jsc.droidix.notices.on_my_way", "On my way");
    static final TextKey MARK_AS_READ = TextKey.of("jsc.droidix.notices.mark_as_read", "Mark as read");
    static final TextKey CRAFTING = TextKey.of("jsc.droidix.notices.crafting", "Crafting %s %s");
    static final TextKey MADE = TextKey.of("jsc.droidix.notices.made", "%s made");
    static final TextKey MADE_LEFT = TextKey.of("jsc.droidix.notices.made_left", "%s made, %s");
    static final CountText MINUTES_LEFT = new CountText(
            TextKey.of("jsc.droidix.notices.minutes_left.one", "%s minute left"),
            TextKey.of("jsc.droidix.notices.minutes_left.many", "%s minutes left"));

    // The quick settings.
    static final TextKey QUICK_SETTINGS = TextKey.of("jsc.droidix.quick.title", "Quick settings");
    static final TextKey NO_PHONE = TextKey.of("jsc.droidix.quick.no_phone", "None near");
    static final TextKey UNPLUGGED = TextKey.of("jsc.droidix.quick.unplugged", "Not connected");
    static final TextKey CONNECTED = TextKey.of("jsc.droidix.quick.connected", "Connected");
    static final TextKey DARK_THEME = TextKey.of("jsc.droidix.quick.dark_theme", "Dark theme");
    static final TextKey DO_NOT_DISTURB = TextKey.of("jsc.droidix.quick.do_not_disturb", "Do not disturb");
    static final TextKey CAST = TextKey.of("jsc.droidix.quick.cast", "Cast");
    static final TextKey CASTING = TextKey.of("jsc.droidix.quick.casting", "To this network");
    static final TextKey NIGHT_LIGHT = TextKey.of("jsc.droidix.quick.night_light", "Night Light");
    static final TextKey ON = TextKey.of("jsc.droidix.quick.on", "On");
    static final TextKey OFF = TextKey.of("jsc.droidix.quick.off", "Off");
    static final TextKey AT_DUSK = TextKey.of("jsc.droidix.quick.at_dusk", "At dusk");

    // Signing in.
    static final TextKey SIGN_IN = TextKey.of("jsc.droidix.lock.sign_in", "Sign in");
    static final TextKey SOMEONE_ELSE = TextKey.of("jsc.droidix.lock.someone_else", "Someone else");

    private DroidixTexts() {
    }
}
