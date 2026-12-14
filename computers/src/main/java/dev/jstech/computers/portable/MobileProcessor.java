/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;

/**
 * A notebook's processor (computers/docs/design/new-parts.md): soldered on its board, so it has no item, and counted at
 * its base clock, as a notebook keeps it.
 *
 * @param name             its name, a house's and a model's: "Integra Centro c5 4300U"
 * @param year             the year it came out
 * @param era              the era that year is in
 * @param isa              the instruction set it runs
 * @param performanceCores its performance cores
 * @param efficiencyCores  its efficiency cores, none on most
 * @param smt              whether its performance cores run two threads each
 * @param mhz              its performance cores' base clock, in megahertz
 * @param efficiencyMhz    its efficiency cores' clock, nothing when it has none
 * @param design           its performance cores' design, as the catalogue names it: "HASWELL"
 * @param efficiencyDesign its efficiency cores' design, empty when it has none
 * @param watts            what it draws
 * @param capacity         the items a tick it orchestrates, by the desktop processors' formula
 * @param graphics         the graphics on its die, empty when it has none
 * @param npuTops          its neural processor's trillions of operations a second, nothing when it has none
 * @param aiPower          what its neural processor gives the AI, nothing when it has none
 */
public record MobileProcessor(String name, int year, Era era, IsaSpec isa, int performanceCores, int efficiencyCores,
                              boolean smt, int mhz, int efficiencyMhz, String design, String efficiencyDesign,
                              double watts, long capacity, String graphics, double npuTops, long aiPower) {

    public MobileProcessor {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(isa, "isa");
        Objects.requireNonNull(design, "design");
        Objects.requireNonNull(efficiencyDesign, "efficiencyDesign");
        Objects.requireNonNull(graphics, "graphics");
        if (performanceCores <= 0 || mhz <= 0 || capacity <= 0) {
            throw new IllegalArgumentException(name + ": a processor has cores, a clock and does some work");
        }
        if (efficiencyCores < 0 || (efficiencyCores > 0) != (efficiencyMhz > 0)
                || (efficiencyCores > 0) == efficiencyDesign.isEmpty()) {
            throw new IllegalArgumentException(name + ": efficiency cores come with their clock and design");
        }
        if (watts <= 0 || npuTops < 0 || aiPower < 0) {
            throw new IllegalArgumentException(name + ": a processor draws something and gives no less than nothing");
        }
    }
}
