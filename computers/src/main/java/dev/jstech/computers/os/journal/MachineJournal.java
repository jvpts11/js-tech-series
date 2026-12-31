/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.journal;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextTags;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * What happened on a machine, kept with its system from one start to the next (computers/docs/design/computers.md):
 * each time it came up and how it went down, its services, its programs and who came in over the network. A run that
 * ends with nobody having shut the system down says so, with the reason, which is what a player reads after finding a
 * computer dark.
 *
 * <p>It keeps the latest lines only: the oldest make room, as a real journal of a set size does.
 */
public final class MachineJournal {

    private final Deque<JournalEntry> entries = new ArrayDeque<>();
    /* The run under way, or the last one there was. */
    private int boot;
    /* Whether the system is up and nothing has said yet how this run ends. */
    private boolean open;
    /* Whether the run before ended with no shutdown, which the next one begins by saying. */
    private boolean unclean;

    /** The most lines kept. */
    public static final int MOST = 400;
    private static final String KEY = "MachineJournal";
    private static final String BOOT = "Boot";
    private static final String OPEN = "Open";
    private static final String UNCLEAN = "Unclean";
    private static final String LINES = "Lines";
    private static final String AT = "At";
    private static final String LEVEL = "Level";
    private static final String SOURCE = "Source";
    private static final String MARK = "Mark";
    private static final String UNIT = "Unit";
    private static final String WORDS = "Words";

    /** Every line, oldest first. */
    public List<JournalEntry> entries() {
        return List.copyOf(this.entries);
    }

    /** Whether nothing was ever written in it. */
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    /** The run under way, or the last one there was, counted from the first written down. */
    public int boot() {
        return this.boot;
    }

    /** Whether the system is up, with nothing yet said of how the run ends. */
    public boolean open() {
        return this.open;
    }

    /** The system of the name {@code system} came up: a new run begins. */
    public void cameUp(final long at, final String system) {
        // One still open went dark with its disk out of the machine, so nothing could say so in it.
        final boolean cut = this.unclean || this.open;
        this.boot++;
        this.open = true;
        if (cut) {
            this.unclean = false;
            this.note(at, EventLevel.WARN, JournalSource.SYSTEM, "", JournalTexts.UNCLEAN.text());
        }
        this.add(at, EventLevel.INFO, JournalSource.SYSTEM, JournalMark.UP, "", JournalTexts.CAME_UP.with(system));
    }

    /** The system was told to go down, to start over or to stop: this run ends well. */
    public void goodbye(final long at, final boolean restarting) {
        if (this.open) {
            this.open = false;
            this.add(at, EventLevel.INFO, JournalSource.SYSTEM, JournalMark.DOWN, "",
                    (restarting ? JournalTexts.RESTARTING : JournalTexts.POWERING_DOWN).text());
        }
    }

    /**
     * The run ended with no shutdown, for the reason {@code why} gives. A system that was already up when it began to
     * keep a journal has no run written down yet, and its fall is written all the same.
     */
    public void fell(final long at, final Text why) {
        if (this.open || this.boot == 0) {
            this.open = false;
            this.unclean = true;
            this.add(at, EventLevel.ERROR, JournalSource.KERNEL, JournalMark.FELL, "", why);
        }
    }

    /** Writes a line of this run. */
    public void note(final long at, final EventLevel level, final JournalSource source, final String unit,
                     final Text words) {
        this.add(at, level, source, JournalMark.NONE, unit, words);
    }

    /** Starts it anew, for a system installed over the one it was kept with. */
    public void clear() {
        this.entries.clear();
        this.boot = 0;
        this.open = false;
        this.unclean = false;
    }

    /** Writes it into {@code tag}, under a key of its own. */
    public void save(final CompoundTag tag) {
        if (this.entries.isEmpty()) {
            return;
        }
        final ListTag lines = new ListTag();
        for (final JournalEntry entry : this.entries) {
            final CompoundTag one = new CompoundTag();
            one.putLong(AT, entry.at());
            one.putInt(BOOT, entry.boot());
            one.putByte(LEVEL, (byte) entry.level().id());
            one.putByte(SOURCE, (byte) entry.source().id());
            one.putByte(MARK, (byte) entry.mark().id());
            if (!entry.unit().isEmpty()) {
                one.putString(UNIT, entry.unit());
            }
            one.put(WORDS, TextTags.write(entry.words()));
            lines.add(one);
        }
        final CompoundTag kept = new CompoundTag();
        kept.putInt(BOOT, this.boot);
        kept.putBoolean(OPEN, this.open);
        kept.putBoolean(UNCLEAN, this.unclean);
        kept.put(LINES, lines);
        tag.put(KEY, kept);
    }

    /** Reads it back from {@code tag}; one that holds none leaves it empty. */
    public void load(final CompoundTag tag) {
        this.clear();
        final CompoundTag kept = tag.getCompound(KEY);
        this.boot = kept.getInt(BOOT);
        this.open = kept.getBoolean(OPEN);
        this.unclean = kept.getBoolean(UNCLEAN);
        final List<JournalEntry> read = new ArrayList<>();
        for (final Tag line : kept.getList(LINES, Tag.TAG_COMPOUND)) {
            if (line instanceof CompoundTag one) {
                read.add(new JournalEntry(one.getLong(AT), one.getInt(BOOT), EventLevel.byId(one.getByte(LEVEL)),
                        JournalSource.byId(one.getByte(SOURCE)), JournalMark.byId(one.getByte(MARK)),
                        one.getString(UNIT), TextTags.read(one.getCompound(WORDS))));
            }
        }
        read.stream().skip(Math.max(0, read.size() - MOST)).forEach(this.entries::addLast);
    }

    private void add(final long at, final EventLevel level, final JournalSource source, final JournalMark mark,
                     final String unit, final Text words) {
        this.entries.addLast(new JournalEntry(at, this.boot, level, source, mark, unit, words));
        while (this.entries.size() > MOST) {
            this.entries.removeFirst();
        }
    }
}
