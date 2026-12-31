/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.cluster;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The alerts the Cluster Manager shows (computers/docs/design/servers-and-racks.md). Each is a line of the network's
 * event log, told apart by the words it was written with: a machine's heat, its disk, an install, a job. A network
 * that turns a kind off no longer sees those here, and its log keeps them all the same. What nobody else writes down
 * is written here: a job over, as the queue ends it, a managed server's disk filling up, looked at once a minute, a
 * site turning browsers away and a call answered from another network, each once a day.
 */
@TextHolder
public final class ClusterAlerts {

    private static final TextKey JOB_DONE = TextKey.of("jsc.cluster.alert.job_done", "Job %s finished: %s, %s");
    private static final TextKey JOB_FAILED = TextKey.of("jsc.cluster.alert.job_failed", "Job %s failed: %s, %s");
    private static final TextKey DISK_FILLING = TextKey.of("jsc.cluster.alert.disk_filling",
            "Its system's disk is %s%% full");
    /* The port the site is on, and the address of the first browser it turned away that day. */
    private static final TextKey SITE_FULL = TextKey.of("jsc.cluster.alert.site_full",
            "Its site on port %s answers 503, to %s first: every session its memory holds is taken");
    /* Who called, by its address or its name, and the port it was answered on. */
    private static final TextKey CALLED_IN = TextKey.of("jsc.cluster.alert.called_in",
            "Answered %s on port %s, from another network through BorderLink");
    /*
     * The kind each line is, by the key of its words. A datacenter section's alerts are wrapped in its name, so a
     * line that is of no kind itself is of the kind of what it holds.
     */
    private static final Map<String, String> KINDS = Map.ofEntries(
            Map.entry(NetworkEvents.THERMAL_TRIP.key(), ClusterBook.Alerts.HEAT),
            Map.entry(NetworkEvents.DISKS_CORRUPTED.key(), ClusterBook.Alerts.HEAT),
            Map.entry("jsc.section_alert.rack_hot", ClusterBook.Alerts.HEAT),
            Map.entry("jsc.section_alert.rack_throttled", ClusterBook.Alerts.HEAT),
            Map.entry("jsc.section_alert.disks_full", ClusterBook.Alerts.DISK),
            Map.entry(DISK_FILLING.key(), ClusterBook.Alerts.DISK),
            Map.entry(GroupInstalls.INSTALLED.key(), ClusterBook.Alerts.INSTALL),
            Map.entry(GroupInstalls.UPDATED.key(), ClusterBook.Alerts.INSTALL),
            Map.entry(GroupInstalls.REMOVED.key(), ClusterBook.Alerts.INSTALL),
            Map.entry(GroupInstalls.FAILED.key(), ClusterBook.Alerts.INSTALL),
            Map.entry(GroupInstalls.PASSED_OVER.key(), ClusterBook.Alerts.INSTALL),
            Map.entry(JOB_DONE.key(), ClusterBook.Alerts.JOB),
            Map.entry(JOB_FAILED.key(), ClusterBook.Alerts.JOB),
            Map.entry(SITE_FULL.key(), ClusterBook.Alerts.REFUSED),
            Map.entry(CALLED_IN.key(), ClusterBook.Alerts.CALL));
    /* How often the managed servers' disks are looked at, and how full one is when it is worth a word. */
    private static final int EVERY = 1_200;
    private static final int NEARLY_FULL = 90;
    private static final int FULL = 98;
    private static final long TICKS_A_DAY = 24_000L;

    /* How full each managed server's disk was when last looked at, in how much it matters; none before the first. */
    private static final Map<NodeUuid, EventLevel> DISKS = new HashMap<>();
    /*
     * What was told today of each machine, and which day that is: a site that turns browsers away all day, or a caller
     * that asks something every second, is one line of the log a day.
     */
    private static final Set<Told> TOLD_TODAY = new HashSet<>();
    private static long today = -1L;

    private ClusterAlerts() {
    }

    /** Looks at the managed servers' disks once a minute, from the mod's constructor on. */
    static void listen() {
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % EVERY == 0) {
                for (final NetworkUuid network : ClusterBook.managing(level.getServer())) {
                    if (NetworkLookup.resolveMainframe(level, network) != null) {
                        watchDisks(level, network);
                    }
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            DISKS.clear();
            TOLD_TODAY.clear();
            today = -1L;
        });
    }

    /**
     * Whether a line of the log is an alert for a network that asks for the kinds {@code on}: one of those kinds, or
     * a warning or an error of no kind anybody can turn off.
     */
    public static boolean shows(final NetworkEvent event, final Set<String> on) {
        final String kind = kindOf(event.message());
        return kind == null ? event.level() != EventLevel.INFO : on.contains(kind);
    }

    /**
     * Writes down that {@code job} is over, done or failed, on {@code hub}, or on none when it was taken apart. A big
     * query answers whoever asked it, and a forecast the network runs by itself every few minutes is nobody's to wait
     * for: neither is told.
     */
    public static void over(final ServerLevel level, final NetworkUuid network,
                            @Nullable final HbwInterfaceBlockEntity hub, final SlurryJob job) {
        if (job.kind() == JobKind.IQL || job.kind() == JobKind.WEATHER && job.owner().isEmpty()) {
            return;
        }
        final boolean done = job.state() == JobState.DONE;
        NetworkEvents.record(level, network, done ? EventLevel.INFO : EventLevel.WARN,
                hub == null ? null : hub.nodeUuid(), hub == null ? "" : Supercomputers.name(level, hub),
                (done ? JOB_DONE : JOB_FAILED).with(job.id(), job.kind().name(), SupercomputerTexts.what(job)));
    }

    /**
     * Writes down that the site {@code host} of {@code network} serves on {@code port} turned the browser at
     * {@code from} away, with no room for another session: the first of each day, the rest being its journal's.
     */
    public static void siteFull(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host host,
                                final int port, final String from) {
        if (firstToday(level, new Told(host.node(), ClusterBook.Alerts.REFUSED, "", port))) {
            NetworkEvents.record(DataWires.homeOf(level, network), network, EventLevel.WARN, host.node(),
                    host.hostname(), SITE_FULL.with(port, from));
        }
    }

    /**
     * Writes down that {@code host} of {@code network} answered {@code from}, of another network, on {@code port}: the
     * first call of each caller to each port a day.
     */
    public static void calledIn(final ServerLevel level, final NetworkUuid network, final NetworkHosts.Host host,
                                final int port, final String from) {
        if (firstToday(level, new Told(host.node(), ClusterBook.Alerts.CALL, from, port))) {
            NetworkEvents.record(DataWires.homeOf(level, network), network, EventLevel.INFO, host.node(),
                    host.hostname(), CALLED_IN.with(from, port));
        }
    }

    /** Tells the log of each server {@code network} manages whose disk filled up since it was last looked at. */
    public static void watchDisks(final ServerLevel level, final NetworkUuid network) {
        final Map<String, List<String>> groups = ClusterBook.groups(level.getServer(), network);
        for (final ManagedServers.Reached reached : ManagedServers.reachable(level, network)) {
            final IOsHost os = reached.host().running() ? reached.host().machineHost().orElse(null) : null;
            if (os == null || ManagedServers.groupOf(groups, reached.fqdn(level)) == null) {
                continue;
            }
            final NodeUuid node = reached.host().node();
            final int percent = ManagedServers.diskPercent(os);
            final EventLevel now = percent >= FULL ? EventLevel.ERROR : percent >= NEARLY_FULL ? EventLevel.WARN
                    : EventLevel.INFO;
            final EventLevel before = DISKS.put(node, now);
            // Told once as it fills and once more when full; a world opened again does not tell it over.
            if (now == EventLevel.INFO || before == now || before == EventLevel.ERROR
                    || before == null && toldAlready(level, network, node)) {
                continue;
            }
            NetworkEvents.record(level, network, now, node, reached.host().hostname(), DISK_FILLING.with(percent));
        }
    }

    /* The kind of alert {@code words} are, or that of what is put into them; null for none. */
    @Nullable
    private static String kindOf(final Text words) {
        if (!(words instanceof Text.Translated sentence)) {
            return null;
        }
        final String kind = KINDS.get(sentence.key().key());
        if (kind != null) {
            return kind;
        }
        for (final Text part : sentence.args()) {
            final String held = kindOf(part);
            if (held != null) {
                return held;
            }
        }
        return null;
    }

    private static boolean toldAlready(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        return !NetworkEventLog.of(level).newest(network, level.getGameTime(), event -> node.equals(event.machine())
                && ClusterBook.Alerts.DISK.equals(kindOf(event.message())), 1).isEmpty();
    }

    /* Whether {@code what} is told for the first time today, by the world's own days. */
    private static boolean firstToday(final ServerLevel level, final Told what) {
        final long day = level.getServer().overworld().getDayTime() / TICKS_A_DAY;
        if (day != today) {
            today = day;
            TOLD_TODAY.clear();
        }
        return TOLD_TODAY.add(what);
    }

    /* Something told of a machine: the kind of alert it is, who it was about, empty for nobody, and the port. */
    private record Told(NodeUuid machine, String kind, String who, int port) {
    }
}
