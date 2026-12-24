/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import org.jetbrains.annotations.ApiStatus;

/**
 * How a graphics card links with others of its kind into one, as the real ones did by their dates
 * (computers/docs/design/hardware.md): Tridex's SLI on the Voodoo2, Envya's SLX, Atrion's and Velocion's CrossWire
 * (bridgeless over PCI Express from the R9 290 on), and Envya's EVLink. A linked group counts as one card: its power
 * the sum with the real diminishing returns, one score, and one queue where a bridge links it; SLX and CrossWire
 * mirror the video memory, EVLink pools it.
 */
@ApiStatus.Experimental
public enum GpuLink {

    /** A card that links with none. */
    NONE("", false, false, false, 1),
    /** Tridex's Scan-Line Interleave: two Voodoo2, each drawing every other line, over a cable. */
    SLI("SLI", true, false, true, 2),
    /** Envya's bridge, two to four cards of one chip, 2004 to 2020. */
    SLX("SLX", true, false, true, 4),
    /** Atrion's and Velocion's, two cards of one family over a bridge, 2005 on. */
    CROSSWIRE("CrossWire", false, false, true, 2),
    /** CrossWire over the PCI Express bus itself, no bridge, up to four cards, from the R9 290 to 2017. */
    CROSSWIRE_XDMA("CrossWire", false, false, false, 4),
    /** Envya's fast link, two cards of one chip whose video memory is pooled. */
    EVLINK("EVLink", true, true, true, 2);

    /* What two, three and four linked cards give, times one: the real returns diminish. */
    private static final double[] GAIN = {1.0, 1.0, 1.8, 2.4, 2.8};

    private final String label;
    private final boolean sameChip;
    private final boolean pooled;
    private final boolean bridged;
    private final int most;

    GpuLink(final String label, final boolean sameChip, final boolean pooled, final boolean bridged, final int most) {
        this.label = label;
        this.sameChip = sameChip;
        this.pooled = pooled;
        this.bridged = bridged;
        this.most = most;
    }

    /** Its name as a front panel prints it: "SLX", "CrossWire". */
    public String label() {
        return label;
    }

    /** Whether the cards it links have to be of one chip; otherwise of one design will do. */
    public boolean sameChip() {
        return sameChip;
    }

    /** Whether the group's video memory is the cards' together, rather than each card's copy of the smallest's. */
    public boolean pooled() {
        return pooled;
    }

    /** Whether the cards need a bridge to link. */
    public boolean bridged() {
        return bridged;
    }

    /** The most cards it links. */
    public int most() {
        return most;
    }

    /** What {@code cards} linked cards give, times one card: 1.8 for two, 2.4 for three, 2.8 for four. */
    public static double gain(final int cards) {
        return GAIN[Math.max(0, Math.min(cards, GAIN.length - 1))];
    }
}
