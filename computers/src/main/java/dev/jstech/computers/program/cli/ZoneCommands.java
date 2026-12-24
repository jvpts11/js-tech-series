/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Solarix's zones at the prompt (computers/docs/design/virtual-machines.md), from Solarix 10 on: zonecfg makes,
 * sizes and deletes a zone, zoneadm installs, boots, halts and uninstalls it and lists them all, the global zone first.
 */
@TextHolder
final class ZoneCommands {

    private static final TextKey ZONECFG_SUMMARY = TextKey.of("jsc.cli.zones.zonecfg.summary",
            "make, size or delete a zone");
    private static final TextKey ZONECFG_USAGE = TextKey.of("jsc.cli.zones.zonecfg.usage",
            "-z <zone> create | set cpu-shares=<n> | set capped-memory=<size> | delete");
    private static final TextKey ZONEADM_SUMMARY = TextKey.of("jsc.cli.zones.zoneadm.summary",
            "install, boot, halt or list the zones");
    private static final TextKey ZONEADM_USAGE = TextKey.of("jsc.cli.zones.zoneadm.usage",
            "list -cv | -z <zone> install | boot | halt | reboot | uninstall");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.zones.about",
            "A zone is an environment of its own on this Solarix: its own name and services on the same system. Its"
                    + " CPU shares say what part of the busy processors it gets beside the others; its memory cap is"
                    + " the most its programs may hold. A running zone holds 128 MB for its own services.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.zones.usage", "usage: %s %s");
    private static final TextKey ZONECFG_EXAMPLE = TextKey.of("jsc.cli.zones.zonecfg.example",
            "a zone named web, with the shares and no cap until you set them");
    private static final TextKey ZLOGIN_SUMMARY = TextKey.of("jsc.cli.zones.zlogin.summary",
            "log in to a running zone: its own shell, programs and services");
    private static final TextKey ZLOGIN_USAGE = TextKey.of("jsc.cli.zones.zlogin.usage", "<zone>");
    private static final TextKey ZLOGIN_ABOUT = TextKey.of("jsc.cli.zones.zlogin.about",
            "Every line after it runs inside the zone, until exit: its files are the zone's own, under its zonepath,"
                    + " and what you start there runs and answers at the zone's own address.");
    private static final TextKey ZLOGIN_EXAMPLE = TextKey.of("jsc.cli.zones.zlogin.example",
            "a shell inside the zone web; exit comes back");
    /* zoneadm's verbs on a zone. */
    private static final Map<String, Zones.Verb> ZONEADM = Map.of("install", Zones.Verb.INSTALL,
            "boot", Zones.Verb.BOOT, "halt", Zones.Verb.HALT, "uninstall", Zones.Verb.UNINSTALL);

    private ZoneCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Zonecfg(), new Zoneadm(), new Zlogin());
    }

    /* Whether the machine has zones: Solarix from 10 on. */
    private static boolean hasZones(final ICliComputer computer) {
        return SolarixFamily.zonesAndDtrace(computer.osEdition());
    }

    /* The zones there are, by name, for a word that names one. */
    private static Offered zones(final WordAt at) {
        return Offered.words(at.computer().zones().stream().map(ZoneDef::name).toList());
    }

    private static void report(final CliContext ctx, final ICliComputer.OpResult done) {
        if (done.ok()) {
            ctx.out().line(done.message());
        } else {
            ctx.out().error(done.message());
        }
    }

    /** zonecfg -z: makes, sizes or deletes a zone. */
    static final class Zonecfg implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && hasZones(computer);
        }

        @Override public String name() {
            return "zonecfg";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return ZONECFG_SUMMARY.text();
        }

        @Override public Text usage() {
            return ZONECFG_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("-z <zone> create|delete | -z <zone> set cpu-shares=<n>|capped-memory=<size>",
                    Map.of("zone", ZoneCommands::zones));
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("zonecfg -z web create", ZONECFG_EXAMPLE.text()));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final int at = args.indexOf("-z");
            if (at < 0 || at + 2 >= args.size()) {
                ctx.out().error(USAGE.with(name(), ZONECFG_USAGE.text()));
                return;
            }
            final String zone = args.get(at + 1);
            final String verb = args.get(at + 2);
            final String value = at + 3 < args.size() ? args.get(at + 3) : "";
            if (verb.equals("create")) {
                report(ctx, ctx.computer().zone(Zones.Verb.CREATE, zone, ZoneDef.DEFAULT_SHARES, 0));
            } else if (verb.equals("delete")) {
                report(ctx, ctx.computer().zone(Zones.Verb.DELETE, zone, 0, -1));
            } else if (verb.equals("set") && value.startsWith("cpu-shares=")) {
                report(ctx, ctx.computer().zone(Zones.Verb.SET, zone, parse(value.substring(11)), -1));
            } else if (verb.equals("set") && value.startsWith("capped-memory=")
                    && VmCommands.megabytes(value.substring(14)) >= 0) {
                // A size that is no size is the usage again, never a cap taken away by a typing slip.
                report(ctx, ctx.computer().zone(Zones.Verb.SET, zone, 0, VmCommands.megabytes(value.substring(14))));
            } else {
                ctx.out().error(USAGE.with(name(), ZONECFG_USAGE.text()));
            }
        }

        private static int parse(final String typed) {
            try {
                return Math.max(1, Integer.parseInt(typed.trim()));
            } catch (final NumberFormatException e) {
                return ZoneDef.DEFAULT_SHARES;
            }
        }
    }

    /** zoneadm: lists the zones, or moves one along. */
    static final class Zoneadm implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && hasZones(computer);
        }

        @Override public String name() {
            return "zoneadm";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return ZONEADM_SUMMARY.text();
        }

        @Override public Text usage() {
            return ZONEADM_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("list [-cv] | -z <zone> install|boot|halt|reboot|uninstall",
                    Map.of("zone", ZoneCommands::zones));
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            if (args.isEmpty() || args.getFirst().equals("list")) {
                list(ctx, args.contains("-cv") || args.contains("-c"));
                return;
            }
            final int at = args.indexOf("-z");
            if (at < 0 || at + 2 >= args.size()) {
                ctx.out().error(USAGE.with(name(), ZONEADM_USAGE.text()));
                return;
            }
            final String zone = args.get(at + 1);
            final String verb = args.get(at + 2);
            if (verb.equals("reboot")) {
                final ICliComputer.OpResult halted = ctx.computer().zone(Zones.Verb.HALT, zone, 0, -1);
                report(ctx, halted.ok() ? ctx.computer().zone(Zones.Verb.BOOT, zone, 0, -1) : halted);
            } else if (ZONEADM.containsKey(verb)) {
                report(ctx, ctx.computer().zone(ZONEADM.get(verb), zone, 0, -1));
            } else {
                ctx.out().error(USAGE.with(name(), ZONEADM_USAGE.text()));
            }
        }

        private static void list(final CliContext ctx, final boolean all) {
            ctx.out().line("  ID NAME             STATUS     PATH                           BRAND    IP");
            ctx.out().line(String.format(Locale.ROOT, "%4d %-16s %-10s %-30s %-8s %s", 0, "global", "running", "/",
                    "native", "shared"));
            for (final ZoneDef zone : ctx.computer().zones()) {
                if (!all && zone.state() != ZoneDef.State.RUNNING) {
                    continue;
                }
                ctx.out().line(String.format(Locale.ROOT, "%4s %-16s %-10s %-30s %-8s %s",
                        zone.state() == ZoneDef.State.RUNNING ? String.valueOf(zone.number()) : "-", zone.name(),
                        zone.state().serializedName(), "/zones/" + zone.name(), "native", "shared"));
            }
        }
    }

    /** zlogin: a shell inside a running zone, every line after it run there until exit. */
    static final class Zlogin implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && hasZones(computer);
        }

        @Override public String name() {
            return "zlogin";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return ZLOGIN_SUMMARY.text();
        }

        @Override public Text usage() {
            return ZLOGIN_USAGE.text();
        }

        /* Only a zone that is up lets anybody in. */
        @Override public Offered next(final WordAt at) {
            return at.following("<zone>", Map.of("zone", there -> Offered.words(there.computer().zones().stream()
                    .filter(zone -> zone.state() == ZoneDef.State.RUNNING).map(ZoneDef::name).toList())));
        }

        @Override public List<Text> description() {
            return List.of(ZLOGIN_ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("zlogin web", ZLOGIN_EXAMPLE.text()));
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.args().isEmpty()) {
                ctx.out().error(USAGE.with(name(), ZLOGIN_USAGE.text()));
                return;
            }
            report(ctx, ctx.computer().zoneLogin(ctx.args().getFirst()));
        }
    }
}
