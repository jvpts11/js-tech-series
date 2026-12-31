/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.store;

import dev.jstech.computers.portable.MobileApp;
import dev.jstech.core.text.TextKey;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What the stores of the mobile systems know of one of the systems' own apps (computers/docs/design/wireless.md): its
 * kind, how large it is, what it needs, what it does and its versions, each out on the network's Mirror from a day of
 * the world on. An older version goes on working as it did: a newer one is there for whoever wants it.
 *
 * <p>Pure: no part of the game.
 *
 * @param kind      its kind
 * @param megabytes how large it is, which is what it takes to bring and, installed from the store, of the device's room
 * @param needs     what it needs of the device
 * @param about     what it does
 * @param releases  its versions, the first one first
 */
public record StoreListing(StoreKind kind, int megabytes, List<StoreNeed> needs, TextKey about,
                           List<Release> releases) {

    private static final int KILOBYTES = 1_024;
    private static final Map<MobileApp, StoreListing> LISTINGS = listings();

    public StoreListing {
        needs = List.copyOf(needs);
        releases = List.copyOf(releases);
        if (releases.isEmpty()) {
            throw new IllegalArgumentException("an app has a version");
        }
    }

    /** What the stores know of {@code app}, or null for one no store has. */
    @Nullable
    public static StoreListing of(final MobileApp app) {
        return LISTINGS.get(app);
    }

    /** How large it is, in kilobytes. */
    public int kilobytes() {
        return megabytes * KILOBYTES;
    }

    /** The newest version out on the world's day {@code day}. */
    public Release newest(final long day) {
        Release out = releases.getFirst();
        for (final Release release : releases) {
            if (release.day() <= day) {
                out = release;
            }
        }
        return out;
    }

    /**
     * The version a device that says {@code version} of it has: a device from before the stores kept versions, which
     * says none, has the first.
     */
    public Release installed(final String version) {
        for (final Release release : releases) {
            if (release.version().equals(version)) {
                return release;
            }
        }
        return releases.getFirst();
    }

    /** Whether a newer version than {@code version} is out on the world's day {@code day}. */
    public boolean outdated(final String version, final long day) {
        return releases.indexOf(installed(version)) < releases.indexOf(newest(day));
    }

    private static Map<MobileApp, StoreListing> listings() {
        final Map<MobileApp, StoreListing> out = new EnumMap<>(MobileApp.class);
        out.put(MobileApp.NETWORK, new StoreListing(StoreKind.TOOLS, 1, List.of(StoreNeed.WIFI), StoreTexts.NETWORK,
                versions("3.0", "3.1", 24, StoreTexts.NETWORK_NEWS)));
        out.put(MobileApp.ALERTS, new StoreListing(StoreKind.TOOLS, 1, List.of(StoreNeed.WIFI), StoreTexts.ALERTS,
                versions("1.4", "1.5", 40, StoreTexts.ALERTS_NEWS)));
        out.put(MobileApp.BROWSER, new StoreListing(StoreKind.INTERNET, 6, List.of(StoreNeed.WIFI),
                StoreTexts.BROWSER, versions("5.0", "5.1", 18, StoreTexts.BROWSER_NEWS)));
        out.put(MobileApp.CRYPTO_WALLET, new StoreListing(StoreKind.MONEY, 3, List.of(StoreNeed.WIFI),
                StoreTexts.WALLET, versions("1.2", "1.3", 36, StoreTexts.WALLET_NEWS)));
        out.put(MobileApp.MESSENGER, new StoreListing(StoreKind.TALK, 4, List.of(StoreNeed.WIFI),
                StoreTexts.MESSENGER, versions("2.0", "2.1", 30, StoreTexts.MESSENGER_NEWS)));
        out.put(MobileApp.CAMERA, new StoreListing(StoreKind.PICTURES, 2, List.of(StoreNeed.CAMERA),
                StoreTexts.CAMERA, versions("1.8", "1.9", 48, StoreTexts.CAMERA_NEWS)));
        out.put(MobileApp.GALLERY, new StoreListing(StoreKind.PICTURES, 2, List.of(), StoreTexts.GALLERY,
                versions("1.6", "1.7", 52, StoreTexts.GALLERY_NEWS)));
        out.put(MobileApp.MAPS, new StoreListing(StoreKind.TOOLS, 2, List.of(StoreNeed.PLACE), StoreTexts.MAPS,
                versions("2.1", "2.2", 20, StoreTexts.MAPS_NEWS)));
        out.put(MobileApp.PROSPECTING, new StoreListing(StoreKind.TOOLS, 2, List.of(StoreNeed.PLACE, StoreNeed.WIFI),
                StoreTexts.PROSPECTING, versions("1.2", "1.3", 28, StoreTexts.PROSPECTING_NEWS)));
        out.put(MobileApp.NOTES, new StoreListing(StoreKind.TOOLS, 1, List.of(), StoreTexts.NOTES,
                versions("1.1", "1.2", 44, StoreTexts.NOTES_NEWS)));
        out.put(MobileApp.MUSIC, new StoreListing(StoreKind.MUSIC, 3, List.of(), StoreTexts.PLAYER,
                versions("2.3", "2.4", 34, StoreTexts.PLAYER_NEWS)));
        out.put(MobileApp.SOUNDFOUNDRY, new StoreListing(StoreKind.MUSIC, 8, List.of(StoreNeed.WIFI),
                StoreTexts.SOUNDFOUNDRY, versions("4.1", "4.2", 26, StoreTexts.SOUNDFOUNDRY_NEWS)));
        out.put(MobileApp.FILES, new StoreListing(StoreKind.TOOLS, 1, List.of(), StoreTexts.FILES,
                versions("1.0", "1.1", 38, StoreTexts.FILES_NEWS)));
        out.put(MobileApp.CLOCK, new StoreListing(StoreKind.TOOLS, 1, List.of(), StoreTexts.CLOCK,
                versions("1.3", "1.4", 46, StoreTexts.CLOCK_NEWS)));
        out.put(MobileApp.CALCULATOR, new StoreListing(StoreKind.TOOLS, 1, List.of(), StoreTexts.CALCULATOR,
                versions("1.0", "1.1", 56, StoreTexts.CALCULATOR_NEWS)));
        out.put(MobileApp.WEATHER, new StoreListing(StoreKind.TOOLS, 2, List.of(StoreNeed.PLACE, StoreNeed.WIFI),
                StoreTexts.WEATHER, versions("1.5", "1.6", 32, StoreTexts.WEATHER_NEWS)));
        return Collections.unmodifiableMap(out);
    }

    /* The version every world starts with, and the one after it, out from {@code day} on. */
    private static List<Release> versions(final String first, final String second, final long day,
                                          final TextKey news) {
        return List.of(new Release(first, 0L, null), new Release(second, day, news));
    }

    /**
     * A version of an app.
     *
     * @param version its number
     * @param day     the day of the world it is out from
     * @param news    what is new in it, or null for the first, which all of it is
     */
    public record Release(String version, long day, @Nullable TextKey news) {
    }
}
