/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.wan;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: BorderLink's Link or Unlink on an interdimensional port: the address it dials from now, empty to
 * dial nothing and only answer (computers/docs/design/internet.md).
 *
 * @param hostPos the WAN Gateway Computer
 * @param port    the port, 1 to 4
 * @param target  the address it dials, empty to unlink
 */
public record BorderLinkLinkPayload(IHostAddress hostPos, int port, String target) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<BorderLinkLinkPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "border_link_link"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BorderLinkLinkPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, BorderLinkLinkPayload::hostPos,
                    ByteBufCodecs.VAR_INT, BorderLinkLinkPayload::port,
                    ByteBufCodecs.stringUtf8(WanGatewayBlockEntity.MOST_ICI_TARGET), BorderLinkLinkPayload::target,
                    BorderLinkLinkPayload::new);

    public BorderLinkLinkPayload {
        target = TextBounds.clip(target == null ? "" : target, WanGatewayBlockEntity.MOST_ICI_TARGET);
    }

    @Override
    public CustomPacketPayload.Type<BorderLinkLinkPayload> type() {
        return TYPE;
    }
}
