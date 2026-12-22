/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what a wearer of augmented reality glasses asks of them (computers/docs/design/peripherals.md): a
 * computer's desktop in the air, or a machine to be led to.
 *
 * @param action what is asked
 * @param node   the machine's node on the network, for {@link Action#MARK}; else empty
 */
public record GlassesActionPayload(Action action, String node) implements CustomPacketPayload {

    private static final int MOST_NODE = 64;

    public static final CustomPacketPayload.Type<GlassesActionPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "glasses_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GlassesActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.stringUtf8(MOST_NODE).map(Action::byName, Action::serializedName),
                    GlassesActionPayload::action,
                    ByteBufCodecs.stringUtf8(MOST_NODE), GlassesActionPayload::node,
                    GlassesActionPayload::new);

    @Override
    public CustomPacketPayload.Type<GlassesActionPayload> type() {
        return TYPE;
    }

    /** What is asked of the glasses. */
    public enum Action implements IStableName {
        /** The desktop of the computer looked at, or of the one they lead to, opened in the air. */
        DESKTOP("desktop"),
        /** To be led to a machine. */
        MARK("mark"),
        /** To be led nowhere any more. */
        UNMARK("unmark");

        private final String serializedName;

        private static final StableNames<Action> NAMES = StableNames.of(Action.class);

        Action(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** The action of that name; {@link #UNMARK} for one nobody knows. */
        public static Action byName(final String name) {
            final Action found = NAMES.find(name);
            return found == null ? UNMARK : found;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
