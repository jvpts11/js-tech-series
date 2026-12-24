/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.rack.NodeState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Arrays;
import org.jetbrains.annotations.Nullable;

/**
 * What the HBW Interface tells a Supercomputer Rack as it surveys the fabric they share
 * (computers/docs/design/servers-and-racks.md): that the fabric reaches it, the network it is on, and which of the
 * interface's slots each node of the cabinet takes. The cabinet never looks for any of it: the survey walks the whole
 * fabric every tick already, and a cabinet it told nothing for a couple of ticks has come off it.
 */
final class RackFabric {

    /* The code of the interface's slot each row's node takes, as the last survey said. */
    private final int[] slots = new int[AbstractServerHostBlockEntity.CAPACITY_U];
    private long toldAt = NEVER;
    @Nullable
    private NetworkUuid network;

    /** The code of a node past the interface's rated slots. */
    static final int PAST_THE_SLOTS = -1;
    private static final int NOT_TOLD = -2;
    private static final long NEVER = Long.MIN_VALUE;
    /* How long what was told holds, in ticks: the interface and the cabinet tick in no set order. */
    private static final long HOLDS = 2L;

    RackFabric() {
        Arrays.fill(this.slots, NOT_TOLD);
    }

    /** A survey reached the cabinet at game tick {@code now}, from an interface on {@code on}, or on no network. */
    void told(final long now, @Nullable final NetworkUuid on) {
        // One interface off any network says nothing against another on the same fabric that is on one.
        if (on == null && this.network != null && this.reached(now)) {
            return;
        }
        this.toldAt = now;
        this.network = on;
        Arrays.fill(this.slots, NOT_TOLD);
    }

    /** The same survey gave the node topped at {@code row} the slot of that code, or none past the rated ones. */
    void slot(final int row, final int code) {
        if (row >= 0 && row < this.slots.length) {
            this.slots[row] = code;
        }
    }

    /** The network of the interface the fabric reaches, or null when it reaches none that is on one. */
    @Nullable
    NetworkUuid networkAt(final long now) {
        return reached(now) ? this.network : null;
    }

    /**
     * How the node topped at {@code row} of {@code rack} stands, in the order the Cluster Manager says it: what keeps
     * it off, then what its slot of the crafts lacks, then its system.
     */
    NodeState stateOf(final AbstractServerHostBlockEntity rack, final int row, final long now) {
        if (rack.seatsServers() || rack.buildAt(row) == null) {
            return NodeState.NONE;
        }
        if (!rack.bayPowerOn(row)) {
            return NodeState.BAY_OFF;
        }
        if (!reached(now)) {
            return NodeState.NO_INTERFACE;
        }
        if (this.network == null) {
            return NodeState.NO_NETWORK;
        }
        final IOsHost unit = rack.unitHost(row);
        if (unit.installing() != null) {
            return NodeState.INSTALLING;
        }
        return switch (this.slots[row]) {
            case PAST_THE_SLOTS -> NodeState.INERT;
            case HbwInterfaceBlockEntity.SLOT_EMPTY -> NodeState.NO_PHI;
            case HbwInterfaceBlockEntity.SLOT_UNDER_RATED -> NodeState.PHI_LOW;
            default -> unit.installedOsId() == null ? NodeState.NO_SYSTEM : NodeState.ONLINE;
        };
    }

    private boolean reached(final long now) {
        return this.toldAt != NEVER && now - this.toldAt <= HOLDS;
    }
}
