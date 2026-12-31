/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.studio;

import dev.jstech.computers.JsComputers;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: how long the computer takes over the build a studio started on it.
 *
 * @param build the number the studio gave the build
 * @param ticks the ticks it takes
 */
public record StudioBuildTimePayload(int build, int ticks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StudioBuildTimePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "studio_build_time"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StudioBuildTimePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, StudioBuildTimePayload::build,
                    ByteBufCodecs.VAR_INT, StudioBuildTimePayload::ticks,
                    StudioBuildTimePayload::new);

    @Override
    public CustomPacketPayload.Type<StudioBuildTimePayload> type() {
        return TYPE;
    }
}
