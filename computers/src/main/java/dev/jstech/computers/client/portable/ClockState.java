/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.PortableTimes;

/**
 * Where the Clock of one portable is on its player's game (computers/docs/design/wireless.md): the page open, the
 * alarm being written, and how long the timer is set for before it starts.
 */
public final class ClockState implements IMobileTyping {

    private Page page = Page.ALARMS;
    /* The alarm being written: its number, NEW for one not kept yet, NONE for none; when, what for, daily or not. */
    private int editing = NONE;
    private int minute;
    private String label = "";
    private boolean daily;
    private boolean naming;
    private int hours;
    private int minutes = 5;
    private int seconds;

    /** No alarm being written, and one not kept yet. */
    public static final int NONE = -2;
    public static final int NEW = -1;
    private static final int MINUTES_AN_HOUR = 60;
    private static final int MOST_HOURS = 23;
    private static final int TICKS_A_SECOND = 20;
    private static final int SECONDS_AN_HOUR = 3_600;
    /* Seven in the morning, which a new alarm starts at. */
    private static final int MORNING = 7 * MINUTES_AN_HOUR;

    /** The page open. */
    public Page page() {
        return page;
    }

    /** Opens {@code to}. */
    public void page(final Page to) {
        page = to;
        close();
    }

    /** The number of the alarm being written, {@link #NEW} for one not kept yet, or {@link #NONE}. */
    public int editing() {
        return editing;
    }

    /** Writes a new alarm. */
    public void add() {
        editing = NEW;
        minute = MORNING;
        label = "";
        daily = true;
        naming = false;
    }

    /** Writes {@code alarm} anew. */
    public void edit(final PortableTimes.Alarm alarm) {
        editing = alarm.number();
        minute = alarm.minute();
        label = alarm.label();
        daily = alarm.daily();
        naming = false;
    }

    /** Writes no alarm any more. */
    public void close() {
        editing = NONE;
        naming = false;
    }

    /** The minute of the day the alarm being written rings at. */
    public int minute() {
        return minute;
    }

    /** Moves it by {@code hoursBy} and {@code minutesBy}, each round its own dial. */
    public void turn(final int hoursBy, final int minutesBy) {
        final int hour = Math.floorMod(minute / MINUTES_AN_HOUR + hoursBy, MOST_HOURS + 1);
        minute = hour * MINUTES_AN_HOUR + Math.floorMod(minute % MINUTES_AN_HOUR + minutesBy, MINUTES_AN_HOUR);
    }

    /** What it is for. */
    public String label() {
        return label;
    }

    /** Whether the label takes the letters. */
    public boolean naming() {
        return naming;
    }

    /** Has the label take the letters. */
    public void name() {
        naming = true;
    }

    /** Whether it rings every day. */
    public boolean daily() {
        return daily;
    }

    /** Has it ring every day, or once. */
    public void toggleDaily() {
        daily = !daily;
    }

    /** The alarm as the server is told it: its minute, then a one for one that rings every day. */
    public String written() {
        return minute + " " + (daily ? 1 : 0);
    }

    /** The timer's hours, before it starts. */
    public int hours() {
        return hours;
    }

    /** Its minutes. */
    public int minutes() {
        return minutes;
    }

    /** Its seconds. */
    public int seconds() {
        return seconds;
    }

    /** Turns the timer's dials, each round its own. */
    public void turnTimer(final int hoursBy, final int minutesBy, final int secondsBy) {
        hours = Math.floorMod(hours + hoursBy, MOST_HOURS + 1);
        minutes = Math.floorMod(minutes + minutesBy, MINUTES_AN_HOUR);
        seconds = Math.floorMod(seconds + secondsBy, MINUTES_AN_HOUR);
    }

    /** How long the timer is set for, in ticks. */
    public long timerTicks() {
        return (long) (hours * SECONDS_AN_HOUR + minutes * MINUTES_AN_HOUR + seconds) * TICKS_A_SECOND;
    }

    @Override
    public boolean type(final char letter) {
        if (!naming || letter < ' ') {
            return naming;
        }
        if (label.length() < PortableTimes.MOST_LABEL) {
            label += letter;
        }
        return true;
    }

    @Override
    public boolean erase() {
        if (!naming || label.isEmpty()) {
            return false;
        }
        label = label.substring(0, label.length() - 1);
        return true;
    }

    @Override
    public boolean enter() {
        final boolean was = naming;
        naming = false;
        return was;
    }

    @Override
    public boolean back() {
        if (editing == NONE) {
            return false;
        }
        close();
        return true;
    }

    /** The Clock's pages. */
    public enum Page {
        ALARMS,
        STOPWATCH,
        TIMER
    }
}
