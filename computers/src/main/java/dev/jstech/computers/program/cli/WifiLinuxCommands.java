/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.wireless.WifiJoin;
import dev.jstech.computers.wireless.WpaPsk;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

/**
 * Linux's Wi-Fi at the prompt (computers/docs/design/wireless.md), the tools of each age: NetworkManager's
 * {@code nmcli} from the Transition on; on the Legacy the wireless tools ({@code iwlist}, {@code iwconfig}) and
 * wpa_supplicant ({@code wpa_passphrase} writes a network's key into {@code /etc/wpa_supplicant.conf},
 * {@code wpa_supplicant} joins what it names). FreeBSD shares {@code wpa_passphrase}.
 */
public final class WifiLinuxCommands {

    /** The card's interface, as every one of these tools names it. */
    static final String WLAN = "wlan0";
    /* What an interface is to these tools: the card, when the machine has one. */
    private static final Map<String, Function<WordAt, Offered>> CARD = Map.of("interface",
            at -> at.computer().wifiCard() ? Offered.words(WLAN) : Offered.NOTHING);

    private WifiLinuxCommands() {
    }

    /** Linux's and FreeBSD's Wi-Fi tools. */
    public static List<ICliCommand> all() {
        return List.of(new Nmcli(), new Iwlist(), new Iwconfig(), new WpaPassphrase(), new WpaSupplicant());
    }

    /** Joins the first network {@code text} names that is in reach and lets the machine in; true when one did. */
    static boolean joinFromConf(final ICliComputer computer, final String text) {
        for (final WpaConf.Network network : WpaConf.read(text)) {
            final WifiJoin joined;
            if (network.psk() != null) {
                joined = computer.joinWifiByKey(network.ssid(), network.psk());
            } else {
                joined = computer.joinWifi(network.ssid(), network.passphrase() == null ? "" : network.passphrase());
            }
            if (joined == WifiJoin.JOINED) {
                return true;
            }
        }
        return false;
    }

    /** NetworkManager's command line, on the Linux of the Transition on. */
    @TextHolder
    static final class Nmcli implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.nmcli.summary",
                "list the Wi-Fi networks in reach and join one");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.nmcli.usage",
                "dev wifi list | dev wifi connect <ssid> [password <password>] | radio wifi [on|off] | con show");
        private static final TextKey LIST = TextKey.of("jsc.cli.wifi.nmcli.list", "the Wi-Fi networks in reach");
        private static final TextKey CONNECT = TextKey.of("jsc.cli.wifi.nmcli.connect",
                "join a network, its password given once");
        private static final TextKey NO_DEVICE = TextKey.of("jsc.cli.wifi.nmcli.no_device",
                "Error: No Wi-Fi device found.");
        private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.wifi.nmcli.not_found",
                "Error: No network with SSID '%s' found.");
        private static final TextKey SECRETS = TextKey.of("jsc.cli.wifi.nmcli.secrets",
                "Error: Connection activation failed: Secrets were required, but not provided.");
        private static final TextKey RADIO_OFF = TextKey.of("jsc.cli.wifi.nmcli.radio_off",
                "Error: Connection activation failed: Wi-Fi is disabled.");
        private static final TextKey ACTIVATED = TextKey.of("jsc.cli.wifi.nmcli.activated",
                "Device 'wlan0' successfully activated with '%s'.");
        private static final TextKey CONNECTED = TextKey.of("jsc.cli.wifi.nmcli.connected",
                "wlan0: connected to %s");
        private static final TextKey DISCONNECTED = TextKey.of("jsc.cli.wifi.nmcli.disconnected",
                "wlan0: disconnected");
        private static final TextKey UNAVAILABLE = TextKey.of("jsc.cli.wifi.nmcli.unavailable", "wlan0: unavailable");
        private static final TextKey ENABLED = TextKey.of("jsc.cli.wifi.nmcli.enabled", "enabled");
        private static final TextKey DISABLED = TextKey.of("jsc.cli.wifi.nmcli.disabled", "disabled");
        private static final TextKey UNKNOWN = TextKey.of("jsc.cli.wifi.nmcli.unknown",
                "Error: argument '%s' not understood. Try 'nmcli --help'.");
        private static final String ROW = "%-7s %-22s %-6s %-5s %-7s %-5s %s";
        private static final String NAME = "nmcli";

        @Override public String name() {
            return NAME;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Example> examples() {
            return List.of(new Example("nmcli dev wifi list", LIST),
                    new Example("nmcli dev wifi connect Workshop password tin-roof-7", CONNECT));
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return CommandAccess.allows(scope(), computer) && computer.era().isAtLeast(HardwareEra.TRANSITION);
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            final String object = ctx.hasArgs() ? ctx.arg(0) : "";
            if (object.isEmpty()) {
                status(ctx, c);
            } else if (object.startsWith("d") && ctx.argCount() >= 2 && "wifi".equals(ctx.arg(1))) {
                device(ctx, c);
            } else if (object.startsWith("r") && ctx.argCount() >= 2 && "wifi".equals(ctx.arg(1))) {
                radio(ctx, c);
            } else if (object.startsWith("c")) {
                for (final String name : c.wifiRemembered()) {
                    final ICliWifi.Wifi on = c.wifiOn();
                    ctx.out().line(Text.literal(String.format(Locale.ROOT, "%-22s %-8s %s", name, "wifi",
                            on != null && on.name().equals(name) ? WLAN : "--")));
                }
            } else {
                ctx.out().error(UNKNOWN.with(object));
            }
        }

        private static void status(final CliContext ctx, final ICliComputer c) {
            if (!c.wifiCard()) {
                return;
            }
            final ICliWifi.Wifi on = c.wifiOn();
            ctx.out().line(!c.wifiRadio() ? UNAVAILABLE.text()
                    : on == null ? DISCONNECTED.text() : CONNECTED.with(on.name()));
        }

        private static void device(final CliContext ctx, final ICliComputer c) {
            final String verb = ctx.argCount() >= 3 ? ctx.arg(2) : "list";
            if ("list".equals(verb)) {
                ctx.out().line(Text.literal(String.format(Locale.ROOT, ROW, "IN-USE", "SSID", "MODE", "CHAN",
                        "SIGNAL", "BARS", "SECURITY")));
                for (final ICliWifi.Wifi network : c.wifiInReach()) {
                    ctx.out().line(Text.literal(String.format(Locale.ROOT, ROW, network.connected() ? "*" : "",
                            network.name(), "Infra", network.channel(), network.signal(),
                            "*".repeat(barsOf(network.signal())), network.secured() ? "WPA2" : "--")));
                }
                return;
            }
            if (!"connect".equals(verb) || ctx.argCount() < 4) {
                ctx.out().error(CliTexts.USAGE.with(NAME, USAGE.text()));
                return;
            }
            if (!c.wifiCard()) {
                ctx.out().error(NO_DEVICE);
                return;
            }
            if (!c.wifiRadio()) {
                ctx.out().error(RADIO_OFF);
                return;
            }
            final String ssid = ctx.arg(3);
            final String password = ctx.argCount() >= 6 && "password".equals(ctx.arg(4)) ? ctx.arg(5) : "";
            switch (c.joinWifi(ssid, password)) {
                case JOINED -> ctx.out().line(ACTIVATED.with(ssid));
                case REFUSED -> ctx.out().error(SECRETS);
                case OUT_OF_REACH -> ctx.out().error(NOT_FOUND.with(ssid));
            }
        }

        private static void radio(final CliContext ctx, final ICliComputer c) {
            if (ctx.argCount() >= 3) {
                final boolean on = "on".equalsIgnoreCase(ctx.arg(2));
                // Any other word is a mistake to say, never a radio to switch off.
                if (!on && !"off".equalsIgnoreCase(ctx.arg(2))) {
                    ctx.out().error(UNKNOWN.with(ctx.arg(2)));
                    return;
                }
                c.setWifiRadio(on);
                return;
            }
            ctx.out().line(c.wifiRadio() ? ENABLED.text() : DISABLED.text());
        }

        private static int barsOf(final int signal) {
            return Math.max(1, Math.min(4, 1 + signal / 26));
        }
    }

    /** The wireless tools' scan, on the Linux of the Legacy. */
    @TextHolder
    static final class Iwlist implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.iwlist.summary",
                "scan for the Wi-Fi networks in reach");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.iwlist.usage", "[interface] scanning");
        private static final TextKey SCAN = TextKey.of("jsc.cli.wifi.iwlist.scan",
                "every network the card hears, with its address, name and channel");
        private static final TextKey NO_SCAN = TextKey.of("jsc.cli.wifi.iwlist.no_scan",
                "%s        Interface doesn't support scanning.");
        private static final TextKey DOWN = TextKey.of("jsc.cli.wifi.iwlist.down",
                "wlan0     Interface doesn't support scanning : Network is down");
        private static final TextKey DONE = TextKey.of("jsc.cli.wifi.iwlist.done", "wlan0     Scan completed :");
        private static final TextKey NONE = TextKey.of("jsc.cli.wifi.iwlist.none", "wlan0     No scan results");
        private static final TextKey CELL = TextKey.of("jsc.cli.wifi.iwlist.cell",
                "          Cell %s - Address: %s");
        private static final TextKey ESSID = TextKey.of("jsc.cli.wifi.iwlist.essid",
                "                    ESSID:\"%s\"");
        private static final TextKey MODE = TextKey.of("jsc.cli.wifi.iwlist.mode", "                    Mode:Master");
        private static final TextKey CHANNEL = TextKey.of("jsc.cli.wifi.iwlist.channel",
                "                    Channel:%s");
        private static final TextKey QUALITY = TextKey.of("jsc.cli.wifi.iwlist.quality",
                "                    Quality=%s/70  Signal level=%s dBm");
        private static final TextKey KEY = TextKey.of("jsc.cli.wifi.iwlist.key",
                "                    Encryption key:%s");

        @Override public String name() {
            return "iwlist";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Example> examples() {
            return List.of(new Example("iwlist scan", SCAN));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[<interface>] scanning", CARD);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return CommandAccess.allows(scope(), computer) && computer.era().isAtMost(HardwareEra.LEGACY);
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            ctx.out().line(NO_SCAN.with(Text.literal("lo")));
            if (!c.wifiCard()) {
                return;
            }
            if (!c.wifiRadio()) {
                ctx.out().line(DOWN);
                return;
            }
            final List<ICliWifi.Wifi> networks = c.wifiInReach();
            if (networks.isEmpty()) {
                ctx.out().line(NONE);
                return;
            }
            ctx.out().line(DONE);
            for (int i = 0; i < networks.size(); i++) {
                final ICliWifi.Wifi network = networks.get(i);
                ctx.out().line(CELL.with(String.format(Locale.ROOT, "%02d", i + 1), network.bssid().toUpperCase(
                        Locale.ROOT)));
                ctx.out().line(ESSID.with(network.name()));
                ctx.out().line(MODE);
                ctx.out().line(CHANNEL.with(network.channel()));
                ctx.out().line(QUALITY.with(quality(network.signal()), dbm(network.signal())));
                ctx.out().line(KEY.with(Text.literal(network.secured() ? "on" : "off")));
            }
        }
    }

    /** The wireless tools' settings, on the Linux of the Legacy: a network's name, a key, the radio. */
    @TextHolder
    static final class Iwconfig implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.iwconfig.summary",
                "show the Wi-Fi card, or join a network by its name");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.iwconfig.usage",
                "[interface [essid <name>] [key s:<password>] [txpower on|off]]");
        private static final TextKey SHOW = TextKey.of("jsc.cli.wifi.iwconfig.show",
                "the card and the network it is on");
        private static final TextKey JOIN = TextKey.of("jsc.cli.wifi.iwconfig.join", "join an open network");
        private static final TextKey NO_EXTENSIONS = TextKey.of("jsc.cli.wifi.iwconfig.no_extensions",
                "%s        no wireless extensions.");
        private static final TextKey NO_DEVICE = TextKey.of("jsc.cli.wifi.iwconfig.no_device",
                "%s     No such device");
        private static final TextKey HEAD = TextKey.of("jsc.cli.wifi.iwconfig.head", "wlan0     IEEE %s  ESSID:%s");
        private static final TextKey MODE = TextKey.of("jsc.cli.wifi.iwconfig.mode",
                "          Mode:Managed  Access Point: %s");
        private static final TextKey NOT_ASSOCIATED = TextKey.of("jsc.cli.wifi.iwconfig.not_associated",
                "Not-Associated");
        private static final TextKey POWER = TextKey.of("jsc.cli.wifi.iwconfig.power", "          Tx-Power=%s");
        private static final TextKey LINK = TextKey.of("jsc.cli.wifi.iwconfig.link",
                "          Link Quality=%s/70  Signal level=%s dBm");

        @Override public String name() {
            return "iwconfig";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[<interface> [essid <network>] [key s:<password>] [txpower on|off]]", CARD);
        }

        @Override public List<Example> examples() {
            return List.of(new Example("iwconfig", SHOW), new Example("iwconfig wlan0 essid \"Village Library\"",
                    JOIN));
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return CommandAccess.allows(scope(), computer) && computer.era().isAtMost(HardwareEra.LEGACY);
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            if (!ctx.hasArgs()) {
                ctx.out().line(NO_EXTENSIONS.with(Text.literal("lo")));
                if (c.wifiCard()) {
                    show(ctx, c);
                }
                return;
            }
            final String device = ctx.arg(0);
            if (!WLAN.equals(device) || !c.wifiCard()) {
                ctx.out().error(NO_DEVICE.with(device));
                return;
            }
            if (ctx.argCount() == 1) {
                show(ctx, c);
                return;
            }
            String essid = null;
            String key = "";
            for (int i = 1; i + 1 < ctx.argCount(); i += 2) {
                final String value = ctx.arg(i + 1);
                switch (ctx.arg(i)) {
                    case "essid" -> essid = value;
                    case "key" -> key = value.startsWith("s:") ? value.substring(2) : value;
                    case "txpower" -> c.setWifiRadio(!"off".equalsIgnoreCase(value));
                    default -> {
                        ctx.out().error(CliTexts.USAGE.with(name(), USAGE.text()));
                        return;
                    }
                }
            }
            // Like the real tool, it says nothing: iwconfig shows afterwards whether the card took the network.
            if (essid != null) {
                c.joinWifi(essid, key);
            }
        }

        private static void show(final CliContext ctx, final ICliComputer c) {
            final ICliWifi.Wifi on = c.wifiOn();
            ctx.out().line(HEAD.with(c.wifiStandard(), Text.literal(on == null ? "off/any" : "\"" + on.name() + "\"")));
            ctx.out().line(MODE.with(on == null ? NOT_ASSOCIATED.text() : Text.literal(on.bssid().toUpperCase(
                    Locale.ROOT))));
            ctx.out().line(POWER.with(Text.literal(c.wifiRadio() ? "on" : "off")));
            if (on != null) {
                ctx.out().line(LINK.with(quality(on.signal()), dbm(on.signal())));
            }
        }
    }

    /** wpa_supplicant's own tool that turns a passphrase into the key its configuration keeps. */
    @TextHolder
    static final class WpaPassphrase implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.wpa_passphrase.summary",
                "write a Wi-Fi network's key for wpa_supplicant's configuration");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.wpa_passphrase.usage", "<ssid> <passphrase>");
        private static final TextKey BLOCK = TextKey.of("jsc.cli.wifi.wpa_passphrase.block",
                "print the network's block, its key worked out from the passphrase");
        private static final TextKey KEEP = TextKey.of("jsc.cli.wifi.wpa_passphrase.keep",
                "add it to the configuration wpa_supplicant reads");

        @Override public String name() {
            return "wpa_passphrase";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Example> examples() {
            return List.of(new Example("wpa_passphrase Workshop tin-roof-7", BLOCK),
                    new Example("wpa_passphrase Workshop tin-roof-7 >> " + WpaConf.PATH, KEEP));
        }

        @Override public List<String> seeAlso() {
            return List.of("wpa_supplicant");
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX, Platform.FREEBSD);
        }

        @Override public boolean available(final ICliComputer computer) {
            return CommandAccess.allows(scope(), computer)
                    && (computer.platform() == Platform.FREEBSD || computer.era().isAtMost(HardwareEra.LEGACY));
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), USAGE.text()));
                return;
            }
            final String ssid = ctx.arg(0);
            final String passphrase = ctx.rest(1);
            for (final String line : WpaConf.block(ssid, passphrase, WpaPsk.of(passphrase, ssid))) {
                ctx.out().line(Text.literal(line));
            }
        }
    }

    /** The supplicant itself, on the Linux of the Legacy: it reads its configuration and joins what it names. */
    @TextHolder
    static final class WpaSupplicant implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.wpa_supplicant.summary",
                "join a Wi-Fi network its configuration names");
        private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.wpa_supplicant.usage",
                "-v | -B -i <interface> -c <configuration>");
        private static final TextKey VERSION = TextKey.of("jsc.cli.wifi.wpa_supplicant.version",
                "which version it is");
        private static final TextKey START = TextKey.of("jsc.cli.wifi.wpa_supplicant.start",
                "join, in the background, the first network the configuration names that is in reach");
        private static final TextKey INITIALIZED = TextKey.of("jsc.cli.wifi.wpa_supplicant.initialized",
                "Successfully initialized wpa_supplicant");
        private static final TextKey NO_DEVICE = TextKey.of("jsc.cli.wifi.wpa_supplicant.no_device",
                "Could not read interface %s flags: No such device");
        private static final TextKey NO_DRIVER = TextKey.of("jsc.cli.wifi.wpa_supplicant.no_driver",
                "Failed to initialize driver interface");
        private static final TextKey RF_KILL = TextKey.of("jsc.cli.wifi.wpa_supplicant.rf_kill",
                "Could not set interface %s flags (UP): Operation not possible due to RF-kill");
        private static final TextKey NO_CONFIG = TextKey.of("jsc.cli.wifi.wpa_supplicant.no_config",
                "Failed to open config file '%s', error: No such file or directory");
        private static final TextKey NOT_PARSED = TextKey.of("jsc.cli.wifi.wpa_supplicant.not_parsed",
                "Failed to read or parse configuration '%s'.");

        @Override public String name() {
            return "wpa_supplicant";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following(usage().english(), options(), CARD);
        }

        @Override public List<Example> examples() {
            return List.of(new Example("wpa_supplicant -v", VERSION),
                    new Example("wpa_supplicant -B -i wlan0 -c " + WpaConf.PATH, START));
        }

        @Override public List<String> seeAlso() {
            return List.of("wpa_passphrase", "iwconfig");
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return CommandAccess.allows(scope(), computer) && computer.era().isAtMost(HardwareEra.LEGACY);
        }

        @Override public void run(final CliContext ctx) {
            String device = null;
            String config = null;
            for (int i = 0; i < ctx.argCount(); i++) {
                final String arg = ctx.arg(i);
                if ("-v".equals(arg)) {
                    ctx.out().line(Text.literal("wpa_supplicant v0.4.9"));
                    return;
                }
                if ("-i".equals(arg) && i + 1 < ctx.argCount()) {
                    device = ctx.arg(++i);
                } else if ("-c".equals(arg) && i + 1 < ctx.argCount()) {
                    config = ctx.arg(++i);
                } else if ("-D".equals(arg) && i + 1 < ctx.argCount()) {
                    i++;
                }
            }
            if (device == null || config == null) {
                ctx.out().error(CliTexts.USAGE.with(name(), USAGE.text()));
                return;
            }
            final ICliComputer c = ctx.computer();
            if (!WLAN.equals(device) || !c.wifiCard()) {
                ctx.out().error(NO_DEVICE.with(device));
                ctx.out().error(NO_DRIVER);
                return;
            }
            if (!c.wifiRadio()) {
                ctx.out().error(RF_KILL.with(device));
                return;
            }
            final ICliComputer.FsResult read = c.readFile(PosixPath.typed(c, config));
            if (!read.ok()) {
                ctx.out().error(NO_CONFIG.with(config));
                ctx.out().error(NOT_PARSED.with(config));
                return;
            }
            ctx.out().line(INITIALIZED);
            joinFromConf(c, read.message().english());
        }
    }

    /* A signal as the wireless tools' quality, out of 70. */
    static int quality(final int signal) {
        return Math.max(1, signal * 70 / 100);
    }

    /* A signal as the tools' level, in dBm: -95 for nothing heard, -30 for an access point at the elbow. */
    static int dbm(final int signal) {
        return -95 + signal * 65 / 100;
    }
}
