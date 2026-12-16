/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Network Interactor's details panel asks what makes {@code key} and what uses it, for the item
 * it is showing: on this network, or, from its Federated tab, on the federated network {@code network} names by its
 * id ({@code FederationStatePayload.ALL} for the first in the order of the ports that makes it; empty for this one).
 * Answered with an {@link ItemRecipesPayload}.
 */
public record RequestItemRecipesPayload(IHostAddress hostPos, IHostAddress monitorPos, StorageKey key, String network)
        implements CustomPacketPayload {

    /** The longest network a request names: a network's id, or the mark for all of them. */
    public static final int MOST_NETWORK_CHARS = 64;

    public static final CustomPacketPayload.Type<RequestItemRecipesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "request_item_recipes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestItemRecipesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestItemRecipesPayload::hostPos,
                    IHostAddress.STREAM_CODEC, RequestItemRecipesPayload::monitorPos,
                    StorageKey.STREAM_CODEC, RequestItemRecipesPayload::key,
                    ByteBufCodecs.stringUtf8(MOST_NETWORK_CHARS), RequestItemRecipesPayload::network,
                    RequestItemRecipesPayload::new);

    @Override
    public CustomPacketPayload.Type<RequestItemRecipesPayload> type() {
        return TYPE;
    }
}
