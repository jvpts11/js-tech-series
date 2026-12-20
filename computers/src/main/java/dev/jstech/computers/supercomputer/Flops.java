/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

/**
 * A machine's floating-point speed as LINPACK measures a supercomputer, read off the same measure of work every part
 * already carries: its cores, their clock and its design's efficiency, the work of one core per gigahertz against the
 * P6 design's (computers/docs/design/hardware.md). That work, in P6 cores at a gigahertz, is turned into operations a
 * second once per kind of part, since a processor's core and a graphics card's shader are not the same size of work;
 * the peak (Rpeak) is the sum, and what a machine reaches (Rmax) is a share of it, as real machines reach about seven
 * tenths of theirs. The two rates are calibrated so a Standard node (two processors, a Phi, a compute card) peaks near
 * five teraflops and an Advanced one near twenty-five; estimates to calibrate.
 */
public final class Flops {

    /** What a machine reaches of its peak running LINPACK. */
    public static final double RMAX_OF_RPEAK = 0.7;
    /** Operations a second a processor's core does for each P6 core at a gigahertz of its work. */
    public static final double PER_CORE_WORK = 8.0E9;
    /** Operations a second a graphics card's shader does for each P6 core at a gigahertz of its work. */
    public static final double PER_SHADER_WORK = 5.0E8;
    /** A design's efficiency for a part that names none: the P6 design's, as an unnamed processor counts. */
    public static final int UNNAMED_EFFICIENCY = 1000;
    /* Megahertz times thousandths, to gigahertz times one. */
    private static final double MHZ_MILLI = 1.0E6;

    private Flops() {
    }

    /** The work of {@code cores} cores at {@code mhz} of a design of {@code efficiencyMilli}, in P6 cores at a GHz. */
    public static double work(final int cores, final int mhz, final int efficiencyMilli) {
        return (double) Math.max(0, cores) * Math.max(0, mhz) * Math.max(0, efficiencyMilli) / MHZ_MILLI;
    }

    /** A processor's peak, or a co-processor's: the work of its cores as operations a second. */
    public static double cores(final double work) {
        return work * PER_CORE_WORK;
    }

    /** A graphics card's peak: the work of its shaders as operations a second. */
    public static double shaders(final double work) {
        return work * PER_SHADER_WORK;
    }

    /** What a machine of peak {@code rpeak} reaches running LINPACK. */
    public static double rmax(final double rpeak) {
        return rpeak * RMAX_OF_RPEAK;
    }
}
