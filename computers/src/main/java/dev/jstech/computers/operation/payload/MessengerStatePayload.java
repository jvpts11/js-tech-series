/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: the Messenger as one account sees it from one window, or what stands at its door before anybody is
 * signed in. Everybody a list, a room or a line names is in {@code people} once, by address.
 *
 * @param service what the service is and what it weighs
 * @param me      whoever is signed in, or none
 * @param door    who this computer remembers, for the window to sign in with
 * @param people  everybody named anywhere in it: friends, whoever asks to be one, whoever is in a room or spoke
 * @param rooms   the rooms this account is in
 * @param talks   its conversations, the one spoken in last first
 * @param open    the conversations the window has open
 * @param note    what became of what was last asked, empty when it went well
 */
public record MessengerStatePayload(Service service, Optional<Me> me, Door door, List<Person> people,
                                    List<Room> rooms, List<Talk> talks, List<Open> open, Text note)
        implements CustomPacketPayload {

    /** How many lines of one conversation travel at a time. */
    public static final int MAX_LINES = 80;

    public static final CustomPacketPayload.Type<MessengerStatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_state"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessengerStatePayload> STREAM_CODEC =
            StreamCodec.of(MessengerStatePayload::write, MessengerStatePayload::read);

    public MessengerStatePayload {
        people = List.copyOf(people);
        rooms = List.copyOf(rooms);
        talks = List.copyOf(talks);
        open = List.copyOf(open);
    }

    /** What a window shows while no server of the network runs the service. */
    public static MessengerStatePayload none() {
        return new MessengerStatePayload(Service.NONE, Optional.empty(), Door.NOBODY, List.of(), List.of(), List.of(),
                List.of(), Text.EMPTY);
    }

    /** Whoever is at {@code address} here, or null. */
    @Nullable
    public Person person(final String address) {
        for (final Person person : people) {
            if (person.address().equals(address)) {
                return person;
            }
        }
        return null;
    }

    /** The room {@code key}, or null. */
    @Nullable
    public Room room(final String key) {
        for (final Room room : rooms) {
            if (room.key().equals(key)) {
                return room;
            }
        }
        return null;
    }

    /** The conversation {@code key} as the window has it open, or null. */
    @Nullable
    public Open open(final String key) {
        for (final Open one : open) {
            if (one.room().equals(key)) {
                return one;
            }
        }
        return null;
    }

    @Override
    public CustomPacketPayload.Type<MessengerStatePayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final MessengerStatePayload payload) {
        Service.STREAM_CODEC.encode(buf, payload.service);
        ByteBufCodecs.optional(Me.STREAM_CODEC).encode(buf, payload.me);
        Door.STREAM_CODEC.encode(buf, payload.door);
        buf.writeCollection(payload.people, (to, one) -> Person.STREAM_CODEC.encode(buf, one));
        buf.writeCollection(payload.rooms, (to, one) -> Room.STREAM_CODEC.encode(buf, one));
        buf.writeCollection(payload.talks, (to, one) -> Talk.STREAM_CODEC.encode(buf, one));
        buf.writeCollection(payload.open, (to, one) -> Open.STREAM_CODEC.encode(buf, one));
        TextCodecs.STREAM_CODEC.encode(buf, payload.note);
    }

    private static MessengerStatePayload read(final RegistryFriendlyByteBuf buf) {
        return new MessengerStatePayload(Service.STREAM_CODEC.decode(buf),
                ByteBufCodecs.optional(Me.STREAM_CODEC).decode(buf), Door.STREAM_CODEC.decode(buf),
                buf.readList(from -> Person.STREAM_CODEC.decode(buf)),
                buf.readList(from -> Room.STREAM_CODEC.decode(buf)),
                buf.readList(from -> Talk.STREAM_CODEC.decode(buf)),
                buf.readList(from -> Open.STREAM_CODEC.decode(buf)), TextCodecs.STREAM_CODEC.decode(buf));
    }

    /**
     * What the service is and what it weighs.
     *
     * @param online   whether a server of this network runs it
     * @param host     that server's name
     * @param network  what the network is called
     * @param domain   what stands after the at sign of everybody here
     * @param bytes    what it keeps on that server's disk
     * @param ramMb    what it takes in its memory
     * @param atServer whether the window is at that very server
     * @param open     whether it asks for no account
     * @param accounts how many people have one
     * @param here     how many are here now
     * @param clock    the world's clock now
     */
    public record Service(boolean online, String host, String network, String domain, long bytes, int ramMb,
                          boolean atServer, boolean open, int accounts, int here, long clock) {

        static final Service NONE = new Service(false, "", "", "", 0L, 0, false, false, 0, 0, 0L);

        static final StreamCodec<RegistryFriendlyByteBuf, Service> STREAM_CODEC = StreamCodec.of((buf, s) -> {
            buf.writeBoolean(s.online);
            buf.writeUtf(s.host);
            buf.writeUtf(s.network);
            buf.writeUtf(s.domain);
            buf.writeVarLong(s.bytes);
            buf.writeVarInt(s.ramMb);
            buf.writeBoolean(s.atServer);
            buf.writeBoolean(s.open);
            buf.writeVarInt(s.accounts);
            buf.writeVarInt(s.here);
            buf.writeVarLong(s.clock);
        }, buf -> new Service(buf.readBoolean(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarLong(),
                buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarLong()));
    }

    /** Whoever is signed in: their short address, how they are shown, and whether a password keeps the account. */
    public record Me(String address, String name, String picture, Mood mood, String words, boolean locked) {

        static final StreamCodec<RegistryFriendlyByteBuf, Me> STREAM_CODEC = StreamCodec.of((buf, m) -> {
            buf.writeUtf(m.address);
            buf.writeUtf(m.name);
            buf.writeUtf(m.picture);
            buf.writeUtf(m.mood.id());
            buf.writeUtf(m.words);
            buf.writeBoolean(m.locked);
        }, buf -> new Me(buf.readUtf(), buf.readUtf(), buf.readUtf(), Mood.byId(buf.readUtf()), buf.readUtf(),
                buf.readBoolean()));
    }

    /** Who this computer remembers for the player before it: their whole address and picture, both empty for nobody. */
    public record Door(String address, String picture) {

        static final Door NOBODY = new Door("", "");

        static final StreamCodec<RegistryFriendlyByteBuf, Door> STREAM_CODEC = StreamCodec.of((buf, d) -> {
            buf.writeUtf(d.address);
            buf.writeUtf(d.picture);
        }, buf -> new Door(buf.readUtf(), buf.readUtf()));
    }

    /**
     * Somebody, as this account sees them.
     *
     * @param address what everything else in the state names them by
     * @param shown   their whole address as it is read
     * @param network the network they are of, empty for this one
     * @param lastAt  the world's clock when they were last here, or -1 for never
     * @param words   the words beside their name, or those they asked with while they ask to be friends
     * @param common  the friends both have, for somebody who asks to be one
     */
    public record Person(String address, String shown, String name, String picture, String network, Mood mood,
                         String words, Tie tie, long lastAt, String common) {

        static final StreamCodec<RegistryFriendlyByteBuf, Person> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeUtf(p.address);
            buf.writeUtf(p.shown);
            buf.writeUtf(p.name);
            buf.writeUtf(p.picture);
            buf.writeUtf(p.network);
            buf.writeUtf(p.mood.id());
            buf.writeUtf(p.words);
            buf.writeUtf(p.tie.id());
            buf.writeLong(p.lastAt);
            buf.writeUtf(p.common);
        }, buf -> new Person(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readUtf(),
                Mood.byId(buf.readUtf()), buf.readUtf(), Tie.byId(buf.readUtf()), buf.readLong(), buf.readUtf()));

        public boolean here() {
            return mood != Mood.OFF;
        }
    }

    /**
     * A room.
     *
     * @param network the network it is of, empty for this one
     * @param people  how many are in it, and {@code here} of them now
     * @param role    what this account may do in it, or empty when it is not in it
     */
    public record Room(String key, String name, String about, MessengerRoom.Reach reach, String network, int people,
                       int here, String role) {

        static final StreamCodec<RegistryFriendlyByteBuf, Room> STREAM_CODEC = StreamCodec.of((buf, r) -> {
            buf.writeUtf(r.key);
            buf.writeUtf(r.name);
            buf.writeUtf(r.about);
            buf.writeUtf(r.reach.id());
            buf.writeUtf(r.network);
            buf.writeVarInt(r.people);
            buf.writeVarInt(r.here);
            buf.writeUtf(r.role);
        }, buf -> new Room(buf.readUtf(), buf.readUtf(), buf.readUtf(), MessengerRoom.Reach.byId(buf.readUtf()),
                buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readUtf()));

        public boolean owned() {
            return role.equals(MessengerRoom.Role.OWNER.id());
        }

        /** Whether this account may bring somebody in. */
        public boolean invites() {
            return owned() || role.equals(MessengerRoom.Role.INVITES.id());
        }
    }

    /** A conversation in the list: its last line, and how many of it are still to be read. */
    public record Talk(String room, Optional<Line> last, int unread) {

        static final StreamCodec<RegistryFriendlyByteBuf, Talk> STREAM_CODEC = StreamCodec.of((buf, t) -> {
            buf.writeUtf(t.room);
            ByteBufCodecs.optional(Line.STREAM_CODEC).encode(buf, t.last);
            buf.writeVarInt(t.unread);
        }, buf -> new Talk(buf.readUtf(), ByteBufCodecs.optional(Line.STREAM_CODEC).decode(buf), buf.readVarInt()));
    }

    /** A conversation the window has open: its lines, who is in it and who is writing in it now. */
    public record Open(String room, List<Line> lines, List<Member> members, List<String> writing) {

        static final StreamCodec<RegistryFriendlyByteBuf, Open> STREAM_CODEC = StreamCodec.of((buf, o) -> {
            buf.writeUtf(o.room);
            buf.writeCollection(o.lines, (to, one) -> Line.STREAM_CODEC.encode(buf, one));
            buf.writeCollection(o.members, (to, one) -> Member.STREAM_CODEC.encode(buf, one));
            buf.writeCollection(o.writing, (to, one) -> buf.writeUtf(one));
        }, buf -> new Open(buf.readUtf(), buf.readList(from -> Line.STREAM_CODEC.decode(buf)),
                buf.readList(from -> Member.STREAM_CODEC.decode(buf)), buf.readList(from -> buf.readUtf())));

        public Open {
            lines = List.copyOf(lines);
            members = List.copyOf(members);
            writing = List.copyOf(writing);
        }
    }

    /** Somebody in a room, by address, and what they may do there. */
    public record Member(String address, MessengerRoom.Role role) {

        static final StreamCodec<RegistryFriendlyByteBuf, Member> STREAM_CODEC = StreamCodec.of((buf, m) -> {
            buf.writeUtf(m.address);
            buf.writeUtf(m.role.id());
        }, buf -> new Member(buf.readUtf(), MessengerRoom.Role.byId(buf.readUtf())));
    }

    /** One line of a conversation, {@code at} by the world's clock. */
    public record Line(long id, String from, String text, long at, MessengerLine.Kind kind, int ink,
                       Optional<Sent> sent) {

        static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.of((buf, l) -> {
            buf.writeVarLong(l.id);
            buf.writeUtf(l.from);
            buf.writeUtf(l.text);
            buf.writeLong(l.at);
            buf.writeUtf(l.kind.id());
            buf.writeVarInt(l.ink);
            ByteBufCodecs.optional(Sent.STREAM_CODEC).encode(buf, l.sent);
        }, buf -> new Line(buf.readVarLong(), buf.readUtf(), buf.readUtf(), buf.readLong(),
                MessengerLine.Kind.byId(buf.readUtf()), buf.readVarInt(),
                ByteBufCodecs.optional(Sent.STREAM_CODEC).decode(buf)));
    }

    /** What came with a line: a file or a picture, how far it has come of a hundred, and in how many ticks the rest. */
    public record Sent(String name, long bytes, boolean picture, Parcel.State state, int come, int left) {

        static final StreamCodec<RegistryFriendlyByteBuf, Sent> STREAM_CODEC = StreamCodec.of((buf, s) -> {
            buf.writeUtf(s.name);
            buf.writeVarLong(s.bytes);
            buf.writeBoolean(s.picture);
            buf.writeUtf(s.state.id());
            buf.writeVarInt(s.come);
            buf.writeVarInt(s.left);
        }, buf -> new Sent(buf.readUtf(), buf.readVarLong(), buf.readBoolean(),
                Optional.ofNullable(Parcel.State.byId(buf.readUtf())).orElse(Parcel.State.LOST), buf.readVarInt(),
                buf.readVarInt()));
    }
}
