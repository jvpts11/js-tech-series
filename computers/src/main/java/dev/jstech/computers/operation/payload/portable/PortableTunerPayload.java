/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: what Soundfoundry shows on a portable (computers/docs/design/sound.md): the servers it can listen
 * to and the songs of the one picked, those kept on the device, what is queued and playing, and where it is heard.
 *
 * @param device  the device's id
 * @param servers the network's Soundfoundry Servers
 * @param server  the one listened to, by its id; empty for none
 * @param songs   every song it can play: the server's, then those only the device keeps
 * @param queue   what is queued, each by its place among {@code songs}, or -1 for one no longer there
 * @param now     what is playing, and how
 * @param outputs the computers of the network it can come out of
 * @param output  the one it comes out of, by its node; empty for the device's own speaker
 * @param folders the computers of the network whose music folder songs are copied from
 * @param note    what the last thing done in it came to; empty for nothing
 */
public record PortableTunerPayload(UUID device, List<Named> servers, String server, List<Song> songs,
                                   List<Integer> queue, Now now, List<Named> outputs, String output,
                                   List<Named> folders, Text note) implements CustomPacketPayload {

    /** The most songs, servers and computers listed. */
    public static final int MOST_SONGS = 320;
    public static final int MOST_QUEUED = 500;
    public static final int MOST_NAMED = 16;
    /** The longest a song is named by, and a cover. */
    public static final int MOST_REF = 512;
    private static final int MOST_WORDS = 64;

    public static final CustomPacketPayload.Type<PortableTunerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    "portable_tuner"));

    private static final StreamCodec<ByteBuf, List<Named>> NAMED = Named.STREAM_CODEC.apply(
            ByteBufCodecs.list(MOST_NAMED));
    private static final StreamCodec<ByteBuf, List<Song>> SONGS = Song.STREAM_CODEC.apply(
            ByteBufCodecs.list(MOST_SONGS));
    private static final StreamCodec<ByteBuf, List<Integer>> QUEUE = ByteBufCodecs.VAR_INT.apply(
            ByteBufCodecs.list(MOST_QUEUED));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableTunerPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                UUIDUtil.STREAM_CODEC.encode(buf, p.device());
                NAMED.encode(buf, p.servers());
                buf.writeUtf(p.server(), MOST_REF);
                SONGS.encode(buf, p.songs());
                QUEUE.encode(buf, p.queue());
                Now.STREAM_CODEC.encode(buf, p.now());
                NAMED.encode(buf, p.outputs());
                buf.writeUtf(p.output(), MOST_REF);
                NAMED.encode(buf, p.folders());
                TextCodecs.STREAM_CODEC.encode(buf, p.note());
            },
            buf -> new PortableTunerPayload(UUIDUtil.STREAM_CODEC.decode(buf), NAMED.decode(buf),
                    buf.readUtf(MOST_REF), SONGS.decode(buf), QUEUE.decode(buf), Now.STREAM_CODEC.decode(buf),
                    NAMED.decode(buf), buf.readUtf(MOST_REF), NAMED.decode(buf),
                    TextCodecs.STREAM_CODEC.decode(buf)));

    public PortableTunerPayload {
        servers = List.copyOf(servers.subList(0, Math.min(MOST_NAMED, servers.size())));
        songs = List.copyOf(songs.subList(0, Math.min(MOST_SONGS, songs.size())));
        queue = List.copyOf(queue.subList(0, Math.min(MOST_QUEUED, queue.size())));
        outputs = List.copyOf(outputs.subList(0, Math.min(MOST_NAMED, outputs.size())));
        folders = List.copyOf(folders.subList(0, Math.min(MOST_NAMED, folders.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableTunerPayload> type() {
        return TYPE;
    }

    /** The song queued at {@code place}, or null when there is none there, or it is no longer to be had. */
    @Nullable
    public Song queued(final int place) {
        final int at = place >= 0 && place < queue.size() ? queue.get(place) : -1;
        return at >= 0 && at < songs.size() ? songs.get(at) : null;
    }

    /** The song it is on, or null for none. */
    @Nullable
    public Song playing() {
        return queued(now.at());
    }

    /** What the server listened to, or the computer it comes out of, is called; empty for none. */
    public static String nameOf(final List<Named> among, final String id) {
        for (final Named one : among) {
            if (one.id().equals(id)) {
                return one.name();
            }
        }
        return "";
    }

    /** A server or a computer: what it is known by, and what it is called. */
    public record Named(String id, String name) {

        public static final StreamCodec<ByteBuf, Named> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_REF), Named::id,
                ByteBufCodecs.stringUtf8(MOST_WORDS * 3), Named::name,
                Named::new);

        public Named {
            name = TextBounds.clip(name, MOST_WORDS);
        }
    }

    /**
     * A song as the app lists it.
     *
     * @param ref    what it is played by
     * @param title  its title, or its file's name when it has none
     * @param artist who plays it, empty when unknown
     * @param millis how long it runs
     * @param cover  what its cover is asked for by; empty for none
     * @param liked  whether the player likes it
     * @param kept   whether it is kept on the device
     */
    public record Song(String ref, String title, String artist, long millis, String cover, boolean liked,
                       boolean kept) {

        public static final StreamCodec<ByteBuf, Song> STREAM_CODEC = StreamCodec.of(
                (buf, s) -> {
                    ByteBufCodecs.stringUtf8(MOST_REF).encode(buf, s.ref());
                    ByteBufCodecs.stringUtf8(MOST_WORDS * 3).encode(buf, s.title());
                    ByteBufCodecs.stringUtf8(MOST_WORDS * 3).encode(buf, s.artist());
                    ByteBufCodecs.VAR_LONG.encode(buf, s.millis());
                    ByteBufCodecs.stringUtf8(MOST_REF).encode(buf, s.cover());
                    ByteBufCodecs.VAR_INT.encode(buf, (s.liked() ? 1 : 0) | (s.kept() ? 2 : 0));
                },
                buf -> {
                    final String ref = ByteBufCodecs.stringUtf8(MOST_REF).decode(buf);
                    final String title = ByteBufCodecs.stringUtf8(MOST_WORDS * 3).decode(buf);
                    final String artist = ByteBufCodecs.stringUtf8(MOST_WORDS * 3).decode(buf);
                    final long millis = ByteBufCodecs.VAR_LONG.decode(buf);
                    final String cover = ByteBufCodecs.stringUtf8(MOST_REF).decode(buf);
                    final int marks = ByteBufCodecs.VAR_INT.decode(buf);
                    return new Song(ref, title, artist, millis, cover, (marks & 1) != 0, (marks & 2) != 0);
                });

        public Song {
            title = TextBounds.clip(title, MOST_WORDS);
            artist = TextBounds.clip(artist, MOST_WORDS);
            millis = Math.max(0L, millis);
        }
    }

    /**
     * What is playing, and how.
     *
     * @param at       the song's place in the queue, -1 for none
     * @param playing  whether it plays, rather than being paused or stopped
     * @param position how far into it, in milliseconds
     * @param shuffle  whether the queue is played in no order
     * @param repeat   whether it goes round from its end
     */
    public record Now(int at, boolean playing, long position, boolean shuffle, boolean repeat) {

        public static final StreamCodec<ByteBuf, Now> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Now::at,
                ByteBufCodecs.BOOL, Now::playing,
                ByteBufCodecs.VAR_LONG, Now::position,
                ByteBufCodecs.BOOL, Now::shuffle,
                ByteBufCodecs.BOOL, Now::repeat,
                Now::new);

        public Now {
            position = Math.max(0L, position);
        }
    }
}
