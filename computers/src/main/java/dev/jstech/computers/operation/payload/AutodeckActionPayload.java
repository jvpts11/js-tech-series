/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What an AutodeckCAD window asks of the computer it runs on: the network's stock of the blocks a drawing takes, a
 * request for what is short, the projectors on the computer's peripheral cable, a drawing sent to one, Assist's
 * drafts, or a Create schematic printed. A drawing does not ride in it: it travels packed, in the parts of
 * {@link AutodeckPartPayload} sent just before, and the action names that transfer and how many cells it holds, which
 * the computer checks before it does anything with it.
 *
 * @param hostPos  the computer
 * @param window   the window asking, which the answer goes back to
 * @param action   what it asks
 * @param arg      the action's words: block ids, amounts, a projector and how it shows, a sentence
 * @param transfer the transfer whose parts hold the drawing, for the actions that take one; 0 for none
 * @param cells    how many cells that drawing holds
 */
public record AutodeckActionPayload(IHostAddress hostPos, int window, int action, String arg, int transfer,
                                    int cells) implements CustomPacketPayload {

    /** The stock of the blocks in {@code arg}, ids separated by semicolons. */
    public static final int STOCK = 0;
    /** What is short, {@code id=amount} pairs separated by semicolons, requested as Operations. */
    public static final int REQUEST = 1;
    /** The projectors on the computer's peripheral cable. */
    public static final int PROJECTORS = 2;
    /** The drawing sent to a projector: {@code x,y,z;turn;mirrored;layerByLayer;missingOnly}. */
    public static final int SEND = 3;
    /** Assist's three drafts of the sentence in {@code arg}. */
    public static final int ASSIST = 4;
    /** The drawing printed as a Create schematic by the network's printer. */
    public static final int PRINT_SCHEMATIC = 5;
    /** The longest words an action sends. */
    public static final int MAX_ARG = 4096;

    public static final CustomPacketPayload.Type<AutodeckActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "autodeck_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AutodeckActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, AutodeckActionPayload::hostPos,
                    ByteBufCodecs.VAR_INT, AutodeckActionPayload::window,
                    ByteBufCodecs.VAR_INT, AutodeckActionPayload::action,
                    ByteBufCodecs.stringUtf8(MAX_ARG), AutodeckActionPayload::arg,
                    ByteBufCodecs.VAR_INT, AutodeckActionPayload::transfer,
                    ByteBufCodecs.VAR_INT, AutodeckActionPayload::cells,
                    AutodeckActionPayload::new);

    public AutodeckActionPayload {
        arg = TextBounds.clip(arg, MAX_ARG);
    }

    /** An action that takes no drawing. */
    public AutodeckActionPayload(final IHostAddress hostPos, final int window, final int action, final String arg) {
        this(hostPos, window, action, arg, 0, 0);
    }

    @Override
    public CustomPacketPayload.Type<AutodeckActionPayload> type() {
        return TYPE;
    }
}
