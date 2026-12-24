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
 * machine answers with what it keeps and which Frames programs it has for Framer to run.
 *
 * @param hostPos the machine
 * @param ask     whether this is the window asking
 * @param save    whether the window sends its programs to keep, rather than only reading them
 * @param lines   the programs and the Frames each sees, as the machine keeps them
 * @param runs    the ids of the programs Framer runs on the machine; none when the window asks
 */
public record FramerPayload(IHostAddress hostPos, boolean ask, boolean save, List<String> lines, List<String> runs)
        implements CustomPacketPayload {

    private static final int MAX = 48;
    /* Every Frames program there is, with room for the add-ons'. */
    private static final int MAX_RUNS = 512;
    private static final int TEXT = 96;

    public static final CustomPacketPayload.Type<FramerPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "framer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FramerPayload> STREAM_CODEC =
            StreamCodec.of(FramerPayload::write, FramerPayload::read);

    public FramerPayload {
        lines = List.copyOf(lines.subList(0, Math.min(MAX, lines.size())));
        runs = List.copyOf(runs.subList(0, Math.min(MAX_RUNS, runs.size())));
    }

    @Override
    public CustomPacketPayload.Type<FramerPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final FramerPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeBoolean(p.save());
        writeAll(buf, p.lines());
        writeAll(buf, p.runs());
    }

    private static FramerPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final boolean save = buf.readBoolean();
        final List<String> lines = readAll(buf, MAX);
        return new FramerPayload(hostPos, ask, save, lines, readAll(buf, MAX_RUNS));
    }

    private static void writeAll(final RegistryFriendlyByteBuf buf, final List<String> texts) {
        buf.writeVarInt(texts.size());
        for (final String text : texts) {
            buf.writeUtf(text.length() > TEXT ? text.substring(0, TEXT) : text, TEXT);
        }
    }

    private static List<String> readAll(final RegistryFriendlyByteBuf buf, final int most) {
        final int count = Math.max(0, Math.min(buf.readVarInt(), most));
        final List<String> texts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            texts.add(buf.readUtf(TEXT));
        }
        return texts;
    }
}
