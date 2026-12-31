/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.contraption;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Server to client: the blocks of one part of a contraption, for the view that turns it by hand. Only those that can
 * be seen from outside: one shut in on every side by whole blocks is left out.
 *
 * @param kinds  each block there is of, once
 * @param blocks four numbers a block: where it stands, and which of {@code kinds} it is
 * @param held   what some of those blocks hold to be seen, as the game tells whoever sees them
 */
public record ContraptionHullPayload(IHostAddress host, String key, int part, List<BlockState> kinds, int[] blocks,
                                     List<Held> held) implements CustomPacketPayload {

    /** The most blocks one is sent with: past them it is drawn with the ones there is room for. */
    public static final int MOST = 60_000;
    /** The most blocks told with what they hold, and the most bytes one of them says of itself. */
    public static final int MOST_HELD = 256;
    public static final int MOST_BYTES = 8_192;
    private static final int KEY = 128;
    private static final int EACH = 4;
    public static final CustomPacketPayload.Type<ContraptionHullPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "contraption_hull"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ContraptionHullPayload> STREAM_CODEC =
            StreamCodec.of(ContraptionHullPayload::write, ContraptionHullPayload::read);

    public ContraptionHullPayload {
        kinds = List.copyOf(kinds);
        blocks = blocks.clone();
        held = List.copyOf(held);
    }

    /** What the block numbered {@code block} among the blocks, from 0, holds to be seen. */
    public record Held(int block, CompoundTag data) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ContraptionHullPayload payload) {
        IHostAddress.write(buf, payload.host);
        buf.writeUtf(payload.key, KEY);
        buf.writeVarInt(payload.part);
        buf.writeVarInt(payload.kinds.size());
        payload.kinds.forEach(kind -> buf.writeVarInt(Block.getId(kind)));
        buf.writeVarInt(payload.blocks.length / EACH);
        for (int i = 0; i < payload.blocks.length; i++) {
            buf.writeVarInt(i % EACH == EACH - 1 ? payload.blocks[i] : payload.blocks[i] << 1
                    ^ payload.blocks[i] >> 31);
        }
        final List<Held> told = payload.held.subList(0, Math.min(MOST_HELD, payload.held.size()));
        buf.writeVarInt(told.size());
        for (final Held one : told) {
            buf.writeVarInt(one.block());
            buf.writeNbt(one.data());
        }
    }

    private static ContraptionHullPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final String key = buf.readUtf(KEY);
        final int part = buf.readVarInt();
        final int kinds = Math.max(0, Math.min(MOST, buf.readVarInt()));
        final List<BlockState> all = new ArrayList<>();
        for (int i = 0; i < kinds; i++) {
            all.add(Block.stateById(buf.readVarInt()));
        }
        final int count = Math.max(0, Math.min(MOST, buf.readVarInt()));
        final int[] blocks = new int[count * EACH];
        for (int i = 0; i < blocks.length; i++) {
            final int read = buf.readVarInt();
            blocks[i] = i % EACH == EACH - 1 ? Math.max(0, Math.min(kinds - 1, read)) : read >>> 1 ^ -(read & 1);
        }
        final int told = Math.max(0, Math.min(MOST_HELD, buf.readVarInt()));
        final List<Held> held = new ArrayList<>();
        for (int i = 0; i < told; i++) {
            final int block = buf.readVarInt();
            final CompoundTag data = buf.readNbt();
            if (data != null) {
                held.add(new Held(block, data));
            }
        }
        return new ContraptionHullPayload(host, key, part, all, blocks, held);
    }

    @Override
    public CustomPacketPayload.Type<ContraptionHullPayload> type() {
        return TYPE;
    }
}
