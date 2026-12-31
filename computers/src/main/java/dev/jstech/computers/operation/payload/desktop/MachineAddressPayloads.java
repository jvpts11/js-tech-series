/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.client.os.SettingsApp;
import dev.jstech.computers.client.os.ThisPcApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.AddressActions;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * A computer's Address page in its Settings, on the server (computers/docs/design/internet.md): what it shows, and an
 * address fixed by hand or given back to the Mainframe's leases.
 */
public final class MachineAddressPayloads {

    private MachineAddressPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        // Only reads what the page shows, so a monitor's face in sight may ask too.
        ComputerAccess.accept(registrar, MachineAddressPayload.Request.TYPE, MachineAddressPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(MachineAddressPayload.Request::hostPos),
                (payload, player, level) -> tell(player, level, payload.hostPos(), Text.EMPTY));
        ComputerAccess.accept(registrar, MachineAddressPayload.Set.TYPE, MachineAddressPayload.Set.STREAM_CODEC,
                ComputerAccess.machine(MachineAddressPayload.Set::hostPos), MachineAddressPayloads::handleSet);
        registrar.playToClient(MachineAddressPayload.TYPE, MachineAddressPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> {
                    SettingsApp.acceptAddress(payload);
                    ThisPcApp.acceptAddress(payload);
                    NetworkInteractorApp.acceptAddress(payload);
                }));
    }

    /**
     * What the Address page of {@code machine} shows: a machine that is its own block, or the server its rack shows,
     * which has a name and an address of its own as every computer has.
     */
    public static MachineAddressPayload collect(final ServerLevel level, final IOsHost machine, final Text notice) {
        final NetworkUuid network = machine.networkUuid();
        final Optional<MachineAddresses.Address> address = addressOf(level, machine);
        final String hostname = machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
        if (network == null || address.isEmpty()) {
            // Off a network the computer still has its hostname, with no zone after it and no address.
            return new MachineAddressPayload(machine.hostAddress(), hostname, "", "", false, false, "", "", 0L,
                    notice, List.of());
        }
        final Ipv4 base = AddressPlan.privateBase(network.value());
        return new MachineAddressPayload(machine.hostAddress(), hostname + "." + NetworkDns.zone(level.getServer(),
                network), address.get().ipv4().toString(), address.get().ipv6(), address.get().fixed(),
                reserved(address.get().host()), AddressPlan.host(base, AddressPlan.GATEWAY).toString(),
                AddressPlan.host(base, AddressPlan.MAINFRAME).toString(),
                Addresses.renewsIn(level.getServer(), network, machine.nodeUuid()), notice,
                takenBesides(level, network, machine));
    }

    /* The hostnames the network's other computers hold, servers in their cabinets among them, each once. */
    private static List<String> takenBesides(final ServerLevel level, final NetworkUuid network,
                                             final IOsHost machine) {
        final Set<String> out = new TreeSet<>();
        for (final NetworkHosts.Host other : HostIndex.of(level, network).byNode().values()) {
            if (!other.node().equals(machine.nodeUuid())) {
                out.add(other.hostname());
            }
        }
        return List.copyOf(out);
    }

    private static void handleSet(final MachineAddressPayload.Set payload, final ServerPlayer player,
                                  final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) || machine.networkUuid() == null) {
            return;
        }
        // The network's own addresses are not set by hand: the page offers no choice, and a stray ask changes nothing.
        final Optional<MachineAddresses.Address> held = addressOf(level, machine);
        if (held.isEmpty() || reserved(held.get().host())) {
            tell(player, level, payload.hostPos(), Text.EMPTY);
            return;
        }
        final Text notice;
        if (payload.fixed()) {
            notice = AddressActions.fix(level, machine.networkUuid(), machine.nodeUuid(), payload.ipv4().strip(),
                    payload.prefix(), payload.gateway(), payload.dns()).orElse(Text.EMPTY);
        } else {
            Addresses.unfix(level.getServer(), machine.networkUuid(), machine.nodeUuid());
            notice = Text.EMPTY;
        }
        tell(player, level, payload.hostPos(), notice);
    }

    /*
     * {@code machine}'s addresses, or none while it is on no network. A server in a rack holds none of the numbers the
     * network keeps for its gateway and its Mainframe, which are machines that are their own blocks.
     */
    private static Optional<MachineAddresses.Address> addressOf(final ServerLevel level, final IOsHost machine) {
        if (machine instanceof AbstractComputerBlockEntity computer) {
            return MachineAddresses.of(level.getServer(), computer);
        }
        final NetworkUuid network = machine.networkUuid();
        return network == null ? Optional.empty() : Optional.of(MachineAddresses.of(level.getServer(), network,
                machine.nodeUuid(), machine.installedOsId(), 0));
    }

    private static boolean reserved(final int host) {
        return host == AddressPlan.GATEWAY || host == AddressPlan.MAINFRAME;
    }

    private static void tell(final ServerPlayer player, final ServerLevel level, final IHostAddress host,
                             final Text notice) {
        if (Hosts.at(level, host) instanceof IOsHost machine) {
            PacketDistributor.sendToPlayer(player, collect(level, machine, notice));
        }
    }
}
