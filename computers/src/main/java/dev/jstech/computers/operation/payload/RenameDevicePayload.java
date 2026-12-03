/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.menu.NamedDeviceMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The name typed into the screen of a named device ({@link NamedDeviceMenu}), sent as it is typed.
 *
 * @param pos  the device being named
 * @param name the name asked for, empty to give it back the word for its kind
 */
public record RenameDevicePayload(BlockPos pos, String name) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RenameDevicePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "rename_device"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RenameDevicePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, RenameDevicePayload::pos,
                    ByteBufCodecs.stringUtf8(NamedDeviceMenu.MAX_NAME), RenameDevicePayload::name,
                    RenameDevicePayload::new);

    @Override
    public CustomPacketPayload.Type<RenameDevicePayload> type() {
        return TYPE;
    }
}
