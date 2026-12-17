/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * HyperDeck's talk with the network: asked by a stack for the network's stock, or for a craft
 * ({@code craft:<count>:<item>}), answered with the stock and what the last craft came to.
 *
 * @param hostPos the computer
 * @param ask     whether this is the stack asking
 * @param action  what the stack asks done, empty for the stock alone
 * @param items   the network's items, each its name, its count and its id
 * @param said    what the craft came to, empty for none
 */
public record HyperDeckPayload(IHostAddress hostPos, boolean ask, String action, List<Item> items, String said)
        implements CustomPacketPayload {

    private static final int MAX = 64;
    private static final int TEXT_MAX = 128;

    public static final CustomPacketPayload.Type<HyperDeckPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "hyperdeck"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HyperDeckPayload> STREAM_CODEC =
            StreamCodec.of(HyperDeckPayload::write, HyperDeckPayload::read);

    public HyperDeckPayload {
        items = List.copyOf(items.subList(0, Math.min(MAX, items.size())));
    }

    /** A stack asking, with {@code action} or none. */
    public static HyperDeckPayload asking(final IHostAddress hostPos, final String action) {
        return new HyperDeckPayload(hostPos, true, action, List.of(), "");
    }

    @Override
    public CustomPacketPayload.Type<HyperDeckPayload> type() {
        return TYPE;
    }

    /** One item of the network: its name, how many the network holds, and its id. */
    public record Item(String name, long count, String id) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final HyperDeckPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        // Cut to what the other side reads: a longer one would fail the write and drop whoever it was sent to.
        buf.writeUtf(TextBounds.clip(p.action(), TEXT_MAX), TEXT_MAX);
        buf.writeVarInt(p.items().size());
        for (final Item item : p.items()) {
            buf.writeUtf(TextBounds.clip(item.name(), TEXT_MAX), TEXT_MAX);
            buf.writeVarLong(item.count());
            buf.writeUtf(TextBounds.clip(item.id(), TEXT_MAX), TEXT_MAX);
        }
        buf.writeUtf(TextBounds.clip(p.said(), TEXT_MAX), TEXT_MAX);
    }

    private static HyperDeckPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String action = buf.readUtf(TEXT_MAX);
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Item> items = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            items.add(new Item(buf.readUtf(TEXT_MAX), buf.readVarLong(), buf.readUtf(TEXT_MAX)));
        }
        return new HyperDeckPayload(hostPos, ask, action, items, buf.readUtf(TEXT_MAX));
    }
}
