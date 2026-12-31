/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A server's virtual machines for its manager window: the hypervisor and the host, what the host keeps and what is
 * free, each guest with how busy it is now, and what the last command came to.
 *
 * @param hostPos    the server
 * @param hypervisor the hypervisor's name, empty when the server runs none
 * @param host       the server's name
 * @param hostCores  every core of the server
 * @param hostMb     the server's memory
 * @param keptCores  what the host keeps of its cores
 * @param keptMb     what the host keeps of its memory
 * @param freeCores  the cores left to give
 * @param freeMb     the memory left to give
 * @param overhead   what each guest pays of its processors to run, in percent
 * @param rows       the guests
 * @param said       what the last command came to, empty for none
 * @param saidOk     whether it was done
 */
public record VmTablePayload(IHostAddress hostPos, String hypervisor, String host, int hostCores, int hostMb,
                             int keptCores, int keptMb, int freeCores, int freeMb, int overhead, List<Row> rows,
                             Text said, boolean saidOk) implements CustomPacketPayload {

    /** The most guests one table carries, as many as a server holds, and the global zone. */
    public static final int MAX_ROWS = 17;
    /** The name a table of a Solarix server's zones goes under, in place of a hypervisor's. */
    public static final String ZONES = "zones";
    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<VmTablePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "vm_table"));

    public static final StreamCodec<RegistryFriendlyByteBuf, VmTablePayload> STREAM_CODEC =
            StreamCodec.of(VmTablePayload::write, VmTablePayload::read);

    public VmTablePayload {
        rows = List.copyOf(rows.subList(0, Math.min(rows.size(), MAX_ROWS)));
        said = said == null ? Text.EMPTY : said;
    }

    @Override
    public CustomPacketPayload.Type<VmTablePayload> type() {
        return TYPE;
    }

    /**
     * One guest as the manager lists it.
     *
     * @param name       its name
     * @param number     its number on the host
     * @param system     the system it runs, as a person reads it
     * @param vcpus      its cores
     * @param memoryMb   its memory
     * @param running    whether it runs
     * @param cpuPercent how busy it is now, of its own cores
     * @param upTicks    how long ago it was started, in ticks; 0 for one that is off, and for a zone
     */
    public record Row(String name, int number, String system, int vcpus, int memoryMb, boolean running,
                      int cpuPercent, long upTicks) {

        /** A zone's row, whose table says nothing of when it was booted. */
        public Row(final String name, final int number, final String system, final int vcpus, final int memoryMb,
                   final boolean running, final int cpuPercent) {
            this(name, number, system, vcpus, memoryMb, running, cpuPercent, 0L);
        }
    }

    private static void write(final RegistryFriendlyByteBuf buf, final VmTablePayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        // Cut to what the other side reads: a longer name would fail the write and drop the player.
        buf.writeUtf(TextBounds.clip(p.hypervisor(), TEXT_MAX), TEXT_MAX);
        buf.writeUtf(TextBounds.clip(p.host(), TEXT_MAX), TEXT_MAX);
        buf.writeVarInt(p.hostCores());
        buf.writeVarInt(p.hostMb());
        buf.writeVarInt(p.keptCores());
        buf.writeVarInt(p.keptMb());
        buf.writeVarInt(p.freeCores());
        buf.writeVarInt(p.freeMb());
        buf.writeVarInt(p.overhead());
        buf.writeVarInt(p.rows().size());
        for (final Row row : p.rows()) {
            buf.writeUtf(TextBounds.clip(row.name(), TEXT_MAX), TEXT_MAX);
            buf.writeVarInt(row.number());
            buf.writeUtf(TextBounds.clip(row.system(), TEXT_MAX), TEXT_MAX);
            buf.writeVarInt(row.vcpus());
            buf.writeVarInt(row.memoryMb());
            buf.writeBoolean(row.running());
            buf.writeVarInt(row.cpuPercent());
            buf.writeVarLong(row.upTicks());
        }
        TextCodecs.STREAM_CODEC.encode(buf, p.said());
        buf.writeBoolean(p.saidOk());
    }

    private static VmTablePayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final String hypervisor = buf.readUtf(TEXT_MAX);
        final String host = buf.readUtf(TEXT_MAX);
        final int hostCores = buf.readVarInt();
        final int hostMb = buf.readVarInt();
        final int keptCores = buf.readVarInt();
        final int keptMb = buf.readVarInt();
        final int freeCores = buf.readVarInt();
        final int freeMb = buf.readVarInt();
        final int overhead = buf.readVarInt();
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX_ROWS));
        final List<Row> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            rows.add(new Row(buf.readUtf(TEXT_MAX), buf.readVarInt(), buf.readUtf(TEXT_MAX), buf.readVarInt(),
                    buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), buf.readVarLong()));
        }
        final Text said = TextCodecs.STREAM_CODEC.decode(buf);
        return new VmTablePayload(hostPos, hypervisor, host, hostCores, hostMb, keptCores, keptMb, freeCores, freeMb,
                overhead, rows, said, buf.readBoolean());
    }
}
