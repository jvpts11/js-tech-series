/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the desktop about to open is a computer's in the air (computers/docs/design/peripherals.md), drawn
 * by the wearer's augmented reality glasses rather than on a monitor.
 *
 * @param host the computer
 * @param name what it is called, over the desktop
 */
public record GlassesDesktopPayload(IHostAddress host, String name) implements CustomPacketPayload {

    private static final int MOST_NAME = 128;

    public static final CustomPacketPayload.Type<GlassesDesktopPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "glasses_desktop"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GlassesDesktopPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, GlassesDesktopPayload::host,
                    ByteBufCodecs.stringUtf8(MOST_NAME * 3), GlassesDesktopPayload::name,
                    GlassesDesktopPayload::new);

    public GlassesDesktopPayload {
        name = TextBounds.clip(name, MOST_NAME);
    }

    @Override
    public CustomPacketPayload.Type<GlassesDesktopPayload> type() {
        return TYPE;
    }
}
