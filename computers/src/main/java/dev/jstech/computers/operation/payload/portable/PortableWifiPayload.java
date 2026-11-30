/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.wireless.WifiInReach;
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
public record PortableWifiPayload(UUID device, List<WifiInReach> networks, String refused)
        implements CustomPacketPayload {

    /** The most networks a list carries. */
    public static final int MOST = 16;

    public static final CustomPacketPayload.Type<PortableWifiPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_wifi"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableWifiPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableWifiPayload::device,
                    WifiInReach.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)), PortableWifiPayload::networks,
                    ByteBufCodecs.stringUtf8(WifiInReach.MOST_ID), PortableWifiPayload::refused,
                    PortableWifiPayload::new);

    public PortableWifiPayload {
        networks = List.copyOf(networks.size() > MOST ? networks.subList(0, MOST) : networks);
    }

    @Override
    public CustomPacketPayload.Type<PortableWifiPayload> type() {
        return TYPE;
    }
}
