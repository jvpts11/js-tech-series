/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.wireless.NetworkWifi;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the Wi-Fi networks in reach of a device, as its Wi-Fi page lists them (the strongest first), and
 * the network a password it was given did not open, if one did not.
 *
 * @param device   the device
 * @param networks the Wi-Fi networks in reach
 * @param refused  the network, by its id, the password given did not open; empty when none was refused
 */
public record PortableWifiPayload(UUID device, List<Network> networks, String refused)
        implements CustomPacketPayload {

    /** The most networks a list carries. */
    public static final int MOST = 16;
    private static final int ID = 40;

    public static final CustomPacketPayload.Type<PortableWifiPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_wifi"));

    /**
     * One Wi-Fi network in reach.
     *
     * @param network   its id
     * @param name      what it is called
     * @param secured   whether it asks for a password
     * @param signal    how strong its signal is here, in whole percent
     * @param known     whether the device was joined to it before, and joins it by itself
     * @param connected whether the device is on it now
     */
    public record Network(String network, String name, boolean secured, int signal, boolean known,
                          boolean connected) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Network> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(ID), Network::network,
                ByteBufCodecs.stringUtf8(NetworkWifi.MOST_NAME), Network::name,
                ByteBufCodecs.BOOL, Network::secured,
                ByteBufCodecs.VAR_INT, Network::signal,
                ByteBufCodecs.BOOL, Network::known,
                ByteBufCodecs.BOOL, Network::connected,
                Network::new);
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableWifiPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableWifiPayload::device,
                    Network.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)), PortableWifiPayload::networks,
                    ByteBufCodecs.stringUtf8(ID), PortableWifiPayload::refused,
                    PortableWifiPayload::new);

    public PortableWifiPayload {
        networks = List.copyOf(networks.size() > MOST ? networks.subList(0, MOST) : networks);
    }

    @Override
    public CustomPacketPayload.Type<PortableWifiPayload> type() {
        return TYPE;
    }
}
