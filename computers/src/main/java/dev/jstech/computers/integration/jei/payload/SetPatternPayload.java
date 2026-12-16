/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Client to server: a crafting recipe the player transferred from the recipe viewer, as the nine cells of the
 * Pattern Studio's bench on the computer at {@code host} (seen from the monitor at {@code monitorPos}), and the
 * recipe's id so the server can mark the cells whose ingredient is a tag.
 */
public record SetPatternPayload(IHostAddress host, IHostAddress monitorPos, List<ItemStack> grid, String recipeId)
        implements CustomPacketPayload {

    public static final Type<SetPatternPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "set_pattern"));

    public static final int MAX_ID = 128;

    public static final StreamCodec<RegistryFriendlyByteBuf, SetPatternPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, SetPatternPayload::host,
                    IHostAddress.STREAM_CODEC, SetPatternPayload::monitorPos,
                    ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(CraftingPattern.GRID_SIZE)),
                    SetPatternPayload::grid,
                    ByteBufCodecs.stringUtf8(MAX_ID), SetPatternPayload::recipeId,
                    SetPatternPayload::new);

    /* Copied on the way in, so what arrives from a client cannot change under whoever is acting on it. */
    public SetPatternPayload {
        grid = List.copyOf(grid);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
