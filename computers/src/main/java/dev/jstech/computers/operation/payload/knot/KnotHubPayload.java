/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.knot;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** What a browser on a KnotHub's page asks of the hub, and the page the hub answers with. */
public final class KnotHubPayload {

    /** What a page's buttons do; what each takes is said beside it. */
    public enum Action {
        VIEW,
        /** The star given or taken back. */
        STAR,
        FORK,
        /** The name, what it is for, then open, README, issues and forks, each {@code 1} or {@code 0}. */
        CREATE,
        /** The title and the words. */
        ISSUE,
        /** The number and the words. */
        SAY,
        /** The number. */
        CLOSE,
        REOPEN,
        /** The title, the repository the branch is in, the branch, and the one it goes into. */
        ASK,
        /** The number. */
        BRING,
        /** The tag, the notes, the branch, and whether it goes to the Mirror. */
        RELEASE,
        /** What it is for, its topics, then open, issues and forks. */
        SET,
        /** The person, and whether they may write. */
        LET,
        DROP,
        /** What one says of oneself. */
        ABOUT,
        /** The branch, packed into an archive in the computer's own downloads. */
        DOWNLOAD
    }

    /** A page's words: a name, a title, a line. */
    public static final int MOST_WORD = 512;
    /** A page's long words: a file, a README. */
    public static final int MOST_TEXT = StoredFile.MOST_CHARS;

    private KnotHubPayload() {
    }

    /** What the page at {@code target} of the hub reached at {@code urlHost} asks. */
    public record Ask(IHostAddress host, String urlHost, int port, String target, Action action, List<String> words)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Ask> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knothub_ask"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            IHostAddress.STREAM_CODEC.encode(buf, one.host());
            word(buf, one.urlHost());
            buf.writeVarInt(one.port());
            word(buf, one.target());
            buf.writeEnum(one.action());
            buf.writeCollection(one.words(), (to, words) -> to.writeUtf(words, MOST_TEXT));
        }, buf -> new Ask(IHostAddress.STREAM_CODEC.decode(buf), word(buf), buf.readVarInt(), word(buf),
                buf.readEnum(Action.class), buf.readList(from -> from.readUtf(MOST_TEXT))));

        public Ask {
            words = List.copyOf(words);
        }

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }

    /** A repository in a list. */
    public record Card(String owner, String name, String about, boolean open, String language, int stars, long at,
                       String from) {

        static final StreamCodec<RegistryFriendlyByteBuf, Card> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.owner());
            word(buf, one.name());
            word(buf, one.about());
            buf.writeBoolean(one.open());
            word(buf, one.language());
            buf.writeVarInt(one.stars());
            buf.writeLong(one.at());
            word(buf, one.from());
        }, buf -> new Card(word(buf), word(buf), word(buf), buf.readBoolean(), word(buf), buf.readVarInt(),
                buf.readLong(), word(buf)));
    }

    /**
     * Somebody's page.
     *
     * @param days how many commits they made on each of the days up to today, the oldest first
     */
    public record Someone(String name, String mail, String about, long since, List<Integer> days) {

        static final StreamCodec<RegistryFriendlyByteBuf, Someone> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.name());
            word(buf, one.mail());
            word(buf, one.about());
            buf.writeLong(one.since());
            buf.writeCollection(one.days(), FriendlyByteBuf::writeVarInt);
        }, buf -> new Someone(word(buf), word(buf), word(buf), buf.readLong(),
                buf.readList(FriendlyByteBuf::readVarInt)));

        public Someone {
            days = List.copyOf(days);
        }
    }

    /** A person or a language of a repository, with what they may do or how much of it is in it. */
    public record Share(String name, int much) {

        /** What a person of a repository may do. */
        public static final int OWNS = 0;
        public static final int WRITES = 1;

        static final StreamCodec<RegistryFriendlyByteBuf, Share> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.name());
            buf.writeVarInt(one.much());
        }, buf -> new Share(word(buf), buf.readVarInt()));
    }

    /**
     * The top of every page of a repository, and what stands beside its files.
     *
     * @param branch  the branch or the commit the page is of
     * @param counts  its stars, forks, open issues, merges, releases and the commits of the branch
     * @param may     whether whoever asks gave it a star, may write to it, owns it; whether it is open, keeps issues
     *                and lets others fork it
     * @param last    the last commit of the branch: who made it, what it says, its id
     * @param address the address it is cloned by
     */
    public record Head(String owner, String name, String about, List<String> topics, String from, String branch,
                       List<String> branches, List<Integer> counts, List<Boolean> may, List<String> last, long lastAt,
                       List<Share> people, List<Share> languages, String address) {

        public static final int STARS = 0;
        public static final int FORKS = 1;
        public static final int ISSUES = 2;
        public static final int MERGES = 3;
        public static final int RELEASES = 4;
        public static final int COMMITS = 5;
        public static final int STARRED = 0;
        public static final int WRITES = 1;
        public static final int OWNS = 2;
        public static final int OPEN = 3;
        public static final int KEEPS_ISSUES = 4;
        public static final int LETS_FORK = 5;

        static final StreamCodec<RegistryFriendlyByteBuf, Head> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.owner());
            word(buf, one.name());
            word(buf, one.about());
            buf.writeCollection(one.topics(), KnotHubPayload::word);
            word(buf, one.from());
            word(buf, one.branch());
            buf.writeCollection(one.branches(), KnotHubPayload::word);
            buf.writeCollection(one.counts(), FriendlyByteBuf::writeVarInt);
            buf.writeCollection(one.may(), FriendlyByteBuf::writeBoolean);
            buf.writeCollection(one.last(), KnotHubPayload::word);
            buf.writeLong(one.lastAt());
            Share.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.people());
            Share.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.languages());
            word(buf, one.address());
        }, buf -> new Head(word(buf), word(buf), word(buf), buf.readList(KnotHubPayload::word), word(buf), word(buf),
                buf.readList(KnotHubPayload::word), buf.readList(FriendlyByteBuf::readVarInt),
                buf.readList(FriendlyByteBuf::readBoolean), buf.readList(KnotHubPayload::word), buf.readLong(),
                Share.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Share.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), word(buf)));

        public Head {
            topics = List.copyOf(topics);
            branches = List.copyOf(branches);
            counts = List.copyOf(counts);
            may = List.copyOf(may);
            last = List.copyOf(last);
            people = List.copyOf(people);
            languages = List.copyOf(languages);
        }

        public String path() {
            return this.owner + "/" + this.name;
        }

        public int count(final int which) {
            return which < this.counts.size() ? this.counts.get(which) : 0;
        }

        public boolean may(final int what) {
            return what < this.may.size() && this.may.get(what);
        }
    }

    /** A file or a folder of a repository, with what the last commit that touched it says. */
    public record Entry(String name, boolean folder, String title, long at) {

        static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.name());
            buf.writeBoolean(one.folder());
            word(buf, one.title());
            buf.writeLong(one.at());
        }, buf -> new Entry(word(buf), buf.readBoolean(), word(buf), buf.readLong()));
    }

    /**
     * An issue, or a merge asked for.
     *
     * @param branch for a merge, where the branch is and which, and into which it goes; empty for an issue
     * @param state  how it stands, one of the numbers here
     */
    public record Matter(int number, String title, String author, long at, int state, int said, List<String> branch) {

        public static final int OPEN = 0;
        public static final int CLOSED = 1;
        public static final int MERGED = 2;

        public Matter {
            branch = List.copyOf(branch);
        }

        /** The same with the repository it is of after everything else, for a list of more than one's. */
        Matter in(final String repository) {
            final List<String> with = new ArrayList<>(this.branch);
            with.add(repository);
            return new Matter(this.number, this.title, this.author, this.at, this.state, this.said, with);
        }

        static final StreamCodec<RegistryFriendlyByteBuf, Matter> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            buf.writeVarInt(one.number());
            word(buf, one.title());
            word(buf, one.author());
            buf.writeLong(one.at());
            buf.writeVarInt(one.state());
            buf.writeVarInt(one.said());
            buf.writeCollection(one.branch(), KnotHubPayload::word);
        }, buf -> new Matter(buf.readVarInt(), word(buf), word(buf), buf.readLong(), buf.readVarInt(), buf.readVarInt(),
                buf.readList(KnotHubPayload::word)));
    }

    /** What somebody said, under an issue or a merge, or a release with its notes. */
    public record Said(String author, long at, String text, String tag, boolean mirrored) {

        static final StreamCodec<RegistryFriendlyByteBuf, Said> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            word(buf, one.author());
            buf.writeLong(one.at());
            buf.writeUtf(one.text(), MOST_TEXT);
            word(buf, one.tag());
            buf.writeBoolean(one.mirrored());
        }, buf -> new Said(word(buf), buf.readLong(), buf.readUtf(MOST_TEXT), word(buf), buf.readBoolean()));
    }

    /** A file of a comparison: what became of it and its lines. */
    public record Compared(KnotStatePayload.Change file, List<KnotDiff.Line> lines) {

        static final StreamCodec<RegistryFriendlyByteBuf, Compared> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            KnotStatePayload.Change.STREAM_CODEC.encode(buf, one.file());
            buf.writeCollection(one.lines(), (to, line) -> {
                to.writeEnum(line.kind());
                to.writeVarInt(line.before());
                to.writeVarInt(line.after());
                word(to, line.text());
            });
        }, buf -> new Compared(KnotStatePayload.Change.STREAM_CODEC.decode(buf), buf.readList(from ->
                new KnotDiff.Line(from.readEnum(KnotDiff.Kind.class), from.readVarInt(), from.readVarInt(),
                        word(from)))));

        public Compared {
            lines = List.copyOf(lines);
        }
    }

    /**
     * What a page is of, each part there only on the pages that have it.
     *
     * @param text    a README's words, or a file's
     * @param able    whether a merge can be brought in as it stands
     */
    public record Page(List<Card> cards, Optional<Someone> person, Optional<Head> head, List<Entry> entries,
                       String text, List<KnotStatePayload.Row> commits, List<Compared> compared, List<Matter> matters,
                       List<Said> said, boolean able) {

        public static final Page EMPTY = new Page(List.of(), Optional.empty(), Optional.empty(), List.of(), "",
                List.of(), List.of(), List.of(), List.of(), false);

        static final StreamCodec<RegistryFriendlyByteBuf, Page> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            Card.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.cards());
            Someone.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buf, one.person());
            Head.STREAM_CODEC.apply(ByteBufCodecs::optional).encode(buf, one.head());
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.entries());
            buf.writeUtf(one.text(), MOST_TEXT);
            KnotStatePayload.Row.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.commits());
            Compared.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.compared());
            Matter.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.matters());
            Said.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, one.said());
            buf.writeBoolean(one.able());
        }, buf -> new Page(Card.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Someone.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
                Head.STREAM_CODEC.apply(ByteBufCodecs::optional).decode(buf),
                Entry.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), buf.readUtf(MOST_TEXT),
                KnotStatePayload.Row.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Compared.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Matter.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Said.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), buf.readBoolean()));

        public Page {
            cards = List.copyOf(cards);
            entries = List.copyOf(entries);
            commits = List.copyOf(commits);
            compared = List.copyOf(compared);
            matters = List.copyOf(matters);
            said = List.copyOf(said);
        }
    }

    /**
     * The page a hub answers with.
     *
     * @param hub  the hub's network, by the name its players gave it; empty when no hub answers there any more
     * @param me   who it takes whoever asks for
     * @param note what came of what was asked
     * @param go   where the page goes after it, or empty to stay
     */
    public record View(IHostAddress host, String urlHost, String target, String hub, String me, Text note, String go,
                       boolean found, Page page) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<View> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knothub_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf, View> STREAM_CODEC = StreamCodec.of((buf, one) -> {
            IHostAddress.STREAM_CODEC.encode(buf, one.host());
            word(buf, one.urlHost());
            word(buf, one.target());
            word(buf, one.hub());
            word(buf, one.me());
            TextCodecs.STREAM_CODEC.encode(buf, one.note());
            word(buf, one.go());
            buf.writeBoolean(one.found());
            Page.STREAM_CODEC.encode(buf, one.page());
        }, buf -> new View(IHostAddress.STREAM_CODEC.decode(buf), word(buf), word(buf), word(buf), word(buf),
                TextCodecs.STREAM_CODEC.decode(buf), word(buf), buf.readBoolean(), Page.STREAM_CODEC.decode(buf)));

        @Override
        public CustomPacketPayload.Type<View> type() {
            return TYPE;
        }
    }

    private static void word(final FriendlyByteBuf buf, final String word) {
        buf.writeUtf(TextBounds.clip(word, MOST_WORD), MOST_WORD);
    }

    private static String word(final FriendlyByteBuf buf) {
        return buf.readUtf(MOST_WORD);
    }
}
