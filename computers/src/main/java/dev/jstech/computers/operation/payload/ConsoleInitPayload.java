/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.core.text.Text;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Server to client when the Command Prompt opens: this computer's persisted command history (so the prompt remembers
 * across closes and reloads) and the names and usages of every command it has (so the client can hint how one is used
 * without knowing the server's command set). Also how many drives the shell sees, of every family, for the line that
 * says which machine this is, and, while something is running in front of the terminal, the last lines it printed: a
 * terminal opened half way through shows what it is in the middle of.
 */
public record ConsoleInitPayload(IHostAddress hostPos, List<String> history, List<WireCommand> commands, int drives,
                                 List<WireLine> glass) implements CustomPacketPayload {

    public static final int MAX_HISTORY = 128;

    public static final CustomPacketPayload.Type<ConsoleInitPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "console_init"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConsoleInitPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ConsoleInitPayload::hostPos,
                    ByteBufCodecs.stringUtf8(256).apply(ByteBufCodecs.list(MAX_HISTORY)),
                    ConsoleInitPayload::history,
                    // Every one there is: a shell's commands grow with the programs the mods bring.
                    WireCommand.STREAM_CODEC.apply(ByteBufCodecs.list()),
                    ConsoleInitPayload::commands,
                    ByteBufCodecs.VAR_INT, ConsoleInitPayload::drives,
                    WireLine.STREAM_CODEC.apply(ByteBufCodecs.list()), ConsoleInitPayload::glass,
                    ConsoleInitPayload::new);

    /* Copied on the way in, so what the terminal is handed cannot change under it after it arrives. */
    public ConsoleInitPayload {
        commands = List.copyOf(commands);
        history = List.copyOf(history);
        glass = List.copyOf(glass);
    }

    @Override
    public CustomPacketPayload.Type<ConsoleInitPayload> type() {
        return TYPE;
    }

    /**
     * One command's name and usage, for the hint beside the line. The usage travels as text still to be put in a
     * language, so the hint is in the reader's.
     */
    public record WireCommand(String name, Text usage) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WireCommand> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(48), WireCommand::name,
                        TextCodecs.STREAM_CODEC, WireCommand::usage,
                        WireCommand::new);
    }
}
