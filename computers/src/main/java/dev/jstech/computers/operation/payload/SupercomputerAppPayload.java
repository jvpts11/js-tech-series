/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What a window of the supercomputer's programs asks of the computer it runs on: the Weather program its forecast or
 * a run, the Seismic Viewer a station's surveys, a survey, a slice of the ground or its map, the Cluster Manager its
 * jobs, groups, images, machines and alerts. The answer comes back to the window that asked, by its number.
 *
 * @param hostPos the computer
 * @param window  the window asking
 * @param app     which program asks: {@link #WEATHER}, {@link #SEISMIC} or {@link #CLUSTER}
 * @param action  what it asks, the program's own number for it
 * @param arg     the action's words
 */
public record SupercomputerAppPayload(IHostAddress hostPos, int window, int app, int action, String arg)
        implements CustomPacketPayload {

    public static final int WEATHER = 0;
    public static final int SEISMIC = 1;
    public static final int CLUSTER = 2;
    public static final int MAX_ARG = 8192;

    public static final CustomPacketPayload.Type<SupercomputerAppPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "supercomputer_app"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SupercomputerAppPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, SupercomputerAppPayload::hostPos,
                    ByteBufCodecs.VAR_INT, SupercomputerAppPayload::window,
                    ByteBufCodecs.VAR_INT, SupercomputerAppPayload::app,
                    ByteBufCodecs.VAR_INT, SupercomputerAppPayload::action,
                    ByteBufCodecs.stringUtf8(MAX_ARG), SupercomputerAppPayload::arg,
                    SupercomputerAppPayload::new);

    public SupercomputerAppPayload {
        arg = TextBounds.clip(arg, MAX_ARG);
    }

    @Override
    public CustomPacketPayload.Type<SupercomputerAppPayload> type() {
        return TYPE;
    }
}
