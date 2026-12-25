/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client: everything the Cluster Manager shows. The machine's own state (card, reach,
 * lanes, discs), every cluster the network reaches, the selected cluster in detail (its nodes and,
 * for a supercomputer, its craft queue), the install job in flight, and, for a datacenter, the
 * section's inventory and the computers a move-out can go to. It answers the window of the computer at {@code host}
 * that asked.
 */
public record ClusterManagerStatePayload(IHostAddress host, Head head, List<WireCluster> clusters, Detail detail,
                                         WireJob job, List<NetworkItemEntry> items, List<WireDest> dests)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClusterManagerStatePayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "cluster_manager_state"));

    public static final int MAX_CLUSTERS = 64;
    public static final int MAX_NODES = 64;
    public static final int MAX_QUEUE = 32;
    public static final int MAX_LANES = 16;
    public static final int MAX_ITEMS = 256;
    public static final int MAX_DESTS = 64;
    /** The longest full name or address a destination carries. */
    public static final int MOST_NAME = 253;
    /**
     * The longest name of a cluster, a medium, a job or a lane the state carries, and the longest word of who asked for
     * a craft. Every one of them is cut to it as it is made: a name past its cap throws as it is written, and drops
     * whoever has the manager open each time it asks again.
     */
    public static final int MOST_LABEL = 64;
    public static final int MOST_REQUESTER = 48;

    public static final int KIND_SUPERCOMPUTER = 0;
    public static final int KIND_DATACENTER = 1;
    public static final int KIND_AI = 2;

    /** The machine: whether it can manage at all, how far, how wide, and what discs are in. */
    public record Head(boolean hasCard, int reach, int lanes, String mediumSystem, String mediumProgram, Text status) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Head> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, Head::hasCard,
                ByteBufCodecs.VAR_INT, Head::reach,
                ByteBufCodecs.VAR_INT, Head::lanes,
                ByteBufCodecs.stringUtf8(MOST_LABEL), Head::mediumSystem,
                ByteBufCodecs.stringUtf8(MOST_LABEL), Head::mediumProgram,
                TextCodecs.STREAM_CODEC, Head::status,
                Head::new);

        public Head {
            mediumSystem = TextBounds.clip(mediumSystem, MOST_LABEL);
            mediumProgram = TextBounds.clip(mediumProgram, MOST_LABEL);
        }
    }

    /**
     * One cluster in the list. For a supercomputer {@code a}/{@code b} are crafts in use / budget; for a
     * datacenter they are storage used / total; {@code sub} is the one-line detail under the name.
     */
    public record WireCluster(int kind, int index, String name, boolean online, int nodes, long a, long b,
                              int balance, Text sub, boolean reachable) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireCluster> STREAM_CODEC = StreamCodec.of(
                (buf, c) -> {
                    buf.writeVarInt(c.kind()).writeVarInt(c.index()).writeUtf(c.name(), MOST_LABEL)
                            .writeBoolean(c.online())
                            .writeVarInt(c.nodes()).writeVarLong(c.a()).writeVarLong(c.b()).writeVarInt(c.balance());
                    TextCodecs.STREAM_CODEC.encode(buf, c.sub());
                    buf.writeBoolean(c.reachable());
                },
                buf -> new WireCluster(buf.readVarInt(), buf.readVarInt(), buf.readUtf(MOST_LABEL), buf.readBoolean(),
                        buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt(),
                        TextCodecs.STREAM_CODEC.decode(buf), buf.readBoolean()));

        public WireCluster {
            name = TextBounds.clip(name, MOST_LABEL);
        }
    }

    /** One rack row of the selected cluster. */
    /*
     * What one machine in a cluster is doing right now, in the order the manager checks it: a machine that
     * is not assembled cannot be switched on, one whose bay is off cannot be installed to, and so on.
     */
    /** Seated, but the hardware does not make a working computer. */
    public static final int STATE_INCOMPLETE = 0;
    /** Assembled, but its bay switch is off, so the machine has no power. */
    public static final int STATE_BAY_OFF = 1;
    /** A job is writing this machine at this moment. */
    public static final int STATE_INSTALLING = 2;
    /** A supercomputer node with no coprocessor: it holds a cluster slot but contributes nothing. */
    public static final int STATE_NO_COPROCESSOR = 3;
    /** A supercomputer node whose coprocessor is too weak for the slot it landed in. */
    public static final int STATE_UNDER_RATED = 4;
    /** A supercomputer node past the rated slots: seated and powered, but inert. */
    public static final int STATE_UNSLOTTED = 5;
    /** Running, with no system on its disk yet. */
    public static final int STATE_NO_SYSTEM = 6;
    /** Running its system, doing its job. */
    public static final int STATE_ONLINE = 7;

    public record WireNode(long rackPos, int rackIndex, int row, String name, String osLabel, String programs,
                           int phiModel, boolean bayOn, int slotIndex, int code, long used, long total, int state) {

        /** The longest name and system label a node carries, and the longest list of its programs. */
        public static final int MAX_NAME = 64;
        public static final int MAX_PROGRAMS = 160;

        public static final StreamCodec<RegistryFriendlyByteBuf, WireNode> STREAM_CODEC = StreamCodec.of(
                (buf, n) -> {
                    buf.writeVarLong(n.rackPos()).writeVarInt(n.rackIndex()).writeVarInt(n.row())
                            .writeUtf(n.name(), MAX_NAME).writeUtf(n.osLabel(), MAX_NAME)
                            .writeUtf(n.programs(), MAX_PROGRAMS).writeVarInt(n.phiModel())
                            .writeBoolean(n.bayOn()).writeVarInt(n.slotIndex()).writeVarInt(n.code())
                            .writeVarLong(n.used()).writeVarLong(n.total()).writeVarInt(n.state());
                },
                buf -> new WireNode(buf.readVarLong(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(MAX_NAME),
                        buf.readUtf(MAX_NAME), buf.readUtf(MAX_PROGRAMS), buf.readVarInt(), buf.readBoolean(),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readVarInt()));

        public WireNode {
            // A text past its cap would throw as the state is written and drop the player watching it.
            name = TextBounds.clip(name, MAX_NAME);
            osLabel = TextBounds.clip(osLabel, MAX_NAME);
            programs = TextBounds.clip(programs, MAX_PROGRAMS);
        }
    }

    /** One craft in a supercomputer's queue: what it makes, read in the player's language, and who asked. */
    public record WireCraft(Text label, String requester, int slots, boolean waiting) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireCraft> STREAM_CODEC = StreamCodec.composite(
                TextCodecs.STREAM_CODEC, WireCraft::label,
                ByteBufCodecs.stringUtf8(MOST_REQUESTER), WireCraft::requester,
                ByteBufCodecs.VAR_INT, WireCraft::slots,
                ByteBufCodecs.BOOL, WireCraft::waiting,
                WireCraft::new);

        public WireCraft {
            // A hostname of up to 63 letters with the program that asked after it, or a program's whole class name.
            requester = TextBounds.clip(requester, MOST_REQUESTER);
        }
    }

    /** The selected cluster: which one, its header line, what it holds, and a datacenter section's diagnostics. */
    public record Detail(int kind, int index, String name, Text sub, boolean online, int balance,
                         List<WireNode> nodes, List<WireCraft> queue, WireDiagnostics diagnostics) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Detail> STREAM_CODEC = StreamCodec.of(
                (buf, d) -> {
                    buf.writeVarInt(d.kind()).writeVarInt(d.index()).writeUtf(d.name(), MOST_LABEL);
                    TextCodecs.STREAM_CODEC.encode(buf, d.sub());
                    buf.writeBoolean(d.online()).writeVarInt(d.balance());
                    // Cut to the caps the decoder reads, so a longer list can never put the rest of the buffer
                    // out of step.
                    final List<WireNode> sentNodes = d.nodes().subList(0, Math.min(MAX_NODES, d.nodes().size()));
                    buf.writeVarInt(sentNodes.size());
                    for (final WireNode n : sentNodes) {
                        WireNode.STREAM_CODEC.encode(buf, n);
                    }
                    final List<WireCraft> sentQueue = d.queue().subList(0, Math.min(MAX_QUEUE, d.queue().size()));
                    buf.writeVarInt(sentQueue.size());
                    for (final WireCraft c : sentQueue) {
                        WireCraft.STREAM_CODEC.encode(buf, c);
                    }
                    WireDiagnostics.STREAM_CODEC.encode(buf, d.diagnostics());
                },
                buf -> {
                    final int kind = buf.readVarInt();
                    final int index = buf.readVarInt();
                    final String name = buf.readUtf(MOST_LABEL);
                    final Text sub = TextCodecs.STREAM_CODEC.decode(buf);
                    final boolean online = buf.readBoolean();
                    final int balance = buf.readVarInt();
                    final int n = Math.min(MAX_NODES, buf.readVarInt());
                    final List<WireNode> nodes = new ArrayList<>(n);
                    for (int i = 0; i < n; i++) {
                        nodes.add(WireNode.STREAM_CODEC.decode(buf));
                    }
                    final int q = Math.min(MAX_QUEUE, buf.readVarInt());
                    final List<WireCraft> queue = new ArrayList<>(q);
                    for (int i = 0; i < q; i++) {
                        queue.add(WireCraft.STREAM_CODEC.decode(buf));
                    }
                    return new Detail(kind, index, name, sub, online, balance, nodes, queue,
                            WireDiagnostics.STREAM_CODEC.decode(buf));
                });

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public Detail {
            name = TextBounds.clip(name, MOST_LABEL);
            nodes = List.copyOf(nodes);
            queue = List.copyOf(queue);
        }

        public static Detail none() {
            return new Detail(-1, -1, "", Text.EMPTY, false, 0, List.of(), List.of(), WireDiagnostics.NONE);
        }
    }

    /**
     * A datacenter section's diagnostics: its last minute, its last hour, its alerts and the last time its latency went
     * over twice its base.
     *
     * @param latencyTenths  the last minute's latency, in tenths of a tick; -1 when nothing was answered
     * @param baseTenths     its base latency, in tenths of a tick; 0 with no servers to tell
     * @param throughput     the items a second through it over the last minute
     * @param maxThroughput  the most items a second it can move
     * @param hourLatency    the last hour's latency, a minute to an entry, the oldest first; -1 for no answer
     * @param hourThroughput the last hour's throughput, the same way
     * @param alerts         its alerts standing now
     * @param lastOverAgo    how long ago its latency last stopped being over twice its base, in ticks; -1 for never
     * @param lastOverTicks  how long it was over then, in ticks
     */
    public record WireDiagnostics(int latencyTenths, int baseTenths, int throughput, int maxThroughput,
                                  List<Integer> hourLatency, List<Integer> hourThroughput, List<WireAlert> alerts,
                                  long lastOverAgo, long lastOverTicks) {

        public static final int MAX_MINUTES = 60;
        public static final int MAX_ALERTS = 64;
        public static final WireDiagnostics NONE =
                new WireDiagnostics(-1, 0, 0, 0, List.of(), List.of(), List.of(), -1L, 0L);

        public static final StreamCodec<RegistryFriendlyByteBuf, WireDiagnostics> STREAM_CODEC = StreamCodec.of(
                (buf, d) -> {
                    buf.writeVarInt(d.latencyTenths() + 1).writeVarInt(d.baseTenths()).writeVarInt(d.throughput())
                            .writeVarInt(d.maxThroughput());
                    writeInts(buf, d.hourLatency());
                    writeInts(buf, d.hourThroughput());
                    final List<WireAlert> sent = d.alerts().subList(0, Math.min(MAX_ALERTS, d.alerts().size()));
                    buf.writeVarInt(sent.size());
                    for (final WireAlert alert : sent) {
                        WireAlert.STREAM_CODEC.encode(buf, alert);
                    }
                    buf.writeVarLong(d.lastOverAgo() + 1L).writeVarLong(d.lastOverTicks());
                },
                buf -> {
                    final int latency = buf.readVarInt() - 1;
                    final int base = buf.readVarInt();
                    final int throughput = buf.readVarInt();
                    final int most = buf.readVarInt();
                    final List<Integer> hourLatency = readInts(buf);
                    final List<Integer> hourThroughput = readInts(buf);
                    final int count = Math.min(MAX_ALERTS, buf.readVarInt());
                    final List<WireAlert> alerts = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        alerts.add(WireAlert.STREAM_CODEC.decode(buf));
                    }
                    return new WireDiagnostics(latency, base, throughput, most, hourLatency, hourThroughput, alerts,
                            buf.readVarLong() - 1L, buf.readVarLong());
                });

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public WireDiagnostics {
            hourLatency = List.copyOf(hourLatency);
            hourThroughput = List.copyOf(hourThroughput);
            alerts = List.copyOf(alerts);
        }

        /* A minute's latency may be -1 for no answer, so each value goes one up on the wire to stay unsigned. */
        private static void writeInts(final RegistryFriendlyByteBuf buf, final List<Integer> values) {
            final List<Integer> sent = values.subList(0, Math.min(MAX_MINUTES, values.size()));
            buf.writeVarInt(sent.size());
            for (final int value : sent) {
                buf.writeVarInt(value + 1);
            }
        }

        private static List<Integer> readInts(final RegistryFriendlyByteBuf buf) {
            final int count = Math.min(MAX_MINUTES, buf.readVarInt());
            final List<Integer> out = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                out.add(buf.readVarInt() - 1);
            }
            return out;
        }
    }

    /**
     * One alert standing on a section.
     *
     * @param level    how much it matters, by its id: 0 info, 1 warn, 2 error
     * @param what     what it says
     * @param standing how long it has stood, in ticks
     */
    public record WireAlert(int level, Text what, long standing) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireAlert> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, WireAlert::level,
                TextCodecs.STREAM_CODEC, WireAlert::what,
                ByteBufCodecs.VAR_LONG, WireAlert::standing,
                WireAlert::new);
    }

    /** One node being written by the job. */
    public record WireLane(String name, int permille) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireLane> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MOST_LABEL), WireLane::name,
                ByteBufCodecs.VAR_INT, WireLane::permille,
                WireLane::new);

        public WireLane {
            name = TextBounds.clip(name, MOST_LABEL);
        }
    }

    /** The bulk install in flight, or {@link #none()}. */
    public record WireJob(boolean active, int kind, String label, int clusterKind, int clusterIndex, int done,
                          int skipped, int queued, int total, int elapsedTicks, boolean cancelled, List<WireLane> lanes,
                          Text lastSummary) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireJob> STREAM_CODEC = StreamCodec.of(
                (buf, j) -> {
                    buf.writeBoolean(j.active()).writeVarInt(j.kind()).writeUtf(j.label(), MOST_LABEL)
                            .writeVarInt(j.clusterKind())
                            .writeVarInt(j.clusterIndex()).writeVarInt(j.done()).writeVarInt(j.skipped()).writeVarInt(j.queued())
                            .writeVarInt(j.total()).writeVarInt(j.elapsedTicks()).writeBoolean(j.cancelled());
                    final List<WireLane> sentLanes = j.lanes().subList(0, Math.min(MAX_LANES, j.lanes().size()));
                    buf.writeVarInt(sentLanes.size());
                    for (final WireLane lane : sentLanes) {
                        WireLane.STREAM_CODEC.encode(buf, lane);
                    }
                    TextCodecs.STREAM_CODEC.encode(buf, j.lastSummary());
                },
                buf -> {
                    final boolean active = buf.readBoolean();
                    final int kind = buf.readVarInt();
                    final String label = buf.readUtf(MOST_LABEL);
                    final int clusterKind = buf.readVarInt();
                    final int clusterIndex = buf.readVarInt();
                    final int done = buf.readVarInt();
                    final int skipped = buf.readVarInt();
                    final int queued = buf.readVarInt();
                    final int total = buf.readVarInt();
                    final int elapsed = buf.readVarInt();
                    final boolean cancelled = buf.readBoolean();
                    final int n = Math.min(MAX_LANES, buf.readVarInt());
                    final List<WireLane> lanes = new ArrayList<>(n);
                    for (int i = 0; i < n; i++) {
                        lanes.add(WireLane.STREAM_CODEC.decode(buf));
                    }
                    final Text last = TextCodecs.STREAM_CODEC.decode(buf);
                    return new WireJob(active, kind, label, clusterKind, clusterIndex, done, skipped, queued, total,
                            elapsed, cancelled, lanes, last);
                });

        /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
        public WireJob {
            label = TextBounds.clip(label, MOST_LABEL);
            lanes = List.copyOf(lanes);
        }

        public static WireJob none(final Text lastSummary) {
            return new WireJob(false, 0, "", -1, -1, 0, 0, 0, 0, 0, false, List.of(), lastSummary);
        }
    }

    /**
     * A computer a move-out can go to, by its name or, with none, by its kind; with its full name and its address,
     * which the picker shows under its name (empty when the network knows neither).
     */
    public record WireDest(long pos, Text name, String fqdn, String address) {
        public static final StreamCodec<RegistryFriendlyByteBuf, WireDest> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_LONG, WireDest::pos,
                TextCodecs.STREAM_CODEC, WireDest::name,
                ByteBufCodecs.stringUtf8(MOST_NAME), WireDest::fqdn,
                ByteBufCodecs.stringUtf8(MOST_NAME), WireDest::address,
                WireDest::new);

        public WireDest {
            fqdn = TextBounds.clip(fqdn, MOST_NAME);
            address = TextBounds.clip(address, MOST_NAME);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ClusterManagerStatePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, state) -> {
                        IHostAddress.STREAM_CODEC.encode(buf, state.host);
                        Head.STREAM_CODEC.encode(buf, state.head);
                        WireCluster.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CLUSTERS)).encode(buf, state.clusters);
                        Detail.STREAM_CODEC.encode(buf, state.detail);
                        WireJob.STREAM_CODEC.encode(buf, state.job);
                        NetworkItemEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ITEMS)).encode(buf, state.items);
                        WireDest.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_DESTS)).encode(buf, state.dests);
                    },
                    buf -> new ClusterManagerStatePayload(IHostAddress.STREAM_CODEC.decode(buf),
                            Head.STREAM_CODEC.decode(buf),
                            WireCluster.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_CLUSTERS)).decode(buf),
                            Detail.STREAM_CODEC.decode(buf), WireJob.STREAM_CODEC.decode(buf),
                            NetworkItemEntry.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ITEMS)).decode(buf),
                            WireDest.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_DESTS)).decode(buf)));

    /* Copied on the way in, so what the client is handed cannot change under it after it arrives. */
    public ClusterManagerStatePayload {
        clusters = PayloadCodecs.first(clusters, MAX_CLUSTERS);
        items = PayloadCodecs.first(items, MAX_ITEMS);
        dests = PayloadCodecs.first(dests, MAX_DESTS);
    }

    @Override
    public CustomPacketPayload.Type<ClusterManagerStatePayload> type() {
        return TYPE;
    }
}
