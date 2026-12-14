/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * A quantum processor module (computers/docs/design/quantum.md): a copper module of qubit chips set in the quantum
 * computer's chandelier. Every problem asks for some logical qubits and some gates; the error correction stays hidden
 * in those two numbers.
 *
 * @param era           the era it is made in
 * @param logicalQubits the logical qubits a problem may take
 * @param gateBudget    the gates a problem may run before its errors win
 * @param watts         what the module and its cold draw while it runs
 */
@ApiStatus.Experimental
public record QpuSpec(Era era, int logicalQubits, long gateBudget, int watts) {

    public QpuSpec {
        Objects.requireNonNull(era, "era");
        if (logicalQubits <= 0 || gateBudget <= 0 || watts < 0) {
            throw new IllegalArgumentException(
                    "a quantum processor has qubits and gates, and draws no less than nothing");
        }
    }
}
