/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio.media;

import dev.jstech.core.JsCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The server took a piece of a recording a player is sending, so the player's game may send another: only so many are
 * ever on their way, and a slow connection is never given more than it carries, which everything else the player does
 * would wait behind.
 *
 * @param token the offer the piece belongs to
 * @param taken how many of its pieces the server has taken
 */
public record MediaUploadTakenPayload(int token, int taken) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MediaUploadTakenPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "media_upload_taken"));

    public static final StreamCodec<ByteBuf, MediaUploadTakenPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MediaUploadTakenPayload::token,
            ByteBufCodecs.VAR_INT, MediaUploadTakenPayload::taken,
            MediaUploadTakenPayload::new);

    @Override
    public CustomPacketPayload.Type<MediaUploadTakenPayload> type() {
        return TYPE;
    }
}
