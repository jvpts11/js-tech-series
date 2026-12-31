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
 * Client to server: the Services page of the Network Manager at {@code hostPos} starts or stops a service on a machine
 * of its network.
 *
 * @param hostPos the Mainframe
 * @param node    the machine, by its short id
 * @param program the service: a program's id, or the name of a service somebody wrote there
 * @param run     whether to start it, rather than stop it
 */
public record NetworkServicePayload(IHostAddress hostPos, String node, String program, boolean run)
        implements CustomPacketPayload {

    private static final int MOST_ID = 36;
    private static final int MOST_NAME = 256;

    public static final CustomPacketPayload.Type<NetworkServicePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "network_service"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkServicePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, NetworkServicePayload::hostPos,
                    ByteBufCodecs.stringUtf8(MOST_ID), NetworkServicePayload::node,
                    ByteBufCodecs.stringUtf8(MOST_NAME), NetworkServicePayload::program,
                    ByteBufCodecs.BOOL, NetworkServicePayload::run,
                    NetworkServicePayload::new);

    @Override
    public CustomPacketPayload.Type<NetworkServicePayload> type() {
        return TYPE;
    }
}
