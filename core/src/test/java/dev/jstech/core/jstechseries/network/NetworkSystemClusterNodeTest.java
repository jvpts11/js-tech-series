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
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetworkSystemClusterNodeTest {

    private static final long RACK = 42L;

    @Test
    void registerClusterNode_isOnItsNetworkAndNeverAServer() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode node = new ClusterNode(node(), net(), RACK, 2);

        system.registerClusterNode(node);

        assertEquals(List.of(node), system.clusterNodesOf(node.networkUuid()));
        assertEquals(Optional.of(node), system.clusterNode(node.nodeUuid()));
        assertTrue(system.serversOf(node.networkUuid()).isEmpty());
        assertTrue(system.locationOf(node.nodeUuid()).isEmpty());
        assertEquals(0L, system.totalStorageItemsOf(node.networkUuid()));
    }

    @Test
    void registerClusterNode_theSameAgainLeavesTheRosterAsItWas() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode node = new ClusterNode(node(), net(), RACK, 0);
        system.registerClusterNode(node);
        final long roster = system.rosterOf(node.networkUuid());
        final List<ClusterNode> listed = system.clusterNodesOf(node.networkUuid());

        system.registerClusterNode(new ClusterNode(node.nodeUuid(), node.networkUuid(), RACK, 0));

        assertEquals(roster, system.rosterOf(node.networkUuid()));
        assertSame(listed, system.clusterNodesOf(node.networkUuid()));
    }

    @Test
    void registerClusterNode_onAnotherNetworkLeavesTheFirst() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode before = new ClusterNode(node(), net(), RACK, 0);
        final ClusterNode after = new ClusterNode(before.nodeUuid(), net(), RACK, 0);
        system.registerClusterNode(before);

        system.registerClusterNode(after);

        assertTrue(system.clusterNodesOf(before.networkUuid()).isEmpty());
        assertEquals(List.of(after), system.clusterNodesOf(after.networkUuid()));
        assertEquals(Optional.of(after), system.clusterNode(after.nodeUuid()));
    }

    @Test
    void unregisterClusterNode_takesItOffAndMovesTheRoster() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode node = new ClusterNode(node(), net(), RACK, 0);
        system.registerClusterNode(node);
        final long roster = system.rosterOf(node.networkUuid());

        system.unregisterClusterNode(node.networkUuid(), node.nodeUuid());

        assertTrue(system.clusterNodesOf(node.networkUuid()).isEmpty());
        assertTrue(system.clusterNode(node.nodeUuid()).isEmpty());
        assertNotEquals(roster, system.rosterOf(node.networkUuid()));
    }

    @Test
    void unregisterClusterNode_fromAnotherNetworkLeavesItWhereItIs() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode node = new ClusterNode(node(), net(), RACK, 0);
        system.registerClusterNode(node);

        system.unregisterClusterNode(net(), node.nodeUuid());

        assertEquals(List.of(node), system.clusterNodesOf(node.networkUuid()));
        assertEquals(Optional.of(node), system.clusterNode(node.nodeUuid()));
    }

    @Test
    void clear_forgetsTheClusterNodes() {
        final NetworkSystem system = new NetworkSystem();
        final ClusterNode node = new ClusterNode(node(), net(), RACK, 0);
        system.registerClusterNode(node);

        system.clear();

        assertTrue(system.clusterNodesOf(node.networkUuid()).isEmpty());
        assertTrue(system.clusterNode(node.nodeUuid()).isEmpty());
    }

    @Test
    void clusterNode_refusesAPlaceBeforeTheFirst() {
        assertThrows(IllegalArgumentException.class, () -> new ClusterNode(node(), net(), RACK, -1));
    }

    private static NetworkUuid net() {
        return new NetworkUuid(UUID.randomUUID());
    }

    private static NodeUuid node() {
        return new NodeUuid(UUID.randomUUID());
    }
}
