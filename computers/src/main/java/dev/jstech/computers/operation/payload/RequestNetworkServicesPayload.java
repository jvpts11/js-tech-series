/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Network Manager on the Mainframe at {@code hostPos} asks what its Services tab shows. The
 * server replies with a {@link NetworkServicesPayload}.
 */
public record RequestNetworkServicesPayload(IHostAddress hostPos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestNetworkServicesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_network_services"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestNetworkServicesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestNetworkServicesPayload::hostPos,
                    RequestNetworkServicesPayload::new);

    @Override
    public CustomPacketPayload.Type<RequestNetworkServicesPayload> type() {
        return TYPE;
    }
}
