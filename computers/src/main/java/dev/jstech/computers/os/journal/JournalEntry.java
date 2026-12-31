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
import java.util.Locale;

/**
 * One line of a machine's journal.
 *
 * @param at     the world's day time it was written at
 * @param boot   the run of the machine it belongs to, counted from the first one written down
 * @param level  how much it matters
 * @param source what wrote it
 * @param mark   what it says of the run itself, if anything
 * @param unit   the service or the program it is about, empty for the machine itself
 * @param words  what it says
 */
public record JournalEntry(long at, int boot, EventLevel level, JournalSource source, JournalMark mark, String unit,
                           Text words) {

    private static final int TICKS_PER_DAY = 24_000;
    private static final int TICKS_PER_HOUR = 1_000;
    /* The world's day begins at six in the morning. */
    private static final int DAWN = 6;

    /** The world's day it was written on, the first being day zero as on every clock of the machines. */
    public long day() {
        return this.at / TICKS_PER_DAY;
    }

    /** The hour it was written at by the world's clock, {@code 14:03}. */
    public String clock() {
        final long minutes = this.at % TICKS_PER_DAY * 60L / TICKS_PER_HOUR + DAWN * 60L;
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60L % 24L, minutes % 60L);
    }

    /** What wrote it, as a log of the Unix kind names it: the service itself, or the part of the system. */
    public String tag() {
        return this.source == JournalSource.SERVICE && !this.unit.isEmpty() ? this.unit : this.source.tag();
    }
}
