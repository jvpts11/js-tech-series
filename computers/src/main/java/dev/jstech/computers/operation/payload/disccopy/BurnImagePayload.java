/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.disccopy;

import dev.jstech.computers.operation.payload.PayloadCodecs;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: Easy Disc Creator burns a system image, a file of the machine's disk, onto the blank disc in the
 * drive at {@code target}, which then installs the system the image names.
 *
 * @param hostPos the machine
 * @param target  the drive the blank is in, by its position
 * @param image   the image file, a path on the machine's system disk
 */
public record BurnImagePayload(IHostAddress hostPos, long target, String image) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BurnImagePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "burn_image"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BurnImagePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, BurnImagePayload::hostPos,
                    ByteBufCodecs.VAR_LONG, BurnImagePayload::target,
                    PayloadCodecs.PATH, BurnImagePayload::image,
                    BurnImagePayload::new);

    @Override
    public CustomPacketPayload.Type<BurnImagePayload> type() {
        return TYPE;
    }
}
