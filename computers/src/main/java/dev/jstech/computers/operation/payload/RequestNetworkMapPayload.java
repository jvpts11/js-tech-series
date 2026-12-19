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
 * The Network Manager's Map asking where its machines stand and how they are, again and again while it is open.
 *
 * @param hostPos the computer the Network Manager runs on
 */
public record RequestNetworkMapPayload(IHostAddress hostPos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestNetworkMapPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_network_map"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestNetworkMapPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, RequestNetworkMapPayload::hostPos,
                    RequestNetworkMapPayload::new);

    @Override
    public CustomPacketPayload.Type<RequestNetworkMapPayload> type() {
        return TYPE;
    }
}
