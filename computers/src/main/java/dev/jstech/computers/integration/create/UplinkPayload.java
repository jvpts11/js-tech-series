/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.storage.StorageKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * What a Logistics Uplink's screen sends that a button cannot carry: the name typed on it, or an order from Create's
 * stock.
 *
 * @param pos    the uplink
 * @param action {@link #RENAME} or {@link #ORDER}
 * @param name   the name asked for, for a rename
 * @param item   what to order, for an order
 * @param amount how many to order
 */
public record UplinkPayload(BlockPos pos, int action, String name, ItemStack item, long amount)
        implements CustomPacketPayload {

    /** Names the uplink. */
    public static final int RENAME = 0;
    /** Orders from Create. */
    public static final int ORDER = 1;
    /** The most of one kind an order from its screen asks for. */
    public static final long MOST_ORDERED = 64L * 64;

    public static final CustomPacketPayload.Type<UplinkPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "logistics_uplink"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UplinkPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, UplinkPayload::pos,
            ByteBufCodecs.VAR_INT, UplinkPayload::action,
            ByteBufCodecs.stringUtf8(LogisticsUplinkBlockEntity.MAX_NAME), UplinkPayload::name,
            ItemStack.OPTIONAL_STREAM_CODEC, UplinkPayload::item,
            ByteBufCodecs.VAR_LONG, UplinkPayload::amount,
            UplinkPayload::new);

    @Override
    public CustomPacketPayload.Type<UplinkPayload> type() {
        return TYPE;
    }

    /** Does what the screen asked, on the server, on the uplink its menu shows. */
    public static void handle(final UplinkPayload payload, final LogisticsUplinkMenu menu) {
        final LogisticsUplinkBlockEntity uplink = menu.uplink();
        if (payload.action() == RENAME) {
            uplink.rename(payload.name());
        } else if (payload.action() == ORDER && !payload.item().isEmpty()) {
            uplink.order(StorageKey.of(payload.item()), Math.max(1L, Math.min(MOST_ORDERED, payload.amount())));
        }
    }
}
