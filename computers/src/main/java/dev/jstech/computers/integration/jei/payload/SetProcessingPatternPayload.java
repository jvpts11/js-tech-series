/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.jei.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * Client to server: a recipe the player transferred from the recipe viewer into the Pattern Studio's machine
 * draft on the computer at {@code host}: its inputs and outputs as data cells (item, fluid or chemical, with an
 * amount and whether that amount is an estimate), in display order, the chance each output comes in percent at its
 * place in {@code chances} (a byproduct's; one with none there comes every run), and which of its inputs are tools
 * the machine never uses up (a mask, a mould), kept in the machine and lent to each job.
 */
public record SetProcessingPatternPayload(IHostAddress host, IHostAddress monitorPos,
                                          List<PatternWorkbench.DataCell> inputs,
                                          List<PatternWorkbench.DataCell> outputs, List<Integer> chances,
                                          List<Integer> tools)
        implements CustomPacketPayload {

    public static final Type<SetProcessingPatternPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "jei_set_processing_pattern"));

    private static final int MAX_CELLS = PatternWorkbench.PROC_GRID;

    public static final StreamCodec<RegistryFriendlyByteBuf, SetProcessingPatternPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, SetProcessingPatternPayload::host,
                    IHostAddress.STREAM_CODEC, SetProcessingPatternPayload::monitorPos,
                    PatternWorkbench.DataCell.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CELLS)),
                    SetProcessingPatternPayload::inputs,
                    PatternWorkbench.DataCell.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CELLS)),
                    SetProcessingPatternPayload::outputs,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(MAX_CELLS)),
                    SetProcessingPatternPayload::chances,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(MAX_CELLS)),
                    SetProcessingPatternPayload::tools,
                    SetProcessingPatternPayload::new);

    /* Copied on the way in, so what arrives from a client cannot change under whoever is acting on it. */
    public SetProcessingPatternPayload {
        inputs = List.copyOf(inputs);
        outputs = List.copyOf(outputs);
        chances = List.copyOf(chances);
        tools = List.copyOf(tools);
    }

    /** A transfer whose outputs all come every run, with no tools among its inputs. */
    public SetProcessingPatternPayload(final IHostAddress host, final IHostAddress monitorPos,
                                       final List<PatternWorkbench.DataCell> inputs,
                                       final List<PatternWorkbench.DataCell> outputs) {
        this(host, monitorPos, inputs, outputs, List.of(), List.of());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
