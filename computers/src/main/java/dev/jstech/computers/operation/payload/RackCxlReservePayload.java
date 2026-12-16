/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: pin a reserve of the rack's CXL pools for the server whose unit tops at {@code slot} in the rack at
 * {@code rackPos}, {@code reserveMb} megabytes of memory and {@code reserveCards} cards, from the RESERVE line of the
 * rack screen's server card; zero for both lets it go.
 */
public record RackCxlReservePayload(BlockPos rackPos, int slot, long reserveMb, int reserveCards)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RackCxlReservePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "rack_cxl_reserve"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RackCxlReservePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, RackCxlReservePayload::rackPos,
                    ByteBufCodecs.VAR_INT, RackCxlReservePayload::slot,
                    ByteBufCodecs.VAR_LONG, RackCxlReservePayload::reserveMb,
                    ByteBufCodecs.VAR_INT, RackCxlReservePayload::reserveCards,
                    RackCxlReservePayload::new);

    @Override
    public CustomPacketPayload.Type<RackCxlReservePayload> type() {
        return TYPE;
    }
}
