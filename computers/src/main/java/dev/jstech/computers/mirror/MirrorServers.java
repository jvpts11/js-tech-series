/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Mirror Servers of a network (computers/docs/design/internet.md): the computers that have the Mirror Server
 * installed and running, each serving what its disk's mirror folder holds at its own address. Any computer of the
 * network may be one: a machine, a server in a rack, or a guest of one.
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
            final Optional<IOsHost> os = host.osHost();
            if (host.running() && os.isPresent() && serves(os.get())) {
                out.add(new Served(host.hostname().toLowerCase(Locale.ROOT),
                        host.address(level, network).ipv4().toString(), host, network));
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
    public static boolean serves(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return machine.isRunning() && console != null && console.isInstalled(PROGRAM.toString())
                && !machine.serviceEnded(PROGRAM);
    }

    /**
     * A Mirror Server: the name it answers to, its address and its computer.
     *
     * @param hostname its computer's name, as the mirror is reached by
     * @param ipv4     its address on its network
     * @param host     its computer, as its network lists it
     * @param network  its network
     */
    public record Served(String hostname, String ipv4, NetworkHosts.Host host, @Nullable NetworkUuid network) {

        /**
         * Does {@code work} on a shell of its computer, run as that computer the whole time, so a server in a rack
         * reads and writes its own mirror folder.
         */
        public <T> T onIt(final ServerLevel level, final Function<ServerCliComputer, T> work) {
            return host.inShell(level, work).orElseThrow();
        }

        /** Its computer as a machine of its own. */
        public IOsHost os() {
            return host.osHost().orElseThrow();
        }

        /** Its computer's node, which no other computer of any network shares. */
        public NodeUuid node() {
            return host.node();
        }

        /** Whether {@code other} is a Mirror Server on the same computer. */
        public boolean sameComputer(final Served other) {
            return node().equals(other.node());
        }

        /** What its mirror holds of {@code repository}, by package name. */
        public Map<String, MirrorIndex.Entry> held(final ServerLevel level, final MirrorRepository repository) {
            return onIt(level, shell -> MirrorDisk.held(shell, repository));
        }

        /** What its mirror holds of every repository it holds anything of. */
        public Map<MirrorRepository, Map<String, MirrorIndex.Entry>> holdings(final ServerLevel level) {
            return onIt(level, MirrorDisk::holdings);
        }

        /** The address of the mirror it syncs from, empty when none was chosen. */
        public String upstream(final ServerLevel level) {
            return onIt(level, MirrorDisk::upstream);
        }
    }
}
