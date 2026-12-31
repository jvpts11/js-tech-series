/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PayloadCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a request typed to Frames 12's Autopilot on the machine at {@code hostPos}, or the same request
 * again with the player's yes to what it planned for their files.
 *
 * @param hostPos   the machine
 * @param request   what was asked, as typed
 * @param confirmed whether the player said yes to the files it would change
 */
public record AskAutopilotPayload(IHostAddress hostPos, String request, boolean confirmed)
        implements CustomPacketPayload {

    /** The longest request the box takes: a question with the longest place of a file in it. */
    public static final int MOST_REQUEST = PayloadCodecs.MOST_PATH + 20;

    public static final CustomPacketPayload.Type<AskAutopilotPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "ask_autopilot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AskAutopilotPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, AskAutopilotPayload::hostPos,
                    ByteBufCodecs.stringUtf8(MOST_REQUEST), AskAutopilotPayload::request,
                    ByteBufCodecs.BOOL, AskAutopilotPayload::confirmed,
                    AskAutopilotPayload::new);

    @Override
    public CustomPacketPayload.Type<AskAutopilotPayload> type() {
        return TYPE;
    }
}
