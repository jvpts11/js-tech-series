/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Framer's configuration and the machine: the window asks with the programs it set (or none, to read them), and the
 * machine answers with what it keeps.
 *
 * @param hostPos the machine
 * @param ask     whether this is the window asking
 * @param save    whether the window sends its programs to keep, rather than only reading them
 * @param lines   the programs and the Frames each sees, as the machine keeps them
 */
public record FramerPayload(IHostAddress hostPos, boolean ask, boolean save, List<String> lines)
        implements CustomPacketPayload {

    private static final int MAX = 48;
    private static final int TEXT = 96;

    public static final CustomPacketPayload.Type<FramerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "framer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FramerPayload> STREAM_CODEC =
            StreamCodec.of(FramerPayload::write, FramerPayload::read);

    public FramerPayload {
        lines = List.copyOf(lines.subList(0, Math.min(MAX, lines.size())));
    }

    @Override
    public CustomPacketPayload.Type<FramerPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final FramerPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeBoolean(p.save());
        buf.writeVarInt(p.lines().size());
        for (final String line : p.lines()) {
            buf.writeUtf(line.length() > TEXT ? line.substring(0, TEXT) : line, TEXT);
        }
    }

    private static FramerPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final boolean save = buf.readBoolean();
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<String> lines = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            lines.add(buf.readUtf(TEXT));
        }
        return new FramerPayload(hostPos, ask, save, lines);
    }
}
