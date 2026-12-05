/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import java.util.OptionalLong;
import net.minecraft.server.level.ServerLevel;

/**
 * A block a long-distance line passes through to another run of it while the two are joined: two Portable
 * Computational Interfaces docked carry the line at the back of one on along the line at the back of the other, so the
 * WAN Gateway Computers at the two far ends meet as if one run were laid between them.
 */
public interface ILinePassage {

    /**
     * The cable the line goes on along beyond this block, as the grid numbers it, when the run's cable {@code wire}
     * comes into it from behind; empty when the line goes no further.
     */
    OptionalLong passesOn(ServerLevel level, long wire);
}
