/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What a machine answers a disc's setup with when the setup asks before it copies: what the program needs and what the
 * machine has of it, the parts it comes in with those that cannot go here, and where it would go. Nothing is copied
 * until the player's choice comes back ({@link BeginSetupPayload}).
 *
 * @param hostPos   the machine
 * @param readerPos the drive's packed position, or the computer's own for a drive on its front
 * @param bay       which of its volumes
 * @param programId the program
 * @param name      what the setup calls it
 * @param source    where it comes from, worded: "CD"
 * @param checks    what the program asks for, each with what the machine has
 * @param refusal   why the machine cannot take it, or empty when it can
 * @param freeMb    the room left on its system disk
 * @param mbPerSecond what is copied each second from that medium on this machine, for the setup to say how long it takes
 * @param installed whether it is there already, for the setup to change its parts
 * @param parts     the parts to begin with: the ones it has, or the usual ones
 * @param blocked   the parts that cannot go on this machine, each with why
 * @param folder    the folder to begin with, from the volume's root with forward slashes
 */
public record SetupOfferPayload(IHostAddress hostPos, long readerPos, int bay, String programId, String name,
                                Text source, List<Check> checks, Text refusal, long freeMb, double mbPerSecond,
                                boolean installed, List<String> parts, List<Blocked> blocked, String folder)
        implements CustomPacketPayload {

    private static final int MOST_PARTS = 32;
    private static final int MOST_CHECKS = 12;
    private static final int LONGEST_NAME = 64;
    private static final StreamCodec<RegistryFriendlyByteBuf, List<String>> PARTS =
            ByteBufCodecs.stringUtf8(LONGEST_NAME).<RegistryFriendlyByteBuf>cast()
                    .apply(ByteBufCodecs.list(MOST_PARTS));

    public static final CustomPacketPayload.Type<SetupOfferPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "setup_offer"));

    /* Fourteen fields are past what composite() takes, so the codec is written out. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SetupOfferPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.write(buf, p.hostPos());
                buf.writeVarLong(p.readerPos());
                buf.writeVarInt(p.bay());
                buf.writeUtf(p.programId(), LONGEST_NAME);
                buf.writeUtf(TextBounds.clip(p.name(), LONGEST_NAME), LONGEST_NAME);
                TextCodecs.STREAM_CODEC.encode(buf, p.source());
                Check.LIST.encode(buf, p.checks());
                TextCodecs.STREAM_CODEC.encode(buf, p.refusal());
                buf.writeVarLong(p.freeMb());
                buf.writeDouble(p.mbPerSecond());
                buf.writeBoolean(p.installed());
                PARTS.encode(buf, p.parts());
                Blocked.LIST.encode(buf, p.blocked());
                buf.writeUtf(TextBounds.clip(p.folder(), SetupChoice.LONGEST_FOLDER), SetupChoice.LONGEST_FOLDER);
            }, buf -> new SetupOfferPayload(IHostAddress.read(buf), buf.readVarLong(), buf.readVarInt(),
                    buf.readUtf(LONGEST_NAME), buf.readUtf(LONGEST_NAME), TextCodecs.STREAM_CODEC.decode(buf),
                    Check.LIST.decode(buf), TextCodecs.STREAM_CODEC.decode(buf), buf.readVarLong(),
                    buf.readDouble(), buf.readBoolean(), PARTS.decode(buf),
                    Blocked.LIST.decode(buf), buf.readUtf(SetupChoice.LONGEST_FOLDER)));

    public SetupOfferPayload {
        checks = List.copyOf(checks);
        parts = List.copyOf(parts);
        blocked = List.copyOf(blocked);
    }

    /** One thing a program asks for: what it is, what the machine has of it, and whether that is enough. */
    public record Check(Text label, Text value, boolean ok) {

        static final StreamCodec<RegistryFriendlyByteBuf, List<Check>> LIST = StreamCodec.composite(
                TextCodecs.STREAM_CODEC, Check::label,
                TextCodecs.STREAM_CODEC, Check::value,
                ByteBufCodecs.BOOL, Check::ok,
                Check::new).<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST_CHECKS));
    }

    /** A part that cannot go on the machine, by its id, and why. */
    public record Blocked(String part, Text why) {

        static final StreamCodec<RegistryFriendlyByteBuf, List<Blocked>> LIST = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(LONGEST_NAME), Blocked::part,
                TextCodecs.STREAM_CODEC, Blocked::why,
                Blocked::new).<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(MOST_PARTS));
    }

    @Override
    public CustomPacketPayload.Type<SetupOfferPayload> type() {
        return TYPE;
    }
}
