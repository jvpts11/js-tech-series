/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

/** What one Network Manager's window was last told of its network, put together for its pages, and what is picked. */
final class NetManagerModel {

    private final IHostAddress host;
    @Nullable
    private NetworkManagerPayload network;
    @Nullable
    private NetworkPulsePayload pulse;
    private Map<String, NetworkPulsePayload.Row> rows = Map.of();
    private List<Machine> machines = List.of();
    private List<NetworkPulsePayload.Issue> issues = List.of();
    private List<OperationRecord> running = List.of();
    private List<OperationRecord> logged = List.of();
    private String picked = "";

    private static final int TICKS_A_SECOND = 20;

    NetManagerModel(final IHostAddress host) {
        this.host = host;
    }

    IHostAddress host() {
        return this.host;
    }

    void accept(final NetworkManagerPayload told) {
        this.network = told;
        this.together();
    }

    void accept(final NetworkPulsePayload told) {
        this.pulse = told;
        final Map<String, NetworkPulsePayload.Row> byId = new HashMap<>();
        told.rows().forEach(row -> byId.put(row.id(), row));
        this.rows = byId;
        this.together();
    }

    void running(final List<OperationRecord> operations) {
        this.running = operations;
    }

    void logged(final List<OperationRecord> newestFirst) {
        this.logged = newestFirst;
    }

    @Nullable
    NetworkManagerPayload network() {
        return this.network;
    }

    @Nullable
    NetworkPulsePayload pulse() {
        return this.pulse;
    }

    NetworkPulsePayload.Overview overview() {
        return this.pulse == null ? NetworkPulsePayload.Overview.EMPTY : this.pulse.overview();
    }

    /** What wants a hand, the worst first: what the Mainframe says, and the machines whose link is down. */
    List<NetworkPulsePayload.Issue> issues() {
        return this.issues;
    }

    /** The Operations in flight. */
    List<OperationRecord> running() {
        return this.running;
    }

    /** Those that are over, the newest first. */
    List<OperationRecord> logged() {
        return this.logged;
    }

    /** Every machine of the network, as it lists them. */
    List<Machine> machines() {
        return this.machines;
    }

    @Nullable
    Machine machine(final String id) {
        for (final Machine machine : this.machines) {
            if (machine.id().equals(id)) {
                return machine;
            }
        }
        return null;
    }

    /** The machine called that, by its name or its hostname, or null for none. */
    @Nullable
    Machine named(final String name) {
        for (final Machine machine : this.machines) {
            if (!name.isEmpty() && (machine.name().equalsIgnoreCase(name)
                    || machine.hostname().equalsIgnoreCase(name))) {
                return machine;
            }
        }
        return null;
    }

    /** The machine picked, by its id; empty for none. */
    String picked() {
        return this.picked;
    }

    void pick(final String id) {
        this.picked = id;
    }

    int down() {
        return (int) this.machines.stream().filter(machine -> !machine.up()).count();
    }

    /** The network as its players call it, or by its id where they named it nothing. */
    String networkName() {
        if (this.network == null) {
            return "";
        }
        return this.network.networkName().isEmpty()
                ? GameText.resolve(NetManagerTexts.UNNAMED_NETWORK.with(this.network.networkId()))
                : this.network.networkName();
    }

    /** The era of the network's Mainframe, which its picture is drawn in. */
    String era() {
        for (final Machine machine : this.machines) {
            if (machine.node().kind() == NetworkNodeInfo.KIND_MAINFRAME) {
                return machine.era();
            }
        }
        return HardwareEra.STANDARD.id();
    }

    /** What ran the Operation or asked for it: the machine it was done on, else who asked. */
    static String asker(final OperationRecord operation) {
        return operation.by().isEmpty() ? operation.machine() : operation.by();
    }

    /** How far along an Operation is, in percent. */
    static int percent(final OperationRecord operation) {
        return operation.requested() <= 0L ? 0
                : (int) Math.min(100L, operation.moved() * 100L / operation.requested());
    }

    /** The time of the world's day now, as the desktop's clock reads it. */
    static long dayTime() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0L : mc.level.getDayTime();
    }

    static long gameTime() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0L : mc.level.getGameTime();
    }

    /** The hour and the minute of a time of the world's day: "14:20". */
    static String clock(final long dayTime) {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(dayTime), GameCalendar.minuteOf(dayTime));
    }

    /** How long a machine has been up, in days and hours of the game; empty for one that is not. */
    static String upFor(final long ticks) {
        if (ticks <= 0L) {
            return "";
        }
        final long hours = ticks / GameCalendar.HOUR_TICKS;
        // Past ten days the hours tell nothing any more, and there is no room for them.
        return GameText.resolve(hours >= 240L ? NetManagerTexts.UP_MANY_DAYS.with(hours / 24L)
                : hours >= 24L ? NetManagerTexts.UP_DAYS.with(hours / 24L, hours % 24L)
                : NetManagerTexts.UP_HOURS.with(hours));
    }

    /** An amount of memory: "26 GB". */
    static String bytes(final long value) {
        return UnitFormatter.forCurrentLocale().compact(value, Unit.BYTES);
    }

    /** What something draws: "870 W", "3.1 kW". */
    static String watts(final long value) {
        final UnitFormatter.Scaled scaled = UnitFormatter.forCurrentLocale().si(value);
        return scaled.number() + " " + scaled.prefix() + "W";
    }

    static String seconds(final double ticks) {
        final double seconds = ticks / TICKS_A_SECOND;
        return GameText.resolve(NetManagerTexts.SECONDS.with(seconds >= 10.0 ? Long.toString(Math.round(seconds))
                : String.format(Locale.ROOT, "%.1f", seconds)));
    }

    /* Each machine as the node list tells it, with what is measured of it beside. */
    private void together() {
        if (this.network == null) {
            return;
        }
        final List<Machine> out = new ArrayList<>();
        for (final NetworkNodeInfo node : this.network.nodes()) {
            out.add(new Machine(node, this.rows.get(node.id())));
        }
        this.machines = List.copyOf(out);
        // One whose cable or air lost the network is on none of its lists, so only its node says it.
        final List<NetworkPulsePayload.Issue> wrong = new ArrayList<>(this.pulse == null ? List.of()
                : this.pulse.issues());
        for (final Machine machine : this.machines) {
            if (!machine.node().link().up()) {
                wrong.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.NO_LINK, machine.id(),
                        machine.name(), 0, NetworkPulsePayload.NEVER));
            }
        }
        wrong.sort(Comparator.comparingInt(NetworkPulsePayload.Issue::kind));
        this.issues = List.copyOf(wrong);
    }

    /** A machine: what it is, and how it is, null until that is known or for one that tells nothing of itself. */
    record Machine(NetworkNodeInfo node, @Nullable NetworkPulsePayload.Row row) {

        String id() {
            return this.node.id();
        }

        /** What it is called: the name a player gave it, else its hostname, else its short id. */
        String name() {
            return this.node.name().isEmpty() && !this.hostname().isEmpty() ? this.hostname()
                    : this.node.displayName();
        }

        String hostname() {
            return this.row == null ? "" : this.row.hostname();
        }

        String address() {
            return this.row == null ? "" : this.row.address();
        }

        String era() {
            return this.row == null ? "" : this.row.era();
        }

        boolean up() {
            return this.node.online() && this.node.link().up();
        }

        /** Its processor in use, in percent; -1 for a machine that tells none. */
        int cpu() {
            return this.row == null ? -1 : this.row.cpu();
        }

        int memory() {
            return this.row == null ? -1 : this.row.memory();
        }

        TextKey kindName() {
            return switch (this.node.kind()) {
                case NetworkNodeInfo.KIND_MAINFRAME -> NetManagerTexts.ONE_MAINFRAME;
                case NetworkNodeInfo.KIND_SUBFRAME -> NetManagerTexts.ONE_SUBFRAME;
                case NetworkNodeInfo.KIND_SERVER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE ->
                        NetManagerTexts.ONE_SERVER;
                case NetworkNodeInfo.KIND_CRAFTING -> NetManagerTexts.ONE_CRAFTING;
                case NetworkNodeInfo.KIND_SUPERCOMPUTER -> NetManagerTexts.ONE_SUPERCOMPUTER;
                case NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> NetManagerTexts.ONE_CLUSTER;
                case NetworkNodeInfo.KIND_ACCESS_POINT -> NetManagerTexts.ONE_ACCESS_POINT;
                case NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE, NetworkNodeInfo.KIND_TABLET ->
                        NetManagerTexts.ONE_PORTABLE;
                case NetworkNodeInfo.KIND_WAN_GATEWAY -> NetManagerTexts.ONE_GATEWAY;
                default -> NetManagerTexts.ONE_COMPUTER;
            };
        }
    }
}
