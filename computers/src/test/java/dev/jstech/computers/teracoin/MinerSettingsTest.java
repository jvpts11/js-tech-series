/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinerSettingsTest {

    private static final long NOW = 1_000L;

    @Test
    void saved_keepsAMinerItsToolKeptGoingAsOneInTheBackground() {
        final MinerSettings miner = new MinerSettings();
        miner.toolRan(NOW);

        final MinerSettings loaded = loadedFrom(miner);

        assertTrue(loaded.background());
        assertTrue(loaded.running(NOW + MinerSettings.TOOL_HOLD * 10));
    }

    @Test
    void saved_keepsAMinerStoppedAtItsToolStopped() {
        final MinerSettings miner = new MinerSettings();
        miner.toolRan(NOW);
        miner.toolStopped();

        assertFalse(loadedFrom(miner).running(NOW));
    }

    @Test
    void running_letsGoOfAToolThatStoppedTicking() {
        final MinerSettings miner = new MinerSettings();
        miner.toolRan(NOW);

        assertTrue(miner.running(NOW + MinerSettings.TOOL_HOLD));
        assertFalse(miner.running(NOW + MinerSettings.TOOL_HOLD + 1));
        assertFalse(loadedFrom(miner).running(NOW));
    }

    @Test
    void saved_keepsABackgroundMinerMining() {
        final MinerSettings miner = new MinerSettings();
        miner.setBackground(true);

        assertTrue(loadedFrom(miner).running(NOW));
    }

    private static MinerSettings loadedFrom(final MinerSettings miner) {
        final MinerSettings loaded = new MinerSettings();
        loaded.restore(miner.saved());
        return loaded;
    }
}
