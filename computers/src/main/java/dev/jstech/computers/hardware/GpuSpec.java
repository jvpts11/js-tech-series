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
 * Immutable specification of a GPU.
 *
 * <p>Its power is its cores, counted the way its design counts them, times the clock they run at, times the work its
 * design does per clock, in the same items per tick a processor's capacity is counted in. A card is declared with its
 * design on top, {@code new GpuSpec(...).on(Microarchitectures.KEPLER, "GK110", 875)}.
 *
 * @param clockMhz the clock the card's cores run at: its shaders' own clock on the designs that ran them faster than
 *                 the rest of the chip
 * @param arch     the design the card is built on
 * @param chip     the chip's codename, or empty
 * @param link     how it links with other cards into one, {@link GpuLink#NONE} for a card that does not
 * @param matrix   its chip's matrix factor as the card declares it, or -1 to take its chip's from
 *                 {@link MatrixFactors}
 * @param outputs  whether it has video outputs: a compute card has none and lights no monitor, as the real ones
 *                 (computers/docs/design/ai.md)
 * @param width    how wide its edge is, the narrowest PCI Express slot it goes in: x16 but for the small cards made for
 *                 servers, whose boards have x8 slots alone
 */
@ApiStatus.Experimental
public record GpuSpec(Era era,
                      PcieGeneration bus,
                      int cores,
                      int vramMb,
                      int tdpWatts,
                      int clockMhz,
                      Microarchitecture arch,
                      String chip,
                      GpuLink link,
                      int matrix,
                      boolean outputs,
                      SlotWidth width) implements IExpansionCardSpec {

    /** A matrix factor the card leaves to its chip. */
    public static final int CHIPS_OWN = -1;
    /** What a card that says nothing of its clock is counted at. */
    private static final int UNSPECIFIED_MHZ = 1000;

    /* Megahertz and thousandths of a design's efficiency, divided out together after everything is multiplied. */
    private static final long SCALE = 1000L * 1000L;

    public GpuSpec {
        Objects.requireNonNull(era, "era must not be null");
        Objects.requireNonNull(bus, "bus must not be null");
        Objects.requireNonNull(arch, "arch must not be null");
        Objects.requireNonNull(chip, "chip may be empty but not missing");
        Objects.requireNonNull(link, "link is NONE for a card that does not link");
        Objects.requireNonNull(width, "width must not be null");
        if (cores <= 0) {
            throw new IllegalArgumentException("cores must be > 0; got " + cores);
        }
        if (vramMb < 0) {
            throw new IllegalArgumentException("vramMb must be >= 0; got " + vramMb);
        }
        if (tdpWatts < 0) {
            throw new IllegalArgumentException("tdpWatts must be >= 0; got " + tdpWatts);
        }
        if (clockMhz <= 0) {
            throw new IllegalArgumentException("clockMhz must be > 0; got " + clockMhz);
        }
        if (matrix < CHIPS_OWN) {
            throw new IllegalArgumentException("a matrix factor is 0 or more, or -1 for the chip's; got " + matrix);
        }
    }

    /** A card that says nothing of its design or its clock: a gigahertz, counted as the P6 is. */
    public GpuSpec(final Era era, final PcieGeneration bus, final int cores, final int vramMb,
                   final int tdpWatts) {
        this(era, bus, cores, vramMb, tdpWatts, UNSPECIFIED_MHZ, Microarchitectures.UNSPECIFIED, "");
    }

    /** A card of the shape it had before it said how it links: one that does not, with its outputs. */
    public GpuSpec(final Era era, final PcieGeneration bus, final int cores, final int vramMb, final int tdpWatts,
                   final int clockMhz, final Microarchitecture arch, final String chip) {
        this(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, GpuLink.NONE, CHIPS_OWN, true);
    }

    /** A card of the shape it had before it said how wide it is: an x16 one. */
    public GpuSpec(final Era era, final PcieGeneration bus, final int cores, final int vramMb, final int tdpWatts,
                   final int clockMhz, final Microarchitecture arch, final String chip, final GpuLink link,
                   final int matrix, final boolean outputs) {
        this(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, link, matrix, outputs, SlotWidth.X16);
    }

    /** The same card, built on that design and chip, its cores running at {@code mhz}. */
    public GpuSpec on(final Microarchitecture design, final String chipName, final int mhz) {
        return new GpuSpec(era, bus, cores, vramMb, tdpWatts, mhz, design, chipName, link, matrix, outputs, width);
    }

    /** The same card with an edge as wide as {@code edge}, so it goes in slots that narrow. */
    public GpuSpec wide(final SlotWidth edge) {
        return new GpuSpec(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, link, matrix, outputs, edge);
    }

    /** The same card, linking with others of its kind as {@code how} links them. */
    public GpuSpec linking(final GpuLink how) {
        return new GpuSpec(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, how, matrix, outputs, width);
    }

    /** The same card, its chip's matrix factor {@code factor}, as the chips of the later designs declare it. */
    public GpuSpec matrixOf(final int factor) {
        return new GpuSpec(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, link, factor, outputs, width);
    }

    /** The same card with no video outputs: a compute card, which lights no monitor. */
    public GpuSpec computeOnly() {
        return new GpuSpec(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, link, matrix, false, width);
    }

    /** The same card with video outputs, as every card had before there were compute cards. */
    public GpuSpec withOutputs() {
        return outputs ? this
                : new GpuSpec(era, bus, cores, vramMb, tdpWatts, clockMhz, arch, chip, link, matrix, true, width);
    }

    /** Its chip's matrix factor, what its AI power is its power times (computers/docs/design/ai.md). */
    public int matrixFactor() {
        return matrix >= 0 ? matrix : MatrixFactors.of(arch, chip);
    }

    public long threads() {
        return (long) cores * 4L;
    }

    /**
     * What the card can do, in items per tick: its cores as its design counts them, times their clock in gigahertz,
     * times the design's efficiency. Never below one: a card that lights a screen does some work.
     */
    public long power() {
        final long scaled = (long) arch.unitsOf(cores) * clockMhz * arch.efficiencyMilli();
        return Math.max(1L, (scaled + SCALE / 2L) / SCALE);
    }

    /** The design and the chip as a tooltip reads them, "Kepler GK110", or empty when neither is named. */
    public String designLabel() {
        return (arch.name() + " " + chip).trim();
    }

    @Override
    public ExpansionCardKind kind() {
        return ExpansionCardKind.GPU;
    }
}
