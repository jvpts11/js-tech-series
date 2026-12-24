/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.cluster.GroupInstalls;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.hardware.ClusterInterfaceCardSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.operation.payload.cluster.ClusterManagerPayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * What the computer answers the Cluster Manager's tabs (computers/docs/design/servers-and-racks.md): Slurry's queue and
 * what is done to a job; the groups of servers its managers made, any server of the network or of a federated one
 * reached by the call right, taken with its admin password; the systems and programs of the Mirrors the network
 * reaches and what is installed, updated or removed on a group; each managed server's load; the alerts; and, with J's
 * Industrial, its research groups.
 *
 * <p>Rows are words apart by '|', each row starting with what it is (see each answer below).
 */
public final class ClusterAnswers {

    public static final int JOBS = 0;
    public static final int HOLD = 1;
    public static final int RELEASE = 2;
    public static final int CANCEL = 3;
    public static final int SUBMIT = 4;
    public static final int INVENTORY = 5;
    public static final int NEW_GROUP = 6;
    public static final int ADD = 7;
    public static final int REMOVE = 8;
    public static final int IMAGES = 9;
    public static final int INSTALL = 10;
    public static final int MONITOR = 11;
    public static final int ALERTS = 12;
    public static final int SETTLE = 13;
    public static final int ALERT_ON = 14;
    public static final int RESEARCH = 15;
    /** The mod whose research groups the Research tab shows; without it the tab is not there. */
    public static final String INDUSTRIAL = "jsindustrial";
    /** A cluster named as an install's target, after this mark: {@code @kind:index}. */
    public static final String CLUSTER_MARK = "@";
    private static final String CELL = "|";
    private static final int MOST_ALERTS = 64;
    /** A week of game days, for the alerts settled this week. */
    private static final long WEEK = 7L * 24000L;

    private ClusterAnswers() {
    }

    /** The answer to {@code action}, or null for one this program does not ask. */
    @Nullable
    public static SeismicAnswers.Answer answer(final ServerLevel level, @Nullable final NetworkUuid network,
                                               final IOsHost host, final int action, final String arg,
                                               @Nullable final UUID player) {
        if (network == null) {
            return new SeismicAnswers.Answer(false, List.of(), List.of());
        }
        final String[] parts = arg.split("\\|", -1);
        return switch (action) {
            case JOBS -> jobs(level, network, true);
            case HOLD -> jobs(level, network, Slurry.hold(level, network, number(parts, 0)));
            case RELEASE -> jobs(level, network, Slurry.release(level, network, number(parts, 0)));
            case CANCEL -> jobs(level, network, Slurry.cancel(level, network, number(parts, 0)));
            case SUBMIT -> jobs(level, network, submit(level, network, parts, player));
            case INVENTORY -> inventory(level, network, host, true);
            case NEW_GROUP -> inventory(level, network, host,
                    ClusterBook.newGroup(level.getServer(), network, parts[0]));
            case ADD -> inventory(level, network, host, add(level, network, parts));
            case REMOVE -> {
                if (parts.length > 1) {
                    ClusterBook.remove(level.getServer(), network, parts[0], parts[1]);
                }
                yield inventory(level, network, host, true);
            }
            case IMAGES -> images(level, network, true);
            case INSTALL -> images(level, network, install(level, network, host, parts));
            case MONITOR -> monitor(level, network);
            case ALERTS -> alerts(level, network, true);
            case SETTLE -> {
                ClusterBook.settle(level.getServer(), network, longNumber(parts, 0));
                yield alerts(level, network, true);
            }
            case ALERT_ON -> {
                ClusterBook.alertOn(level.getServer(), network, parts[0], parts.length > 1 && "1".equals(parts[1]));
                yield alerts(level, network, true);
            }
            // J's Industrial's Research Router is what tells a network of a group: with none there is no group to list.
            case RESEARCH -> new SeismicAnswers.Answer(ModList.get().isLoaded(INDUSTRIAL), List.of(), List.of());
            default -> null;
        };
    }

    /*
     * The supercomputers (M: name, ready nodes, all nodes, nodes in jobs, Rmax, Slurry's version), every job of the
     * queue (J: id, kind, what, nodes, cards, state, submitted, started, ended, thousandths done, machine, seconds
     * left, detail, seconds on one node alone, seconds on its nodes in all) and the time now (T).
     */
    private static SeismicAnswers.Answer jobs(final ServerLevel level, final NetworkUuid network, final boolean ok) {
        final List<String> rows = new ArrayList<>();
        final Map<String, String> names = new LinkedHashMap<>();
        final Map<String, Supercomputers.Figures> figures = new LinkedHashMap<>();
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            final String name = Supercomputers.name(level, hub);
            final Supercomputers.Figures measured = Supercomputers.figures(level, hub);
            names.put(hub.nodeUuid().value().toString(), name);
            figures.put(hub.nodeUuid().value().toString(), measured);
            rows.add(String.join(CELL, "M", name, Integer.toString(measured.readyNodes()),
                    Integer.toString(measured.nodes()), Integer.toString(hub.jobNodes()),
                    Double.toString(measured.rmax()), ProgramVersions.of(Programs.SLURRY)));
        }
        for (final SlurryJob job : Slurry.jobs(level, network)) {
            final String key = job.supercomputer().value().toString();
            final Supercomputers.Figures measured = figures.get(key);
            final double speed = measured == null ? 0.0 : Slurry.speed(measured, job);
            final long left = speed <= 0.0 ? -1L : Math.round((job.work() - job.done()) / speed);
            // What the same work would take on one of the machine's nodes alone, for the job's "Instead" line.
            final double oneNode = measured == null || measured.readyNodes() == 0 ? 0.0
                    : measured.rmax() / measured.readyNodes();
            final long alone = oneNode <= 0.0 ? -1L : Math.round(job.work() / oneNode);
            final long whole = speed <= 0.0 ? -1L : Math.round(job.work() / speed);
            rows.add(String.join(CELL, "J", Integer.toString(job.id()), job.kind().name(), clean(job.what()),
                    Integer.toString(job.nodes()), Integer.toString(job.cards()), job.state().name(),
                    Long.toString(job.submitted()), Long.toString(job.started()), Long.toString(job.ended()),
                    Integer.toString((int) Math.round(job.progress() * 1000)), clean(names.getOrDefault(key, "")),
                    Long.toString(left), clean(job.detail()), Long.toString(alone), Long.toString(whole)));
        }
        rows.add("T" + CELL + level.getGameTime());
        return new SeismicAnswers.Answer(ok, rows, List.of());
    }

    /* A job sent from the Jobs tab: its kind, the machine, the days (none for the usual five) or the survey. */
    private static boolean submit(final ServerLevel level, final NetworkUuid network, final String[] parts,
                                  @Nullable final UUID player) {
        JobKind kind = null;
        for (final JobKind each : JobKind.values()) {
            if (each.name().equals(parts[0])) {
                kind = each;
            }
        }
        if (kind == null) {
            return false;
        }
        final String on = parts.length > 1 ? parts[1].trim() : "";
        final Optional<HbwInterfaceBlockEntity> hub = Supercomputers.named(level, network, on)
                .or(() -> Supercomputers.on(level, network).stream().findFirst());
        return switch (kind) {
            case WEATHER -> NetworkForecasts.runFor(level, network, on, number(parts, 2), player).queued();
            case HPL -> hub.isPresent() && Top500.run(level, network, hub.get(), player).queued();
            case SEISMIC -> hub.isPresent()
                    && SeismicSurveys.image(level, network, number(parts, 2), hub.get(), player).queued();
            default -> false;
        };
    }

    /*
     * The groups (G: name, "" the standalone servers, and how many), the machine managing (H: its name, its card's item
     * id), then every server the network reaches, its own and federated ones by call (S: group, full name, address,
     * system, managed, running, federated, guarded by an admin password, its network, being updated now).
     */
    private static SeismicAnswers.Answer inventory(final ServerLevel level, final NetworkUuid network,
                                                   final IOsHost host, final boolean ok) {
        final List<String> rows = new ArrayList<>();
        final Map<String, List<String>> groups = ClusterBook.groups(level.getServer(), network);
        for (final Map.Entry<String, List<String>> group : groups.entrySet()) {
            rows.add(String.join(CELL, "G", clean(group.getKey()), Integer.toString(group.getValue().size())));
        }
        rows.add(String.join(CELL, "H", clean(managerName(level, network, host)), cardItem(host)));
        final List<String> busy = GroupInstalls.busy(network);
        for (final Reached reached : reachable(level, network)) {
            final String fqdn = reached.host().fqdn(level, reached.network());
            final String group = groupOf(groups, fqdn);
            final IOsHost os = reached.host().machineHost().orElse(null);
            rows.add(String.join(CELL, "S", group == null ? "" : clean(group), fqdn,
                    reached.host().address(level, reached.network()).ipv4().toString(), clean(systemName(os)),
                    group == null ? "0" : "1", reached.host().running() ? "1" : "0",
                    reached.federated() ? "1" : "0",
                    ClusterBook.guarded(level.getServer(), reached.host().node()) ? "1" : "0",
                    reached.network().value().toString(), busy.contains(fqdn) ? "1" : "0"));
        }
        return new SeismicAnswers.Answer(ok, rows, List.of());
    }

    /* A server taken into a group by its name, full name or address, when its admin agrees. */
    private static boolean add(final ServerLevel level, final NetworkUuid network, final String[] parts) {
        if (parts.length < 2 || parts[1].isBlank()) {
            return false;
        }
        final String asked = parts[1].trim();
        // The password is the last thing sent and may hold a bar of its own, which the names before it may not.
        final String password = parts.length > 2
                ? String.join(CELL, List.of(parts).subList(2, parts.length)) : "";
        for (final Reached reached : reachable(level, network)) {
            final NetworkHosts.Host host = reached.host();
            final String fqdn = host.fqdn(level, reached.network());
            if (asked.equalsIgnoreCase(host.hostname()) || asked.equalsIgnoreCase(fqdn)
                    || asked.equals(host.address(level, reached.network()).ipv4().toString())) {
                if (!ClusterBook.admits(level.getServer(), host.node(), password)) {
                    return false;
                }
                ClusterBook.add(level.getServer(), network, parts[0], fqdn);
                return true;
            }
        }
        return false;
    }

    /*
     * The Mirrors reached (R: name, federated), the systems and programs they hold, each once (I: name, system or
     * program, version, the Mirror it is taken from, size in MB, repository, its name there), and the runs under way
     * (L: mode, group, what, from, system, done, all, at once), each followed by its machines (N: name, thousandths).
     */
    private static SeismicAnswers.Answer images(final ServerLevel level, final NetworkUuid network,
                                                final boolean ok) {
        final List<String> rows = new ArrayList<>();
        final Set<ResourceLocation> listed = new HashSet<>();
        for (final Mirror mirror : mirrors(level, network)) {
            rows.add(String.join(CELL, "R", clean(mirror.name()), mirror.federated() ? "1" : "0"));
            for (final MirrorRepository repository : MirrorRepositories.ALL) {
                for (final MirrorIndex.Entry entry : mirror.served().held(level, repository).values()) {
                    final ResourceLocation id = resolve(repository, entry.name());
                    if (id == null || !listed.add(id)) {
                        continue;
                    }
                    final OsDef system = OsRegistry.getOs(id);
                    final String name = system != null ? system.displayName() : programName(id);
                    rows.add(String.join(CELL, "I", clean(name.isEmpty() ? entry.name() : name),
                            system != null ? "system" : "program", clean(entry.version()), clean(mirror.name()),
                            Integer.toString(entry.sizeMb()), repository.id(), clean(entry.name())));
                }
            }
        }
        for (final GroupInstalls.Status run : GroupInstalls.on(network)) {
            rows.add(String.join(CELL, "L", run.mode().name(), clean(run.group()), clean(run.label()),
                    clean(run.from()), run.system() ? "1" : "0", Integer.toString(run.done()),
                    Integer.toString(run.all()), Integer.toString(run.width())));
            for (final GroupInstalls.Machine machine : run.machines()) {
                rows.add(String.join(CELL, "N", clean(machine.name()), Integer.toString(machine.permille())));
            }
        }
        return new SeismicAnswers.Answer(ok, rows, List.of());
    }

    /*
     * A system or program of the Mirrors put on, updated on or taken off a group or a cluster, a few at a time by the
     * manager's lanes: target (a group's name, or a cluster as @kind:index), repository, its name there, mode, and the
     * target's name as the window shows it.
     */
    private static boolean install(final ServerLevel level, final NetworkUuid network, final IOsHost host,
                                   final String[] parts) {
        if (parts.length < 4 || !(host instanceof ClusterManagementComputerBlockEntity cmc) || !cmc.managerReady()) {
            return false;
        }
        final MirrorRepository repository = MirrorRepositories.ALL.stream()
                .filter(r -> r.id().equals(parts[1])).findFirst().orElse(null);
        final ResourceLocation what = repository == null ? null : resolve(repository, parts[2]);
        final GroupInstalls.Mode mode;
        try {
            mode = GroupInstalls.Mode.valueOf(parts[3]);
        } catch (final IllegalArgumentException e) {
            return false;
        }
        final Mirror from = what == null ? null : mirrorHolding(level, network, repository, parts[2]);
        if (from == null) {
            return false;
        }
        final String label = parts.length > 4 && !parts[4].isBlank() ? parts[4] : parts[0];
        final List<GroupInstalls.Target> targets = parts[0].startsWith(CLUSTER_MARK)
                ? clusterTargets(level, cmc, parts[0].substring(CLUSTER_MARK.length()))
                : groupTargets(level, network, parts[0]);
        return GroupInstalls.start(level, network, mode, label, what, from.name(), targets, cmc.parallelLanes());
    }

    /* The servers of the group {@code name}, each found again by its full name when the run reaches it. */
    private static List<GroupInstalls.Target> groupTargets(final ServerLevel level, final NetworkUuid network,
                                                           final String name) {
        final List<GroupInstalls.Target> targets = new ArrayList<>();
        for (final String fqdn : ClusterBook.groups(level.getServer(), network).getOrDefault(name, List.of())) {
            targets.add(new GroupInstalls.Target(fqdn, at -> hostNamed(at, network, fqdn)));
        }
        return targets;
    }

    /* The nodes of the cluster {@code kindIndex} ("kind:index" as the Cluster Manager names it), by their names. */
    private static List<GroupInstalls.Target> clusterTargets(final ServerLevel level,
                                                             final ClusterManagementComputerBlockEntity cmc,
                                                             final String kindIndex) {
        final String[] pair = kindIndex.split(":", -1);
        final ClusterManagementComputerBlockEntity.ClusterRef ref = ClusterManagerPayloads.clusterRef(cmc,
                number(pair, 0), number(pair, 1));
        final List<GroupInstalls.Target> targets = new ArrayList<>();
        // A card manages only the kinds of cabinet it reaches, here as in the manager's own window.
        if (ref == null || !cmc.reaches(ref.kind())) {
            return targets;
        }
        for (final ClusterManagementComputerBlockEntity.NodeRef node : cmc.hostsOf(ref).keySet()) {
            final String name = Loaded.blockEntity(level, node.rack()) instanceof ServerRackBlockEntity rack
                    ? ClusterManagementComputerBlockEntity.nodeName(rack, node.row()) : node.toString();
            targets.add(new GroupInstalls.Target(name, at -> cmc.isRemoved() ? null : cmc.hostsOf(ref).get(node)));
        }
        return targets;
    }

    /*
     * Each managed server's load (C: name, CPU, memory, video memory and disk in use in percent, degrees, watts,
     * throttling) and the groups they are in (W).
     */
    private static SeismicAnswers.Answer monitor(final ServerLevel level, final NetworkUuid network) {
        final List<String> rows = new ArrayList<>();
        final Map<String, List<String>> groups = ClusterBook.groups(level.getServer(), network);
        final List<String> shown = new ArrayList<>();
        for (final Reached reached : reachable(level, network)) {
            final String fqdn = reached.host().fqdn(level, reached.network());
            final String group = groupOf(groups, fqdn);
            if (group == null) {
                continue;
            }
            if (!shown.contains(group)) {
                shown.add(group);
            }
            final IOsHost os = reached.host().machineHost().orElse(null);
            final ThermalState heat = os == null ? null : os.thermal();
            // Every machine here is a server in its cabinet, which answers for each of its rows.
            final int cpu = reached.host().block() instanceof AbstractServerHostBlockEntity cabinet
                    ? cabinet.loadPercent(reached.host().slot()) : 0;
            int memory = 0;
            int video = 0;
            if (os != null) {
                final RamLedger ram = os.ramLedger();
                memory = ram.totalMb() <= 0 ? 0 : 100 * ram.usedMb() / ram.totalMb();
                final VramLedger graphics = VideoMemory.of(level, os).ledger();
                video = graphics.totalKb() <= 0 ? 0 : (int) (100 * graphics.usedKb() / graphics.totalKb());
            }
            rows.add(String.join(CELL, "C", fqdn, Integer.toString(cpu), Integer.toString(memory),
                    Integer.toString(video), Integer.toString(os == null ? 0 : diskPercent(os)),
                    Integer.toString(heat == null || !heat.known() ? 0 : heat.celsius()),
                    Integer.toString(heat == null ? 0 : heat.heatWatts()),
                    heat != null && heat.throttled() ? "1" : "0"));
        }
        final List<String> names = new ArrayList<>();
        for (final String group : shown) {
            names.add(clean(group).replace(",", " "));
        }
        rows.add("W" + CELL + String.join(",", names));
        return new SeismicAnswers.Answer(true, rows, List.of());
    }

    /*
     * The network's warnings and errors and the installs and jobs done, newest first (A: time, time of day, machine,
     * level, settled, the words as text in JSON), what it is alerted on (O) and how many are open and were settled in
     * the week (U).
     */
    private static SeismicAnswers.Answer alerts(final ServerLevel level, final NetworkUuid network,
                                                final boolean ok) {
        final List<String> rows = new ArrayList<>();
        final long now = level.getGameTime();
        final List<NetworkEvent> events = NetworkEventLog.of(level).newest(network, now,
                event -> event.level() != EventLevel.INFO || !event.machineName().isEmpty(), MOST_ALERTS);
        int open = 0;
        int settledThisWeek = 0;
        for (final NetworkEvent event : events) {
            final String words = TextCodecs.CODEC.encodeStart(JsonOps.INSTANCE, event.message()).result()
                    .map(JsonElement::toString).orElse("\"\"");
            final boolean settled = ClusterBook.settled(level.getServer(), network, event.time());
            if (event.level() != EventLevel.INFO && !settled) {
                open++;
            }
            if (settled && now - event.time() <= WEEK) {
                settledThisWeek++;
            }
            rows.add(String.join(CELL, "A", Long.toString(event.time()), Long.toString(event.dayTime()),
                    clean(event.machineName()), event.level().name(), settled ? "1" : "0", words));
        }
        rows.add("O" + CELL + String.join(",", ClusterBook.alertOn(level.getServer(), network)));
        rows.add(String.join(CELL, "U", Integer.toString(open), Integer.toString(settledThisWeek)));
        return new SeismicAnswers.Answer(ok, rows, List.of());
    }

    /* Every server {@code network} reaches: its own, and those of federated networks whose path allows calls. */
    private static List<Reached> reachable(final ServerLevel level, final NetworkUuid network) {
        final List<Reached> out = new ArrayList<>();
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            if (server(host)) {
                out.add(new Reached(host, network, false));
            }
        }
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (!path.allows(WanRight.CALL) || path.target().equals(network)) {
                continue;
            }
            for (final NetworkHosts.Host host : NetworkHosts.on(level, path.target())) {
                if (server(host)) {
                    out.add(new Reached(host, path.target(), true));
                }
            }
        }
        return out;
    }

    /* The Mirrors {@code network} reaches: its own, and those of federated networks whose path allows calls. */
    private static List<Mirror> mirrors(final ServerLevel level, final NetworkUuid network) {
        final List<Mirror> out = new ArrayList<>();
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            out.add(new Mirror(served, served.hostname(), false));
        }
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (!path.allows(WanRight.CALL) || path.target().equals(network)) {
                continue;
            }
            for (final MirrorServers.Served served : MirrorServers.on(level, path.target())) {
                out.add(new Mirror(served, served.hostname(), true));
            }
        }
        return out;
    }

    /* The first Mirror the network reaches that holds {@code name} in {@code repository}, or null. */
    @Nullable
    private static Mirror mirrorHolding(final ServerLevel level, final NetworkUuid network,
                                        final MirrorRepository repository, final String name) {
        for (final Mirror mirror : mirrors(level, network)) {
            if (mirror.served().held(level, repository).containsKey(name)) {
                return mirror;
            }
        }
        return null;
    }

    /* The system or program a repository's entry is: a boot image by its system's id, a package by its command. */
    @Nullable
    private static ResourceLocation resolve(final MirrorRepository repository, final String name) {
        if (repository.kind() == MirrorRepository.Kind.BOOT_IMAGES) {
            for (final OsDef system : OsRegistry.oses()) {
                if (system.id().getPath().equals(name)) {
                    return system.id();
                }
            }
            return null;
        }
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.commandName().equals(name)) {
                return spec.id();
            }
        }
        return null;
    }

    /* The system of the server {@code fqdn} reaches, on the server's thread, or null when it is gone. */
    @Nullable
    private static IOsHost hostNamed(final ServerLevel level, final NetworkUuid network, final String fqdn) {
        for (final Reached reached : reachable(level, network)) {
            if (reached.host().fqdn(level, reached.network()).equalsIgnoreCase(fqdn)) {
                return reached.host().machineHost().orElse(null);
            }
        }
        return null;
    }

    /* The name the network knows the managing machine by. */
    private static String managerName(final ServerLevel level, final NetworkUuid network, final IOsHost host) {
        for (final NetworkHosts.Host each : NetworkHosts.on(level, network)) {
            if (each.block() == host) {
                return each.hostname();
            }
        }
        return "";
    }

    /* The item id of the managing machine's cluster card, or "" without one. */
    private static String cardItem(final IOsHost host) {
        if (!(host instanceof ClusterManagementComputerBlockEntity cmc) || cmc.clusterCard() == null) {
            return "";
        }
        final ClusterInterfaceCardSpec card = cmc.clusterCard();
        for (final Item item : HardwareRegistry.parts()) {
            final HardwareRegistry.Part part = HardwareRegistry.part(item);
            if (part != null && card.equals(part.spec())) {
                return BuiltInRegistries.ITEM.getKey(item).toString();
            }
        }
        return "";
    }

    private static String systemName(@Nullable final IOsHost os) {
        if (os == null || os.installedOsId() == null) {
            return "";
        }
        final OsDef system = OsRegistry.getOs(os.installedOsId());
        return system == null || system.displayName().isEmpty() ? os.installedOsId().getPath() : system.displayName();
    }

    private static String programName(final ResourceLocation id) {
        final ProgramSpec spec = OsRegistry.getProgram(id);
        return spec == null ? "" : spec.displayName();
    }

    private static boolean server(final NetworkHosts.Host host) {
        return host.block() instanceof AbstractServerHostBlockEntity && host.guest() == null;
    }

    /* The group a server is in ("" the standalone servers), or null when it is in none. */
    @Nullable
    private static String groupOf(final Map<String, List<String>> groups, final String fqdn) {
        for (final Map.Entry<String, List<String>> group : groups.entrySet()) {
            if (group.getValue().contains(fqdn)) {
                return group.getKey();
            }
        }
        return null;
    }

    private static int diskPercent(final IOsHost os) {
        final long free = os.systemDiskFreeMb();
        final DiskSpec disk = HardwareRegistry.disk(os.systemDisk());
        final long capacity = disk == null ? 0L : disk.capacityMb();
        return capacity <= 0 ? 0 : (int) Math.max(0, Math.min(100, 100 - 100 * free / capacity));
    }

    /* A word safe inside a row: the cell mark taken out. */
    private static String clean(final String word) {
        return word.replace(CELL, "/");
    }

    private static int number(final String[] parts, final int at) {
        try {
            return at < parts.length ? Integer.parseInt(parts[at].trim()) : 0;
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    private static long longNumber(final String[] parts, final int at) {
        try {
            return at < parts.length ? Long.parseLong(parts[at].trim()) : 0L;
        } catch (final NumberFormatException e) {
            return 0L;
        }
    }

    /* A server reached: its host, the network it is on, and whether that is a federated one. */
    private record Reached(NetworkHosts.Host host, NetworkUuid network, boolean federated) {
    }

    /* A Mirror reached: the server, its name, and whether it is on a federated network. */
    private record Mirror(MirrorServers.Served served, String name, boolean federated) {
    }
}
