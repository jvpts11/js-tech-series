/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * What a portable's Clock keeps on the device (computers/docs/design/wireless.md): its alarms, which ring by the
 * world's clock; its timer, which counts down in seconds of the server running; and its stopwatch, which counts up in
 * them, with its laps.
 */
public final class PortableTimes {

    private final List<Alarm> alarms = new ArrayList<>();
    private int nextAlarm = 1;
    /* The world's time the alarms were last looked at, or -1 before the first look. */
    private long lookedAt = -1L;
    /* The timer: how long it was set for, the game time it ends at while it runs, what is left while it is paused. */
    private long timerSet;
    private long timerEnds;
    private long timerLeft;
    /* The stopwatch: the game time it was started at while it runs, and what it counted before that. */
    private long startedAt = -1L;
    private long counted;
    private final List<Long> laps = new ArrayList<>();

    /** The most alarms a device keeps. */
    public static final int MOST_ALARMS = 12;
    /** The longest an alarm's label runs. */
    public static final int MOST_LABEL = 32;
    /** The most laps a stopwatch keeps, the oldest going first. */
    public static final int MOST_LAPS = 20;
    /** The minutes of a day. */
    public static final int MINUTES_A_DAY = 1_440;
    /** The longest a timer runs, in ticks: a day of the server running. */
    public static final long LONGEST_TIMER = 24L * 60L * 60L * 20L;

    private static final long TICKS_A_DAY = 24_000L;
    /* The world's day starts at six in the morning. */
    private static final int DAWN_MINUTE = 360;

    /**
     * An alarm.
     *
     * @param number the number it is known by on its device
     * @param minute the minute of the day it rings at, counted from midnight
     * @param label  what it is for
     * @param daily  whether it rings every day; one that does not turns itself off once it has rung
     * @param on     whether it rings at all
     */
    public record Alarm(int number, int minute, String label, boolean daily, boolean on) {

        public Alarm {
            minute = Math.floorMod(minute, MINUTES_A_DAY);
            label = TextBounds.clip(label, MOST_LABEL);
        }

        /** The same alarm, turned on or off. */
        public Alarm turned(final boolean to) {
            return new Alarm(number, minute, label, daily, to);
        }
    }

    /** The Clock read back from what {@link #written} wrote, as the player's game is told it. */
    public static PortableTimes read(final CompoundTag tag) {
        final PortableTimes out = new PortableTimes();
        out.load(tag);
        return out;
    }

    /** The Clock, written. */
    public CompoundTag written() {
        final CompoundTag tag = new CompoundTag();
        save(tag);
        return tag;
    }

    /** The alarms, by the time of the day they ring at. */
    public List<Alarm> alarms() {
        return Collections.unmodifiableList(alarms);
    }

    /** How long the timer was set for, in ticks; 0 before it ever was. */
    public long timerSet() {
        return timerSet;
    }

    /** What is left of the timer at the game time {@code now}, in ticks; 0 when it is not running nor paused. */
    public long timerLeft(final long now) {
        return timerEnds > 0L ? Math.max(0L, timerEnds - now) : timerLeft;
    }

    /** The game time the timer ends at, or 0 while it does not run. */
    public long timerEnds() {
        return timerEnds;
    }

    /** The game time the stopwatch was started at, or -1 while it stands still. */
    public long startedAt() {
        return startedAt;
    }

    /** What the stopwatch had counted when it was last started or stopped, in ticks. */
    public long counted() {
        return counted;
    }

    /** What the stopwatch shows at the game time {@code now}, in ticks. */
    public long stopwatch(final long now) {
        return startedAt < 0L ? counted : counted + Math.max(0L, now - startedAt);
    }

    /** Its laps, in ticks from its start, the last first. */
    public List<Long> laps() {
        return Collections.unmodifiableList(laps);
    }

    /** The minute of the day the world's time {@code dayTime} is, counted from midnight. */
    public static int minuteOf(final long dayTime) {
        return (int) ((DAWN_MINUTE + Math.floorMod(dayTime, TICKS_A_DAY) * MINUTES_A_DAY / TICKS_A_DAY)
                % MINUTES_A_DAY);
    }

    /**
     * Writes the alarm numbered {@code number}, or a new one for a number none has; false when the device holds as
     * many as it can.
     */
    boolean set(final int number, final int minute, final String label, final boolean daily) {
        final boolean kept = alarms.removeIf(alarm -> alarm.number() == number);
        if (!kept && alarms.size() >= MOST_ALARMS) {
            return false;
        }
        alarms.add(new Alarm(kept ? number : nextAlarm++, minute, label, daily, true));
        alarms.sort(Comparator.comparingInt(Alarm::minute).thenComparingInt(Alarm::number));
        return true;
    }

    /** Turns the alarm numbered {@code number} on or off; false when there is none. */
    boolean turn(final int number, final boolean on) {
        for (int i = 0; i < alarms.size(); i++) {
            if (alarms.get(i).number() == number) {
                alarms.set(i, alarms.get(i).turned(on));
                return true;
            }
        }
        return false;
    }

    /** Deletes the alarm numbered {@code number}; false when there is none. */
    boolean delete(final int number) {
        return alarms.removeIf(alarm -> alarm.number() == number);
    }

    /**
     * The alarms whose time came since they were last looked at, now that the world's time is {@code dayTime}: those
     * a night slept through went past too, each once. One that rings a single time is turned off.
     */
    List<Alarm> ringing(final long dayTime) {
        final long since = lookedAt;
        lookedAt = dayTime;
        final List<Alarm> out = new ArrayList<>();
        if (since < 0L || dayTime <= since) {
            return out;
        }
        final long passed = Math.min(TICKS_A_DAY, dayTime - since);
        for (final Alarm alarm : List.copyOf(alarms)) {
            // How far into the time that passed the alarm falls, counted from the last look.
            final long at = Math.floorMod((long) (alarm.minute() - DAWN_MINUTE) * TICKS_A_DAY / MINUTES_A_DAY - since,
                    TICKS_A_DAY);
            if (alarm.on() && at > 0L && at <= passed) {
                out.add(alarm);
                if (!alarm.daily()) {
                    turn(alarm.number(), false);
                }
            }
        }
        return out;
    }

    /** Starts the timer for {@code ticks} at the game time {@code now}. */
    void startTimer(final long ticks, final long now) {
        timerSet = Math.max(20L, Math.min(LONGEST_TIMER, ticks));
        timerEnds = now + timerSet;
        timerLeft = 0L;
    }

    /** Pauses the timer running, or lets the paused one run on, at {@code now}; false when there is neither. */
    boolean pauseTimer(final long now) {
        if (timerEnds > 0L) {
            timerLeft = Math.max(1L, timerEnds - now);
            timerEnds = 0L;
            return true;
        }
        if (timerLeft > 0L) {
            timerEnds = now + timerLeft;
            timerLeft = 0L;
            return true;
        }
        return false;
    }

    /** Cancels the timer; false when there was none. */
    boolean cancelTimer() {
        final boolean was = timerEnds > 0L || timerLeft > 0L;
        timerEnds = 0L;
        timerLeft = 0L;
        return was;
    }

    /** Whether the timer has just run out at {@code now}: true once. */
    boolean timerRanOut(final long now) {
        if (timerEnds <= 0L || now < timerEnds) {
            return false;
        }
        timerEnds = 0L;
        return true;
    }

    /** Starts the stopwatch at {@code now}, or stops it. */
    void toggleStopwatch(final long now) {
        if (startedAt < 0L) {
            startedAt = now;
        } else {
            counted = stopwatch(now);
            startedAt = -1L;
        }
    }

    /** Marks a lap while the stopwatch runs; standing still, it goes back to nought. */
    void lap(final long now) {
        if (startedAt < 0L) {
            counted = 0L;
            laps.clear();
            return;
        }
        laps.addFirst(stopwatch(now));
        while (laps.size() > MOST_LAPS) {
            laps.removeLast();
        }
    }

    void reset() {
        load(new CompoundTag());
    }

    void load(final CompoundTag tag) {
        alarms.clear();
        for (final Tag one : tag.getList("Alarms", Tag.TAG_COMPOUND)) {
            final CompoundTag row = (CompoundTag) one;
            if (alarms.size() < MOST_ALARMS) {
                alarms.add(new Alarm(row.getInt("Number"), row.getInt("Minute"), row.getString("Label"),
                        row.getBoolean("Daily"), row.getBoolean("On")));
            }
        }
        nextAlarm = Math.max(1, tag.getInt("NextAlarm"));
        lookedAt = tag.contains("LookedAt") ? tag.getLong("LookedAt") : -1L;
        timerSet = tag.getLong("TimerSet");
        timerEnds = tag.getLong("TimerEnds");
        timerLeft = tag.getLong("TimerLeft");
        startedAt = tag.contains("StartedAt") ? tag.getLong("StartedAt") : -1L;
        counted = tag.getLong("Counted");
        laps.clear();
        for (final long lap : tag.getLongArray("Laps")) {
            if (laps.size() < MOST_LAPS) {
                laps.add(lap);
            }
        }
    }

    void save(final CompoundTag tag) {
        final ListTag rows = new ListTag();
        for (final Alarm alarm : alarms) {
            final CompoundTag row = new CompoundTag();
            row.putInt("Number", alarm.number());
            row.putInt("Minute", alarm.minute());
            row.putString("Label", alarm.label());
            row.putBoolean("Daily", alarm.daily());
            row.putBoolean("On", alarm.on());
            rows.add(row);
        }
        tag.put("Alarms", rows);
        tag.putInt("NextAlarm", nextAlarm);
        tag.putLong("LookedAt", lookedAt);
        tag.putLong("TimerSet", timerSet);
        tag.putLong("TimerEnds", timerEnds);
        tag.putLong("TimerLeft", timerLeft);
        tag.putLong("StartedAt", startedAt);
        tag.putLong("Counted", counted);
        tag.putLongArray("Laps", laps);
    }
}
