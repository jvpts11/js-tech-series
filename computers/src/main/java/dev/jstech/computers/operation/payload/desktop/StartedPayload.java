/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PayloadCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the player at a computer's desktop started a program or opened a file, which the computer's Start
 * menu remembers of them.
 *
 * @param hostPos the computer
 * @param file    whether it is a file that was opened, not a program that was started
 * @param what    the file's path, or the key of the program's launcher
 */
public record StartedPayload(IHostAddress hostPos, boolean file, String what) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StartedPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "started"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartedPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, StartedPayload::hostPos,
                    ByteBufCodecs.BOOL, StartedPayload::file,
                    ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PATH), StartedPayload::what,
                    StartedPayload::new);

    @Override
    public CustomPacketPayload.Type<StartedPayload> type() {
        return TYPE;
    }
}
