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
 * Client to server: Visual Paradox asks what the network has of a drawing's things, and how the machines did.
 *
 * @param host    the computer the program is open on
 * @param plan    the plan's name, for the machines that joined it
 * @param things  the ids of the things asked for
 * @param recipes the recipes asked for, by the names the times go by
 */
public record RequestParadoxFactsPayload(IHostAddress host, String plan, List<String> things, List<String> recipes)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestParadoxFactsPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "request_paradox_facts"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestParadoxFactsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RequestParadoxFactsPayload::host,
                    ByteBufCodecs.STRING_UTF8, RequestParadoxFactsPayload::plan,
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), RequestParadoxFactsPayload::things,
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), RequestParadoxFactsPayload::recipes,
                    RequestParadoxFactsPayload::new);

    public RequestParadoxFactsPayload {
        things = List.copyOf(things);
        recipes = List.copyOf(recipes);
    }

    @Override
    public CustomPacketPayload.Type<RequestParadoxFactsPayload> type() {
        return TYPE;
    }
}
