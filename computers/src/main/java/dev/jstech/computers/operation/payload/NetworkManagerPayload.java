/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the snapshot the desktop Network Manager draws: the short network id and the name its players
 * gave it (empty for none), every node on
 * it, the hardware totals and the last hour's Operation statistics. The Devices and Map tabs read the node
 * list, Hardware the totals, Stats the statistics; Processes and Log arrive by their own payloads. Sent in
 * reply to {@link RequestNetworkManagerPayload}.
 */
public record NetworkManagerPayload(IHostAddress hostPos, String networkId, String networkName,
                                    List<NetworkNodeInfo> nodes, Hardware hardware, Statistics statistics)
        implements CustomPacketPayload {

    public static final int MAX_NODES = 128;
    public static final int MAX_STAT_TYPES = 16;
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
     * The Stats tab: each type over the last game hour, day and 7 days; the most Operations in flight at once this game
     * day and the tick it was reached; and the share of the orchestration capacity used in each sample of the last 2
     * game hours, oldest first, in percent.
     */
    public record Statistics(List<TypeStat> hour, List<TypeStat> day, List<TypeStat> week, int peakToday,
                             long peakAt, byte[] graph) {
        public static final Statistics EMPTY = new Statistics(List.of(), List.of(), List.of(), 0, 0L, new byte[0]);

        public static final StreamCodec<RegistryFriendlyByteBuf, Statistics> STREAM_CODEC =
                StreamCodec.composite(
                        TypeStat.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_STAT_TYPES)), Statistics::hour,
                        TypeStat.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_STAT_TYPES)), Statistics::day,
                        TypeStat.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_STAT_TYPES)), Statistics::week,
                        ByteBufCodecs.VAR_INT, Statistics::peakToday,
                        ByteBufCodecs.VAR_LONG, Statistics::peakAt,
                        ByteBufCodecs.byteArray(MAX_GRAPH), Statistics::graph,
                        Statistics::new);

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public Statistics {
            hour = List.copyOf(hour);
            day = List.copyOf(day);
            week = List.copyOf(week);
            graph = graph.clone();
        }

        /** The rows of the period of {@code hours}: 1, 24 or 168. */
        public List<TypeStat> of(final int hours) {
            return hours >= WEEK_HOURS ? week : hours > 1 ? day : hour;
        }
    }

    public static final CustomPacketPayload.Type<NetworkManagerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "network_manager"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkManagerPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, NetworkManagerPayload::hostPos,
                    ByteBufCodecs.stringUtf8(48), NetworkManagerPayload::networkId,
                    ByteBufCodecs.stringUtf8(NetworkNames.MOST), NetworkManagerPayload::networkName,
                    NetworkNodeInfo.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_NODES)), NetworkManagerPayload::nodes,
                    Hardware.STREAM_CODEC, NetworkManagerPayload::hardware,
                    Statistics.STREAM_CODEC, NetworkManagerPayload::statistics,
                    NetworkManagerPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public NetworkManagerPayload {
        nodes = List.copyOf(nodes);
    }

    @Override
    public CustomPacketPayload.Type<NetworkManagerPayload> type() {
        return TYPE;
    }
}
