/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a pair of augmented reality glasses shows its wearer over the world
 * (computers/docs/design/peripherals.md), a few times a second while they are worn.
 *
 * @param via     through what they reach the network; empty when they reach none
 * @param percent how full their battery is, in hundredths
 * @param cards   the machines before the wearer, the one looked at first
 * @param cables  the networks of the cables of the block looked at, a cable each
 * @param notice  the event log's newest warning, while it is fresh
 * @param moves   what the buses near moved in the last second
 */
public record GlassesViewPayload(Text via, int percent, List<Card> cards, List<CableNote> cables,
                                 Optional<Notice> notice, List<BusMove> moves) implements CustomPacketPayload {

    /** The most machines, cables and moves told at once. */
    public static final int MOST_CARDS = 4;
    public static final int MOST_CABLES = 8;
    public static final int MOST_MOVES = 32;

    public static final CustomPacketPayload.Type<GlassesViewPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "glasses_view"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GlassesViewPayload> STREAM_CODEC =
            StreamCodec.composite(
                    TextCodecs.STREAM_CODEC, GlassesViewPayload::via,
                    ByteBufCodecs.VAR_INT, GlassesViewPayload::percent,
                    Card.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_CARDS)), GlassesViewPayload::cards,
                    CableNote.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_CABLES)), GlassesViewPayload::cables,
                    ByteBufCodecs.optional(Notice.STREAM_CODEC), GlassesViewPayload::notice,
                    BusMove.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_MOVES)), GlassesViewPayload::moves,
                    GlassesViewPayload::new);

    public GlassesViewPayload {
        cards = List.copyOf(cards);
        cables = List.copyOf(cables);
        moves = List.copyOf(moves);
    }

    @Override
    public CustomPacketPayload.Type<GlassesViewPayload> type() {
        return TYPE;
    }

    /**
     * A machine's card.
     *
     * @param at       where the machine stands
     * @param name     what it is called
     * @param does     the Operation it runs, or how it stands
     * @param busy     whether it runs one
     * @param aimed    whether the wearer looks at it
     * @param celsius  how hot it is, or {@link #UNKNOWN}
     * @param watts    what it draws
     * @param used     the items it holds
     * @param capacity the items it can hold; none for one that holds none
     */
    public record Card(BlockPos at, Text name, Text does, boolean busy, boolean aimed, int celsius, int watts,
                       long used, long capacity) {

        /** The heat of a machine nothing measures. */
        public static final int UNKNOWN = Integer.MIN_VALUE;

        public static final StreamCodec<ByteBuf, Card> STREAM_CODEC = StreamCodec.of(
                (buf, card) -> {
                    BlockPos.STREAM_CODEC.encode(buf, card.at());
                    TextCodecs.STREAM_CODEC.encode(buf, card.name());
                    TextCodecs.STREAM_CODEC.encode(buf, card.does());
                    buf.writeBoolean(card.busy());
                    buf.writeBoolean(card.aimed());
                    buf.writeInt(card.celsius());
                    ByteBufCodecs.VAR_INT.encode(buf, card.watts());
                    ByteBufCodecs.VAR_LONG.encode(buf, card.used());
                    ByteBufCodecs.VAR_LONG.encode(buf, card.capacity());
                },
                buf -> new Card(BlockPos.STREAM_CODEC.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                        TextCodecs.STREAM_CODEC.decode(buf), buf.readBoolean(), buf.readBoolean(), buf.readInt(),
                        ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf),
                        ByteBufCodecs.VAR_LONG.decode(buf)));
    }

    /**
     * A cable of the block looked at.
     *
     * @param cable   the cable, by its item's id
     * @param network what the network it carries is called; empty while it carries none
     */
    public record CableNote(ResourceLocation cable, String network) {

        public static final StreamCodec<ByteBuf, CableNote> STREAM_CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, CableNote::cable,
                ByteBufCodecs.STRING_UTF8, CableNote::network,
                CableNote::new);
    }

    /**
     * What the event log says.
     *
     * @param text  the machine it is about and what happened
     * @param error whether it is an error, or a warning
     */
    public record Notice(Text text, boolean error) {

        public static final StreamCodec<ByteBuf, Notice> STREAM_CODEC = StreamCodec.composite(
                TextCodecs.STREAM_CODEC, Notice::text,
                ByteBufCodecs.BOOL, Notice::error,
                Notice::new);
    }

    /**
     * What a bus moved.
     *
     * @param cable the cable block the bus is on
     * @param face  the face of it the bus is on
     * @param item  the item it moved, by its id
     * @param into  whether it went into the network, or out of it
     */
    public record BusMove(BlockPos cable, Direction face, ResourceLocation item, boolean into) {

        public static final StreamCodec<ByteBuf, BusMove> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, BusMove::cable,
                Direction.STREAM_CODEC, BusMove::face,
                ResourceLocation.STREAM_CODEC, BusMove::item,
                ByteBufCodecs.BOOL, BusMove::into,
                BusMove::new);
    }
}
