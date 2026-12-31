/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Server to client: what a portable's store has (computers/docs/design/wireless.md): the apps made by players, as its
 * network's Mirrors keep them for its family, and of the systems' own, which the player's game knows by itself, the
 * version on the device and how many portables have it.
 *
 * @param device the device's id
 * @param apps   the apps made by players
 * @param own    the systems' own apps
 * @param note   what the last thing done in the store came to; empty for nothing
 */
public record PortableShelfPayload(UUID device, List<AppCard> apps, List<Own> own, Text note)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PortableShelfPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_shelf"));

    // Every app the Mirrors have travels, however many players put there.
    private static final StreamCodec<ByteBuf, List<AppCard>> APPS = AppCard.STREAM_CODEC.apply(ByteBufCodecs.list());

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableShelfPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableShelfPayload::device,
                    APPS, PortableShelfPayload::apps,
                    Own.STREAM_CODEC.apply(ByteBufCodecs.list()), PortableShelfPayload::own,
                    TextCodecs.STREAM_CODEC, PortableShelfPayload::note,
                    PortableShelfPayload::new);

    public PortableShelfPayload {
        apps = List.copyOf(apps);
        own = List.copyOf(own);
    }

    /** What is said of {@code app}, or null when nothing is. */
    @Nullable
    public Own of(final MobileApp app) {
        for (final Own one : own) {
            if (one.app().equals(app.serializedName())) {
                return one;
            }
        }
        return null;
    }

    @Override
    public CustomPacketPayload.Type<PortableShelfPayload> type() {
        return TYPE;
    }

    /**
     * One of the systems' own apps.
     *
     * @param app     its serialized name
     * @param version the version on the device, or empty for one it never said or that is not on it
     * @param phones  how many portables have it
     * @param suits   whether the network has what it is for, so the store puts it first
     */
    public record Own(String app, String version, int phones, boolean suits) {

        private static final int MOST_NAME = 32;
        private static final int MOST_VERSION = 16;

        public static final StreamCodec<ByteBuf, Own> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_NAME), Own::app,
                ByteBufCodecs.stringUtf8(MOST_VERSION), Own::version,
                ByteBufCodecs.VAR_INT, Own::phones,
                ByteBufCodecs.BOOL, Own::suits,
                Own::new);
    }
}
