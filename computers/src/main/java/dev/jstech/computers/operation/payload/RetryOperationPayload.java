/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The Network Interactor's Retry on a settled Operation of the log that did not go through whole: its statement run
 * again by the computer the Interactor runs on, the new Operation written as a RETRY of it.
 *
 * @param host        the computer the Interactor runs on
 * @param monitorPos  the screen it shows on
 * @param operationId the settled Operation
 */
public record RetryOperationPayload(IHostAddress host, IHostAddress monitorPos, UUID operationId)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RetryOperationPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "retry_operation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RetryOperationPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RetryOperationPayload::host,
                    IHostAddress.STREAM_CODEC, RetryOperationPayload::monitorPos,
                    UUIDUtil.STREAM_CODEC, RetryOperationPayload::operationId,
                    RetryOperationPayload::new);

    @Override
    public CustomPacketPayload.Type<RetryOperationPayload> type() {
        return TYPE;
    }
}
