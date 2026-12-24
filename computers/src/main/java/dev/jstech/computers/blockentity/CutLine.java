/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

/**
 * A line as a UPS sees it while its battery is tested (computers/docs/design/power.md): gone, and what its store holds
 * left alone, so the battery carries the whole load; what the battery gives still reaches the load through the store.
 *
 * @param line the line itself
 */
record CutLine(IUpsLine line) implements IUpsLine {

    @Override
    public long stored() {
        return 0L;
    }

    @Override
    public boolean fed() {
        return false;
    }

    @Override
    public boolean canRun(final double watts) {
        return false;
    }

    /*
     * The battery is spent whether or not the store has room for what it gives: a store the grid keeps full would
     * otherwise carry the load itself, and the battery would pass a test it was never put to.
     */
    @Override
    public long fromBattery(final long joules) {
        line.fromBattery(joules);
        return joules;
    }

    @Override
    public long spareForCharging(final long most, final double watts) {
        return 0L;
    }
}
