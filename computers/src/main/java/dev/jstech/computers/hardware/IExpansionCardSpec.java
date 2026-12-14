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
 * What every expansion card exposes to a {@link ComputerBuild}, regardless of what the card does: the bus generation
 * it needs (to check it fits the board), its power draw, and its {@link ExpansionCardKind}.
 *
 * <p>Open: this mod's own cards each have a spec of their own, and an add-on brings a card of a kind of its own the
 * same way, or declares a plain one ({@link PlainCardSpec}), and finds it in a build by its kind.
 */
public interface IExpansionCardSpec {

    PcieGeneration bus();

    int tdpWatts();

    ExpansionCardKind kind();

    /** Whether the card seats in a board whose slots are {@code slot}: by default, a slot of its own bus family. */
    default boolean fits(final PcieGeneration slot) {
        return bus().compatibleWith(slot);
    }

    /**
     * How wide the card is, the narrowest PCI Express slot it goes in, as the real ones are
     * (computers/docs/design/hardware.md): a graphics card and a Phi x16, a RAID card, a Cluster Interface Card and a
     * WAN Interface x8, a Cache Card x4, and a sound, Wi-Fi or plain card x1. A card of a bus before PCI Express goes
     * in any slot of its bus whatever this says.
     */
    @ApiStatus.Experimental
    default SlotWidth width() {
        final ExpansionCardKind kind = kind();
        if (kind.equals(ExpansionCardKind.GPU) || kind.equals(ExpansionCardKind.PHI)) {
            return SlotWidth.X16;
        }
        if (kind.equals(ExpansionCardKind.RAID_CONTROLLER) || kind.equals(ExpansionCardKind.CLUSTER_INTERFACE)
                || kind.equals(ExpansionCardKind.WAN_INTERFACE)) {
            return SlotWidth.X8;
        }
        return kind.equals(ExpansionCardKind.READ_CACHE) ? SlotWidth.X4 : SlotWidth.X1;
    }

    /**
     * Whether the card's throughput counts, so a slot older or narrower than it holds it back: graphics, network, RAID,
     * the Cache Card, the Cluster Interface Card and the WAN Interface (computers/docs/design/hardware.md).
     */
    @ApiStatus.Experimental
    default boolean hasSpeed() {
        final ExpansionCardKind kind = kind();
        return kind.equals(ExpansionCardKind.GPU) || kind.equals(ExpansionCardKind.PHI)
                || kind.equals(ExpansionCardKind.NETWORK) || kind.equals(ExpansionCardKind.RAID_CONTROLLER)
                || kind.equals(ExpansionCardKind.READ_CACHE) || kind.equals(ExpansionCardKind.CLUSTER_INTERFACE)
                || kind.equals(ExpansionCardKind.WAN_INTERFACE);
    }

    /**
     * How many machines the card lets its computer read and command on the industrial control cable: a field bus
     * card's; none for every other card. A computer with control ports keeps links on that cable, and its machines
     * take one each.
     */
    default int controlPorts() {
        return 0;
    }

    /**
     * The kind of port the industrial control cable plugs into on the card, for a card with control ports: its field
     * bus's connector, such as {@code profibus}, which the cable's plug of that kind enters at the computer. Empty for
     * every other card, and the cable ends there in its own plug.
     */
    default String controlPlug() {
        return "";
    }
}
