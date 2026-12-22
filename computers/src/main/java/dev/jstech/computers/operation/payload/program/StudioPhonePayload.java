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
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what Virtual Studio asks for an app of a telephone (computers/docs/design/sigma.md): which of its
 * player's portables it can send one to, the telephone its emulator stands in for, or the package it built put on one
 * of them and opened.
 *
 * @param action what it asks
 * @param named  the family asked about, the model the emulator is, the portable the package goes to, by its id, or the
 *               program to end, by its number
 * @param path   the package on the computer's disk, for {@link Action#DEPLOY}; else empty
 */
public record StudioPhonePayload(IHostAddress hostPos, Action action, String named, String path)
        implements CustomPacketPayload {

    private static final int MOST_NAMED = 64;
    private static final int MOST_PATH = 1_024;

    public static final CustomPacketPayload.Type<StudioPhonePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "studio_phone"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StudioPhonePayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, StudioPhonePayload::hostPos,
            ByteBufCodecs.stringUtf8(MOST_NAMED).map(Action::byName, Action::serializedName),
            StudioPhonePayload::action,
            ByteBufCodecs.stringUtf8(MOST_NAMED), StudioPhonePayload::named,
            ByteBufCodecs.stringUtf8(MOST_PATH), StudioPhonePayload::path,
            StudioPhonePayload::new);

    @Override
    public CustomPacketPayload.Type<StudioPhonePayload> type() {
        return TYPE;
    }

    /** What the studio asks. */
    public enum Action implements IStableName {
        /** Which of its player's portables of a family are on the computer's network. */
        DEVICES("devices"),
        /** The emulator stands in for a model from now on. */
        EMULATE("emulate"),
        /** A package goes onto a portable, and is opened on it. */
        DEPLOY("deploy"),
        /** The app in the emulator is ended, by the number its program goes by on the computer. */
        END("end");

        private final String serializedName;

        private static final StableNames<Action> NAMES = StableNames.of(Action.class);

        Action(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** The action of that name; {@link #DEVICES}, which changes nothing, for one nobody knows. */
        public static Action byName(final String name) {
            final Action found = NAMES.find(name);
            return found == null ? DEVICES : found;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
