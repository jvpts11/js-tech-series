/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.power;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What a UPS is called on where it stands and what it holds, wherever it is read: its block, a rack's screen and the
 * battery a system shows.
 *
 * <p>Pure: no game types.
 */
@TextHolder
public final class UpsTexts {

    /** Where the power comes from. */
    public static final TextKey ON_LINE = TextKey.of("jsc.ups.on_line", "On line");
    public static final TextKey ON_BATTERY = TextKey.of("jsc.ups.on_battery", "On battery");
    public static final TextKey BYPASS = TextKey.of("jsc.ups.bypass", "Bypass");
    /** Why a UPS in bypass protects nothing. */
    public static final TextKey BYPASS_WHY = TextKey.of("jsc.ups.bypass_why",
            "The load is more than it carries: it runs straight from the line, unprotected");
    /** How full the battery is, and how long it lasts at the load. */
    public static final TextKey BATTERY = TextKey.of("jsc.ups.battery", "Battery: %s%%");
    public static final TextKey BATTERY_LASTS = TextKey.of("jsc.ups.battery_lasts", "Battery: %s%%, about %s min");
    /** What a UPS holds and the most it carries. */
    public static final TextKey HOLDS = TextKey.of("jsc.ups.holds", "Holds %s, carries %s");
    /** The battery under a system's notice: how full, how long it lasts, and when the system shuts itself down. */
    public static final TextKey PERCENT = TextKey.of("jsc.ups.percent", "%s%%");
    public static final TextKey MINUTES_LEFT = TextKey.of("jsc.ups.minutes_left", "about %s min left");
    public static final TextKey PERCENT_MINUTES_LEFT = TextKey.of("jsc.ups.percent_minutes_left",
            "%s%%, about %s min left");
    public static final TextKey SHUTS_DOWN = TextKey.of("jsc.ups.shuts_down", "Shuts down at 10%%");
    /** The battery in a system's notification area, under the cursor: where the power comes from, and how full. */
    public static final TextKey TIP = TextKey.of("jsc.ups.tip", "%s: %s%%");

    /** Its window: where the power goes, what comes in and out, and the computers it carries. */
    public static final TextKey NO_POWER = TextKey.of("jsc.ups.no_power", "No power");
    public static final TextKey LINE = TextKey.of("jsc.ups.line", "LINE");
    public static final TextKey UPS = TextKey.of("jsc.ups.ups", "UPS");
    public static final TextKey LOAD = TextKey.of("jsc.ups.load", "LOAD");
    public static final TextKey LOAD_OF = TextKey.of("jsc.ups.load_of", "%s / %s W");
    public static final TextKey WATTS = TextKey.of("jsc.ups.watts", "%s W");
    public static final TextKey RUNTIME = TextKey.of("jsc.ups.runtime", "RUNTIME");
    public static final TextKey MINUTES = TextKey.of("jsc.ups.minutes", "%s min");
    public static final TextKey NOTHING = TextKey.of("jsc.ups.nothing", "--");
    public static final TextKey INPUT = TextKey.of("jsc.ups.input", "INPUT");
    public static final TextKey CHARGING = TextKey.of("jsc.ups.charging", "CHARGING");
    public static final TextKey FULL = TextKey.of("jsc.ups.full", "Full");
    public static final TextKey PROTECTS = TextKey.of("jsc.ups.protects", "PROTECTS");
    public static final TextKey PROTECTS_NOTHING = TextKey.of("jsc.ups.protects_nothing",
            "Nothing: stand it against a computer");
    public static final TextKey LOAD_OFF = TextKey.of("jsc.ups.load_off", "Off");
    public static final TextKey AND_MORE = TextKey.of("jsc.ups.and_more", "and %s more");
    /** Its alarm's switch and its battery's test. */
    public static final TextKey ALARM = TextKey.of("jsc.ups.alarm", "ALARM");
    public static final TextKey ALARM_TIP = TextKey.of("jsc.ups.alarm_tip",
            "Whether it beeps while it runs on its battery");
    public static final TextKey TEST = TextKey.of("jsc.ups.test", "Test battery");
    public static final TextKey TESTING = TextKey.of("jsc.ups.testing", "Testing...");
    public static final TextKey TEST_PASSED = TextKey.of("jsc.ups.test_passed", "Passed");
    public static final TextKey TEST_FAILED = TextKey.of("jsc.ups.test_failed", "Failed");
    public static final TextKey TEST_TIP = TextKey.of("jsc.ups.test_tip",
            "Runs what it protects on the battery for five seconds, with the line there to take it back");

    private UpsTexts() {
    }

    /** Where the power comes from, as {@code mode} says it; nothing without a UPS. */
    public static Text mode(final UpsReading.Mode mode) {
        return switch (mode) {
            case NONE -> Text.EMPTY;
            case ON_LINE -> ON_LINE.text();
            case ON_BATTERY -> ON_BATTERY.text();
            case BYPASS -> BYPASS.text();
        };
    }

    /** How full the battery of {@code reading} is, and how long it lasts while it carries a load. */
    public static Text battery(final UpsReading reading) {
        return reading.minutesLeft() > 0L ? BATTERY_LASTS.with(reading.percent(), reading.minutesLeft())
                : BATTERY.with(reading.percent());
    }
}
