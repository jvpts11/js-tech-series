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

import java.util.List;

/**
 * Server to client: the network's recent Operations log (newest first), sent when a Monitor terminal opens the
 * Operations tab so it can list them with provenance, for the screen of the computer at {@code host}.
 */
public record OperationsLogPayload(IHostAddress host, List<OperationRecord> operations)
        implements CustomPacketPayload {

    /* As many as a Mainframe keeps; a log this long is split on the wire, as any large payload is. */
    public static final int MAX = 256;

    public static final CustomPacketPayload.Type<OperationsLogPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "operations_log"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OperationsLogPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, OperationsLogPayload::host,
                    OperationRecord.STREAM_CODEC.apply(ByteBufCodecs.list(MAX)), OperationsLogPayload::operations,
                    OperationsLogPayload::new);

    /*
     * Copied, because this is built from the log the network keeps and then written to the client while the
     * network goes on adding to it. What the terminal shows is the log as it was when it was sent.
     */
    public OperationsLogPayload {
        operations = List.copyOf(operations);
    }

    @Override
    public CustomPacketPayload.Type<OperationsLogPayload> type() {
        return TYPE;
    }
}
