/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/**
 * Posted on the game's bus just before blocks are moved together, as a moving structure is made, set down or taken to
 * another dimension, while each still stands where it was: for a mod with work under way that is tied to where a
 * block stands, to finish it there first, as a file copy a machine is making.
 */
public final class StructureBlocksMovingEvent extends Event {

    private final ServerLevel level;
    private final Set<BlockPos> places;

    public StructureBlocksMovingEvent(final ServerLevel level, final Set<BlockPos> places) {
        this.level = level;
        this.places = Set.copyOf(places);
    }

    /** The level the blocks stand in now. */
    public ServerLevel level() {
        return level;
    }

    /** Where each block about to move stands now. */
    public Set<BlockPos> places() {
        return places;
    }
}
