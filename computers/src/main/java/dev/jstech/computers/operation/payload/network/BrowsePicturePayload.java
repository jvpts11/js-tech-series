/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: one of the pictures of the page a window has, fetched for it once the page was there
 * (computers/docs/design/internet.md).
 *
 * @param window  the window, by the number the page was asked for under
 * @param src     the picture's address as the page writes it
 * @param picture the picture's file, empty for one that did not come or is no picture
 */
public record BrowsePicturePayload(int window, String src, String picture) implements CustomPacketPayload {

    /** The longest address of one, as a page writes it. */
    public static final int MOST_SRC = 512;
    /** The most of one: the largest picture a computer keeps, with nothing in it alike. */
    public static final int MOST_PICTURE = 32_000;

    public static final CustomPacketPayload.Type<BrowsePicturePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "browse_picture"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BrowsePicturePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, BrowsePicturePayload::window,
                    ByteBufCodecs.stringUtf8(MOST_SRC), BrowsePicturePayload::src,
                    ByteBufCodecs.stringUtf8(MOST_PICTURE), BrowsePicturePayload::picture,
                    BrowsePicturePayload::new);

    public BrowsePicturePayload {
        src = TextBounds.clip(src, MOST_SRC);
        // Half a picture is none.
        picture = picture.length() > MOST_PICTURE ? "" : picture;
    }

    @Override
    public CustomPacketPayload.Type<BrowsePicturePayload> type() {
        return TYPE;
    }
}
