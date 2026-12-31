/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Client to server: Visual Paradox reads the network the computer at {@code host} is on, to draw it. */
public record RequestParadoxNetworkPayload(IHostAddress host) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestParadoxNetworkPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_paradox_network"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestParadoxNetworkPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, RequestParadoxNetworkPayload::host,
                    RequestParadoxNetworkPayload::new);

    @Override
    public CustomPacketPayload.Type<RequestParadoxNetworkPayload> type() {
        return TYPE;
    }
}
