/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.PortableUse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: how a portable its player carries is set up (computers/docs/design/wireless.md): its settings, its
 * Clock, what its lock asks for and how the last tries went, never the secret itself, whose it is, and what its apps
 * spent of its battery.
 *
 * @param device   the device's id
 * @param settings its settings, as they are written
 * @param times    its Clock, as it is written
 * @param guard    what its lock asks for
 * @param owner    the name of whose it is, empty for nobody's
 * @param mine     whether it is its player's own
 * @param use      what spent its battery since it was last full, the one that spent most first
 * @param keeps    what keeps it from being erased, if anything does
 */
public record PortableSettingsPayload(UUID device, CompoundTag settings, CompoundTag times, Guard guard, String owner,
                                      boolean mine, List<PortableUse.Share> use,
                                      Optional<PortableSystem.Keeps> keeps) implements CustomPacketPayload {

    /* The longest a player's name runs, and the most apps the Battery page is told of. */
    private static final int MOST_OWNER = 64;
    private static final int MOST_USE = 64;

    public static final CustomPacketPayload.Type<PortableSettingsPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_settings"));

    private static final StreamCodec<RegistryFriendlyByteBuf, Guard> GUARD = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(16).map(MobileLock::byName, MobileLock::serializedName), Guard::kind,
            ByteBufCodecs.VAR_INT, Guard::wrong,
            ByteBufCodecs.VAR_LONG, Guard::waitsUntil,
            ByteBufCodecs.VAR_INT, Guard::answered,
            Guard::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, PortableUse.Share> SHARE = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(PortableAlert.MOST_APP), PortableUse.Share::app,
            ByteBufCodecs.VAR_INT, PortableUse.Share::percent,
            PortableUse.Share::new);
    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<PortableSystem.Keeps>> KEEPS =
            ByteBufCodecs.optional(ByteBufCodecs.stringUtf8(16).map(PortableSystem.Keeps::byName,
                    PortableSystem.Keeps::serializedName).cast());

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableSettingsPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                UUIDUtil.STREAM_CODEC.encode(buf, p.device());
                buf.writeNbt(p.settings());
                buf.writeNbt(p.times());
                GUARD.encode(buf, p.guard());
                buf.writeUtf(p.owner(), MOST_OWNER);
                buf.writeBoolean(p.mine());
                SHARE.apply(ByteBufCodecs.list(MOST_USE)).encode(buf, p.use());
                KEEPS.encode(buf, p.keeps());
            },
            buf -> new PortableSettingsPayload(UUIDUtil.STREAM_CODEC.decode(buf), tag(buf), tag(buf),
                    GUARD.decode(buf), buf.readUtf(MOST_OWNER), buf.readBoolean(),
                    SHARE.apply(ByteBufCodecs.list(MOST_USE)).decode(buf), KEEPS.decode(buf)));

    public PortableSettingsPayload {
        settings = settings.copy();
        times = times.copy();
        use = List.copyOf(use.subList(0, Math.min(MOST_USE, use.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableSettingsPayload> type() {
        return TYPE;
    }

    /* A tag off the wire, an empty one for none. */
    private static CompoundTag tag(final RegistryFriendlyByteBuf buf) {
        final CompoundTag tag = buf.readNbt();
        return tag == null ? new CompoundTag() : tag;
    }

    /**
     * What a device's lock asks for.
     *
     * @param kind       digits, a pattern, or nothing
     * @param wrong      the tries got wrong since the last right one
     * @param waitsUntil the game time the next try is taken at
     * @param answered   how many tries were answered since the world was loaded
     */
    public record Guard(MobileLock kind, int wrong, long waitsUntil, int answered) {
    }
}
