/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.contraption;

import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.host.IHostAddress;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Contraption Manager asks after the network's contraptions, or has something done on one.
 *
 * @param key    the contraption, or empty to be shown none
 * @param thing  what aboard it is about, by its id
 * @param number a value it is set to, a rule's place, or a part's number
 * @param words  a name given
 * @param rule   a rule written, for {@link #RULE}
 */
public record ContraptionActPayload(IHostAddress host, IHostAddress monitor, String key, byte action, String thing,
                                    int number, String words, Optional<ContraptionRule> rule)
        implements CustomPacketPayload {

    /** Only asks how they all are, and how {@code key} is. */
    public static final byte ASK = 0;
    /** Asks for the blocks of the part {@code number}. */
    public static final byte HULL = 1;
    /** Sets {@code thing} to {@code number}. */
    public static final byte SET = 2;
    /** Has everything aboard that can be worked give nothing. */
    public static final byte STOP_ALL = 3;
    /** Calls the contraption {@code words}. */
    public static final byte NAME = 4;
    /** Calls {@code thing} {@code words}. */
    public static final byte NAME_THING = 5;
    /** Puts {@code thing} on the panel, or takes it off; {@code words} there instead of it, when there are any. */
    public static final byte PANEL = 6;
    /** Writes a rule in the place {@code number}, or after the others for one past them. */
    public static final byte RULE = 7;
    /** Takes out the rule in the place {@code number}. */
    public static final byte DROP_RULE = 8;
    /** Forgets a contraption out of reach. */
    public static final byte FORGET = 9;

    private static final int MOST = 128;
    public static final CustomPacketPayload.Type<ContraptionActPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "contraption_act"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ContraptionActPayload> STREAM_CODEC =
            StreamCodec.of(ContraptionActPayload::write, ContraptionActPayload::read);

    private static void write(final RegistryFriendlyByteBuf buf, final ContraptionActPayload payload) {
        IHostAddress.write(buf, payload.host);
        IHostAddress.write(buf, payload.monitor);
        buf.writeUtf(payload.key, MOST);
        buf.writeByte(payload.action);
        buf.writeUtf(payload.thing, MOST);
        buf.writeVarInt(payload.number);
        buf.writeUtf(payload.words, MOST);
        buf.writeBoolean(payload.rule.isPresent());
        payload.rule.ifPresent(rule -> ContraptionsPayload.writeRule(buf, rule));
    }

    private static ContraptionActPayload read(final RegistryFriendlyByteBuf buf) {
        return new ContraptionActPayload(IHostAddress.read(buf), IHostAddress.read(buf), buf.readUtf(MOST),
                buf.readByte(), buf.readUtf(MOST), buf.readVarInt(), buf.readUtf(MOST), buf.readBoolean()
                ? Optional.of(ContraptionsPayload.readRule(buf)) : Optional.empty());
    }

    @Override
    public CustomPacketPayload.Type<ContraptionActPayload> type() {
        return TYPE;
    }
}
