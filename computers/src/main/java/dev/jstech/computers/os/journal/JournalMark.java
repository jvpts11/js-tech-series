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

/** What a line of a machine's journal says of the run it is in, for what counts the runs. Saved by its id. */
public enum JournalMark implements IStableId {

    /** Nothing of the run itself. */
    NONE(0),
    /** The system is up: the run begins. */
    UP(1),
    /** The system was shut down or started over: the run ends well. */
    DOWN(2),
    /** The run ended with no shutdown. */
    FELL(3);

    private static final StableIds<JournalMark> IDS = StableIds.of(JournalMark.class);

    private final int id;

    JournalMark(final int id) {
        this.id = id;
    }

    /** The mark that declares {@code id}; an id none declares says nothing of the run. */
    public static JournalMark byId(final int id) {
        return IDS.byId(id, NONE);
    }

    @Override
    public int id() {
        return this.id;
    }
}
