/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.gui.layout.KvmChannelLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client: the channel bar of a KVM Switch: every machine the rack's switch can put on
 * this monitor, so the player picks which one the screen shows before the session starts.
 */
public record OpenKvmPayload(IHostAddress rackPos, IHostAddress monitorPos, int activeChannel,
                             List<Channel> channels) implements CustomPacketPayload {

    /**
     * One addressable machine: its rack row, its name, and whether it is running. The name is the one the player gave
     * the machine, or the bay's in the language of whoever reads it, which is why it travels as text and not words.
     */
    public record Channel(int slot, Text name, boolean running) {
    }

    /** As many channels as the bar carries; the KVM Switch screen's own layout is the one source for this cap. */
    public static final int MAX_CHANNELS = KvmChannelLayout.MOST_CHANNELS;

    public static final CustomPacketPayload.Type<OpenKvmPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "open_kvm"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Channel> CHANNEL_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, Channel::slot,
                    TextCodecs.STREAM_CODEC, Channel::name,
                    ByteBufCodecs.BOOL, Channel::running,
                    Channel::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenKvmPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, OpenKvmPayload::rackPos,
                    IHostAddress.STREAM_CODEC, OpenKvmPayload::monitorPos,
                    ByteBufCodecs.VAR_INT, OpenKvmPayload::activeChannel,
                    CHANNEL_CODEC.apply(ByteBufCodecs.list(MAX_CHANNELS)), OpenKvmPayload::channels,
                    OpenKvmPayload::new);

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public OpenKvmPayload {
        channels = List.copyOf(channels);
    }

    @Override
    public CustomPacketPayload.Type<OpenKvmPayload> type() {
        return TYPE;
    }
}
