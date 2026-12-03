/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.core.jstechseries.network.ConnectivityIndex;
import dev.jstech.core.jstechseries.network.DataLink;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;

/**
 * A long-distance line run from a port of one WAN Gateway Computer to a port of another, as seen from the first.
 *
 * @param near     the origin of the gateway it is seen from
 * @param nearPort that gateway's port, 1 to 4
 * @param far      the origin of the gateway at the other end
 * @param farPort  that gateway's port
 * @param line     the cable the run is laid with: the line and its era
 * @param legs     one cable of each run the line is laid along, as the grid numbers them: the one plugged into the near
 *                 port first, then one beyond each pair of docked interfaces it crosses
 */
public record WanLink(BlockPos near, int nearPort, BlockPos far, int farPort, DataLink line, List<Long> legs) {

    public WanLink {
        Objects.requireNonNull(near, "near");
        Objects.requireNonNull(far, "far");
        Objects.requireNonNull(line, "line");
        legs = List.copyOf(legs);
    }

    /** Whether the line is longer than its cable reaches: its runs counted together, as if they were one. */
    public boolean tooLong(final ConnectivityIndex index) {
        long length = 0L;
        for (final long leg : legs) {
            length += index.runLength(leg);
        }
        return line.range() > 0 && length > line.range();
    }
}
