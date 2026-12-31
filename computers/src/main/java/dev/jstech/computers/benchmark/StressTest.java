/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.List;

/**
 * A stress test as it goes: every core at work for minutes on end, the clock, the heat and the watts kept as it goes,
 * and each sum a core got wrong. It is told by the machine how far its settings are from the fastest clock its
 * processor holds: close to it, the weakest core slips now and then before the whole system does.
 */
public final class StressTest {

    private final int minutes;
    private final int cores;
    private final int weakest;
    private final int every;
    private final List<Integer> mhz = new ArrayList<>();
    private final List<Integer> celsius = new ArrayList<>();
    private final List<Integer> watts = new ArrayList<>();
    private final List<Event> events = new ArrayList<>();
    private int ticks;
    private int lowest = Integer.MAX_VALUE;
    private int slips;
    /** The least room to the fastest clock it holds, in hundredths, while it ran. */
    private int least = HOLDS_EASILY;
    private boolean slowed;

    /** How many ticks of the game a minute of its clock takes: a thousand an hour. */
    public static final double TICKS_A_MINUTE = 1_000.0 / 60.0;
    /** How many points each graph keeps. */
    public static final int POINTS = 120;
    /** The room to the fastest clock a processor holds, in hundredths, that no core slips with. */
    public static final int SAFE = 3;
    /** The room of a processor run as it was sold, which its maker saw to. */
    public static final int HOLDS_EASILY = 99;
    private static final int MOST_EVENTS = 40;
    private static final double A_SLIP = 0.06;
    private static final int PER_VOLT_STEP = 25;
    private static final double TENTH_OF_A_VOLT = 7.5;

    /** What happened. */
    public enum Kind implements IStableName {
        STARTED("started"),
        WRONG("wrong"),
        HELD("held"),
        SLOWED("slowed"),
        DONE("done"),
        FELL("fell"),
        STOPPED("stopped");

        private final String name;
        private static final StableNames<Kind> NAMES = StableNames.of(Kind.class);

        Kind(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return this.name;
        }

        /** The one sent under {@code name}, or the first for one none has. */
        public static Kind named(final String name) {
            return NAMES.byName(name, STARTED);
        }
    }

    /**
     * Something that happened.
     *
     * @param at     the world's time of day it was, in ticks
     * @param number the core, the minutes or the clock it is about
     */
    public record Event(long at, Kind kind, int number) {
    }

    /**
     * @param cores   how many cores work
     * @param weakest which of them is the weakest, from 0
     */
    public StressTest(final int minutes, final int cores, final int weakest, final long now) {
        this.minutes = minutes;
        this.cores = Math.max(1, cores);
        this.weakest = Math.floorMod(weakest, this.cores);
        this.every = Math.max(1, this.whole() / POINTS);
        this.happened(new Event(now, Kind.STARTED, this.cores));
    }

    /**
     * A tick of it.
     *
     * @param room  how far under the fastest clock its processor holds it is, in hundredths; below 0 past it
     * @param share the share of its clock its heat leaves it
     * @param luck  a number from 0 to 1, read once a minute
     * @return whether it is over
     */
    public boolean tick(final int clock, final int heat, final int power, final int room, final double share,
                        final double luck, final long now) {
        final int before = this.minutesDone();
        this.ticks++;
        final int running = (int) Math.round(clock * share);
        this.lowest = Math.min(this.lowest, running);
        this.least = Math.min(this.least, room);
        if (this.ticks % this.every == 0) {
            this.mhz.add(running);
            this.celsius.add(heat);
            this.watts.add(power);
        }
        if (share < 1.0 && !this.slowed) {
            this.slowed = true;
            this.happened(new Event(now, Kind.SLOWED, running));
        }
        if (this.minutesDone() > before && room < SAFE && luck < (SAFE - room) * A_SLIP) {
            this.slips++;
            this.happened(new Event(now, Kind.WRONG, this.weakest + 1));
            this.happened(new Event(now, Kind.HELD, this.weakest + 1));
        }
        if (this.ticks >= this.whole()) {
            this.happened(new Event(now, Kind.DONE, this.minutes));
            return true;
        }
        return false;
    }

    /** It ended before its time: stopped, or the system fell. */
    public void ends(final Kind how, final long now) {
        this.happened(new Event(now, how, this.minutesDone()));
    }

    private void happened(final Event event) {
        this.events.add(event);
        while (this.events.size() > MOST_EVENTS) {
            // How it began stays at the top.
            this.events.remove(1);
        }
    }

    private int whole() {
        return (int) Math.round(this.minutes * TICKS_A_MINUTE);
    }

    public int minutes() {
        return this.minutes;
    }

    public int minutesDone() {
        return this.ticks >= this.whole() ? this.minutes : (int) (this.ticks / TICKS_A_MINUTE);
    }

    public int cores() {
        return this.cores;
    }

    /** The core that slipped, from 0, or -1 while none has. */
    public int slipped() {
        return this.slips == 0 ? -1 : this.weakest;
    }

    public int slips() {
        return this.slips;
    }

    /** The slowest it ran, in megahertz, or 0 before it ran. */
    public int lowest() {
        return this.lowest == Integer.MAX_VALUE ? 0 : this.lowest;
    }

    /** The least room to the fastest clock it holds it had, in hundredths. */
    public int least() {
        return this.least;
    }

    public List<Integer> mhz() {
        return List.copyOf(this.mhz);
    }

    public List<Integer> celsius() {
        return List.copyOf(this.celsius);
    }

    public List<Integer> watts() {
        return List.copyOf(this.watts);
    }

    public List<Event> events() {
        return List.copyOf(this.events);
    }

    /** The voltage more that would give a processor with {@code room} left all it needs, in the firmware's steps. */
    public static int millivoltsFor(final int room) {
        return room >= SAFE ? 0 : (int) Math.ceil((SAFE - room) / TENTH_OF_A_VOLT * 100.0 / PER_VOLT_STEP)
                * PER_VOLT_STEP;
    }

    /** The clock less that would do the same, in hundredths. */
    public static int clockLess(final int room) {
        return Math.max(0, SAFE - room);
    }
}
