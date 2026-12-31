/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the mobile systems' stores say of each app: its kind, what it needs, what it does and what is new in it. */
@TextHolder
public final class StoreTexts {

    static final TextKey TOOLS = TextKey.of("jsc.store.kind.tools", "Tools");
    static final TextKey MONEY = TextKey.of("jsc.store.kind.money", "Money");
    static final TextKey TALK = TextKey.of("jsc.store.kind.talk", "Talk");
    static final TextKey MUSIC = TextKey.of("jsc.store.kind.music", "Music");
    static final TextKey PICTURES = TextKey.of("jsc.store.kind.pictures", "Pictures");
    static final TextKey INTERNET = TextKey.of("jsc.store.kind.internet", "Internet");
    static final TextKey GAMES = TextKey.of("jsc.store.kind.games", "Games");

    static final TextKey NEEDS_WIFI = TextKey.of("jsc.store.need.wifi", "Wi-Fi");
    static final TextKey NEEDS_WIFI_NAME = TextKey.of("jsc.store.need.wifi.name", "Your network");
    static final TextKey NEEDS_WIFI_WHY = TextKey.of("jsc.store.need.wifi.why", "To ask its computers");
    static final TextKey NEEDS_PLACE = TextKey.of("jsc.store.need.place", "GPS");
    static final TextKey NEEDS_PLACE_NAME = TextKey.of("jsc.store.need.place.name", "Where you are");
    static final TextKey NEEDS_PLACE_WHY = TextKey.of("jsc.store.need.place.why", "To know what is near");
    static final TextKey NEEDS_CAMERA = TextKey.of("jsc.store.need.camera", "Camera");
    static final TextKey NEEDS_CAMERA_NAME = TextKey.of("jsc.store.need.camera.name", "The camera");
    static final TextKey NEEDS_CAMERA_WHY = TextKey.of("jsc.store.need.camera.why", "To see what you see");
    /** What an app that needs nothing says it needs. */
    public static final TextKey NEEDS_NOTHING = TextKey.of("jsc.store.need.nothing", "None");

    static final TextKey NETWORK = TextKey.of("jsc.store.about.network",
            "Your network in your hand: see its stock, bring items to the phone, put them back, and have it craft.");
    static final TextKey NETWORK_NEWS = TextKey.of("jsc.store.news.network", "Shows the plan before it crafts");
    static final TextKey ALERTS = TextKey.of("jsc.store.about.alerts",
            "Tells you what your network has to say, and when an item you watch runs low.");
    static final TextKey ALERTS_NEWS = TextKey.of("jsc.store.news.alerts", "Watches items at a level you set");
    static final TextKey BROWSER = TextKey.of("jsc.store.about.browser",
            "The sites of your network, laid out for a phone.");
    static final TextKey BROWSER_NEWS = TextKey.of("jsc.store.news.browser", "Says when a site is not private");
    static final TextKey WALLET = TextKey.of("jsc.store.about.wallet",
            "Your coins in your pocket: see the balance, send and receive by address, and watch what the pool pays.");
    static final TextKey WALLET_NEWS = TextKey.of("jsc.store.news.wallet", "Your address as a code to be read");
    static final TextKey MESSENGER = TextKey.of("jsc.store.about.messenger",
            "Talk with everybody on your network, in rooms or alone.");
    static final TextKey MESSENGER_NEWS = TextKey.of("jsc.store.news.messenger",
            "Your rooms, the same as on a computer");
    static final TextKey CAMERA = TextKey.of("jsc.store.about.camera", "Takes pictures of what you see.");
    static final TextKey CAMERA_NEWS = TextKey.of("jsc.store.news.camera", "Thirds ruled over the viewfinder");
    static final TextKey GALLERY = TextKey.of("jsc.store.about.gallery",
            "Your pictures, kept on the phone and sent to a computer.");
    static final TextKey GALLERY_NEWS = TextKey.of("jsc.store.news.gallery", "A heart for the ones you like");
    static final TextKey MAPS = TextKey.of("jsc.store.about.maps",
            "The land round you, and how far your network's Wi-Fi reaches over it.");
    static final TextKey MAPS_NEWS = TextKey.of("jsc.store.news.maps", "Says which access point reaches you");
    static final TextKey PROSPECTING = TextKey.of("jsc.store.about.prospecting",
            "Points at the ore round you: which way, and how near. Never where.");
    static final TextKey PROSPECTING_NEWS = TextKey.of("jsc.store.news.prospecting", "A needle for each vein near");
    static final TextKey NOTES = TextKey.of("jsc.store.about.notes",
            "Write it down here, and share it with a computer as a text file.");
    static final TextKey NOTES_NEWS = TextKey.of("jsc.store.news.notes", "Copy a line by touching it");
    static final TextKey PLAYER = TextKey.of("jsc.store.about.player", "Plays the songs you copied from a computer.");
    static final TextKey PLAYER_NEWS = TextKey.of("jsc.store.news.player", "Plays on while the phone is locked");
    static final TextKey SOUNDFOUNDRY = TextKey.of("jsc.store.about.soundfoundry",
            "Plays the songs your network's server keeps.");
    static final TextKey SOUNDFOUNDRY_NEWS = TextKey.of("jsc.store.news.soundfoundry",
            "Keeps songs for when there is no network");
    static final TextKey FILES = TextKey.of("jsc.store.about.files",
            "The files on the phone, and the app packages copied from a computer.");
    static final TextKey FILES_NEWS = TextKey.of("jsc.store.news.files", "Copies packages over the network");
    static final TextKey CLOCK = TextKey.of("jsc.store.about.clock",
            "Alarms by the world's clock, a stopwatch and a timer.");
    static final TextKey CLOCK_NEWS = TextKey.of("jsc.store.news.clock", "Laps on the stopwatch");
    static final TextKey CALCULATOR = TextKey.of("jsc.store.about.calculator", "Adds it all up.");
    static final TextKey CALCULATOR_NEWS = TextKey.of("jsc.store.news.calculator", "Keys that are easier to hit");
    static final TextKey WEATHER = TextKey.of("jsc.store.about.weather",
            "The sky where you are, and the rain and storms on their way.");
    static final TextKey WEATHER_NEWS = TextKey.of("jsc.store.news.weather", "Says how sure each day is");

    private StoreTexts() {
    }
}
