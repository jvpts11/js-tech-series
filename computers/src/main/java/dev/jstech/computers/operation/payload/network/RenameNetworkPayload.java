/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.persistence.NetworkNames;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the name typed in the Network Manager's Rename network dialog, for the network of the Mainframe
 * at {@code hostPos}; a blank name takes the network's name away.
 */
public record RenameNetworkPayload(IHostAddress hostPos, String name) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RenameNetworkPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "rename_network"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RenameNetworkPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RenameNetworkPayload::hostPos,
                    ByteBufCodecs.stringUtf8(NetworkNames.MOST), RenameNetworkPayload::name,
                    RenameNetworkPayload::new);

    @Override
    public CustomPacketPayload.Type<RenameNetworkPayload> type() {
        return TYPE;
    }
}
