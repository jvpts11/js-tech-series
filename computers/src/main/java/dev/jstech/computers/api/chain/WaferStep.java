/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.chain;

import org.jetbrains.annotations.ApiStatus;

/** Where a wafer stands on its pass from machine to machine, by the machine it came out of. */
@ApiStatus.Experimental
public enum WaferStep {
    /** Out of the Lithography Station. */
    EXPOSED,
    /** Out of the Plasma Etcher. */
    ETCHED,
    /** Out of the Ion Implanter. */
    DOPED,
    /** Out of the Deposition Chamber, ready for the Packaging Line. */
    FINISHED
}
