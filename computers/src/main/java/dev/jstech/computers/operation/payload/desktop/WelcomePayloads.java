/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.CachyHelloApp;
import dev.jstech.computers.client.os.ServerTasksApp;
import dev.jstech.computers.client.os.WelcomeApp;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.MachineAddresses;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.machine.ServerRoles;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.RequestWelcomePayload;
import dev.jstech.computers.operation.payload.ServerTasksPayload;
import dev.jstech.computers.operation.payload.WelcomePayload;
import dev.jstech.computers.operation.payload.WelcomeStartupPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.boot.WelcomeFacts;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The payloads of the welcome a system puts up the first time it comes up: what the machine is, and whether the
 * welcome is still wanted on later starts.
 *
 * <p>Everything the window shows is answered here, off the machine, at the moment it is asked.
 */
public final class WelcomePayloads {

    private WelcomePayloads() {
    }

    /**
     * Registers the payloads this class handles. The welcome may be asked after by a player who sees it only on a
     * monitor's face in the world: it says only what the face shows anybody in sight of it.
     */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestWelcomePayload.TYPE, RequestWelcomePayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestWelcomePayload::hostPos), WelcomePayloads::handleRequest);
        registrar.playToClient(WelcomePayload.TYPE, WelcomePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> {
                    WelcomeApp.accept(payload);
                    // CachyOS's own welcome shows the same choice of coming up at the next start.
                    CachyHelloApp.accept(payload);
                }));
        ComputerAccess.accept(registrar, WelcomeStartupPayload.TYPE, WelcomeStartupPayload.STREAM_CODEC,
                ComputerAccess.machine(WelcomeStartupPayload::hostPos), WelcomePayloads::handleStartup);
        // A Frames server opens on what it does for the network rather than on a welcome.
        ComputerAccess.accept(registrar, ServerTasksPayload.Request.TYPE, ServerTasksPayload.Request.STREAM_CODEC,
                ComputerAccess.machineOrFace(ServerTasksPayload.Request::hostPos), WelcomePayloads::handleTasks);
        registrar.playToClient(ServerTasksPayload.TYPE, ServerTasksPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ServerTasksApp.accept(payload)));
    }

    private static void handleTasks(final ServerTasksPayload.Request payload, final ServerPlayer player,
                                    final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer && computer.console() != null) {
            PacketDistributor.sendToPlayer(player, new ServerTasksPayload(payload.hostPos(),
                    Installers.machineName(computer), ServerRoles.of(computer, level), set(computer, level),
                    Installers.mirrorHost(computer, level), computer.systemWelcome().showAtStartup()));
        }
    }

    /* How a server is set: its address and the name its network goes by, its remote control and its firewall. */
    private static ServerTasksPayload.Facts set(final IOsHost computer, final ServerLevel level) {
        final NetworkUuid network = computer.networkUuid();
        final Firewall firewall = computer.console().firewall();
        final boolean remote = computer.console().settings().remoteAllowed();
        if (network == null) {
            return new ServerTasksPayload.Facts("", false, "", remote, firewall.on(), firewall.rules().size());
        }
        final MachineAddresses.Address address = MachineAddresses.of(level.getServer(), network, computer.nodeUuid(),
                computer.installedOsId(), computer instanceof AbstractComputerBlockEntity machine
                        ? MachineAddresses.reservedHost(machine) : 0);
        final List<OwnDomain> domains = Domains.of(level.getServer(), network);
        return new ServerTasksPayload.Facts(address.ipv4().toString(), address.fixed(), domains.isEmpty() ? ""
                : domains.getFirst().name(), remote, firewall.on(), firewall.rules().size());
    }

    private static void handleRequest(final RequestWelcomePayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        PacketDistributor.sendToPlayer(player, facts(computer, level, payload));
    }

    private static void handleStartup(final WelcomeStartupPayload payload, final ServerPlayer player,
                                      final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer) {
            computer.setSystemWelcome(computer.systemWelcome().showingAtStartup(payload.show()));
        }
    }

    /** The machine as it stands, which is the whole of what a welcome is allowed to say. */
    private static WelcomePayload facts(final IOsHost computer, final ServerLevel level,
                                        final RequestWelcomePayload payload) {
        final OsDef system = computer.installedOs();
        final String mirror = Installers.mirrorHost(computer, level);
        final String network = Installers.networkHost(computer, level);
        return new WelcomePayload(payload.hostPos(), Installers.machineName(computer), cpuText(computer),
                (int) Math.min(Integer.MAX_VALUE, computer.ramTotalMb()),
                system == null ? "" : system.displayName(), WelcomeFacts.bootedSlot(computer),
                WelcomeFacts.bootedDisk(computer), WelcomeFacts.others(computer), network, mirror,
                computer.systemWelcome().showAtStartup(),
                WelcomeFacts.tips(computer, mirror, !network.isEmpty()));
    }

    /**
     * The processor really in the machine, by its own model, not the clock it happens to run at, as text each player
     * reads in their own language; one soldered to the board is no item, and the machine itself names it.
     */
    static Text cpuText(final IOsHost computer) {
        final ItemStack chip = cpuStack(computer);
        return chip.isEmpty() ? computer.solderedParts().processor() : GameText.of(chip.getHoverName());
    }

    /* The first processor seated in the machine, a server in a rack as much as a desk computer, or nothing. */
    private static ItemStack cpuStack(final IOsHost computer) {
        for (final ItemStack part : computer.hardwareStacks()) {
            if (!part.isEmpty() && HardwareRegistry.cpu(part) != null) {
                return part;
            }
        }
        return ItemStack.EMPTY;
    }
}
