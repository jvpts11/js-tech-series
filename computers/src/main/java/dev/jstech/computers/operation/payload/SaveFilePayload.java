/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the desktop Editor is saving a file {@code path} with {@code content} to the system
 * disk of the computer at {@code hostPos}. The server writes it via the filesystem and replies with a
 * {@link FileSavedPayload}.
 */
public record SaveFilePayload(IHostAddress hostPos, String path, String content) implements CustomPacketPayload {

    /** The most a file holds, and so the most a save or a read carries. */
    public static final int MAX_CONTENT = StoredFile.MOST_CHARS;

    public static final CustomPacketPayload.Type<SaveFilePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "save_file"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SaveFilePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, SaveFilePayload::hostPos,
                    PayloadCodecs.PATH, SaveFilePayload::path,
                    ByteBufCodecs.stringUtf8(MAX_CONTENT), SaveFilePayload::content,
                    SaveFilePayload::new);

    @Override
    public CustomPacketPayload.Type<SaveFilePayload> type() {
        return TYPE;
    }
}
