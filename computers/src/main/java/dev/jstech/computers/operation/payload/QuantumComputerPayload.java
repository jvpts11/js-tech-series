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
 * Client to server: a button of the console of the quantum computer at {@code computerPos} pressed, {@link #POWER} for
 * its power button or {@link #CALIBRATE} for its calibration's switch.
 */
public record QuantumComputerPayload(BlockPos computerPos, int action) implements CustomPacketPayload {

    public static final int POWER = 0;
    public static final int CALIBRATE = 1;

    public static final CustomPacketPayload.Type<QuantumComputerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "quantum_computer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuantumComputerPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, QuantumComputerPayload::computerPos,
                    ByteBufCodecs.VAR_INT, QuantumComputerPayload::action,
                    QuantumComputerPayload::new);

    @Override
    public CustomPacketPayload.Type<QuantumComputerPayload> type() {
        return TYPE;
    }
}
