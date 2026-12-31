/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.Certificate;
import dev.jstech.computers.internet.CertificateBook;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.operation.NetworkPulse;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.SwitchedOff;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.NetworkServicePayload;
import dev.jstech.computers.operation.payload.RequestNetworkPulsePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.rack.NetworkCabinets;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wireless.AccessPoints;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.time.GameCalendar;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * How a network and its machines are: measured by its Mainframe once a second into its {@link NetworkPulse}, and told to
 * whoever has the Network Manager open, who asks once a second too.
 */
public final class NetworkPulsePayloads {

    private static final int WHOLE = 100;
    /* How full the servers are when the first page says so, and how long a processor is full for it to. */
    private static final int NEARLY_FULL = 90;
    private static final long BUSY_FOR = GameCalendar.HOUR_TICKS / 4;
    /* How many days before it runs out a certificate is spoken of. */
    private static final int DAYS_BEFORE = 7;

    private NetworkPulsePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestNetworkPulsePayload.TYPE, RequestNetworkPulsePayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestNetworkPulsePayload::hostPos),
                NetworkPulsePayloads::handleRequest);
        ComputerAccess.accept(registrar, NetworkServicePayload.TYPE, NetworkServicePayload.STREAM_CODEC,
                ComputerAccess.machine(NetworkServicePayload::hostPos), NetworkPulsePayloads::handleService);
        registrar.playToClient(NetworkPulsePayload.TYPE, NetworkPulsePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> NetworkManagerApp.acceptPulse(payload)));
    }

    /** Closes a second of the network {@code mf} runs: how each of its machines is, and what they draw together. */
    public static void sample(final ServerLevel level, final MainframeBlockEntity mf) {
        final NetworkUuid net = mf.networkUuid();
        if (net == null) {
            return;
        }
        final List<NetworkPulse.Reading> readings = new ArrayList<>();
        final List<SwitchedOff.Seen> here = new ArrayList<>();
        final Map<NodeUuid, String> addresses = addresses(level, net);
        final Set<BlockPos> counted = new HashSet<>();
        double watts = 0.0;
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null) {
                continue;
            }
            host.machine().filter(machine -> machine != mf && machine.getLevel() == level).ifPresent(machine ->
                    here.add(new SwitchedOff.Seen(host.node(), machine.getBlockPos().asLong(),
                            NetworkPayloads.kindOf(machine), host.hostname(), host.description(),
                            addresses.getOrDefault(host.node(), ""), machine.displayEra().id())));
            readings.add(new NetworkPulse.Reading(ShortId.of(host.node().asString()), host.running(),
                    NetworkMapPayloads.loadOf(host), host.running() ? memoryOf(host) : 0));
            // A cabinet's servers draw through the cabinet, once for all of them.
            if (counted.add(host.block().getBlockPos())) {
                watts += host.block() instanceof AbstractComputerBlockEntity computer ? computer.drawnWatts()
                        : host.block() instanceof AbstractServerHostBlockEntity cabinet ? cabinet.drawnWatts() : 0.0;
            }
        }
        mf.switchedOff().now(here, one -> standsOff(level, one));
        for (final SwitchedOff.Seen one : mf.switchedOff().all()) {
            readings.add(new NetworkPulse.Reading(ShortId.of(one.node().asString()), false, 0, 0));
        }
        mf.pulse().sample(level.getGameTime(), level.getDayTime(), (int) Math.round(watts), readings);
    }

    /*
     * Whether that machine stands where it did, switched off. One whose land is not loaded cannot be asked, and is as
     * silent to the network as one that is off.
     */
    private static boolean standsOff(final ServerLevel level, final SwitchedOff.Seen one) {
        final BlockPos at = BlockPos.of(one.pos());
        return !level.isLoaded(at) || Loaded.blockEntity(level, at) instanceof AbstractComputerBlockEntity machine
                && machine.nodeUuid().equals(one.node()) && !machine.isRunning();
    }

    /* Each computer's address on the network, by its node. */
    private static Map<NodeUuid, String> addresses(final ServerLevel level, final NetworkUuid net) {
        final Map<NodeUuid, String> addresses = new HashMap<>();
        HostIndex.of(level, net).byIpv4().forEach((ip, host) -> addresses.putIfAbsent(host.node(), ip.toString()));
        return addresses;
    }

    /** What the Network Manager of {@code mf} is told, with the last hour of the machine {@code picked}. */
    public static NetworkPulsePayload build(final ServerLevel level, final MainframeBlockEntity mf,
                                            final String picked) {
        final NetworkUuid net = mf.networkUuid();
        if (net == null) {
            return new NetworkPulsePayload(mf.hostAddress(), NetworkPulsePayload.Overview.EMPTY, List.of(), List.of(),
                    NetworkPulsePayload.Hour.NONE, List.of(), List.of());
        }
        final NetworkPulse pulse = mf.pulse();
        final List<NetworkPulsePayload.Row> rows = rows(level, net, mf, pulse);
        final NetworkPulsePayload.Overview overview = overview(level, net, mf, pulse);
        final NetworkPulsePayload.Hour hour = pulse.machine(picked).map(machine -> new NetworkPulsePayload.Hour(picked,
                machine.cpu(), machine.memory(), machine.traffic())).orElse(NetworkPulsePayload.Hour.NONE);
        final List<NetworkPulsePayload.Lane> lanes = mf.lanes().stream().map(lane -> new NetworkPulsePayload.Lane(
                lane.number(), lane.item(), lane.speed(), lane.operation() == null ? ""
                        : lane.operation().toString())).toList();
        return new NetworkPulsePayload(mf.hostAddress(), overview, rows, issues(level, net, mf, pulse, overview),
                hour, lanes, services(level, net));
    }

    /* Every service of every machine, those that run first: the programs that are one, and those somebody wrote. */
    private static List<NetworkPulsePayload.Service> services(final ServerLevel level, final NetworkUuid net) {
        final List<NetworkPulsePayload.Service> out = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            final IOsHost machine = host.guest() != null ? null : host.machineHost().orElse(null);
            final ComputerConsoleState console = machine == null ? null : machine.console();
            if (console == null) {
                continue;
            }
            final String id = ShortId.of(host.node().asString());
            final Set<ResourceLocation> engines = machine instanceof MainframeBlockEntity frame
                    ? frame.installedEngines().keySet() : Set.of();
            for (final ProgramSpec service : OpenBsdServices.installedServices(console)) {
                if (!engines.contains(service.id())) {
                    out.add(new NetworkPulsePayload.Service(service.id().toString(), service.displayName(), id,
                            host.hostname(), 0, machine.isRunning() && machine.serviceRunning(service)));
                }
            }
            // A Mainframe comes with its engine, which no package of its lists.
            for (final ResourceLocation engine : engines) {
                final ProgramSpec spec = OsRegistry.getProgram(engine);
                out.add(new NetworkPulsePayload.Service(engine.toString(), spec == null ? engine.toString()
                        : spec.displayName(), id, host.hostname(), 0, machine instanceof MainframeBlockEntity frame
                                && frame.runningEngine() != null && engine.equals(frame.activeEngine())));
            }
            for (final ServiceReport own : ServiceRunner.reports(machine)) {
                out.add(new NetworkPulsePayload.Service(own.unit().name(), own.unit().name(), id, host.hostname(),
                        own.ports().isEmpty() ? 0 : own.ports().getFirst(), own.run().active()));
            }
        }
        out.sort(Comparator.comparing(NetworkPulsePayload.Service::running).reversed()
                .thenComparing(NetworkPulsePayload.Service::name));
        return out;
    }

    private static void handleRequest(final RequestNetworkPulsePayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        final MainframeBlockEntity mf = NetworkLookup.shownBy(level, payload.hostPos());
        if (mf != null) {
            PacketDistributor.sendToPlayer(player, build(level, mf, payload.picked()).told(payload.hostPos()));
        }
    }

    private static void handleService(final NetworkServicePayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof MainframeBlockEntity mf && mf.networkUuid() != null) {
            switchService(level, mf, payload.node(), payload.program(), payload.run());
            PacketDistributor.sendToPlayer(player, build(level, mf, payload.node()));
        }
    }

    /**
     * Starts or stops a service on the machine {@code node} of the network {@code mf} runs: the engine that plans the
     * Mainframe's work as its own page does, a program's service, or one somebody wrote by its name.
     */
    public static void switchService(final ServerLevel level, final MainframeBlockEntity mf, final String node,
                                     final String program, final boolean run) {
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, mf.networkUuid())) {
            final IOsHost machine = host.guest() != null || !ShortId.of(host.node().asString()).equals(node) ? null
                    : host.machineHost().orElse(null);
            if (machine != null && machine.isRunning()) {
                machine.asItself(() -> {
                    switchOn(machine, program, run);
                    return true;
                });
                return;
            }
        }
    }

    private static void switchOn(final IOsHost machine, final String program, final boolean run) {
        final ComputerConsoleState console = machine.console();
        if (console == null) {
            return;
        }
        final ResourceLocation asked = ResourceLocation.tryParse(program);
        if (machine instanceof MainframeBlockEntity mf && asked != null && mf.installedEngines().containsKey(asked)) {
            if (asked.equals(mf.activeEngine())) {
                mf.setEngineRunning(run);
            } else if (run) {
                mf.activateEngine(asked);
            }
            return;
        }
        for (final ProgramSpec service : OpenBsdServices.installedServices(console)) {
            if (service.id().equals(asked)) {
                if (run) {
                    machine.startService(service.id());
                } else {
                    machine.endService(service.id());
                }
                return;
            }
        }
        if (run) {
            ServiceRunner.start(machine, program);
        } else {
            ServiceRunner.stop(machine, program);
        }
    }

    private static NetworkPulsePayload.Overview overview(final ServerLevel level, final NetworkUuid net,
                                                          final MainframeBlockEntity mf, final NetworkPulse pulse) {
        final NetworkStorage storage = NetworkStorage.of(level, net);
        long items = 0L;
        long fluids = 0L;
        for (final Map.Entry<StorageKey, Long> held : storage.query().entrySet()) {
            final long weight = held.getKey().weight(held.getValue());
            if (held.getKey().isItem()) {
                items += weight;
            } else if (held.getKey().isFluid() || held.getKey().isChemical()) {
                fluids += weight;
            }
        }
        // What each kind weighs is told in the room of an item, as the servers' own room is.
        return new NetworkPulsePayload.Overview(mf.pooledCapacity(), storage.used(), storage.capacity(),
                items / StorageKey.MB_EQ_PER_ITEM, fluids / StorageKey.MB_EQ_PER_ITEM,
                pulse.orchestration(), pulse.watts(), pulse.flow(NetworkPulse.Flow.ITEMS),
                pulse.flow(NetworkPulse.Flow.CRAFTING), pulse.flow(NetworkPulse.Flow.FILES));
    }

    private static List<NetworkPulsePayload.Row> rows(final ServerLevel level, final NetworkUuid net,
                                                       final MainframeBlockEntity mf, final NetworkPulse pulse) {
        final Map<NodeUuid, String> addresses = addresses(level, net);
        final List<NetworkPulsePayload.Row> rows = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null) {
                continue;
            }
            final String id = ShortId.of(host.node().asString());
            final Optional<NetworkPulse.Machine> kept = pulse.machine(id);
            final Optional<IOsHost> machine = host.machineHost();
            final boolean seated = host.slot() >= 0 && host.block() instanceof AbstractServerHostBlockEntity;
            rows.add(new NetworkPulsePayload.Row(id, host.hostname(), addresses.getOrDefault(host.node(), ""),
                    machine.map(IOsHost::displayEra).map(Era::id).map(Object::toString).orElse(""),
                    kept.map(NetworkPulse.Machine::cpuNow).orElse(0),
                    kept.map(NetworkPulse.Machine::memoryNow).orElse(0),
                    kept.map(NetworkPulse.Machine::trafficNow).orElse(0),
                    kept.map(NetworkPulse.Machine::downSince).orElse(NetworkPulsePayload.NEVER),
                    machine.map(NetworkPulsePayloads::firstService).orElse(""),
                    seated ? ShortId.of(host.block().getBlockPos().toShortString()) : "",
                    seated ? host.slot() + 1 : 0));
        }
        for (final SwitchedOff.Seen off : mf.switchedOff().all()) {
            final String id = ShortId.of(off.node().asString());
            rows.add(new NetworkPulsePayload.Row(id, off.hostname(), off.address(), off.era(), 0, 0, 0,
                    pulse.machine(id).map(NetworkPulse.Machine::downSince).orElse(NetworkPulsePayload.NEVER), "", "",
                    0));
        }
        // What has no system of its own is on the list by its picture and its address alone.
        for (final AccessPointBlockEntity point : AccessPoints.on(level, net)) {
            rows.add(plain(ShortId.of(point.nodeUuid().asString()), AccessPointBlockEntity.hostname(point.nodeUuid()),
                    point.standard().era()));
        }
        for (final NetworkSystem.SupercomputerNode sc : NetworkSystem.get(level).supercomputersOf(net)) {
            rows.add(plain(ShortId.of(sc.nodeUuid().asString()), "", null));
        }
        for (final PortableLinks.Joined joined : PortableLinks.on(level, net)) {
            rows.add(plain(ShortId.of(joined.device().toString()), "", joined.model().era()));
        }
        return rows;
    }

    private static NetworkPulsePayload.Row plain(final String id, final String hostname, final Era era) {
        return new NetworkPulsePayload.Row(id, hostname, "", era == null ? "" : era.id().toString(),
                NetworkMapPayloads.NOT_TOLD, NetworkMapPayloads.NOT_TOLD, 0, NetworkPulsePayload.NEVER, "", "", 0);
    }

    /* The name of the first service that runs on the machine, which is what it is for; empty for none. */
    private static String firstService(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        if (console == null || !machine.isRunning()) {
            return "";
        }
        for (final ProgramSpec service : OpenBsdServices.installedServices(console)) {
            if (machine.serviceRunning(service)) {
                return service.displayName();
            }
        }
        return "";
    }

    /* What wants a hand on the network, the worst first: its kinds go from the worst down. */
    private static List<NetworkPulsePayload.Issue> issues(final ServerLevel level, final NetworkUuid net,
                                                           final MainframeBlockEntity mf, final NetworkPulse pulse,
                                                           final NetworkPulsePayload.Overview overview) {
        final List<NetworkPulsePayload.Issue> out = new ArrayList<>();
        for (final SwitchedOff.Seen off : mf.switchedOff().all()) {
            final String id = ShortId.of(off.node().asString());
            final byte why = supplyFailed(level, off) ? NetworkPulsePayload.Issue.SUPPLY_FAILED
                    : NetworkPulsePayload.Issue.DOWN;
            out.add(new NetworkPulsePayload.Issue(why, id, off.description().isBlank()
                    ? off.hostname() : off.description(), 0, pulse.machine(id).map(NetworkPulse.Machine::downSince)
                    .orElse(NetworkPulsePayload.NEVER)));
        }
        failedServers(out, net);
        final Set<String> shared = HostIndex.of(level, net).shared();
        final long now = level.getGameTime();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, net)) {
            if (host.guest() != null) {
                continue;
            }
            final String id = ShortId.of(host.node().asString());
            final String name = host.description().isBlank() ? host.hostname() : host.description();
            final Optional<NetworkPulse.Machine> kept = pulse.machine(id);
            if (!host.running()) {
                out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.DOWN, id, name, 0,
                        kept.map(NetworkPulse.Machine::downSince).orElse(NetworkPulsePayload.NEVER)));
            } else if (host.slot() >= 0 && host.os() == null) {
                out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.NO_SYSTEM, id, name, 0,
                        NetworkPulsePayload.NEVER));
            }
            if (shared.contains(host.hostname())) {
                out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.SAME_NAME, id, host.hostname(), 0,
                        NetworkPulsePayload.NEVER));
            }
            final long busy = kept.map(NetworkPulse.Machine::busySince).orElse(NetworkPulse.Machine.NEVER);
            if (busy != NetworkPulse.Machine.NEVER && now - busy >= BUSY_FOR) {
                out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.BUSY, id, name,
                        kept.map(NetworkPulse.Machine::cpuNow).orElse(0), now - busy));
            }
        }
        final int full = overview.storageTotal() <= 0L ? 0
                : (int) (overview.storageUsed() * WHOLE / overview.storageTotal());
        if (full >= NEARLY_FULL) {
            out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.STORAGE_FULL, "", "", full,
                    NetworkPulsePayload.NEVER));
        }
        final long today = GameCalendar.day(level.getDayTime());
        final CertificateBook book = NetworkCertificates.of(level.getServer(), net);
        for (final Certificate certificate : book.certificates()) {
            if (!certificate.revoked() && certificate.expires() != Certificate.NEVER
                    && certificate.expires() - today <= DAYS_BEFORE && !certificate.names().isEmpty()) {
                out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.CERTIFICATE, "",
                        certificate.names().getFirst(), (int) Math.max(0L, certificate.expires() - today),
                        NetworkPulsePayload.NEVER));
            }
        }
        out.sort(Comparator.comparingInt(NetworkPulsePayload.Issue::kind));
        return out;
    }

    /* Whether that machine, off, is off for its supply, which failed; one not loaded cannot be asked. */
    private static boolean supplyFailed(final ServerLevel level, final SwitchedOff.Seen off) {
        return Loaded.blockEntity(level, BlockPos.of(off.pos())) instanceof AbstractComputerBlockEntity machine
                && PsuConditions.failed(machine.psuStack());
    }

    /* The servers dark for a supply that failed: off, so none of them is among the network's computers. */
    private static void failedServers(final List<NetworkPulsePayload.Issue> out, final NetworkUuid net) {
        for (final AbstractServerHostBlockEntity cabinet : NetworkCabinets.on(net)) {
            for (final int slot : cabinet.computerSlots()) {
                final UUID node = ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(slot));
                if (node != null && !cabinet.bayPowerOn(slot) && cabinet.supplyFailed(slot)) {
                    final String given = cabinet.unitName(slot);
                    out.add(new NetworkPulsePayload.Issue(NetworkPulsePayload.Issue.SUPPLY_FAILED,
                            ShortId.of(node.toString()), given.isBlank() ? cabinet.hostnameOf(slot) : given, 0,
                            NetworkPulsePayload.NEVER));
                }
            }
        }
    }

    /* A machine's memory in use, in percent. */
    private static int memoryOf(final NetworkHosts.Host host) {
        final RamLedger ledger = host.machineHost().map(IOsHost::ramLedger).orElse(null);
        return ledger == null || ledger.totalMb() <= 0 ? 0
                : (int) Math.min(WHOLE, (long) ledger.usedMb() * WHOLE / ledger.totalMb());
    }
}
