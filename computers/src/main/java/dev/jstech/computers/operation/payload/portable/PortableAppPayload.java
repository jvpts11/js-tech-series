/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what an app made by a player shows on a portable now (computers/docs/design/wireless.md): its
 * window as any program's goes over, which the device draws in its own system's look; what it asks its player for; and
 * how it stands.
 *
 * @param device  the device's id
 * @param app     the app, by its package's name
 * @param stands  how it stands
 * @param window  what it shows; none while it has shown nothing, or when only the rest changed
 * @param asking  what it waits for its player to say to
 * @param said    why it stopped; empty while it runs
 * @param work    how much of the device's processor it uses, in hundredths
 */
public record PortableAppPayload(UUID device, String app, Stands stands, Optional<UiWindowPayload> window,
                                 Optional<AppPermission> asking, Text said, int work) implements CustomPacketPayload {

    private static final int MOST_NAME = 16;

    public static final CustomPacketPayload.Type<PortableAppPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_app"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<UiWindowPayload>> WINDOW =
            ByteBufCodecs.optional(UiWindowPayload.STREAM_CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableAppPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                UUIDUtil.STREAM_CODEC.encode(buf, p.device());
                buf.writeUtf(p.app(), PortableShown.MOST_OWN);
                buf.writeUtf(p.stands().serializedName(), MOST_NAME);
                WINDOW.encode(buf, p.window());
                buf.writeUtf(p.asking().map(AppPermission::serializedName).orElse(""), MOST_NAME);
                TextCodecs.STREAM_CODEC.encode(buf, p.said());
                buf.writeVarInt(p.work());
            },
            buf -> new PortableAppPayload(UUIDUtil.STREAM_CODEC.decode(buf), buf.readUtf(PortableShown.MOST_OWN),
                    Stands.byName(buf.readUtf(MOST_NAME)), WINDOW.decode(buf),
                    Optional.ofNullable(AppPermission.byName(buf.readUtf(MOST_NAME))),
                    TextCodecs.STREAM_CODEC.decode(buf), buf.readVarInt()));

    @Override
    public CustomPacketPayload.Type<PortableAppPayload> type() {
        return TYPE;
    }

    /** How an app stands. */
    public enum Stands implements IStableName {
        RUNNING("running"),
        /** It opened the camera, which its device puts on the screen until a picture is taken. */
        IN_CAMERA("in_camera"),
        /** It closed itself: its device goes home. */
        CLOSED("closed"),
        /** It stopped on a mistake of its own, or could not start. */
        FAILED("failed");

        private final String serializedName;

        private static final StableNames<Stands> NAMES = StableNames.of(Stands.class);

        Stands(final String serializedName) {
            this.serializedName = serializedName;
        }

        static Stands byName(final String name) {
            final Stands found = NAMES.find(name);
            return found == null ? RUNNING : found;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
