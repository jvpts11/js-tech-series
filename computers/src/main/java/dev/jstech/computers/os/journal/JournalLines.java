/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.journal;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's journal as a system of the Unix kind reads it out: a line for each thing, with when, on which computer
 * and by what, and the runs it is made of.
 */
@TextHolder
public final class JournalLines {

    private static final TextKey LINE = TextKey.of("jsc.journal.line", "%s %s %s: %s");
    private static final TextKey WHEN = TextKey.of("jsc.journal.when", "Day %s %s");
    /* What starts and stops the services under systemd, which is always the first process. */
    private static final String SYSTEMD = "systemd[1]";

    private JournalLines() {
    }

    /**
     * {@code entry} as a line of the log of the computer {@code host}.
     *
     * @param systemd whether that computer comes up under systemd, which speaks for the services too
     */
    public static Text line(final JournalEntry entry, final String host, final boolean systemd) {
        final boolean manager = entry.source() == JournalSource.SYSTEM || entry.source() == JournalSource.SERVICE;
        return LINE.with(when(entry), host, systemd && manager ? SYSTEMD : entry.tag(), entry.words());
    }

    /** When it was written, by the world's clock. */
    public static Text when(final JournalEntry entry) {
        return WHEN.with(entry.day(), entry.clock());
    }

    /** The runs those entries are of, oldest first. */
    public static List<Run> runs(final List<JournalEntry> entries) {
        final List<Run> out = new ArrayList<>();
        int from = 0;
        for (int i = 1; i <= entries.size(); i++) {
            if (i == entries.size() || entries.get(i).boot() != entries.get(from).boot()) {
                out.add(new Run(entries.get(from).boot(), entries.subList(from, i)));
                from = i;
            }
        }
        return out;
    }

    /**
     * What was written in one run of the machine, from the system coming up to its going down.
     *
     * @param boot    the run's number
     * @param entries its lines, oldest first and never none
     */
    public record Run(int boot, List<JournalEntry> entries) {

        public Run {
            entries = List.copyOf(entries);
        }

        /** The first line of the run. */
        public JournalEntry first() {
            return this.entries.getFirst();
        }

        /** The last line of the run. */
        public JournalEntry last() {
            return this.entries.getLast();
        }

        /** The line that says how the run ended, or null when none does. */
        @Nullable
        public JournalEntry end() {
            for (int i = this.entries.size() - 1; i >= 0; i--) {
                final JournalMark mark = this.entries.get(i).mark();
                if (mark == JournalMark.DOWN || mark == JournalMark.FELL) {
                    return this.entries.get(i);
                }
            }
            return null;
        }
    }
}
