/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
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
 * Server to client: the apps made by players in a portable's store (computers/docs/design/wireless.md), as its
 * network's Mirrors keep them for its family.
 *
 * @param device the device's id
 * @param apps   the apps
 * @param note   what the last thing done in the store came to; empty for nothing
 */
public record PortableShelfPayload(UUID device, List<AppCard> apps, Text note) implements CustomPacketPayload {

    private static final int MOST_APPS = 64;

    public static final CustomPacketPayload.Type<PortableShelfPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_shelf"));

    private static final StreamCodec<ByteBuf, List<AppCard>> APPS = AppCard.STREAM_CODEC.apply(
            ByteBufCodecs.list(MOST_APPS));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableShelfPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableShelfPayload::device,
                    APPS, PortableShelfPayload::apps,
                    TextCodecs.STREAM_CODEC, PortableShelfPayload::note,
                    PortableShelfPayload::new);

    public PortableShelfPayload {
        apps = List.copyOf(apps.subList(0, Math.min(MOST_APPS, apps.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableShelfPayload> type() {
        return TYPE;
    }
}
