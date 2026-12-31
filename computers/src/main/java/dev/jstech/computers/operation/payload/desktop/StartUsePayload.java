/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PayloadCodecs;
import dev.jstech.computers.program.StartUse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a computer's Start menu knows of the player whose desktop is opening, sent beside the
 * desktop's listing.
 *
 * @param hostPos  the computer
 * @param started  how many times the player started each program
 * @param recent   the files they opened last, the latest first
 * @param unopened the programs installed that nobody has started since, by id
 */
public record StartUsePayload(IHostAddress hostPos, List<Times> started, List<String> recent, List<String> unopened)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<StartUsePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "start_use"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StartUsePayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, StartUsePayload::hostPos,
                    Times.STREAM_CODEC.apply(ByteBufCodecs.list()), StartUsePayload::started,
                    ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PATH).apply(ByteBufCodecs.list()),
                    StartUsePayload::recent,
                    ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PATH).apply(ByteBufCodecs.list()),
                    StartUsePayload::unopened,
                    StartUsePayload::new);

    /** A word too long to travel is left out, for past its cap a codec drops the player. */
    public StartUsePayload {
        started = started.stream().filter(one -> one.key().length() <= PayloadCodecs.MOST_PATH).toList();
        recent = PayloadCodecs.fitting(recent, PayloadCodecs.MOST_PATH);
        unopened = PayloadCodecs.fitting(unopened, PayloadCodecs.MOST_PATH);
    }

    /** What {@code use} knows of the player {@code who}, for their desktop of the computer at {@code host}. */
    public static StartUsePayload of(final IHostAddress host, final StartUse use, final UUID who) {
        final List<Times> started = new ArrayList<>();
        use.startedBy(who).forEach((key, times) -> started.add(new Times(key, times)));
        return new StartUsePayload(host, started, use.recentOf(who), use.unopened());
    }

    @Override
    public CustomPacketPayload.Type<StartUsePayload> type() {
        return TYPE;
    }

    /** How many times the program whose launcher goes by {@code key} was started. */
    public record Times(String key, int times) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Times> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PATH), Times::key,
                ByteBufCodecs.VAR_INT, Times::times,
                Times::new);
    }
}
