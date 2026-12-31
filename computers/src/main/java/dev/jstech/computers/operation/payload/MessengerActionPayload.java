/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what one Messenger window asks of the network's service.
 *
 * @param hostPos    the computer the window is on
 * @param monitorPos the glass it is seen on
 * @param act        what is asked, by {@link MessengerAct}'s id
 * @param room       the conversation or the room it is about, empty for none
 * @param words      what the act says its words are
 */
public record MessengerActionPayload(IHostAddress hostPos, IHostAddress monitorPos, String act, String room,
                                     List<String> words) implements CustomPacketPayload {

    /** The most words one act has, and the longest one runs: a picture somebody drew to be known by. */
    public static final int MOST_WORDS = 256;
    public static final int MOST_LETTERS = 8_192;
    /** The longest conversation's name: two whole addresses. */
    public static final int MOST_ROOM = 192;
    private static final int MOST_ACT = 24;

    public static final CustomPacketPayload.Type<MessengerActionPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MessengerActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, MessengerActionPayload::hostPos,
                    IHostAddress.STREAM_CODEC, MessengerActionPayload::monitorPos,
                    ByteBufCodecs.stringUtf8(MOST_ACT), MessengerActionPayload::act,
                    ByteBufCodecs.stringUtf8(MOST_ROOM), MessengerActionPayload::room,
                    ByteBufCodecs.stringUtf8(MOST_LETTERS).apply(ByteBufCodecs.list(MOST_WORDS)),
                    MessengerActionPayload::words,
                    MessengerActionPayload::new);

    public MessengerActionPayload {
        words = List.copyOf(words);
    }

    /** {@code act} about {@code room}, with its words. */
    public static MessengerActionPayload of(final IHostAddress host, final IHostAddress monitor,
                                            final MessengerAct act, final String room, final List<String> words) {
        return new MessengerActionPayload(host, monitor, act.id(), room, words);
    }

    @Override
    public CustomPacketPayload.Type<MessengerActionPayload> type() {
        return TYPE;
    }
}
