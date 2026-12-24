/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.cluster;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Pakard's Serviceward on PK-UX (computers/docs/design/operating-systems.md): a cluster of servers, its nodes in their
 * order, and its packages, each a service the cluster keeps running. A package runs on the first node of the order
 * that answers and has it installed; when that node falls, the next takes it, and the network's clients reach it
 * there, so its work goes on. Worked out whenever it is asked, from how the nodes stand then.
 */
public final class Serviceward {

    private Serviceward() {
    }

    /** A node of the cluster: its name and whether it answers. */
    public record Node(String name, boolean up) {
    }

    /**
     * A package: its service, where it runs, whether it moved off its first node, and whether any node runs it.
     *
     * @param service the service's id
     * @param on      the node running it, empty when none does
     * @param first   the first node of the order that has it, where it runs when all is well
     */
    public record Package(String service, String on, String first) {

        /** Whether some node runs it. */
        public boolean up() {
            return !on.isEmpty();
        }

        /** Whether it runs away from its first node, which fell. */
        public boolean moved() {
            return up() && !on.equals(first);
        }
    }

    /**
     * The cluster as it stands now.
     *
     * @param name     the cluster's name, empty for none
     * @param nodes    its nodes, in their order
     * @param packages its packages
     */
    public record View(String name, List<Node> nodes, List<Package> packages) {
    }

    /** The cluster {@code machine} defines, its nodes found on its network and asked how they stand. */
    public static View view(final ServerLevel level, final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        if (console == null || !(machine instanceof IComputerTerminalHost terminal)
                || console.settings().clusterName().isEmpty()) {
            return new View("", List.of(), List.of());
        }
        final ComputerSettings settings = console.settings();
        // Every server of a rack on its own: a node is one of them, whichever the rack's monitor shows.
        final Map<String, NetworkHosts.Host> network = new RemoteComputerService(terminal, level).computers();
        final List<Node> nodes = new ArrayList<>();
        for (final String name : settings.clusterNodes()) {
            final IOsHost node = node(machine, terminal, name, network);
            nodes.add(new Node(name, node != null && node.isRunning()));
        }
        final List<Package> packages = new ArrayList<>();
        for (final String service : settings.clusterPackages()) {
            String on = "";
            String first = "";
            for (final String name : settings.clusterNodes()) {
                final IOsHost node = node(machine, terminal, name, network);
                if (node == null || node.console() == null || !node.console().isInstalled(service)) {
                    continue;
                }
                if (first.isEmpty()) {
                    first = name;
                }
                if (node.isRunning()) {
                    on = name;
                    break;
                }
            }
            packages.add(new Package(service, on, first));
        }
        return new View(settings.clusterName(), nodes, packages);
    }

    /* The node named {@code name}: this machine itself, or one of its network. */
    @Nullable
    private static IOsHost node(final IOsHost self, final IComputerTerminalHost terminal, final String name,
                                final Map<String, NetworkHosts.Host> network) {
        if (terminal.hostname().equals(name)) {
            return self;
        }
        final NetworkHosts.Host found = network.get(name);
        return found == null ? null : found.osHost().orElse(null);
    }
}
