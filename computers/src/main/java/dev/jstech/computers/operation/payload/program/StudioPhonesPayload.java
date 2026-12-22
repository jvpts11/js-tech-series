/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: which of its player's portables Virtual Studio can send an app to, and how the last one it sent
 * went (computers/docs/design/sigma.md).
 *
 * @param phones the portables on the computer's network
 * @param said   what came of a package sent, a line each; empty when only the portables were asked for
 * @param failed whether it did not get there
 */
public record StudioPhonesPayload(IHostAddress hostPos, List<Phone> phones, List<Text> said, boolean failed)
        implements CustomPacketPayload {

    /** The most portables one answer carries. */
    public static final int MOST_PHONES = 16;
    private static final int MOST_SAID = 4;
    private static final int MOST_NAME = 32;

    public static final CustomPacketPayload.Type<StudioPhonesPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "studio_phones"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Phone> PHONE = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, Phone::id,
            ByteBufCodecs.stringUtf8(MOST_NAME).map(PortableModel::byName, PortableModel::serializedName),
            Phone::model,
            Phone::new);

    public static final StreamCodec<RegistryFriendlyByteBuf, StudioPhonesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, StudioPhonesPayload::hostPos,
                    PHONE.apply(ByteBufCodecs.list(MOST_PHONES)), StudioPhonesPayload::phones,
                    TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_SAID)), StudioPhonesPayload::said,
                    ByteBufCodecs.BOOL, StudioPhonesPayload::failed,
                    StudioPhonesPayload::new);

    public StudioPhonesPayload {
        phones = List.copyOf(phones);
        said = List.copyOf(said);
    }

    @Override
    public CustomPacketPayload.Type<StudioPhonesPayload> type() {
        return TYPE;
    }

    /** One of the player's portables: which it is, and its model. */
    public record Phone(UUID id, PortableModel model) {
    }
}
