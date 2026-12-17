/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A task manager asking for a page of its machine's processes, from {@code offset}: what keeps the processes worked
 * out only while one is open to read them.
 */
public record RequestProcessTablePayload(IHostAddress hostPos, int offset) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestProcessTablePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_process_table"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestProcessTablePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestProcessTablePayload::hostPos,
                    ByteBufCodecs.VAR_INT, RequestProcessTablePayload::offset,
                    RequestProcessTablePayload::new);

    @Override
    public CustomPacketPayload.Type<RequestProcessTablePayload> type() {
        return TYPE;
    }
}
