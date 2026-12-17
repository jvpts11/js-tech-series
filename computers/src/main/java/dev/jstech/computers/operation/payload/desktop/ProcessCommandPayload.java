/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A task manager's command on one process: end it, end it with its children, end a critical one after asking, or
 * give it a priority.
 *
 * @param hostPos the machine
 * @param pid     the process
 * @param action  one of the {@code ACTION_} values
 * @param page    the page the task manager shows, which the machine answers with
 * @param value   the priority's name for {@link #ACTION_PRIORITY}, empty otherwise
 */
public record ProcessCommandPayload(IHostAddress hostPos, int pid, int action, int page, String value)
        implements CustomPacketPayload {

    /** End task. */
    public static final int ACTION_END = 0;
    /** End process tree. */
    public static final int ACTION_END_TREE = 1;
    /** End a process the system cannot go without, after the player agreed to it. */
    public static final int ACTION_END_CONFIRMED = 2;
    /** Set priority. */
    public static final int ACTION_PRIORITY = 3;

    public static final CustomPacketPayload.Type<ProcessCommandPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "process_command"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProcessCommandPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ProcessCommandPayload::hostPos,
                    ByteBufCodecs.VAR_INT, ProcessCommandPayload::pid,
                    ByteBufCodecs.VAR_INT, ProcessCommandPayload::action,
                    ByteBufCodecs.VAR_INT, ProcessCommandPayload::page,
                    ByteBufCodecs.stringUtf8(24), ProcessCommandPayload::value,
                    ProcessCommandPayload::new);

    @Override
    public CustomPacketPayload.Type<ProcessCommandPayload> type() {
        return TYPE;
    }
}
