/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.os.IOsHost;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Whether a machine wants more accelerators for AI work (computers/docs/design/ai.md): one with models loaded in its
 * memory serves INFERs, and a rack's Accelerator Pool lends it its idle cards.
 */
public final class NeuralDemand {

    private NeuralDemand() {
    }

    /** Whether {@code machine} serves models now: it is on and has models loaded. */
    public static boolean serving(@Nullable final Level level, @Nullable final IOsHost machine) {
        if (!(level instanceof ServerLevel server) || machine == null || machine.nodeUuid() == null
                || !machine.isRunning()) {
            return false;
        }
        return !NeuralState.of(server.getServer()).loaded(machine.nodeUuid()).isEmpty();
    }

    /**
     * Whether {@code machine} has a trained forecasting model loaded: the Predictive Cache then gets more of the items
     * that will be asked for right, and stages them sooner.
     */
    public static boolean forecasting(@Nullable final Level level, @Nullable final IOsHost machine) {
        if (!(level instanceof ServerLevel server) || machine == null || machine.nodeUuid() == null) {
            return false;
        }
        for (final NeuralState.Loaded loaded : NeuralState.of(server.getServer()).loaded(machine.nodeUuid())) {
            if (loaded.model().architecture().forecasts() && loaded.model().trained()) {
                return true;
            }
        }
        return false;
    }
}
