/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the blocks and things a drawing lacks: what the network has of them and what making the rest
 * takes; or the order to make them.
 *
 * @param host    the computer the program is open on
 * @param needs   what is needed
 * @param smelt   whether what is short is to be smelted first, where the network can
 * @param really  whether to make them, rather than only tell
 * @param deliver whether to bring each to this computer once it is made
 */
public record ParadoxBuildPayload(IHostAddress host, List<Need> needs, boolean smelt, boolean really,
                                  boolean deliver) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxBuildPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_build"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxBuildPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ParadoxBuildPayload::host,
                    Need.STREAM_CODEC.apply(ByteBufCodecs.list()), ParadoxBuildPayload::needs,
                    ByteBufCodecs.BOOL, ParadoxBuildPayload::smelt,
                    ByteBufCodecs.BOOL, ParadoxBuildPayload::really,
                    ByteBufCodecs.BOOL, ParadoxBuildPayload::deliver,
                    ParadoxBuildPayload::new);

    public ParadoxBuildPayload {
        needs = List.copyOf(needs);
    }

    @Override
    public CustomPacketPayload.Type<ParadoxBuildPayload> type() {
        return TYPE;
    }

    /** So many of the item of that id. */
    public record Need(String item, int count) {

        static final StreamCodec<RegistryFriendlyByteBuf, Need> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Need::item,
                ByteBufCodecs.VAR_INT, Need::count,
                Need::new);
    }
}
