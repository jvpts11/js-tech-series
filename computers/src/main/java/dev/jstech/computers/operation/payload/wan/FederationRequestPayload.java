/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.wan;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PayloadCodecs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Network Interactor's Federated tab asks what the networks this one is federated with hold, and
 * has something done there: items taken from it, sent to it, or crafted on it.
 *
 * @param hostPos    the computer asked through
 * @param monitorPos the monitor it is asked at
 * @param network    the network asked about, by its id; {@link FederationStatePayload#ALL} for every one together
 * @param action     what is done
 * @param key        what it is done with
 * @param amount     how many
 * @param how        where from, where to and how soon
 */
public record FederationRequestPayload(IHostAddress hostPos, IHostAddress monitorPos, String network, byte action,
                                       Optional<StorageKey> key, long amount, How how)
        implements CustomPacketPayload {

    /** Only asks. */
    public static final byte ASK = 0;
    /** Takes {@code amount} of {@code key} from that network into this computer, or where {@code how} says. */
    public static final byte TAKE = 1;
    /** Sends the stack on the player's cursor to that network. */
    public static final byte SEND = 2;
    /** Has that network craft {@code amount} of {@code key}, which stays there. */
    public static final byte CRAFT = 3;
    /** Sends {@code amount} of {@code key} this network keeps to that one. */
    public static final byte SEND_STORED = 4;
    public static final CustomPacketPayload.Type<FederationRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "federation_request"));
    private static final int ID = 40;

    public static final StreamCodec<RegistryFriendlyByteBuf, FederationRequestPayload> STREAM_CODEC =
            StreamCodec.of(FederationRequestPayload::write, FederationRequestPayload::read);

    /**
     * How a request is made.
     *
     * @param sources the servers there it may take from by their names, or the networks themselves by their ids with
     *                every network shown together; empty for any
     * @param dest    the computer here it brings them to, by its node; empty for the one that asks
     */
    public record How(List<String> sources, String dest, OperationPriority priority) {

        public static final int MAX_SOURCES = 64;
        private static final int NAME = 64;
        /** From anywhere there to the computer that asks, at the usual level. */
        public static final How PLAIN = new How(List.of(), "", OperationPriority.DEFAULT);

        private static final StreamCodec<RegistryFriendlyByteBuf, How> STREAM_CODEC = StreamCodec
                .<RegistryFriendlyByteBuf, How, List<String>, String, OperationPriority>composite(
                        ByteBufCodecs.stringUtf8(NAME).<RegistryFriendlyByteBuf>cast()
                                .apply(ByteBufCodecs.list(MAX_SOURCES)), How::sources,
                        ByteBufCodecs.stringUtf8(NAME), How::dest,
                        PayloadCodecs.PRIORITY, How::priority,
                        How::new);

        public How {
            sources = List.copyOf(sources);
        }
    }

    /** A request with nothing said of where from, where to or how soon. */
    public FederationRequestPayload(final IHostAddress hostPos, final IHostAddress monitorPos, final String network,
                                    final byte action, final Optional<StorageKey> key, final long amount) {
        this(hostPos, monitorPos, network, action, key, amount, How.PLAIN);
    }

    /** Asks what {@code network} holds, and does nothing. */
    public static FederationRequestPayload ask(final IHostAddress hostPos, final IHostAddress monitorPos,
                                               final String network) {
        return new FederationRequestPayload(hostPos, monitorPos, network, ASK, Optional.empty(), 0L);
    }

    private static void write(final RegistryFriendlyByteBuf buf, final FederationRequestPayload payload) {
        IHostAddress.write(buf, payload.hostPos);
        IHostAddress.write(buf, payload.monitorPos);
        buf.writeUtf(payload.network, ID);
        buf.writeByte(payload.action);
        ByteBufCodecs.optional(StorageKey.STREAM_CODEC).encode(buf, payload.key);
        buf.writeVarLong(payload.amount);
        How.STREAM_CODEC.encode(buf, payload.how);
    }

    private static FederationRequestPayload read(final RegistryFriendlyByteBuf buf) {
        return new FederationRequestPayload(IHostAddress.read(buf), IHostAddress.read(buf), buf.readUtf(ID),
                buf.readByte(), ByteBufCodecs.optional(StorageKey.STREAM_CODEC).decode(buf), buf.readVarLong(),
                How.STREAM_CODEC.decode(buf));
    }

    @Override
    public CustomPacketPayload.Type<FederationRequestPayload> type() {
        return TYPE;
    }
}
