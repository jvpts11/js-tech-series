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
 * Client to server: a button of the immersion tank's screen at {@code tankPos} pressed, {@link #POWER} for its power
 * button (its servers all off, or all on) or {@link #PUMP} for its pump's switch.
 */
public record ImmersionTankPayload(BlockPos tankPos, int action) implements CustomPacketPayload {

    public static final int POWER = 0;
    public static final int PUMP = 1;

    public static final CustomPacketPayload.Type<ImmersionTankPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "immersion_tank"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ImmersionTankPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ImmersionTankPayload::tankPos,
                    ByteBufCodecs.VAR_INT, ImmersionTankPayload::action,
                    ImmersionTankPayload::new);

    @Override
    public CustomPacketPayload.Type<ImmersionTankPayload> type() {
        return TYPE;
    }
}
