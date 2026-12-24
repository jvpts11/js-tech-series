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
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A recording a player is hearing is carried about: it is heard from other places from now on, without starting again.
 *
 * @param key    what is playing
 * @param places where it is heard from now, as many as it was started with and in the same order
 */
public record MediaMovePayload(String key, List<MediaPlace> places) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MediaMovePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "media_move"));

    public static final StreamCodec<ByteBuf, MediaMovePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MediaPlayPayload.MAX_KEY), MediaMovePayload::key,
            MediaCodecs.PLACE.apply(ByteBufCodecs.list(MediaPlayPayload.MAX_PLACES)), MediaMovePayload::places,
            MediaMovePayload::new);

    public MediaMovePayload {
        places = List.copyOf(places.subList(0, Math.min(places.size(), MediaPlayPayload.MAX_PLACES)));
    }

    @Override
    public CustomPacketPayload.Type<MediaMovePayload> type() {
        return TYPE;
    }
}
