/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what Your phone asks, on a computer with Droidix: what the telephones carried are, saying that one
 * is on its screen still; a file of the computer handed to it; a picture of it kept on the computer; or that the
 * window closed.
 *
 * @param host   the computer
 * @param device the telephone it is about, {@link Util#NIL_UUID} while none is known
 * @param act    what is asked
 * @param named  the file's path, or the picture's number; empty for the others
 */
public record YourPhoneActPayload(IHostAddress host, UUID device, Act act, String named)
        implements CustomPacketPayload {

    private static final int MOST_NAMED = 512;
    private static final int MOST_ACT = 16;

    public static final CustomPacketPayload.Type<YourPhoneActPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "your_phone_act"));

    public static final StreamCodec<RegistryFriendlyByteBuf, YourPhoneActPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, YourPhoneActPayload::host,
                    UUIDUtil.STREAM_CODEC, YourPhoneActPayload::device,
                    ByteBufCodecs.stringUtf8(MOST_ACT).map(Act::byName, Act::serializedName),
                    YourPhoneActPayload::act,
                    ByteBufCodecs.stringUtf8(MOST_NAMED), YourPhoneActPayload::named,
                    YourPhoneActPayload::new);

    public YourPhoneActPayload {
        // A path longer than any disk's names nothing.
        named = named.length() > MOST_NAMED ? "" : named;
    }

    /** One about nothing in particular. */
    public static YourPhoneActPayload of(final IHostAddress host, final UUID device, final Act act) {
        return new YourPhoneActPayload(host, device, act, "");
    }

    @Override
    public CustomPacketPayload.Type<YourPhoneActPayload> type() {
        return TYPE;
    }

    /** What is asked. */
    public enum Act implements IStableName {
        ASK("ask"),
        GIVE("give"),
        KEEP("keep"),
        LEAVE("leave");

        private final String serializedName;

        private static final StableNames<Act> NAMES = StableNames.of(Act.class);

        Act(final String serializedName) {
            this.serializedName = serializedName;
        }

        static Act byName(final String name) {
            return NAMES.byName(name, ASK);
        }

        @Override
        public String serializedName() {
            return this.serializedName;
        }
    }
}
