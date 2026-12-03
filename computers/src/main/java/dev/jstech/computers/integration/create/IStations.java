/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * What a Station Monitor asks of Create's trains, naming nothing of Create's: a report of the station it stands
 * against, and the few things it does to a train. Create's side answers once Create is met; without it nothing is
 * there and nothing is done.
 */
public interface IStations {

    /** Nothing: no station, and every train left alone. */
    IStations NONE = new IStations() {
        @Override
        public StationReport report(final ServerLevel level, final BlockPos station) {
            return StationReport.EMPTY;
        }

        @Override
        public boolean pause(final ServerLevel level, final BlockPos station, final UUID train, final boolean paused) {
            return false;
        }

        @Override
        public boolean send(final ServerLevel level, final BlockPos station, final UUID train) {
            return false;
        }

        @Override
        public boolean setDestination(final ServerLevel level, final UUID train, final int entry,
                                      final String station) {
            return false;
        }

        @Override
        public boolean edit(final ServerPlayer player, final UUID train) {
            return false;
        }
    };

    /** What stands at the Train Station at {@code station} and what stops there; empty when it is no station. */
    StationReport report(ServerLevel level, BlockPos station);

    /**
     * Keeps the train {@code train} at the platform of the station at {@code station}, or lets it go again, while it
     * stands there waiting: whether it did. A train not standing there is left alone.
     */
    boolean pause(ServerLevel level, BlockPos station, UUID train, boolean paused);

    /** Sends the train standing at the platform of {@code station} on now, its waiting done: whether it did. */
    boolean send(ServerLevel level, BlockPos station, UUID train);

    /**
     * Sends the train {@code train} to {@code station} at the entry {@code entry} of its schedule, when that entry is
     * a journey: whether it did.
     */
    boolean setDestination(ServerLevel level, UUID train, int entry, String station);

    /**
     * Opens the schedule of {@code train} in Create's own editor for {@code player}, who must have an empty hand to
     * hold it while editing; what they change goes back to the train as the editor closes. Whether it opened.
     */
    boolean edit(ServerPlayer player, UUID train);
}
