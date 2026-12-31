/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what the Network Manager's Wireless tab shows of the Mainframe's network: its Wi-Fi, the name
 * every access point of it carries, its password and whether it asks for it, and each of its access points.
 *
 * @param hostPos  the Mainframe
 * @param name     the Wi-Fi's name
 * @param password its password
 * @param asks     whether it asks for the password
 * @param points   the access points of the network that are loaded
 * @param devices  what is on the network through them now
 */
public record NetworkWirelessPayload(IHostAddress hostPos, String name, String password, boolean asks,
                                     List<Point> points, List<Device> devices) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<NetworkWirelessPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "network_wireless"));

    /**
     * One access point of the network.
     *
     * @param name    what it goes by on the network's screens
     * @param pos     where it stands
     * @param era     its era, by its place among the eras
     * @param reach   how far it reaches, in blocks
     * @param devices how many devices are on the network through it now
     * @param on      whether it has its energy, and gives the Wi-Fi
     */
    public record Point(String name, BlockPos pos, int era, int reach, int devices, boolean on) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Point> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(32), Point::name,
                BlockPos.STREAM_CODEC, Point::pos,
                ByteBufCodecs.VAR_INT, Point::era,
                ByteBufCodecs.VAR_INT, Point::reach,
                ByteBufCodecs.VAR_INT, Point::devices,
                ByteBufCodecs.BOOL, Point::on,
                Point::new);
    }

    /**
     * Something on the network through the air.
     *
     * @param name    whose it is and what it is, or a computer's hostname
     * @param kind    what kind of machine it is, as the node list numbers them
     * @param era     its era's id
     * @param point   the access point it is on, by its name
     * @param blocks  how far from it, in blocks
     * @param speed   what it gets there, in items a tick
     * @param battery its battery, in percent; -1 for a computer on the mains
     */
    public record Device(String name, int kind, String era, String point, int blocks, int speed, int battery) {

        // Hand-written because the field count is past what StreamCodec.composite overloads accept.
        public static final StreamCodec<RegistryFriendlyByteBuf, Device> STREAM_CODEC = StreamCodec.of(
                (buf, device) -> {
                    buf.writeUtf(device.name);
                    buf.writeVarInt(device.kind);
                    buf.writeUtf(device.era);
                    buf.writeUtf(device.point);
                    buf.writeVarInt(device.blocks);
                    buf.writeVarInt(device.speed);
                    buf.writeVarInt(device.battery + 1);
                },
                buf -> new Device(buf.readUtf(), buf.readVarInt(), buf.readUtf(), buf.readUtf(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt() - 1));
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkWirelessPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, NetworkWirelessPayload::hostPos,
                    ByteBufCodecs.stringUtf8(NetworkWifi.MOST_NAME), NetworkWirelessPayload::name,
                    ByteBufCodecs.stringUtf8(NetworkWifi.MOST_PASSWORD), NetworkWirelessPayload::password,
                    ByteBufCodecs.BOOL, NetworkWirelessPayload::asks,
                    Point.STREAM_CODEC.apply(ByteBufCodecs.list()), NetworkWirelessPayload::points,
                    Device.STREAM_CODEC.apply(ByteBufCodecs.list()), NetworkWirelessPayload::devices,
                    NetworkWirelessPayload::new);

    public NetworkWirelessPayload {
        points = List.copyOf(points);
        devices = List.copyOf(devices);
    }

    @Override
    public CustomPacketPayload.Type<NetworkWirelessPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: the Wireless tab of the Mainframe at {@code hostPos} asks for what it shows.
     *
     * @param hostPos the Mainframe
     */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_network_wireless"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: the Wireless tab's Apply, setting the network's Wi-Fi: its name, its password and whether it
     * asks for it; a blank name keeps the one it had.
     *
     * @param hostPos  the Mainframe
     * @param name     the Wi-Fi's name
     * @param password its password
     * @param asks     whether it asks for the password
     */
    public record Set(IHostAddress hostPos, String name, String password, boolean asks) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Set> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "set_network_wifi"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Set> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Set::hostPos,
                ByteBufCodecs.stringUtf8(NetworkWifi.MOST_NAME), Set::name,
                ByteBufCodecs.stringUtf8(NetworkWifi.MOST_PASSWORD), Set::password,
                ByteBufCodecs.BOOL, Set::asks,
                Set::new);

        @Override
        public CustomPacketPayload.Type<Set> type() {
            return TYPE;
        }
    }
}
