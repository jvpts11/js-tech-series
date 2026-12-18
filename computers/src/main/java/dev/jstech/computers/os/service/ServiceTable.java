/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextTags;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The programs a system runs as services (computers/docs/design/internet.md), kept with the system on its disk as its
 * unit files are: what each one is, where it stands in this run, and the last lines its journal holds. A system
 * installed over it starts with none.
 */
public final class ServiceTable {

    private final Map<String, ServiceUnit> units = new LinkedHashMap<>();
    private final Map<String, ServiceRun> runs = new LinkedHashMap<>();
    private final Map<String, Deque<Text>> journals = new LinkedHashMap<>();

    /** The most services one system keeps. */
    public static final int MOST_SERVICES = 32;
    /** The journal lines kept for each, the latest. */
    public static final int JOURNAL_LINES = 6;
    private static final String KEY = "Services";
    private static final String NAME = "Name";
    private static final String DESCRIPTION = "Description";
    private static final String PATH = "Path";
    private static final String ARGS = "Args";
    private static final String RESTART = "Restart";
    private static final String RESTART_TICKS = "RestartTicks";
    private static final String STARTUP = "Startup";
    private static final String MEMORY_MAX = "MemoryMax";
    private static final String STATE = "State";
    private static final String PID = "Pid";
    private static final String SINCE = "Since";
    private static final String DUE = "Due";
    private static final String STARTS = "Starts";
    private static final String RESTARTS = "Restarts";
    private static final String JOURNAL = "Journal";

    /** Every service, in the order they were put in. */
    public List<ServiceUnit> units() {
        return List.copyOf(units.values());
    }

    /** That service, or null when there is none of that name. */
    @Nullable
    public ServiceUnit unit(final String name) {
        return units.get(name);
    }

    /** Where that service stands, down when it was never started. */
    public ServiceRun run(final String name) {
        return runs.getOrDefault(name, ServiceRun.DOWN);
    }

    /** Its journal's last lines, oldest first. */
    public List<Text> journal(final String name) {
        final Deque<Text> lines = journals.get(name);
        return lines == null ? List.of() : List.copyOf(lines);
    }

    /** Whether the system has no services. */
    public boolean isEmpty() {
        return units.isEmpty();
    }

    /**
     * Whether a service runs, or waits to be started again: the only ones a tick of the machine's has anything to do
     * with, so a system whose services are all down costs a tick nothing.
     */
    public boolean watched() {
        for (final ServiceRun run : runs.values()) {
            if (run.active() || run.state() == ServiceRun.State.WAITING) {
                return true;
            }
        }
        return false;
    }

    /**
     * Every service, in the order they were put in, without a copy: for a pass that sets where they stand and writes
     * their journals, but puts none in nor takes any out.
     */
    public Collection<ServiceUnit> unitsInPlace() {
        return Collections.unmodifiableCollection(units.values());
    }

    /**
     * Puts that service in, or in place of the one of its name; false when the table is full.
     */
    public boolean put(final ServiceUnit unit) {
        if (!units.containsKey(unit.name()) && units.size() >= MOST_SERVICES) {
            return false;
        }
        units.put(unit.name(), unit);
        return true;
    }

    /** Takes that service out, with where it stood and its journal. */
    public void remove(final String name) {
        units.remove(name);
        runs.remove(name);
        journals.remove(name);
    }

    /** Sets where that service stands. */
    public void setRun(final String name, final ServiceRun run) {
        if (units.containsKey(name)) {
            runs.put(name, run);
        }
    }

    /** Writes a line in that service's journal, dropping its oldest past the lines kept. */
    public void log(final String name, final Text line) {
        if (!units.containsKey(name)) {
            return;
        }
        final Deque<Text> lines = journals.computeIfAbsent(name, n -> new ArrayDeque<>());
        lines.addLast(line);
        while (lines.size() > JOURNAL_LINES) {
            lines.removeFirst();
        }
    }

    /** Writes the table into a system's saved state. */
    public void save(final CompoundTag tag) {
        if (units.isEmpty()) {
            return;
        }
        final ListTag list = new ListTag();
        for (final ServiceUnit unit : units.values()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, unit.name());
            one.putString(DESCRIPTION, unit.description());
            one.putString(PATH, unit.path());
            one.put(ARGS, strings(unit.args()));
            one.putString(RESTART, unit.restart().id());
            one.putInt(RESTART_TICKS, unit.restartTicks());
            one.putString(STARTUP, unit.startup().id());
            one.putInt(MEMORY_MAX, unit.memoryMaxMb());
            final ServiceRun run = run(unit.name());
            one.putString(STATE, run.state().id());
            one.putInt(PID, run.pid());
            one.putLong(SINCE, run.since());
            one.putLong(DUE, run.due());
            one.putLongArray(STARTS, run.starts().stream().mapToLong(Long::longValue).toArray());
            one.putInt(RESTARTS, run.restarts());
            one.put(JOURNAL, TextTags.writeAll(journal(unit.name())));
            list.add(one);
        }
        tag.put(KEY, list);
    }

    /** Reads the table back from a system's saved state; what a save leaves out comes back empty. */
    public void load(final CompoundTag tag) {
        units.clear();
        runs.clear();
        journals.clear();
        for (final Tag entry : tag.getList(KEY, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            final String name = one.getString(NAME);
            if (!ServiceUnit.validName(name)) {
                continue;
            }
            final ServiceUnit unit = new ServiceUnit(name, one.getString(DESCRIPTION), one.getString(PATH),
                    readStrings(one.getList(ARGS, Tag.TAG_STRING)),
                    ServiceUnit.Restart.byId(one.getString(RESTART)).orElse(ServiceUnit.Restart.NO),
                    one.getInt(RESTART_TICKS),
                    ServiceUnit.Startup.byId(one.getString(STARTUP)).orElse(ServiceUnit.Startup.MANUAL),
                    one.getInt(MEMORY_MAX));
            units.put(name, unit);
            final List<Long> starts = new ArrayList<>();
            for (final long tick : one.getLongArray(STARTS)) {
                starts.add(tick);
            }
            runs.put(name, new ServiceRun(ServiceRun.State.byId(one.getString(STATE)).orElse(ServiceRun.State.INACTIVE),
                    one.getInt(PID), one.getLong(SINCE), one.getLong(DUE), starts, one.getInt(RESTARTS)));
            final Deque<Text> lines = new ArrayDeque<>(TextTags.readAll(one.getList(JOURNAL, Tag.TAG_COMPOUND)));
            if (!lines.isEmpty()) {
                journals.put(name, lines);
            }
        }
    }

    private static ListTag strings(final List<String> values) {
        final ListTag list = new ListTag();
        for (final String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    private static List<String> readStrings(final ListTag list) {
        final List<String> out = new ArrayList<>();
        for (final Tag entry : list) {
            out.add(entry.getAsString());
        }
        return out;
    }
}
