/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Keeps a machine at full load in a GameTest (computers/docs/design/temperature.md), as programs using all its
 * processors would: every tick it is said to work all it can, so it draws, and heats by, all of its parts' watts. A
 * machine left alone works at rest and draws only its parts' resting share.
 */
public final class TestComputerLoad {

    private TestComputerLoad() {
    }

    /** Keeps {@code computer} working all it can for the rest of the test. */
    public static void full(final GameTestHelper helper, final AbstractComputerBlockEntity computer) {
        helper.onEachTick(() -> computer.reportLoad(1.0));
    }

    /** Keeps every server mounted in {@code rack} working all it can for the rest of the test. */
    public static void full(final GameTestHelper helper, final ServerRackBlockEntity rack) {
        helper.onEachTick(() -> {
            for (int slot = 0; slot < ServerRackBlockEntity.CAPACITY_U; slot++) {
                if (rack.buildIn(slot) != null) {
                    rack.reportLoad(slot, 1.0);
                }
            }
        });
    }
}
