/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.knot.KnotGraph;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotMerge;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * How a repository in a folder of a machine stands, as a Knot window shows it.
 *
 * @param folder the folder it is of
 * @param there  whether there is a repository in it
 * @param note   what came of what was asked, or nothing
 * @param place  the branch in hand and the rest of them, the remotes, and how far it is from its remote
 * @param files  what changed since the last commit, or what is left to settle
 * @param log    the commits with their branches drawn, the one shown and its files
 * @param lines  the lines of the file shown, or its two sides while it is being settled
 */
public record KnotStatePayload(IHostAddress hostPos, String folder, boolean there, Text note, Place place,
                               List<Change> files, Log log, Lines lines) implements CustomPacketPayload {

    /** The longest line of a comparison sent; a source may have a longer one, which is shown short. */
    public static final int MOST_LINE = 240;
    private static final int MOST_WORD = 512;

    public static final CustomPacketPayload.Type<KnotStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knot_state"));

    /**
     * Where the repository is.
     *
     * @param remote  the remote it sends to, by name, or empty, and its address
     * @param ahead   how many commits it has that its remote has not
     * @param behind  how many its remote has that it has not
     * @param fetched the world's day time its remote was last asked at, or -1 for never
     * @param merging what is being brought in, or empty
     */
    public record Place(String branch, List<String> branches, String remote, String address, int ahead, int behind,
                        long fetched, String merging) {

        public static final Place NOWHERE = new Place("", List.of(), "", "", 0, 0, -1L, "");

        static final StreamCodec<RegistryFriendlyByteBuf, Place> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.branch());
            buf.writeCollection(one.branches(), KnotStatePayload::word);
            word(buf, one.remote());
            word(buf, one.address());
            buf.writeVarInt(one.ahead());
            buf.writeVarInt(one.behind());
            buf.writeLong(one.fetched());
            word(buf, one.merging());
        }, buf -> new Place(word(buf), buf.readList(KnotStatePayload::word), word(buf), word(buf), buf.readVarInt(),
                buf.readVarInt(), buf.readLong(), word(buf)));

        public Place {
            branches = List.copyOf(branches);
        }
    }

    /** A file that changed: its path, how, how many lines came and went, and whether it is still to be settled. */
    public record Change(String path, KnotHistory.Kind kind, int added, int removed, boolean unsettled) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Change> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.path());
            buf.writeEnum(one.kind());
            buf.writeVarInt(one.added());
            buf.writeVarInt(one.removed());
            buf.writeBoolean(one.unsettled());
        }, buf -> new Change(word(buf), buf.readEnum(KnotHistory.Kind.class), buf.readVarInt(), buf.readVarInt(),
                buf.readBoolean()));

        public static Change of(final KnotHistory.Changed one, final boolean unsettled) {
            return new Change(one.path(), one.kind(), one.added(), one.removed(), unsettled);
        }
    }

    /** A name pointing at a commit: a branch, a remote's, or a tag. */
    public record Label(String name, int kind) {

        public static final int BRANCH = 0;
        public static final int REMOTE = 1;
        public static final int TAG = 2;
    }

    /** A commit in the list, with the branches that pass beside it. */
    public record Row(String id, String title, String author, long at, int column, List<KnotGraph.Line> lines,
                      List<Label> labels) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.id());
            word(buf, one.title());
            word(buf, one.author());
            buf.writeLong(one.at());
            buf.writeVarInt(one.column());
            buf.writeCollection(one.lines(), (to, line) -> {
                to.writeVarInt(line.from() + 1);
                to.writeVarInt(line.to() + 1);
                to.writeVarInt(line.colour());
            });
            buf.writeCollection(one.labels(), (to, label) -> {
                word(to, label.name());
                to.writeVarInt(label.kind());
            });
        }, buf -> new Row(word(buf), word(buf), word(buf), buf.readLong(), buf.readVarInt(),
                buf.readList(from -> new KnotGraph.Line(from.readVarInt() - 1, from.readVarInt() - 1,
                        from.readVarInt())),
                buf.readList(from -> new Label(word(from), from.readVarInt()))));

        public Row {
            lines = List.copyOf(lines);
            labels = List.copyOf(labels);
        }
    }

    /** The commits, the newest first; the one shown by its id, or empty, all it says and the files it saved. */
    public record Log(List<Row> rows, String shown, String message, List<Change> files) {

        public static final Log EMPTY = new Log(List.of(), "", "", List.of());

        static final StreamCodec<RegistryFriendlyByteBuf, Log> STREAM_CODEC = StreamCodec.composite(
                Row.STREAM_CODEC.apply(ByteBufCodecs.list()), Log::rows,
                ByteBufCodecs.STRING_UTF8, Log::shown,
                ByteBufCodecs.STRING_UTF8, Log::message,
                Change.STREAM_CODEC.apply(ByteBufCodecs.list()), Log::files,
                Log::new);

        public Log {
            rows = List.copyOf(rows);
            files = List.copyOf(files);
        }
    }

    /**
     * A file's lines: what changed in it, or, while it is being settled, each stretch of it with both sides'.
     *
     * @param sides  the stretches of a file being settled, empty for any other
     * @param theirs who made the last commit of the side brought in, and when, with this side's before them
     */
    public record Lines(String file, List<KnotDiff.Line> lines, List<KnotMerge.Part> sides, List<Side> theirs) {

        public static final Lines NONE = new Lines("", List.of(), List.of(), List.of());

        static final StreamCodec<RegistryFriendlyByteBuf, Lines> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.file());
            buf.writeCollection(one.lines(), (to, line) -> {
                to.writeEnum(line.kind());
                to.writeVarInt(line.before());
                to.writeVarInt(line.after());
                word(to, line.text());
            });
            buf.writeCollection(one.sides(), (to, part) -> {
                to.writeEnum(part.from());
                to.writeCollection(part.ours(), KnotStatePayload::whole);
                to.writeCollection(part.theirs(), KnotStatePayload::whole);
            });
            buf.writeCollection(one.theirs(), (to, side) -> {
                word(to, side.name());
                word(to, side.author());
                to.writeLong(side.at());
            });
        }, buf -> new Lines(word(buf), buf.readList(from -> new KnotDiff.Line(from.readEnum(KnotDiff.Kind.class),
                from.readVarInt(), from.readVarInt(), word(from))), buf.readList(from -> new KnotMerge.Part(
                from.readEnum(KnotMerge.From.class), from.readList(KnotStatePayload::whole),
                from.readList(KnotStatePayload::whole))), buf.readList(from -> new Side(word(from), word(from),
                from.readLong()))));

        public Lines {
            lines = List.copyOf(lines);
            sides = List.copyOf(sides);
            theirs = List.copyOf(theirs);
        }
    }

    /** One of the two sides of a merge: its branch, and who last committed there and when. */
    public record Side(String name, String author, long at) {
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, KnotStatePayload> STREAM_CODEC = StreamCodec.of(
            (buf, one) -> {
                IHostAddress.STREAM_CODEC.encode(buf, one.hostPos());
                word(buf, one.folder());
                buf.writeBoolean(one.there());
                TextCodecs.STREAM_CODEC.encode(buf, one.note());
                Place.STREAM_CODEC.encode(buf, one.place());
                Change.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.files());
                Log.STREAM_CODEC.encode(buf, one.log());
                Lines.STREAM_CODEC.encode(buf, one.lines());
            }, buf -> new KnotStatePayload(IHostAddress.STREAM_CODEC.decode(buf), word(buf), buf.readBoolean(),
                    TextCodecs.STREAM_CODEC.decode(buf), Place.STREAM_CODEC.decode(buf),
                    Change.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), Log.STREAM_CODEC.decode(buf),
                    Lines.STREAM_CODEC.decode(buf)));

    public KnotStatePayload {
        files = List.copyOf(files);
    }

    /** What a window shows before the machine answers, and of a folder with no repository in it. */
    public static KnotStatePayload none(final IHostAddress host, final String folder, final Text note) {
        return new KnotStatePayload(host, folder, false, note, Place.NOWHERE, List.of(), Log.EMPTY, Lines.NONE);
    }

    @Override
    public CustomPacketPayload.Type<KnotStatePayload> type() {
        return TYPE;
    }

    private static void word(final FriendlyByteBuf buf, final String word) {
        buf.writeUtf(TextBounds.clip(word, MOST_WORD), MOST_WORD);
    }

    private static String word(final FriendlyByteBuf buf) {
        return buf.readUtf(MOST_WORD);
    }

    /* A line of a file being settled goes whole, however long: what is chosen of it is written back. */
    private static void whole(final FriendlyByteBuf buf, final String line) {
        buf.writeUtf(line, KnotActionPayload.MAX_WORD);
    }

    private static String whole(final FriendlyByteBuf buf) {
        return buf.readUtf(KnotActionPayload.MAX_WORD);
    }
}
