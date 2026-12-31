/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import net.minecraft.server.level.ServerLevel;

/** A benchmark at work on a machine, which keeps the machine as busy as the real one would until it is over. */
interface IBenchWork {

    /** How hard the machine works for it now, from nothing to all it can. */
    double load();

    /** A tick of it, the machine up; whether that was the last. */
    boolean tick(AbstractComputerBlockEntity machine, ServerLevel level);

    /** It ended before its time: stopped by hand, or {@code fell} with the system. */
    default void ends(final boolean fell, final long now) {
    }

    /** How far it is, as its window shows it. */
    BenchJob state();
}
