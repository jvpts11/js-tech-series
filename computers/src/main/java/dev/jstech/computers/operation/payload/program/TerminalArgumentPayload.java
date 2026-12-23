/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** What a command of another mod's tells the terminal program it hands the terminal to, sent just ahead of it. */
public record TerminalArgumentPayload(IHostAddress hostPos, ResourceLocation program, String argument)
        implements CustomPacketPayload {

    /** The most characters it is told, twice the longest line a prompt takes. */
    public static final int MOST = 1_024;

    public static final Type<TerminalArgumentPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "terminal_argument"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TerminalArgumentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, TerminalArgumentPayload::hostPos,
                    ResourceLocation.STREAM_CODEC, TerminalArgumentPayload::program,
                    ByteBufCodecs.stringUtf8(MOST), TerminalArgumentPayload::argument,
                    TerminalArgumentPayload::new);

    @Override
    public Type<TerminalArgumentPayload> type() {
        return TYPE;
    }
}
