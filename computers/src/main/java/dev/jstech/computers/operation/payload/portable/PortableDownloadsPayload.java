/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.store.AppDownloads;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the apps on their way to a portable (computers/docs/design/wireless.md), as far as each has come,
 * told as they come and once more when the last one is here.
 *
 * @param device the device's id
 * @param coming the apps, the one coming now first
 * @param going  whether they are coming, or wait for the network to be back in reach
 */
public record PortableDownloadsPayload(UUID device, List<AppDownloads.Coming> coming, boolean going)
        implements CustomPacketPayload {

    private static final int MOST_ID = 64;

    public static final CustomPacketPayload.Type<PortableDownloadsPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_downloads"));

    private static final StreamCodec<ByteBuf, AppDownloads.Coming> COMING = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(MOST_ID), AppDownloads.Coming::id,
            ByteBufCodecs.VAR_INT, AppDownloads.Coming::kilobytes,
            ByteBufCodecs.VAR_INT, AppDownloads.Coming::got,
            AppDownloads.Coming::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableDownloadsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableDownloadsPayload::device,
                    COMING.apply(ByteBufCodecs.list(AppDownloads.MOST)), PortableDownloadsPayload::coming,
                    ByteBufCodecs.BOOL, PortableDownloadsPayload::going,
                    PortableDownloadsPayload::new);

    public PortableDownloadsPayload {
        coming = List.copyOf(coming);
    }

    @Override
    public CustomPacketPayload.Type<PortableDownloadsPayload> type() {
        return TYPE;
    }
}
