/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a Sun Ray unit with no card in it, used: show its waiting screen, with the unit's name and the
 * server that answered it.
 *
 * @param unit   the unit's name
 * @param server the Sun Ray server's name
 */
public record SunRayWaitingPayload(String unit, String server) implements CustomPacketPayload {

    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<SunRayWaitingPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "sun_ray_waiting"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SunRayWaitingPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.stringUtf8(TEXT_MAX), SunRayWaitingPayload::unit,
                    ByteBufCodecs.stringUtf8(TEXT_MAX), SunRayWaitingPayload::server,
                    SunRayWaitingPayload::new);

    @Override
    public CustomPacketPayload.Type<SunRayWaitingPayload> type() {
        return TYPE;
    }
}
