/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.benchmark;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a benchmark asks how its machine stands, or has it do something.
 *
 * @param program which benchmark asks, and {@code action} what of it
 * @param number  the minutes of a stress test, or the run it is about, by its number on the machine
 */
public record BenchActPayload(IHostAddress host, byte program, byte action, int number)
        implements CustomPacketPayload {

    /** The benchmarks. */
    public static final byte NERDBENCH = 0;
    public static final byte THREEDMARC = 1;
    public static final byte MORTON = 2;
    /** Only asks. */
    public static final byte LOOK = 0;
    /** Begins the benchmark; for Morton, a few runs, or an hour of them with 1. */
    public static final byte RUN = 1;
    public static final byte STRESS = 2;
    public static final byte STOP = 3;
    /** Sends a run to the server's list. */
    public static final byte SEND = 4;
    public static final byte FORGET = 5;
    /** Prints Morton's sheet on the machine's printer. */
    public static final byte PRINT = 6;

    public static final CustomPacketPayload.Type<BenchActPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "bench_act"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BenchActPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, BenchActPayload::host,
            ByteBufCodecs.BYTE, BenchActPayload::program,
            ByteBufCodecs.BYTE, BenchActPayload::action,
            ByteBufCodecs.VAR_INT, BenchActPayload::number,
            BenchActPayload::new);

    @Override
    public CustomPacketPayload.Type<BenchActPayload> type() {
        return TYPE;
    }
}
