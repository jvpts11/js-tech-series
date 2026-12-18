/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the name the Rename network dialog asked for was refused, as another network on the server holds
 * it (names, and so domains, are unique on the server): the dialog opens again with the name and why.
 *
 * @param hostPos the Mainframe whose Network Manager asked
 * @param name    the name asked for
 * @param reason  why it was refused
 */
public record RenameRefusedPayload(IHostAddress hostPos, String name, Text reason) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RenameRefusedPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "rename_network_refused"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RenameRefusedPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, RenameRefusedPayload::hostPos,
                    ByteBufCodecs.stringUtf8(NetworkNames.MOST), RenameRefusedPayload::name,
                    TextCodecs.STREAM_CODEC, RenameRefusedPayload::reason,
                    RenameRefusedPayload::new);

    public RenameRefusedPayload {
        name = TextBounds.clip(name, NetworkNames.MOST);
    }

    @Override
    public CustomPacketPayload.Type<RenameRefusedPayload> type() {
        return TYPE;
    }
}
