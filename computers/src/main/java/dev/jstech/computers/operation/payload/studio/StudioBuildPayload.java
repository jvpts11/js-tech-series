/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.studio;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a studio on the computer at {@code hostPos} starts compiling a project, or lets go of the one it
 * was compiling. The computer runs the compiler as a process of its own for as long as the build takes there, and
 * answers with how long that is ({@link StudioBuildTimePayload}).
 *
 * @param build   the number the studio gave the build, which its answer carries back
 * @param chars   the characters of source it reads
 * @param release whether it is a Release build, which takes longer than a Debug one
 * @param going   whether the build starts; false for one its player stopped
 */
public record StudioBuildPayload(IHostAddress hostPos, int build, int chars, boolean release, boolean going)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StudioBuildPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "studio_build"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StudioBuildPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, StudioBuildPayload::hostPos,
            ByteBufCodecs.VAR_INT, StudioBuildPayload::build,
            ByteBufCodecs.VAR_INT, StudioBuildPayload::chars,
            ByteBufCodecs.BOOL, StudioBuildPayload::release,
            ByteBufCodecs.BOOL, StudioBuildPayload::going,
            StudioBuildPayload::new);

    @Override
    public CustomPacketPayload.Type<StudioBuildPayload> type() {
        return TYPE;
    }
}
