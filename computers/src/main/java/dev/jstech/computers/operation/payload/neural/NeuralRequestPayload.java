/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What the Neural Manager asks of the computer it runs on (computers/docs/design/ai.md): to look at the network's AI,
 * or to do something, its words in {@code args}. The computer answers every one with the state, and with what came of
 * the action.
 *
 * @param host   the computer the program runs on
 * @param action what is asked, {@link #LOOK} and on
 * @param args   the action's words, as the dialog gave them
 */
public record NeuralRequestPayload(IHostAddress host, int action, List<String> args) implements CustomPacketPayload {

    /** Only look; with {@link #OPENED} as its word, after looking the network's disks over for files nobody listed. */
    public static final int LOOK = 0;
    /** What a window says with its first look, as it opens. */
    public static final String OPENED = "opened";
    /** INFER: model, item, how many, into, priority. */
    public static final int GENERATE = 1;
    /** TRAIN: model, dataset path, machine, checkpoint minutes. */
    public static final int TRAIN = 2;
    /** SAMPLE: item, how many, from, dataset path. */
    public static final int SAMPLE = 3;
    /** A new model: name, icon, tile, architecture, parameters, window, path. */
    public static final int CREATE = 4;
    /** A model's name and icon: model id, name, icon, tile. */
    public static final int RENAME = 5;
    /** Deletes a model's file: model id. */
    public static final int DELETE = 6;
    /** LOAD: model id, machine, the longest a conversation with it may grow in tokens, 0 for as long as it needs. */
    public static final int LOAD = 7;
    /** UNLOAD: model id, machine. */
    public static final int UNLOAD = 8;
    /** A copy of a model to train more items on: model id. */
    public static final int FINE_TUNE = 9;
    /** Pauses or goes on with a training: operation id. */
    public static final int PAUSE = 10;
    /** Stops a training, a checkpoint written first: operation id. */
    public static final int STOP = 11;
    /** One of the AI's statements as typed on the MC-DOS screen: the statement. */
    public static final int STATEMENT = 12;
    /** Asks where a model may be loaded, answered with {@link LoadPlacesPayload}: model id. */
    public static final int PLACES = 13;
    /** The most words an action carries. */
    public static final int MOST_ARGS = 8;
    /** The longest word an action carries. */
    public static final int MOST_CHARS = 256;

    public static final CustomPacketPayload.Type<NeuralRequestPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "neural_request"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NeuralRequestPayload> STREAM_CODEC =
            StreamCodec.composite(IHostAddress.STREAM_CODEC, NeuralRequestPayload::host, ByteBufCodecs.VAR_INT,
                    NeuralRequestPayload::action, ByteBufCodecs.stringUtf8(MOST_CHARS)
                            .apply(ByteBufCodecs.list(MOST_ARGS)), NeuralRequestPayload::args,
                    NeuralRequestPayload::new);

    public NeuralRequestPayload {
        args = (args.size() > MOST_ARGS ? args.subList(0, MOST_ARGS) : args).stream()
                .map(arg -> TextBounds.clip(arg == null ? "" : arg, MOST_CHARS)).toList();
    }

    /** The word at {@code index}, empty when there is none. */
    public String arg(final int index) {
        return index < args.size() ? args.get(index) : "";
    }

    @Override
    public CustomPacketPayload.Type<NeuralRequestPayload> type() {
        return TYPE;
    }
}
