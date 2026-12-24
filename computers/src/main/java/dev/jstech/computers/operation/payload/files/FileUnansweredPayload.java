/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.operation.payload.PayloadCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: a file, a listing or a whole folder asked for is not going to come, because whoever asked is not
 * at a screen of that machine.
 *
 * <p>Answers go to the windows in the order they asked, so a question left with no answer at all would take the one
 * meant for the next window that asks for the same thing. A studio drawn on a monitor's face, with nobody at the
 * machine, asks for its solution and is refused; the studio on the screen opened a moment later asks for it again.
 *
 * @param asked what was asked for: {@link #CONTENT}, {@link #LISTING} or {@link #FOLDER}
 * @param about the path it was asked by
 */
public record FileUnansweredPayload(byte asked, String about) implements CustomPacketPayload {

    /** What is in one file. */
    public static final byte CONTENT = 0;
    /** The names in a folder. */
    public static final byte LISTING = 1;
    /** Every file of one kind in a folder, with what is in each. */
    public static final byte FOLDER = 2;

    public static final Type<FileUnansweredPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "file_unanswered"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FileUnansweredPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BYTE, FileUnansweredPayload::asked,
                    PayloadCodecs.PATH, FileUnansweredPayload::about,
                    FileUnansweredPayload::new);

    @Override
    public Type<FileUnansweredPayload> type() {
        return TYPE;
    }
}
