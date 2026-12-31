/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.virt.GuestHosts;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.rack.NetworkCabinets;
import dev.jstech.computers.rack.SeatedComputers;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Every computer of a network that holds an address and a hostname (computers/docs/design/internet.md): each machine,
 * and each server in a rack or a floor-standing cabinet and each node of a supercomputer on its own, as every computer
 * is one, with its own node, name, hostname and system; and each running virtual machine and Solarix zone of a
 * machine, which are computers of the network too, with an address and a hostname of their own, described as guests of
 * the machine they run on. What the network's DNS, its addresses, its tools and its name conflicts are made of.
 *
 * <p>Listing them walks the network; everything else (a message's way, a name looked up, a screen's list) goes
 * through the network's {@link HostIndex}, which walks only when something changed.
 */
@TextHolder
public final class NetworkHosts {

    private static final TextKey GUEST_OF = TextKey.of("jsc.hosts.guest_of", "guest of %s");
    private static final TextKey ZONE_OF = TextKey.of("jsc.hosts.zone_of", "zone of %s");
    private static final String VM = "vm";
    private static final String ZONE = "zone";

    private NetworkHosts() {
    }

    /**
     * A computer of the network.
     *
     * @param block        the block it is, or the cabinet it is in
     * @param slot         its slot in the cabinet (or its machine's, for a guest of a server in one), -1 for a machine
     *                     that is its own block
     * @param node         its node, which its lease is held for
     * @param description  the name a player gave it, empty for none
     * @param hostname     the name the network knows it by
     * @param console      its system's state, where its chosen hostname is kept; null for none
     * @param os           its system, null while it has none
     * @param reservedHost the network's own host number it holds (the WAN Gateway's, the Mainframe's), 0 for a lease
     * @param running      whether it is on, which is when it answers
     * @param guest        which guest or zone of its machine it is; null for a computer that is not one
     */
    public record Host(BlockEntity block, int slot, NodeUuid node, String description, String hostname,
                       @Nullable ComputerConsoleState console, @Nullable ResourceLocation os, int reservedHost,
                       boolean running, @Nullable GuestKey guest) {

        /** The machine itself, when this computer is a block of its own; empty for a server in a cabinet. */
        public Optional<AbstractComputerBlockEntity> machine() {
            return block instanceof AbstractComputerBlockEntity computer && guest == null ? Optional.of(computer)
                    : Optional.empty();
        }

        /** The machine a guest or zone runs on, or the computer itself: the machine, or its server's row. */
        public Optional<IOsHost> machineHost() {
            if (slot >= 0) {
                return block instanceof AbstractServerHostBlockEntity cabinet ? Optional.of(cabinet.unitHost(slot))
                        : Optional.empty();
            }
            return block instanceof IOsHost machine ? Optional.of(machine) : Optional.empty();
        }

        /**
         * This computer as a machine of its own, whatever holds it: the machine when it is a block of its own, the
         * server's row when it sits in a cabinet, read off that row and never the one the cabinet's monitor shows.
         * A guest or a zone is a machine of its own too: its own programs, services and files, run inside its machine.
         */
        public Optional<IOsHost> osHost() {
            return guest == null ? machineHost() : machineHost().map(machine -> GuestHosts.of(machine, guest, node));
        }

        /**
         * Does {@code work} on a shell of this computer, run as the computer itself: a server in a cabinet is
         * addressed by its row the whole time, so the shell reads and writes its own disks. Empty when this
         * computer has no shell of its own.
         */
        public <T> Optional<T> inShell(final ServerLevel level, final Function<ServerCliComputer, T> work) {
            final Optional<IOsHost> host = osHost();
            if (host.isEmpty() || !(block instanceof IComputerTerminalHost terminal)) {
                return Optional.empty();
            }
            return Optional.ofNullable(host.get().asItself(() -> work.apply(new ServerCliComputer(terminal, level))));
        }

        /** Its addresses on {@code network}, leasing one from the Mainframe as it asks. */
        public MachineAddresses.Address address(final ServerLevel level, final NetworkUuid network) {
            return MachineAddresses.of(level.getServer(), network, node, os, reservedHost);
        }

        /** Its full name on {@code network}: its hostname in the network's zone. */
        public String fqdn(final ServerLevel level, final NetworkUuid network) {
            return hostname + "." + NetworkDns.zone(level.getServer(), network);
        }

        /**
         * Whether it is a server of the network, whose drives are room of its storage: a server in a rack or on the
         * floor, and never a supercomputer's node, a guest or a machine that is a block of its own.
         */
        public boolean storageServer() {
            return slot >= 0 && guest == null && block instanceof AbstractServerHostBlockEntity cabinet
                    && cabinet.seatsServers();
        }

        /** Whether its block is still in the world, which an index built before it went cannot know. */
        public boolean present() {
            return !block.isRemoved();
        }
    }

    /** Every loaded computer of {@code network}, those seated in cabinets each on its own. */
    public static List<Host> on(final ServerLevel asking, final NetworkUuid network) {
        // A network linked from another dimension keeps its computers there.
        final ServerLevel level = DataWires.homeOf(asking, network);
        final Set<UUID> registered = new HashSet<>();
        SeatedComputers.on(NetworkSystem.get(level), network).forEach(seat -> registered.add(seat.node().value()));
        final List<Host> out = new ArrayList<>();
        for (final BlockEntity block : RemoteComputerService.addressed(level, network)) {
            if (block instanceof AbstractComputerBlockEntity computer
                    && block instanceof IComputerTerminalHost terminal) {
                addMachine(out, computer, terminal);
            } else if (block instanceof AbstractServerHostBlockEntity cabinet) {
                addCabinetServers(out, cabinet, registered);
            }
        }
        return out;
    }

    /**
     * The server called {@code hostname} that stands switched off in a cabinet wired to {@code network}. A machine
     * that is off is not among the network's computers, so {@link #on} and the index never list it; this is for what
     * answers for one all the same, its management controller, and walks the network's cabinets to find it.
     */
    public static Optional<Host> switchedOff(final NetworkUuid network, final String hostname) {
        for (final AbstractServerHostBlockEntity cabinet : NetworkCabinets.on(network)) {
            for (final int slot : cabinet.computerSlots()) {
                final NodeUuid node = nodeOf(cabinet, slot);
                if (node != null && !cabinet.unitRunning(slot) && cabinet.hostnameOf(slot).equalsIgnoreCase(hostname)) {
                    return Optional.of(server(cabinet, slot, node));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Whether {@code host}, as an index keeps it, is still what its block says: in the world, the same node in the
     * same slot, with the same hostname, on or off as it was, running its network or not as it did, and a guest still
     * among those its machine runs. Asks the one block, never the network.
     */
    static boolean holds(final Host host) {
        if (!host.present()) {
            return false;
        }
        if (host.guest() != null) {
            return guestHolds(host);
        }
        if (host.slot() >= 0) {
            return host.block() instanceof AbstractServerHostBlockEntity cabinet && serverHolds(cabinet, host);
        }
        if (!(host.block() instanceof AbstractComputerBlockEntity computer)
                || !(host.block() instanceof IComputerTerminalHost terminal) || computer.nodeUuid() == null) {
            return false;
        }
        return host.node().equals(computer.nodeUuid()) && terminal.hostname().equals(host.hostname())
                && terminal.computerRunning() == host.running()
                && MachineAddresses.reservedHost(computer) == host.reservedHost();
    }

    /* The machine as a computer of the network, and, while it runs, its running guests and zones. */
    private static void addMachine(final List<Host> out, final AbstractComputerBlockEntity computer,
                                   final IComputerTerminalHost terminal) {
        out.add(new Host(computer, -1, computer.nodeUuid(), computer.customName(), terminal.hostname(),
                terminal.console(), computer.installedOsId(), MachineAddresses.reservedHost(computer),
                terminal.computerRunning(), null));
        if (computer instanceof IOsHost machine && computer.nodeUuid() != null && terminal.computerRunning()) {
            guests(out, computer, -1, machine, computer.nodeUuid(), terminal.hostname());
        }
    }

    /*
     * Each server of the cabinet the network has registered, as a computer of its own, and, while it runs, its running
     * guests and zones: the servers are where hypervisors run.
     */
    private static void addCabinetServers(final List<Host> out, final AbstractServerHostBlockEntity cabinet,
                                          final Set<UUID> registered) {
        for (final int slot : cabinet.computerSlots()) {
            final UUID node = ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(slot));
            if (node == null || !registered.contains(node)) {
                continue;
            }
            final Host server = server(cabinet, slot, new NodeUuid(node));
            out.add(server);
            if (server.running()) {
                guests(out, cabinet, slot, cabinet.unitHost(slot), server.node(), server.hostname());
            }
        }
    }

    /* The server in the cabinet's {@code slot} as a computer of its own, on or off. */
    private static Host server(final AbstractServerHostBlockEntity cabinet, final int slot, final NodeUuid node) {
        final OsDef os = cabinet.unitHost(slot).installedOs();
        return new Host(cabinet, slot, node, cabinet.unitName(slot), cabinet.hostnameOf(slot),
                cabinet.consoleOf(slot), os == null ? null : os.id(), 0, cabinet.unitRunning(slot), null);
    }

    /* Whether a guest or zone still runs on its machine, which is still on, under the same name and node. */
    private static boolean guestHolds(final Host host) {
        final Optional<IOsHost> machine = host.machineHost();
        final NodeUuid machineNode = host.slot() >= 0 && host.block() instanceof AbstractServerHostBlockEntity cabinet
                ? nodeOf(cabinet, host.slot())
                : host.block() instanceof AbstractComputerBlockEntity computer ? computer.nodeUuid() : null;
        return machine.isPresent() && machineNode != null && machine.get().isRunning()
                && guestRuns(machine.get(), machineNode, host);
    }

    /* The node of the server in the cabinet's {@code slot}, null when there is none. */
    @Nullable
    private static NodeUuid nodeOf(final AbstractServerHostBlockEntity cabinet, final int slot) {
        final UUID node = ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(slot));
        return node == null ? null : new NodeUuid(node);
    }

    /* Whether the cabinet's slot still holds {@code host}'s server, by its node, hostname and power. */
    private static boolean serverHolds(final AbstractServerHostBlockEntity cabinet, final Host host) {
        final int slot = host.slot();
        return host.node().value().equals(ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(slot)))
                && cabinet.hostnameOf(slot).equals(host.hostname())
                && cabinet.unitRunning(slot) == host.running();
    }

    /*
     * The running virtual machines and zones of {@code machine}, each a computer of the network: a node of its own,
     * made from its machine's and its number, so its lease stays its own; its name as its hostname; described as the
     * machine's guest or zone, in the same block and slot as its machine. They run inside their machine.
     */
    private static void guests(final List<Host> out, final BlockEntity block, final int slot, final IOsHost machine,
                               final NodeUuid hostNode, final String hostHostname) {
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            if (guest.running()) {
                out.add(new Host(block, slot, childNode(hostNode, VM, guest.number()),
                        GUEST_OF.with(hostHostname).english(), childName(guest.name(), VM, guest.number()),
                        null, ResourceLocation.tryParse(guest.systemId()), 0, true, GuestKey.vm(guest.number())));
            }
        }
        for (final ZoneDef zone : Zones.of(machine)) {
            if (zone.state() == ZoneDef.State.RUNNING) {
                out.add(new Host(block, slot, childNode(hostNode, ZONE, zone.number()),
                        ZONE_OF.with(hostHostname).english(), childName(zone.name(), ZONE, zone.number()),
                        null, machine.installedOs() == null ? null : machine.installedOs().id(), 0, true,
                        GuestKey.zone(zone.number())));
            }
        }
    }

    /*
     * Whether {@code host}, a guest or zone of {@code machine}, still runs on it under the same name and node; by
     * name first, which is cheap, so only the one that may match has its node worked out.
     */
    private static boolean guestRuns(final IOsHost machine, final NodeUuid hostNode, final Host host) {
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            if (guest.running() && childName(guest.name(), VM, guest.number()).equals(host.hostname())
                    && childNode(hostNode, VM, guest.number()).equals(host.node())) {
                return true;
            }
        }
        for (final ZoneDef zone : Zones.of(machine)) {
            if (zone.state() == ZoneDef.State.RUNNING
                    && childName(zone.name(), ZONE, zone.number()).equals(host.hostname())
                    && childNode(hostNode, ZONE, zone.number()).equals(host.node())) {
                return true;
            }
        }
        return false;
    }

    /* A guest's node: the same every time for one machine's guest of one number, and no other's. */
    private static NodeUuid childNode(final NodeUuid host, final String kind, final int number) {
        return new NodeUuid(UUID.nameUUIDFromBytes((host.value() + "/" + kind + "/" + number)
                .getBytes(StandardCharsets.UTF_8)));
    }

    /* A guest's hostname: its name as a hostname, or its kind and number when its name makes none. */
    private static String childName(final String name, final String kind, final int number) {
        final String normalized = Hostnames.normalize(name);
        return Hostnames.valid(normalized) ? normalized : kind + "-" + number;
    }
}
