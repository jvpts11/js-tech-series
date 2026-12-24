/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.helm;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * A Helmsman cluster, kept by its control plane (computers/docs/design/virtual-machines.md): the machines of the
 * network that joined it as nodes, the deployments it keeps running, and what happened to them. A node is ready while
 * its machine answers; when one stops, its pods move to the nodes that do, and the cluster writes it down.
 */
@TextHolder
public final class Helmsman {

    /** The version every node reports. */
    public static final String VERSION = "v1.30";

    private static final String NODES = "helm.nodes";
    private static final String DEPLOYMENTS = "helm.deployments";
    private static final String EVENTS = "helm.events";
    private static final String SEEN = "helm.seen";
    private static final char FIELD = '\u001F';
    private static final int MOST_EVENTS = 12;
    private static final int MOST_NODES = 16;
    private static final int MOST_DEPLOYMENTS = 16;
    /* A node's own share of its processors and memory before any pod, in percent. */
    private static final int BASE_CPU = 8;

    private static final TextKey NOT_CONTROL = TextKey.of("jsc.helm.not_control",
            "This machine is not a cluster's control plane: run helmsman init first.");
    private static final TextKey INITIALISED = TextKey.of("jsc.helm.initialised",
            "Your Helmsman control plane has started on %s.");
    private static final TextKey ALREADY = TextKey.of("jsc.helm.already",
            "error: %s is already a control plane: its nodes stay joined");
    private static final TextKey JOINED = TextKey.of("jsc.helm.joined", "node/%s joined");
    private static final TextKey NODE_EXISTS = TextKey.of("jsc.helm.node_exists", "node \"%s\" already exists");
    private static final TextKey NO_NODE = TextKey.of("jsc.helm.no_node", "nodes \"%s\" not found");
    private static final TextKey NO_MACHINE = TextKey.of("jsc.helm.no_machine",
            "No machine called %s on this network.");
    private static final TextKey NODE_DELETED = TextKey.of("jsc.helm.node_deleted", "node \"%s\" deleted");
    private static final TextKey CONTROL_PLANE_STAYS = TextKey.of("jsc.helm.control_plane_stays",
            "node \"%s\" is the control plane: the cluster is kept on it, so it stays");
    private static final TextKey CREATED = TextKey.of("jsc.helm.created", "deployment.apps/%s created");
    private static final TextKey EXISTS = TextKey.of("jsc.helm.exists", "deployments.apps \"%s\" already exists");
    private static final TextKey NO_DEPLOYMENT = TextKey.of("jsc.helm.no_deployment",
            "deployments.apps \"%s\" not found");
    private static final TextKey NO_IMAGE = TextKey.of("jsc.helm.no_image",
            "image \"%s\" is not on the network registry");
    private static final TextKey BAD_NAME = TextKey.of("jsc.helm.bad_name",
            "invalid name \"%s\": lower case letters, digits and dashes");
    private static final TextKey TOO_MANY = TextKey.of("jsc.helm.too_many", "the cluster keeps at most %s of them");
    private static final TextKey SCALED = TextKey.of("jsc.helm.scaled", "deployment.apps/%s scaled");
    private static final TextKey DELETED = TextKey.of("jsc.helm.deleted", "deployment.apps \"%s\" deleted");
    private static final TextKey EVENT_DOWN = TextKey.of("jsc.helm.event.down", "%s stopped answering");
    private static final TextKey EVENT_BACK = TextKey.of("jsc.helm.event.back", "%s is ready again");
    private static final TextKey EVENT_MOVED = TextKey.of("jsc.helm.event.moved", "%s moved to %s");
    private static final TextKey EVENT_ALL_READY = TextKey.of("jsc.helm.event.all_ready", "%s: %s of %s ready again");
    private static final TextKey EVENT_SCALED = TextKey.of("jsc.helm.event.scaled", "%s scaled to %s");
    private static final TextKey EVENT_CREATED = TextKey.of("jsc.helm.event.created", "%s created, %s pods");
    private static final TextKey EVENT_DELETED = TextKey.of("jsc.helm.event.deleted", "%s deleted");
    private static final TextKey EVENT_JOINED = TextKey.of("jsc.helm.event.joined", "%s joined the cluster");
    /* Each verb but INIT, which makes the control plane the others need. */
    private static final Map<Verb, Function<Ask, Result>> VERBS = Map.of(
            Verb.JOIN, Helmsman::join, Verb.REMOVE_NODE, Helmsman::removeNode, Verb.CREATE, Helmsman::create,
            Verb.SCALE, Helmsman::scale, Verb.DELETE, Helmsman::delete);

    private Helmsman() {
    }

    /** The verbs the control plane answers to. */
    public enum Verb {
        INIT, JOIN, CREATE, SCALE, DELETE, REMOVE_NODE
    }

    /** How an event reads: a node lost, a pod moved, all ready again, or a change asked. */
    public enum EventKind {
        DOWN("down"), MOVED("moved"), READY("ready"), CHANGED("changed");

        private final String id;

        EventKind(final String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }

        static EventKind of(final String id) {
            for (final EventKind kind : values()) {
                if (kind.id.equals(id)) {
                    return kind;
                }
            }
            return CHANGED;
        }
    }

    /**
     * One node as the cluster sees it.
     *
     * @param name         its host name
     * @param ready        whether its machine answers
     * @param controlPlane whether it is the control plane
     * @param cpuPercent   how busy its processors are
     * @param memPercent   how full its memory is
     * @param joinedAt     the tick it joined
     * @param silentSince  the tick it stopped answering, or -1 while it answers
     */
    public record NodeRow(String name, boolean ready, boolean controlPlane, int cpuPercent, int memPercent,
                          long joinedAt, long silentSince) {
    }

    /** One thing that happened, at a tick, of a kind, in words. */
    public record Event(long at, EventKind kind, String words) {
    }

    /** The cluster: its nodes, deployments, pods, what happened, and how busy it is as a whole. */
    public record View(List<NodeRow> nodes, List<HelmPlan.Deployment> deployments, List<HelmPlan.Pod> pods,
                       List<Event> events, int cpuPercent) {

        /** No cluster: a machine that is no control plane. */
        public static final View NONE = new View(List.of(), List.of(), List.of(), List.of(), 0);
    }

    /** What became of a verb. */
    public record Result(boolean ok, Text message) {
    }

    /** Whether {@code machine} is a cluster's control plane. */
    public static boolean controlPlane(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        return settings != null && !settings.lines(NODES).isEmpty();
    }

    /**
     * The cluster {@code machine} keeps, its nodes asked how they stand; a node that stopped or came back since it was
     * last looked at is written into the events, with the pods that moved for it.
     */
    public static View view(final ServerLevel level, final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        if (settings == null || settings.lines(NODES).isEmpty() || !(machine instanceof IComputerTerminalHost term)) {
            return View.NONE;
        }
        final long now = level.getGameTime();
        // Every server of a rack on its own: a node is one of them, whichever the rack's monitor shows.
        final Map<String, NetworkHosts.Host> network = new RemoteComputerService(term, level).computers();
        final List<String> names = new ArrayList<>();
        final Map<String, Long> joined = new HashMap<>();
        for (final String line : settings.lines(NODES)) {
            final String[] parts = line.split(String.valueOf(FIELD), -1);
            names.add(parts[0]);
            joined.put(parts[0], parts.length > 1 ? parse(parts[1]) : now);
        }
        final Map<String, IOsHost> machines = new HashMap<>();
        final Set<String> ready = new HashSet<>();
        for (final String name : names) {
            final NetworkHosts.Host found = network.get(name);
            final IOsHost node = term.hostname().equals(name) ? machine
                    : found == null ? null : found.osHost().orElse(null);
            if (node != null) {
                machines.put(name, node);
                if (node.isRunning()) {
                    ready.add(name);
                }
            }
        }
        final List<HelmPlan.Deployment> deployments = deployments(settings);
        final List<HelmPlan.Pod> pods = HelmPlan.place(deployments, names, ready);
        final Map<String, Long> silent = noteChanges(machine, settings, names, ready, pods, deployments, now);
        final List<NodeRow> nodes = new ArrayList<>();
        int cpuSum = 0;
        for (final String name : names) {
            final IOsHost node = machines.get(name);
            final boolean up = ready.contains(name);
            int cpu = 0;
            int mem = 0;
            if (up && node != null) {
                int podCpu = 0;
                int podMb = 0;
                for (final HelmPlan.Pod pod : pods) {
                    if (name.equals(pod.node())) {
                        final HarborImages.Image image = HarborImages.find(pod.image()).orElse(null);
                        podCpu += image == null ? 5 : image.cpuPermille();
                        podMb += image == null ? Container.DEFAULT_MB : image.useMb();
                    }
                }
                cpu = Math.min(100, BASE_CPU + podCpu / (10 * Math.max(1, node.cpuCores())));
                final int total = Math.max(1, node.ramTotalMb());
                mem = Math.min(100, (node.ramLedger().usedMb() + podMb) * 100 / total);
            }
            cpuSum += cpu;
            // The control plane is the machine that keeps the cluster, wherever it stands among the nodes.
            nodes.add(new NodeRow(name, up, name.equals(term.hostname()), cpu, mem, joined.getOrDefault(name, now),
                    silent.getOrDefault(name, -1L)));
        }
        return new View(nodes, deployments, pods, events(settings), names.isEmpty() ? 0 : cpuSum / names.size());
    }

    /** Does {@code verb}: {@code name} the node or deployment, {@code image} and {@code replicas} a new one's. */
    public static Result act(final ServerLevel level, final IOsHost machine, final Verb verb, final String name,
                             final String image, final int replicas) {
        final ComputerSettings settings = settings(machine);
        if (settings == null || !(machine instanceof IComputerTerminalHost term)) {
            return new Result(false, NOT_CONTROL.text());
        }
        final long now = level.getGameTime();
        // A control plane is made once: init again would drop every node that joined it.
        if (verb == Verb.INIT && controlPlane(machine)) {
            return new Result(false, ALREADY.with(term.hostname()));
        }
        if (verb == Verb.INIT) {
            settings.setLines(NODES, List.of(term.hostname() + FIELD + now));
            machine.setChanged();
            return new Result(true, INITIALISED.with(term.hostname()));
        }
        if (!controlPlane(machine)) {
            return new Result(false, NOT_CONTROL.text());
        }
        return VERBS.get(verb).apply(new Ask(level, machine, term, settings, name, image, replicas, now));
    }

    /* What a verb is asked. */
    private record Ask(ServerLevel level, IOsHost machine, IComputerTerminalHost term, ComputerSettings settings,
                       String name, String image, int replicas, long now) {
    }

    private static Result join(final Ask ask) {
        final List<String> lines = new ArrayList<>(ask.settings().lines(NODES));
        for (final String line : lines) {
            if (line.split(String.valueOf(FIELD), -1)[0].equals(ask.name())) {
                return new Result(false, NODE_EXISTS.with(ask.name()));
            }
        }
        if (lines.size() >= MOST_NODES) {
            return new Result(false, TOO_MANY.with(MOST_NODES));
        }
        // The control plane itself may join again: a cluster from before it was kept in could be left without it.
        final NetworkHosts.Host found = ask.name().equals(ask.term().hostname()) ? null
                : new RemoteComputerService(ask.term(), ask.level()).computers().get(ask.name());
        if (!ask.name().equals(ask.term().hostname()) && (found == null || found.osHost().isEmpty())) {
            return new Result(false, NO_MACHINE.with(ask.name()));
        }
        lines.add(ask.name() + FIELD + ask.now());
        ask.settings().setLines(NODES, lines);
        event(ask.settings(), ask.now(), EventKind.CHANGED, GameText.resolve(EVENT_JOINED.with(ask.name())));
        ask.machine().setChanged();
        return new Result(true, JOINED.with(ask.name()));
    }

    private static Result removeNode(final Ask ask) {
        if (ask.name().equals(ask.term().hostname())) {
            return new Result(false, CONTROL_PLANE_STAYS.with(ask.name()));
        }
        final List<String> lines = new ArrayList<>(ask.settings().lines(NODES));
        final boolean gone = lines.removeIf(line -> line.split(String.valueOf(FIELD), -1)[0].equals(ask.name()));
        if (!gone || lines.isEmpty()) {
            return new Result(false, NO_NODE.with(ask.name()));
        }
        ask.settings().setLines(NODES, lines);
        ask.machine().setChanged();
        return new Result(true, NODE_DELETED.with(ask.name()));
    }

    private static Result create(final Ask ask) {
        if (!Container.validName(ask.name()) || ask.name().contains(".") || ask.name().contains("_")) {
            return new Result(false, BAD_NAME.with(ask.name()));
        }
        final Optional<HarborImages.Image> image = HarborImages.find(ask.image());
        if (image.isEmpty()) {
            return new Result(false, NO_IMAGE.with(ask.image()));
        }
        final List<HelmPlan.Deployment> all = new ArrayList<>(deployments(ask.settings()));
        if (find(all, ask.name()) != null) {
            return new Result(false, EXISTS.with(ask.name()));
        }
        if (all.size() >= MOST_DEPLOYMENTS) {
            return new Result(false, TOO_MANY.with(MOST_DEPLOYMENTS));
        }
        final HelmPlan.Deployment made = new HelmPlan.Deployment(ask.name(), image.get().ref(),
                Math.max(1, ask.replicas()), ask.now());
        all.add(made);
        save(ask.settings(), all);
        event(ask.settings(), ask.now(), EventKind.CHANGED,
                GameText.resolve(EVENT_CREATED.with(ask.name(), made.replicas())));
        ask.machine().setChanged();
        return new Result(true, CREATED.with(ask.name()));
    }

    private static Result scale(final Ask ask) {
        final List<HelmPlan.Deployment> all = new ArrayList<>(deployments(ask.settings()));
        final HelmPlan.Deployment found = find(all, ask.name());
        if (found == null) {
            return new Result(false, NO_DEPLOYMENT.with(ask.name()));
        }
        final HelmPlan.Deployment scaled = found.scaled(ask.replicas());
        all.set(all.indexOf(found), scaled);
        save(ask.settings(), all);
        event(ask.settings(), ask.now(), EventKind.CHANGED,
                GameText.resolve(EVENT_SCALED.with(ask.name(), scaled.replicas())));
        ask.machine().setChanged();
        return new Result(true, SCALED.with(ask.name()));
    }

    private static Result delete(final Ask ask) {
        final List<HelmPlan.Deployment> all = new ArrayList<>(deployments(ask.settings()));
        final HelmPlan.Deployment found = find(all, ask.name());
        if (found == null) {
            return new Result(false, NO_DEPLOYMENT.with(ask.name()));
        }
        all.remove(found);
        save(ask.settings(), all);
        event(ask.settings(), ask.now(), EventKind.CHANGED, GameText.resolve(EVENT_DELETED.with(ask.name())));
        ask.machine().setChanged();
        return new Result(true, DELETED.with(ask.name()));
    }

    /*
     * Compares how the nodes stand with how they stood when last looked at: a node lost or back is an event, and so is
     * each pod that moved for it and each deployment whole again. Returns when each silent node went quiet.
     */
    private static Map<String, Long> noteChanges(final IOsHost machine, final ComputerSettings settings,
                                                 final List<String> names, final Set<String> ready,
                                                 final List<HelmPlan.Pod> pods,
                                                 final List<HelmPlan.Deployment> deployments, final long now) {
        final Map<String, Long> silentSince = new HashMap<>();
        final Map<String, Boolean> was = new HashMap<>();
        for (final String line : settings.lines(SEEN)) {
            final String[] parts = line.split(String.valueOf(FIELD), -1);
            if (parts.length == 3) {
                was.put(parts[0], Boolean.parseBoolean(parts[1]));
                if (!Boolean.parseBoolean(parts[1])) {
                    silentSince.put(parts[0], parse(parts[2]));
                }
            }
        }
        boolean changed = false;
        final List<String> seen = new ArrayList<>();
        for (final String name : names) {
            final boolean up = ready.contains(name);
            final Boolean before = was.get(name);
            if (before != null && before != up) {
                changed = true;
                if (up) {
                    silentSince.remove(name);
                    event(settings, now, EventKind.READY, GameText.resolve(EVENT_BACK.with(name)));
                } else {
                    silentSince.put(name, now);
                    event(settings, now, EventKind.DOWN, GameText.resolve(EVENT_DOWN.with(name)));
                    for (final HelmPlan.Pod pod : pods) {
                        if (name.equals(pod.movedFrom()) && pod.ready()) {
                            event(settings, now, EventKind.MOVED, GameText.resolve(EVENT_MOVED.with(
                                    shortName(pod.name()), pod.node())));
                        }
                    }
                }
            } else if (before == null) {
                changed = true;
            }
            seen.add(name + FIELD + up + FIELD + silentSince.getOrDefault(name, now));
        }
        if (changed) {
            // Whole again only when it was not: a pod that moved off a lost node never left its deployment short.
            final Set<String> readyBefore = new HashSet<>();
            was.forEach((name, answered) -> {
                if (answered) {
                    readyBefore.add(name);
                }
            });
            final List<HelmPlan.Pod> podsBefore = HelmPlan.place(deployments, names, readyBefore);
            for (final HelmPlan.Deployment deployment : deployments) {
                final long running = running(pods, deployment);
                if (!was.isEmpty() && deployment.replicas() > 0 && running == deployment.replicas()
                        && running(podsBefore, deployment) < running) {
                    event(settings, now, EventKind.READY, GameText.resolve(EVENT_ALL_READY.with(
                            deployment.name(), running, deployment.replicas())));
                }
            }
            settings.setLines(SEEN, seen);
            machine.setChanged();
        }
        return silentSince;
    }

    /* How many of {@code pods} run for {@code deployment}. */
    private static long running(final List<HelmPlan.Pod> pods, final HelmPlan.Deployment deployment) {
        return pods.stream().filter(pod -> pod.deployment().equals(deployment.name()) && pod.ready()).count();
    }

    /** A pod's name as an event writes it: its deployment and its own mark. */
    static String shortName(final String pod) {
        final int last = pod.lastIndexOf('-');
        final int first = pod.indexOf('-');
        return first > 0 && last > first ? pod.substring(0, first) + pod.substring(last) : pod;
    }

    private static void event(final ComputerSettings settings, final long at, final EventKind kind,
                              final String words) {
        final List<String> lines = new ArrayList<>(settings.lines(EVENTS));
        lines.add(at + String.valueOf(FIELD) + kind.id() + FIELD + words);
        while (lines.size() > MOST_EVENTS) {
            lines.removeFirst();
        }
        settings.setLines(EVENTS, lines);
    }

    private static List<Event> events(final ComputerSettings settings) {
        final List<Event> out = new ArrayList<>();
        for (final String line : settings.lines(EVENTS)) {
            final String[] parts = line.split(String.valueOf(FIELD), 3);
            if (parts.length == 3) {
                out.add(new Event(parse(parts[0]), EventKind.of(parts[1]), parts[2]));
            }
        }
        return out;
    }

    private static List<HelmPlan.Deployment> deployments(final ComputerSettings settings) {
        final List<HelmPlan.Deployment> out = new ArrayList<>();
        for (final String line : settings.lines(DEPLOYMENTS)) {
            HelmPlan.Deployment.parse(line).ifPresent(out::add);
        }
        return out;
    }

    private static void save(final ComputerSettings settings, final List<HelmPlan.Deployment> all) {
        final List<String> lines = new ArrayList<>();
        for (final HelmPlan.Deployment deployment : all) {
            lines.add(deployment.serialised());
        }
        settings.setLines(DEPLOYMENTS, lines);
    }

    @Nullable
    private static HelmPlan.Deployment find(final List<HelmPlan.Deployment> all, final String name) {
        for (final HelmPlan.Deployment deployment : all) {
            if (deployment.name().equals(name)) {
                return deployment;
            }
        }
        return null;
    }

    private static long parse(final String text) {
        try {
            return Long.parseLong(text);
        } catch (final NumberFormatException e) {
            return 0L;
        }
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }
}
