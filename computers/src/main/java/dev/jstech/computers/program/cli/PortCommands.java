/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.machine.PortService;
import dev.jstech.computers.machine.PortTraffic;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.vm.program.ComponentValues;
import dev.jstech.computers.vm.program.PortNumbers;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What a system's tools say of its programs' ports (computers/docs/design/internet.md): {@code netstat}, the ports
 * listened on and the connections open, in each system's own table, and {@code nc}, which asks whether a computer's
 * port is open, or sends it one message.
 */
@TextHolder
final class PortCommands {

    private static final TextKey NOT_ON_NETWORK = TextKey.of("jsc.cli.ports.not_on_network",
            "this computer is on no network: it has no address");
    private static final TextKey NETSTAT = TextKey.of("jsc.cli.ports.netstat",
            "show the ports listened on and the connections open");
    private static final TextKey NC = TextKey.of("jsc.cli.ports.nc",
            "ask whether a port is open, or send it a message");
    private static final TextKey NC_PROBE = TextKey.of("jsc.cli.ports.nc.probe",
            "says whether a program of srv-web listens on port 7000");
    private static final TextKey NC_SEND = TextKey.of("jsc.cli.ports.nc.send",
            "sends one message to the program bound to port 5000");
    /** The systems with their own netstat here; OpenBSD's has its own. */
    private static final CommandScope NETSTAT_SCOPE = CommandScope.on(Platform.FRAMES, Platform.LINUX,
            Platform.FREEBSD, Platform.NETBSD, Platform.UNIX, Platform.SOLARIX, Platform.PK_UX)
            .needing(CommandScope.Need.NETWORK);
    private static final CommandScope NC_SCOPE = CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD,
            Platform.NETBSD, Platform.SOLARIX, Platform.PK_UX).needing(CommandScope.Need.NETWORK);
    private static final String FRAMES_ROW = "  %-7s%-23s%-23s%s";
    private static final String LINUX_ROW = "%-5s %6d %6d %-23s %-23s %-11s %s";
    /** The BSDs' row, as OpenBSD's netstat writes it too. */
    static final String BSD_ROW = "%-5s %6s %6s  %-22s %-22s %s";

    private PortCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Netstat(), new Nc());
    }

    /**
     * The BSD rows of the ports the programs of {@code host} listen on (with {@code all}) and of their connections,
     * as {@code netstat} writes them on a BSD: an address and its port joined by a dot, any address a star.
     */
    static List<String> bsdRows(final Object host, final boolean all) {
        final List<String> rows = new ArrayList<>();
        final Optional<NetTools.Self> self = NetTools.self(host);
        final MachinePrograms programs = host instanceof IOsHost machine ? machine.programs() : null;
        if (self.isEmpty() || programs == null) {
            return rows;
        }
        final String own = self.get().address().ipv4().toString();
        for (final PortTraffic.Open open : PortTraffic.connectionsOf(programs)) {
            rows.add(String.format(Locale.ROOT, BSD_ROW, "tcp", 0, 0, own + "." + open.localPort(),
                    open.remote() + "." + open.remotePort(), open.open() ? "ESTABLISHED" : "SYN_SENT"));
        }
        if (all) {
            for (final MachinePrograms.OpenPort port : programs.openPorts()) {
                rows.add(String.format(Locale.ROOT, BSD_ROW, port.datagrams() ? "udp" : "tcp", 0, 0,
                        "*." + port.port(), "*.*", port.datagrams() ? "" : "LISTEN"));
            }
        }
        return rows;
    }

    /** netstat: the machine's connections, and with -a the ports its programs listen on, in its system's table. */
    static final class Netstat implements ICliCommand {

        @Override public String name() { return "netstat"; }

        @Override public Text summary() { return NETSTAT.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return NETSTAT_SCOPE; }

        @Override public Text usage() { return Text.literal("[-a] [-n] [-l] [-p] [-t] [-u]"); }

        @Override public List<Example> examples() {
            return List.of(new Example("netstat -a"));
        }

        @Override public void run(final CliContext ctx) {
            final Object host = ctx.computer().hostBlock();
            final Optional<NetTools.Self> self = NetTools.self(host);
            final MachinePrograms programs = host instanceof IOsHost machine ? machine.programs() : null;
            if (self.isEmpty() || programs == null) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            final String flags = String.join("", ctx.args()).replace("-", "").toLowerCase(Locale.ROOT);
            final boolean all = flags.contains("a");
            final Platform platform = ctx.computer().platform();
            if (platform == Platform.FRAMES) {
                frames(ctx, self.get(), programs, all);
            } else if (platform == Platform.FREEBSD || platform == Platform.NETBSD) {
                ctx.out().line(all ? "Active Internet connections (including servers)"
                        : "Active Internet connections");
                ctx.out().line(String.format(Locale.ROOT, BSD_ROW, "Proto", "Recv-Q", "Send-Q", "Local Address",
                        "Foreign Address", "(state)"));
                bsdRows(host, all).forEach(ctx.out()::line);
            } else {
                unix(ctx, self.get(), programs, flags);
            }
        }

        private static void frames(final CliContext ctx, final NetTools.Self self, final MachinePrograms programs,
                                   final boolean all) {
            final String own = self.address().ipv4().toString();
            ctx.out().blank();
            ctx.out().line("Active Connections");
            ctx.out().blank();
            ctx.out().line(String.format(Locale.ROOT, FRAMES_ROW, "Proto", "Local Address", "Foreign Address",
                    "State"));
            if (all) {
                for (final MachinePrograms.OpenPort port : programs.openPorts()) {
                    ctx.out().line(String.format(Locale.ROOT, FRAMES_ROW, port.datagrams() ? "UDP" : "TCP",
                            "0.0.0.0:" + port.port(), port.datagrams() ? "*:*" : "0.0.0.0:0",
                            port.datagrams() ? "" : "LISTENING"));
                }
            }
            for (final PortTraffic.Open open : PortTraffic.connectionsOf(programs)) {
                ctx.out().line(String.format(Locale.ROOT, FRAMES_ROW, "TCP", own + ":" + open.localPort(),
                        open.remote() + ":" + open.remotePort(), open.open() ? "ESTABLISHED" : "SYN_SENT"));
            }
        }

        private static void unix(final CliContext ctx, final NetTools.Self self, final MachinePrograms programs,
                                 final String flags) {
            final boolean listening = flags.contains("l");
            final boolean all = flags.contains("a") || listening;
            final boolean onlyTcp = flags.contains("t") && !flags.contains("u");
            final boolean onlyUdp = flags.contains("u") && !flags.contains("t");
            final boolean named = flags.contains("p");
            final String own = self.address().ipv4().toString();
            ctx.out().line(listening ? "Active Internet connections (only servers)"
                    : all ? "Active Internet connections (servers and established)" : "Active Internet connections"
                    + " (w/o servers)");
            ctx.out().line(String.format(Locale.ROOT, "%-5s %6s %6s %-23s %-23s %-11s %s", "Proto", "Recv-Q",
                    "Send-Q", "Local Address", "Foreign Address", "State", named ? "PID/Program name" : "").strip());
            if (all) {
                for (final MachinePrograms.OpenPort port : programs.openPorts()) {
                    if (port.datagrams() ? onlyTcp : onlyUdp) {
                        continue;
                    }
                    ctx.out().line(String.format(Locale.ROOT, LINUX_ROW, port.datagrams() ? "udp" : "tcp", 0, 0,
                            "0.0.0.0:" + port.port(), "0.0.0.0:*", port.datagrams() ? "" : "LISTEN",
                            named ? port.program() + "/" + port.name() : "").strip());
                }
            }
            if (listening || onlyUdp) {
                return;
            }
            for (final PortTraffic.Open open : PortTraffic.connectionsOf(programs)) {
                ctx.out().line(String.format(Locale.ROOT, LINUX_ROW, "tcp", 0, 0, own + ":" + open.localPort(),
                        open.remote() + ":" + open.remotePort(), open.open() ? "ESTABLISHED" : "SYN_SENT",
                        named ? String.valueOf(open.program()) : "").strip());
            }
        }
    }

    /**
     * nc: with -z, whether a program of a computer listens on a port, as a connection asked for there would find; with
     * -u and a message, the message sent once to the program bound to a port, as {@code echo message | nc -u} does.
     */
    static final class Nc implements ICliCommand {

        @Override public String name() { return "nc"; }

        @Override public Text summary() { return NC.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return NC_SCOPE; }

        @Override public Text usage() { return Text.literal("[-z] [-v] [-u] host port [message]"); }

        @Override public Offered next(final WordAt at) {
            return at.following("[-z] [-v] [-u] <host> <port> [<message>]");
        }

        @Override public List<Example> examples() {
            return List.of(new Example("nc -zv srv-web 7000", NC_PROBE.text()),
                    new Example("nc -u srv-web 5000 hello", NC_SEND.text()));
        }

        @Override public void run(final CliContext ctx) {
            final Call call = Call.of(ctx.args());
            if (call.words().size() < 2) {
                ctx.out().error("usage: nc " + usage().english());
                return;
            }
            final String target = call.words().getFirst();
            final int port = portOf(ctx, call.words().get(1));
            if (port < 0) {
                return;
            }
            final Object host = ctx.computer().hostBlock();
            final Optional<NetTools.Self> self = NetTools.self(host);
            final Optional<NetworkHosts.Host> sender = self.flatMap(NetTools::hostOf);
            if (sender.isEmpty()) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            if (call.sends()) {
                send(ctx, host, target, port, String.join(" ", call.words().subList(2, call.words().size())));
                return;
            }
            probe(ctx, self.get(), sender.get(), target, port, call.udp());
        }

        /* The port {@code typed} names, or -1 once it has said that it names none. */
        private static int portOf(final CliContext ctx, final String typed) {
            final int port;
            try {
                port = Integer.parseInt(typed);
            } catch (final NumberFormatException notANumber) {
                ctx.out().error("nc: port number invalid: " + typed);
                return -1;
            }
            if (port < PortNumbers.FIRST || port > PortNumbers.LAST) {
                ctx.out().error("nc: port number invalid: " + port);
                return -1;
            }
            return port;
        }

        /* Says whether a program of {@code target} listens on {@code port}, as a connection asked for would find. */
        private static void probe(final CliContext ctx, final NetTools.Self self, final NetworkHosts.Host sender,
                                  final String target, final int port, final boolean udp) {
            final PortRoutes.Found found = PortRoutes.route(self.level(), self.network(), sender, false, target, port,
                    udp ? PortProtocol.UDP : PortProtocol.TCP);
            final PortRoutes.Route route = found.route();
            final MachinePrograms there = route == null ? null : PortService.programsOf(route.host());
            final String kind = udp ? "udp" : "tcp";
            if (there != null && there.portTaken(route.port(), udp, 0)) {
                ctx.out().ok("Connection to " + target + " " + port + " port [" + kind + "/*] succeeded!");
                return;
            }
            final String why = found.refusalText().isEmpty() ? "Connection refused" : found.refusalText();
            ctx.out().error("nc: connect to " + target + " port " + port + " (" + kind + ") failed: " + why);
        }

        /* Sends {@code message} once to {@code port} of {@code target}, from this machine's programs' service. */
        private static void send(final CliContext ctx, final Object host, final String target, final int port,
                                 final String message) {
            final MachineServices services = host instanceof IOsHost machine ? machine.services() : null;
            final PortService ports = services == null ? null : services.ports();
            if (ports == null) {
                ctx.out().error(NOT_ON_NETWORK);
                return;
            }
            final PortService.Sent sent = ports.sendTo(target, port, 0, ComponentValues.encode(message));
            if (sent.refusal() != null) {
                ctx.out().error("nc: " + sent.refusal().english());
            }
        }

        /*
         * What was typed: -z to ask whether a port is open, -u for datagrams, among the flags before the first word;
         * then the host, the port and, for a message sent, its words.
         */
        private record Call(boolean probe, boolean udp, List<String> words) {

            private Call {
                words = List.copyOf(words);
            }

            static Call of(final List<String> args) {
                boolean probe = false;
                boolean udp = false;
                final List<String> words = new ArrayList<>();
                for (final String arg : args) {
                    if (arg.startsWith("-") && words.isEmpty()) {
                        probe |= arg.indexOf('z') >= 0;
                        udp |= arg.indexOf('u') >= 0;
                    } else {
                        words.add(arg);
                    }
                }
                return new Call(probe, udp, words);
            }

            /* Whether it sends a message, as {@code echo message | nc -u} does, rather than asking. */
            boolean sends() {
                return !probe && udp && words.size() > 2;
            }
        }
    }
}
