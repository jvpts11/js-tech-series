/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import dev.jstech.core.JsCore;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The items unification replaced as the world's data loaded, for a player's game to leave out of the creative
 * inventory; none of them when the world hides none.
 */
record HiddenCopiesPayload(List<Item> items) implements CustomPacketPayload {

    static final Type<HiddenCopiesPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "hidden_copies"));
    static final StreamCodec<RegistryFriendlyByteBuf, HiddenCopiesPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.registry(Registries.ITEM).apply(ByteBufCodecs.list()), HiddenCopiesPayload::items,
            HiddenCopiesPayload::new);

    HiddenCopiesPayload {
        items = List.copyOf(items);
    }

    @Override
    public Type<HiddenCopiesPayload> type() {
        return TYPE;
    }
}
