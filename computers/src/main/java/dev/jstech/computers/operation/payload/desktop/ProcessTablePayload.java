/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.core.text.TextBounds;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A page of the processes a machine runs, to its task manager: as many rows as fit one message, where the page starts,
 * how many there are in all, the machine's totals, and a process whose ending the machine asks to be agreed to.
 *
 * @param hostPos  the machine
 * @param offset   where this page starts among all the processes
 * @param total    how many processes there are in all
 * @param totals   the machine's totals: processors, memory and graphics in thousandths, the disk's busyness in
 *                 thousandths, the network in kilobits a second
 * @param askPid   a critical process the task manager has to ask about before it ends it, 0 for none
 * @param rows     the page's processes
 */
public record ProcessTablePayload(IHostAddress hostPos, int offset, int total, Totals totals, int askPid,
                                  List<LiveProcess> rows) implements CustomPacketPayload {

    /** The most processes one page carries. */
    public static final int PAGE = 48;

    public static final CustomPacketPayload.Type<ProcessTablePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "process_table"));

    /* Cut to what the other side reads on the way out: a longer name would fail the write and drop the player. */
    private static final StreamCodec<ByteBuf, String> NAME = ByteBufCodecs.stringUtf8(96)
            .map(Function.identity(), text -> TextBounds.clip(text, 96));
    private static final StreamCodec<ByteBuf, String> SHORT = ByteBufCodecs.stringUtf8(32)
            .map(Function.identity(), text -> TextBounds.clip(text, 32));

    private static final StreamCodec<RegistryFriendlyByteBuf, LiveProcess> ROW = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.pid());
                buf.writeVarInt(p.ppid());
                NAME.encode(buf, p.name());
                NAME.encode(buf, p.image());
                SHORT.encode(buf, p.user());
                NAME.encode(buf, p.description());
                buf.writeVarInt(p.group().id());
                buf.writeVarInt(p.cpuPermille());
                buf.writeVarLong(p.memKb());
                buf.writeVarInt(p.diskKbps());
                buf.writeVarInt(p.netKbps());
                buf.writeVarInt(p.gpuPermille());
                SHORT.encode(buf, p.engine());
                buf.writeInt(p.nice());
                buf.writeVarInt(p.role().id());
            },
            buf -> new LiveProcess(buf.readVarInt(), buf.readVarInt(), NAME.decode(buf), NAME.decode(buf),
                    SHORT.decode(buf), NAME.decode(buf), ProcessDef.Group.byId(buf.readVarInt()), buf.readVarInt(),
                    buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), SHORT.decode(buf),
                    buf.readInt(), ProcessDef.Role.byId(buf.readVarInt())));

    public static final StreamCodec<RegistryFriendlyByteBuf, ProcessTablePayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
                buf.writeVarInt(p.offset());
                buf.writeVarInt(p.total());
                Totals.STREAM_CODEC.encode(buf, p.totals());
                buf.writeVarInt(p.askPid());
                buf.writeVarInt(p.rows().size());
                for (final LiveProcess row : p.rows()) {
                    ROW.encode(buf, row);
                }
            },
            buf -> {
                final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                final int offset = buf.readVarInt();
                final int total = buf.readVarInt();
                final Totals totals = Totals.STREAM_CODEC.decode(buf);
                final int ask = buf.readVarInt();
                final int count = Math.max(0, Math.min(PAGE, buf.readVarInt()));
                final List<LiveProcess> rows = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    rows.add(ROW.decode(buf));
                }
                return new ProcessTablePayload(host, offset, total, totals, ask, rows);
            });

    public ProcessTablePayload {
        rows = List.copyOf(rows.size() > PAGE ? rows.subList(0, PAGE) : rows);
    }

    @Override
    public CustomPacketPayload.Type<ProcessTablePayload> type() {
        return TYPE;
    }

    /**
     * The machine's totals, as the headers of Frames' columns say them.
     *
     * @param cpuPermille  the processors' busyness
     * @param memPermille  the memory in use
     * @param diskPermille the disk's busyness
     * @param netKbps      the network's traffic
     * @param gpuPermille  the graphics chip's busyness
     * @param responseHundredthsMs the system disk's average response time, in hundredths of a millisecond
     */
    public record Totals(int cpuPermille, int memPermille, int diskPermille, int netKbps, int gpuPermille,
                         int responseHundredthsMs) {

        /** A machine doing nothing. */
        public static final Totals NONE = new Totals(0, 0, 0, 0, 0, 0);

        public static final StreamCodec<ByteBuf, Totals> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Totals::cpuPermille,
                ByteBufCodecs.VAR_INT, Totals::memPermille,
                ByteBufCodecs.VAR_INT, Totals::diskPermille,
                ByteBufCodecs.VAR_INT, Totals::netKbps,
                ByteBufCodecs.VAR_INT, Totals::gpuPermille,
                ByteBufCodecs.VAR_INT, Totals::responseHundredthsMs,
                Totals::new);
    }
}
