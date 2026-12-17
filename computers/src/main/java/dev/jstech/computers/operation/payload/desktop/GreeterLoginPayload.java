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
 * Logging in through a Linux greeter in the session chosen: the machine remembers it, and comes up in it now when it
 * is another desktop than the one it started.
 *
 * @param hostPos    the machine
 * @param monitorPos the monitor the greeter was on, which opens the desktop again in another session
 * @param session    the session chosen ({@code jsc:kde_plasma|1})
 */
public record GreeterLoginPayload(IHostAddress hostPos, IHostAddress monitorPos, String session)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GreeterLoginPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "greeter_login"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GreeterLoginPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, GreeterLoginPayload::hostPos,
                    IHostAddress.STREAM_CODEC, GreeterLoginPayload::monitorPos,
                    ByteBufCodecs.stringUtf8(80), GreeterLoginPayload::session,
                    GreeterLoginPayload::new);

    @Override
    public CustomPacketPayload.Type<GreeterLoginPayload> type() {
        return TYPE;
    }
}
