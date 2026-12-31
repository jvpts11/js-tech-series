/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what making the things a drawing lacks takes, or that they are being made.
 *
 * @param host    the computer that asked
 * @param things  each thing asked for, in the order it was
 * @param raw     what it all comes down to
 * @param ticks   how long it would take, about; 0 when it cannot be told
 * @param smelts  what of the short raw things the network could smelt first, from what, empty for nothing
 * @param done    whether the order was given
 * @param said    how that went, in words
 */
public record ParadoxMissingPayload(IHostAddress host, List<Thing> things, List<Raw> raw, int ticks,
                                    List<Smelt> smelts, boolean done, Text said) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxMissingPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_missing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxMissingPayload> STREAM_CODEC =
            StreamCodec.of(ParadoxMissingPayload::write, ParadoxMissingPayload::read);

    public ParadoxMissingPayload {
        things = List.copyOf(things);
        raw = List.copyOf(raw);
        smelts = List.copyOf(smelts);
    }

    @Override
    public CustomPacketPayload.Type<ParadoxMissingPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ParadoxMissingPayload payload) {
        IHostAddress.write(buf, payload.host());
        Thing.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.things());
        Raw.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.raw());
        buf.writeVarInt(payload.ticks());
        Smelt.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.smelts());
        buf.writeBoolean(payload.done());
        TextCodecs.STREAM_CODEC.encode(buf, payload.said());
    }

    private static ParadoxMissingPayload read(final RegistryFriendlyByteBuf buf) {
        return new ParadoxMissingPayload(IHostAddress.read(buf),
                Thing.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf),
                Raw.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), buf.readVarInt(),
                Smelt.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf), buf.readBoolean(),
                TextCodecs.STREAM_CODEC.decode(buf));
    }

    /**
     * A thing asked for.
     *
     * @param have  how many of those needed the network holds
     * @param made  whether the network can make the rest
     */
    public record Thing(String item, int need, int have, boolean made) {

        static final StreamCodec<RegistryFriendlyByteBuf, Thing> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Thing::item,
                ByteBufCodecs.VAR_INT, Thing::need,
                ByteBufCodecs.VAR_INT, Thing::have,
                ByteBufCodecs.BOOL, Thing::made,
                Thing::new);
    }

    /** What the making comes down to, by its id: how much of it is needed and how much the network holds. */
    public record Raw(String thing, long need, long have) {

        static final StreamCodec<RegistryFriendlyByteBuf, Raw> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Raw::thing,
                ByteBufCodecs.VAR_LONG, Raw::need,
                ByteBufCodecs.VAR_LONG, Raw::have,
                Raw::new);
    }

    /** A thing the network could smelt from another it holds, both by their ids. */
    public record Smelt(String thing, String from) {

        static final StreamCodec<RegistryFriendlyByteBuf, Smelt> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Smelt::thing,
                ByteBufCodecs.STRING_UTF8, Smelt::from,
                Smelt::new);
    }
}
