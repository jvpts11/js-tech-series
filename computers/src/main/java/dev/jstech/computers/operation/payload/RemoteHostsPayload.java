/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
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
 * Server to client: the machines Remote Control can take over from the computer at {@code from}, every other
 * computer on the network, with what it runs and whether it is up.
 */
public record RemoteHostsPayload(IHostAddress from, List<Entry> hosts) implements CustomPacketPayload {

    /**
     * One remotely reachable machine: where it is, what kind of machine it is, read in the player's language, and
     * what it is running; and the names a list shows it by: the one a player gave it, its full name and its address.
     */
    public record Entry(long pos, String hostname, Text type, String os, boolean running, String description,
                        String fqdn, String address) {

        public Entry {
            description = TextBounds.clip(description, MOST_NAME);
            fqdn = TextBounds.clip(fqdn, MOST_NAME);
            address = TextBounds.clip(address, MOST_NAME);
        }

        /** A machine the network knows no other names for. */
        public Entry(final long pos, final String hostname, final Text type, final String os, final boolean running) {
            this(pos, hostname, type, os, running, "", "", "");
        }
    }

    public static final int MAX_HOSTS = 64;
    /** The longest name or address an entry carries. */
    public static final int MOST_NAME = 253;

    public static final CustomPacketPayload.Type<RemoteHostsPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "remote_hosts"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Entry> ENTRY_CODEC = StreamCodec.of(
            (buf, e) -> {
                buf.writeVarLong(e.pos());
                buf.writeUtf(e.hostname());
                TextCodecs.STREAM_CODEC.encode(buf, e.type());
                buf.writeUtf(e.os());
                buf.writeBoolean(e.running());
                buf.writeUtf(e.description(), MOST_NAME);
                buf.writeUtf(e.fqdn(), MOST_NAME);
                buf.writeUtf(e.address(), MOST_NAME);
            },
            buf -> new Entry(buf.readVarLong(), buf.readUtf(), TextCodecs.STREAM_CODEC.decode(buf), buf.readUtf(),
                    buf.readBoolean(), buf.readUtf(MOST_NAME), buf.readUtf(MOST_NAME), buf.readUtf(MOST_NAME)));

    public static final StreamCodec<RegistryFriendlyByteBuf, RemoteHostsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RemoteHostsPayload::from,
                    ENTRY_CODEC.apply(ByteBufCodecs.list(MAX_HOSTS)), RemoteHostsPayload::hosts,
                    RemoteHostsPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public RemoteHostsPayload {
        hosts = List.copyOf(hosts);
    }

    @Override
    public CustomPacketPayload.Type<RemoteHostsPayload> type() {
        return TYPE;
    }
}
