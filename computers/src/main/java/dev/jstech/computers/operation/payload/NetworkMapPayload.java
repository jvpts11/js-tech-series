/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What the Network Manager's Map draws beyond its node list, asked again while the Map is open: where each machine
 * stands, what it hangs from (the Mainframe, an optical router, a datacenter section), its state, its load and memory
 * and its address; the groups that open (sections, routers); and the federated networks past the WAN gateways.
 *
 * @param hostPos the computer the Network Manager runs on
 * @param nodes   each machine's place on the Map, by the node id the node list gives it
 * @param groups  the groups that open
 * @param peers   the federated networks
 */
public record NetworkMapPayload(IHostAddress hostPos, List<Node> nodes, List<Group> groups, List<Peer> peers)
        implements CustomPacketPayload {

    /** A machine with no place in the world: a portable in a pocket. */
    public static final long NO_PLACE = Long.MIN_VALUE;
    /** The states a machine's ring shows. */
    public static final int STATE_UP = 0;
    public static final int STATE_BUSY = 1;
    public static final int STATE_DOWN = 2;
    public static final int STATE_OFF = 3;
    /** The kinds of group. */
    public static final int GROUP_SECTION = 0;
    public static final int GROUP_ROUTER = 1;

    public static final CustomPacketPayload.Type<NetworkMapPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "network_map"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkMapPayload> STREAM_CODEC =
            StreamCodec.of(NetworkMapPayload::write, NetworkMapPayload::read);

    public NetworkMapPayload {
        nodes = List.copyOf(nodes);
        groups = List.copyOf(groups);
        peers = List.copyOf(peers);
    }

    @Override
    public CustomPacketPayload.Type<NetworkMapPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final NetworkMapPayload payload) {
        IHostAddress.write(buf, payload.hostPos());
        buf.writeVarInt(payload.nodes().size());
        for (final Node node : payload.nodes()) {
            buf.writeUtf(node.id(), 64);
            buf.writeLong(node.pos());
            buf.writeUtf(node.parent(), 96);
            buf.writeVarInt(node.state());
            buf.writeVarInt(node.load());
            buf.writeVarInt(node.ramUsedMb());
            buf.writeVarInt(node.ramTotalMb());
            buf.writeUtf(node.ipv4(), 48);
            buf.writeVarInt(node.block());
            node.parts().write(buf);
        }
        buf.writeVarInt(payload.groups().size());
        for (final Group group : payload.groups()) {
            buf.writeUtf(group.id(), 96);
            buf.writeUtf(group.name(), 64);
            buf.writeVarInt(group.kind());
            buf.writeUtf(group.parent(), 96);
            buf.writeVarInt(group.count());
            buf.writeLong(group.pos());
        }
        buf.writeVarInt(payload.peers().size());
        for (final Peer peer : payload.peers()) {
            buf.writeUtf(peer.name(), 64);
            buf.writeUtf(peer.gateway(), 64);
        }
    }

    private static NetworkMapPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final int nodeCount = buf.readVarInt();
        final List<Node> nodes = new ArrayList<>();
        for (int i = 0; i < nodeCount; i++) {
            nodes.add(new Node(buf.readUtf(64), buf.readLong(), buf.readUtf(96), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readUtf(48), buf.readVarInt(), Parts.read(buf)));
        }
        final int groupCount = buf.readVarInt();
        final List<Group> groups = new ArrayList<>();
        for (int i = 0; i < groupCount; i++) {
            groups.add(new Group(buf.readUtf(96), buf.readUtf(64), buf.readVarInt(), buf.readUtf(96),
                    buf.readVarInt(), buf.readLong()));
        }
        final int peerCount = buf.readVarInt();
        final List<Peer> peers = new ArrayList<>();
        for (int i = 0; i < peerCount; i++) {
            peers.add(new Peer(buf.readUtf(64), buf.readUtf(64)));
        }
        return new NetworkMapPayload(host, nodes, groups, peers);
    }

    /**
     * A machine's place on the Map.
     *
     * @param id         the node's id, as the node list gives it
     * @param pos        where it stands, packed, or {@link #NO_PLACE}
     * @param parent     what it hangs from: a node's id or a group's, empty for the Mainframe
     * @param state      its ring: up, busy, down, off
     * @param load       how busy it is, in percent
     * @param ramUsedMb  its memory in use
     * @param ramTotalMb its memory
     * @param ipv4       its address on the network, empty for none
     * @param block      the block it is or stands in, as the game numbers its state; 0 for one not known
     * @param parts      what it is made of, for the picture that takes it apart
     */
    public record Node(String id, long pos, String parent, int state, int load, int ramUsedMb, int ramTotalMb,
                       String ipv4, int block, Parts parts) {

        /** A machine nothing is said of but its place and how it is. */
        public Node(final String id, final long pos, final String parent, final int state, final int load,
                    final int ramUsedMb, final int ramTotalMb, final String ipv4) {
            this(id, pos, parent, state, load, ramUsedMb, ramTotalMb, ipv4, 0, Parts.NONE);
        }
    }

    /** How many of each kind of part a machine holds. */
    public record Parts(int boards, int processors, int memory, int cards, int disks, int supplies) {

        /** A machine whose parts are not known, or that has none in it. */
        public static final Parts NONE = new Parts(0, 0, 0, 0, 0, 0);

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(this.boards);
            buf.writeVarInt(this.processors);
            buf.writeVarInt(this.memory);
            buf.writeVarInt(this.cards);
            buf.writeVarInt(this.disks);
            buf.writeVarInt(this.supplies);
        }

        private static Parts read(final RegistryFriendlyByteBuf buf) {
            return new Parts(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt());
        }
    }

    /**
     * A group of machines that opens on the Map.
     *
     * @param id     its id, which its members name as their parent
     * @param name   what it is called
     * @param kind   a datacenter section or an optical router
     * @param parent what it hangs from
     * @param count  how many machines it holds
     * @param pos    where it stands, packed
     */
    public record Group(String id, String name, int kind, String parent, int count, long pos) {
    }

    /**
     * A federated network past a WAN gateway.
     *
     * @param name    the network's name
     * @param gateway the id of the gateway it is reached through, empty when it is not on the Map
     */
    public record Peer(String name, String gateway) {
    }
}
