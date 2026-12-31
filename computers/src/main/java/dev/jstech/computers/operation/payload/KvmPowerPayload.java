/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the player pressed the power button of the machine in rack row {@code slot} on the KVM Switch's
 * bar, or, with {@link #ONLY_ASKS}, the bar asks how its machines stand now. Either way the bar is told.
 */
public record KvmPowerPayload(IHostAddress rackPos, IHostAddress monitorPos, int slot)
        implements CustomPacketPayload {

    /** The row that is none: nothing is pressed. */
    public static final int ONLY_ASKS = -1;

    public static final CustomPacketPayload.Type<KvmPowerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "kvm_power"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KvmPowerPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, KvmPowerPayload::rackPos,
                    IHostAddress.STREAM_CODEC, KvmPowerPayload::monitorPos,
                    ByteBufCodecs.VAR_INT, KvmPowerPayload::slot,
                    KvmPowerPayload::new);

    @Override
    public CustomPacketPayload.Type<KvmPowerPayload> type() {
        return TYPE;
    }
}
