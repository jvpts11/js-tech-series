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
 * Immutable specification of a RAM module: a desk's DIMM, or a notebook's SO-DIMM, which only a notebook takes.
 */
@ApiStatus.Experimental
public record RamSpec(Era era,
                      RamGeneration generation,
                      long bufferItems,
                      int tdpWatts,
                      RamForm form) {

    public RamSpec {
        Objects.requireNonNull(era, "era must not be null");
        Objects.requireNonNull(generation, "generation must not be null");
        Objects.requireNonNull(form, "form must not be null");
        if (bufferItems < 0) {
            throw new IllegalArgumentException("bufferItems must be >= 0; got " + bufferItems);
        }
        if (tdpWatts < 0) {
            throw new IllegalArgumentException("tdpWatts must be >= 0; got " + tdpWatts);
        }
    }

    /** A desk's module, a DIMM. */
    public RamSpec(final Era era, final RamGeneration generation, final long bufferItems, final int tdpWatts) {
        this(era, generation, bufferItems, tdpWatts, RamForm.DIMM);
    }

    /** Ticks a virtual thread parks for this module's staging latency. Delegates to {@link RamGeneration#latencyTicks()}. */
    public int latencyTicks() {
        return generation.latencyTicks();
    }
}
