/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopShellRunPayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: Tab was pressed at a prompt, and the machine is asked how the word at the caret can be finished.
 * It is answered with a {@link LineChoicesPayload}.
 *
 * @param hostPos  the machine whose prompt it is
 * @param session  the terminal window's shell, 0 for the machine's own prompt
 * @param line     the line as it stands
 * @param caret    how many of its characters are before the caret
 * @param question the number the answer carries back
 * @param guest    the virtual machine whose console the window is, empty for one of the machine itself
 */
public record CompleteLinePayload(IHostAddress hostPos, int session, String line, int caret, int question,
                                  String guest) implements CustomPacketPayload {

    /** The longest line any prompt takes. */
    public static final int MAX_LEN = DesktopShellRunPayload.MAX_LEN;

    public static final Type<CompleteLinePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "complete_line"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CompleteLinePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, CompleteLinePayload::hostPos,
                    ByteBufCodecs.VAR_INT, CompleteLinePayload::session,
                    ByteBufCodecs.stringUtf8(MAX_LEN), CompleteLinePayload::line,
                    ByteBufCodecs.VAR_INT, CompleteLinePayload::caret,
                    ByteBufCodecs.VAR_INT, CompleteLinePayload::question,
                    ByteBufCodecs.stringUtf8(DesktopShellRunPayload.MOST_GUEST), CompleteLinePayload::guest,
                    CompleteLinePayload::new);

    /** One asked at a window of the machine itself. */
    public CompleteLinePayload(final IHostAddress hostPos, final int session, final String line, final int caret,
                               final int question) {
        this(hostPos, session, line, caret, question, "");
    }

    @Override
    public Type<CompleteLinePayload> type() {
        return TYPE;
    }
}
