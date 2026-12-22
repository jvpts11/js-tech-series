/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.PortableSongs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: what a portable's music player shows (computers/docs/design/wireless.md): the songs on the device,
 * the one it is on and how far into it, and the computers of its network songs can be copied from.
 *
 * @param device     the device's id
 * @param songs      the songs on it, in the order they came
 * @param current    the song it is on, -1 for none
 * @param playing    whether that song is playing rather than paused or stopped
 * @param positionMs how far into it, in milliseconds
 * @param targets    the computers of its network with a music folder to copy from
 * @param note       what the last thing done in it came to; empty for nothing
 * @param other      the song Soundfoundry plays on the device instead, which its buttons then run; empty for none
 */
public record PortableMusicPayload(UUID device, List<Song> songs, int current, boolean playing, long positionMs,
                                   List<PortableGalleryPayload.Target> targets, Text note, Optional<Song> other)
        implements CustomPacketPayload {

    private static final int MOST_WORDS = 64;

    public static final CustomPacketPayload.Type<PortableMusicPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    "portable_music"));

    private static final StreamCodec<ByteBuf, List<Song>> SONGS =
            Song.STREAM_CODEC.apply(ByteBufCodecs.list(PortableSongs.MOST_SONGS));
    private static final StreamCodec<ByteBuf, Optional<Song>> OTHER = ByteBufCodecs.optional(Song.STREAM_CODEC);
    private static final StreamCodec<ByteBuf, List<PortableGalleryPayload.Target>> TARGETS =
            PortableGalleryPayload.Target.STREAM_CODEC.apply(ByteBufCodecs.list(PortableGalleryPayload.MOST_TARGETS));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableMusicPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                UUIDUtil.STREAM_CODEC.encode(buf, p.device());
                SONGS.encode(buf, p.songs());
                buf.writeVarInt(p.current());
                buf.writeBoolean(p.playing());
                buf.writeVarLong(p.positionMs());
                TARGETS.encode(buf, p.targets());
                TextCodecs.STREAM_CODEC.encode(buf, p.note());
                OTHER.encode(buf, p.other());
            },
            buf -> new PortableMusicPayload(UUIDUtil.STREAM_CODEC.decode(buf), SONGS.decode(buf), buf.readVarInt(),
                    buf.readBoolean(), buf.readVarLong(), TARGETS.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                    OTHER.decode(buf)));

    public PortableMusicPayload {
        songs = List.copyOf(songs.subList(0, Math.min(PortableSongs.MOST_SONGS, songs.size())));
        targets = List.copyOf(targets.subList(0, Math.min(PortableGalleryPayload.MOST_TARGETS, targets.size())));
        positionMs = Math.max(0L, positionMs);
    }

    @Override
    public CustomPacketPayload.Type<PortableMusicPayload> type() {
        return TYPE;
    }

    /** The song it is on, or null for none. */
    @Nullable
    public Song currentSong() {
        if (other.isPresent()) {
            return other.get();
        }
        return current >= 0 && current < songs.size() ? songs.get(current) : null;
    }

    /**
     * A song as the player lists it.
     *
     * @param title  its title, or its file's name when it has none
     * @param artist who plays it, empty when unknown
     * @param millis how long it runs
     */
    public record Song(String title, String artist, long millis) {

        public static final StreamCodec<ByteBuf, Song> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_WORDS * 3), Song::title,
                ByteBufCodecs.stringUtf8(MOST_WORDS * 3), Song::artist,
                ByteBufCodecs.VAR_LONG, Song::millis,
                Song::new);

        public Song {
            title = TextBounds.clip(title, MOST_WORDS);
            artist = TextBounds.clip(artist, MOST_WORDS);
            millis = Math.max(0L, millis);
        }
    }
}
