/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what quinceOS's recovery says of the choice made in it, which is why it did not go on.
 *
 * @param host  the machine
 * @param words the sentence, shown in the recovery's own window
 */
public record RecoveryAnswerPayload(IHostAddress host, Text words) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RecoveryAnswerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "recovery_answer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RecoveryAnswerPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, RecoveryAnswerPayload::host,
                    TextCodecs.STREAM_CODEC, RecoveryAnswerPayload::words, RecoveryAnswerPayload::new);

    @Override
    public CustomPacketPayload.Type<RecoveryAnswerPayload> type() {
        return TYPE;
    }
}
