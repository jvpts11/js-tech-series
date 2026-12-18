/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Mirror Servers of a network (computers/docs/design/internet.md): the computers that have the Mirror Server
 * installed and running, each serving what its disk's mirror folder holds at its own address.
 */
public final class MirrorServers {

    /** The Mirror Server program. */
    public static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "mirror_server");

    private MirrorServers() {
    }

    /** The Mirror Servers running on {@code network}, in the order its hosts are listed. */
    public static List<Served> on(final ServerLevel level, @Nullable final NetworkUuid network) {
        final List<Served> out = new ArrayList<>();
        if (network == null) {
            return out;
        }
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            final Optional<AbstractComputerBlockEntity> machine = host.machine();
            if (host.running() && machine.isPresent() && serves(machine.get())) {
                out.add(new Served(host.hostname().toLowerCase(Locale.ROOT),
                        host.address(level, network).ipv4().toString(), machine.get()));
            }
        }
        return out;
    }

    /** The Mirror Server of {@code network} that answers to {@code name}, if one does. */
    public static Optional<Served> named(final ServerLevel level, @Nullable final NetworkUuid network,
                                         final String name) {
        for (final Served served : on(level, network)) {
            if (served.hostname().equalsIgnoreCase(name)) {
                return Optional.of(served);
            }
        }
        return Optional.empty();
    }

    /** Whether {@code machine} runs the Mirror Server now: installed, up, and not stopped. */
    public static boolean serves(final AbstractComputerBlockEntity machine) {
        final ComputerConsoleState console = machine.console();
        return machine.isRunning() && console != null && console.isInstalled(PROGRAM.toString())
                && !machine.serviceEnded(PROGRAM) && machine instanceof IComputerTerminalHost;
    }

    /**
     * A Mirror Server: the name it answers to, its address and its computer.
     *
     * @param hostname its computer's name on the network
     * @param ipv4     its address on its network
     * @param machine  its computer
     */
    public record Served(String hostname, String ipv4, AbstractComputerBlockEntity machine) {

        /** A shell on its computer, to read and write its mirror folder. */
        public ServerCliComputer shell(final ServerLevel level) {
            return new ServerCliComputer((IComputerTerminalHost) machine, level);
        }
    }
}
