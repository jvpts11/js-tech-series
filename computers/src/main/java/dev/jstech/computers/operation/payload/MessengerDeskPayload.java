/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a Messenger Service as whoever keeps it sees it at its own server. What two people said to each
 * other is not in it: only how much of it there is, and between whom.
 */
public record MessengerDeskPayload(boolean there, String host, String domain, long bytes, int here, boolean open,
                                   boolean federated, long clock, List<Account> accounts, List<Room> rooms,
                                   List<Kept> kept, Text note) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MessengerDeskPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_desk"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessengerDeskPayload> STREAM_CODEC =
            StreamCodec.of(MessengerDeskPayload::write, MessengerDeskPayload::read);

    public MessengerDeskPayload {
        accounts = List.copyOf(accounts);
        rooms = List.copyOf(rooms);
        kept = List.copyOf(kept);
    }

    /** What a window is told that is not at the service's own server, or whose service is gone. */
    public static MessengerDeskPayload none() {
        return new MessengerDeskPayload(false, "", "", 0L, 0, false, false, 0L, List.of(), List.of(), List.of(),
                Text.EMPTY);
    }

    @Override
    public CustomPacketPayload.Type<MessengerDeskPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final MessengerDeskPayload p) {
        buf.writeBoolean(p.there);
        buf.writeUtf(p.host);
        buf.writeUtf(p.domain);
        buf.writeVarLong(p.bytes);
        buf.writeVarInt(p.here);
        buf.writeBoolean(p.open);
        buf.writeBoolean(p.federated);
        buf.writeVarLong(p.clock);
        buf.writeCollection(p.accounts, (to, a) -> {
            to.writeUtf(a.address);
            to.writeUtf(a.name);
            to.writeUtf(a.picture);
            to.writeUtf(a.mood.id());
            to.writeVarInt(a.friends);
            to.writeLong(a.lastAt);
            to.writeUtf(a.place);
            to.writeBoolean(a.asks);
        });
        buf.writeCollection(p.rooms, (to, r) -> {
            to.writeUtf(r.key);
            to.writeUtf(r.name);
            to.writeUtf(r.reach.id());
            to.writeUtf(r.owner);
            to.writeVarInt(r.people);
            to.writeVarInt(r.lines);
            to.writeVarLong(r.bytes);
        });
        buf.writeCollection(p.kept, (to, k) -> {
            to.writeUtf(k.room);
            to.writeUtf(k.names);
            to.writeBoolean(k.alone);
            to.writeVarInt(k.lines);
            to.writeVarLong(k.bytes);
            to.writeLong(k.saidAt);
        });
        TextCodecs.STREAM_CODEC.encode(buf, p.note);
    }

    private static MessengerDeskPayload read(final RegistryFriendlyByteBuf buf) {
        return new MessengerDeskPayload(buf.readBoolean(), buf.readUtf(), buf.readUtf(), buf.readVarLong(),
                buf.readVarInt(), buf.readBoolean(), buf.readBoolean(), buf.readVarLong(),
                buf.readList(from -> new Account(from.readUtf(), from.readUtf(), from.readUtf(),
                        Mood.byId(from.readUtf()), from.readVarInt(), from.readLong(), from.readUtf(),
                        from.readBoolean())),
                buf.readList(from -> new Room(from.readUtf(), from.readUtf(),
                        MessengerRoom.Reach.byId(from.readUtf()), from.readUtf(), from.readVarInt(), from.readVarInt(),
                        from.readVarLong())),
                buf.readList(from -> new Kept(from.readUtf(), from.readUtf(), from.readBoolean(), from.readVarInt(),
                        from.readVarLong(), from.readLong())), TextCodecs.STREAM_CODEC.decode(buf));
    }

    /**
     * An account.
     *
     * @param friends how many friends it has
     * @param lastAt  the world's clock when it was last here, or -1 for never
     * @param place   the machine it is on now, or was last on
     * @param asks    whether a new password was asked for
     */
    public record Account(String address, String name, String picture, Mood mood, int friends, long lastAt,
                          String place, boolean asks) {
    }

    /** A room: who owns it, by name, how many are in it, and what was said in it. */
    public record Room(String key, String name, MessengerRoom.Reach reach, String owner, int people, int lines,
                       long bytes) {
    }

    /** A conversation kept: a room's by its name, or two people's by theirs; how much of it, and when last. */
    public record Kept(String room, String names, boolean alone, int lines, long bytes, long saidAt) {
    }
}
