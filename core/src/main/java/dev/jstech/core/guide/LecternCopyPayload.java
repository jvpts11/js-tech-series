/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import dev.jstech.core.JsCore;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The player used a lectern holding a manual: their game opens that copy of it, read from that lectern.
 *
 * @param pos    the lectern
 * @param manual the id of the manual lying on it
 * @param copy   which copy of it lies there
 */
record LecternCopyPayload(BlockPos pos, String manual, UUID copy) implements CustomPacketPayload {

    static final Type<LecternCopyPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            JsCore.MODID, "lectern_copy"));
    static final StreamCodec<RegistryFriendlyByteBuf, LecternCopyPayload> STREAM_CODEC =
            StreamCodec.composite(BlockPos.STREAM_CODEC, LecternCopyPayload::pos,
                    ByteBufCodecs.stringUtf8(TornSheets.MOST_ID), LecternCopyPayload::manual,
                    UUIDUtil.STREAM_CODEC, LecternCopyPayload::copy, LecternCopyPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
