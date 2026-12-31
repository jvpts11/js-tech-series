/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.core.persistence.NetworkNames;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client: the snapshot the desktop Network Manager draws: the short network id and the name its players
 * gave it (empty for none), every node on
 * it, the hardware totals and the last hour's Operation statistics. The Devices and Map tabs read the node
 * list, Hardware the totals, Stats the statistics; Processes and Log arrive by their own payloads. Sent in
 * reply to {@link RequestNetworkManagerPayload}.
 */
public record NetworkManagerPayload(IHostAddress hostPos, String networkId, String networkName,
                                    List<NetworkNodeInfo> nodes, Hardware hardware, Statistics statistics,
                                    List<IndexFrame> index)
        implements CustomPacketPayload {

    private static final int NETWORK_ID = 48;
    private static final int NODE_ID = 64;
    private static final int LINK_NAME = 64;
    /* The capacity graph's samples, with room to spare. */
    public static final int MAX_GRAPH = 256;
    private static final int WEEK_HOURS = 168;

    /**
     * Network-wide hardware totals the Hardware tab shows: the orchestration capacity in items/tick, the
     * number of parallel dispatch queues, the RAM buffer in items, and the total addressable storage in items
     * (the one unit every disk shares, whatever era it was made for); then the network's links: how many nodes with
     * a fibre port have their link up and how many down, the Mainframe's own link (the backbone), and the
     * slowest link a node on the network is plugged into, with that node's name. A link is a cable's serialized name,
     * empty for none.
     */
    public record Hardware(long capacity, int queues, long ramBuffer, long storageItems, int opticalUp,
                           int opticalDown, String backbone, String slowest, String slowestNode) {
        public static final Hardware EMPTY = new Hardware(0L, 0, 0L, 0L, 0, 0, "", "", "");

        // Hand-written because the field count is past what StreamCodec.composite overloads accept.
        public static final StreamCodec<RegistryFriendlyByteBuf, Hardware> STREAM_CODEC =
                StreamCodec.of(Hardware::encode, Hardware::decode);

        private static void encode(final RegistryFriendlyByteBuf buf, final Hardware hardware) {
            buf.writeVarLong(hardware.capacity);
            buf.writeVarInt(hardware.queues);
            buf.writeVarLong(hardware.ramBuffer);
            buf.writeVarLong(hardware.storageItems);
            buf.writeVarInt(hardware.opticalUp);
            buf.writeVarInt(hardware.opticalDown);
            buf.writeUtf(hardware.backbone, 32);
            buf.writeUtf(hardware.slowest, 32);
            buf.writeUtf(hardware.slowestNode, 64);
        }

        private static Hardware decode(final RegistryFriendlyByteBuf buf) {
            return new Hardware(buf.readVarLong(), buf.readVarInt(), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarInt(), buf.readVarInt(), buf.readUtf(32), buf.readUtf(32), buf.readUtf(64));
        }
    }

    /**
     * One Operation type over a period: how many settled, how many of those fell short, the mean ticks waited before
     * running and the mean ticks run, and what the type moved.
     */
    public record TypeStat(byte type, int count, int failed, int averageWait, int averageRun, long moved) {
        public static final StreamCodec<RegistryFriendlyByteBuf, TypeStat> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BYTE, TypeStat::type,
                        ByteBufCodecs.VAR_INT, TypeStat::count,
                        ByteBufCodecs.VAR_INT, TypeStat::failed,
                        ByteBufCodecs.VAR_INT, TypeStat::averageWait,
                        ByteBufCodecs.VAR_INT, TypeStat::averageRun,
                        ByteBufCodecs.VAR_LONG, TypeStat::moved,
                        TypeStat::new);
    }

    /**
     * How many of one type settled in each part of the last hour, of the last day and of the last 7 days, oldest first
     * ({@link NetworkStatistics#counts}); empty for a period it had none in.
     */
    public record TypeCounts(byte type, int[] hour, int[] day, int[] week) {
    }

    /**
     * The Stats tab: each type over the last game hour, day and 7 days; the most Operations in flight at once this game
     * day and the tick it was reached; and the share of the orchestration capacity used in each sample of the last 2
     * game hours, oldest first, in percent.
     */
    public record Statistics(List<TypeStat> hour, List<TypeStat> day, List<TypeStat> week, int peakToday,
                             long peakAt, byte[] graph, List<TypeCounts> counts) {
        public static final Statistics EMPTY = new Statistics(List.of(), List.of(), List.of(), 0, 0L, new byte[0]);

        /** The same with nothing told of its parts of an hour, a day and a week. */
        public Statistics(final List<TypeStat> hour, final List<TypeStat> day, final List<TypeStat> week,
                          final int peakToday, final long peakAt, final byte[] graph) {
            this(hour, day, week, peakToday, peakAt, graph, List.of());
        }

        // Hand-written because the field count is past what StreamCodec.composite overloads accept.
        public static final StreamCodec<RegistryFriendlyByteBuf, Statistics> STREAM_CODEC =
                StreamCodec.of(Statistics::encode, Statistics::decode);

        private static void encode(final RegistryFriendlyByteBuf buf, final Statistics statistics) {
            for (final List<TypeStat> period : List.of(statistics.hour, statistics.day, statistics.week)) {
                TypeStat.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, period);
            }
            buf.writeVarInt(statistics.peakToday);
            buf.writeVarLong(statistics.peakAt);
            ByteBufCodecs.byteArray(MAX_GRAPH).encode(buf, statistics.graph);
            buf.writeVarInt(statistics.counts.size());
            for (final TypeCounts counts : statistics.counts) {
                buf.writeByte(counts.type());
                buf.writeVarIntArray(counts.hour());
                buf.writeVarIntArray(counts.day());
                buf.writeVarIntArray(counts.week());
            }
        }

        private static Statistics decode(final RegistryFriendlyByteBuf buf) {
            final StreamCodec<RegistryFriendlyByteBuf, List<TypeStat>> period =
                    TypeStat.STREAM_CODEC.apply(ByteBufCodecs.list());
            final List<TypeStat> hour = period.decode(buf);
            final List<TypeStat> day = period.decode(buf);
            final List<TypeStat> week = period.decode(buf);
            final int peakToday = buf.readVarInt();
            final long peakAt = buf.readVarLong();
            final byte[] graph = ByteBufCodecs.byteArray(MAX_GRAPH).decode(buf);
            final int types = buf.readVarInt();
            final List<TypeCounts> counts = new ArrayList<>();
            for (int i = 0; i < types; i++) {
                counts.add(new TypeCounts(buf.readByte(), buf.readVarIntArray(), buf.readVarIntArray(),
                        buf.readVarIntArray()));
            }
            return new Statistics(hour, day, week, peakToday, peakAt, graph, counts);
        }

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public Statistics {
            hour = List.copyOf(hour);
            day = List.copyOf(day);
            week = List.copyOf(week);
            graph = graph.clone();
            counts = List.copyOf(counts);
        }

        /** The rows of the period of {@code hours}: 1, 24 or 168. */
        public List<TypeStat> of(final int hours) {
            return hours >= WEEK_HOURS ? week : hours > 1 ? day : hour;
        }
    }

    /**
     * One frame's part of the network's index, as the map's Index view shows it (computers/docs/design/databases.md).
     *
     * @param node     the frame's node, as its row in {@code nodes} names it
     * @param first    the first letter of the kinds in its part, 0 for a
     * @param last     the last letter, 25 for z
     * @param rows     how many rows of the catalog its part holds
     * @param used     what its part takes of its memory, in bytes
     * @param capacity what its memory lends the index, in bytes
     * @param cores    the processor cores it adds
     * @param hopTicks what a lookup on its part pays to reach it, in ticks; none for the orchestrator's own
     * @param link     the cable it reaches the orchestrator by, as the cable's name is saved; empty for its own
     * @param share    the share of the lookups that land on its part, in thousandths
     */
    public record IndexFrame(String node, int first, int last, long rows, long used, long capacity, int cores,
                             int hopTicks, String link, int share) {

        public static final StreamCodec<RegistryFriendlyByteBuf, IndexFrame> STREAM_CODEC =
                StreamCodec.of(IndexFrame::encode, IndexFrame::decode);

        private static void encode(final RegistryFriendlyByteBuf buf, final IndexFrame frame) {
            buf.writeUtf(frame.node(), NODE_ID);
            buf.writeVarInt(frame.first());
            buf.writeVarInt(frame.last());
            buf.writeVarLong(frame.rows());
            buf.writeVarLong(frame.used());
            buf.writeVarLong(frame.capacity());
            buf.writeVarInt(frame.cores());
            buf.writeVarInt(frame.hopTicks());
            buf.writeUtf(frame.link(), LINK_NAME);
            buf.writeVarInt(frame.share());
        }

        private static IndexFrame decode(final RegistryFriendlyByteBuf buf) {
            return new IndexFrame(buf.readUtf(NODE_ID), buf.readVarInt(), buf.readVarInt(), buf.readVarLong(),
                    buf.readVarLong(), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(LINK_NAME),
                    buf.readVarInt());
        }
    }

    public static final CustomPacketPayload.Type<NetworkManagerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "network_manager"));

    // Hand-written because the field count is past what StreamCodec.composite overloads accept.
    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkManagerPayload> STREAM_CODEC =
            StreamCodec.of(NetworkManagerPayload::encode, NetworkManagerPayload::decode);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public NetworkManagerPayload {
        nodes = List.copyOf(nodes);
        index = List.copyOf(index);
    }

    /** A network's answer with no index parts drawn, as one without Subframes or an example shows it. */
    public NetworkManagerPayload(final IHostAddress hostPos, final String networkId, final String networkName,
                                 final List<NetworkNodeInfo> nodes, final Hardware hardware,
                                 final Statistics statistics) {
        this(hostPos, networkId, networkName, nodes, hardware, statistics, List.of());
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final NetworkManagerPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        ByteBufCodecs.stringUtf8(NETWORK_ID).encode(buf, p.networkId());
        ByteBufCodecs.stringUtf8(NetworkNames.MOST).encode(buf, p.networkName());
        NetworkNodeInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, p.nodes());
        Hardware.STREAM_CODEC.encode(buf, p.hardware());
        Statistics.STREAM_CODEC.encode(buf, p.statistics());
        IndexFrame.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, p.index());
    }

    private static NetworkManagerPayload decode(final RegistryFriendlyByteBuf buf) {
        return new NetworkManagerPayload(IHostAddress.STREAM_CODEC.decode(buf),
                ByteBufCodecs.stringUtf8(NETWORK_ID).decode(buf),
                ByteBufCodecs.stringUtf8(NetworkNames.MOST).decode(buf),
                NetworkNodeInfo.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Hardware.STREAM_CODEC.decode(buf), Statistics.STREAM_CODEC.decode(buf),
                IndexFrame.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf));
    }

    /** The same, told to the computer {@code asker}, which shows the network from where it is. */
    public NetworkManagerPayload told(final IHostAddress asker) {
        return new NetworkManagerPayload(asker, networkId, networkName, nodes, hardware, statistics, index);
    }

    @Override
    public CustomPacketPayload.Type<NetworkManagerPayload> type() {
        return TYPE;
    }
}
