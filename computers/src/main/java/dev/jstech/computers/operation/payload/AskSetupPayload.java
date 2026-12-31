/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A Setup window come back to, asking how the setup it shows stands now.
 *
 * <p>A setup is the machine's and goes on with nobody at the glass; whoever left it midway still holds the last word
 * they heard, and the ones said meanwhile went to nobody. The answer is a {@link SetupProgressPayload}: how far it is,
 * or how it ended.
 *
 * @param hostPos   the machine
 * @param programId the program the window sets up
 */
public record AskSetupPayload(IHostAddress hostPos, String programId) implements CustomPacketPayload {

    private static final int MAX_ID = 64;

    public static final CustomPacketPayload.Type<AskSetupPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "ask_setup"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AskSetupPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                buf.writeUtf(TextBounds.clip(p.programId(), MAX_ID), MAX_ID);
            }, buf -> new AskSetupPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MAX_ID)));

    @Override
    public CustomPacketPayload.Type<AskSetupPayload> type() {
        return TYPE;
    }
}
