/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A game played on the machine at {@code hostPos} asks for its music, {@code on}, or for it to stop. The game asks again
 * every couple of seconds while it runs, and the machine stops the music by itself when the asking stops.
 */
public record GameMusicPayload(BlockPos hostPos, boolean on) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GameMusicPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "game_music"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GameMusicPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, GameMusicPayload::hostPos,
                    ByteBufCodecs.BOOL, GameMusicPayload::on,
                    GameMusicPayload::new);

    @Override
    public CustomPacketPayload.Type<GameMusicPayload> type() {
        return TYPE;
    }
}
