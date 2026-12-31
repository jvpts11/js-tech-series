/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.SystemdUnits;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * OpenRC's tools on Gentoo, the one distribution that does not come up under systemd: {@code rc-service} starts, stops
 * and asks after a service now, and {@code rc-update} puts one in the default runlevel, which starts with the system.
 * The services are the machine's own, a package's, and the programs a script in /etc/init.d runs
 * (computers/docs/design/internet.md); {@code rc-status} lists how they stand.
 */
final class OpenRcCommands {

    private OpenRcCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new RcService(), new RcUpdate());
    }

    /* A service by its name: one of a script's, or one of the system's and its packages'; null for neither. */
    @Nullable
    private static Service find(final ICliComputer computer, final String name) {
        final ServiceReport own = ServiceShows.findFresh(computer, name, "");
        if (own != null) {
            return new Service(own.unit().name(), own.run().state(),
                    own.unit().startup() == ServiceUnit.Startup.AUTOMATIC, true);
        }
        for (final SystemdUnits.Unit unit : computer.units()) {
            if (unit.name().equals(name)) {
                return new Service(name, unit.active() ? ServiceRun.State.ACTIVE : ServiceRun.State.INACTIVE, true,
                        false);
            }
        }
        return null;
    }

    /**
     * A service as OpenRC sees it.
     *
     * @param name     its name
     * @param state    how it stands
     * @param atBoot   whether it is in the default runlevel
     * @param scripted whether a script of the player's runs it, rather than the system or a package
     */
    private record Service(String name, ServiceRun.State state, boolean atBoot, boolean scripted) {

        boolean up() {
            return state == ServiceRun.State.ACTIVE || state == ServiceRun.State.WAITING;
        }
    }

    /* A command only Gentoo has. */
    private abstract static class OfOpenRc implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && SystemProcesses.openRc(computer.platform(), computer.packageManager());
        }

        @Override public boolean onSystem(final OsDef os) {
            return SystemProcesses.openRc(os.platform(), os.packageManager());
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }
    }

    /** {@code rc-service}: one service started, stopped or asked after now. */
    @TextHolder
    static final class RcService extends OfOpenRc {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openrc.service.summary",
                "start, stop or ask after a service");
        private static final TextKey USAGE = TextKey.of("jsc.cli.openrc.service.usage",
                "-l | <service> start|stop|restart|status");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openrc.service.about", "Acts on a service of this"
                + " system now: cronie, sshd, one a package installed, or one a script in /etc/init.d runs. A script"
                + " names its program in command= and what it is given in command_args=; with"
                + " supervisor=supervise-daemon the program is started again whenever it ends, after respawn_delay="
                + " seconds. rc-update add makes a service start with the system.");
        private static final TextKey EXAMPLE_START = TextKey.of("jsc.cli.openrc.service.example.start",
                "start it now, until it is stopped or the machine goes down");
        private static final TextKey EXAMPLE_LIST = TextKey.of("jsc.cli.openrc.service.example.list",
                "every service there is to name");
        private static final TextKey NO_SUCH = TextKey.of("jsc.cli.openrc.service.no_such",
                " * rc-service: service '%s' does not exist");
        private static final TextKey STARTING = TextKey.of("jsc.cli.openrc.service.starting", " * Starting %s ...");
        private static final TextKey STOPPING = TextKey.of("jsc.cli.openrc.service.stopping", " * Stopping %s ...");
        private static final TextKey ALREADY_UP = TextKey.of("jsc.cli.openrc.service.already_up",
                " * WARNING: %s has already been started");
        private static final TextKey ALREADY_DOWN = TextKey.of("jsc.cli.openrc.service.already_down",
                " * WARNING: %s is already stopped");
        private static final TextKey FAILED = TextKey.of("jsc.cli.openrc.service.failed",
                " * ERROR: %s failed to start");
        private static final TextKey STATUS = TextKey.of("jsc.cli.openrc.service.status", " * status: %s");
        private static final TextKey STARTED = TextKey.of("jsc.cli.openrc.service.started", "started");
        private static final TextKey STOPPED = TextKey.of("jsc.cli.openrc.service.stopped", "stopped");
        private static final TextKey CRASHED = TextKey.of("jsc.cli.openrc.service.crashed", "crashed");

        @Override public String name() {
            return "rc-service";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("rc-service factory-status start", EXAMPLE_START),
                    new Example("rc-service -l", EXAMPLE_LIST));
        }

        @Override public List<String> seeAlso() {
            return List.of("rc-update", "rc-status");
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            if (ctx.argCount() == 1 && (ctx.arg(0).equals("-l") || ctx.arg(0).equals("--list"))) {
                c.reloadServices();
                c.units().forEach(unit -> ctx.out().line(unit.name()));
                c.serviceReports().forEach(one -> ctx.out().line(one.unit().name()));
                return;
            }
            if (ctx.argCount() != 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final Service service = find(c, ctx.arg(0));
            if (service == null) {
                ctx.out().error(NO_SUCH.with(ctx.arg(0)));
                return;
            }
            switch (ctx.arg(1).toLowerCase(Locale.ROOT)) {
                case "start" -> start(ctx, service);
                case "stop" -> stop(ctx, service);
                case "restart" -> {
                    if (service.up()) {
                        stop(ctx, service);
                    }
                    start(ctx, find(c, service.name()));
                }
                case "status" -> ctx.out().line(STATUS.with(switch (service.state()) {
                    case ACTIVE, WAITING -> STARTED;
                    case INACTIVE -> STOPPED;
                    case FAILED -> CRASHED;
                }));
                default -> ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            }
        }

        private static void start(final CliContext ctx, @Nullable final Service service) {
            if (service == null) {
                return;
            }
            if (service.up()) {
                ctx.out().warn(ALREADY_UP.with(service.name()));
                return;
            }
            ctx.out().line(STARTING.with(service.name()));
            final boolean started = service.scripted()
                    ? ctx.computer().serviceCommand(service.name(), ServiceReport.Verb.START)
                    == ServiceReport.Outcome.DONE : ctx.computer().startUnit(service.name(), true);
            if (!started) {
                ctx.out().error(FAILED.with(service.name()));
                ServiceShows.why(ctx, service.name());
            }
        }

        private static void stop(final CliContext ctx, final Service service) {
            if (!service.up()) {
                ctx.out().warn(ALREADY_DOWN.with(service.name()));
                return;
            }
            ctx.out().line(STOPPING.with(service.name()));
            if (service.scripted()) {
                ctx.computer().serviceCommand(service.name(), ServiceReport.Verb.STOP);
            } else {
                ctx.computer().startUnit(service.name(), false);
            }
        }
    }

    /** {@code rc-update}: what the default runlevel starts with the system. */
    @TextHolder
    static final class RcUpdate extends OfOpenRc {

        /* The runlevel a Gentoo comes up in, and the only one this machine has. */
        private static final String RUNLEVEL = "default";
        private static final int NAME_W = 21;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.openrc.update.summary",
                "set which services start with the system");
        private static final TextKey USAGE = TextKey.of("jsc.cli.openrc.update.usage",
                "[show] | add <service> [default] | del <service> [default]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.openrc.update.about", "Puts a service in the"
                + " default runlevel, which starts with the system, or takes it out; with nothing after it, lists what"
                + " is in it. It starts or stops nothing by itself: that is rc-service's.");
        private static final TextKey EXAMPLE_ADD = TextKey.of("jsc.cli.openrc.update.example.add",
                "start it with the system from now on");
        private static final TextKey NO_SUCH = TextKey.of("jsc.cli.openrc.update.no_such",
                " * rc-update: service '%s' does not exist");
        private static final TextKey ADDED = TextKey.of("jsc.cli.openrc.update.added",
                " * service %s added to runlevel %s");
        private static final TextKey REMOVED = TextKey.of("jsc.cli.openrc.update.removed",
                " * service %s removed from runlevel %s");
        private static final TextKey ALREADY_IN = TextKey.of("jsc.cli.openrc.update.already_in",
                " * rc-update: %s already installed in runlevel '%s'; skipping");
        private static final TextKey NOT_IN = TextKey.of("jsc.cli.openrc.update.not_in",
                " * rc-update: service '%s' is not in the runlevel '%s'");
        private static final TextKey NO_RUNLEVEL = TextKey.of("jsc.cli.openrc.update.no_runlevel",
                " * rc-update: '%s' is not a valid runlevel");
        private static final TextKey BY_ITSELF = TextKey.of("jsc.cli.openrc.update.by_itself",
                " * rc-update: %s is the system's own and stays in runlevel %s");

        @Override public String name() {
            return "rc-update";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("rc-update add factory-status default", EXAMPLE_ADD));
        }

        @Override public List<String> seeAlso() {
            return List.of("rc-service", "rc-status");
        }

        @Override public Offered next(final WordAt at) {
            return at.following("[show] | add <service> [default] | del <service> [default]");
        }

        @Override public void run(final CliContext ctx) {
            final String verb = ctx.hasArgs() ? ctx.arg(0).toLowerCase(Locale.ROOT) : "show";
            if (verb.equals("show")) {
                show(ctx);
                return;
            }
            final boolean adds = verb.equals("add");
            if (!adds && !verb.equals("del") && !verb.equals("delete") || ctx.argCount() < 2 || ctx.argCount() > 3) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            if (ctx.argCount() == 3 && !ctx.arg(2).equals(RUNLEVEL)) {
                ctx.out().error(NO_RUNLEVEL.with(ctx.arg(2)));
                return;
            }
            final Service service = find(ctx.computer(), ctx.arg(1));
            if (service == null) {
                ctx.out().error(NO_SUCH.with(ctx.arg(1)));
            } else if (adds == service.atBoot()) {
                ctx.out().warn((adds ? ALREADY_IN : NOT_IN).with(service.name(), RUNLEVEL));
            } else if (!service.scripted()) {
                // What the system and its packages bring starts with it: only a script is the player's to take out.
                ctx.out().warn(BY_ITSELF.with(service.name(), RUNLEVEL));
            } else {
                ctx.computer().setServiceStartup(service.name(),
                        adds ? ServiceUnit.Startup.AUTOMATIC : ServiceUnit.Startup.MANUAL);
                ctx.out().line((adds ? ADDED : REMOVED).with(service.name(), RUNLEVEL));
            }
        }

        /* What starts with the system, a service a line beside its runlevel, as rc-update show prints it. */
        private static void show(final CliContext ctx) {
            ctx.computer().reloadServices();
            final List<String> names = new ArrayList<>();
            ctx.computer().units().forEach(unit -> names.add(unit.name()));
            for (final ServiceReport one : ctx.computer().serviceReports()) {
                if (one.unit().startup() == ServiceUnit.Startup.AUTOMATIC) {
                    names.add(one.unit().name());
                }
            }
            for (final String name : names) {
                ctx.out().line(CliText.padLeft(name, NAME_W) + " | " + RUNLEVEL);
            }
        }
    }
}
