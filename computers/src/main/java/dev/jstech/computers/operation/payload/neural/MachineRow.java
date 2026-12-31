/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a machine's cards hold and how hard they work (computers/docs/design/ai.md): the one account every page of the
 * Neural Manager, and the drivers' own command, draws a machine's models from.
 *
 * @param cards     what its cards are, "8 Envya Tessera B300"; empty for a machine with none
 * @param cardsMb   the video memory of each card that holds its models, one after another; the cards of every machine
 *                  an interconnect joins it with, when one does
 * @param first     which of those is this machine's first card
 * @param own       how many of them are its own
 * @param screens   what its monitors and windows take of its video memory, in bytes
 * @param memory    its system memory, in bytes
 * @param held      what is on the cards and what waits in system memory, model by model with its conversations
 * @param work      how hard it worked each second of the last two minutes, in whole percent, the oldest first
 * @param load      how hard it works now, in whole percent
 * @param tokens    the tokens it makes a second now
 * @param watts     what its parts draw now
 * @param ratedWatts what they draw at full work
 * @param celsius   how hot it runs; below zero when not known
 */
public record MachineRow(Text cards, List<Integer> cardsMb, int first, int own, long screens, long memory,
                         List<HeldRow> held, List<Integer> work, int load, long tokens, int watts, int ratedWatts,
                         int celsius) {

    /** A machine that holds nothing. */
    public static final MachineRow NONE = new MachineRow(Text.EMPTY, List.of(), 0, 0, 0L, 0L, List.of(), List.of(),
            0, 0L, 0, 0, -1);
    public static final StreamCodec<FriendlyByteBuf, MachineRow> STREAM_CODEC =
            StreamCodec.of(MachineRow::write, MachineRow::read);

    private static final StreamCodec<FriendlyByteBuf, List<HeldRow>> HELD =
            StreamCodec.of(HeldRow::write, HeldRow::read).apply(ByteBufCodecs.list());
    private static final StreamCodec<FriendlyByteBuf, List<Integer>> NUMBERS =
            StreamCodec.of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt).apply(ByteBufCodecs.list());

    public MachineRow {
        cardsMb = List.copyOf(cardsMb);
        held = List.copyOf(held);
        work = List.copyOf(work);
    }

    /** All the video memory its models may use, in bytes. */
    public long vram() {
        return cardsMb.stream().mapToLong(Integer::longValue).sum() * (1L << 20);
    }

    /** What is held on the cards, in bytes, its monitors and windows left out. */
    public long onCards() {
        return held.stream().mapToLong(HeldRow::vram).sum();
    }

    /** What waits, or spilled, in system memory, in bytes. */
    public long inMemory() {
        return held.stream().mapToLong(HeldRow::memory).sum();
    }

    private static void write(final FriendlyByteBuf buf, final MachineRow row) {
        TextCodecs.STREAM_CODEC.encode(buf, row.cards);
        NUMBERS.encode(buf, row.cardsMb);
        buf.writeVarInt(row.first);
        buf.writeVarInt(row.own);
        buf.writeVarLong(row.screens);
        buf.writeVarLong(row.memory);
        HELD.encode(buf, row.held);
        NUMBERS.encode(buf, row.work);
        buf.writeVarInt(row.load);
        buf.writeVarLong(row.tokens);
        buf.writeVarInt(row.watts);
        buf.writeVarInt(row.ratedWatts);
        buf.writeVarInt(row.celsius);
    }

    private static MachineRow read(final FriendlyByteBuf buf) {
        return new MachineRow(TextCodecs.STREAM_CODEC.decode(buf), NUMBERS.decode(buf), buf.readVarInt(),
                buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), HELD.decode(buf), NUMBERS.decode(buf),
                buf.readVarInt(), buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    /**
     * One thing a machine's memory holds.
     *
     * @param kind   {@link #WEIGHTS}, {@link #WINDOW}, {@link #TALK}, {@link #LOADING} or {@link #CAST}
     * @param id     the model it is of, as the network's catalogue knows it
     * @param name   the model, or the conversation by what it is called
     * @param holder whose conversation it is; the drive a model comes off while it is read
     * @param tile   the model's own colour, as #rrggbb
     * @param tokens how long a conversation is; how many megabytes a second a model is read at
     * @param vram   what it takes of the video memory, in bytes
     * @param memory what of it sits in system memory, in bytes
     * @param ticks  how long ago a conversation was last answered, 0 while it is; how long a model still takes to read
     * @param full   what a model being read weighs whole, in bytes
     */
    public record HeldRow(byte kind, String id, String name, Text holder, String tile, long tokens, long vram,
                          long memory, long ticks, long full) {

        /** A model's weights. */
        public static final byte WEIGHTS = 0;
        /** The window one of the network's own models keeps ready beside its weights. */
        public static final byte WINDOW = 1;
        /** A conversation, by how long it has grown. */
        public static final byte TALK = 2;
        /** Weights coming off the drive. */
        public static final byte LOADING = 3;
        /** A model cast in a card of the machine, which takes no memory of it. */
        public static final byte CAST = 4;

        private static final int NAME = 64;

        public HeldRow {
            id = TextBounds.clip(id, NAME);
            name = TextBounds.clip(name, NAME);
            tile = TextBounds.clip(tile, NAME);
        }

        /** Whether it waits, whole, in system memory. */
        public boolean waits() {
            return kind == TALK && vram == 0L && memory > 0L;
        }

        private static void write(final FriendlyByteBuf buf, final HeldRow row) {
            buf.writeByte(row.kind);
            buf.writeUtf(row.id, NAME);
            buf.writeUtf(row.name, NAME);
            TextCodecs.STREAM_CODEC.encode(buf, row.holder);
            buf.writeUtf(row.tile, NAME);
            buf.writeVarLong(row.tokens);
            buf.writeVarLong(row.vram);
            buf.writeVarLong(row.memory);
            buf.writeVarLong(row.ticks);
            buf.writeVarLong(row.full);
        }

        private static HeldRow read(final FriendlyByteBuf buf) {
            return new HeldRow(buf.readByte(), buf.readUtf(NAME), buf.readUtf(NAME), TextCodecs.STREAM_CODEC.decode(buf),
                    buf.readUtf(NAME), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarLong());
        }
    }
}
