/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.dialup.DialUpCall;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The computers a remote desktop program offers (computers/docs/design/programs.md): the ones connected to last first,
 * then every computer of this one's network by the name its owner gave it, its full name and its address, then those
 * of the networks it reaches by federation. The last connected to are kept in a file of the computer's own.
 */
public final class RemoteTargets {

    /** How many of the last connected to are kept. */
    public static final int RECENTS = 8;
    private static final String UNIX_FILE = "/etc/remote-desktop.recent";
    private static final String FRAMES_FILE = RemoteAccess.FRAMES_FOLDER + "\\recent.txt";

    private RemoteTargets() {
    }

    /**
     * What {@code local} offers to connect to: any computer with a system of its own, a machine that is its own block
     * or the server its rack shows, which reaches the same network by the same names.
     */
    public static List<Target> of(final ServerLevel level, final IOsHost local) {
        final List<Target> out = new ArrayList<>();
        final NetworkUuid network = local.networkUuid();
        if (network == null) {
            return out;
        }
        final String zone = NetworkDns.zone(level.getServer(), network);
        final List<String> recent = recents(level, local);
        final List<Target> found = new ArrayList<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.node().equals(local.nodeUuid()) || !host.running()) {
                continue;
            }
            found.add(new Target(host.description().isBlank() ? host.hostname() : host.description(),
                    host.hostname().toLowerCase(Locale.ROOT) + "." + zone,
                    host.address(level, network).ipv4().toString(), false, false, "", waits(host)));
        }
        // A network reached over this computer's telephone call is reached by the number it dialled.
        final BlockEntity block = local.block();
        final BlockPos here = block == null ? null : block.getBlockPos();
        final Optional<DialUpCall> call = here == null ? Optional.empty()
                : DialUpCalls.of(level).callOf(here).filter(DialUpCall::up);
        final NetworkUuid called = call.map(up -> network.equals(up.callerNetwork()) ? up.answerNetwork()
                : up.callerNetwork()).orElse(null);
        final String number = call.map(up -> DialUpCalls.farNumber(up, here)).orElse("");
        for (final NetworkUuid far : NetworkDns.reached(level, network)) {
            final String farZone = NetworkDns.zone(level.getServer(), far);
            for (final NetworkHosts.Host host : HostIndex.hostsOf(level, far)) {
                if (host.running()) {
                    found.add(new Target(host.description().isBlank() ? host.hostname() : host.description(),
                            host.hostname().toLowerCase(Locale.ROOT) + "." + farZone, "", true, false,
                            far.equals(called) ? number : "", waits(host)));
                }
            }
        }
        for (final String name : recent) {
            for (final Target target : found) {
                // Connected to once by its name and once by its full name, it is one computer still.
                if ((target.fullName().equalsIgnoreCase(name) || target.name().equalsIgnoreCase(name))
                        && out.stream().noneMatch(seen -> seen.fullName().equals(target.fullName()))) {
                    out.add(new Target(target.name(), target.fullName(), target.address(), target.federated(), true,
                            target.number(), target.waits()));
                }
            }
        }
        for (final Target target : found) {
            if (out.stream().noneMatch(seen -> seen.fullName().equals(target.fullName()))) {
                out.add(target);
            }
        }
        return out;
    }

    /** Remembers {@code target} as the last connected to from {@code local}. */
    public static void remember(final ServerLevel level, final IOsHost local, final String target) {
        if (!(local instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final Set<String> kept = new LinkedHashSet<>();
        kept.add(target.trim().toLowerCase(Locale.ROOT));
        kept.addAll(recents(level, local));
        final List<String> trimmed = new ArrayList<>(kept).subList(0, Math.min(RECENTS, kept.size()));
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        RemoteConnect.makeFolder(shell);
        shell.writeFile(fileOf(shell), String.join("\n", trimmed) + "\n");
    }

    private static boolean waits(final NetworkHosts.Host host) {
        return host.console() != null && host.console().isInstalled(RemoteConnect.PC_ELSEWHERE);
    }

    private static List<String> recents(final ServerLevel level, final IOsHost local) {
        if (!(local instanceof IComputerTerminalHost terminal)) {
            return List.of();
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        final ICliComputer.FsResult read = shell.readFile(fileOf(shell));
        final List<String> out = new ArrayList<>();
        if (read.ok()) {
            for (final String line : read.message().english().split("\n")) {
                if (!line.isBlank()) {
                    out.add(line.trim());
                }
            }
        }
        return out;
    }

    private static String fileOf(final ServerCliComputer shell) {
        return shell.shellFamily() == ShellFamily.DOS ? FRAMES_FILE : UNIX_FILE;
    }

    /**
     * A computer to connect to.
     *
     * @param name      the name its owner gave it, else its hostname
     * @param fullName  its full name
     * @param address   its address on this network, empty for one federated
     * @param federated whether it is on another network
     * @param recent    whether it was connected to lately
     * @param number    the telephone number its network is reached at, over this computer's call; empty for none
     * @param waits     whether PC Elsewhere waits for calls on it, which is what having PC Elsewhere on it does
     */
    public record Target(String name, String fullName, String address, boolean federated, boolean recent,
                         String number, boolean waits) {
    }
}
