/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

import java.util.ArrayList;
import java.util.List;

/**
 * The menu a machine stops at on its way up: everything it could boot, and which of them it will boot if nobody
 * says otherwise.
 *
 * <p>Every entry is a disk that really carries a system, named the way the system that draws this menu names its
 * disks, plus a way into the firmware on the machines whose firmware can be reached that way. A machine with one
 * system still shows it, because the menu is also how a player finds out that the other disk is there.
 */
@TextHolder
public record BootMenu(BootManager manager, Text title, List<Entry> entries, int defaultIndex,
                       int countdownTicks) {

    /** How many entries a menu may hold: more disks than any machine here has, plus the firmware. */
    public static final int MOST_ENTRIES = 12;

    /** A disk slot that is not a disk at all: the way into the firmware's own setup. */
    public static final int FIRMWARE = -1;

    /** Another that is no disk: starting the machine over, which the managers that offer it list among the rest. */
    public static final int RESTART = -2;

    /** Nothing to choose between. */
    public static final BootMenu NONE = new BootMenu(BootManager.NONE, Text.EMPTY, List.of(), 0, 0);

    /** The loader's count under its menu, with the seconds left put in, and what it says once a key stopped it. */
    public static final TextKey AUTOBOOT =
            TextKey.of("jsc.boot.menu.autoboot", "Autoboot in %s seconds. [Space] to pause");
    public static final TextKey AUTOBOOT_PAUSED = TextKey.of("jsc.boot.menu.autoboot_paused",
            "Autoboot paused. Press [Enter] to boot or a number to choose.");

    public BootMenu {
        manager = manager == null ? BootManager.NONE : manager;
        title = title == null ? Text.EMPTY : title;
        final List<Entry> all = entries == null ? List.of() : entries;
        final Entry chosen = defaultIndex >= 0 && defaultIndex < all.size() ? all.get(defaultIndex) : null;
        entries = List.copyOf(kept(all));
        // The entry chosen keeps being chosen where the list was cut round it; the first when it was cut away.
        final int at = chosen == null ? defaultIndex : Math.max(0, entries.indexOf(chosen));
        defaultIndex = entries.isEmpty() ? 0 : Math.max(0, Math.min(at, entries.size() - 1));
        countdownTicks = Math.max(0, countdownTicks);
    }

    /** Whether there is a menu to show at all. */
    public boolean isEmpty() {
        return this.entries.isEmpty();
    }

    /** The seconds still on the clock, for the line that counts them down. */
    public int secondsLeft(final int ticksLeft) {
        return Math.max(0, (ticksLeft + 19) / 20);
    }

    /*
     * The entries a menu holds, as many as it may: past that the systems make room, the ways into the setup and the
     * restart, which come last, staying.
     */
    private static List<Entry> kept(final List<Entry> all) {
        if (all.size() <= MOST_ENTRIES) {
            return all;
        }
        int others = 0;
        for (final Entry entry : all) {
            if (entry.slot() < 0) {
                others++;
            }
        }
        int room = Math.max(0, MOST_ENTRIES - others);
        final List<Entry> out = new ArrayList<>(MOST_ENTRIES);
        for (final Entry entry : all) {
            if (entry.slot() < 0 ? out.size() < MOST_ENTRIES : room-- > 0) {
                out.add(entry);
            }
        }
        return out;
    }

    /**
     * One thing the menu can boot.
     *
     * <p>A disk carries several systems, so an entry has to say which of them it is: two entries can sit on the
     * same disk and booting one of them is not booting the other.
     *
     * @param label     what the menu calls it
     * @param slot      the disk it sits on, or {@link #FIRMWARE} for the way into the setup
     * @param osId      the system on that disk, empty for the way into the setup
     * @param partition the partition of that disk the system is on, or 0 for the one the disk has open
     * @param against   how it is not as the one at the top, for the generations of one system: the sign of each thing and
     *                  what it is, a few lines
     */
    public record Entry(Text label, int slot, String osId, int partition, List<String> against) {

        /** The most lines that say how it is not as another. */
        public static final int MOST_AGAINST = 4;

        public Entry {
            label = label == null ? Text.EMPTY : label;
            osId = osId == null ? "" : osId;
            against = against == null ? List.of()
                    : List.copyOf(against.subList(0, Math.min(MOST_AGAINST, against.size())));
        }

        /** An entry that is a system of its own, not one of several of the same. */
        public Entry(final Text label, final int slot, final String osId, final int partition) {
            this(label, slot, osId, partition, List.of());
        }

        /** An entry for what the disk has open, or one that boots nothing. */
        public Entry(final Text label, final int slot, final String osId) {
            this(label, slot, osId, 0);
        }

        /** Whether this entry opens the firmware rather than booting anything. */
        public boolean isFirmware() {
            return this.slot == FIRMWARE;
        }

        /** Whether this entry starts the machine over rather than booting anything. */
        public boolean isRestart() {
            return this.slot == RESTART;
        }
    }

    /** Builds one up as the machine looks over its disks. */
    public static final class Builder {

        private final BootManager manager;
        private final List<Entry> entries = new ArrayList<>();
        private int defaultIndex;
        private Text title;

        /** A menu of that manager's, which is who decides how it is drawn and what it is headed with. */
        public Builder(final BootManager manager) {
            this.manager = manager;
            this.title = manager.title();
        }

        /** Heads the menu with that rather than the manager's own words: what OpenBSD's boot probed of the machine. */
        public Builder title(final Text heading) {
            this.title = heading;
            return this;
        }

        public Builder entry(final Text label, final int slot, final String osId) {
            this.entries.add(new Entry(label, slot, osId));
            return this;
        }

        /** A system on partition {@code partition} of the disk in {@code slot}. */
        public Builder entry(final Text label, final int slot, final String osId, final int partition) {
            this.entries.add(new Entry(label, slot, osId, partition));
            return this;
        }

        /** One of several generations of the system open in the disk in {@code slot}, told against the newest. */
        public Builder generation(final Text label, final int slot, final String osId, final List<String> against) {
            this.entries.add(new Entry(label, slot, osId, 0, against));
            return this;
        }

        /** The way into the setup, which boots nothing and so names no system. */
        public Builder firmware(final Text label) {
            this.entries.add(new Entry(label, FIRMWARE, ""));
            return this;
        }

        /** Starting the machine over, for a manager that lists it. */
        public Builder restart(final Text label) {
            this.entries.add(new Entry(label, RESTART, ""));
            return this;
        }

        /** Marks the entry added last as the one that boots when nobody chooses. */
        public Builder defaultsToLast() {
            this.defaultIndex = Math.max(0, this.entries.size() - 1);
            return this;
        }

        public BootMenu build(final int countdownTicks) {
            return new BootMenu(this.manager, this.title, this.entries, this.defaultIndex, countdownTicks);
        }
    }
}
