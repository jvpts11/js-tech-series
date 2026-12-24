/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import org.jetbrains.annotations.ApiStatus;

/**
 * How a computer's processors are run against what their maker set (computers/docs/design/temperature.md,
 * "Overclocking"): the clock, in hundredths over or under theirs, and the voltage, in millivolts over or under theirs.
 * A faster clock does more work and makes more heat, and more voltage lets it hold a faster clock at the price of far
 * more heat, as watts go with the clock and with the square of the voltage. Whether a clock holds depends on the chip,
 * on that voltage and on how cold it is kept, so the last few hundred megahertz of a real record are won with liquid
 * nitrogen. All of it is arithmetic, with nothing of the game.
 *
 * @param clock      the clock, in hundredths over the processor's own; negative for one run slower
 * @param millivolts the voltage, over the processor's own; negative for one run on less
 */
@ApiStatus.Experimental
public record Overclock(int clock, int millivolts) {

    /** A processor run as it was sold. */
    public static final Overclock STOCK = new Overclock(0, 0);
    /** The clock's step in the firmware, in hundredths, and the voltage's, in millivolts. */
    public static final int CLOCK_STEP = 1;
    public static final int VOLT_STEP = 25;
    /** The slowest a processor is set to, in hundredths under its own clock. */
    public static final int LEAST_CLOCK = -50;
    /** The fastest one is set to: an unlocked processor's, and a locked one's, whose bus alone can be pushed. */
    public static final int MOST_UNLOCKED = 120;
    public static final int MOST_LOCKED = 5;
    /** The least and the most the voltage is moved. */
    public static final int LEAST_VOLTS = -150;
    public static final int MOST_VOLTS = 600;
    /** How far past what holds a processor still starts, in hundredths: past this the machine does not come up. */
    public static final int STARTS_WITHIN = 8;
    /** A processor's own voltage, in millivolts, whichever it is: what the watts are reckoned from. */
    public static final int STOCK_MILLIVOLTS = 1_250;
    /* How much faster a clock each hundred millivolts holds, and each ten degrees under sixty, in hundredths. */
    private static final double A_TENTH_OF_A_VOLT = 7.5;
    private static final double TEN_DEGREES = 1.4;
    private static final double WARM = 60.0;
    /* What a chip sold at the bottom of its line holds over the others: it is the same die, sold slow. */
    private static final int BOTTOM_OF_THE_LINE = 15;

    public Overclock {
        clock = Math.clamp(clock, LEAST_CLOCK, MOST_UNLOCKED);
        millivolts = Math.clamp(millivolts, LEAST_VOLTS, MOST_VOLTS);
    }

    /** Whether the processor runs as it was sold. */
    public boolean stock() {
        return this.clock == 0 && this.millivolts == 0;
    }

    /** The same settings with the clock no faster than a processor that is {@code unlocked} or not is set to. */
    public Overclock within(final boolean unlocked) {
        final int most = unlocked ? MOST_UNLOCKED : MOST_LOCKED;
        return this.clock <= most ? this : new Overclock(most, this.millivolts);
    }

    /** {@code cpu} run so: its clocks, its efficiency cores' too, and the watts it then makes. */
    public CpuSpec of(final CpuSpec cpu) {
        return stock() ? cpu : cpu.running(this.clock, watts(cpu.tdpWatts()));
    }

    /** What a processor of {@code watts} makes run so: with the clock, and with the square of the voltage. */
    public int watts(final int watts) {
        final double volts = (STOCK_MILLIVOLTS + this.millivolts) / (double) STOCK_MILLIVOLTS;
        return (int) Math.round(watts * (100 + this.clock) / 100.0 * volts * volts);
    }

    /**
     * The fastest clock a processor of {@code era} holds at this voltage and {@code celsius}, in hundredths over its
     * own; {@code cheapest} is one of the bottom of its maker's line. The later the chip, the less its maker left.
     */
    public int holds(final Era era, final boolean cheapest, final double celsius) {
        final double cold = (WARM - Math.max(celsius, -196.0)) / 10.0 * TEN_DEGREES;
        final double volted = this.millivolts / 100.0 * A_TENTH_OF_A_VOLT;
        return (int) Math.floor(left(era) + (cheapest ? BOTTOM_OF_THE_LINE : 0) + cold + volted);
    }

    /** How the machine takes it: it holds, it crashes now and then, or it never comes up. */
    public Verdict verdict(final Era era, final boolean cheapest, final double celsius) {
        final int over = this.clock - holds(era, cheapest, celsius);
        return over <= 0 ? Verdict.HOLDS : over <= STARTS_WITHIN ? Verdict.SHAKES : Verdict.DEAD;
    }

    /** The chance of a crash in one second for a clock past what holds: one in 300 for each hundredth over. */
    public double crashChance(final Era era, final boolean cheapest, final double celsius) {
        return Math.max(0, this.clock - holds(era, cheapest, celsius)) / 300.0;
    }

    /* What a maker left between the clock it sold a chip at and the one it holds, in hundredths, by its age. */
    private static int left(final Era era) {
        if (era.isAtMost(HardwareEra.VINTAGE)) {
            return 20;
        }
        if (era.isAtMost(HardwareEra.STANDARD)) {
            return era.isAtMost(HardwareEra.LEGACY) ? 12 : 18;
        }
        return era.isAtMost(HardwareEra.ADVANCED) ? 8 : 5;
    }

    /** How a machine takes the settings it was given. */
    public enum Verdict {
        /** It runs as if it had been sold so. */
        HOLDS,
        /** It starts, and its system crashes sooner or later. */
        SHAKES,
        /** Its self-test never ends, and its board goes back to the processor's own settings. */
        DEAD
    }
}
