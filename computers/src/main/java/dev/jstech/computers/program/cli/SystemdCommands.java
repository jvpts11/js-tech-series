/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.computers.os.service.ServiceFiles;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * systemd's tool on the Linux distributions that come up under it, which is all of them but Gentoo: what services the
 * machine has, and starting and stopping them.
 */
final class SystemdCommands {

    private SystemdCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Systemctl(), new Hostnamectl());
    }

    /**
     * {@code hostnamectl}: what the computer is called and what it runs, and giving it another name, as systemd's own
     * tool has it.
     */
    @TextHolder
    static final class Hostnamectl implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.systemd.hostnamectl.summary",
                "show or set what this computer is called");
        private static final TextKey USAGE = TextKey.of("jsc.cli.systemd.hostnamectl.usage",
                "[status | hostname [name] | set-hostname name]");
        private static final TextKey STATIC = TextKey.of("jsc.cli.systemd.hostnamectl.static", " Static hostname: %s");
        private static final TextKey SYSTEM = TextKey.of("jsc.cli.systemd.hostnamectl.system", "Operating System: %s");
        private static final TextKey KERNEL = TextKey.of("jsc.cli.systemd.hostnamectl.kernel", "          Kernel: %s");
        private static final TextKey ARCHITECTURE = TextKey.of("jsc.cli.systemd.hostnamectl.architecture",
                "    Architecture: %s");
        private static final TextKey INVALID = TextKey.of("jsc.cli.systemd.hostnamectl.invalid",
                "Could not set static hostname: Invalid static hostname '%s'");

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /** Not on Gentoo, which comes up under OpenRC and has no systemd. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && !SystemProcesses.openRc(computer.platform(), computer.packageManager());
        }

        @Override public boolean onSystem(final OsDef os) {
            return !SystemProcesses.openRc(os.platform(), os.packageManager());
        }

        @Override public String name() {
            return "hostnamectl";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<String> seeAlso() {
            return List.of("hostname");
        }

        @Override public void run(final CliContext ctx) {
            final String verb = ctx.hasArgs() ? ctx.arg(0) : "status";
            final boolean names = verb.equals("hostname") || verb.equals("set-hostname");
            if (names && ctx.argCount() == 2) {
                final String wanted = ctx.arg(1).toLowerCase(Locale.ROOT);
                if (!Hostnames.valid(wanted) || !ctx.computer().setHostname(wanted)) {
                    ctx.out().error(INVALID.with(ctx.arg(1)));
                } else if (!ctx.computer().hostnameConflict().isEmpty()) {
                    ctx.out().warn(ctx.computer().hostnameConflict());
                }
            } else if (verb.equals("hostname") && ctx.argCount() == 1) {
                ctx.out().line(ctx.computer().hostname());
            } else if (verb.equals("status") && ctx.argCount() <= 1) {
                status(ctx);
            } else {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        private static void status(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final ICliComputer.SystemInfo system = computer.systemInfo();
            ctx.out().line(STATIC.with(computer.hostname()));
            if (system != null) {
                ctx.out().line(SYSTEM.with(system.os()));
                ctx.out().line(KERNEL.with(system.kernel()));
            }
            ctx.out().line(ARCHITECTURE.with(KernelNames.architecture(computer.platform(), computer.processorBits(),
                    computer.processorIsa(), computer.processorDesign())));
        }
    }

    /**
     * {@code systemctl}: the units the machine runs, one of them in full, and starting and stopping one now; and the
     * programs installed as services from unit files in /etc/systemd/system (computers/docs/design/internet.md),
     * enabled to start with the system and started again when they fall, as their units say.
     */
    @TextHolder
    static final class Systemctl implements ICliCommand {

        private static final String ROW = "%-28s %-6s %-10s %-12s %s";
        private static final String WANTS = "/etc/systemd/system/multi-user.target.wants/";
        /* The target a system with a desktop comes up to. */
        private static final String GRAPHICAL = "graphical.target";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.systemd.systemctl.summary",
                "list the system's services, and start and stop them");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.systemd.systemctl.about", "Lists the services"
                + " this system runs: cron, ssh, every service a package installed, and every unit file written in"
                + " /etc/systemd/system. status shows one of them, start and stop act on it now, enable and disable"
                + " set whether it starts with the system (--now does both), and daemon-reload reads the unit files"
                + " again. A unit's Restart= starts its program again when it falls, after RestartSec=, unless it fell"
                + " five times in ten seconds.");
        private static final TextKey LISTED = TextKey.of("jsc.cli.systemd.systemctl.listed", "%s loaded units listed.");
        private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.systemd.systemctl.not_found",
                "Unit %s could not be found.");
        private static final TextKey FAILED = TextKey.of("jsc.cli.systemd.systemctl.failed",
                "Failed to %s %s: Unit %s not found.");
        private static final TextKey NO_FILE = TextKey.of("jsc.cli.systemd.systemctl.no_file",
                "Failed to %s unit: Unit file %s does not exist.");
        private static final TextKey NO_FILES_FOR = TextKey.of("jsc.cli.systemd.systemctl.no_files_for",
                "No files found for %s.");
        private static final TextKey LOADED = TextKey.of("jsc.cli.systemd.systemctl.loaded",
                "     Loaded: loaded (/lib/systemd/system/%s; enabled; preset: enabled)");
        private static final TextKey ACTIVE = TextKey.of("jsc.cli.systemd.systemctl.active",
                "     Active: active (running)");
        private static final TextKey INACTIVE = TextKey.of("jsc.cli.systemd.systemctl.inactive",
                "     Active: inactive (dead)");
        private static final TextKey OWN_LOADED = TextKey.of("jsc.cli.systemd.systemctl.own_loaded",
                "     Loaded: loaded (%s; %s; preset: enabled)");
        private static final TextKey OWN_ACTIVE = TextKey.of("jsc.cli.systemd.systemctl.own_active",
                "     Active: %s for %s");
        private static final TextKey MAIN_PID = TextKey.of("jsc.cli.systemd.systemctl.main_pid",
                "   Main PID: %s (%s)");
        private static final TextKey MEMORY = TextKey.of("jsc.cli.systemd.systemctl.memory", "     Memory: %s");
        private static final TextKey MEMORY_MAX = TextKey.of("jsc.cli.systemd.systemctl.memory_max",
                "     Memory: %s (max: %s)");
        private static final TextKey STATUS = TextKey.of("jsc.cli.systemd.systemctl.status", "     Status: \"%s\"");
        private static final TextKey PORT_WITH = TextKey.of("jsc.cli.systemd.systemctl.port_with",
                "port 80 is with %s: stop it, or put this service on another server");
        private static final TextKey JOB_FAILED = TextKey.of("jsc.cli.systemd.systemctl.job_failed",
                "Job for %s failed because the control process exited with error code. See \"systemctl status %s\""
                        + " for details.");
        private static final TextKey MASKED = TextKey.of("jsc.cli.systemd.systemctl.masked",
                "Failed to start %s: Unit %s is masked.");
        private static final TextKey SYMLINK = TextKey.of("jsc.cli.systemd.systemctl.symlink",
                "Created symlink %s -> %s.");
        private static final TextKey REMOVED = TextKey.of("jsc.cli.systemd.systemctl.removed", "Removed \"%s\".");

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /** Not on Gentoo, whose services are OpenRC's to keep. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && !SystemProcesses.openRc(computer.platform(), computer.packageManager());
        }

        @Override public boolean onSystem(final OsDef os) {
            return !SystemProcesses.openRc(os.platform(), os.packageManager());
        }

        @Override public String name() {
            return "systemctl";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[list-units] | daemon-reload | status|start|stop|restart|is-active|is-enabled|cat"
                    + " unit | enable|disable [--now] unit");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("systemctl enable --now factory-status", ABOUT),
                    new Example("systemctl status factory-status", ABOUT));
        }

        @Override public void run(final CliContext ctx) {
            final String verb = ctx.hasArgs() ? ctx.arg(0) : "list-units";
            if (verb.equals("list-units")) {
                list(ctx);
                return;
            }
            if (verb.equals("daemon-reload")) {
                ctx.computer().reloadServices();
                return;
            }
            if (verb.equals("isolate") && ctx.argCount() == 2 && ctx.arg(1).equals(GRAPHICAL)
                    && ctx.computer().hasDesktop()) {
                ctx.out().line(StartxCommand.WITH_THE_SYSTEM);
                return;
            }
            final boolean now = ctx.argCount() == 3 && "--now".equals(ctx.arg(1));
            if (ctx.argCount() != 2 && !now) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String typed = ctx.arg(ctx.argCount() - 1);
            final boolean asks = verb.equals("status") || verb.equals("is-active") || verb.equals("is-enabled");
            // A unit file written since systemd last looked is read when something is to be done to it by name.
            final ServiceReport own = asks ? ServiceShows.find(ctx.computer(), typed, SystemdUnits.SUFFIX)
                    : ServiceShows.findFresh(ctx.computer(), typed, SystemdUnits.SUFFIX);
            if (own != null) {
                runOwn(ctx, verb, own, now);
                return;
            }
            final SystemdUnits.Unit unit = find(ctx, typed);
            final String full = unitName(typed);
            switch (verb) {
                case "status" -> {
                    if (unit == null) {
                        ctx.out().error(NOT_FOUND.with(full));
                        return;
                    }
                    ctx.out().line((unit.active() ? "* " : "o ") + full + " - " + unit.description());
                    ctx.out().line(LOADED.with(full));
                    ctx.out().line(unit.active() ? ACTIVE : INACTIVE);
                    final String taker = unit.active() ? ctx.computer().portTaker(unitName(typed).substring(0,
                            full.length() - SystemdUnits.SUFFIX.length())) : "";
                    if (!taker.isEmpty()) {
                        ctx.out().line(STATUS.with(PORT_WITH.with(taker)));
                    }
                }
                case "is-active" -> ctx.out().line(unit != null && unit.active() ? "active" : "inactive");
                case "is-enabled" -> ctx.out().line(unit != null ? "enabled" : "not-found");
                case "start", "stop" -> act(ctx, verb, typed, verb.equals("start"));
                case "restart" -> {
                    if (act(ctx, verb, typed, false)) {
                        ctx.computer().startUnit(typed, true);
                    }
                }
                case "enable", "disable" -> {
                    // The system's own units start with it whatever is asked, so only --now has anything to do.
                    if (unit == null) {
                        ctx.out().error(NO_FILE.with(verb, full));
                    } else if (now) {
                        act(ctx, verb.equals("enable") ? "start" : "stop", typed, verb.equals("enable"));
                    }
                }
                case "cat" -> ctx.out().error(NO_FILES_FOR.with(full));
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        /* What is asked of a service the player installed from a unit file. */
        private static void runOwn(final CliContext ctx, final String verb, final ServiceReport own,
                                   final boolean now) {
            final String name = own.unit().name();
            final String full = name + SystemdUnits.SUFFIX;
            final ICliComputer c = ctx.computer();
            switch (verb) {
                case "status" -> status(ctx, own);
                case "is-active" -> ctx.out().line(own.run().state().id());
                case "is-enabled" -> ctx.out().line(enabled(own.unit()) ? "enabled" : "disabled");
                case "start" -> started(ctx, c.serviceCommand(name, ServiceReport.Verb.START), full);
                case "stop" -> c.serviceCommand(name, ServiceReport.Verb.STOP);
                case "restart" -> started(ctx, c.serviceCommand(name, ServiceReport.Verb.RESTART), full);
                case "enable" -> {
                    c.setServiceStartup(name, ServiceUnit.Startup.AUTOMATIC);
                    ctx.out().line(SYMLINK.with(WANTS + full, ServiceFiles.SYSTEMD_DIR + full));
                    if (now) {
                        started(ctx, c.serviceCommand(name, ServiceReport.Verb.START), full);
                    }
                }
                case "disable" -> {
                    c.setServiceStartup(name, ServiceUnit.Startup.MANUAL);
                    ctx.out().line(REMOVED.with(WANTS + full));
                    if (now) {
                        c.serviceCommand(name, ServiceReport.Verb.STOP);
                    }
                }
                case "cat" -> {
                    final ICliComputer.FsResult file = c.readFile(ServiceFiles.SYSTEMD_DIR + full);
                    ctx.out().line("# " + ServiceFiles.SYSTEMD_DIR + full);
                    if (file.ok()) {
                        for (final String line : file.message().english().split("\r?\n", -1)) {
                            ctx.out().line(line);
                        }
                    }
                }
                default -> ctx.out().error(CliTexts.USAGE.with("systemctl", Text.literal(verb)));
            }
        }

        /* A unit as systemctl status shows it: its lines, its process, its memory and its journal's last lines. */
        private static void status(final CliContext ctx, final ServiceReport own) {
            final ServiceUnit unit = own.unit();
            final String full = unit.name() + SystemdUnits.SUFFIX;
            final ServiceRun run = own.run();
            ctx.out().line((run.active() ? "* " : "o ") + full + " - " + unit.description());
            ctx.out().line(OWN_LOADED.with(ServiceFiles.SYSTEMD_DIR + full, enabled(unit) ? "enabled" : "disabled"));
            ctx.out().line(run.state() == ServiceRun.State.INACTIVE && run.since() == 0L ? INACTIVE.text()
                    : OWN_ACTIVE.with(run.state().shown(), ServiceShows.span(own.forTicks())));
            if (run.active()) {
                // What the service says of itself first, as systemd puts sd_notify's STATUS under Active.
                if (!own.status().english().isEmpty()) {
                    ctx.out().line(STATUS.with(own.status()));
                }
                ctx.out().line(MAIN_PID.with(run.pid(), unit.name()));
                ctx.out().line(own.limitMb() > 0
                        ? MEMORY_MAX.with(ServiceShows.memory(own.memoryMb()), ServiceShows.memory(own.limitMb()))
                        : MEMORY.with(ServiceShows.memory(own.memoryMb())));
            }
            if (!own.journal().isEmpty()) {
                ctx.out().line("");
                for (final Text line : own.journal()) {
                    ctx.out().line(line);
                }
            }
        }

        /* Says why the unit would not start, as systemctl does, when it would not. */
        private static void started(final CliContext ctx, final ServiceReport.Outcome outcome, final String full) {
            switch (outcome) {
                case DONE -> {
                }
                case DISABLED -> ctx.out().error(MASKED.with(full, full));
                case NO_SUCH -> ctx.out().error(FAILED.with("start", full, full));
                default -> ctx.out().error(JOB_FAILED.with(full, full));
            }
        }

        private static boolean enabled(final ServiceUnit unit) {
            return unit.startup() == ServiceUnit.Startup.AUTOMATIC;
        }

        /* Every unit, a line each, as list-units shows the services; the player's after the system's. */
        private static void list(final CliContext ctx) {
            final List<SystemdUnits.Unit> units = ctx.computer().units();
            final List<ServiceReport> own = ctx.computer().serviceReports();
            ctx.out().line(String.format(Locale.ROOT, ROW, "UNIT", "LOAD", "ACTIVE", "SUB", "DESCRIPTION"));
            for (final SystemdUnits.Unit unit : units) {
                row(ctx, unit.name(), unit.active() ? "active" : "inactive", unit.active() ? "running" : "dead",
                        unit.description());
            }
            for (final ServiceReport one : own) {
                final ServiceRun.State state = one.run().state();
                row(ctx, one.unit().name(), state.id(), state.sub(), one.unit().description());
            }
            ctx.out().line("");
            ctx.out().line(LISTED.with(units.size() + own.size()));
        }

        private static void row(final CliContext ctx, final String name, final String active, final String sub,
                                final String description) {
            // Cut to the terminal's width, as systemctl cuts its lines, so a description never folds under UNIT.
            final String row = String.format(Locale.ROOT, ROW, name + SystemdUnits.SUFFIX, "loaded", active, sub,
                    description);
            final int width = ctx.out().width();
            ctx.out().line(width > 0 && row.length() > width ? row.substring(0, Math.max(0, width - 1)) : row);
        }

        /* Starts or stops the unit, saying so only when the machine has none of that name, as systemctl does. */
        private static boolean act(final CliContext ctx, final String verb, final String typed, final boolean on) {
            if (!ctx.computer().startUnit(typed, on)) {
                final String full = unitName(typed);
                ctx.out().error(FAILED.with(verb, full, full));
                return false;
            }
            return true;
        }

        @Nullable
        private static SystemdUnits.Unit find(final CliContext ctx, final String typed) {
            final String full = unitName(typed);
            for (final SystemdUnits.Unit unit : ctx.computer().units()) {
                if ((unit.name() + SystemdUnits.SUFFIX).equals(full)) {
                    return unit;
                }
            }
            return null;
        }

        private static String unitName(final String typed) {
            return typed.endsWith(SystemdUnits.SUFFIX) ? typed : typed + SystemdUnits.SUFFIX;
        }
    }
}
