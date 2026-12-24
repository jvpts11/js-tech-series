/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * One row in the network/storage view: the data type held (item OR fluid, via {@link StorageKey}), the true
 * total on the network (which may exceed a stack/bucket), and where it is stored ({@link #shares}, one entry
 * per server/storage that holds it, for the details panel; empty for views without a per-server breakdown).
 */
public record NetworkItemEntry(StorageKey key, long total, List<StorageShare> shares) {

    /** Where a data type lives: a server/storage label and how much of the type that one holds. */
    public record StorageShare(Text label, long qty) {
        public static final StreamCodec<RegistryFriendlyByteBuf, StorageShare> STREAM_CODEC =
                StreamCodec.composite(
                        TextCodecs.STREAM_CODEC, StorageShare::label,
                        ByteBufCodecs.VAR_LONG, StorageShare::qty,
                        StorageShare::new);
    }

    /** Wire cap on the per-server breakdown so encoding never overflows; a type in more servers is truncated. */
    public static final int MAX_SHARES = 64;
    /** The kinds a view of a storage is sent at most, the most held first: more than a large mod pack's network has. */
    public static final int MAX_ENTRIES = 4096;

    /** Convenience for views without a per-server breakdown (local storage, the terminal). */
    public NetworkItemEntry(final StorageKey key, final long total) {
        this(key, total, List.of());
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkItemEntry> STREAM_CODEC =
            StreamCodec.composite(
                    StorageKey.STREAM_CODEC, NetworkItemEntry::key,
                    ByteBufCodecs.VAR_LONG, NetworkItemEntry::total,
                    StorageShare.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SHARES)), NetworkItemEntry::shares,
                    NetworkItemEntry::new);

    /**
     * A whole view of a storage: at most {@link #MAX_ENTRIES} kinds. The storages the shares name are written once,
     * ahead of the kinds, which say which of them each share is on by its place, since a large network's few servers
     * hold thousands of kinds.
     */
    public static final StreamCodec<RegistryFriendlyByteBuf, List<NetworkItemEntry>> LIST_CODEC =
            StreamCodec.of(NetworkItemEntry::writeAll, NetworkItemEntry::readAll);

    /* Copied on the way in, so what a view is handed cannot change under it while the network works on. */
    public NetworkItemEntry {
        shares = List.copyOf(shares);
    }

    /**
     * What {@code totals} holds as a view lists it, the most held first and as many as a view is sent; {@code shares}
     * says where each kind lives, for a view that shows it.
     */
    public static List<NetworkItemEntry> ranked(final Map<StorageKey, Long> totals,
                                                final Function<StorageKey, List<StorageShare>> shares) {
        return totals.entrySet().stream()
                .sorted(Map.Entry.<StorageKey, Long>comparingByValue().reversed()
                        .thenComparing(held -> held.getKey().fullId()))
                .limit(MAX_ENTRIES)
                .map(held -> new NetworkItemEntry(held.getKey(), held.getValue(), shares.apply(held.getKey())))
                .toList();
    }

    private static void writeAll(final RegistryFriendlyByteBuf buf, final List<NetworkItemEntry> entries) {
        final Map<Text, Integer> places = new LinkedHashMap<>();
        for (final NetworkItemEntry entry : entries) {
            for (final StorageShare share : entry.shares) {
                places.putIfAbsent(share.label(), places.size());
            }
        }
        buf.writeVarInt(places.size());
        places.keySet().forEach(label -> TextCodecs.STREAM_CODEC.encode(buf, label));
        buf.writeVarInt(entries.size());
        for (final NetworkItemEntry entry : entries) {
            StorageKey.STREAM_CODEC.encode(buf, entry.key);
            buf.writeVarLong(entry.total);
            buf.writeVarInt(entry.shares.size());
            for (final StorageShare share : entry.shares) {
                buf.writeVarInt(places.get(share.label()));
                buf.writeVarLong(share.qty());
            }
        }
    }

    private static List<NetworkItemEntry> readAll(final RegistryFriendlyByteBuf buf) {
        final int named = checked(buf.readVarInt(), MAX_ENTRIES * MAX_SHARES);
        final List<Text> places = new ArrayList<>();
        for (int i = 0; i < named; i++) {
            places.add(TextCodecs.STREAM_CODEC.decode(buf));
        }
        final int count = checked(buf.readVarInt(), MAX_ENTRIES);
        final List<NetworkItemEntry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final StorageKey key = StorageKey.STREAM_CODEC.decode(buf);
            final long total = buf.readVarLong();
            final int held = checked(buf.readVarInt(), MAX_SHARES);
            final List<StorageShare> shares = new ArrayList<>(held);
            for (int s = 0; s < held; s++) {
                shares.add(new StorageShare(places.get(checked(buf.readVarInt(), named - 1)), buf.readVarLong()));
            }
            entries.add(new NetworkItemEntry(key, total, shares));
        }
        return entries;
    }

    private static int checked(final int count, final int most) {
        if (count < 0 || count > most) {
            throw new DecoderException("a view of a storage says " + count + " where at most " + most + " fit");
        }
        return count;
    }

    public boolean isFluid() {
        return key.isFluid();
    }

    public boolean isChemical() {
        return key.isChemical();
    }

    public ItemStack icon() {
        return key.stack(1);
    }

    public Component name() {
        return key.displayName();
    }
}
