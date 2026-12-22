/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.portable.PortableShown;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what a player did in an app made by a player on a portable they hold: which part of its screen,
 * and what, as in any program's window; Back closes the page it is on.
 *
 * @param device the device's id
 * @param app    the app, by its package's name
 * @param event  what was done, its window's number left out, since an app has one
 */
public record PortableTouchPayload(UUID device, String app, UiEventPayload event) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PortableTouchPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_touch"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableTouchPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableTouchPayload::device,
                    ByteBufCodecs.stringUtf8(PortableShown.MOST_OWN), PortableTouchPayload::app,
                    UiEventPayload.STREAM_CODEC, PortableTouchPayload::event,
                    PortableTouchPayload::new);

    @Override
    public CustomPacketPayload.Type<PortableTouchPayload> type() {
        return TYPE;
    }
}
