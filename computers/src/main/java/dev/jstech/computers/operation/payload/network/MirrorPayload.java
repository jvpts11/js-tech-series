/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The Mirror Server program's traffic (computers/docs/design/internet.md). Client to server: what its window asks for
 * ({@link Ask}, {@link Expand}, {@link OffersAsk}) and what it does ({@link Act}). Server to client: the mirror
 * ({@link View}), what a repository lacks ({@link Missing}) and what can be uploaded into one ({@link Offers}).
 */
public final class MirrorPayload {

    /** The longest name, address or label carried. */
    public static final int MOST_TEXT = 128;
    /** The most rows a list carries. */
    public static final int MOST_ROWS = 500;
    /** An upload of the medium in the mirror's drives into a repository. */
    public static final int UPLOAD_MEDIUM = 0;
    /** An upload of what the computer named in the argument installed. */
    public static final int UPLOAD_COMPUTER = 1;
    /** A sync of what a repository lacks from the mirrors that hold it. */
    public static final int SYNC_MISSING = 2;
    /** A sync from the mirror at the address in the argument, which Sync now goes on using. */
    public static final int SYNC_FROM = 3;
    /** A sync from the mirror chosen last. */
    public static final int SYNC_NOW = 4;
    /** Stops what the mirror is filling. */
    public static final int CANCEL = 5;
    /** Restores from the tape of a complete mirror in the network's tape library. */
    public static final int RESTORE = 6;
    /**
     * Makes a player's repository named as the repository says, the argument its publishers, then a line of
     * {@code yes} or {@code no} for whether others may sync it.
     */
    public static final int NEW_REPO = 7;

    private MirrorPayload() {
    }

    /** Client to server: the mirror on the window's computer. */
    public record Ask(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE = typeOf("mirror_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> IHostAddress.STREAM_CODEC.encode(buf, p.hostPos()),
                buf -> new Ask(IHostAddress.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }

    /** Client to server: what {@code repository} lacks. */
    public record Expand(IHostAddress hostPos, String repository) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Expand> TYPE = typeOf("mirror_expand");
        public static final StreamCodec<RegistryFriendlyByteBuf, Expand> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.repository(), MOST_TEXT);
                },
                buf -> new Expand(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT)));

        public Expand {
            repository = TextBounds.clip(repository, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Expand> type() {
            return TYPE;
        }
    }

    /** Client to server: what can be uploaded into {@code repository}. */
    public record OffersAsk(IHostAddress hostPos, String repository) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<OffersAsk> TYPE = typeOf("mirror_offers_ask");
        public static final StreamCodec<RegistryFriendlyByteBuf, OffersAsk> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.repository(), MOST_TEXT);
                },
                buf -> new OffersAsk(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT)));

        public OffersAsk {
            repository = TextBounds.clip(repository, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<OffersAsk> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: one of the window's buttons.
     *
     * @param action     {@link #UPLOAD_MEDIUM} to {@link #CANCEL}
     * @param repository the repository it is for, where it is for one
     * @param argument   the computer to upload from, or the mirror to sync from
     */
    public record Act(IHostAddress hostPos, int action, String repository, String argument)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE = typeOf("mirror_act");
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeVarInt(p.action());
                    buf.writeUtf(p.repository(), MOST_TEXT);
                    buf.writeUtf(p.argument(), MOST_TEXT);
                },
                buf -> new Act(IHostAddress.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT)));

        public Act {
            repository = TextBounds.clip(repository, MOST_TEXT);
            argument = TextBounds.clip(argument, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: the mirror.
     *
     * @param serving      whether the window's computer runs a Mirror Server
     * @param address      the address its repositories are at
     * @param hostname     its computer's name
     * @param ipv4         its computer's address
     * @param repositories each repository it holds anything of
     * @param last         its last change
     * @param job          what it is filling, or a job of no total when nothing
     * @param upstream     the mirror it syncs from, empty when none
     * @param tape         a tape of a complete mirror in the network's tape library, or one of no label
     */
    public record View(IHostAddress hostPos, boolean serving, String address, String hostname, String ipv4,
                       List<Repo> repositories, Change last, Job job, String upstream, Tape tape)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<View> TYPE = typeOf("mirror_view");
        public static final StreamCodec<RegistryFriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeBoolean(p.serving());
                    buf.writeUtf(p.address(), MOST_TEXT);
                    buf.writeUtf(p.hostname(), MOST_TEXT);
                    buf.writeUtf(p.ipv4(), MOST_TEXT);
                    writeList(buf, p.repositories(), Repo::write);
                    p.last().write(buf);
                    p.job().write(buf);
                    buf.writeUtf(p.upstream(), MOST_TEXT);
                    p.tape().write(buf);
                },
                buf -> new View(IHostAddress.STREAM_CODEC.decode(buf), buf.readBoolean(), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), readList(buf, Repo::read), Change.read(buf),
                        Job.read(buf), buf.readUtf(MOST_TEXT), Tape.read(buf)));

        public View {
            address = TextBounds.clip(address, MOST_TEXT);
            hostname = TextBounds.clip(hostname, MOST_TEXT);
            ipv4 = TextBounds.clip(ipv4, MOST_TEXT);
            repositories = List.copyOf(repositories);
            upstream = TextBounds.clip(upstream, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<View> type() {
            return TYPE;
        }
    }

    /** Server to client: what a repository lacks, and where each missing package can come from. */
    public record Missing(IHostAddress hostPos, String repository, int missing, int total, int syncable,
                          String syncFrom, List<Row> rows) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Missing> TYPE = typeOf("mirror_missing");
        public static final StreamCodec<RegistryFriendlyByteBuf, Missing> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.repository(), MOST_TEXT);
                    buf.writeVarInt(p.missing());
                    buf.writeVarInt(p.total());
                    buf.writeVarInt(p.syncable());
                    buf.writeUtf(p.syncFrom(), MOST_TEXT);
                    writeList(buf, p.rows(), Row::write);
                },
                buf -> new Missing(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readUtf(MOST_TEXT), readList(buf, Row::read)));

        public Missing {
            repository = TextBounds.clip(repository, MOST_TEXT);
            syncFrom = TextBounds.clip(syncFrom, MOST_TEXT);
            rows = List.copyOf(rows);
        }

        @Override
        public CustomPacketPayload.Type<Missing> type() {
            return TYPE;
        }
    }

    /** Server to client: what can be uploaded into a repository; a medium of no label when the drives hold none. */
    public record Offers(IHostAddress hostPos, String repository, Counted drive, List<Counted> computers, int held,
                         int total) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Offers> TYPE = typeOf("mirror_offers");
        public static final StreamCodec<RegistryFriendlyByteBuf, Offers> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                    buf.writeUtf(p.repository(), MOST_TEXT);
                    p.drive().write(buf);
                    writeList(buf, p.computers(), Counted::write);
                    buf.writeVarInt(p.held());
                    buf.writeVarInt(p.total());
                },
                buf -> new Offers(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT), Counted.read(buf),
                        readList(buf, Counted::read), buf.readVarInt(), buf.readVarInt()));

        public Offers {
            repository = TextBounds.clip(repository, MOST_TEXT);
            computers = List.copyOf(computers);
        }

        @Override
        public CustomPacketPayload.Type<Offers> type() {
            return TYPE;
        }
    }

    /** One repository as the list shows it: its id, name and kind, how full, and where it last took packages from. */
    public record Repo(String id, String name, int kind, int held, int total, int fromHow, String from) {

        static Repo read(final RegistryFriendlyByteBuf buf) {
            return new Repo(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readUtf(MOST_TEXT));
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(TextBounds.clip(id, MOST_TEXT), MOST_TEXT);
            buf.writeUtf(TextBounds.clip(name, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(kind);
            buf.writeVarInt(held);
            buf.writeVarInt(total);
            buf.writeVarInt(fromHow);
            buf.writeUtf(TextBounds.clip(from, MOST_TEXT), MOST_TEXT);
        }
    }

    /** A mirror's last change: the day, the minutes into it, how many packages, how and from where. */
    public record Change(long day, int minutes, int count, int how, String from) {

        static Change read(final RegistryFriendlyByteBuf buf) {
            return new Change(buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readUtf(MOST_TEXT));
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeVarLong(day);
            buf.writeVarInt(minutes);
            buf.writeVarInt(count);
            buf.writeVarInt(how);
            buf.writeUtf(TextBounds.clip(from, MOST_TEXT), MOST_TEXT);
        }
    }

    /**
     * What a mirror is filling: the repository's name, how far, the package it put in last, how and from where, and
     * whether a write that failed stopped it.
     */
    public record Job(String repository, int done, int total, String current, int how, String from,
                      boolean stopped) {

        /** No job. */
        public static final Job NONE = new Job("", 0, 0, "", 0, "", false);

        static Job read(final RegistryFriendlyByteBuf buf) {
            return new Job(buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readVarInt(), buf.readUtf(MOST_TEXT),
                    buf.readVarInt(), buf.readUtf(MOST_TEXT), buf.readBoolean());
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(TextBounds.clip(repository, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(done);
            buf.writeVarInt(total);
            buf.writeUtf(TextBounds.clip(current, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(how);
            buf.writeUtf(TextBounds.clip(from, MOST_TEXT), MOST_TEXT);
            buf.writeBoolean(stopped);
        }
    }

    /** A tape of a complete mirror: the tape, its slot, and the repository it holds with how many packages. */
    public record Tape(String label, int slot, String repository, String name, int packages) {

        /** No tape. */
        public static final Tape NONE = new Tape("", 0, "", "", 0);

        static Tape read(final RegistryFriendlyByteBuf buf) {
            return new Tape(buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                    buf.readVarInt());
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(TextBounds.clip(label, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(slot);
            buf.writeUtf(TextBounds.clip(repository, MOST_TEXT), MOST_TEXT);
            buf.writeUtf(TextBounds.clip(name, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(packages);
        }
    }

    /** One missing package: its name, version, section, size, and the mirror that holds it (empty: only media). */
    public record Row(String name, String version, String section, int sizeMb, String where) {

        static Row read(final RegistryFriendlyByteBuf buf) {
            return new Row(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarInt(),
                    buf.readUtf(MOST_TEXT));
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(TextBounds.clip(name, MOST_TEXT), MOST_TEXT);
            buf.writeUtf(TextBounds.clip(version, MOST_TEXT), MOST_TEXT);
            buf.writeUtf(TextBounds.clip(section, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(sizeMb);
            buf.writeUtf(TextBounds.clip(where, MOST_TEXT), MOST_TEXT);
        }
    }

    /** One thing that can be uploaded: its label, how many packages it carries, how many are new, and their size. */
    public record Counted(String label, int carried, int fresh, int freshMb) {

        /** Nothing. */
        public static final Counted NONE = new Counted("", 0, 0, 0);

        static Counted read(final RegistryFriendlyByteBuf buf) {
            return new Counted(buf.readUtf(MOST_TEXT), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
        }

        void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(TextBounds.clip(label, MOST_TEXT), MOST_TEXT);
            buf.writeVarInt(carried);
            buf.writeVarInt(fresh);
            buf.writeVarInt(freshMb);
        }
    }

    private static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> typeOf(final String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path));
    }

    private static <T> void writeList(final RegistryFriendlyByteBuf buf, final List<T> list,
                                      final BiConsumer<T, RegistryFriendlyByteBuf> writer) {
        final int count = Math.min(list.size(), MOST_ROWS);
        buf.writeVarInt(count);
        for (int i = 0; i < count; i++) {
            writer.accept(list.get(i), buf);
        }
    }

    private static <T> List<T> readList(final RegistryFriendlyByteBuf buf,
                                        final Function<RegistryFriendlyByteBuf, T> reader) {
        final int count = Math.min(buf.readVarInt(), MOST_ROWS);
        final List<T> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(reader.apply(buf));
        }
        return out;
    }
}
