/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.StarredFiles;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what is starred on a computer, for the file manager that lists it, sent with each folder it opens.
 *
 * @param host    the computer
 * @param starred the files and folders, as {@link StarredFiles#encode} writes each
 */
public record StarredFilesPayload(IHostAddress host, List<String> starred) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StarredFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "starred_files"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StarredFilesPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, StarredFilesPayload::host,
            ByteBufCodecs.stringUtf8(StarredFiles.MOST_LETTERS).apply(ByteBufCodecs.list(StarredFiles.MOST)),
            StarredFilesPayload::starred,
            StarredFilesPayload::new);

    public StarredFilesPayload {
        starred = List.copyOf(starred);
    }

    @Override
    public CustomPacketPayload.Type<StarredFilesPayload> type() {
        return TYPE;
    }
}
