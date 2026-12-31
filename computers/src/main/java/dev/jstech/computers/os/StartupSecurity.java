/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/**
 * How strictly a machine with a Quince chip starts (computers/docs/design/quince.md), as its recovery's Startup Security
 * Utility sets it: only the newest of Quince's systems, any of Quince's, or anything at all.
 */
public enum StartupSecurity implements IStableId {
    /** Only what Quince made, and only the newest there is: how a new machine comes. */
    FULL(0),
    /** Older systems of Quince's too. */
    REDUCED(1),
    /** Anything, Linux and a player's own system among it. */
    NONE(2);

    private static final StableIds<StartupSecurity> IDS = StableIds.of(StartupSecurity.class);

    private final int id;

    StartupSecurity(final int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return id;
    }

    /**
     * Whether it starts a system.
     *
     * @param quinces whether the system is one of Quince's
     * @param newest  whether it is the newest of them
     */
    public boolean starts(final boolean quinces, final boolean newest) {
        return switch (this) {
            case FULL -> quinces && newest;
            case REDUCED -> quinces;
            case NONE -> true;
        };
    }

    /** The one that declares {@code id}; an id none declares starts anything. */
    public static StartupSecurity byId(final int id) {
        return IDS.byId(id, NONE);
    }
}
