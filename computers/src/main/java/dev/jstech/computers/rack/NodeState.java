/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/**
 * How a supercomputer's node stands in its cabinet, and for each that is not online why, in the words its rack's
 * window says it with (computers/docs/design/servers-and-racks.md): the Cluster Manager's states, and before them
 * whether its fabric reaches the network at all.
 */
@TextHolder
public enum NodeState implements IStableId {

    /** Not a supercomputer's node, or one short of parts, which the window says in its own words. */
    NONE(0, null),
    ONLINE(1, null),
    BAY_OFF(2, TextKey.of("jsc.rack.node.bay_off", "Bay off: press PWR to switch it on")),
    /** No interface told its cabinet of a fabric. */
    NO_INTERFACE(3, TextKey.of("jsc.rack.node.no_interface",
            "Its high compute cable reaches no HBW Interface, so it is on no network")),
    /** Its interface has no network of its own. */
    NO_NETWORK(4, TextKey.of("jsc.rack.node.no_network",
            "Its HBW Interface is on no network: join the interface to the backbone")),
    INSTALLING(5, TextKey.of("jsc.rack.node.installing", "Installing: a system is being written to its disk")),
    /** Past the interface's rated slots: a computer still, but no slot of the crafts. */
    INERT(6, TextKey.of("jsc.rack.node.inert", "Inert: past the sixth node, so it adds no crafts")),
    NO_PHI(7, TextKey.of("jsc.rack.node.no_phi", "No Phi: with no co-processor it adds no crafts")),
    PHI_LOW(8, TextKey.of("jsc.rack.node.phi_low",
            "Phi low: its co-processor is rated for fewer slots than its place, so it adds no crafts")),
    NO_SYSTEM(9, TextKey.of("jsc.rack.node.no_system", "No system: install one on its disk"));

    private final int id;
    @Nullable
    private final TextKey why;

    private static final StableIds<NodeState> IDS = StableIds.of(NodeState.class);

    NodeState(final int id, @Nullable final TextKey why) {
        this.id = id;
        this.why = why;
    }

    /** The state whose id is {@code id}; none for a number no state has. */
    public static NodeState byId(final int id) {
        return IDS.byId(id, NONE);
    }

    @Override
    public int id() {
        return this.id;
    }

    /** Why the node is not online, or null when there is nothing to say of it. */
    @Nullable
    public TextKey why() {
        return this.why;
    }
}
