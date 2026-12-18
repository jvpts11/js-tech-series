/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a page a portable's browser asks for, through the network the device joined; the page comes back
 * as a {@link BrowsePayload} to the browser that asked, by its number.
 *
 * @param device the device's id
 * @param fetch  what is asked for, its machine none
 */
public record PortableBrowsePayload(UUID device, BrowsePayload.Fetch fetch) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PortableBrowsePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_browse"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableBrowsePayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableBrowsePayload::device,
                    BrowsePayload.Fetch.STREAM_CODEC, PortableBrowsePayload::fetch,
                    PortableBrowsePayload::new);

    @Override
    public CustomPacketPayload.Type<PortableBrowsePayload> type() {
        return TYPE;
    }
}
