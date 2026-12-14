/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;

/**
 * A notebook's graphics (computers/docs/design/new-parts.md): on its processor's die or soldered on its board, so it
 * has no item, its power by the graphics cards' formula with an efficiency of its design's, calibrated on the
 * Haswell's HD 4600.
 *
 * @param name       its name: "Integra HD Graphics 4600"
 * @param year       the year it came out
 * @param era        the era that year is in
 * @param discrete   whether it is a chip of its own on the board rather than on the processor's die
 * @param units      its shader units, nothing where the catalogue sets the power by the rate it ran or by the growth
 *                   of the line
 * @param mhz        its clock, in megahertz
 * @param efficiency the work its design does a unit and a clock, as the catalogue rates it; nothing where its power
 *                   follows the growth of its line
 * @param memoryMb   its own video memory, nothing when it shares the notebook's
 * @param watts      what it draws
 * @param power      its graphics power, as a card's is reckoned
 * @param matrix     its matrix factor, by how far its units multiply matrices
 * @param aiPower    what it gives the AI: its power times its matrix factor
 */
public record MobileGraphics(String name, int year, Era era, boolean discrete, int units, int mhz, int efficiency,
                             int memoryMb, double watts, long power, int matrix, long aiPower) {

    public MobileGraphics {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(era, "era");
        if (units < 0 || mhz <= 0 || efficiency < 0 || memoryMb < 0) {
            throw new IllegalArgumentException(
                    name + ": graphics run at a clock, their units and work no less than none");
        }
        if (watts <= 0 || power <= 0 || matrix <= 0 || aiPower < 0) {
            throw new IllegalArgumentException(name + ": graphics draw something and have some power");
        }
    }
}
