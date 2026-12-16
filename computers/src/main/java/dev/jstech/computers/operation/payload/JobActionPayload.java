/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: pause, resume, or delete a saved job by name from the Automation Manager.
 */
public record JobActionPayload(IHostAddress host, IHostAddress monitorPos, String name, int action)
        implements CustomPacketPayload {

    public static final int ACTION_PAUSE = 0;
    public static final int ACTION_RESUME = 1;
    public static final int ACTION_DELETE = 2;

    public static final CustomPacketPayload.Type<JobActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "job_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, JobActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, JobActionPayload::host,
                    IHostAddress.STREAM_CODEC, JobActionPayload::monitorPos,
                    ByteBufCodecs.stringUtf8(IqlDefinition.MAX_NAME), JobActionPayload::name,
                    ByteBufCodecs.VAR_INT, JobActionPayload::action,
                    JobActionPayload::new);

    @Override
    public CustomPacketPayload.Type<JobActionPayload> type() {
        return TYPE;
    }
}
