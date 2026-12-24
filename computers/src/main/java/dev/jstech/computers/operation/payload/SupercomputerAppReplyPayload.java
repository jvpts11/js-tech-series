/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The computer's answer to a window of the supercomputer's programs: whether it was done, and what it found as rows of
 * words (each row's cells apart by '|', the window reads them by its action) and numbers (a survey's packed ore cells,
 * a slice's blocks), raw: the window says them in its reader's language.
 */
public record SupercomputerAppReplyPayload(int window, int app, int action, boolean ok, List<String> rows,
                                           List<Integer> numbers) implements CustomPacketPayload {

    /** The most rows an answer carries. */
    public static final int MAX_ROWS = 1024;
    /** The longest row. */
    public static final int MAX_ROW = 2048;
    /* The most layers a survey counts, from the bottom of the world up: what the height of an ore cell is packed in. */
    private static final int MOST_LAYERS = 512;
    /* The most columns a side of a survey's outside is read in. */
    private static final int SHELL_COLUMNS = 64;
    /**
     * The most numbers an answer carries: the outside of the largest survey, its surface and its four sides from the
     * top of the highest ground down, which is more than a slice of it, side by height. An answer cut short of it
     * would leave the viewer with an outside it cannot draw.
     */
    public static final int MAX_NUMBERS = SHELL_COLUMNS * SHELL_COLUMNS + 4 * SHELL_COLUMNS * MOST_LAYERS;

    public static final CustomPacketPayload.Type<SupercomputerAppReplyPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "supercomputer_app_reply"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SupercomputerAppReplyPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SupercomputerAppReplyPayload::window,
                    ByteBufCodecs.VAR_INT, SupercomputerAppReplyPayload::app,
                    ByteBufCodecs.VAR_INT, SupercomputerAppReplyPayload::action,
                    ByteBufCodecs.BOOL, SupercomputerAppReplyPayload::ok,
                    ByteBufCodecs.stringUtf8(MAX_ROW).apply(ByteBufCodecs.list(MAX_ROWS)),
                    SupercomputerAppReplyPayload::rows,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(MAX_NUMBERS)), SupercomputerAppReplyPayload::numbers,
                    SupercomputerAppReplyPayload::new);

    public SupercomputerAppReplyPayload {
        rows = List.copyOf(rows.size() > MAX_ROWS ? rows.subList(0, MAX_ROWS) : rows);
        final List<String> clipped = new ArrayList<>(rows.size());
        for (final String row : rows) {
            clipped.add(row.length() > MAX_ROW ? row.substring(0, MAX_ROW) : row);
        }
        rows = List.copyOf(clipped);
        numbers = List.copyOf(numbers.size() > MAX_NUMBERS ? numbers.subList(0, MAX_NUMBERS) : numbers);
    }

    /** The cells of row {@code index}, apart by '|'; none past the last row. */
    public String[] cells(final int index) {
        return index < rows.size() ? rows.get(index).split("\\|", -1) : new String[0];
    }

    @Override
    public CustomPacketPayload.Type<SupercomputerAppReplyPayload> type() {
        return TYPE;
    }
}
