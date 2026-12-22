/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of the portables' Clock, Calculator and Weather. */
@TextHolder
final class DailyTexts {

    static final TextKey ALARM = TextKey.of("jsc.mobile.clock.alarm", "Alarm");
    static final TextKey STOPWATCH = TextKey.of("jsc.mobile.clock.stopwatch", "Stopwatch");
    static final TextKey TIMER = TextKey.of("jsc.mobile.clock.timer", "Timer");
    static final TextKey NO_ALARMS = TextKey.of("jsc.mobile.clock.no_alarms", "No alarms");
    static final TextKey GAMES_CLOCK = TextKey.of("jsc.mobile.clock.games_clock", "Alarms ring by the game's clock.");
    static final TextKey EVERY_DAY = TextKey.of("jsc.mobile.clock.every_day", "%s, every day");
    static final TextKey ONLY_EVERY_DAY = TextKey.of("jsc.mobile.clock.only_every_day", "Every day");
    static final TextKey ONCE = TextKey.of("jsc.mobile.clock.once", "Once");
    static final TextKey NEW_ALARM = TextKey.of("jsc.mobile.clock.new_alarm", "New alarm");
    static final TextKey EDIT_ALARM = TextKey.of("jsc.mobile.clock.edit_alarm", "Edit alarm");
    static final TextKey LABEL = TextKey.of("jsc.mobile.clock.label", "Label");
    static final TextKey REPEAT = TextKey.of("jsc.mobile.clock.repeat", "Repeat every day");
    static final TextKey SAVE = TextKey.of("jsc.mobile.clock.save", "Save");
    static final TextKey DELETE = TextKey.of("jsc.mobile.clock.delete", "Delete");
    static final TextKey ADD = TextKey.of("jsc.mobile.clock.add", "Add");
    static final TextKey START = TextKey.of("jsc.mobile.clock.start", "Start");
    static final TextKey STOP = TextKey.of("jsc.mobile.clock.stop", "Stop");
    static final TextKey LAP = TextKey.of("jsc.mobile.clock.lap", "Lap");
    static final TextKey RESET = TextKey.of("jsc.mobile.clock.reset", "Reset");
    static final TextKey PAUSE = TextKey.of("jsc.mobile.clock.pause", "Pause");
    static final TextKey RESUME = TextKey.of("jsc.mobile.clock.resume", "Resume");
    static final TextKey CANCEL = TextKey.of("jsc.mobile.clock.cancel", "Cancel");
    static final TextKey LAP_N = TextKey.of("jsc.mobile.clock.lap_n", "Lap %s");
    static final TextKey HOURS = TextKey.of("jsc.mobile.clock.hours", "h");
    static final TextKey MINUTES = TextKey.of("jsc.mobile.clock.minutes", "min");
    static final TextKey SECONDS = TextKey.of("jsc.mobile.clock.seconds", "s");
    static final TextKey AM = TextKey.of("jsc.mobile.clock.am", "AM");
    static final TextKey PM = TextKey.of("jsc.mobile.clock.pm", "PM");
    static final TextKey NOT_A_NUMBER = TextKey.of("jsc.mobile.calculator.not_a_number", "Error");
    static final TextKey SUNNY = TextKey.of("jsc.mobile.weather.sunny", "Sunny");
    static final TextKey CLEAR_NIGHT = TextKey.of("jsc.mobile.weather.clear_night", "Clear");
    static final TextKey RAIN = TextKey.of("jsc.mobile.weather.rain", "Rain");
    static final TextKey SNOW = TextKey.of("jsc.mobile.weather.snow", "Snow");
    static final TextKey STORM = TextKey.of("jsc.mobile.weather.storm", "Thunderstorm");
    static final TextKey DEGREES = TextKey.of("jsc.mobile.weather.degrees", "%s°");
    static final TextKey SOMEWHERE = TextKey.of("jsc.mobile.weather.somewhere", "Location is off");
    static final TextKey TODAY = TextKey.of("jsc.mobile.weather.today", "Today");
    static final TextKey DAY = TextKey.of("jsc.mobile.weather.day", "Day %s");
    static final TextKey SURE = TextKey.of("jsc.mobile.weather.sure", "%s%%");
    static final TextKey NO_NETWORK = TextKey.of("jsc.mobile.weather.no_network",
            "The days ahead come from a network's forecast: join its Wi-Fi.");
    static final TextKey HOURS_AHEAD = TextKey.of("jsc.mobile.weather.hours_ahead",
            "A few hours ahead: a supercomputer's weather job sees days.");
    static final TextKey WORKED_OUT_BY = TextKey.of("jsc.mobile.weather.worked_out_by", "Worked out by %s");
    static final TextKey ASKING = TextKey.of("jsc.mobile.weather.asking", "Looking at the sky");

    private DailyTexts() {
    }
}
