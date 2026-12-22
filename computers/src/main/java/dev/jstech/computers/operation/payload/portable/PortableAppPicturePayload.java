/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.PortableShown;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a picture an app made by a player brought in its package (computers/docs/design/wireless.md), asked
 * for the first time its screen shows it.
 *
 * @param device  the device's id
 * @param app     the app, by its package's name
 * @param file    the picture's file
 * @param picture the picture as its file writes it; empty when the app brought none of that name
 */
public record PortableAppPicturePayload(UUID device, String app, String file, String picture)
        implements CustomPacketPayload {

    /** The longest a picture's file runs. */
    public static final int MOST_PICTURE = 65_536;
    private static final int MOST_FILE = 128;

    public static final CustomPacketPayload.Type<PortableAppPicturePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    "portable_app_picture"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableAppPicturePayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableAppPicturePayload::device,
                    ByteBufCodecs.stringUtf8(PortableShown.MOST_OWN), PortableAppPicturePayload::app,
                    ByteBufCodecs.stringUtf8(MOST_FILE), PortableAppPicturePayload::file,
                    ByteBufCodecs.stringUtf8(MOST_PICTURE), PortableAppPicturePayload::picture,
                    PortableAppPicturePayload::new);

    public PortableAppPicturePayload {
        file = file.length() > MOST_FILE ? file.substring(0, MOST_FILE) : file;
        picture = picture.length() > MOST_PICTURE ? "" : picture;
    }

    @Override
    public CustomPacketPayload.Type<PortableAppPicturePayload> type() {
        return TYPE;
    }
}
