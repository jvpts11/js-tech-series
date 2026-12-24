/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;

/** A problem handed to a quantum computer, by whoever waits for its answer. */
public interface IQuantumWork {

    /** What it asks of the processor. */
    QuantumProblem problem();

    /** How much of it another processor, or the same one before, did already, from 0 to 1. */
    default double begun() {
        return 0.0;
    }

    /** The processor of {@code by} is done with it. */
    void solved(QuantumComputerBlockEntity by);
}
