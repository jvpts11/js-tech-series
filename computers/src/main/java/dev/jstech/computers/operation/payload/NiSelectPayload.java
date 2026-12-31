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
import dev.jstech.core.jstechseries.operation.OperationPriority;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Client to server: an advanced request from the Network Interactor: pull a quantity of a type from a
 * chosen set of source Servers, into a chosen destination. Mirrors the MC-NET terminal's SELECT so the NI
 * reuses the same dispatch ({@code resolveDest} + {@code submitNetworkSelect}/{@code submitNetworkMove}).
 *
 * <p>The destination is encoded as a single key: {@code ""} means this computer's own local storage (a
 * plain SELECT); a non-empty Server/computer key means a MOVE into that target.
 *
 * @param host       the computer the desktop is bound to
 * @param monitorPos the monitor used, validated against the player's reach
 * @param key        the data type requested
 * @param quantity   how many to pull
 * @param serverKeys the chosen source Server keys; empty means "all sources"
 * @param destKey    the destination key ({@code ""} = this computer, else a Server/computer key)
 * @param priority   the level the Operation is scheduled at
 * @param hand       whether what lands in this computer goes on into the inventory of whoever asked
 */
public record NiSelectPayload(IHostAddress host, IHostAddress monitorPos, StorageKey key, long quantity,
                              List<String> serverKeys, String destKey, OperationPriority priority,
                              boolean hand) implements CustomPacketPayload {

    public static final int MAX_SERVERS = 64;
    /** What a source written as a database's table on a server keeps between the two: {@code shop.ores|srv-3}. */
    public static final String TABLE_MARK = "|";
    /* A source is a server's key, or a table's name and a server's; the destination is a server's key. */
    private static final int KEY_LENGTH = 160;

    public static final CustomPacketPayload.Type<NiSelectPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "ni_select"));

    // Built by hand because the record has more components than StreamCodec.composite carries.
    public static final StreamCodec<RegistryFriendlyByteBuf, NiSelectPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, p) -> {
                        IHostAddress.write(buf, p.host());
                        IHostAddress.write(buf, p.monitorPos());
                        StorageKey.STREAM_CODEC.encode(buf, p.key());
                        buf.writeVarLong(p.quantity());
                        final int count = Math.min(p.serverKeys().size(), MAX_SERVERS);
                        buf.writeVarInt(count);
                        for (int i = 0; i < count; i++) {
                            ByteBufCodecs.stringUtf8(KEY_LENGTH).encode(buf, p.serverKeys().get(i));
                        }
                        ByteBufCodecs.stringUtf8(KEY_LENGTH).encode(buf, p.destKey());
                        PayloadCodecs.PRIORITY.encode(buf, p.priority());
                        buf.writeBoolean(p.hand());
                    },
                    buf -> {
                        final IHostAddress host = IHostAddress.read(buf);
                        final IHostAddress monitor = IHostAddress.read(buf);
                        final StorageKey key = StorageKey.STREAM_CODEC.decode(buf);
                        final long quantity = buf.readVarLong();
                        // Bounded both ways: a count below none, which only a tampered client sends, reads as none.
                        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX_SERVERS));
                        final List<String> sources = new ArrayList<>(count);
                        for (int i = 0; i < count; i++) {
                            sources.add(ByteBufCodecs.stringUtf8(KEY_LENGTH).decode(buf));
                        }
                        final String destKey = ByteBufCodecs.stringUtf8(KEY_LENGTH).decode(buf);
                        final OperationPriority priority = PayloadCodecs.PRIORITY.decode(buf);
                        return new NiSelectPayload(host, monitor, key, quantity, List.copyOf(sources), destKey,
                                priority, buf.readBoolean());
                    });

    /* Copied on the way in, so what arrives from a client cannot change under whoever is acting on it. */
    public NiSelectPayload {
        serverKeys = List.copyOf(serverKeys);
    }

    @Override
    public CustomPacketPayload.Type<NiSelectPayload> type() {
        return TYPE;
    }
}
