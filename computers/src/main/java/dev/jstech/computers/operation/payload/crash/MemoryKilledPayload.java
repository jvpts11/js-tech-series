/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.crash;

import dev.jstech.core.text.TextBounds;
import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the machine ended windows of its desktop, the latest of each key named once for each window of it
 * that went. Its kernel ends them when it runs out of memory, heaviest first, and the desktop says so; a kill of a
 * window's program at a prompt ends one too, which closes with nothing said, as its own close box would close it.
 *
 * @param host        the machine
 * @param windows     the keys of the windows ended
 * @param outOfMemory whether the kernel ended them for their memory, which the desktop's notice tells
 */
public record MemoryKilledPayload(IHostAddress host, List<String> windows, boolean outOfMemory)
        implements CustomPacketPayload {

    /** The longest a window's key may be. */
    public static final int MAX_KEY = 128;
    /** The most windows one answer names; a machine has never had more open than its desktop keeps. */
    public static final int MAX_WINDOWS = 64;

    public static final CustomPacketPayload.Type<MemoryKilledPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "memory_killed"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MemoryKilledPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.write(buf, p.host());
                final List<String> sent = p.windows().subList(0, Math.min(MAX_WINDOWS, p.windows().size()));
                buf.writeVarInt(sent.size());
                for (final String key : sent) {
                    buf.writeUtf(TextBounds.clip(key, MAX_KEY), MAX_KEY);
                }
                buf.writeBoolean(p.outOfMemory());
            },
            buf -> {
                final IHostAddress host = IHostAddress.read(buf);
                final int count = Math.min(MAX_WINDOWS, Math.max(0, buf.readVarInt()));
                final List<String> windows = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    windows.add(buf.readUtf(MAX_KEY));
                }
                return new MemoryKilledPayload(host, windows, buf.readBoolean());
            });

    public MemoryKilledPayload {
        windows = List.copyOf(windows);
    }

    /** Windows the kernel ended for their memory. */
    public MemoryKilledPayload(final IHostAddress host, final List<String> windows) {
        this(host, windows, true);
    }

    @Override
    public CustomPacketPayload.Type<MemoryKilledPayload> type() {
        return TYPE;
    }
}
