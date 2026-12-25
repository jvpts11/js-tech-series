/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.storage.DiskHealth;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the Storage Insights dashboard. Carries the network-wide totals (item count, distinct
 * types, server count), the types held for the bar chart, the biggest first ({@link #topItems}: the biggest few, or
 * all of them for a window that searches), the smallest non-empty types as low-stock candidates the client filters
 * against a threshold ({@link #lowItems}), and how much each server holds ({@link #servers}). Sent in reply to
 * {@link RequestStorageInsightsPayload}, for the windows of the computer at {@code host}.
 */
public record StorageInsightsPayload(IHostAddress host, long totalItems, int typeCount, int serverCount,
                                     List<NetworkItemEntry> topItems, List<NetworkItemEntry> lowItems,
                                     List<NetworkItemEntry.StorageShare> servers, List<DiskHealth> serverHealth)
        implements CustomPacketPayload {

    /** The biggest types the chart shows with nothing searched for. */
    public static final int MAX_TOP = 16;
    public static final int MAX_LOW = 24;
    public static final int MAX_SERVERS = 32;

    public static final CustomPacketPayload.Type<StorageInsightsPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "storage_insights"));

    // Hand-written: more components than a composite overload takes.
    public static final StreamCodec<RegistryFriendlyByteBuf, StorageInsightsPayload> STREAM_CODEC =
            StreamCodec.of(StorageInsightsPayload::encode, StorageInsightsPayload::decode);

    private static void encode(final RegistryFriendlyByteBuf buf, final StorageInsightsPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.host);
        buf.writeVarLong(p.totalItems);
        buf.writeVarInt(p.typeCount);
        buf.writeVarInt(p.serverCount);
        NetworkItemEntry.LIST_CODEC.encode(buf, p.topItems);
        NetworkItemEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LOW)).encode(buf, p.lowItems);
        NetworkItemEntry.StorageShare.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SERVERS)).encode(buf, p.servers);
        DiskHealth.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SERVERS)).encode(buf, p.serverHealth);
    }

    private static StorageInsightsPayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final long totalItems = buf.readVarLong();
        final int typeCount = buf.readVarInt();
        final int serverCount = buf.readVarInt();
        final List<NetworkItemEntry> top = NetworkItemEntry.LIST_CODEC.decode(buf);
        final List<NetworkItemEntry> low =
                NetworkItemEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_LOW)).decode(buf);
        final List<NetworkItemEntry.StorageShare> servers =
                NetworkItemEntry.StorageShare.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SERVERS)).decode(buf);
        final List<DiskHealth> health = DiskHealth.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SERVERS)).decode(buf);
        return new StorageInsightsPayload(host, totalItems, typeCount, serverCount, top, low, servers, health);
    }

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public StorageInsightsPayload {
        topItems = List.copyOf(topItems);
        lowItems = List.copyOf(lowItems);
        servers = List.copyOf(servers);
        serverHealth = List.copyOf(serverHealth);
    }

    /** Whether {@link #topItems} is every type the network holds, or as many as a view is ever sent. */
    public boolean everything() {
        return topItems.size() >= Math.min(typeCount, NetworkItemEntry.MAX_ENTRIES);
    }

    /** What corruption did to the server at {@code index} of {@link #servers}: sound when nothing did. */
    public DiskHealth healthOf(final int index) {
        return index >= 0 && index < serverHealth.size() ? serverHealth.get(index) : DiskHealth.SOUND;
    }

    @Override
    public CustomPacketPayload.Type<StorageInsightsPayload> type() {
        return TYPE;
    }
}
