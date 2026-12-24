/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.core.text.TextBounds;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: one IQL statement of a studio's query tab, for the computer at {@code hostPos}, to be parsed and
 * run against the network. A script is sent a statement at a time, each no longer than {@link #MAX_LEN}. The server
 * answers with an {@link IqlResultPayload} carrying the same {@code window}, {@code tab} and {@code seq}, so the
 * answer reaches the tab that asked, in the window that asked, even with two studios open.
 *
 * @param window the studio window that asked, as it numbers itself
 * @param tab    the query tab that asked
 * @param seq    which statement of the run this is, from zero
 */
public record RunIqlPayload(IHostAddress hostPos, IHostAddress monitorPos, int window, int tab, int seq,
        String statement)
        implements CustomPacketPayload {

    /** Room for a procedure or a block of PL/IQL, which is one statement however long, inside what a packet carries. */
    public static final int MAX_LEN = 8_192;

    public static final CustomPacketPayload.Type<RunIqlPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "run_iql"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RunIqlPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RunIqlPayload::hostPos,
                    IHostAddress.STREAM_CODEC, RunIqlPayload::monitorPos,
                    ByteBufCodecs.VAR_INT, RunIqlPayload::window,
                    ByteBufCodecs.VAR_INT, RunIqlPayload::tab,
                    ByteBufCodecs.VAR_INT, RunIqlPayload::seq,
                    ByteBufCodecs.stringUtf8(MAX_LEN), RunIqlPayload::statement,
                    RunIqlPayload::new);

    public RunIqlPayload {
        statement = TextBounds.clip(statement, MAX_LEN);
    }

    @Override
    public CustomPacketPayload.Type<RunIqlPayload> type() {
        return TYPE;
    }
}
