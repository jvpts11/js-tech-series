/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.service.ServiceReport;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * What the systems' service tools share in how they show a service (computers/docs/design/internet.md): how long it has
 * stood where it stands, the memory it holds, the ports it listens on, and finding it by the name typed.
 */
final class ServiceShows {

    private static final long TICKS_PER_SECOND = 20L;
    private static final long SECONDS_PER_MINUTE = 60L;
    private static final long SECONDS_PER_HOUR = 3600L;

    private ServiceShows() {
    }

    /** A span of ticks as systemd writes one: {@code 12s}, {@code 3min 4s}, {@code 2h 5min}. */
    static String span(final long ticks) {
        final long seconds = Math.max(0L, ticks / TICKS_PER_SECOND);
        if (seconds < SECONDS_PER_MINUTE) {
            return seconds + "s";
        }
        if (seconds < SECONDS_PER_HOUR) {
            return seconds / SECONDS_PER_MINUTE + "min " + seconds % SECONDS_PER_MINUTE + "s";
        }
        return seconds / SECONDS_PER_HOUR + "h " + seconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE + "min";
    }

    /** Megabytes as systemd writes them: {@code 96.0M}. */
    static String memory(final int mb) {
        return String.format(Locale.ROOT, "%.1fM", (double) mb);
    }

    /** The ports a service listens on as the BSDs' scripts say them: {@code :80 and :443}. */
    static String ports(final List<Integer> ports) {
        final List<String> shown = new ArrayList<>();
        for (final int port : ports) {
            shown.add(":" + port);
        }
        if (shown.size() <= 1) {
            return String.join("", shown);
        }
        return String.join(", ", shown.subList(0, shown.size() - 1)) + " and " + shown.getLast();
    }

    /** The service of that name on the machine, with or without a suffix the tool lets be typed; null for none. */
    @Nullable
    static ServiceReport find(final ICliComputer computer, final String typed, final String suffix) {
        final String name = !suffix.isEmpty() && typed.endsWith(suffix)
                ? typed.substring(0, typed.length() - suffix.length()) : typed;
        return computer.serviceReport(name);
    }

    /** The same, the system's files read again first when it is not there: a unit written since they were last read. */
    @Nullable
    static ServiceReport findFresh(final ICliComputer computer, final String typed, final String suffix) {
        final ServiceReport found = find(computer, typed, suffix);
        if (found != null) {
            return found;
        }
        computer.reloadServices();
        return find(computer, typed, suffix);
    }

    /**
     * Says why the service {@code name} did not start, under the line that says it did not: the last line of its
     * journal, which the start wrote. The systems with no journal to look at have nowhere else to say it.
     */
    static void why(final CliContext ctx, final String name) {
        final ServiceReport after = ctx.computer().serviceReport(name);
        if (after != null && !after.journal().isEmpty()) {
            ctx.out().line(after.journal().getLast());
        }
    }
}
