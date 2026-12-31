/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * How a network and its machines are, for the Network Manager: what the first page draws, a row for each machine beside
 * what the node list says of it, what wants somebody's eye, and the last hour of the machine picked.
 *
 * @param hostPos  the Mainframe whose network it is
 * @param overview the network as a whole
 * @param rows     every machine, as many as there are
 * @param issues   what wants a hand, the worst first
 * @param picked   the last hour of the machine asked for; {@link Hour#NONE} for none
 * @param lanes    the queues Operations run on, the fastest first
 * @param services every service of every machine, the ones that run first
 */
public record NetworkPulsePayload(IHostAddress hostPos, Overview overview, List<Row> rows, List<Issue> issues,
                                  Hour picked, List<Lane> lanes, List<Service> services)
        implements CustomPacketPayload {

    /** Not so, for a time something has been so since. */
    public static final long NEVER = -1L;
    public static final Type<NetworkPulsePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(
            JsComputers.MODID, "network_pulse"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NetworkPulsePayload> STREAM_CODEC =
            StreamCodec.of(NetworkPulsePayload::encode, NetworkPulsePayload::decode);

    public NetworkPulsePayload {
        rows = List.copyOf(rows);
        issues = List.copyOf(issues);
        lanes = List.copyOf(lanes);
        services = List.copyOf(services);
    }

    /** The same, told to the computer {@code asker}, which shows the network from where it is. */
    public NetworkPulsePayload told(final IHostAddress asker) {
        return new NetworkPulsePayload(asker, overview, rows, issues, picked, lanes, services);
    }

    @Override
    public Type<NetworkPulsePayload> type() {
        return TYPE;
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final NetworkPulsePayload payload) {
        IHostAddress.STREAM_CODEC.encode(buf, payload.hostPos);
        payload.overview.write(buf);
        buf.writeVarInt(payload.rows.size());
        payload.rows.forEach(row -> row.write(buf));
        buf.writeVarInt(payload.issues.size());
        payload.issues.forEach(issue -> issue.write(buf));
        payload.picked.write(buf);
        buf.writeVarInt(payload.lanes.size());
        payload.lanes.forEach(lane -> lane.write(buf));
        buf.writeVarInt(payload.services.size());
        payload.services.forEach(service -> service.write(buf));
    }

    private static NetworkPulsePayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final Overview overview = Overview.read(buf);
        final int rowCount = buf.readVarInt();
        final List<Row> rows = new ArrayList<>();
        for (int i = 0; i < rowCount; i++) {
            rows.add(Row.read(buf));
        }
        final int issueCount = buf.readVarInt();
        final List<Issue> issues = new ArrayList<>();
        for (int i = 0; i < issueCount; i++) {
            issues.add(Issue.read(buf));
        }
        final Hour picked = Hour.read(buf);
        final int laneCount = buf.readVarInt();
        final List<Lane> lanes = new ArrayList<>();
        for (int i = 0; i < laneCount; i++) {
            lanes.add(Lane.read(buf));
        }
        final int serviceCount = buf.readVarInt();
        final List<Service> services = new ArrayList<>();
        for (int i = 0; i < serviceCount; i++) {
            services.add(Service.read(buf));
        }
        return new NetworkPulsePayload(host, overview, rows, issues, picked, lanes, services);
    }

    /**
     * A queue Operations run on.
     *
     * @param number    0 for the processor's, a graphics card's number, -1 for one a Subframe lends
     * @param item      what runs it, by its item's id; empty for a Subframe's
     * @param speed     how fast it runs, in items a tick
     * @param operation the Operation on it, by its id as the Operations have it; empty for a free queue
     */
    public record Lane(int number, String item, long speed, String operation) {

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(this.number + 1);
            buf.writeUtf(this.item);
            buf.writeVarLong(this.speed);
            buf.writeUtf(this.operation);
        }

        private static Lane read(final RegistryFriendlyByteBuf buf) {
            return new Lane(buf.readVarInt() - 1, buf.readUtf(), buf.readVarLong(), buf.readUtf());
        }
    }

    /**
     * A service on one of the network's machines.
     *
     * @param program what it is, by its program's id, or the name of a service somebody wrote
     * @param name    what it is called
     * @param node    the machine it is on, by its short id
     * @param machine that machine's name
     * @param port    the port it answers at, 0 for one that opens none
     * @param running whether it runs
     */
    public record Service(String program, String name, String node, String machine, int port, boolean running) {

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(this.program);
            buf.writeUtf(this.name);
            buf.writeUtf(this.node);
            buf.writeUtf(this.machine);
            buf.writeVarInt(this.port);
            buf.writeBoolean(this.running);
        }

        private static Service read(final RegistryFriendlyByteBuf buf) {
            return new Service(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarInt(),
                    buf.readBoolean());
        }
    }

    /**
     * The network as a whole. Each history is a value a second over the last game hour, oldest first.
     *
     * @param capacity      what the Mainframe can orchestrate, in items a tick
     * @param storageUsed   the weight kept on the network's servers, in items
     * @param storageTotal  the weight they can keep
     * @param items         the part of what is kept that is items
     * @param fluids        the part of it that is fluids and gases
     * @param orchestration the share of the capacity in use, in percent
     * @param watts         what its machines drew
     * @param itemFlow      the items that crossed it, in items a tick
     * @param craftFlow     what its crafts made
     * @param fileFlow      the files that crossed it, by their weight in items
     */
    public record Overview(long capacity, long storageUsed, long storageTotal, long items, long fluids,
                           int[] orchestration, int[] watts, int[] itemFlow, int[] craftFlow, int[] fileFlow) {

        public static final Overview EMPTY = new Overview(0L, 0L, 0L, 0L, 0L, new int[0], new int[0], new int[0],
                new int[0], new int[0]);

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeVarLong(this.capacity);
            buf.writeVarLong(this.storageUsed);
            buf.writeVarLong(this.storageTotal);
            buf.writeVarLong(this.items);
            buf.writeVarLong(this.fluids);
            buf.writeVarIntArray(this.orchestration);
            buf.writeVarIntArray(this.watts);
            buf.writeVarIntArray(this.itemFlow);
            buf.writeVarIntArray(this.craftFlow);
            buf.writeVarIntArray(this.fileFlow);
        }

        private static Overview read(final RegistryFriendlyByteBuf buf) {
            return new Overview(buf.readVarLong(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarLong(), buf.readVarIntArray(), buf.readVarIntArray(), buf.readVarIntArray(),
                    buf.readVarIntArray(), buf.readVarIntArray());
        }
    }

    /**
     * What a machine's row says besides what the node list does.
     *
     * @param id        its short id, as the node list has it
     * @param hostname  what the network calls it, empty for one with no hostname
     * @param address   its address, empty for none
     * @param era       its era's id, which gives it its picture
     * @param cpu       its processor in use, in percent; -1 for a machine with none to tell
     * @param memory    its memory in use, in percent; -1 for the same
     * @param traffic   what goes through it, in items a tick
     * @param downSince the time of the world's day it went down at, or {@link #NEVER}
     * @param runs      the name of the first service it runs, empty for none
     * @param rack      the cabinet it is in, by its name or its place, empty for a machine of its own
     * @param place     its place in the cabinet, from 1; 0 for a machine of its own
     */
    public record Row(String id, String hostname, String address, String era, int cpu, int memory, int traffic,
                      long downSince, String runs, String rack, int place) {

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(this.id);
            buf.writeUtf(this.hostname);
            buf.writeUtf(this.address);
            buf.writeUtf(this.era);
            buf.writeVarInt(this.cpu + 1);
            buf.writeVarInt(this.memory + 1);
            buf.writeVarInt(this.traffic);
            buf.writeVarLong(this.downSince + 1);
            buf.writeUtf(this.runs);
            buf.writeUtf(this.rack);
            buf.writeVarInt(this.place);
        }

        private static Row read(final RegistryFriendlyByteBuf buf) {
            return new Row(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readVarInt() - 1,
                    buf.readVarInt() - 1, buf.readVarInt(), buf.readVarLong() - 1, buf.readUtf(), buf.readUtf(),
                    buf.readVarInt());
        }
    }

    /**
     * Something that wants a hand.
     *
     * @param kind  one of this record's kinds
     * @param node  the machine it is of, by its short id; empty for none
     * @param name  what it is of, as people call it: a machine, or a certificate's name
     * @param value a share in percent, or days left, as the kind says
     * @param since since when: a time of the world's day for a machine down, ticks for one busy; {@link #NEVER} unknown
     */
    public record Issue(byte kind, String node, String name, int value, long since) {

        /** A machine that is off or does not answer. */
        public static final byte DOWN = 0;
        /** A machine that is off because its power supply failed: it stays off until another is put in. */
        public static final byte SUPPLY_FAILED = 1;
        /** A machine whose cable or air lost the network. */
        public static final byte NO_LINK = 2;
        /** A server with no system on it, which keeps nothing for the network. */
        public static final byte NO_SYSTEM = 3;
        /** Two machines that go by one hostname. */
        public static final byte SAME_NAME = 4;
        /** The network's servers are nearly full; its value is how full, in percent. */
        public static final byte STORAGE_FULL = 5;
        /** A machine whose processor has been full a while; its value is how full, in percent. */
        public static final byte BUSY = 6;
        /** A certificate that ran out, or does in a few days; its value is how many. */
        public static final byte CERTIFICATE = 7;

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeByte(this.kind);
            buf.writeUtf(this.node);
            buf.writeUtf(this.name);
            buf.writeVarInt(this.value);
            buf.writeVarLong(this.since + 1);
        }

        private static Issue read(final RegistryFriendlyByteBuf buf) {
            return new Issue(buf.readByte(), buf.readUtf(), buf.readUtf(), buf.readVarInt(), buf.readVarLong() - 1);
        }
    }

    /**
     * A machine's last game hour, a value a second, oldest first.
     *
     * @param id      the machine
     * @param cpu     its processor in use, in percent
     * @param memory  its memory in use, in percent
     * @param traffic what went through it, in items a tick
     */
    public record Hour(String id, int[] cpu, int[] memory, int[] traffic) {

        public static final Hour NONE = new Hour("", new int[0], new int[0], new int[0]);

        private void write(final RegistryFriendlyByteBuf buf) {
            buf.writeUtf(this.id);
            buf.writeVarIntArray(this.cpu);
            buf.writeVarIntArray(this.memory);
            buf.writeVarIntArray(this.traffic);
        }

        private static Hour read(final RegistryFriendlyByteBuf buf) {
            return new Hour(buf.readUtf(), buf.readVarIntArray(), buf.readVarIntArray(), buf.readVarIntArray());
        }
    }
}
