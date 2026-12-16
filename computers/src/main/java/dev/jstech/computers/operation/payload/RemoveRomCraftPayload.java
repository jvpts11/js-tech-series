/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Client to server: remove the selected Recipe ROM patterns from a Crafting Computer. Each removal
 * drops the pattern from the ROM and deletes its mirrored {@code .craft} file under {@code crafts/}
 * on the computer's system disk.
 *
 * <p>Indices are zero-based positions in the ROM list; out-of-range entries are skipped. They are
 * applied highest-first by the handler so earlier removals do not shift the later indices.
 *
 * @param hostPos    the position of the Crafting Computer
 * @param romIndices zero-based indices of the ROM patterns to remove
 */
public record RemoveRomCraftPayload(
        IHostAddress hostPos,
        List<Integer> romIndices) implements CustomPacketPayload {

    /** The most patterns one payload removes: more go in payloads one after another. */
    public static final int MAX_INDICES = 50;

    public static final CustomPacketPayload.Type<RemoveRomCraftPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath("jsc", "remove_rom_craft"));

    private record Wire(IHostAddress pos, List<Integer> indices) {
        static final StreamCodec<RegistryFriendlyByteBuf, Wire> STREAM_CODEC =
                StreamCodec.composite(
                        IHostAddress.STREAM_CODEC, Wire::pos,
                        ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(MAX_INDICES)), Wire::indices,
                        Wire::new);

        /* Copied on the way in, so what arrives cannot change under whoever is acting on it. */
        Wire {
            indices = List.copyOf(indices);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, RemoveRomCraftPayload> STREAM_CODEC =
            Wire.STREAM_CODEC.map(
                    w -> new RemoveRomCraftPayload(w.pos(), w.indices()),
                    p -> new Wire(p.hostPos(), p.romIndices()));

    /* Copied on the way in, so what arrives from a client cannot change under whoever is acting on it. */
    public RemoveRomCraftPayload {
        romIndices = List.copyOf(romIndices);
    }

    @Override
    public CustomPacketPayload.Type<RemoveRomCraftPayload> type() {
        return TYPE;
    }
}
