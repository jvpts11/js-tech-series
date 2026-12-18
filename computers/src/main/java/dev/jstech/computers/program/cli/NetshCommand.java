/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * Frames' network shell, from XP on (computers/docs/design/wireless.md). Its {@code wlan} context came with Frames 7:
 * it lists the Wi-Fi networks in reach, the profiles the machine keeps, its interface, and joins a network it has a
 * profile for. A network new to the machine has none, as on the real one, and is joined from the tray's Wi-Fi.
 */
@TextHolder
final class NetshCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.wifi.netsh.summary",
            "show the Wi-Fi networks in reach and join one the machine knows, and set the firewall");
    private static final TextKey USAGE = TextKey.of("jsc.cli.wifi.netsh.usage",
            "wlan show networks|profiles|interfaces | wlan connect name=<network> | advfirewall firewall "
                    + "add|delete|show rule name=<name> [dir=in|out] [action=allow|block] [protocol=TCP|UDP] "
                    + "[localport=<n>] | advfirewall set allprofiles state on|off");
    private static final TextKey SHOW = TextKey.of("jsc.cli.wifi.netsh.show", "the Wi-Fi networks in reach");
    private static final TextKey CONNECT = TextKey.of("jsc.cli.wifi.netsh.connect", "join a network the machine knows");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.wifi.netsh.not_found",
            "The following command was not found: %s.");
    private static final TextKey NO_INTERFACE = TextKey.of("jsc.cli.wifi.netsh.no_interface",
            "There is no wireless interface on the system.");
    private static final TextKey INTERFACE = TextKey.of("jsc.cli.wifi.netsh.interface", "Interface name : Wi-Fi");
    private static final TextKey VISIBLE = TextKey.of("jsc.cli.wifi.netsh.visible",
            "There are %s networks currently visible.");
    private static final TextKey SSID = TextKey.of("jsc.cli.wifi.netsh.ssid", "SSID %s : %s");
    private static final TextKey AUTHENTICATION = TextKey.of("jsc.cli.wifi.netsh.authentication",
            "    Authentication          : %s");
    private static final TextKey ENCRYPTION = TextKey.of("jsc.cli.wifi.netsh.encryption",
            "    Encryption              : %s");
    private static final TextKey WPA2 = TextKey.of("jsc.cli.wifi.netsh.wpa2", "WPA2-Personal");
    private static final TextKey OPEN = TextKey.of("jsc.cli.wifi.netsh.open", "Open");
    private static final TextKey NONE = TextKey.of("jsc.cli.wifi.netsh.none", "None");
    private static final TextKey PROFILES = TextKey.of("jsc.cli.wifi.netsh.profiles", "Profiles on interface Wi-Fi:");
    private static final TextKey PROFILE = TextKey.of("jsc.cli.wifi.netsh.profile", "    All User Profile     : %s");
    private static final TextKey NO_PROFILE = TextKey.of("jsc.cli.wifi.netsh.no_profile",
            "There is no profile \"%s\" assigned to the specified interface.");
    private static final TextKey COMPLETED = TextKey.of("jsc.cli.wifi.netsh.completed",
            "Connection request was completed successfully.");
    private static final TextKey STATE = TextKey.of("jsc.cli.wifi.netsh.state", "    State                  : %s");
    private static final TextKey CONNECTED = TextKey.of("jsc.cli.wifi.netsh.connected", "connected");
    private static final TextKey DISCONNECTED = TextKey.of("jsc.cli.wifi.netsh.disconnected", "disconnected");
    private static final TextKey RADIO_OFF = TextKey.of("jsc.cli.wifi.netsh.radio_off", "radio off");
    private static final TextKey ON_SSID = TextKey.of("jsc.cli.wifi.netsh.on_ssid", "    SSID                   : %s");
    private static final TextKey SIGNAL = TextKey.of("jsc.cli.wifi.netsh.signal", "    Signal                 : %s%%");
    /** Frames 7's place in its family's order, the first that had the wlan context. */
    private static final int WLAN_EDITION = 3;
    /** Frames XP's, the first that had netsh at all. */
    private static final int NETSH_EDITION = 2;

    @Override public String name() {
        return "netsh";
    }

    @Override public Text summary() {
        return SUMMARY.text();
    }

    @Override public Text usage() {
        return USAGE.text();
    }

    @Override public List<Example> examples() {
        return List.of(new Example("netsh wlan show networks", SHOW),
                new Example("netsh wlan connect name=Workshop", CONNECT), FirewallCommands.Advfirewall.example());
    }

    @Override public CommandGroup group() {
        return CommandGroup.NETWORK;
    }

    @Override public CommandScope scope() {
        return CommandScope.on(Platform.FRAMES).fromEdition(NETSH_EDITION);
    }

    @Override public void run(final CliContext ctx) {
        final ICliComputer c = ctx.computer();
        // The firewall's context, which every edition with netsh has.
        if (ctx.hasArgs() && "advfirewall".equalsIgnoreCase(ctx.arg(0))) {
            FirewallCommands.Advfirewall.run(ctx);
            return;
        }
        if (!ctx.hasArgs() || !"wlan".equals(ctx.arg(0))) {
            ctx.out().error(CliTexts.USAGE.with(name(), USAGE.text()));
            return;
        }
        // Frames XP's netsh had no wlan context: that came with the next edition.
        if (c.osEdition() < WLAN_EDITION) {
            ctx.out().line(NOT_FOUND.with(ctx.rest(0)));
            return;
        }
        if (!c.wifiCard()) {
            ctx.out().line(NO_INTERFACE);
            return;
        }
        final String verb = ctx.argCount() >= 2 ? ctx.arg(1) : "";
        final String what = ctx.argCount() >= 3 ? ctx.arg(2) : "";
        if ("show".equals(verb) && what.startsWith("network")) {
            networks(ctx, c);
        } else if ("show".equals(verb) && what.startsWith("profile")) {
            ctx.out().line(PROFILES);
            for (final String name : c.wifiRemembered()) {
                ctx.out().line(PROFILE.with(name));
            }
        } else if ("show".equals(verb) && what.startsWith("interface")) {
            final ICliWifi.Wifi on = c.wifiOn();
            ctx.out().line(INTERFACE);
            ctx.out().line(STATE.with(!c.wifiRadio() ? RADIO_OFF.text()
                    : on == null ? DISCONNECTED.text() : CONNECTED.text()));
            if (on != null) {
                ctx.out().line(ON_SSID.with(on.name()));
                ctx.out().line(SIGNAL.with(on.signal()));
            }
        } else if ("connect".equals(verb) && what.startsWith("name=")) {
            connect(ctx, c, ctx.rest(2).substring("name=".length()).replace("\"", ""));
        } else {
            ctx.out().line(NOT_FOUND.with(ctx.rest(0)));
        }
    }

    private static void networks(final CliContext ctx, final ICliComputer c) {
        final List<ICliWifi.Wifi> networks = c.wifiInReach();
        ctx.out().line(INTERFACE);
        ctx.out().line(VISIBLE.with(networks.size()));
        for (int i = 0; i < networks.size(); i++) {
            final ICliWifi.Wifi network = networks.get(i);
            ctx.out().line(SSID.with(i + 1, network.name()));
            ctx.out().line(AUTHENTICATION.with(network.secured() ? WPA2.text() : OPEN.text()));
            ctx.out().line(ENCRYPTION.with(network.secured() ? Text.literal("CCMP") : NONE.text()));
        }
    }

    /* Joins a network the machine keeps a profile for; any other has none, open or not, as on the real one. */
    private static void connect(final CliContext ctx, final ICliComputer c, final String name) {
        for (final ICliWifi.Wifi network : c.wifiInReach()) {
            if (network.name().equals(name) && network.known()) {
                c.joinWifi(name, "");
                ctx.out().line(COMPLETED);
                return;
            }
        }
        ctx.out().line(NO_PROFILE.with(name));
    }
}
