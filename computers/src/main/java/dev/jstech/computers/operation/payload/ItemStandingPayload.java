/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: how one item stands for a request of it, on the computer's own network or on a federated one: how
 * many are free and how many held, where they lie, and how fast they come.
 *
 * @param network the federated network asked about, by its id; empty for the computer's own
 * @param free    how many there are that nothing holds
 * @param locked  how many are held by hand
 * @param ours    how many this network has free, for what can be sent to the other
 * @param speed   items a tick the way to this computer carries, 0 when it is on none
 * @param busy    how many of those are in use now
 * @param line    the way's kind, by its link's name; empty for none
 * @param where   where they lie, the most first
 */
public record ItemStandingPayload(IHostAddress host, StorageKey key, String network, long free, long locked, long ours,
                                  long speed, long busy, String line, List<Place> where)
        implements CustomPacketPayload {

    public static final int MAX_PLACES = 64;
    /** What {@link Place#table} is for what lies free, in no database's table. */
    public static final String FREE = "master.items";
    private static final int NAME = 64;
    private static final int KEY = 160;

    public static final CustomPacketPayload.Type<ItemStandingPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "item_standing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ItemStandingPayload> STREAM_CODEC =
            StreamCodec.of(ItemStandingPayload::write, ItemStandingPayload::read);

    /**
     * One place it lies in.
     *
     * @param source what the request names the place by
     * @param server the machine, or the network, as a player calls it
     * @param table  the table it is in, or the port the network is reached by
     * @param mine   whether a request may take from it
     */
    public record Place(String source, String server, String table, long qty, boolean mine) {

        public Place {
            source = TextBounds.clip(source, KEY);
            server = TextBounds.clip(server, NAME);
            table = TextBounds.clip(table, NAME);
        }
    }

    public ItemStandingPayload {
        where = List.copyOf(where.subList(0, Math.min(MAX_PLACES, where.size())));
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ItemStandingPayload payload) {
        IHostAddress.write(buf, payload.host);
        StorageKey.STREAM_CODEC.encode(buf, payload.key);
        buf.writeUtf(payload.network, NAME);
        buf.writeVarLong(payload.free);
        buf.writeVarLong(payload.locked);
        buf.writeVarLong(payload.ours);
        buf.writeVarLong(payload.speed);
        buf.writeVarLong(payload.busy);
        buf.writeUtf(payload.line, NAME);
        PLACES.encode(buf, payload.where);
    }

    private static ItemStandingPayload read(final RegistryFriendlyByteBuf buf) {
        return new ItemStandingPayload(IHostAddress.read(buf), StorageKey.STREAM_CODEC.decode(buf), buf.readUtf(NAME),
                buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(),
                buf.readUtf(NAME), PLACES.decode(buf));
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Place>> PLACES = StreamCodec
            .<RegistryFriendlyByteBuf, Place, String, String, String, Long, Boolean>composite(
                    ByteBufCodecs.stringUtf8(KEY), Place::source,
                    ByteBufCodecs.stringUtf8(NAME), Place::server,
                    ByteBufCodecs.stringUtf8(NAME), Place::table,
                    ByteBufCodecs.VAR_LONG, Place::qty,
                    ByteBufCodecs.BOOL, Place::mine,
                    Place::new)
            .apply(ByteBufCodecs.list(MAX_PLACES));

    @Override
    public CustomPacketPayload.Type<ItemStandingPayload> type() {
        return TYPE;
    }

    /** Client to server: asks how {@code key} stands, or holds some of it by hand, or lets go what is held. */
    public record Ask(IHostAddress host, IHostAddress monitor, String network, StorageKey key, byte action, long amount)
            implements CustomPacketPayload {

        /** Only asks. */
        public static final byte ASK = 0;
        /** Holds {@code amount} of it, so nothing else on the network takes them. */
        public static final byte LOCK = 1;
        /** Lets go what was held of it by hand under no name. */
        public static final byte UNLOCK = 2;

        public static final CustomPacketPayload.Type<Ask> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "ask_item_standing"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Ask::host,
                IHostAddress.STREAM_CODEC, Ask::monitor,
                ByteBufCodecs.stringUtf8(NAME), Ask::network,
                StorageKey.STREAM_CODEC, Ask::key,
                ByteBufCodecs.BYTE, Ask::action,
                ByteBufCodecs.VAR_LONG, Ask::amount,
                Ask::new);

        @Override
        public CustomPacketPayload.Type<Ask> type() {
            return TYPE;
        }
    }
}
