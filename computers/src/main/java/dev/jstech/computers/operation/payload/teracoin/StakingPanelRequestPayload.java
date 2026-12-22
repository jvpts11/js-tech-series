/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.teracoin;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What a Staking Panel asks of the network's staking pools: a look at one, or a change its owner makes from the pool's
 * own server. Every answer is the panel's whole state ({@link StakingPanelStatePayload}).
 *
 * @param hostPos the computer the panel runs on
 * @param action  what is asked, one of the constants
 * @param pool    which of the network's pools, from 0
 * @param text    the address the fee goes to, or the pool's new name
 * @param value   the fee, in thousandths
 */
public record StakingPanelRequestPayload(IHostAddress hostPos, int action, int pool, String text, long value)
        implements CustomPacketPayload {

    public static final int LOOK = 0;
    public static final int SET_FEE = 1;
    public static final int SET_FEE_ADDRESS = 2;
    public static final int RENAME = 3;
    /** The letters of a text at most. */
    public static final int MOST_TEXT = 64;

    public static final CustomPacketPayload.Type<StakingPanelRequestPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "staking_panel_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StakingPanelRequestPayload> STREAM_CODEC =
            StreamCodec.of(StakingPanelRequestPayload::write, StakingPanelRequestPayload::read);

    public StakingPanelRequestPayload {
        text = text.length() > MOST_TEXT ? text.substring(0, MOST_TEXT) : text;
    }

    @Override
    public CustomPacketPayload.Type<StakingPanelRequestPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final StakingPanelRequestPayload payload) {
        IHostAddress.write(buf, payload.hostPos);
        buf.writeVarInt(payload.action);
        buf.writeVarInt(payload.pool);
        buf.writeUtf(payload.text, MOST_TEXT);
        buf.writeVarLong(payload.value);
    }

    private static StakingPanelRequestPayload read(final RegistryFriendlyByteBuf buf) {
        return new StakingPanelRequestPayload(IHostAddress.read(buf), buf.readVarInt(), buf.readVarInt(),
                buf.readUtf(MOST_TEXT), buf.readVarLong());
    }
}
