/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The ways real chipsets laid their slots out, which the series' boards copy (computers/docs/design/hardware.md): the
 * video slot first (AGP or PCI Express x16), then the slots for the other cards, ISA and PCI on the old boards, PCI
 * Express x1 and PCI later, PCI gone in the Advanced. Each returns a board's groups in the order its slots stand.
 */
public final class ChipsetSlots {

    /* The pair the two x16 slots of a consumer board share their lanes in. */
    private static final int VIDEO_PAIR = 1;

    private ChipsetSlots() {
    }

    /** A board of the buses before AGP: {@code pci} PCI slots, then {@code isa} ISA ones, as a 430TX board had. */
    public static ExpansionSlotGroup[] pciAndIsa(final int pci, final int isa) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        add(groups, pci, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.PCI));
        add(groups, isa, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.ISA));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /**
     * An AGP board: its AGP slot of {@code agp}, then {@code pci} PCI slots and {@code isa} ISA ones, as a 440BX board
     * had "1x AGP + 5x PCI + 1x ISA".
     */
    public static ExpansionSlotGroup[] agp(final PcieGeneration agp, final int pci, final int isa) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        groups.add(ExpansionSlotGroup.legacy(1, agp));
        add(groups, pci, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.PCI));
        add(groups, isa, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.ISA));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /**
     * A consumer PCI Express board: its video slot, a second x16 slot when {@code twoVideo} (wired x8 and taking eight
     * of the first's lanes when both are full, as the boards made for two linked cards were), then {@code x1} slots of
     * one lane and {@code pci} PCI ones. The second x16 stands a slot below the first, an x1 between them, so two
     * cards two slots thick fit and a bridge reaches across them.
     */
    public static ExpansionSlotGroup[] desktop(final PcieGeneration bus, final boolean twoVideo, final int x1,
                                               final int pci) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        if (twoVideo) {
            groups.add(ExpansionSlotGroup.of(1, bus, SlotWidth.X16).sharing(VIDEO_PAIR));
            add(groups, Math.min(1, x1), count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X1));
            groups.add(ExpansionSlotGroup.of(1, bus, SlotWidth.X16).wiredAs(SlotWidth.X8).sharing(VIDEO_PAIR));
            add(groups, x1 - 1, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X1));
        } else {
            groups.add(ExpansionSlotGroup.of(1, bus, SlotWidth.X16));
            add(groups, x1, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X1));
        }
        add(groups, pci, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.PCI));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /**
     * A consumer board of the Standard on: its video slot, an x1 slot, a second x16 slot wired with four lanes from the
     * chipset, then the rest of its {@code x1} slots of one lane.
     */
    public static ExpansionSlotGroup[] modern(final PcieGeneration bus, final PcieGeneration chipset, final int x1) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        groups.add(ExpansionSlotGroup.of(1, bus, SlotWidth.X16));
        add(groups, Math.min(1, x1), count -> ExpansionSlotGroup.of(count, chipset, SlotWidth.X1));
        groups.add(ExpansionSlotGroup.of(1, chipset, SlotWidth.X16).wiredAs(SlotWidth.X4));
        add(groups, x1 - 1, count -> ExpansionSlotGroup.of(count, chipset, SlotWidth.X1));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /**
     * A workstation or server board: {@code full} x16 slots wired with all sixteen lanes, {@code half} more wired with
     * eight, then {@code pci} PCI slots for the older cards a server of the time still took.
     */
    public static ExpansionSlotGroup[] server(final PcieGeneration bus, final int full, final int half,
                                              final int pci) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        add(groups, full, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X16));
        add(groups, half, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X16).wiredAs(SlotWidth.X8));
        add(groups, pci, count -> ExpansionSlotGroup.legacy(count, PcieGeneration.PCI));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /**
     * A consumer board of the Exa, made for two linked cards: its video slot and a second x16 slot sharing its lanes,
     * wired x8, an x1 slot from the chipset between them, then a third x16 slot wired with four lanes from the chipset.
     */
    public static ExpansionSlotGroup[] linked(final PcieGeneration bus, final PcieGeneration chipset) {
        return new ExpansionSlotGroup[] {
            ExpansionSlotGroup.of(1, bus, SlotWidth.X16).sharing(VIDEO_PAIR),
            ExpansionSlotGroup.of(1, chipset, SlotWidth.X1),
            ExpansionSlotGroup.of(1, bus, SlotWidth.X16).wiredAs(SlotWidth.X8).sharing(VIDEO_PAIR),
            ExpansionSlotGroup.of(1, chipset, SlotWidth.X16).wiredAs(SlotWidth.X4)};
    }

    /**
     * A workstation board of the Exa: three x16 slots wired with all sixteen lanes, two more wired with eight, an x8
     * slot, then an x4 slot from the chipset.
     */
    public static ExpansionSlotGroup[] workstation(final PcieGeneration bus, final PcieGeneration chipset) {
        return new ExpansionSlotGroup[] {
            ExpansionSlotGroup.of(3, bus, SlotWidth.X16),
            ExpansionSlotGroup.of(2, bus, SlotWidth.X16).wiredAs(SlotWidth.X8),
            ExpansionSlotGroup.of(1, bus, SlotWidth.X8),
            ExpansionSlotGroup.of(1, chipset, SlotWidth.X4)};
    }

    /** A server board of the Exa: {@code full} x16 slots, then {@code x8} slots of eight lanes. */
    public static ExpansionSlotGroup[] serverWithX8(final PcieGeneration bus, final int full, final int x8) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        add(groups, full, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X16));
        add(groups, x8, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X8));
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /** A mining board: one x16 slot, then {@code x1} slots of one lane that take a graphics card through a riser. */
    public static ExpansionSlotGroup[] mining(final PcieGeneration bus, final int x1) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        groups.add(ExpansionSlotGroup.of(1, bus, SlotWidth.X16));
        add(groups, x1, count -> ExpansionSlotGroup.of(count, bus, SlotWidth.X1).withRisers());
        return groups.toArray(ExpansionSlotGroup[]::new);
    }

    /* Adds the group {@code make} gives for {@code count} slots, when there is a slot at all. */
    private static void add(final List<ExpansionSlotGroup> groups, final int count,
                            final IntFunction<ExpansionSlotGroup> make) {
        if (count > 0) {
            groups.add(make.apply(count));
        }
    }
}
