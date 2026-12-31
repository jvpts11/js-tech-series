/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.cluster;

import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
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
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * A system or a program installed on, updated on or removed from a whole group of servers, or a cluster's nodes, from
 * the network's Mirrors (computers/docs/design/servers-and-racks.md): a system by network boot, each machine taking the
 * image from the Mirror at its cable's speed, a program through its package manager; a few at a time, as many as the
 * manager's card has lanes. Each machine takes as long as a Cluster Management Computer's install takes it, and is
 * held to what its own installers ask of it; one that cannot take it is passed over, the network's log saying why. Not
 * saved: an install under way when the world closes is started again by its manager.
 */
@TextHolder
public final class GroupInstalls {

    /* What the network's log says of each machine: the Cluster Manager's alerts know an install by these. */
    static final TextKey INSTALLED = TextKey.of("jsc.cluster.install.done", "%s installed on %s");
    static final TextKey UPDATED = TextKey.of("jsc.cluster.install.updated", "%s updated on %s");
    static final TextKey REMOVED = TextKey.of("jsc.cluster.install.removed", "%s removed from %s");
    static final TextKey FAILED = TextKey.of("jsc.cluster.install.failed", "Could not install %s on %s");
    static final TextKey PASSED_OVER = TextKey.of("jsc.cluster.install.passed_over", "%s passed over on %s: %s");
    private static final TextKey SWITCHED_OFF = TextKey.of("jsc.cluster.install.switched_off", "it is switched off");
    private static final TextKey NO_SYSTEM = TextKey.of("jsc.cluster.install.no_system", "it has no system");
    private static final TextKey OTHER_PROCESSOR = TextKey.of("jsc.cluster.install.other_processor",
            "the system is built for another processor");
    private static final TextKey REQUIREMENTS = TextKey.of("jsc.cluster.install.requirements",
            "it does not meet the program's requirements");
    private static final TextKey TOO_OLD = TextKey.of("jsc.cluster.install.too_old", "it is too old for the program");
    /** Taking a program off a machine is quick next to writing one: a tenth of an install's time. */
    private static final int REMOVE_SHARE = 10;
    private static final Map<NetworkUuid, List<Run>> RUNS = new HashMap<>();

    private GroupInstalls() {
    }

    /**
     * Moves every install along each tick of its network's dimension, once, from the mod's constructor; those under
     * way end with the server, so none goes on in the next world opened.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level) {
                tick(level);
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> forgetAll());
    }

    /**
     * Starts {@code mode} with {@code what} (a system or a program, by id) on the machines {@code hosts} of the group
     * {@code group} in {@code level}, as many at once as {@code lanes}, the image taken from the Mirror {@code from};
     * whether {@code what} is something the Mirrors hand out that {@code mode} can be done with. Refused while a run
     * with the same system or program is under way on the group: two would race for the same machines.
     */
    public static synchronized boolean start(final ServerLevel level, final NetworkUuid network, final Mode mode,
                                             final String group, final ResourceLocation what, final String from,
                                             final List<Target> hosts, final int lanes) {
        final OsDef system = OsRegistry.getOs(what);
        final ProgramSpec program = system == null ? OsRegistry.getProgram(what) : null;
        if (system == null && program == null || system != null && mode == Mode.REMOVE || hosts.isEmpty()) {
            return false;
        }
        for (final Run run : RUNS.getOrDefault(network, List.of())) {
            if (run.group.equals(group) && run.what.equals(what)) {
                return false;
            }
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

    private static synchronized void forgetAll() {
        RUNS.clear();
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
                // A machine gone, or one there is nothing to do on, is passed over: an install where it is already.
                if (host == null || has(host) == (mode == Mode.INSTALL)) {
                    done++;
                    continue;
                }
                final Text refused = refusal(host);
                if (refused != null) {
                    done++;
                    record(level, network, EventLevel.WARN, host, next.name(),
                            PASSED_OVER.with(label, next.name(), refused));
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
                // Looked at again now that it is written: it may have been switched off or filled up meanwhile.
                final boolean ok = host != null && refusal(host) == null && apply(level, host);
                final TextKey said = !ok ? FAILED : switch (mode) {
                    case INSTALL -> INSTALLED;
                    case UPDATE -> UPDATED;
                    case REMOVE -> REMOVED;
                };
                record(level, network, ok ? EventLevel.INFO : EventLevel.WARN, host, lane.target.name(),
                        said.with(label, lane.target.name()));
            }
            return waiting.isEmpty() && lanes.isEmpty();
        }

        /*
         * Told of the machine itself, by its own name: the log names no machine for a line of the whole network. A
         * machine gone meanwhile has no node to name it by, and what is said names it.
         */
        private static void record(final ServerLevel level, final NetworkUuid network, final EventLevel what,
                                   @Nullable final IOsHost host, final String name, final Text words) {
            NetworkEvents.record(level, network, what, host == null ? null : host.nodeUuid(),
                    ManagedServers.shortName(name), words);
        }

        /* Whether the machine has what the run works with: the system running, or the program installed. */
        private boolean has(final IOsHost host) {
            if (system) {
                return what.equals(host.installedOsId());
            }
            final ComputerConsoleState console = host.console();
            return console != null && console.isInstalled(what.toString());
        }

        /*
         * Why the machine is passed over, or null when it takes what the run does: it has to be on, and an install is
         * held to what the machine's own installer asks, its processor, its system, its kind, its era and its room.
         */
        @Nullable
        private Text refusal(final IOsHost host) {
            if (!host.isRunning()) {
                return SWITCHED_OFF.text();
            }
            if (mode != Mode.INSTALL || has(host)) {
                return null;
            }
            if (system) {
                final OsDef wanted = OsRegistry.getOs(what);
                return wanted == null || host.runsSystem(wanted) ? null : OTHER_PROCESSOR.text();
            }
            final ProgramSpec program = OsRegistry.getProgram(what);
            if (program == null || host.installedOsId() == null || host.console() == null) {
                return NO_SYSTEM.text();
            }
            final HostScope madeFor = program.hostScope();
            if (madeFor.refusal() != null && !madeFor.admits(host.machine())) {
                return madeFor.refusal().with(program.commandName());
            }
            if (!OsRegistry.canInstallProgram(host.installedOsId(), what, host.maxCpuMhz(), host.totalVramMb(),
                    host.systemDiskFreeMb())) {
                return REQUIREMENTS.text();
            }
            final Era era = host.displayEra();
            return program.minEra() == HardwareEra.VINTAGE
                    || era != null && OsGating.canInstall(program.minEra(), era) ? null : TOO_OLD.text();
        }

        /* The system put on the disk and the machine started into it, or the program installed or taken off. */
        private boolean apply(final ServerLevel level, final IOsHost host) {
            // Put there by somebody else while it was being written: it has what was asked for.
            if (mode == Mode.INSTALL && has(host)) {
                return true;
            }
            if (system) {
                if (!host.installOs(what)) {
                    return false;
                }
                host.setNeedsPost(true);
                return true;
            }
            final ComputerConsoleState console = host.console();
            if (console == null) {
                return false;
            }
            final boolean changed = switch (mode) {
                case INSTALL -> console.installNew(what.toString());
                case UPDATE -> console.uninstall(what.toString()) && console.install(what.toString());
                case REMOVE -> console.uninstall(what.toString());
            };
            if (changed) {
                if (mode == Mode.REMOVE) {
                    // A program taken off the machine has no window left on it, as when it is taken off at its desktop.
                    WindowKills.endProgram(host, level, what);
                }
                host.setChanged();
            }
            return changed;
        }
    }
}
