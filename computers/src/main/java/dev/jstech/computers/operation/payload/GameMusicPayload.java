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

/**
 * A game played on the machine at {@code hostPos} asks for its music, {@code on}, or for it to stop. The game asks again
 * every couple of seconds while it runs, and the machine stops the music by itself when the asking stops.
 *
 * <p>{@code playedMs} is how long the game has been played, the time it was paused or out of sight left out: the tune
 * is where the game is, so music that comes back after it stopped goes on from there rather than from the top.
 */
public record GameMusicPayload(IHostAddress hostPos, boolean on, long playedMs) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GameMusicPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "game_music"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GameMusicPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, GameMusicPayload::hostPos,
                    ByteBufCodecs.BOOL, GameMusicPayload::on,
                    ByteBufCodecs.VAR_LONG, GameMusicPayload::playedMs,
                    GameMusicPayload::new);

    @Override
    public CustomPacketPayload.Type<GameMusicPayload> type() {
        return TYPE;
    }
}
