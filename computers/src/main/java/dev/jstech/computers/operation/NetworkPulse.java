/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.core.time.GameCalendar;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * How a network and its machines did over the last game hour, a sample a second: how much of the orchestration was in
 * use, what crossed the network and of what sort, what its machines drew, and each machine's processor, memory and
 * traffic. The Mainframe keeps it for the Network Manager's first page and its Devices; it is measured whether or not
 * somebody looks, costs the same however busy the network is, and starts over with the world.
 */
public final class NetworkPulse {

    private final Map<String, Machine> machines = new HashMap<>();
    private final Map<Flow, Long> passing = new EnumMap<>(Flow.class);
    private final Map<String, Long> through = new HashMap<>();
    private final Map<String, Long> into = new HashMap<>();
    private final Map<Flow, Series> flows = new EnumMap<>(Flow.class);
    private final Series orchestration = new Series();
    private final Series watts = new Series();
    private double worked;
    private int ticksWorked;

    /** A sample every so many ticks, and how many are kept: the last game hour. */
    public static final int EVERY = 20;
    public static final int SAMPLES = GameCalendar.HOUR_TICKS / EVERY;
    /** The share of its processor a machine is said to be busy from, in percent. */
    public static final int BUSY = 90;
    private static final int WHOLE = 100;

    public NetworkPulse() {
        for (final Flow flow : Flow.values()) {
            this.flows.put(flow, new Series());
        }
    }

    /** What crosses a network, by the sort of work it was for. */
    public enum Flow {
        ITEMS, CRAFTING, FILES
    }

    /** {@code amount} items, or their weight in files, crossed the network for that sort of work. */
    public void passed(final Flow flow, final long amount) {
        if (amount > 0L) {
            this.passing.merge(flow, amount, Long::sum);
        }
    }

    /** {@code amount} items went into or out of the machine {@code id}. */
    public void through(final String id, final long amount) {
        if (amount > 0L) {
            this.through.merge(id, amount, Long::sum);
        }
    }

    /** That many of the items that went {@link #through} the machine {@code id} went into it; the rest came out. */
    public void into(final String id, final long amount) {
        if (amount > 0L) {
            this.into.merge(id, amount, Long::sum);
        }
    }

    /** The share of its queues' capacity the Mainframe gave out this tick, 0 to 1. */
    public void worked(final double share) {
        this.worked += share;
        this.ticksWorked++;
    }

    /**
     * Closes the second that ended at {@code now}: what crossed since the last one, and how each machine is. A machine
     * no longer among {@code readings} left the network and is forgotten.
     *
     * @param dayTime the time of the world's day, which a machine that went down is told to have gone down at
     */
    public void sample(final long now, final long dayTime, final int drawn, final List<Reading> readings) {
        this.orchestration.add(this.ticksWorked == 0 ? 0
                : (int) Math.round(WHOLE * this.worked / this.ticksWorked));
        this.worked = 0;
        this.ticksWorked = 0;
        this.watts.add(drawn);
        this.flows.forEach((flow, series) -> series.add(perTick(this.passing.getOrDefault(flow, 0L))));
        this.passing.clear();
        final Set<String> here = new HashSet<>();
        for (final Reading reading : readings) {
            here.add(reading.id());
            this.machines.computeIfAbsent(reading.id(), id -> new Machine()).take(reading, now, dayTime,
                    perTick(this.through.getOrDefault(reading.id(), 0L)),
                    perTick(this.into.getOrDefault(reading.id(), 0L)));
        }
        this.through.clear();
        this.into.clear();
        this.machines.keySet().retainAll(here);
    }

    /** The share of the orchestration in use, in percent, a value a second, oldest first. */
    public int[] orchestration() {
        return this.orchestration.values();
    }

    /** What the network's machines drew, in watts, oldest first. */
    public int[] watts() {
        return this.watts.values();
    }

    /** What crossed for that sort of work, in items a tick, oldest first. */
    public int[] flow(final Flow flow) {
        return this.flows.get(flow).values();
    }

    /** How the machine {@code id} did, or empty for one that is not on the network. */
    public Optional<Machine> machine(final String id) {
        return Optional.ofNullable(this.machines.get(id));
    }

    private static int perTick(final long amount) {
        return (int) Math.min(Integer.MAX_VALUE, Math.ceilDiv(amount, EVERY));
    }

    /**
     * How a machine is now.
     *
     * @param id     its short id
     * @param up     whether it is on and answers
     * @param cpu    its processor's share in use, in percent
     * @param memory its memory's share in use, in percent
     */
    public record Reading(String id, boolean up, int cpu, int memory) {
    }

    /** What is kept of one machine. */
    public static final class Machine {

        private final Series cpu = new Series();
        private final Series memory = new Series();
        private final Series traffic = new Series();
        private int intoNow;
        private long busySince = NEVER;
        private long downSince = NEVER;
        private boolean wasUp;

        /** Not so, for a time it has been so since. */
        public static final long NEVER = -1L;

        public int[] cpu() {
            return this.cpu.values();
        }

        public int[] memory() {
            return this.memory.values();
        }

        /** What went into and out of it, in items a tick, oldest first. */
        public int[] traffic() {
            return this.traffic.values();
        }

        public int cpuNow() {
            return this.cpu.last();
        }

        public int memoryNow() {
            return this.memory.last();
        }

        public int trafficNow() {
            return this.traffic.last();
        }

        /** What went into it alone, in items a tick, about the last second. */
        public int intoNow() {
            return this.intoNow;
        }

        /** Since which tick its processor has been at {@link NetworkPulse#BUSY} or over, or {@link #NEVER}. */
        public long busySince() {
            return this.busySince;
        }

        /** The time of the world's day it went down at, or {@link #NEVER} for one that is up or was never seen up. */
        public long downSince() {
            return this.downSince;
        }

        private void take(final Reading reading, final long now, final long dayTime, final int moved,
                          final int cameIn) {
            this.cpu.add(reading.up() ? reading.cpu() : 0);
            this.memory.add(reading.up() ? reading.memory() : 0);
            this.traffic.add(moved);
            this.intoNow = Math.min(moved, cameIn);
            if (reading.cpu() < BUSY || !reading.up()) {
                this.busySince = NEVER;
            } else if (this.busySince == NEVER) {
                this.busySince = now;
            }
            if (reading.up()) {
                this.downSince = NEVER;
            } else if (this.wasUp) {
                this.downSince = dayTime;
            }
            this.wasUp = reading.up();
        }
    }

    /* The last hour of one figure, written round and round. */
    private static final class Series {

        private final int[] kept = new int[SAMPLES];
        private int next;
        private int count;

        void add(final int value) {
            this.kept[this.next] = value;
            this.next = (this.next + 1) % SAMPLES;
            this.count = Math.min(SAMPLES, this.count + 1);
        }

        int last() {
            return this.count == 0 ? 0 : this.kept[(this.next + SAMPLES - 1) % SAMPLES];
        }

        /* Oldest first, only as many as were taken. */
        int[] values() {
            if (this.count < SAMPLES) {
                return Arrays.copyOf(this.kept, this.count);
            }
            final int[] out = new int[SAMPLES];
            System.arraycopy(this.kept, this.next, out, 0, SAMPLES - this.next);
            System.arraycopy(this.kept, 0, out, SAMPLES - this.next, this.next);
            return out;
        }
    }
}
