/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what sending a plan came to, or would come to.
 *
 * @param host    the computer that asked
 * @param network what the network is called, or empty for a computer on none
 * @param done    whether it was done, rather than only told
 * @param said    how it went, in words; empty for what was only told
 * @param rows    each recipe's, in the order they were sent
 */
public record ParadoxSentPayload(IHostAddress host, String network, boolean done, Text said, List<Row> rows)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxSentPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_sent"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxSentPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ParadoxSentPayload::host,
                    ByteBufCodecs.STRING_UTF8, ParadoxSentPayload::network,
                    ByteBufCodecs.BOOL, ParadoxSentPayload::done,
                    TextCodecs.STREAM_CODEC, ParadoxSentPayload::said,
                    Row.STREAM_CODEC.apply(ByteBufCodecs.list()), ParadoxSentPayload::rows,
                    ParadoxSentPayload::new);

    public ParadoxSentPayload {
        rows = List.copyOf(rows);
    }

    @Override
    public CustomPacketPayload.Type<ParadoxSentPayload> type() {
        return TYPE;
    }

    /**
     * What came of a recipe.
     *
     * @param found    how many machines that run it the network feeds
     * @param takes    how many take it
     * @param there    how many hold it already
     * @param full     how many have no room for it
     * @param unrouted how many have no router for one of its inputs
     * @param drivenBy the computer that drives them, by its name on the network
     */
    public record Row(int found, int takes, int there, int full, int unrouted, String drivenBy) {

        static final StreamCodec<RegistryFriendlyByteBuf, Row> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Row::found,
                ByteBufCodecs.VAR_INT, Row::takes,
                ByteBufCodecs.VAR_INT, Row::there,
                ByteBufCodecs.VAR_INT, Row::full,
                ByteBufCodecs.VAR_INT, Row::unrouted,
                ByteBufCodecs.STRING_UTF8, Row::drivenBy,
                Row::new);
    }
}
