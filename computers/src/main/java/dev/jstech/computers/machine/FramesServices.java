/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.operation.payload.desktop.ServicesPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * A Frames computer's services as its Services window lists them (computers/docs/design/internet.md): the system's own,
 * each one a switch the system already has (its firewall, its scheduler, its remote control); those a package
 * installed; and the programs installed as services with {@code sc}, which the window starts, stops and sets.
 */
@TextHolder
public final class FramesServices {

    private static final TextKey FIREWALL = TextKey.of("jsc.services.firewall", "Frames Firewall");
    private static final TextKey FIREWALL_ABOUT = TextKey.of("jsc.services.firewall.about",
            "Keeps out what the firewall's rules do not let in.");
    private static final TextKey SCHEDULER = TextKey.of("jsc.services.scheduler", "Task Scheduler");
    private static final TextKey SCHEDULER_ABOUT = TextKey.of("jsc.services.scheduler.about",
            "Runs the jobs set to run at their times.");
    private static final TextKey REMOTE = TextKey.of("jsc.services.remote", "Remote Control");
    private static final TextKey REMOTE_ABOUT = TextKey.of("jsc.services.remote.about",
            "Lets this computer be worked from another one on the network.");
    private static final TextKey SPOOLER = TextKey.of("jsc.services.spooler", "Print Spooler");
    private static final TextKey SPOOLER_ABOUT = TextKey.of("jsc.services.spooler.about",
            "Holds what is sent to the printers until they print it.");

    private FramesServices() {
    }

    /** Every service the computer has, the system's first, as its Services window lists them. */
    public static List<ServicesPayload.Service> of(final IOsHost machine) {
        final List<ServicesPayload.Service> out = new ArrayList<>();
        final ComputerConsoleState console = machine.console();
        if (console == null) {
            return out;
        }
        for (final SystemService one : SystemService.values()) {
            out.add(systemRow(one, console));
        }
        for (final ProgramSpec spec : OpenBsdServices.installedServices(console)) {
            out.add(packageRow(machine, spec));
        }
        for (final ServiceReport own : ServiceRunner.reports(machine)) {
            out.add(ownRow(own));
        }
        return out;
    }

    /**
     * Does what the window asked of the service {@code name}: {@code start}, {@code stop}, {@code restart}, a
     * {@code startup} of auto, demand or disabled, or {@code recovery} on or off. The system's own are their switches;
     * a package's are started and ended as Server Admin does.
     */
    public static void act(final IOsHost machine, final String verb, final String name, final String arg) {
        final ComputerConsoleState console = machine.console();
        if (console == null) {
            return;
        }
        final SystemService system = systemService(name);
        if (system != null) {
            switchSystem(system, console, verb);
            machine.setChanged();
            return;
        }
        final ProgramSpec spec = packageService(console, name);
        if (spec != null) {
            switchPackage(machine, spec, verb);
            machine.setChanged();
            return;
        }
        actOnOwn(machine, verb, name, arg);
    }

    /**
     * Whether {@code name} is already a service of the system's own or of an installed package, so none put in can be
     * called that: the window and what it asks for know a service by its name alone. Frames tells names apart by their
     * letters, not by their case.
     */
    public static boolean taken(final ComputerConsoleState console, final String name) {
        for (final SystemService one : SystemService.values()) {
            if (one.name.equalsIgnoreCase(name)) {
                return true;
            }
        }
        for (final ProgramSpec spec : OpenBsdServices.installedServices(console)) {
            if (spec.commandName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code one} can be stopped, and so restarted: every service but the system's own print spooler. */
    public static boolean stoppable(final ServicesPayload.Service one) {
        return !one.fixed() || !SystemService.SPOOLER_SERVICE.name.equals(one.name());
    }

    private static ServicesPayload.Service systemRow(final SystemService one, final ComputerConsoleState console) {
        return new ServicesPayload.Service(one.name, one.shown.text(), one.about.text(), "",
                one.running.test(console) ? ServicesPayload.Service.RUNNING : ServicesPayload.Service.STOPPED,
                ServiceUnit.Startup.AUTOMATIC.id(), false, true, 0);
    }

    private static ServicesPayload.Service packageRow(final IOsHost machine, final ProgramSpec spec) {
        return new ServicesPayload.Service(spec.commandName(), Text.literal(spec.displayName()),
                Text.literal(spec.description()), "", machine.serviceRunning(spec)
                ? ServicesPayload.Service.RUNNING : ServicesPayload.Service.STOPPED,
                ServiceUnit.Startup.AUTOMATIC.id(), false, true, 0);
    }

    private static ServicesPayload.Service ownRow(final ServiceReport own) {
        final ServiceUnit unit = own.unit();
        final ServiceRun run = own.run();
        final String state = run.active() ? ServicesPayload.Service.RUNNING
                : run.state() == ServiceRun.State.WAITING ? ServicesPayload.Service.STARTING
                : ServicesPayload.Service.STOPPED;
        return new ServicesPayload.Service(unit.name(), Text.literal(unit.description()),
                Text.literal(unit.description()), unit.commandLine(), state, unit.startup().id(),
                unit.restart() != ServiceUnit.Restart.NO, false, run.pid());
    }

    @Nullable
    private static SystemService systemService(final String name) {
        for (final SystemService one : SystemService.values()) {
            if (one.name.equals(name)) {
                return one;
            }
        }
        return null;
    }

    @Nullable
    private static ProgramSpec packageService(final ComputerConsoleState console, final String name) {
        for (final ProgramSpec spec : OpenBsdServices.installedServices(console)) {
            if (spec.commandName().equals(name)) {
                return spec;
            }
        }
        return null;
    }

    /* The system's own services are switches: started, stopped, or both for a restart. */
    private static void switchSystem(final SystemService one, final ComputerConsoleState console,
                                     final String verb) {
        switch (verb) {
            case "start" -> one.set.accept(console, true);
            case "stop" -> one.set.accept(console, false);
            case "restart" -> {
                one.set.accept(console, false);
                one.set.accept(console, true);
            }
            default -> {
            }
        }
    }

    /* A package's service is ended and started as Server Admin does. */
    private static void switchPackage(final IOsHost machine, final ProgramSpec spec, final String verb) {
        if ("stop".equals(verb) || "restart".equals(verb)) {
            machine.endService(spec.id());
        }
        if ("start".equals(verb) || "restart".equals(verb)) {
            machine.startService(spec.id());
        }
    }

    /* A service the player put in goes through the runner, which also sets its startup and recovery. */
    private static void actOnOwn(final IOsHost machine, final String verb, final String name, final String arg) {
        switch (verb) {
            case "start" -> ServiceRunner.start(machine, name);
            case "stop" -> ServiceRunner.stop(machine, name);
            case "restart" -> ServiceRunner.restart(machine, name);
            case "startup" -> ServiceUnit.Startup.byId(arg).ifPresent(startup ->
                    ServiceRunner.setStartup(machine, name, startup));
            case "recovery" -> ServiceRunner.setRestart(machine, name, "on".equals(arg)
                    ? ServiceUnit.Restart.ON_FAILURE : ServiceUnit.Restart.NO, 0);
            default -> {
            }
        }
    }

    /* The system's own services: each one a switch the computer already keeps. */
    private enum SystemService {
        FIREWALL_SERVICE("MpsSvc", FIREWALL, FIREWALL_ABOUT, console -> console.firewall().on(),
                (console, on) -> console.setFirewall(console.firewall().turned(on))),
        SCHEDULER_SERVICE("Schedule", SCHEDULER, SCHEDULER_ABOUT, console -> console.settings().cronEnabled(),
                (console, on) -> console.settings().setCronEnabled(on)),
        REMOTE_SERVICE("TermService", REMOTE, REMOTE_ABOUT, console -> console.settings().remoteAllowed(),
                (console, on) -> console.settings().setRemoteAllowed(on)),
        // The spooler is always there to print to; stopping it would leave the printers with nothing to take.
        SPOOLER_SERVICE("Spooler", SPOOLER, SPOOLER_ABOUT, console -> true, (console, on) -> {
        });

        private final String name;
        private final TextKey shown;
        private final TextKey about;
        private final Predicate<ComputerConsoleState> running;
        private final BiConsumer<ComputerConsoleState, Boolean> set;

        SystemService(final String name, final TextKey shown, final TextKey about,
                      final Predicate<ComputerConsoleState> running,
                      final BiConsumer<ComputerConsoleState, Boolean> set) {
            this.name = name;
            this.shown = shown;
            this.about = about;
            this.running = running;
            this.set = set;
        }
    }
}
