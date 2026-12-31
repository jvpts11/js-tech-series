/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.remote.RemoteLocks;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.ShellSessions;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntPredicate;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What ending a process, or giving it a priority, does on a machine (computers/docs/design/operating-systems.md). A
 * window's program closes; a process the system cannot go without brings it down (Frames asks first); the Frames shell
 * takes the taskbar and the icons with it until it is run again; the process keeping the network up takes the network
 * down, which systemd brings back five seconds later and no other init does; the server of a remote session, on the
 * screen or over ssh, takes that session with it; one of the network's services stops; the rest end for the run.
 */
public final class ProcessActions {

    /** How long systemd takes to start a killed service again, as its unit's Restart says: five seconds. */
    public static final long RESTART_TICKS = 100L;
    /* The signal a task manager's ending sends, which no process can catch. */
    private static final int KILL = 9;

    private ProcessActions() {
    }

    /**
     * Ends the process numbered {@code pid} on {@code machine} at {@code now}, and its children too for a tree.
     *
     * @param confirmed whether a critical process's ending was agreed to, as Frames asks before it
     * @param closeWindow closes the window of that number, for a window's program; answers whether it closed
     */
    public static Ending end(final IOsHost machine, final long now, final int pid, final boolean tree,
                             final boolean confirmed, final IntPredicate closeWindow) {
        final List<LiveProcess> running = ProcessTable.withPrograms(machine, now);
        final LiveProcess target = find(running, pid);
        final ComputerConsoleState console = machine.console();
        if (target == null || console == null) {
            return Ending.NOT_FOUND;
        }
        if (target.role() == ProcessDef.Role.CRITICAL) {
            if (!confirmed) {
                return Ending.ASK;
            }
            machine.crash(CrashCause.INIT_KILLED, CrashPages.Moment.initKilled("", KILL));
            return Ending.SYSTEM_DOWN;
        }
        if (tree) {
            for (final LiveProcess child : childrenOf(running, pid)) {
                endOne(machine, now, child, console, closeWindow);
            }
        }
        endOne(machine, now, target, console, closeWindow);
        return Ending.ENDED;
    }

    /**
     * Gives the process numbered {@code pid} a priority, which changes the share the scheduler gives it. The system's
     * first process is there for as long as the system runs, on a system whose table lists no crowd of its own too.
     */
    public static boolean prioritise(final IOsHost machine, final long now, final int pid,
                                     final ProcessFigures.Priority priority) {
        final ComputerConsoleState console = machine.console();
        final boolean first = machine.installedOs() != null
                && pid == SystemProcesses.firstPid(machine.installedOs().platform());
        if (console == null || !first && find(ProcessTable.of(machine, now), pid) == null) {
            return false;
        }
        console.setPriority(pid, priority);
        return true;
    }

    /** Whether the machine's init starts a killed service again: systemd does, the others leave it down. */
    public static boolean initRestarts(final IOsHost machine) {
        return machine.installedOs() != null && ProcessRosters.rosterOf(machine.installedOs().platform(),
                machine.installedOs().familyRank(), machine.installedOs().id().toString())
                == ProcessRosters.Roster.SYSTEMD;
    }

    private static void endOne(final IOsHost machine, final long now, final LiveProcess process,
                               final ComputerConsoleState console, final IntPredicate closeWindow) {
        final boolean frames = machine.installedOs() != null && machine.installedOs().platform() == Platform.FRAMES;
        final int program = ProcessTable.programIdOf(process.pid(), frames);
        if (program >= 0) {
            if (machine.programs() != null && machine.programs().stop(program)) {
                machine.setChanged();
            }
            return;
        }
        if (process.group() == ProcessDef.Group.APPS && process.role() == ProcessDef.Role.NONE) {
            final int window = ProcessTable.windowIdOf(process.pid(), frames);
            if (window >= 0) {
                closeWindow.test(window);
            }
            return;
        }
        final Optional<RemoteSessions.Session> session = ProcessTable.remoteSession(machine, process.pid(), frames);
        if (session.isPresent()) {
            if (machine.block() != null && machine.block().getLevel() instanceof ServerLevel level) {
                RemoteLocks.cut(level, session.get());
            }
            return;
        }
        final Optional<ShellSessions.Near> shell = ProcessTable.shellSession(machine, process.pid(), frames);
        if (shell.isPresent()) {
            shell.get().cut();
            return;
        }
        final Optional<ProgramSpec> service = ProcessTable.serviceAt(machine, process.pid());
        if (service.isPresent()) {
            machine.endService(service.get().id());
            return;
        }
        if (process.role() == ProcessDef.Role.NETWORK) {
            final boolean restarts = initRestarts(machine);
            console.setNetworkDownUntil(restarts ? now + RESTART_TICKS : Long.MAX_VALUE);
            if (!restarts) {
                console.setProcessEnded(process.image(), true);
            }
            return;
        }
        console.setProcessEnded(process.image(), true);
    }

    @Nullable
    private static LiveProcess find(final List<LiveProcess> running, final int pid) {
        for (final LiveProcess process : running) {
            if (process.pid() == pid) {
                return process;
            }
        }
        return null;
    }

    /* Every process under {@code pid}, its children's children too. */
    private static List<LiveProcess> childrenOf(final List<LiveProcess> running, final int pid) {
        final List<LiveProcess> out = new ArrayList<>();
        for (final LiveProcess process : running) {
            if (process.ppid() == pid && process.pid() != pid) {
                out.addAll(childrenOf(running, process.pid()));
                out.add(process);
            }
        }
        return out;
    }

    /** What an ending came to. */
    public enum Ending {
        /** The process ended, and what it did ends with it. */
        ENDED,
        /** A process the system cannot go without: Frames asks before it ends it. */
        ASK,
        /** A critical process ended: the system went down. */
        SYSTEM_DOWN,
        /** No process of that number runs. */
        NOT_FOUND
    }
}
