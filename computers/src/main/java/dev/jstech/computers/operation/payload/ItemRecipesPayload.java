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
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: what the network makes {@code key} with and what it uses {@code key} in, for the Network
 * Interactor's details panel. {@code madeBy} lists every recipe whose result is the key, one line each (its
 * name, kind and machines); {@code usedIn} names the results of the patterns that consume it; {@code where} says where
 * it lies, by database, table and server. {@code network} is the network asked about, as the request named it: empty
 * for the panel's own. {@code host} is the computer whose window asked, the only one the answer is for.
 */
public record ItemRecipesPayload(IHostAddress host, StorageKey key, String network, List<Text> madeBy,
                                 List<Text> usedIn, List<Where> where)
        implements CustomPacketPayload {

    public static final int MAX_LINES = 16;
    private static final int MAX_NAME = 64;

    public static final CustomPacketPayload.Type<ItemRecipesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "item_recipes"));

    /** A row of where the item lies: the database and table, the server, how many, and whether it is away. */
    public record Where(String table, String server, long qty, boolean away) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Where> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_NAME), Where::table,
                ByteBufCodecs.stringUtf8(MAX_NAME), Where::server,
                ByteBufCodecs.VAR_LONG, Where::qty,
                ByteBufCodecs.BOOL, Where::away,
                Where::new);

        /*
         * A database, a table and a server are called whatever a player typed, a whole statement long at the most.
         * Each is cut to what the row carries, since a name past it throws as it is written and drops the player.
         */
        public Where {
            table = TextBounds.clip(table, MAX_NAME);
            server = TextBounds.clip(server, MAX_NAME);
        }
    }

    /* The network it answers for comes back as it was asked, so the panel files the answer under it. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemRecipesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ItemRecipesPayload::host,
                    StorageKey.STREAM_CODEC, ItemRecipesPayload::key,
                    ByteBufCodecs.stringUtf8(RequestItemRecipesPayload.MOST_NETWORK_CHARS),
                    ItemRecipesPayload::network,
                    TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), ItemRecipesPayload::madeBy,
                    TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), ItemRecipesPayload::usedIn,
                    Where.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), ItemRecipesPayload::where,
                    ItemRecipesPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public ItemRecipesPayload {
        madeBy = PayloadCodecs.first(madeBy, MAX_LINES);
        usedIn = PayloadCodecs.first(usedIn, MAX_LINES);
        where = PayloadCodecs.first(where, MAX_LINES);
    }

    /** An answer that says nothing of where the item lies: another network's, across a federation. */
    public ItemRecipesPayload(final IHostAddress host, final StorageKey key, final String network,
                              final List<Text> madeBy, final List<Text> usedIn) {
        this(host, key, network, madeBy, usedIn, List.of());
    }

    @Override
    public CustomPacketPayload.Type<ItemRecipesPayload> type() {
        return TYPE;
    }
}
