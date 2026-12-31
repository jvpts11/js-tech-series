/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.boot.BootPhases;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.computers.os.service.ServiceFiles;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceReport.Outcome;
import dev.jstech.computers.os.service.ServiceRun;
import dev.jstech.computers.os.service.ServiceTable;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Runs the programs a system has as services (computers/docs/design/internet.md): it reads them from where the system
 * writes them down, starts those set to start with the system as it comes up, starts one again when it falls as its
 * unit says, after its wait and within the start limit, and starts, stops and switches them as the system's tools
 * ask. A service runs as an ordinary process with no window, and holds the machine's memory as any program does.
 */
@TextHolder
public final class ServiceRunner {

    private static final TextKey STAMPED = TextKey.of("jsc.service.journal.stamped", "Day %s %s %s");
    private static final TextKey STARTED = TextKey.of("jsc.service.journal.started", "Started %s.");
    private static final TextKey STOPPED = TextKey.of("jsc.service.journal.stopped", "Stopped %s.");
    private static final TextKey ENDED_WELL = TextKey.of("jsc.service.journal.ended_well",
            "%s: Deactivated successfully.");
    private static final TextKey ENDED_FAILED = TextKey.of("jsc.service.journal.ended_failed",
            "%s: Main process exited, status=1/FAILURE");
    private static final TextKey RESTARTING = TextKey.of("jsc.service.journal.restarting",
            "%s: Scheduled restart job, restart counter is at %s.");
    private static final TextKey TOO_QUICKLY = TextKey.of("jsc.service.journal.too_quickly",
            "%s: Start request repeated too quickly.");
    private static final TextKey NOT_STARTED = TextKey.of("jsc.service.journal.not_started",
            "Failed to start %s: %s");
    /* A line the service's own program wrote, as a journal shows one: the service, its process, what it said. */
    private static final TextKey SAID = TextKey.of("jsc.service.journal.said", "%s[%s]: %s");
    /* How many of the last lines a running service wrote stand under it, and how many are kept of one that ended. */
    private static final int SAID_LINES = 6;
    private static final int LAST_WORDS = 3;
    private static final long TICKS_PER_DAY = 24000L;
    private static final long MINUTES_FROM = 6L * 60L;

    private ServiceRunner() {
    }

    /**
     * The system has come up: what it ran before is gone, its services are read again from where it writes them, and
     * those set to start with it start.
     */
    public static void cameUp(final IOsHost machine) {
        machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            if (console == null) {
                return null;
            }
            final ServiceTable table = console.services();
            forgetEarlierRuns(table, machine.programs());
            reload(machine);
            startAutomatic(machine, table);
            return null;
        });
    }

    /**
     * A tick of the machine's: a service whose process ended is started again or left down as its unit says, and one
     * whose wait is over is started. Nothing while the system is not up, as it was the system that ran them.
     */
    public static void tick(final IOsHost machine, final BootPhases phases, final Level level) {
        final ComputerConsoleState console = machine.console();
        if (console == null || !console.services().watched() || !machine.isRunning() || !phases.systemMounted()
                || phases.booting() || phases.goingDown()) {
            return;
        }
        machine.asItself(() -> {
            watch(machine, console.services(), level.getGameTime());
            return null;
        });
    }

    /** Every service the system has, as its tools list them. */
    public static List<ServiceReport> reports(final IOsHost machine) {
        return machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            final List<ServiceReport> out = new ArrayList<>();
            if (console != null) {
                for (final ServiceUnit unit : console.services().units()) {
                    out.add(reportOf(machine, console.services(), unit));
                }
            }
            return out;
        });
    }

    /** That service, as {@code systemctl status} shows it; null when the system has none of that name. */
    @Nullable
    public static ServiceReport report(final IOsHost machine, final String name) {
        // Only the one asked for is put together: a report reads its process, its ports and its journal.
        return machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            final ServiceUnit unit = console == null ? null : console.services().unit(name);
            return unit == null ? null : reportOf(machine, console.services(), unit);
        });
    }

    /** Starts that service now, unless it runs already. */
    public static Outcome start(final IOsHost machine, final String name) {
        return acting(machine, name, (console, unit) -> {
            if (unit.startup() == ServiceUnit.Startup.DISABLED) {
                return Outcome.DISABLED;
            }
            if (console.services().run(name).active()) {
                return Outcome.DONE;
            }
            return launch(machine, console.services(), unit, true) ? Outcome.DONE : Outcome.NOT_STARTED;
        });
    }

    /** Stops that service now: it stays down, whatever its policy says, until it is started again. */
    public static Outcome stop(final IOsHost machine, final String name) {
        return acting(machine, name, (console, unit) -> {
            halt(machine, console.services(), unit);
            return Outcome.DONE;
        });
    }

    /** Stops that service and starts it again. */
    public static Outcome restart(final IOsHost machine, final String name) {
        final Outcome stopped = stop(machine, name);
        return stopped == Outcome.DONE ? start(machine, name) : stopped;
    }

    /**
     * Sets whether that service starts with the system: kept with the system on Linux and Frames, and written in
     * rc.conf on the BSDs, where the system reads it.
     */
    public static Outcome setStartup(final IOsHost machine, final String name, final ServiceUnit.Startup startup) {
        return acting(machine, name, (console, unit) -> {
            console.services().put(unit.withStartup(startup));
            writeStartup(machine, name, startup == ServiceUnit.Startup.AUTOMATIC);
            return Outcome.DONE;
        });
    }

    /** Sets whether that service is started again when it falls, as Frames' recovery says it. */
    public static Outcome setRestart(final IOsHost machine, final String name, final ServiceUnit.Restart restart,
                                     final int ticks) {
        return acting(machine, name, (console, unit) -> {
            console.services().put(new ServiceUnit(unit.name(), unit.description(), unit.path(), unit.args(),
                    restart, ticks > 0 ? ticks : unit.restartTicks(), unit.startup(), unit.memoryMaxMb()));
            return Outcome.DONE;
        });
    }

    /** Puts a service in, as {@code sc create} does on Frames, which keeps its services in its own list. */
    public static Outcome define(final IOsHost machine, final ServiceUnit unit) {
        return machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            if (console == null) {
                return Outcome.NO_SYSTEM;
            }
            final OsDef os = machine.installedOs();
            if (os != null && os.platform() == Platform.FRAMES && FramesServices.taken(console, unit.name())) {
                return Outcome.TAKEN;
            }
            final boolean put = console.services().put(unit);
            machine.setChanged();
            return put ? Outcome.DONE : Outcome.FULL;
        });
    }

    /** Takes a service out, stopping it first, as {@code sc delete} does. */
    public static Outcome remove(final IOsHost machine, final String name) {
        return acting(machine, name, (console, unit) -> {
            halt(machine, console.services(), unit);
            console.services().remove(name);
            return Outcome.DONE;
        });
    }

    /**
     * Reads the services again from where the system writes them, as {@code systemctl daemon-reload} does: Linux's
     * unit files, Gentoo's OpenRC scripts, the BSDs' rc.d scripts and rc.conf. A service whose file is gone is stopped
     * and goes with it; one kept as it was keeps where it stands. Frames keeps its services in its own list and has
     * nothing to read.
     */
    public static void reload(final IOsHost machine) {
        machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            final OsDef os = machine.installedOs();
            final FileService files = files(machine);
            if (console == null || os == null || files == null || os.platform() == Platform.FRAMES) {
                return null;
            }
            final ServiceTable table = console.services();
            final Set<String> found = takeIn(table, readAll(os, files, table,
                    MachineMemory.totalMb(machine)));
            dropUnwritten(machine, table, found);
            machine.setChanged();
            return null;
        });
    }

    // what happens to them

    /* A process of an earlier run is gone with it; one still running (started as the system came up) stays. */
    private static void forgetEarlierRuns(final ServiceTable table, @Nullable final MachinePrograms programs) {
        for (final ServiceUnit unit : table.units()) {
            final ServiceRun run = table.run(unit.name());
            final ProgramEntry<IMachineRuntime> entry = run.active() && programs != null
                    ? programs.byId(run.pid()) : null;
            if (entry == null || !MachinePrograms.running(entry.process())) {
                table.setRun(unit.name(), ServiceRun.DOWN);
            }
        }
    }

    /* Starts each service set to start with the system that is not running yet. */
    private static void startAutomatic(final IOsHost machine, final ServiceTable table) {
        for (final ServiceUnit unit : table.units()) {
            if (unit.startup() == ServiceUnit.Startup.AUTOMATIC && !table.run(unit.name()).active()) {
                launch(machine, table, unit, true);
            }
        }
    }

    /* Puts each unit read in the table; the names read, so those no longer written can go. */
    private static Set<String> takeIn(final ServiceTable table, final List<ServiceUnit> read) {
        final Set<String> found = new HashSet<>();
        for (final ServiceUnit unit : read) {
            found.add(unit.name());
            table.put(unit);
        }
        return found;
    }

    /* A service whose file is gone is stopped and goes with it. */
    private static void dropUnwritten(final IOsHost machine, final ServiceTable table, final Set<String> found) {
        for (final ServiceUnit unit : table.units()) {
            if (!found.contains(unit.name())) {
                halt(machine, table, unit);
                table.remove(unit.name());
            }
        }
    }

    /* On the BSDs, whether the service starts with the system is written where the system reads it at boot. */
    private static void writeStartup(final IOsHost machine, final String name, final boolean on) {
        final ServiceFiles.RcStyle style = rcStyle(machine);
        final FileService files = files(machine);
        if (style == null || files == null) {
            return;
        }
        if (style == ServiceFiles.RcStyle.OPENBSD) {
            files.writeFile(ServiceFiles.RC_CONF_LOCAL, ServiceFiles.withPkgScript(
                    text(files, ServiceFiles.RC_CONF_LOCAL), name, on));
        } else {
            files.writeFile(ServiceFiles.RC_CONF, ServiceFiles.withRcLine(text(files, ServiceFiles.RC_CONF), name,
                    style, on));
        }
    }

    /* Each running service whose process ended is dealt with; each whose wait is over is started. */
    private static void watch(final IOsHost machine, final ServiceTable table, final long now) {
        final MachinePrograms programs = machine.programs();
        if (programs == null) {
            return;
        }
        boolean changed = false;
        // No service is put in or taken out here, so the table's own list is walked, not a copy of it.
        for (final ServiceUnit unit : table.unitsInPlace()) {
            final ServiceRun run = table.run(unit.name());
            if (run.active()) {
                changed |= settleEnded(machine, table, programs, unit, run, now);
            } else if (run.dueAt(now)) {
                launch(machine, table, unit, false);
                changed = true;
            }
        }
        if (changed) {
            machine.setChanged();
        }
    }

    /*
     * A running service whose process ended: down, or waiting to be started again, as its unit says, with why in its
     * journal; false while its process still runs.
     */
    private static boolean settleEnded(final IOsHost machine, final ServiceTable table, final MachinePrograms programs,
                                       final ServiceUnit unit, final ServiceRun run, final long now) {
        final Boolean failed = programs.takeEnding(run.pid());
        final ProgramEntry<IMachineRuntime> entry = programs.byId(run.pid());
        if (failed == null && entry != null && MachinePrograms.running(entry.process())) {
            return false;
        }
        // Gone without a word (a save that could not bring it back) counts as a fall.
        final boolean fell = failed == null || failed;
        final ServiceRun after = run.ended(unit, fell, now);
        table.setRun(unit.name(), after);
        // Its last words go into the journal before it is gone: why it fell is among them, and nowhere else.
        if (entry != null) {
            keepLastWords(table, unit, run.pid(), entry.process());
            /*
             * The init takes away the process that ended, unless a terminal is in front of it: a script that fell
             * stays listed for whoever reads it, and one more for each time a service fell would keep its memory.
             */
            if (programs.held() != run.pid()) {
                programs.stop(run.pid(), false);
                programs.takeEnding(run.pid());
            }
        }
        log(machine, table, unit.name(), fell ? EventLevel.ERROR : EventLevel.INFO,
                (fell ? ENDED_FAILED : ENDED_WELL).with(unitName(unit)));
        if (after.state() == ServiceRun.State.WAITING) {
            log(machine, table, unit.name(), EventLevel.INFO, RESTARTING.with(unitName(unit), after.restarts()));
        } else if (fell && unit.restart().after(true)) {
            log(machine, table, unit.name(), EventLevel.ERROR, TOO_QUICKLY.with(unitName(unit)));
        }
        return true;
    }

    /*
     * Starts the service's program as a process with no window. Started by hand, or as the system comes up, its restart
     * count starts over; started again after a fall, it counts on.
     */
    private static boolean launch(final IOsHost machine, final ServiceTable table, final ServiceUnit unit,
                                  final boolean byHand) {
        final MachineServices services = machine.services();
        final ProgramService programs = services == null ? null : services.programs();
        final long now = gameTime(machine);
        if (programs == null) {
            return false;
        }
        final ProgramLauncher.Launch launch = programs.start(unit.path(), unit.args(), IProgramParent.NONE,
                ProgramPriority.MEDIUM);
        final ServiceRun run = table.run(unit.name());
        if (!launch.ok()) {
            table.setRun(unit.name(), run.couldNotStart(now));
            log(machine, table, unit.name(), EventLevel.ERROR, NOT_STARTED.with(unit.description(), launch.said()));
            machine.setChanged();
            return false;
        }
        // A number used before, by a program of an earlier run, says nothing about this one.
        final MachinePrograms running = machine.programs();
        if (running != null) {
            running.takeEnding(launch.id());
            // A site it serves is held to the unit's memory limit, its sessions counted against it.
            if (unit.memoryMaxMb() > 0) {
                BlazarSites.limit(running, launch.id(), unit.memoryMaxMb());
            }
        }
        final boolean again = !byHand && run.state() == ServiceRun.State.WAITING;
        table.setRun(unit.name(), again ? run.startedAgain(launch.id(), now) : run.startedByHand(launch.id(), now));
        log(machine, table, unit.name(), EventLevel.INFO, STARTED.with(unit.description()));
        machine.setChanged();
        return true;
    }

    /* Stops the service's process, if it runs, and leaves it down. */
    private static void halt(final IOsHost machine, final ServiceTable table, final ServiceUnit unit) {
        final ServiceRun run = table.run(unit.name());
        final long now = gameTime(machine);
        final MachinePrograms programs = machine.programs();
        if (run.active() && programs != null) {
            final ProgramEntry<IMachineRuntime> entry = programs.byId(run.pid());
            programs.stop(run.pid());
            programs.takeEnding(run.pid());
            // What it wrote stays under it once it is down, its goodbye with it.
            if (entry != null) {
                keepLastWords(table, unit, run.pid(), entry.process());
            }
        }
        if (run.active() || run.state() == ServiceRun.State.WAITING) {
            log(machine, table, unit.name(), EventLevel.INFO, STOPPED.with(unit.description()));
        }
        table.setRun(unit.name(), run.stopped(now));
        machine.setChanged();
    }

    private static ServiceReport reportOf(final IOsHost machine, final ServiceTable table,
                                          final ServiceUnit unit) {
        final ServiceRun run = table.run(unit.name());
        final MachinePrograms programs = machine.programs();
        final ProgramEntry<IMachineRuntime> entry = run.active() && programs != null ? programs.byId(run.pid())
                : null;
        final int plain = entry == null ? 0 : entry.heapMb() + MachinePrograms.processMb(machine.displayEra());
        final List<Integer> ports = entry == null ? List.of() : portsOf(programs, run.pid());
        // A Blazar site's weight, its status line and its requests' lines join what the unit itself says.
        final BlazarSites.Weight site = entry == null ? null : BlazarSites.weight(programs, run.pid());
        final List<Text> journal = new ArrayList<>(table.journal(unit.name()));
        if (site != null) {
            journal.addAll(site.journal());
        }
        // What its program wrote stands under what the system wrote of it, read off the process as it is now.
        if (entry != null) {
            final List<Text> written = entry.process().consoleText();
            for (final Text line : written.subList(Math.max(0, written.size() - SAID_LINES), written.size())) {
                journal.add(SAID.with(unit.name(), run.pid(), line));
            }
        }
        return new ServiceReport(unit, run, Math.max(0L, gameTime(machine) - run.since()),
                site == null ? plain : Math.max(plain, site.usedMb()), ports, journal,
                site == null ? Text.EMPTY : site.status(), site == null ? unit.memoryMaxMb() : site.limitMb());
    }

    /*
     * Writes the last lines the service's process wrote into its journal, oldest first. One that stopped on a mistake
     * wrote what the mistake was and then every call it came through: the mistake is kept, with the first of the
     * calls, however many of them come after it.
     */
    private static void keepLastWords(final ServiceTable table, final ServiceUnit unit, final int pid,
                                      final IMachineRuntime process) {
        final List<Text> written = process.consoleText();
        final Text mistake = process.message();
        final int last = Math.max(0, written.size() - LAST_WORDS);
        final int why = mistake == null || mistake.isEmpty() ? -1 : written.lastIndexOf(mistake);
        final int from = why < 0 ? last : Math.min(last, why);
        for (final Text line : written.subList(from, Math.min(written.size(), from + LAST_WORDS))) {
            table.log(unit.name(), SAID.with(unit.name(), pid, line));
        }
    }

    /* The ports that process holds open, each once, in order. */
    private static List<Integer> portsOf(final MachinePrograms programs, final int pid) {
        final List<Integer> ports = new ArrayList<>();
        for (final MachinePrograms.OpenPort open : programs.openPorts()) {
            if (open.program() == pid && !ports.contains(open.port())) {
                ports.add(open.port());
            }
        }
        ports.sort(Integer::compare);
        return ports;
    }

    /* Does what was asked of the named service, as the machine itself, saying when there is no such service. */
    private static Outcome acting(final IOsHost machine, final String name, final Action action) {
        return machine.asItself(() -> {
            final ComputerConsoleState console = machine.console();
            if (console == null) {
                return Outcome.NO_SYSTEM;
            }
            ServiceUnit unit = console.services().unit(name);
            if (unit == null) {
                // systemd and rc read a unit written since the last time they looked when it is asked for.
                reload(machine);
                unit = console.services().unit(name);
            }
            if (unit == null) {
                return Outcome.NO_SUCH;
            }
            final Outcome done = action.on(console, unit);
            machine.setChanged();
            return done;
        });
    }

    // reading them

    private static List<ServiceUnit> readAll(final OsDef os, final FileService files, final ServiceTable table,
                                             final int machineMb) {
        return switch (os.platform()) {
            case LINUX -> SystemProcesses.openRc(os.platform(), os.packageManager())
                    ? openRcScripts(files, table, machineMb) : systemdUnits(files, table, machineMb);
            case FREEBSD -> rcScripts(files, ServiceFiles.FREEBSD_RC_DIR, ServiceFiles.RC_CONF,
                    ServiceFiles.RcStyle.FREEBSD);
            case NETBSD -> rcScripts(files, ServiceFiles.RC_DIR, ServiceFiles.RC_CONF, ServiceFiles.RcStyle.NETBSD);
            case OPENBSD -> rcScripts(files, ServiceFiles.RC_DIR, ServiceFiles.RC_CONF_LOCAL,
                    ServiceFiles.RcStyle.OPENBSD);
            default -> List.of();
        };
    }

    /* Linux's unit files in systemd's folder, each enabled or not as systemd recorded it before. */
    private static List<ServiceUnit> systemdUnits(final FileService files, final ServiceTable table,
                                                  final int machineMb) {
        final List<ServiceUnit> out = new ArrayList<>();
        for (final String file : names(files, ServiceFiles.SYSTEMD_DIR)) {
            final ServiceUnit unit = systemdUnit(files, table, file, machineMb);
            if (unit != null) {
                out.add(unit);
            }
        }
        return out;
    }

    /* The unit that file describes; null for a file that is not a unit or does not read as one. */
    @Nullable
    private static ServiceUnit systemdUnit(final FileService files, final ServiceTable table, final String file,
                                           final int machineMb) {
        if (!file.endsWith(ServiceFiles.UNIT_SUFFIX)) {
            return null;
        }
        final String name = file.substring(0, file.length() - ServiceFiles.UNIT_SUFFIX.length());
        final ServiceFiles.Read read = ServiceFiles.systemd(name, text(files, ServiceFiles.SYSTEMD_DIR + file),
                machineMb);
        if (!read.ok()) {
            return null;
        }
        return asBefore(table, read.unit());
    }

    /*
     * OpenRC's scripts in /etc/init.d, each in the default runlevel or not as rc-update recorded it before. A Gentoo of
     * an older world may have had its services written as systemd's units: those are still read, so none is lost, and
     * a script of the same name takes its unit's place.
     */
    private static List<ServiceUnit> openRcScripts(final FileService files, final ServiceTable table,
                                                   final int machineMb) {
        final List<ServiceUnit> out = new ArrayList<>();
        final Set<String> named = new HashSet<>();
        for (final String file : names(files, ServiceFiles.INIT_DIR)) {
            final ServiceFiles.Read read = ServiceFiles.openRcScript(file, text(files, ServiceFiles.INIT_DIR + file),
                    machineMb);
            if (read.ok()) {
                out.add(asBefore(table, read.unit()));
                named.add(file);
            }
        }
        for (final ServiceUnit unit : systemdUnits(files, table, machineMb)) {
            if (named.add(unit.name())) {
                out.add(unit);
            }
        }
        return out;
    }

    /* Enabled or not is the init's own record on Linux, kept across a reload of the service's file. */
    private static ServiceUnit asBefore(final ServiceTable table, final ServiceUnit read) {
        final ServiceUnit before = table.unit(read.name());
        return read.withStartup(before == null ? ServiceUnit.Startup.MANUAL : before.startup());
    }

    /* The rc.d scripts in that folder that run a program, each switched on or off by the rc.conf that says so. */
    private static List<ServiceUnit> rcScripts(final FileService files, final String dir, final String conf,
                                               final ServiceFiles.RcStyle style) {
        final String rcConf = text(files, conf);
        final List<ServiceUnit> out = new ArrayList<>();
        for (final String file : names(files, dir)) {
            final ServiceFiles.Read read = ServiceFiles.rcScript(file, text(files, dir + file));
            if (read.ok()) {
                out.add(read.unit().withStartup(ServiceFiles.rcEnabled(rcConf, file, style)
                        ? ServiceUnit.Startup.AUTOMATIC : ServiceUnit.Startup.MANUAL));
            }
        }
        return out;
    }

    private static List<String> names(final FileService files, final String dir) {
        final ICliComputer.FsResult listed = files.listDisk(dir);
        final List<String> out = new ArrayList<>();
        if (listed.ok() && listed.entries() != null) {
            for (final ICliComputer.FsEntry entry : listed.entries()) {
                if (!entry.isDir()) {
                    out.add(entry.name());
                }
            }
        }
        return out;
    }

    private static String text(final FileService files, final String path) {
        final ICliComputer.FsResult read = files.readFile(path);
        return read.ok() ? read.message().english() : "";
    }

    @Nullable
    private static FileService files(final IOsHost machine) {
        final MachineServices services = machine.services();
        return services == null ? null : services.files();
    }

    @Nullable
    private static ServiceFiles.RcStyle rcStyle(final IOsHost machine) {
        final OsDef os = machine.installedOs();
        if (os == null) {
            return null;
        }
        return switch (os.platform()) {
            case FREEBSD -> ServiceFiles.RcStyle.FREEBSD;
            case NETBSD -> ServiceFiles.RcStyle.NETBSD;
            case OPENBSD -> ServiceFiles.RcStyle.OPENBSD;
            default -> null;
        };
    }

    /*
     * A line in the service's journal, stamped with the world's day and hour as the machine's clock reads it, and in
     * the machine's own, which outlives the service.
     */
    private static void log(final IOsHost machine, final ServiceTable table, final String name, final EventLevel how,
                            final Text line) {
        MachineJournals.note(machine, how, JournalSource.SERVICE, name, line);
        final Level level = levelOf(machine);
        final long time = level == null ? 0L : level.getDayTime();
        final long minutes = (time % TICKS_PER_DAY) * 60L / 1000L + MINUTES_FROM;
        table.log(name, STAMPED.with(time / TICKS_PER_DAY, String.format(Locale.ROOT, "%02d:%02d",
                minutes / 60L % 24L, minutes % 60L), line));
    }

    private static String unitName(final ServiceUnit unit) {
        return unit.name() + ServiceFiles.UNIT_SUFFIX;
    }

    /* The world's tick, by the level the machine stands in; 0 for one in no world. */
    private static long gameTime(final IOsHost machine) {
        final Level level = levelOf(machine);
        return level == null ? 0L : level.getGameTime();
    }

    @Nullable
    private static Level levelOf(final IOsHost machine) {
        final BlockEntity block = machine.block();
        return block == null ? null : block.getLevel();
    }

    /* What one of the tools asks of a service the system has. */
    @FunctionalInterface
    private interface Action {
        Outcome on(ComputerConsoleState console, ServiceUnit unit);
    }
}
