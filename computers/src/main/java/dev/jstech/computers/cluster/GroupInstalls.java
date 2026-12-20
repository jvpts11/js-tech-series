/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.cluster;

import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * A system or a program installed on, updated on or removed from a whole group of servers, or a cluster's nodes, from
 * the network's Mirrors (computers/docs/design/servers-and-racks.md): a system by network boot, each machine taking the
 * image from the Mirror at its cable's speed, a program through its package manager; a few at a time, as many as the
 * manager's card has lanes. Each machine takes as long as a Cluster Management Computer's install takes it; one that
 * cannot take it is passed over. Not saved: an install under way when the world closes is started again by its manager.
 */
@TextHolder
public final class GroupInstalls {

    private static final TextKey INSTALLED = TextKey.of("jsc.cluster.install.done", "%s installed on %s");
    private static final TextKey UPDATED = TextKey.of("jsc.cluster.install.updated", "%s updated on %s");
    private static final TextKey REMOVED = TextKey.of("jsc.cluster.install.removed", "%s removed from %s");
    private static final TextKey FAILED = TextKey.of("jsc.cluster.install.failed", "Could not install %s on %s");
    /** Taking a program off a machine is quick next to writing one: a tenth of an install's time. */
    private static final int REMOVE_SHARE = 10;
    private static final Map<NetworkUuid, List<Run>> RUNS = new HashMap<>();

    private GroupInstalls() {
    }

    /** Moves every install along each tick of its network's dimension, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level) {
                tick(level);
            }
        });
    }

    /**
     * Starts {@code mode} with {@code what} (a system or a program, by id) on the machines {@code hosts} of the group
     * {@code group} in {@code level}, as many at once as {@code lanes}, the image taken from the Mirror {@code from};
     * whether {@code what} is something the Mirrors hand out that {@code mode} can be done with.
     */
    public static synchronized boolean start(final ServerLevel level, final NetworkUuid network, final Mode mode,
                                             final String group, final ResourceLocation what, final String from,
                                             final List<Target> hosts, final int lanes) {
        final OsDef system = OsRegistry.getOs(what);
        final ProgramSpec program = system == null ? OsRegistry.getProgram(what) : null;
        if (system == null && program == null || system != null && mode == Mode.REMOVE || hosts.isEmpty()) {
            return false;
        }
        final String label = system != null ? system.displayName() : program.displayName();
        RUNS.computeIfAbsent(network, n -> new ArrayList<>()).add(new Run(level.dimension(), mode, group, what,
                label.isEmpty() ? what.getPath() : label, from, system != null, new ArrayList<>(hosts),
                Math.max(1, lanes)));
        return true;
    }

    /** The installs under way on {@code network}, as the Images tab shows them. */
    public static synchronized List<Status> on(@Nullable final NetworkUuid network) {
        final List<Status> out = new ArrayList<>();
        for (final Run run : RUNS.getOrDefault(network, List.of())) {
            final List<Machine> machines = new ArrayList<>();
            for (final String name : run.finished) {
                machines.add(new Machine(name, 1000));
            }
            for (final Lane lane : run.lanes) {
                machines.add(new Machine(lane.target.name(), (int) (1000L * lane.done / Math.max(1, lane.of))));
            }
            out.add(new Status(run.mode, run.group, run.label, run.from, run.system, run.done, run.all, run.width,
                    List.copyOf(machines)));
        }
        return out;
    }

    /** The names of the machines a run has in hand right now on {@code network}: being written, not yet done. */
    public static synchronized List<String> busy(@Nullable final NetworkUuid network) {
        final List<String> out = new ArrayList<>();
        for (final Run run : RUNS.getOrDefault(network, List.of())) {
            for (final Lane lane : run.lanes) {
                out.add(lane.target.name());
            }
        }
        return out;
    }

    private static synchronized void tick(final ServerLevel level) {
        for (final Map.Entry<NetworkUuid, List<Run>> entry : RUNS.entrySet()) {
            entry.getValue().removeIf(run -> run.dimension.equals(level.dimension()) && run.step(level,
                    entry.getKey()));
        }
    }

    /** What a run does on each machine. */
    public enum Mode {
        /** Puts it on every machine. */
        INSTALL,
        /** Writes the Mirror's version over the machines that have it already. */
        UPDATE,
        /** Takes a program off the machines that have it. */
        REMOVE
    }

    /** A machine to work on: its name as the group lists it, and a way to reach its system on the server. */
    public record Target(String name, Function<ServerLevel, IOsHost> host) {
    }

    /** A machine of a run, done or in a lane, and how much of it is done, in thousandths. */
    public record Machine(String name, int permille) {
    }

    /**
     * A run under way: what it does, on which group, the name of what it puts, the Mirror it comes from, whether it is
     * a system (by network boot), the machines done and in all, how many at once, and its machines so far.
     */
    public record Status(Mode mode, String group, String label, String from, boolean system, int done, int all,
                         int width, List<Machine> machines) {
    }

    /* A machine in a lane: how far along it is, in ticks of how many. */
    private static final class Lane {

        private final Target target;
        private final int of;
        private int done;

        Lane(final Target target, final int of) {
            this.target = target;
            this.of = of;
        }
    }

    /* One run on one group. */
    private static final class Run {

        private final ResourceKey<Level> dimension;
        private final Mode mode;
        private final String group;
        private final ResourceLocation what;
        private final String label;
        private final String from;
        private final boolean system;
        private final List<Target> waiting;
        private final List<Lane> lanes = new ArrayList<>();
        private final List<String> finished = new ArrayList<>();
        private final int width;
        private final int all;
        private int done;

        Run(final ResourceKey<Level> dimension, final Mode mode, final String group, final ResourceLocation what,
            final String label, final String from, final boolean system, final List<Target> waiting,
            final int width) {
            this.dimension = dimension;
            this.mode = mode;
            this.group = group;
            this.what = what;
            this.label = label;
            this.from = from;
            this.system = system;
            this.waiting = waiting;
            this.width = width;
            this.all = waiting.size();
        }

        /* One tick: lanes filled, each moved on, the finished applied; whether the whole run is over. */
        boolean step(final ServerLevel level, final NetworkUuid network) {
            while (lanes.size() < width && !waiting.isEmpty()) {
                final Target next = waiting.removeFirst();
                final IOsHost host = next.host().apply(level);
                // A machine gone, or one an update or a removal has nothing to do on, is passed over.
                if (host == null || mode != Mode.INSTALL && !has(host)) {
                    done++;
                    continue;
                }
                final int ticks = ClusterManagementComputerBlockEntity.installTicks(host);
                lanes.add(new Lane(next, mode == Mode.REMOVE ? Math.max(1, ticks / REMOVE_SHARE) : ticks));
            }
            for (final Lane lane : List.copyOf(lanes)) {
                lane.done++;
                if (lane.done < lane.of) {
                    continue;
                }
                lanes.remove(lane);
                done++;
                finished.add(lane.target.name());
                final IOsHost host = lane.target.host().apply(level);
                final boolean ok = host != null && apply(host);
                final TextKey said = !ok ? FAILED : switch (mode) {
                    case INSTALL -> INSTALLED;
                    case UPDATE -> UPDATED;
                    case REMOVE -> REMOVED;
                };
                NetworkEvents.record(level, network, ok ? EventLevel.INFO : EventLevel.WARN, null,
                        lane.target.name(), said.with(label, lane.target.name()));
            }
            return waiting.isEmpty() && lanes.isEmpty();
        }

        /* Whether the machine has what the run works with: the system running, or the program installed. */
        private boolean has(final IOsHost host) {
            if (system) {
                return what.equals(host.installedOsId());
            }
            final ComputerConsoleState console = host.console();
            return console != null && console.isInstalled(what.toString());
        }

        /* The system put on the disk and the machine started into it, or the program installed or taken off. */
        private boolean apply(final IOsHost host) {
            if (system) {
                if (mode == Mode.INSTALL && what.equals(host.installedOsId()) || !host.installOs(what)) {
                    return false;
                }
                host.setNeedsPost(true);
                return true;
            }
            final ComputerConsoleState console = host.console();
            if (console == null) {
                return false;
            }
            return switch (mode) {
                case INSTALL -> console.install(what.toString());
                case UPDATE -> console.uninstall(what.toString()) && console.install(what.toString());
                case REMOVE -> console.uninstall(what.toString());
            };
        }
    }
}
