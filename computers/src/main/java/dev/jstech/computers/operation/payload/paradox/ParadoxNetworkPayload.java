/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a network as Visual Paradox draws it: what the Network Manager tells of its machines, its map and
 * how busy it is, the runs of cable between its machines, and its racks row by row.
 *
 * @param host  the computer that asked
 * @param told  its machines, and what it is called
 * @param map   where each stands and what it hangs from
 * @param pulse how busy each is, and its services
 * @param runs  the runs of cable
 * @param room  its racks, and how many crafts are under way
 */
public record ParadoxNetworkPayload(IHostAddress host, NetworkManagerPayload told, NetworkMapPayload map,
                                    NetworkPulsePayload pulse, List<Run> runs, Room room)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxNetworkPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_network"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxNetworkPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ParadoxNetworkPayload::host,
                    NetworkManagerPayload.STREAM_CODEC, ParadoxNetworkPayload::told,
                    NetworkMapPayload.STREAM_CODEC, ParadoxNetworkPayload::map,
                    NetworkPulsePayload.STREAM_CODEC, ParadoxNetworkPayload::pulse,
                    Run.STREAM_CODEC.apply(ByteBufCodecs.list()), ParadoxNetworkPayload::runs,
                    Room.STREAM_CODEC, ParadoxNetworkPayload::room,
                    ParadoxNetworkPayload::new);

    public ParadoxNetworkPayload {
        runs = List.copyOf(runs);
    }

    /**
     * What its server room is at.
     *
     * @param racks  its racks
     * @param crafts how many crafts it is making or has waiting
     */
    public record Room(List<Rack> racks, int crafts) {

        static final StreamCodec<ByteBuf, Room> STREAM_CODEC = StreamCodec.composite(
                Rack.STREAM_CODEC.apply(ByteBufCodecs.list()), Room::racks,
                ByteBufCodecs.VAR_INT, Room::crafts,
                Room::new);

        public Room {
            racks = List.copyOf(racks);
        }
    }

    @Override
    public CustomPacketPayload.Type<ParadoxNetworkPayload> type() {
        return TYPE;
    }

    /**
     * A run of one cable, from a machine or a place where cables meet to the next.
     *
     * @param from   one end: a machine by its short id, or a meeting place, which begins with {@code +}
     * @param to     the other
     * @param link   the cable, by its serialized name; empty for no cable at all, a machine beside its meeting place
     * @param blocks how long it is
     */
    public record Run(String from, String to, String link, int blocks) {

        static final StreamCodec<ByteBuf, Run> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Run::from,
                ByteBufCodecs.STRING_UTF8, Run::to,
                ByteBufCodecs.STRING_UTF8, Run::link,
                ByteBufCodecs.VAR_INT, Run::blocks,
                Run::new);
    }

    /**
     * A rack.
     *
     * @param name  what it is called, or empty
     * @param pos   where it stands, packed
     * @param item  the item that shows it
     * @param sheds the heat it takes away, in watts
     * @param ups   the minutes its UPS would carry it now; 0 with none
     * @param rows  what is mounted in it, from the top
     */
    public record Rack(String name, long pos, String item, int sheds, long ups, List<Row> rows) {

        static final StreamCodec<ByteBuf, Rack> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Rack::name,
                ByteBufCodecs.VAR_LONG, Rack::pos,
                ByteBufCodecs.STRING_UTF8, Rack::item,
                ByteBufCodecs.VAR_INT, Rack::sheds,
                ByteBufCodecs.VAR_LONG, Rack::ups,
                Row.STREAM_CODEC.apply(ByteBufCodecs.list()), Rack::rows,
                Rack::new);

        public Rack {
            rows = List.copyOf(rows);
        }
    }

    /**
     * What is mounted in a rack.
     *
     * @param row    its first row, from 0 at the top
     * @param height how many rows it takes
     * @param item   the item it is
     * @param name   what the network calls it, or empty
     * @param watts  what it draws
     * @param sheds  the heat it takes away, for what cools the rack
     */
    public record Row(int row, int height, String item, String name, int watts, int sheds) {

        static final StreamCodec<ByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Row::row,
                ByteBufCodecs.VAR_INT, Row::height,
                ByteBufCodecs.STRING_UTF8, Row::item,
                ByteBufCodecs.STRING_UTF8, Row::name,
                ByteBufCodecs.VAR_INT, Row::watts,
                ByteBufCodecs.VAR_INT, Row::sheds,
                Row::new);
    }
}
