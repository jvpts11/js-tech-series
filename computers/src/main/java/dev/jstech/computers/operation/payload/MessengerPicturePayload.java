/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a picture of the Messenger, asked for once and kept by whoever draws it.
 *
 * @param known   what it was asked for by
 * @param content the picture file's own text, empty when it is not there any more
 */
public record MessengerPicturePayload(String known, String content) implements CustomPacketPayload {

    /** The longest picture's text that travels: the largest canvas there is, no two dots of it alike. */
    public static final int MOST = 262_144;

    public static final CustomPacketPayload.Type<MessengerPicturePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_picture"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessengerPicturePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, MessengerPicturePayload::known,
                    ByteBufCodecs.stringUtf8(MOST), MessengerPicturePayload::content,
                    MessengerPicturePayload::new);

    @Override
    public CustomPacketPayload.Type<MessengerPicturePayload> type() {
        return TYPE;
    }
}
