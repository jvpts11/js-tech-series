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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: what the network makes {@code key} with and what it uses {@code key} in, for the Network
 * Interactor's details panel. {@code madeBy} lists every recipe whose result is the key, one line each (its
 * name, kind and machines); {@code usedIn} names the results of the patterns that consume it. {@code network} is the
 * network asked about, as the request named it: empty for the panel's own.
 */
public record ItemRecipesPayload(StorageKey key, String network, List<Text> madeBy, List<Text> usedIn)
        implements CustomPacketPayload {

    public static final int MAX_LINES = 16;

    public static final CustomPacketPayload.Type<ItemRecipesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "item_recipes"));

    /* The network it answers for comes back as it was asked, so the panel files the answer under it. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemRecipesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    StorageKey.STREAM_CODEC, ItemRecipesPayload::key,
                    ByteBufCodecs.stringUtf8(RequestItemRecipesPayload.MOST_NETWORK_CHARS),
                    ItemRecipesPayload::network,
                    TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), ItemRecipesPayload::madeBy,
                    TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LINES)), ItemRecipesPayload::usedIn,
                    ItemRecipesPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public ItemRecipesPayload {
        madeBy = List.copyOf(madeBy);
        usedIn = List.copyOf(usedIn);
    }

    @Override
    public CustomPacketPayload.Type<ItemRecipesPayload> type() {
        return TYPE;
    }
}
