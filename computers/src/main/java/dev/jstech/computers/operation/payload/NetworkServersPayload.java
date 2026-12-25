/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: every Server on the network with its display name and free space, for the destination picker in the
 * request popup's advanced mode (where a MOVE can target a specific Server), on the screen of the computer at
 * {@code host}.
 */
public record NetworkServersPayload(IHostAddress host, List<ServerEntry> servers) implements CustomPacketPayload {

    public static final int MAX = 64;
    /** The longest full name or address an entry carries. */
    public static final int MOST_NAME = 253;

    /**
     * One computer of the network a request can go to.
     *
     * @param key     its node
     * @param name    the name people see: the one a player gave it, else what it is
     * @param free    the room left in it
     * @param fqdn    its full name on the network, empty when the network does not know it
     * @param address its IPv4 address, empty when it holds none
     */
    public record ServerEntry(String key, String name, long free, String fqdn, String address) {

        public static final StreamCodec<RegistryFriendlyByteBuf, ServerEntry> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, ServerEntry::key,
                        ByteBufCodecs.STRING_UTF8, ServerEntry::name,
                        ByteBufCodecs.VAR_LONG, ServerEntry::free,
                        ByteBufCodecs.stringUtf8(MOST_NAME), ServerEntry::fqdn,
                        ByteBufCodecs.stringUtf8(MOST_NAME), ServerEntry::address,
                        ServerEntry::new);

        public ServerEntry {
            fqdn = TextBounds.clip(fqdn, MOST_NAME);
            address = TextBounds.clip(address, MOST_NAME);
        }

        /** A computer the network has no names for yet. */
        public ServerEntry(final String key, final String name, final long free) {
            this(key, name, free, "", "");
        }
    }

    public static final CustomPacketPayload.Type<NetworkServersPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "network_servers"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkServersPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, NetworkServersPayload::host,
                    ServerEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX)), NetworkServersPayload::servers,
                    NetworkServersPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public NetworkServersPayload {
        servers = List.copyOf(servers);
    }

    @Override
    public CustomPacketPayload.Type<NetworkServersPayload> type() {
        return TYPE;
    }
}
