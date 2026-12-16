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
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Files app on a desktop wants the listing of directory {@code dir} on the
 * system disk of the computer at {@code hostPos}. The server replies with a {@link DiskFilesPayload}.
 */
public record RequestDiskFilesPayload(IHostAddress hostPos, String dir) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestDiskFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_disk_files"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestDiskFilesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestDiskFilesPayload::hostPos,
                    PayloadCodecs.PATH, RequestDiskFilesPayload::dir,
                    RequestDiskFilesPayload::new);

    @Override
    public CustomPacketPayload.Type<RequestDiskFilesPayload> type() {
        return TYPE;
    }
}
