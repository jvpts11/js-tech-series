/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * An open Network Manager asks how the network and its machines are, once a second while it is on a page that shows it.
 *
 * @param hostPos the Mainframe whose window it is
 * @param picked  the id of the machine whose last hour is wanted too, or empty for none
 */
public record RequestNetworkPulsePayload(IHostAddress hostPos, String picked) implements CustomPacketPayload {

    private static final int ID_LENGTH = 64;
    public static final Type<RequestNetworkPulsePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            JsComputers.MODID, "request_network_pulse"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestNetworkPulsePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestNetworkPulsePayload::hostPos,
                    ByteBufCodecs.stringUtf8(ID_LENGTH), RequestNetworkPulsePayload::picked,
                    RequestNetworkPulsePayload::new);

    @Override
    public Type<RequestNetworkPulsePayload> type() {
        return TYPE;
    }
}
