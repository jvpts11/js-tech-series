/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.journal;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/** What part of a machine wrote a line of its journal. Saved by its id. */
public enum JournalSource implements IStableId {

    /** The kernel: what the hardware did, and the memory. */
    KERNEL(0, "kernel"),
    /** What starts and stops the system. */
    SYSTEM(1, "init"),
    /** A service, named on the line. */
    SERVICE(2, "service"),
    /** Who came in over the network. */
    LOGIN(3, "sshd"),
    /** The programs put on the system and taken off it. */
    PACKAGES(4, "packages");

    private static final StableIds<JournalSource> IDS = StableIds.of(JournalSource.class);

    private final int id;
    private final String tag;

    JournalSource(final int id, final String tag) {
        this.id = id;
        this.tag = tag;
    }

    /** The source that declares {@code id}; an id none declares reads as the system. */
    public static JournalSource byId(final int id) {
        return IDS.byId(id, SYSTEM);
    }

    @Override
    public int id() {
        return this.id;
    }

    /** What a log of the Unix kind names it on its lines, where the system has no word of its own for it. */
    public String tag() {
        return this.tag;
    }
}
