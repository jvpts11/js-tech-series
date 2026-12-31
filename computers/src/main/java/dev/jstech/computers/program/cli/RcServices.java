/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.service.ServiceFiles;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;

/**
 * The BSDs' {@code service} on the programs installed as services from an rc.d script
 * (computers/docs/design/internet.md): FreeBSD's in /usr/local/etc/rc.d, NetBSD's in /etc/rc.d, switched on to start
 * with the system by their line in /etc/rc.conf, which {@code service name enable} writes.
 */
@TextHolder
final class RcServices {

    private static final TextKey STARTING = TextKey.of("jsc.cli.rc.starting", "Starting %s.");
    private static final TextKey STOPPING = TextKey.of("jsc.cli.rc.stopping", "Stopping %s.");
    private static final TextKey WAITING = TextKey.of("jsc.cli.rc.waiting", "Waiting for PIDS: %s.");
    private static final TextKey NOT_RUNNING_STOP = TextKey.of("jsc.cli.rc.not_running_stop",
            "%s not running? (check /var/run/%s.pid).");
    private static final TextKey RUNNING = TextKey.of("jsc.cli.rc.running", "%s is running as pid %s.");
    private static final TextKey RUNNING_PORTS = TextKey.of("jsc.cli.rc.running_ports",
            "%s is running as pid %s, listening on %s.");
    private static final TextKey NOT_RUNNING = TextKey.of("jsc.cli.rc.not_running", "%s is not running.");
    private static final TextKey CANNOT_START = TextKey.of("jsc.cli.rc.cannot_start",
            "Cannot '%s' %s. Set %s_enable to YES in /etc/rc.conf or use 'one%s' instead of '%s'.");
    private static final TextKey NOT_ENABLED_NETBSD = TextKey.of("jsc.cli.rc.not_enabled_netbsd",
            "%s is not enabled - see rc.conf(5). Use /etc/rc.d/%s one%s to %s it anyway.");
    private static final TextKey FAILED = TextKey.of("jsc.cli.rc.failed", "%s%s: WARNING: failed to start %s");
    private static final TextKey ENABLED = TextKey.of("jsc.cli.rc.enabled", "%s enabled in /etc/rc.conf");
    private static final TextKey DISABLED = TextKey.of("jsc.cli.rc.disabled", "%s disabled in /etc/rc.conf");
    private static final TextKey UNKNOWN_VERB = TextKey.of("jsc.cli.rc.unknown_verb",
            "%s: unknown directive '%s'. Usage: %s [fast|force|one|quiet](start|stop|restart|status|enable|disable)");

    private RcServices() {
    }

    /** The scripts the player installed, by name, after the base system's in {@code service -l}. */
    static List<String> names(final ICliComputer computer) {
        computer.reloadServices();
        final List<String> out = new ArrayList<>();
        for (final ServiceReport one : computer.serviceReports()) {
            out.add(one.unit().name());
        }
        return out;
    }

    /** The scripts the player installed that start with the system, by their paths, for {@code service -e}. */
    static List<String> enabledPaths(final ICliComputer computer, final Platform platform) {
        computer.reloadServices();
        final List<String> out = new ArrayList<>();
        for (final ServiceReport one : computer.serviceReports()) {
            if (one.unit().startup() == ServiceUnit.Startup.AUTOMATIC) {
                out.add(dir(platform) + one.unit().name());
            }
        }
        return out;
    }

    /**
     * Runs {@code service name verb} on a script the player installed; false when there is no such script, which the
     * caller says as the base system does.
     */
    static boolean run(final CliContext ctx, final Platform platform, final String name, final String verb) {
        final ICliComputer c = ctx.computer();
        c.reloadServices();
        final ServiceReport own = ServiceShows.find(c, name, "");
        if (own == null) {
            return false;
        }
        final boolean once = verb.startsWith("one");
        final String act = once ? verb.substring("one".length()) : verb;
        final boolean on = own.unit().startup() == ServiceUnit.Startup.AUTOMATIC;
        // A service rc.conf does not turn on is started, stopped or restarted only with "one" before the verb.
        final boolean moves = act.equals("start") || act.equals("stop") || act.equals("restart");
        if (moves && !on && !once) {
            refuse(ctx, platform, name, act);
            return true;
        }
        switch (act) {
            case "start" -> start(ctx, platform, own, ServiceReport.Verb.START);
            case "stop" -> stop(ctx, own);
            case "restart" -> {
                stop(ctx, own);
                start(ctx, platform, own, ServiceReport.Verb.START);
            }
            case "status" -> status(ctx, own);
            case "enable" -> {
                c.setServiceStartup(name, ServiceUnit.Startup.AUTOMATIC);
                ctx.out().line(ENABLED.with(name));
            }
            case "disable" -> {
                c.setServiceStartup(name, ServiceUnit.Startup.MANUAL);
                ctx.out().line(DISABLED.with(name));
            }
            default -> ctx.out().error(UNKNOWN_VERB.with(dir(platform) + name, verb, dir(platform) + name));
        }
        return true;
    }

    /* Whether it runs, with its process and the ports it listens on, as its rc.d script says it. */
    private static void status(final CliContext ctx, final ServiceReport own) {
        final String name = own.unit().name();
        if (!own.run().active()) {
            ctx.out().line(NOT_RUNNING.with(name));
            return;
        }
        ctx.out().line(own.ports().isEmpty() ? RUNNING.with(name, own.run().pid())
                : RUNNING_PORTS.with(name, own.run().pid(), ServiceShows.ports(own.ports())));
    }

    private static void start(final CliContext ctx, final Platform platform, final ServiceReport own,
                              final ServiceReport.Verb verb) {
        final String name = own.unit().name();
        ctx.out().line(STARTING.with(name));
        if (ctx.computer().serviceCommand(name, verb) != ServiceReport.Outcome.DONE) {
            ctx.out().error(FAILED.with(dir(platform), name, name));
            ServiceShows.why(ctx, name);
        }
    }

    private static void stop(final CliContext ctx, final ServiceReport own) {
        final String name = own.unit().name();
        if (!own.run().active()) {
            ctx.out().line(NOT_RUNNING_STOP.with(name, name));
            return;
        }
        ctx.out().line(STOPPING.with(name));
        ctx.out().line(WAITING.with(own.run().pid()));
        ctx.computer().serviceCommand(name, ServiceReport.Verb.STOP);
    }

    private static void refuse(final CliContext ctx, final Platform platform, final String name, final String act) {
        if (platform == Platform.NETBSD) {
            ctx.out().error(NOT_ENABLED_NETBSD.with(name, name, act, act));
        } else {
            ctx.out().error(CANNOT_START.with(act, name, name, act, act));
        }
    }

    private static String dir(final Platform platform) {
        return platform == Platform.FREEBSD ? ServiceFiles.FREEBSD_RC_DIR : ServiceFiles.RC_DIR;
    }
}
