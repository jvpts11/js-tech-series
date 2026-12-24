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
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: ChromoOS's Powerwash, already agreed to on the screen (computers/docs/design/operating-systems.md).
 * The machine takes everything of its owner's off the disk it runs from, leaves the system there as new and starts
 * over; whether it may is the machine's to say, whatever the screen showed.
 */
public record PowerwashPayload(IHostAddress hostPos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PowerwashPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "powerwash"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PowerwashPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, PowerwashPayload::hostPos, PowerwashPayload::new);

    @Override
    public CustomPacketPayload.Type<PowerwashPayload> type() {
        return TYPE;
    }
}
