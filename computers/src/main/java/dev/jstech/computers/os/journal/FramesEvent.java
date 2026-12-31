/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.journal;

import dev.jstech.computers.eventlog.EventLevel;

/**
 * A line of a machine's journal as the Frames file it: in which of their three logs, by what source, and with the
 * number each kind of event has always had there, which is what a player looks up.
 *
 * @param log    the log it is in
 * @param source what wrote it, by the name the Frames give it
 * @param id     the event's number
 */
public record FramesEvent(Log log, String source, int id) {

    private static final String EVENT_LOG = "EventLog";

    /** Where the Frames file {@code entry}. */
    public static FramesEvent of(final JournalEntry entry) {
        return switch (entry.source()) {
            case KERNEL -> entry.mark() == JournalMark.FELL ? new FramesEvent(Log.SYSTEM, "Kernel-Power", 41)
                    : new FramesEvent(Log.SYSTEM, "Resource-Exhaustion-Detector", 2004);
            case SYSTEM -> new FramesEvent(Log.SYSTEM, EVENT_LOG, switch (entry.mark()) {
                case UP -> 6005;
                case DOWN -> 6006;
                case NONE, FELL -> 6008;
            });
            case SERVICE -> new FramesEvent(Log.SYSTEM, "Service Control Manager",
                    entry.level() == EventLevel.ERROR ? 7031 : 7036);
            case LOGIN -> new FramesEvent(Log.SECURITY, "Security-Auditing", 4624);
            case PACKAGES -> new FramesEvent(Log.APPLICATION, "MsiInstaller", 1042);
        };
    }

    /** The logs of the Frames' Event Viewer, in the order it lists them. */
    public enum Log {
        APPLICATION, SECURITY, SYSTEM
    }
}
