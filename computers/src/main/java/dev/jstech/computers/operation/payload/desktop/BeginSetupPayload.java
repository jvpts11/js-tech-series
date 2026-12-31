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
import dev.jstech.computers.os.parts.SetupChoice;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what a player chose in a setup that asks, to be put in from the disc on that volume, or from the
 * network's Mirror.
 *
 * @param hostPos   the computer
 * @param readerPos the drive's packed position, or the computer's own for a drive on its front
 * @param bay       which of its volumes, or {@link #MIRROR} for the Mirror
 * @param parts     the parts to put in, by their ids; empty for a program that goes in whole
 * @param folder    the folder to put it in, as Frames writes one, or empty for the usual one
 * @param program   the program, which a disc says of itself and the Mirror has to be told
 */
public record BeginSetupPayload(IHostAddress hostPos, long readerPos, int bay, List<String> parts, String folder,
                                String program) implements CustomPacketPayload {

    /** The volume that stands for the Mirror: a number no drive, tray, slot or partition has, however many there are. */
    public static final int MIRROR = Integer.MIN_VALUE;

    /** More parts than any program has. */
    private static final int MOST_PARTS = 32;
    private static final int LONGEST_PART = 32;

    public static final CustomPacketPayload.Type<BeginSetupPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "begin_setup"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BeginSetupPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, BeginSetupPayload::hostPos,
            ByteBufCodecs.VAR_LONG, BeginSetupPayload::readerPos,
            ByteBufCodecs.VAR_INT, BeginSetupPayload::bay,
            ByteBufCodecs.stringUtf8(LONGEST_PART).apply(ByteBufCodecs.list(MOST_PARTS)), BeginSetupPayload::parts,
            ByteBufCodecs.stringUtf8(SetupChoice.LONGEST_FOLDER), BeginSetupPayload::folder,
            ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PROGRAM_ID), BeginSetupPayload::program,
            BeginSetupPayload::new);

    public BeginSetupPayload {
        parts = List.copyOf(parts);
    }

    @Override
    public CustomPacketPayload.Type<BeginSetupPayload> type() {
        return TYPE;
    }
}
