/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * The network tools every system has in its own words (computers/docs/design/internet.md): Frames' ipconfig and
 * tracert, Linux's ip, and ping, nslookup, dig and traceroute, each on the systems that have it.
 */
@TextHolder
final class InternetCommands {

    private static final TextKey NOT_ON_NETWORK = TextKey.of("jsc.cli.net.not_on_network",
            "this computer is on no network: it has no address");
    private static final TextKey IPCONFIG = TextKey.of("jsc.cli.net.ipconfig", "show this computer's addresses");
    private static final TextKey IP = TextKey.of("jsc.cli.net.ip", "show the addresses and the routes");
    private static final TextKey IFCONFIG = TextKey.of("jsc.cli.net.ifconfig",
            "show the network interfaces and their addresses");
    private static final TextKey PING = TextKey.of("jsc.cli.net.ping", "ask a computer whether it answers");
    private static final TextKey NSLOOKUP = TextKey.of("jsc.cli.net.nslookup", "ask the DNS what a name is");
    private static final TextKey DIG = TextKey.of("jsc.cli.net.dig", "ask the DNS for a name's records");
    private static final TextKey TRACE = TextKey.of("jsc.cli.net.trace", "show the networks on the way to a computer");
    private static final TextKey PING_EXAMPLE = TextKey.of("jsc.cli.net.ping.example",
            "asks the Mainframe, by its address, whether it answers");
    private static final TextKey NSLOOKUP_EXAMPLE = TextKey.of("jsc.cli.net.nslookup.example",
            "what the network's own domain answers with");
    private static final TextKey TRACE_EXAMPLE = TextKey.of("jsc.cli.net.trace.example",
            "the way to the Mainframe, one hop inside the network");
    private static final CommandScope ANY_NETWORKED = CommandScope.everywhere().needing(CommandScope.Need.NETWORK);
    private static final int PINGS = 4;
    /*
     * The most echoes one ping prints. They are all answered at once here, where a real one sends one a second, so a
     * count in the millions would be a wall of lines rather than a long wait.
     */
    private static final int MOST_PINGS = 100;
    /* The switches of ping that take a value after them, on a Unix and on Frames: the value is not the host. */
    private static final Set<String> WITH_A_VALUE = Set.of("-i", "-s", "-t", "-W", "-w", "-I", "-l", "-M", "-Q",
            "-S", "-m", "-p");
    private static final Set<String> FRAMES_WITH_A_VALUE = Set.of("-l", "-i", "-v", "-r", "-s", "-j", "-k", "-w",
            "-S");
    /* How the tools that ask after one computer are typed: its name, or its address. */
    private static final String TO_A_HOST = "<host>";

    private InternetCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Ipconfig(), new Ip(), new UnixIfconfig(), new Ping(), new Nslookup(), new Dig(),
                new Trace("tracert", Platform.FRAMES), new Trace("traceroute", null));
    }

    private static Optional<NetTools.Self> self(final CliContext ctx) {
        final Optional<NetTools.Self> self = NetTools.self(ctx.computer().hostBlock());
        if (self.isEmpty()) {
            ctx.out().error(NOT_ON_NETWORK);
        }
        return self;
    }

    private static String mask() {
        return "255.255.0.0";
    }

    private static String broadcast(final NetTools.Self self) {
        final Ipv4 base = AddressPlan.privateBase(self.network().value());
        return base.octet(0) + "." + base.octet(1) + ".255.255";
    }

    private static String ms(final double millis) {
        return String.format(Locale.ROOT, "%.1f", millis);
    }

    /** Frames' ipconfig: its adapter's addresses, the gateway, and with /all the name and the DNS server. */
    static final class Ipconfig implements ICliCommand {

        @Override public String name() { return "ipconfig"; }

        @Override public Text summary() { return IPCONFIG.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).needing(CommandScope.Need.NETWORK);
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[/all]");
        }

        @Override public void run(final CliContext ctx) {
            final boolean all = ctx.hasArgs() && ctx.arg(0).equalsIgnoreCase("/all");
            self(ctx).ifPresent(self -> show(ctx, self, all));
        }

        private static void show(final CliContext ctx, final NetTools.Self self, final boolean all) {
            ctx.out().line("Frames IP Configuration");
            ctx.out().blank();
            if (all) {
                ctx.out().line("   Host Name . . . . . . . . . . . . : " + ctx.computer().hostname());
                ctx.out().line("   Primary Dns Suffix  . . . . . . . : " + self.zone());
                ctx.out().blank();
            }
            ctx.out().line("Ethernet adapter Ethernet:");
            ctx.out().blank();
            ctx.out().line("   Connection-specific DNS Suffix  . : " + self.zone());
            if (!self.address().ipv6().isEmpty()) {
                ctx.out().line("   IPv6 Address. . . . . . . . . . . : " + self.address().ipv6());
            }
            ctx.out().line("   IPv4 Address. . . . . . . . . . . : " + self.address().ipv4());
            ctx.out().line("   Subnet Mask . . . . . . . . . . . : " + mask());
            ctx.out().line("   Default Gateway . . . . . . . . . : " + self.gateway());
            if (all) {
                ctx.out().line("   DHCP Enabled. . . . . . . . . . . : " + (self.address().fixed() ? "No" : "Yes"));
                ctx.out().line("   DNS Servers . . . . . . . . . . . : " + self.dns().ipv4());
            }
        }
    }

    /** Linux's ip: {@code ip addr} the interfaces and their addresses, {@code ip route} the way out. */
    static final class Ip implements ICliCommand {

        @Override public String name() { return "ip"; }

        @Override public Text summary() { return IP.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX).needing(CommandScope.Need.NETWORK);
        }

        @Override public List<Example> examples() {
            return List.of(new Example("ip addr"), new Example("ip route"));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[addr|route]");
        }

        @Override public void run(final CliContext ctx) {
            final String what = ctx.hasArgs() ? ctx.arg(0) : "addr";
            // ip takes any start of a word: r, ro and route all ask for the routes.
            final boolean routes = !what.isEmpty() && what.charAt(0) == 'r' && "route".startsWith(what);
            self(ctx).ifPresent(self -> {
                if (routes) {
                    route(ctx, self);
                } else {
                    addr(ctx, self);
                }
            });
        }

        private static void route(final CliContext ctx, final NetTools.Self self) {
            ctx.out().line("default via " + self.gateway() + " dev eth0 proto dhcp");
            final Ipv4 base = AddressPlan.privateBase(self.network().value());
            ctx.out().line(base + "/" + AddressPlan.PREFIX_LENGTH + " dev eth0 proto kernel scope link src "
                    + self.address().ipv4());
        }

        private static void addr(final CliContext ctx, final NetTools.Self self) {
            ctx.out().line("1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN");
            ctx.out().line("    inet 127.0.0.1/8 scope host lo");
            ctx.out().line("2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc fq_codel state UP");
            ctx.out().line("    inet " + self.address().ipv4() + "/" + AddressPlan.PREFIX_LENGTH + " brd "
                    + broadcast(self) + " scope global " + (self.address().fixed() ? "" : "dynamic ") + "eth0");
            if (!self.address().ipv6().isEmpty()) {
                ctx.out().line("    inet6 " + self.address().ipv6() + "/64 scope global dynamic");
            }
        }
    }

    /**
     * The classic Unixes' ifconfig -a: the loopback and the wired card with the addresses the network gave the machine,
     * in Solarix's words (its e1000g0, its masks written in hex), PK-UX's (its lan0) or plain UNIX's.
     */
    static final class UnixIfconfig implements ICliCommand {

        @Override public String name() { return "ifconfig"; }

        @Override public Text summary() { return IFCONFIG.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX, Platform.PK_UX, Platform.UNIX);
        }

        @Override public List<Example> examples() {
            return List.of(new Example("ifconfig -a"));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[-a]");
        }

        @Override public void run(final CliContext ctx) {
            final boolean solarix = ctx.computer().platform() == Platform.SOLARIX;
            final String card = solarix ? "e1000g0" : ctx.computer().platform() == Platform.PK_UX ? "lan0" : "le0";
            ctx.out().line("lo0: flags=2001000849<UP,LOOPBACK,RUNNING,MULTICAST,IPv4,VIRTUAL> mtu 8232 index 1");
            ctx.out().line("\tinet 127.0.0.1 netmask ff000000");
            final Optional<NetTools.Self> self = NetTools.self(ctx.computer().hostBlock());
            if (self.isEmpty()) {
                ctx.out().line(card + ": flags=1000802<BROADCAST,MULTICAST,IPv4> mtu 1500 index 2");
                return;
            }
            ctx.out().line(card + ": flags=1000843<UP,BROADCAST,RUNNING,MULTICAST,IPv4> mtu 1500 index 2");
            ctx.out().line("\tinet " + self.get().address().ipv4() + " netmask ffff0000 broadcast "
                    + broadcast(self.get()));
            if (solarix && !self.get().address().ipv6().isEmpty()) {
                ctx.out().line(card + ":1: flags=2000841<UP,RUNNING,MULTICAST,IPv6> mtu 1500 index 2");
                ctx.out().line("\tinet6 " + self.get().address().ipv6() + "/64");
            }
        }
    }

    /** ping: four echoes, then the count, in Frames' words or a Unix's. */
    static final class Ping implements ICliCommand {

        @Override public String name() { return "ping"; }

        @Override public Text summary() { return PING.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return ANY_NETWORKED; }

        @Override public List<Example> examples() {
            return List.of(new Example("ping 10.24.0.2", PING_EXAMPLE.text()));
        }

        @Override public Offered next(final WordAt at) {
            return at.following(TO_A_HOST);
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(ctx.computer().platform() == Platform.FRAMES
                        ? "Usage: ping target_name" : "ping: usage error: Destination address required");
                return;
            }
            final boolean frames = ctx.computer().platform() == Platform.FRAMES;
            /*
             * The count is the one switch that changes what is printed: -c on a Unix, -n on Frames, each with its
             * number after it. Any other switch is passed over with the value it takes, so the host is never mistaken
             * for one.
             */
            int count = PINGS;
            String asked = "";
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                final boolean counts = frames ? word.equalsIgnoreCase("-n") || word.equalsIgnoreCase("/n")
                        : word.equals("-c");
                if (counts) {
                    final long typed = ctx.longArg(++i);
                    if (typed < 1) {
                        ctx.out().error(frames ? "Bad value for option " + word + ", valid range is from 1 to "
                                + MOST_PINGS + "." : "ping: invalid argument: '" + ctx.arg(i) + "'");
                        return;
                    }
                    count = (int) Math.min(typed, MOST_PINGS);
                } else if (word.startsWith("-") && word.length() > 1) {
                    i += (frames ? FRAMES_WITH_A_VALUE : WITH_A_VALUE).contains(word) ? 1 : 0;
                } else {
                    asked = word;
                }
            }
            if (asked.isEmpty()) {
                ctx.out().error(frames ? "Usage: ping target_name" : "ping: usage error: Destination address required");
                return;
            }
            final String host = asked;
            final int echoes = count;
            self(ctx).ifPresent(self -> ping(ctx, self, host, echoes));
        }

        private static void ping(final CliContext ctx, final NetTools.Self self, final String asked,
                                 final int count) {
            final boolean frames = ctx.computer().platform() == Platform.FRAMES;
            final Optional<NetTools.Target> target = NetTools.reach(self, asked);
            if (target.isEmpty()) {
                ctx.out().error(frames ? "Ping request could not find host " + asked
                        + ". Please check the name and try again." : "ping: " + asked + ": Name or service not known");
            } else if (frames) {
                framesPings(ctx, target.get(), count);
            } else {
                unixPings(ctx, target.get(), count);
            }
        }

        private static void framesPings(final CliContext ctx, final NetTools.Target t, final int count) {
            final boolean named = !t.name().equals(t.ipv4());
            ctx.out().blank();
            ctx.out().line("Pinging " + (named ? t.name() + " [" + t.ipv4() + "]" : t.ipv4())
                    + " with 32 bytes of data:");
            final String time = t.roundTripMs() < 1 ? "time<1ms" : "time=" + Math.round(t.roundTripMs()) + "ms";
            for (int i = 0; i < count; i++) {
                ctx.out().line(t.up() ? "Reply from " + t.ipv4() + ": bytes=32 " + time + " TTL=" + (128 - t.borders())
                        : "Request timed out.");
            }
            ctx.out().blank();
            final int got = t.up() ? count : 0;
            ctx.out().line("Ping statistics for " + t.ipv4() + ":");
            ctx.out().line("    Packets: Sent = " + count + ", Received = " + got + ", Lost = " + (count - got)
                    + " (" + (count - got) * 100 / count + "% loss),");
        }

        private static void unixPings(final CliContext ctx, final NetTools.Target t, final int count) {
            ctx.out().line("PING " + t.name() + " (" + t.ipv4() + ") 56(84) bytes of data.");
            if (t.up()) {
                for (int i = 1; i <= count; i++) {
                    ctx.out().line("64 bytes from " + t.name() + " (" + t.ipv4() + "): icmp_seq=" + i + " ttl="
                            + (64 - t.borders()) + " time=" + ms(t.roundTripMs()) + " ms");
                }
            }
            ctx.out().blank();
            ctx.out().line("--- " + t.name() + " ping statistics ---");
            final int got = t.up() ? count : 0;
            ctx.out().line(count + " packets transmitted, " + got + " received, " + (count - got) * 100 / count
                    + "% packet loss, time " + (count - 1) * 1001 + "ms");
        }
    }

    /** nslookup: the DNS server it asked, then the name, its address and the aliases it came through. */
    static final class Nslookup implements ICliCommand {

        @Override public String name() { return "nslookup"; }

        @Override public Text summary() { return NSLOOKUP.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() { return ANY_NETWORKED; }

        @Override public List<Example> examples() {
            return List.of(new Example("nslookup localhost", NSLOOKUP_EXAMPLE.text()));
        }

        @Override public Offered next(final WordAt at) {
            return at.following(TO_A_HOST);
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error("Usage: nslookup name");
                return;
            }
            self(ctx).ifPresent(self -> lookUp(ctx, self, ctx.arg(0)));
        }

        private static void lookUp(final CliContext ctx, final NetTools.Self self, final String typed) {
            ctx.out().line("Server:  " + self.dnsName());
            ctx.out().line("Address:  " + self.dns().ipv4());
            ctx.out().blank();
            final String asked = typed.equalsIgnoreCase("localhost") ? self.zone() : typed;
            final Optional<NetTools.Target> target = NetTools.reach(self, asked);
            if (target.isEmpty()) {
                ctx.out().error("*** " + self.dnsName() + " can't find " + asked + ": Non-existent domain");
                return;
            }
            final NetTools.Target t = target.get();
            ctx.out().line("Name:    " + t.name());
            ctx.out().line("Address:  " + t.ipv4());
            if (!t.ipv6().isEmpty()) {
                ctx.out().line("          " + t.ipv6());
            }
            if (!t.chain().isEmpty()) {
                ctx.out().line("Aliases:  " + asked);
            }
        }
    }

    /** dig: the records that answered, as BIND's dig prints them. */
    static final class Dig implements ICliCommand {

        @Override public String name() { return "dig"; }

        @Override public Text summary() { return DIG.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.NETWORK);
        }

        @Override public List<Example> examples() {
            return List.of(new Example("dig localhost"));
        }

        @Override public Offered next(final WordAt at) {
            return at.following(TO_A_HOST);
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error("dig: no name given");
                return;
            }
            self(ctx).ifPresent(self -> query(ctx, self, ctx.arg(0)));
        }

        private static void query(final CliContext ctx, final NetTools.Self self, final String typed) {
            final String asked = typed.equalsIgnoreCase("localhost") ? self.zone() : typed;
            final Optional<NetTools.Target> target = NetTools.reach(self, asked);
            ctx.out().line("; <<>> DiG 9.18.24 <<>> " + asked);
            ctx.out().line(";; global options: +cmd");
            ctx.out().line(";; ->>HEADER<<- opcode: QUERY, status: " + (target.isPresent() ? "NOERROR" : "NXDOMAIN"));
            ctx.out().blank();
            target.ifPresent(t -> answer(ctx, asked, t));
            ctx.out().line(";; SERVER: " + self.dns().ipv4() + "#53(" + self.dns().ipv4() + ") (UDP)");
        }

        /* The answer section: each alias on the way, then the name's addresses. */
        private static void answer(final CliContext ctx, final String asked, final NetTools.Target t) {
            ctx.out().line(";; ANSWER SECTION:");
            String from = asked;
            for (final String next : t.chain()) {
                ctx.out().line(from + ".\t300\tIN\tCNAME\t" + next + ".");
                from = next;
            }
            ctx.out().line(t.name() + ".\t300\tIN\tA\t" + t.ipv4());
            if (!t.ipv6().isEmpty()) {
                ctx.out().line(t.name() + ".\t300\tIN\tAAAA\t" + t.ipv6());
            }
            ctx.out().blank();
        }
    }

    /** tracert and traceroute: each hop on the way, the gateways of every network crossed, then the computer. */
    static final class Trace implements ICliCommand {

        private final String name;
        private final Platform only;

        Trace(final String name, final Platform only) {
            this.name = name;
            this.only = only;
        }

        @Override public String name() { return name; }

        @Override public Text summary() { return TRACE.text(); }

        @Override public CommandGroup group() { return CommandGroup.NETWORK; }

        @Override public CommandScope scope() {
            return (only != null ? CommandScope.on(only) : CommandScope.on(CommandScope.UNIX_SYSTEMS))
                    .needing(CommandScope.Need.NETWORK);
        }

        @Override public List<Example> examples() {
            return List.of(new Example(name + " 10.24.0.2", TRACE_EXAMPLE.text()));
        }

        @Override public Offered next(final WordAt at) {
            return at.following(TO_A_HOST);
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error("Usage: " + name + " target_name");
                return;
            }
            final String asked = ctx.arg(ctx.argCount() - 1);
            self(ctx).ifPresent(self -> trace(ctx, self, asked));
        }

        private void trace(final CliContext ctx, final NetTools.Self self, final String asked) {
            final Optional<NetTools.Target> target = NetTools.reach(self, asked);
            if (target.isEmpty()) {
                ctx.out().error(only != null ? "Unable to resolve target system name " + asked + "."
                        : name + ": " + asked + ": Name or service not known");
                return;
            }
            final NetTools.Target t = target.get();
            ctx.out().line(only != null ? "Tracing route to " + t.name() + " [" + t.ipv4() + "]"
                    : name + " to " + t.name() + " (" + t.ipv4() + "), 30 hops max, 60 byte packets");
            // Every border crossed answers from its own gateway: this network's, then each network's on the way.
            int hop = 1;
            for (final NetTools.Hop crossed : t.way()) {
                ctx.out().line(row(hop++, crossed.address(), crossed.millis()));
            }
            ctx.out().line(row(hop, t.ipv4(), t.roundTripMs()));
            if (only != null) {
                ctx.out().blank();
                ctx.out().line("Trace complete.");
            }
        }

        private String row(final int hop, final String address, final double millis) {
            if (only != null) {
                final String time = millis < 1 ? "<1" : Long.toString(Math.round(millis));
                return String.format(Locale.ROOT, "%3d    %s ms    %s ms    %s ms  %s", hop, time, time, time, address);
            }
            final String time = ms(millis);
            return String.format(Locale.ROOT, " %d  %s (%s)  %s ms  %s ms  %s ms", hop, address, address, time, time,
                    time);
        }
    }
}
