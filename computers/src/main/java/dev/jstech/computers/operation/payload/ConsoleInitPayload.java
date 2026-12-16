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
 * Server to client when the Command Prompt opens: this computer's persisted command history (so the prompt remembers across closes and reloads) and the names + usages of every registered command (so the client can offer Tab completion and usage hints without knowing the server's command set).
 * Also how many drives the shell sees, of every family, for the line that says which machine this is.
 */
public record ConsoleInitPayload(IHostAddress hostPos, List<String> history,
                                 List<WireCommand> commands,
                                 List<String> devices, int drives) implements CustomPacketPayload {

    public static final int MAX_HISTORY = 128;
    /* Far over what one shell has: its commands grow with the programs a mod adds, and those past it go unhinted. */
    public static final int MAX_COMMANDS = 256;
    /** One device name per drive the shell can see ({@code sda}, ...), for completing {@code /dev/} arguments. */
    public static final int MAX_DEVICES = 27;

    public static final CustomPacketPayload.Type<ConsoleInitPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "console_init"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConsoleInitPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ConsoleInitPayload::hostPos,
                    ByteBufCodecs.stringUtf8(256).apply(ByteBufCodecs.list(MAX_HISTORY)),
                    ConsoleInitPayload::history,
                    WireCommand.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_COMMANDS)),
                    ConsoleInitPayload::commands,
                    ByteBufCodecs.stringUtf8(16).apply(ByteBufCodecs.list(MAX_DEVICES)),
                    ConsoleInitPayload::devices,
                    ByteBufCodecs.VAR_INT, ConsoleInitPayload::drives,
                    ConsoleInitPayload::new);

    /* Copied on the way in, so what the terminal is handed cannot change under it after it arrives. */
    public ConsoleInitPayload {
        commands = List.copyOf(commands);
        devices = List.copyOf(devices);
        history = List.copyOf(history);
    }

    @Override
    public CustomPacketPayload.Type<ConsoleInitPayload> type() {
        return TYPE;
    }

    /**
     * One command's name and usage, for completion and hints. The usage travels as text still to be put in a
     * language, so the hint under the prompt is in the reader's.
     */
    public record WireCommand(String name, Text usage) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WireCommand> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(48), WireCommand::name,
                        TextCodecs.STREAM_CODEC, WireCommand::usage,
                        WireCommand::new);
    }
}
