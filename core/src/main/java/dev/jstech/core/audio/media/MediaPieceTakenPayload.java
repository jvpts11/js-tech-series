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
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A player's game got a piece of a recording, of whichever, so the server may send it another: only so many are ever on
 * their way to a player, and a slow connection is never given more than it carries.
 */
public record MediaPieceTakenPayload() implements CustomPacketPayload {

    public static final MediaPieceTakenPayload INSTANCE = new MediaPieceTakenPayload();

    public static final CustomPacketPayload.Type<MediaPieceTakenPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "media_piece_taken"));

    public static final StreamCodec<ByteBuf, MediaPieceTakenPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    @Override
    public CustomPacketPayload.Type<MediaPieceTakenPayload> type() {
        return TYPE;
    }
}
