/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.autodeck.AdkPacked;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * One part of a packed AutodeckCAD drawing on its way to the computer ({@link AdkPacked}): which transfer it belongs
 * to, its place among how many, and its bytes. The action that uses the drawing follows the last part.
 */
public record AutodeckPartPayload(IHostAddress hostPos, int window, int transfer, int index, int count,
                                  byte[] bytes) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AutodeckPartPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "autodeck_part"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AutodeckPartPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, AutodeckPartPayload::hostPos,
                    ByteBufCodecs.VAR_INT, AutodeckPartPayload::window,
                    ByteBufCodecs.VAR_INT, AutodeckPartPayload::transfer,
                    ByteBufCodecs.VAR_INT, AutodeckPartPayload::index,
                    ByteBufCodecs.VAR_INT, AutodeckPartPayload::count,
                    ByteBufCodecs.byteArray(AdkPacked.PART), AutodeckPartPayload::bytes,
                    AutodeckPartPayload::new);

    public AutodeckPartPayload {
        // A copy of the bytes, so the part is not changed after it is made by whoever handed them over.
        bytes = bytes.clone();
    }

    @Override
    public CustomPacketPayload.Type<AutodeckPartPayload> type() {
        return TYPE;
    }
}
