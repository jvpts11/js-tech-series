/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * A Rotational Scanner's own state, which names nothing of Create's (computers/docs/design/implementation.md,
 * "Create"): a peripheral of a computer, joined by the peripheral cable and found by its name, standing in a kinetic
 * network by its shaft as one of Create's gauges does, that reads that whole network, and only it, with no reach in the
 * air: every block, its speed, the stress it asks or the capacity it gives, and where it stands; and the state of the
 * machines of Create's in it that process (what they hold and how far they are). Its block entity is Create's kind and
 * fills its scan; the scan feeds its screen and the {@code create_kinetics} and {@code create_machines} tables.
 */
@TextHolder
public final class RotationalScanner {

    private final NamedPeripheral peripheral;
    /* Its last scan, worked out on the server every so often: what its screen and its computer's tables read. */
    private Scan scan = Scan.EMPTY;

    /** How often it scans its network, in ticks. */
    public static final int SCAN_EVERY = 20;
    /** The most blocks a scan keeps, so a sprawling network never floods its screen or its tables. */
    public static final int MOST_MEMBERS = 512;

    /** What a scanner with no name of its own answers to. */
    public static final TextKey DEFAULT_NAME = TextKey.of("jsc.rotational_scanner.default_name",
            "Rotational Scanner");

    public RotationalScanner(final BlockEntityFields fields, final BlockEntity self) {
        this.peripheral = new NamedPeripheral(fields, self, DEFAULT_NAME, RotationalScanner::peripheralOf);
    }

    /** The Rotational Scanner whose block entity {@code there} is, or null for any other. */
    public static @Nullable RotationalScanner of(final BlockEntity there) {
        return there instanceof Holder holder ? holder.scanner() : null;
    }

    private static @Nullable NamedPeripheral peripheralOf(final BlockEntity there) {
        final RotationalScanner scanner = of(there);
        return scanner == null ? null : scanner.peripheral();
    }

    /** Its link to its computer and its name. */
    public NamedPeripheral peripheral() {
        return peripheral;
    }

    /** Its last scan; nothing while its computer does not power it. */
    public Scan scan() {
        return peripheral.live() ? scan : Scan.EMPTY;
    }

    /** Keeps what its block entity just read of its network. */
    public void scanned(final Scan read) {
        this.scan = read;
    }

    /**
     * The letter its screen marks a block of the kind {@code blockId} with: M a motor or other source, G a gearbox, P a
     * press, X a mixer, F a fan, B a belt, S a shaft, C a cogwheel; any other by the first letter of its name.
     */
    public static char markOf(final String blockId, final boolean source) {
        final String path = blockId.substring(blockId.indexOf(':') + 1).toLowerCase(Locale.ROOT);
        if (source || path.contains("motor") || path.contains("engine") || path.contains("water_wheel")
                || path.contains("windmill")) {
            return 'M';
        }
        final String[][] marks = {{"gearbox", "G"}, {"press", "P"}, {"mixer", "X"}, {"fan", "F"}, {"belt", "B"},
                {"cogwheel", "C"}, {"shaft", "S"}};
        for (final String[] mark : marks) {
            if (path.contains(mark[0])) {
                return mark[1].charAt(0);
            }
        }
        final String word = path.contains("_") ? path.substring(path.lastIndexOf('_') + 1) : path;
        return word.isEmpty() ? '?' : Character.toUpperCase(word.charAt(0));
    }

    /**
     * A block of the network: its name, the letter its screen marks it with, where it stands, the speed it turns at in
     * RPM, the stress it asks in su, the capacity it gives in su, and whether it is a source.
     */
    public record Member(String block, char mark, BlockPos pos, int speed, long stress, long capacity,
                         boolean source) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Member> STREAM_CODEC = StreamCodec.of(
                (buf, member) -> {
                    buf.writeUtf(member.block);
                    buf.writeChar(member.mark);
                    buf.writeBlockPos(member.pos);
                    buf.writeVarInt(member.speed);
                    buf.writeVarLong(member.stress);
                    buf.writeVarLong(member.capacity);
                    buf.writeBoolean(member.source);
                },
                buf -> new Member(buf.readUtf(), buf.readChar(), buf.readBlockPos(), buf.readVarInt(),
                        buf.readVarLong(), buf.readVarLong(), buf.readBoolean()));
    }

    /**
     * A machine of the network that processes: its name, where it stands, what it is doing ({@code running},
     * {@code idle}), how far along it is from 0 to 100, and what it holds, written out.
     */
    public record Machine(String block, BlockPos pos, String state, int progress, String holds) {
    }

    /**
     * What it read of its network: the speed its shaft turns at in RPM, the stress the network carries and the
     * capacity it has, in su, whether it is overstressed, its blocks and its machines. {@code at} is the game time it
     * was read at.
     */
    public record Scan(int rpm, long stress, long capacity, boolean overstressed, List<Member> members,
                       List<Machine> machines, long at) {

        /** No scan: a scanner with no network, or not powered. */
        public static final Scan EMPTY = new Scan(0, 0, 0, false, List.of(), List.of(), 0);

        /** What its screen is sent: the totals and the blocks, the machines being the tables' only. */
        public static final StreamCodec<RegistryFriendlyByteBuf, Scan> STREAM_CODEC = StreamCodec.of(
                (buf, scan) -> {
                    buf.writeVarInt(scan.rpm);
                    buf.writeVarLong(scan.stress);
                    buf.writeVarLong(scan.capacity);
                    buf.writeBoolean(scan.overstressed);
                    Member.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_MEMBERS)).encode(buf, scan.members);
                    buf.writeVarLong(scan.at);
                },
                buf -> new Scan(buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readBoolean(),
                        Member.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_MEMBERS)).decode(buf), List.of(),
                        buf.readVarLong()));

        public Scan {
            members = List.copyOf(members);
            machines = List.copyOf(machines);
        }
    }

    /** A block entity that is a Rotational Scanner. */
    public interface Holder {

        /** Its state. */
        RotationalScanner scanner();
    }
}
