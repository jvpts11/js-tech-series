/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.network;

import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;

/**
 * A node of a supercomputer on the network its fabric's uplink joins: a computer of that network, with an address and
 * a name as a real cluster's nodes have, and nothing more. Its disks are no room of the network's storage and it
 * carries out none of its Operations, so it is never among {@link NetworkSystem#serversOf}.
 *
 * @param nodeUuid    who it is
 * @param networkUuid the network it is on
 * @param rackPos     the cabinet it is seated in, a block position, packed
 * @param slot        its place in the cabinet
 */
@ApiStatus.Experimental
public record ClusterNode(NodeUuid nodeUuid, NetworkUuid networkUuid, long rackPos, int slot) {

    public ClusterNode {
        Objects.requireNonNull(nodeUuid, "nodeUuid must not be null");
        Objects.requireNonNull(networkUuid, "networkUuid must not be null");
        if (slot < 0) {
            throw new IllegalArgumentException("slot must be >= 0; got " + slot);
        }
    }
}
