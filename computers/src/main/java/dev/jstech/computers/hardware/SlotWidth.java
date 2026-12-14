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
 * The width of a PCI Express slot or card, by its lanes (computers/docs/design/hardware.md): a card goes in a slot at
 * least as wide as it is, and a slot wired with fewer lanes than its card holds it to fewer, each halving counting as a
 * generation behind. The slots of the buses before PCI Express have no width: every card of their bus goes in any of
 * them, as {@link #X16} reads.
 */
@ApiStatus.Experimental
public enum SlotWidth {

    X1(1, "X1"),
    X4(4, "X4"),
    X8(8, "X8"),
    X16(16, "X16");

    private final int lanes;
    private final String label;

    SlotWidth(final int lanes, final String label) {
        this.lanes = lanes;
        this.label = label;
    }

    /** How many lanes it has. */
    public int lanes() {
        return lanes;
    }

    /** How it is printed under a slot on a board: "X16". */
    public String label() {
        return label;
    }

    /** How it is written in a sentence: "x16". */
    public String word() {
        return "x" + lanes;
    }

    /** Whether a card of {@code card}'s width goes in a slot of this width. */
    public boolean holds(final SlotWidth card) {
        return this.lanes >= card.lanes;
    }

    /** The width of half this one's lanes, never below one lane: what a slot sharing its lanes with another gives. */
    public SlotWidth halved() {
        return switch (this) {
            case X16 -> X8;
            case X8 -> X4;
            default -> X1;
        };
    }

    /**
     * How many halvings of a card's lanes {@code wired} lanes are, 0 when they are as many or more: what each counts
     * as, a generation behind.
     */
    public int stepsShortOf(final SlotWidth wired) {
        int steps = 0;
        int lanes = this.lanes;
        while (lanes > wired.lanes) {
            lanes /= 2;
            steps++;
        }
        return steps;
    }
}
