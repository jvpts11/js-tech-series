/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what the network's KnotHub keeps and what the window is looking at. The hub and its
 * repositories; the working copy, its repository and what it changed; that repository's history and the files of
 * the commit shown; and the comparison of the file picked.
 *
 * <p>The comparison comes worked out rather than as two whole texts, because the window only draws it and
 * sending two texts to be compared on the client would cost several times as much for the same picture.
 *
 * @param hostPos the computer that asked, whose windows it is for
 * @param asked   the working copy it asked about, by its folder: only a window still on that one takes the answer
 */
@TextHolder
public record KnotStatePayload(IHostAddress hostPos, String asked, Hub hub, Copy copy, Log log, Diff diff)
        implements CustomPacketPayload {

    // What the machine says about a commit, a pull or a clone; a file's or a repository's name is data.
    public static final TextKey NO_COMPUTER = TextKey.of("jsc.knot.note.no_computer", "No computer");
    public static final TextKey NO_SYSTEM_DISK = TextKey.of("jsc.knot.note.no_system_disk", "No system disk");
    public static final TextKey NOTHING_CHANGED =
            TextKey.of("jsc.knot.note.nothing_changed", "Nothing changed since the last commit");
    public static final TextKey COMMITTED = TextKey.of("jsc.knot.note.committed", "Committed %s files as r%s");
    public static final TextKey MAY_NOT_SEND =
            TextKey.of("jsc.knot.note.may_not_send", "That KnotHub's network does not let this one send to it");
    public static final TextKey NO_ROOM = TextKey.of("jsc.knot.note.no_room", "Not enough free space");
    public static final TextKey COULD_NOT_WRITE = TextKey.of("jsc.knot.note.could_not_write", "Could not write %s");
    public static final TextKey PULLED = TextKey.of("jsc.knot.note.pulled", "Pulled %s files into %s");
    public static final TextKey WOULD_OVERWRITE = TextKey.of("jsc.knot.note.would_overwrite",
            "Not pulled: your changes to %s are not committed");
    public static final TextKey WOULD_OVERWRITE_MORE = TextKey.of("jsc.knot.note.would_overwrite_more",
            "Not pulled: your changes to %s and %s more are not committed");
    public static final TextKey CLONED = TextKey.of("jsc.knot.note.cloned", "Cloned %s into %s");
    public static final TextKey NOT_EMPTY = TextKey.of("jsc.knot.note.not_empty",
            "%s already holds files; a repository is cloned into a new folder or an empty one");
    public static final TextKey MADE = TextKey.of("jsc.knot.note.made", "Made the repository %s of %s files");
    public static final TextKey ALREADY_A_REPOSITORY =
            TextKey.of("jsc.knot.note.already_a_repository", "The KnotHub already keeps a repository called %s");
    public static final TextKey NO_SUCH_REPOSITORY =
            TextKey.of("jsc.knot.note.no_such_repository", "The KnotHub keeps no repository called %s");
    public static final TextKey NOTHING_PICKED = TextKey.of("jsc.knot.note.nothing_picked", "No file is ticked");
    public static final TextKey NO_ROOM_IN_HUB =
            TextKey.of("jsc.knot.note.no_room_in_hub", "The KnotHub holds as many files as it can");

    public static final int MAX_LIST = 64;
    public static final int MAX_DIFF = 128;
    public static final int MAX_PATH = KnotActionPayload.MAX_PATH;
    /** The longest name of who made a commit, or started a repository. */
    public static final int MAX_AUTHOR = 48;

    /** The state as it stands, an answer to nobody yet. */
    public KnotStatePayload(final Hub hub, final Copy copy, final Log log, final Diff diff) {
        this(IHostAddress.NOWHERE, "", hub, copy, log, diff);
    }

    /** The same state, as the answer to a window of {@code host} on the working copy in {@code folder}. */
    public KnotStatePayload answering(final IHostAddress host, final String folder) {
        return new KnotStatePayload(host, TextBounds.clip(folder, MAX_PATH), hub, copy, log, diff);
    }

    /** No hub reached: what the window shows when the network has no KnotHub. */
    public static KnotStatePayload none() {
        return new KnotStatePayload(new Hub(new Service(false, "", 0L), List.of()),
                new Copy("", "", List.of()), new Log(List.of(), 0, List.of()), new Diff("", List.of()));
    }

    /** The hub: the machine keeping it, and the repositories it keeps. */
    public record Hub(Service service, List<Repo> repos) {

        public Hub {
            repos = List.copyOf(repos);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Hub> STREAM_CODEC = StreamCodec.composite(
                Service.STREAM_CODEC, Hub::service,
                Repo.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LIST)), Hub::repos,
                Hub::new);
    }

    /** The working copy: the repository it is of, its folder, and what it changed against that repository. */
    public record Copy(String repo, String folder, List<Change> changes) {

        public Copy {
            changes = List.copyOf(changes);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Copy> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_PATH), Copy::repo,
                ByteBufCodecs.stringUtf8(MAX_PATH), Copy::folder,
                Change.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LIST)), Copy::changes,
                Copy::new);
    }

    /** The repository's history, newest first, the commit shown, and the files that commit saved. */
    public record Log(List<Commit> commits, int shown, List<Change> files) {

        public Log {
            commits = List.copyOf(commits);
            files = List.copyOf(files);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Log> STREAM_CODEC = StreamCodec.composite(
                Commit.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LIST)), Log::commits,
                ByteBufCodecs.VAR_INT, Log::shown,
                Change.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LIST)), Log::files,
                Log::new);
    }

    /** The comparison of the file picked: its path and its lines. */
    public record Diff(String file, List<DiffLine> lines) {

        public Diff {
            lines = List.copyOf(lines);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Diff> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_PATH), Diff::file,
                DiffLine.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_DIFF)), Diff::lines,
                Diff::new);
    }

    /** The machine keeping the hub: whether it is reached, its name, what it holds, and what it said last. */
    public record Service(boolean online, String host, long bytes, Text note) {

        public static final int MAX_HOST = 64;

        public Service(final boolean online, final String host, final long bytes) {
            this(online, host, bytes, Text.EMPTY);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Service> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.BOOL, Service::online,
                        ByteBufCodecs.stringUtf8(MAX_HOST), Service::host,
                        ByteBufCodecs.VAR_LONG, Service::bytes,
                        TextCodecs.STREAM_CODEC, Service::note,
                        Service::new);
    }

    /** A repository the hub keeps: its name, who started it, its commits, and when the newest was. */
    public record Repo(String name, String owner, int commits, long lastAt) {

        public Repo {
            name = TextBounds.clip(name, MAX_PATH);
            owner = TextBounds.clip(owner, MAX_AUTHOR);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Repo> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_PATH), Repo::name,
                ByteBufCodecs.stringUtf8(MAX_AUTHOR), Repo::owner,
                ByteBufCodecs.VAR_INT, Repo::commits,
                ByteBufCodecs.VAR_LONG, Repo::lastAt,
                Repo::new);
    }

    /** One commit of the history: its number, who made it, what they said, when, and how many files it saved. */
    public record Commit(int number, String author, String message, long at, int files) {

        /*
         * A script commits with a message of any length, and a machine with a long name signs with all of it. Each is
         * cut to what travels, since one past its cap throws as it is written and drops whoever opens the window.
         */
        public Commit {
            author = TextBounds.clip(author, MAX_AUTHOR);
            message = TextBounds.clip(message, KnotActionPayload.MAX_MESSAGE);
        }

        public static final StreamCodec<RegistryFriendlyByteBuf, Commit> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Commit::number,
                ByteBufCodecs.stringUtf8(MAX_AUTHOR), Commit::author,
                ByteBufCodecs.stringUtf8(KnotActionPayload.MAX_MESSAGE), Commit::message,
                ByteBufCodecs.VAR_LONG, Commit::at,
                ByteBufCodecs.VAR_INT, Commit::files,
                Commit::new);
    }

    /** A file a commit saved or the working copy changed: its path, and whether it came new, changed or went. */
    public record Change(String path, int kind) {

        public static final int ADDED = 0;
        public static final int MODIFIED = 1;
        public static final int DELETED = 2;

        public static final StreamCodec<RegistryFriendlyByteBuf, Change> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_PATH), Change::path,
                ByteBufCodecs.VAR_INT, Change::kind,
                Change::new);
    }

    public record DiffLine(int kind, String text) {

        public static final int CONTEXT = 0;
        public static final int ADDED = 1;
        public static final int REMOVED = 2;

        public static final StreamCodec<RegistryFriendlyByteBuf, DiffLine> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, DiffLine::kind,
                        ByteBufCodecs.stringUtf8(256), DiffLine::text,
                        DiffLine::new);
    }

    public static final CustomPacketPayload.Type<KnotStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knot_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KnotStatePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, KnotStatePayload::hostPos,
                    ByteBufCodecs.stringUtf8(MAX_PATH), KnotStatePayload::asked,
                    Hub.STREAM_CODEC, KnotStatePayload::hub,
                    Copy.STREAM_CODEC, KnotStatePayload::copy,
                    Log.STREAM_CODEC, KnotStatePayload::log,
                    Diff.STREAM_CODEC, KnotStatePayload::diff,
                    KnotStatePayload::new);

    @Override
    public CustomPacketPayload.Type<KnotStatePayload> type() {
        return TYPE;
    }
}
