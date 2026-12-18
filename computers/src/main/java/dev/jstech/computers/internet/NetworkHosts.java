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
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Every computer of a network that holds an address and a hostname (computers/docs/design/internet.md): each machine,
 * and each server in a rack or a floor-standing cabinet on its own, as every computer is one, with its own node, name,
 * hostname and system; and each running virtual machine and Solarix zone of a machine, which are computers of the
 * network too, with an address and a hostname of their own, described as guests of the machine they run on. What the
 * network's DNS, its addresses, its tools and its name conflicts are made of.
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
     * @param slot         its slot in the cabinet, -1 for a machine that is its own block
     * @param node         its node, which its lease is held for
     * @param description  the name a player gave it, empty for none
     * @param hostname     the name the network knows it by
     * @param console      its system's state, where its chosen hostname is kept; null for none
     * @param os           its system, null while it has none
     * @param reservedHost the network's own host number it holds (the WAN Gateway's, the Mainframe's), 0 for a lease
     * @param running      whether it is on, which is when it answers
     */
    public record Host(BlockEntity block, int slot, NodeUuid node, String description, String hostname,
                       @Nullable ComputerConsoleState console, @Nullable ResourceLocation os, int reservedHost,
                       boolean running) {

        /** The machine itself, when this computer is a block of its own; empty for a server in a cabinet. */
        public Optional<AbstractComputerBlockEntity> machine() {
            return block instanceof AbstractComputerBlockEntity computer ? Optional.of(computer) : Optional.empty();
        }

        /** Its addresses on {@code network}, leasing one from the Mainframe as it asks. */
        public MachineAddresses.Address address(final ServerLevel level, final NetworkUuid network) {
            return MachineAddresses.of(level.getServer(), network, node, os, reservedHost);
        }

        /** Its full name on {@code network}: its hostname in the network's zone. */
        public String fqdn(final ServerLevel level, final NetworkUuid network) {
            return hostname + "." + NetworkDns.zone(level.getServer(), network);
        }

        /** Whether its block is still in the world, which an index built before it went cannot know. */
        public boolean present() {
            return !block.isRemoved();
        }
    }

    /** Every loaded computer of {@code network}, servers in their cabinets each on its own. */
    public static List<Host> on(final ServerLevel asking, final NetworkUuid network) {
        // A network linked from another dimension keeps its computers there.
        final ServerLevel level = DataWires.homeOf(asking, network);
        final Set<UUID> registered = new HashSet<>();
        NetworkSystem.get(level).serversOf(network).forEach(server -> registered.add(server.nodeUuid().value()));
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
     * Whether {@code host}, as an index keeps it, is still what its block says: in the world, the same node in the
     * same slot, with the same hostname, on or off as it was, and a guest still among those its machine runs. Asks the
     * one block, never the network.
     */
    static boolean holds(final Host host) {
        if (!host.present()) {
            return false;
        }
        if (host.slot() >= 0) {
            return host.block() instanceof AbstractServerHostBlockEntity cabinet && serverHolds(cabinet, host);
        }
        if (!(host.block() instanceof AbstractComputerBlockEntity computer)
                || !(host.block() instanceof IComputerTerminalHost terminal) || computer.nodeUuid() == null) {
            return false;
        }
        if (host.node().equals(computer.nodeUuid())) {
            return terminal.hostname().equals(host.hostname()) && terminal.computerRunning() == host.running();
        }
        return terminal.computerRunning() && computer instanceof IOsHost machine
                && guestRuns(machine, computer.nodeUuid(), host);
    }

    /* The machine as a computer of the network, and, while it runs, its running guests and zones. */
    private static void addMachine(final List<Host> out, final AbstractComputerBlockEntity computer,
                                   final IComputerTerminalHost terminal) {
        out.add(new Host(computer, -1, computer.nodeUuid(), computer.customName(), terminal.hostname(),
                terminal.console(), computer.installedOsId(), MachineAddresses.reservedHost(computer),
                terminal.computerRunning()));
        if (computer instanceof IOsHost machine && computer.nodeUuid() != null && terminal.computerRunning()) {
            guests(out, computer, machine, computer.nodeUuid(), terminal);
        }
    }

    /* Each server of the cabinet the network has registered, as a computer of its own. */
    private static void addCabinetServers(final List<Host> out, final AbstractServerHostBlockEntity cabinet,
                                          final Set<UUID> registered) {
        for (final int slot : cabinet.computerSlots()) {
            final UUID node = ServerItem.nodeUuid(cabinet.getServers().getStackInSlot(slot));
            if (node == null || !registered.contains(node)) {
                continue;
            }
            final OsDef os = cabinet.unitHost(slot).installedOs();
            out.add(new Host(cabinet, slot, new NodeUuid(node), cabinet.unitName(slot), cabinet.hostnameOf(slot),
                    cabinet.consoleOf(slot), os == null ? null : os.id(), 0, cabinet.unitRunning(slot)));
        }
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
     * machine's guest or zone. They answer through their machine, which runs them.
     */
    private static void guests(final List<Host> out, final BlockEntity block, final IOsHost machine,
                               final NodeUuid hostNode, final IComputerTerminalHost terminal) {
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            if (guest.running()) {
                out.add(new Host(block, -1, childNode(hostNode, VM, guest.number()),
                        GUEST_OF.with(terminal.hostname()).english(), childName(guest.name(), VM, guest.number()),
                        null, ResourceLocation.tryParse(guest.systemId()), 0, true));
            }
        }
        for (final ZoneDef zone : Zones.of(machine)) {
            if (zone.state() == ZoneDef.State.RUNNING) {
                out.add(new Host(block, -1, childNode(hostNode, ZONE, zone.number()),
                        ZONE_OF.with(terminal.hostname()).english(), childName(zone.name(), ZONE, zone.number()),
                        null, machine.installedOs() == null ? null : machine.installedOs().id(), 0, true));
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
