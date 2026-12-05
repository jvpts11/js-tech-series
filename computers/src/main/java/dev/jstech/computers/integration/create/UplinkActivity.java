/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/**
 * What a Logistics Uplink did lately, newest first, for its ACTIVITY tab: each package packed for Create or unpacked
 * from it, and each order, as an Operation is shown. The network's log keeps the same moves as Operations of its own.
 *
 * @param entries the moves, newest first, at most {@link #KEPT}
 */
public record UplinkActivity(List<Entry> entries) {

    /** How many moves it keeps. */
    public static final int KEPT = 16;
    /** It did nothing yet. */
    public static final UplinkActivity NONE = new UplinkActivity(List.of());

    /** A package went out to Create. */
    public static final byte PACKED = 0;
    /** A package came in from Create. */
    public static final byte UNPACKED = 1;
    /** An order went out to Create and waits for its package. */
    public static final byte ORDERED = 2;
    /** An order's package came. */
    public static final byte ARRIVED = 3;
    /** Something Create asked for was kept back: the uplink keeps that much, or refuses Create's orders. */
    public static final byte KEPT_BACK = 4;
    /** An order could not go out: no Create network, or its Packager too busy. */
    public static final byte REFUSED = 5;

    public static final Codec<UplinkActivity> CODEC = Entry.CODEC.listOf()
            .xmap(UplinkActivity::new, UplinkActivity::entries);
    public static final StreamCodec<RegistryFriendlyByteBuf, UplinkActivity> STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.list(KEPT)).map(UplinkActivity::new, UplinkActivity::entries);

    public UplinkActivity {
        entries = List.copyOf(entries);
    }

    /** The same with {@code entry} as the newest, the oldest let go past {@link #KEPT}. */
    public UplinkActivity with(final Entry entry) {
        final List<Entry> next = new ArrayList<>(KEPT);
        next.add(entry);
        for (int i = 0; i < entries.size() && next.size() < KEPT; i++) {
            next.add(entries.get(i));
        }
        return new UplinkActivity(List.copyOf(next));
    }

    /**
     * One move.
     *
     * @param dayTime the time of day it happened, as the game counts it
     * @param what    what moved, by name
     * @param amount  how many
     * @param kind    {@link #PACKED}, {@link #UNPACKED}, {@link #ORDERED}, {@link #ARRIVED}, {@link #KEPT_BACK} or
     *                {@link #REFUSED}
     * @param address where a package went or came from; empty when unknown
     */
    public record Entry(long dayTime, String what, long amount, byte kind, String address) {

        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("time").forGetter(Entry::dayTime),
                Codec.STRING.fieldOf("what").forGetter(Entry::what),
                Codec.LONG.fieldOf("amount").forGetter(Entry::amount),
                Codec.BYTE.fieldOf("kind").forGetter(Entry::kind),
                Codec.STRING.optionalFieldOf("address", "").forGetter(Entry::address)
        ).apply(i, Entry::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, Entry::dayTime,
                ByteBufCodecs.STRING_UTF8, Entry::what,
                ByteBufCodecs.VAR_LONG, Entry::amount,
                ByteBufCodecs.BYTE, Entry::kind,
                ByteBufCodecs.STRING_UTF8, Entry::address,
                Entry::new);
    }
}
