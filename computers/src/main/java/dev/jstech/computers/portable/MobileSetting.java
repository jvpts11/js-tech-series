/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's settings keep as a number (computers/docs/design/wireless.md): a switch, 0 or 1, or an amount
 * between two ends. Each is on the systems whose real one had it in its year, and a device that never changed one goes
 * by its default.
 *
 * <p>Pure: no part of the game.
 */
public enum MobileSetting implements IStableName {

    /** Whether it joins the Wi-Fi networks it knows. */
    WIFI("wifi", 0, 1, 1),
    /** How bright the screen is, in hundredths; brighter spends more battery. */
    BRIGHTNESS("brightness", 0, 100, 50),
    /** Light words on dark pages, from the systems of 2019. */
    DARK_MODE("dark_mode", 0, 1, 0),
    /** The size of the words: smaller, as it comes, larger. */
    TEXT_SIZE("text_size", 0, 2, 1),
    BOLD_TEXT("bold_text", 0, 1, 0),
    /** The number of the gallery's picture behind the home and the lock, or 0 for the maker's own. */
    WALLPAPER("wallpaper", 0, Integer.MAX_VALUE, 0),
    /** Whether taking it in hand lights its lock; without it the glass stays dark until it is held up. */
    RAISE_TO_WAKE("raise_to_wake", 0, 1, 1),
    /** Whether an alert is heard. */
    ALERT_SOUNDS("alert_sounds", 0, 1, 1),
    /** Whether typing on it clicks. */
    KEY_CLICKS("key_clicks", 0, 1, 1),
    /** How loud its speaker is, in hundredths. */
    VOLUME("volume", 0, 100, 70),
    /** Spends less: a dimmer screen, no motion, no background work of the apps. */
    LOW_POWER("low_power", 0, 1, 0),
    /** Whether its apps may learn where it is, each asking first. */
    LOCATION("location", 0, 1, 1),
    /** Whether the clock counts to twenty-four rather than to twelve twice. */
    HOURS_24("hours_24", 0, 1, 1),
    /** Whether a picture or a video turns the device on its side. */
    ROTATE("rotate", 0, 1, 1),
    /** Whether its Developer options are on. */
    DEVELOPER("developer", 0, 1, 0),
    /** Whether it takes apps from Virtual Studio over the Wi-Fi, once Developer options are on. */
    FROM_STUDIO("from_studio", 0, 1, 1),
    /** Whether it installs a package opened from its files, once Developer options are on. */
    UNKNOWN_APPS("unknown_apps", 0, 1, 0),
    /** Whether each touch shows on its screen. */
    SHOW_TOUCHES("show_touches", 0, 1, 0),
    /** Whether it never locks while it charges. */
    STAY_AWAKE("stay_awake", 0, 1, 0),
    /** Whether how hard its processor works is written over its screen. */
    SHOW_CPU("show_cpu", 0, 1, 0);

    private final String serializedName;
    private final int least;
    private final int most;
    private final int factory;

    private static final StableNames<MobileSetting> NAMES = StableNames.of(MobileSetting.class);
    /* The years the real systems brought dark mode, raising to wake and saving power in. */
    private static final int DARK_SINCE = 2019;
    private static final int WAKES_SINCE = 2017;
    private static final int SAVES_SINCE = 2014;
    private static final int SIZES_SINCE = 2013;

    MobileSetting(final String serializedName, final int least, final int most, final int factory) {
        this.serializedName = serializedName;
        this.least = least;
        this.most = most;
        this.factory = factory;
    }

    /** The setting of that serialized name, or null when none is. */
    @Nullable
    public static MobileSetting byName(@Nullable final String name) {
        return NAMES.find(name);
    }

    /** What it is on a device that never changed it. */
    public int factory() {
        return factory;
    }

    /** {@code value} brought between its two ends. */
    public int within(final long value) {
        return (int) Math.max(least, Math.min(most, value));
    }

    /** Whether it is a switch, on or off. */
    public boolean isSwitch() {
        return least == 0 && most == 1;
    }

    /** Whether a device of {@code model} has it. */
    public boolean on(final PortableModel model) {
        final MobileSystem system = model.system();
        final MobileFamily family = system.family();
        return switch (this) {
            case WIFI, BRIGHTNESS, ALERT_SOUNDS, KEY_CLICKS, VOLUME, HOURS_24 -> true;
            case DARK_MODE -> system.year() >= DARK_SINCE;
            case TEXT_SIZE -> family == MobileFamily.FRAMES_POCKET || system.year() >= SIZES_SINCE;
            case BOLD_TEXT -> family == MobileFamily.QOS && system.year() >= SIZES_SINCE;
            case WALLPAPER, LOCATION, ROTATE -> model.kind().hasCameraAndGps();
            case RAISE_TO_WAKE -> system.year() >= WAKES_SINCE;
            case LOW_POWER -> system.year() >= SAVES_SINCE;
            case DEVELOPER, FROM_STUDIO -> family == MobileFamily.DROIDIX
                    || family == MobileFamily.QOS && system.year() >= SIZES_SINCE;
            case UNKNOWN_APPS, SHOW_TOUCHES, STAY_AWAKE, SHOW_CPU -> family == MobileFamily.DROIDIX;
        };
    }

    @Override
    public String serializedName() {
        return serializedName;
    }
}
