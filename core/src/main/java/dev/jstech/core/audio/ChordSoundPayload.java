/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.audio;

import dev.jstech.core.JsCore;
import dev.jstech.core.audio.pcm.Tone;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

/**
 * A synthesised sound of several lines of notes at once, a chord or a tune in parts, the server sends to the players
 * who hear it, as {@link ToneSoundPayload} is of one line. The client mixes the lines into one sound, since the game
 * streams only a few at a time.
 *
 * @param sound the declared sound of the world it is played as, made as it plays, for its channel and its subtitle
 * @param x     where it comes from
 * @param y     where it comes from
 * @param z     where it comes from
 * @param parts the lines, each its notes in order, all beginning together
 * @param voice the voice of a sound device it plays in, which the server can stop it by ({@link ToneStopPayload}), or
 *              {@code ""} for notes nothing stops
 */
@ApiStatus.Experimental
public record ChordSoundPayload(ResourceLocation sound, double x, double y, double z, List<List<Tone>> parts,
                                String voice) implements CustomPacketPayload {

    /** The most lines one payload carries. */
    public static final int MAX_PARTS = 16;

    public static final CustomPacketPayload.Type<ChordSoundPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "chord_sound"));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<List<Tone>>> PARTS =
            ToneSoundPayload.TONES.apply(ByteBufCodecs.list(MAX_PARTS));

    public static final StreamCodec<RegistryFriendlyByteBuf, ChordSoundPayload> STREAM_CODEC =
            StreamCodec.of(ChordSoundPayload::encode, ChordSoundPayload::decode);

    /* Cut to what the wire takes here, since a string past its cap throws as it is sent. */
    public ChordSoundPayload {
        parts = parts.stream().map(List::copyOf).toList();
        voice = voice.length() <= ToneSoundPayload.MAX_VOICE ? voice : voice.substring(0, ToneSoundPayload.MAX_VOICE);
    }

    @Override
    public CustomPacketPayload.Type<ChordSoundPayload> type() {
        return TYPE;
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final ChordSoundPayload payload) {
        ResourceLocation.STREAM_CODEC.encode(buf, payload.sound);
        buf.writeDouble(payload.x);
        buf.writeDouble(payload.y);
        buf.writeDouble(payload.z);
        PARTS.encode(buf, payload.parts);
        buf.writeUtf(payload.voice, ToneSoundPayload.MAX_VOICE);
    }

    private static ChordSoundPayload decode(final RegistryFriendlyByteBuf buf) {
        return new ChordSoundPayload(ResourceLocation.STREAM_CODEC.decode(buf), buf.readDouble(), buf.readDouble(),
                buf.readDouble(), PARTS.decode(buf), buf.readUtf(ToneSoundPayload.MAX_VOICE));
    }
}
