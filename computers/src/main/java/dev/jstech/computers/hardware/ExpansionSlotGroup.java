/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * A group of a board's expansion slots alike, as a real chipset lays them (computers/docs/design/hardware.md): how
 * many, of which bus, how wide each is and how many lanes it is wired with, and whether its slots share their lanes
 * with another group's. "1x PCIe 5.0 x16 + 2x PCIe 4.0 x1" is two groups.
 *
 * @param count  how many slots the group has
 * @param bus    their bus and its generation
 * @param width  how wide each slot is, the widest card it takes
 * @param wired  how many lanes each is wired with, never more than its width
 * @param pair   the lanes it shares with another group of the same pair, the second x16 that takes the first's eight;
 *               0 when it shares none
 * @param riser  whether a card wider than the slot still goes in it through a riser, as on the mining boards
 */
@ApiStatus.Experimental
public record ExpansionSlotGroup(int count, PcieGeneration bus, SlotWidth width, SlotWidth wired, int pair,
                                 boolean riser) {

    public ExpansionSlotGroup {
        Objects.requireNonNull(bus, "bus");
        Objects.requireNonNull(width, "width");
        Objects.requireNonNull(wired, "wired");
        if (count <= 0) {
            throw new IllegalArgumentException("a group has a slot or more; got " + count);
        }
        if (wired.lanes() > width.lanes()) {
            throw new IllegalArgumentException("a slot is wired with no more lanes than it is wide; got " + wired
                    + " in " + width);
        }
        if (pair < 0) {
            throw new IllegalArgumentException("a pair is 0 or more; got " + pair);
        }
    }

    /** {@code count} slots of {@code bus}, each {@code width} wide and wired with all its lanes. */
    public static ExpansionSlotGroup of(final int count, final PcieGeneration bus, final SlotWidth width) {
        return new ExpansionSlotGroup(count, bus, width, width, 0, false);
    }

    /** {@code count} slots of a bus before PCI Express, which have no width: any card of the bus goes in. */
    public static ExpansionSlotGroup legacy(final int count, final PcieGeneration bus) {
        return new ExpansionSlotGroup(count, bus, SlotWidth.X16, SlotWidth.X16, 0, false);
    }

    /** The same slots wired with {@code lanes} lanes. */
    public ExpansionSlotGroup wiredAs(final SlotWidth lanes) {
        return new ExpansionSlotGroup(count, bus, width, lanes, pair, riser);
    }

    /** The same slots sharing their lanes with the other groups of {@code id}. */
    public ExpansionSlotGroup sharing(final int id) {
        return new ExpansionSlotGroup(count, bus, width, wired, id, riser);
    }

    /** The same slots taking a wider card through a riser. */
    public ExpansionSlotGroup withRisers() {
        return new ExpansionSlotGroup(count, bus, width, wired, pair, true);
    }

    /**
     * Whether {@code card} goes in one of these slots: of their bus, and no wider than they are but through a riser.
     */
    public boolean takes(final IExpansionCardSpec card) {
        return card.fits(bus) && (riser || width.holds(card.width()));
    }
}
