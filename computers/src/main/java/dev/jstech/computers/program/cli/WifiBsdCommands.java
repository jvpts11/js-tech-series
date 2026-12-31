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
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * FreeBSD's Wi-Fi at the prompt (computers/docs/design/wireless.md): {@code ifconfig} shows the interfaces, scans with
 * the card and switches it, and joins an open network by its name; {@code service netif} starts wpa_supplicant on what
 * {@code /etc/wpa_supplicant.conf} names, which {@code wpa_passphrase} writes.
 */
public final class WifiBsdCommands {

    private static final String WLAN = WifiLinuxCommands.WLAN;

    private WifiBsdCommands() {
    }

    /** The wired card by the name its driver gives it on that system: em0, and wm0 where NetBSD's drives it. */
    public static String wired(final Platform platform) {
        return platform == Platform.NETBSD ? "wm0" : "em0";
    }

    /** FreeBSD's tools. */
    public static List<ICliCommand> all() {
        return List.of(new Ifconfig(), new Service());
    }

    /** The interfaces, and the card's scan, switch and network name. */
    @TextHolder
    static final class Ifconfig implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.ifconfig.summary",
                "show the network interfaces, or scan and set the Wi-Fi card");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.ifconfig.usage",
                "[interface [up|down] [list scan] [ssid <name>]]");
        private static final TextKey SHOW = TextKey.of("jsc.cli.wifi.ifconfig.show", "every interface and its state");
        private static final TextKey SCAN = TextKey.of("jsc.cli.wifi.ifconfig.scan",
                "bring the card up and list the networks it hears");
        private static final TextKey NO_INTERFACE = TextKey.of("jsc.cli.wifi.ifconfig.no_interface",
                "ifconfig: interface %s does not exist");
        private static final TextKey STATUS = TextKey.of("jsc.cli.wifi.ifconfig.status", "\tstatus: %s");
        private static final TextKey ACTIVE = TextKey.of("jsc.cli.wifi.ifconfig.active", "active");
        private static final TextKey NO_CARRIER = TextKey.of("jsc.cli.wifi.ifconfig.no_carrier", "no carrier");
        private static final TextKey ASSOCIATED = TextKey.of("jsc.cli.wifi.ifconfig.associated", "associated");
        private static final TextKey SSID = TextKey.of("jsc.cli.wifi.ifconfig.ssid",
                "\tssid %s channel %s (%s MHz 11g) bssid %s");
        private static final TextKey NO_SSID = TextKey.of("jsc.cli.wifi.ifconfig.no_ssid",
                "\tssid \"\" channel 1 (2412 MHz 11g)");
        private static final String SCAN_ROW = "%-16s %-18s %4s %4s %7s %5s %s";

        @Override public String name() {
            return "ifconfig";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Example> examples() {
            return List.of(new Example("ifconfig", SHOW), new Example("ifconfig wlan0 up list scan", SCAN));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[<interface> [up|down] [list scan] [ssid <network>]]", Map.of("interface",
                    there -> there.computer().wifiCard()
                            ? Offered.words(WifiBsdCommands.wired(there.computer().platform()), WLAN)
                            : Offered.words(WifiBsdCommands.wired(there.computer().platform()))));
        }

        @Override public List<String> seeAlso() {
            return List.of("service", "wpa_passphrase");
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        // The BSDs all keep the interfaces with ifconfig.
        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD);
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            if (!ctx.hasArgs()) {
                wired(ctx, c);
                loopback(ctx);
                if (c.wifiCard()) {
                    wireless(ctx, c);
                }
                return;
            }
            final String device = ctx.arg(0);
            if (WifiBsdCommands.wired(c.platform()).equals(device)) {
                wired(ctx, c);
                return;
            }
            if ("lo0".equals(device)) {
                loopback(ctx);
                return;
            }
            if (!WLAN.equals(device) || !c.wifiCard()) {
                ctx.out().error(NO_INTERFACE.with(device));
                return;
            }
            if (ctx.argCount() == 1) {
                wireless(ctx, c);
                return;
            }
            boolean scan = false;
            for (int i = 1; i < ctx.argCount(); i++) {
                switch (ctx.arg(i)) {
                    case "up" -> c.setWifiRadio(true);
                    case "down" -> c.setWifiRadio(false);
                    case "scan" -> scan = true;
                    case "ssid" -> {
                        if (i + 1 < ctx.argCount()) {
                            // An open network joins by its name; one with a key joins through wpa_supplicant.
                            c.joinWifi(ctx.arg(++i), "");
                        }
                    }
                    default -> {
                    }
                }
            }
            if (scan && c.wifiRadio()) {
                ctx.out().line(Text.literal(String.format(Locale.ROOT, SCAN_ROW, "SSID/MESH ID", "BSSID", "CHAN",
                        "RATE", "S:N", "INT", "CAPS")));
                for (final ICliWifi.Wifi network : c.wifiInReach()) {
                    ctx.out().line(Text.literal(String.format(Locale.ROOT, SCAN_ROW, network.name(), network.bssid(),
                            network.channel(), "54M", WifiLinuxCommands.dbm(network.signal()) + ":-95", "100",
                            network.secured() ? "EPS  RSN WPA" : "ES")));
                }
            }
        }

        private static void wired(final CliContext ctx, final ICliComputer c) {
            ctx.out().line(flags(WifiBsdCommands.wired(c.platform()), true));
            ctx.out().line(Text.literal("\tether " + ether(c.nodeId(), 0)));
            final boolean cabled = c.onNetwork() && c.wifiOn() == null;
            if (cabled) {
                addresses(ctx, c);
            }
            ctx.out().line(STATUS.with(cabled ? ACTIVE.text() : NO_CARRIER.text()));
        }

        /* The addresses the network gave the machine, on the interface it reaches the network by. */
        private static void addresses(final CliContext ctx, final ICliComputer c) {
            NetTools.self(c.hostBlock()).ifPresent(self -> {
                final Ipv4 base = AddressPlan.privateBase(self.network().value());
                ctx.out().line(Text.literal("\tinet " + self.address().ipv4() + " netmask 0xffff0000 broadcast "
                        + base.octet(0) + "." + base.octet(1) + ".255.255"));
                if (!self.address().ipv6().isEmpty()) {
                    ctx.out().line(Text.literal("\tinet6 " + self.address().ipv6() + " prefixlen 64"));
                }
            });
        }

        private static void loopback(final CliContext ctx) {
            ctx.out().line(Text.literal("lo0: flags=8049<UP,LOOPBACK,RUNNING,MULTICAST> metric 0 mtu 16384"));
            ctx.out().line(Text.literal("\tinet 127.0.0.1 netmask 0xff000000"));
        }

        private static void wireless(final CliContext ctx, final ICliComputer c) {
            ctx.out().line(flags(WLAN, c.wifiRadio()));
            ctx.out().line(Text.literal("\tether " + ether(c.nodeId(), 1)));
            final ICliWifi.Wifi on = c.wifiOn();
            if (on == null) {
                ctx.out().line(NO_SSID);
            } else {
                ctx.out().line(SSID.with(on.name(), on.channel(), 2407 + 5 * on.channel(), on.bssid()));
                addresses(ctx, c);
            }
            ctx.out().line(STATUS.with(on == null ? NO_CARRIER.text() : ASSOCIATED.text()));
        }

        /* The line ifconfig opens an interface with: its flags, up or down, as the real one prints them. */
        private static Text flags(final String name, final boolean up) {
            return Text.literal(name + ": "
                    + (up ? "flags=8843<UP,BROADCAST,RUNNING,SIMPLEX,MULTICAST> metric 0 mtu 1500"
                    : "flags=8802<BROADCAST,SIMPLEX,MULTICAST> metric 0 mtu 1500"));
        }

        /* An interface's hardware address, made from the machine's node id: a locally administered one. */
        private static String ether(final String node, final int index) {
            final int hash = (node + index).hashCode();
            return String.format(Locale.ROOT, "02:1a:%02x:%02x:%02x:%02x", hash >>> 24 & 0xFF, hash >>> 16 & 0xFF,
                    hash >>> 8 & 0xFF, hash & 0xFF);
        }
    }

    /** The rc system's scripts, of which this machine keeps netif: the interfaces and wpa_supplicant on them. */
    @TextHolder
    static final class Service implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.service.summary",
                "start, stop or restart a system service");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.service.usage",
                "-l | -e | <script> start|stop|restart|status|enable|disable|onestart|onestop [interface]");
        private static final TextKey LIST = TextKey.of("jsc.cli.wifi.service.list", "the scripts there are");
        private static final TextKey ENABLED = TextKey.of("jsc.cli.wifi.service.enabled",
                "the scripts that start with the system");
        private static final TextKey RESTART = TextKey.of("jsc.cli.wifi.service.restart",
                "start wpa_supplicant again on what its configuration names");
        private static final TextKey MISSING = TextKey.of("jsc.cli.wifi.service.missing",
                "%s does not exist in /etc/rc.d or the local startup directories (/usr/local/etc/rc.d), or is not"
                        + " executable");
        private static final TextKey STOPPING = TextKey.of("jsc.cli.wifi.service.stopping",
                "Stopping wpa_supplicant.");
        private static final TextKey STARTING = TextKey.of("jsc.cli.wifi.service.starting",
                "Starting wpa_supplicant.");
        private static final TextKey NETWORK = TextKey.of("jsc.cli.wifi.service.network",
                "Starting Network: lo0 em0.");
        private static final TextKey LINK_UP = TextKey.of("jsc.cli.wifi.service.link_up",
                "wlan0: link state changed to UP");
        private static final TextKey UNKNOWN_DIRECTIVE = TextKey.of("jsc.cli.wifi.service.unknown_directive",
                "%s: unknown directive '%s'.");
        private static final String NETIF = "netif";
        /* What netif can be told; any other word leaves the interfaces as they are. */
        private static final List<String> NETIF_VERBS = List.of("start", "stop", "restart");
        /* The words rc.subr takes before a verb: onestart, forcestop and their like. */
        private static final Pattern RC_PREFIX = Pattern.compile("^(?:one|force|fast|quiet)(?=start|stop|restart)");
        /* The base system's rc.d scripts, in the order service -l lists them, and the folder they live in. */
        private static final List<String> SCRIPTS = List.of("cron", "devd", "dhclient", "hostname", "local", "netif",
                "ntpd", "routing", "sendmail", "sshd", "syslogd", "wpa_supplicant");
        private static final String RC_D = "/etc/rc.d/";
        /* The scripts every system starts, whatever its installer was told. */
        private static final Set<String> ALWAYS_ON = Set.of("devd", "hostname", "netif", "routing", "syslogd");

        @Override public String name() {
            return "service";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Example> examples() {
            return List.of(new Example("service -l", LIST), new Example("service -e", ENABLED),
                    new Example("service netif restart wlan0", RESTART));
        }

        @Override public List<String> seeAlso() {
            return List.of("ifconfig", "wpa_passphrase");
        }

        /* The scripts that answer a verb: the interfaces' own, and those the installed services brought. */
        @Override public Offered next(final WordAt at) {
            return at.following("-l | -e | netif start|stop|restart [<interface>] | <script>"
                    + " start|stop|restart|status|enable|disable|onestart|onestop", Map.of("script",
                    there -> Offered.words(MachineNames.installedServices(there)), "interface",
                    there -> Offered.words(WLAN)));
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD, Platform.NETBSD);
        }

        @Override public void run(final CliContext ctx) {
            final Platform platform = ctx.computer().platform();
            // -l lists every script there is, as FreeBSD's does; -e only those that start, by their paths.
            if (ctx.hasArgs() && "-l".equals(ctx.arg(0))) {
                for (final String script : SCRIPTS) {
                    ctx.out().line(Text.literal(script));
                }
                // The scripts installed with the services come after the base system's.
                for (final String script : RcServices.names(ctx.computer())) {
                    ctx.out().line(Text.literal(script));
                }
                return;
            }
            if (ctx.hasArgs() && "-e".equals(ctx.arg(0))) {
                final ICliComputer c = ctx.computer();
                for (final String script : SCRIPTS) {
                    final boolean on = ALWAYS_ON.contains(script) || "cron".equals(script) && c.cronEnabled()
                            || "sshd".equals(script) && c.sshdEnabled();
                    if (on) {
                        ctx.out().line(Text.literal(RC_D + script));
                    }
                }
                for (final String path : RcServices.enabledPaths(c, platform)) {
                    ctx.out().line(Text.literal(path));
                }
                return;
            }
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), USAGE.text()));
                return;
            }
            if (!NETIF.equals(ctx.arg(0))) {
                if (!RcServices.run(ctx, platform, ctx.arg(0), ctx.arg(1))) {
                    ctx.out().error(MISSING.with(ctx.arg(0)));
                }
                return;
            }
            final ICliComputer c = ctx.computer();
            // As rc.subr reads it: onestart and its like are start with a word before it, and the rest is no word here.
            final String verb = RC_PREFIX.matcher(ctx.arg(1)).replaceFirst("");
            if (!NETIF_VERBS.contains(verb)) {
                ctx.out().error(UNKNOWN_DIRECTIVE.with(RC_D + NETIF, ctx.arg(1)));
                ctx.out().line(CliTexts.USAGE.with(RC_D + NETIF, "(" + String.join("|", NETIF_VERBS) + ")"));
                return;
            }
            if (!c.wifiCard()) {
                if (!"stop".equals(verb)) {
                    ctx.out().line(NETWORK);
                }
                return;
            }
            if (!"start".equals(verb)) {
                ctx.out().line(STOPPING);
                c.setWifiRadio(false);
            }
            if ("stop".equals(verb)) {
                return;
            }
            c.setWifiRadio(true);
            ctx.out().line(STARTING);
            final ICliComputer.FsResult read = c.readFile(WpaConf.PATH);
            if (read.ok() && WifiLinuxCommands.joinFromConf(c, read.message().english())) {
                ctx.out().line(LINK_UP);
            }
        }
    }
}
