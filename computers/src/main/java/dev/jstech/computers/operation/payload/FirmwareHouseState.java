/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.RegistryFriendlyByteBuf;

/**
 * What a maker's own firmware reads of its machine besides what any firmware does ({@link FirmwareStatePayload}).
 *
 * @param house     whose firmware it is; a PC's says nothing of the rest
 * @param autoBoot  whether the machine starts its system by itself
 * @param security  how strictly a Quince chip starts
 * @param host      the machine's name on its network, which its numbers are worked out from
 * @param failed    whether the machine stands there because its last start came to nothing
 * @param complaint what was wrong with the system it found, when it found one; empty otherwise
 * @param parts     the cells or partitions its cabinet is made of: one, or a Hyperdome's two halves
 * @param bays      how many disks it has room for
 * @param watts     what its parts draw
 * @param starting  the installer or the live system it was told to start instead of its own; empty for its own
 */
public record FirmwareHouseState(FirmwareHouse house, boolean autoBoot, StartupSecurity security, String host,
                                 boolean failed, Text complaint, List<Part> parts, int bays, int watts,
                                 Text starting) {

    /** The state of a machine that starts the system it has. */
    public FirmwareHouseState(final FirmwareHouse house, final boolean autoBoot, final StartupSecurity security,
                              final String host, final boolean failed, final Text complaint, final List<Part> parts,
                              final int bays, final int watts) {
        this(house, autoBoot, security, host, failed, complaint, parts, bays, watts, Text.EMPTY);
    }

    /** What a machine with a PC's firmware has to say of it. */
    public static final FirmwareHouseState NONE = new FirmwareHouseState(FirmwareHouse.PC, true, StartupSecurity.NONE,
            "", false, Text.EMPTY, List.of(), 0, 0);

    private static final int LONGEST_HOST = 64;
    /* A cabinet has two halves at the most. */
    private static final int MOST_PARTS = 2;

    public FirmwareHouseState {
        Objects.requireNonNull(house, "house");
        Objects.requireNonNull(security, "security");
        Objects.requireNonNull(host, "host");
        Objects.requireNonNull(complaint, "complaint");
        Objects.requireNonNull(starting, "starting");
        parts = List.copyOf(parts);
    }

    /**
     * A cell or a partition of the cabinet.
     *
     * @param processors how many processors it holds
     * @param sockets    how many it has room for
     * @param memoryMb   its memory
     * @param modules    how many modules that is in
     */
    public record Part(int processors, int sockets, int memoryMb, int modules) {

        /** Whether it can run anything: it has a processor and memory. */
        public boolean runs() {
            return processors > 0 && memoryMb > 0;
        }
    }

    void write(final RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(house.id());
        if (!house.own()) {
            return;
        }
        buf.writeBoolean(autoBoot);
        buf.writeVarInt(security.id());
        buf.writeUtf(host.length() > LONGEST_HOST ? host.substring(0, LONGEST_HOST) : host, LONGEST_HOST);
        buf.writeBoolean(failed);
        TextCodecs.STREAM_CODEC.encode(buf, complaint);
        final int count = Math.min(parts.size(), MOST_PARTS);
        buf.writeVarInt(count);
        for (final Part part : parts.subList(0, count)) {
            buf.writeVarInt(part.processors());
            buf.writeVarInt(part.sockets());
            buf.writeVarInt(part.memoryMb());
            buf.writeVarInt(part.modules());
        }
        buf.writeVarInt(bays);
        buf.writeVarInt(watts);
        TextCodecs.STREAM_CODEC.encode(buf, starting);
    }

    static FirmwareHouseState read(final RegistryFriendlyByteBuf buf) {
        final FirmwareHouse house = FirmwareHouse.byId(buf.readVarInt());
        if (!house.own()) {
            return NONE;
        }
        final boolean autoBoot = buf.readBoolean();
        final StartupSecurity security = StartupSecurity.byId(buf.readVarInt());
        final String host = buf.readUtf(LONGEST_HOST);
        final boolean failed = buf.readBoolean();
        final Text complaint = TextCodecs.STREAM_CODEC.decode(buf);
        final int count = Math.min(buf.readVarInt(), MOST_PARTS);
        final List<Part> parts = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            parts.add(new Part(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
        }
        return new FirmwareHouseState(house, autoBoot, security, host, failed, complaint, parts, buf.readVarInt(),
                buf.readVarInt(), TextCodecs.STREAM_CODEC.decode(buf));
    }
}
