/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.vm.program.SystemScreen;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the glass the program in front of a terminal draws on by itself, the rows of it that changed.
 *
 * @param session the terminal, by the number the player's game knows it by
 * @param on      whether the program still has the glass; without it the terminal shows its lines again
 * @param rows    the rows that changed, or every one of them for somebody who has just come to look
 * @param column  the cursor's column
 * @param line    the cursor's row
 * @param cursor  whether the cursor shows
 */
public record ProgramGlassPayload(int session, boolean on, List<Row> rows, int column, int line, boolean cursor)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ProgramGlassPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "program_glass"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ProgramGlassPayload> STREAM_CODEC =
            StreamCodec.of(ProgramGlassPayload::write, ProgramGlassPayload::read);

    /* A character takes at most this many bytes as it travels. */
    private static final int WIDEST = 4;

    public ProgramGlassPayload {
        rows = List.copyOf(rows);
    }

    /** The program let go of the glass of that terminal. */
    public static ProgramGlassPayload over(final int session) {
        return new ProgramGlassPayload(session, false, List.of(), 0, 0, false);
    }

    @Override
    public CustomPacketPayload.Type<ProgramGlassPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final ProgramGlassPayload p) {
        buf.writeVarInt(p.session());
        buf.writeBoolean(p.on());
        buf.writeVarInt(p.rows().size());
        for (final Row row : p.rows()) {
            buf.writeByte(row.index());
            buf.writeUtf(TextBounds.clip(row.text(), SystemScreen.COLUMNS), SystemScreen.COLUMNS * WIDEST);
            buf.writeVarInt(row.runs().size());
            for (final Run run : row.runs()) {
                buf.writeByte(run.length());
                buf.writeMedium(run.ink());
                buf.writeMedium(run.ground());
            }
        }
        buf.writeByte(p.column());
        buf.writeByte(p.line());
        buf.writeBoolean(p.cursor());
    }

    private static ProgramGlassPayload read(final RegistryFriendlyByteBuf buf) {
        final int session = buf.readVarInt();
        final boolean on = buf.readBoolean();
        final int count = Math.min(buf.readVarInt(), SystemScreen.ROWS);
        final List<Row> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final int index = buf.readUnsignedByte();
            final String text = buf.readUtf(SystemScreen.COLUMNS * WIDEST);
            final int many = Math.min(buf.readVarInt(), SystemScreen.COLUMNS);
            final List<Run> runs = new ArrayList<>(many);
            for (int r = 0; r < many; r++) {
                runs.add(new Run(buf.readUnsignedByte(), buf.readUnsignedMedium(), buf.readUnsignedMedium()));
            }
            rows.add(new Row(index, text, runs));
        }
        return new ProgramGlassPayload(session, on, rows, buf.readUnsignedByte(), buf.readUnsignedByte(),
                buf.readBoolean());
    }

    /**
     * One row of the glass.
     *
     * @param index which, from the top
     * @param text  its letters, one for each column
     * @param runs  the colours they are in, the letters of one colour on one ground together
     */
    public record Row(int index, String text, List<Run> runs) {

        public Row {
            runs = List.copyOf(runs);
        }
    }

    /** Letters side by side in one colour on one ground, both as 0xRRGGBB. */
    public record Run(int length, int ink, int ground) {
    }
}
