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

/**
 * A neural processor card (computers/docs/design/ai.md), an AI Server's accelerator by its house, Doodle's TPX,
 * Amazone's Trainium, Midsoft's Maia: no shaders and no video outputs, its AI power declared from its INT8 TOPS, about
 * 250 tokens a tick each, on few watts. It generates and never trains.
 *
 * @param era      the era it belongs to
 * @param bus      the bus it plugs into
 * @param tops     its INT8 TOPS; a TPU's or a Trainium's FP8 TFLOPS are taken as such
 * @param memoryMb its memory, in MB
 * @param tdpWatts what it draws, in watts
 */
public record NpuCardSpec(Era era, PcieGeneration bus, int tops, int memoryMb, int tdpWatts)
        implements IExpansionCardSpec {

    public NpuCardSpec {
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(bus, "bus");
        if (tops <= 0) {
            throw new IllegalArgumentException("a neural processor card does some work; got " + tops + " TOPS");
        }
        if (memoryMb < 0 || tdpWatts < 0) {
            throw new IllegalArgumentException("memory and draw cannot be negative");
        }
    }

    @Override
    public ExpansionCardKind kind() {
        return ExpansionCardKind.NPU;
    }

    @Override
    public SlotWidth width() {
        return SlotWidth.X16;
    }

    @Override
    public boolean hasSpeed() {
        return true;
    }
}
