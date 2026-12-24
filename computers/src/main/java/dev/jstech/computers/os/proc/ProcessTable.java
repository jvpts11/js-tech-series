/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.work.Workload;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/**
 * Every process a machine runs at this moment, as a task manager, {@code top} or {@code htop} lists them: the system's
 * crowd (its roster, less what was ended this run), its first process, its desktop's shell, the windows the player
 * opened, a server for each remote session on its screen, and the Teracoin miner while it mines, which fills the
 * graphics chip. Worked out only when something asks, which is when one of those is open.
 */
public final class ProcessTable {

    /* The figures the Frames crowd reads and writes the disk at, by image, in kilobytes a second (r9a). */
    private static final Map<String, Integer> DISK_KBPS = Map.of("SearchIndexer.exe", 1_200, "MsMpEng.exe", 800,
            "svchost.exe", 600);
    /* The miner as a process: its share of the processors, what it holds, its share of the graphics chip. */
    private static final int MINER_CPU = 125;
    private static final int MINER_MB = 96;
    private static final int MINER_GPU = 971;
    private static final int MINER_NET = 100;
    private static final int MINER_PID_FRAMES = ProcessFigures.FRAMES_KEPT_TO;
    private static final int MINER_PID_UNIX = ProcessFigures.UNIX_KEPT_TO;
    /* A Linux desktop's shell. */
    private static final int SHELL_PID_UNIX = ProcessFigures.UNIX_KEPT_FROM;
    /* Where the windows' numbers start. */
    private static final int WINDOW_PID_FRAMES = ProcessFigures.FRAMES_KEPT_FROM;
    private static final int WINDOW_PID_UNIX = 2_100;
    /* The PowerPC sockets whose processors carry AltiVec: Quince's G4 on (the G3 had none). */
    private static final Set<CpuSocketId> ALTIVEC_SOCKETS = Set.of(CpuSocketId.POWERQ_G4);
    /* Where the numbers of the work run for devices start. */
    private static final int HOSTED_PID_FRAMES = 6_200;
    private static final int HOSTED_PID_UNIX = 3_300;
    /* Where the numbers of the remote sessions' servers start, one a session, and what each holds. */
    private static final int REMOTE_PID_FRAMES = 7_000;
    private static final int REMOTE_PID_UNIX = 4_100;
    private static final int REMOTE_MB = 6;
    private static final int FRAMES_STEP = 4;
    /* Each desktop's shell process, by the desktop's id: its name and the file it runs from. */
    private static final Map<String, String[]> SHELLS = Map.of("jsc:gnome", new String[] {"gnome-shell",
            "/usr/bin/gnome-shell"}, "jsc:kde_plasma", new String[] {"plasmashell", "/usr/bin/plasmashell"},
            "jsc:cinnamon", new String[] {"cinnamon", "/usr/bin/cinnamon"});
    private static final int SHELL_MB = 280;
    private static final int SHELL_CPU = 21;
    private static final long TICKS_PER_SECOND = 20L;
    private static final long KB_PER_MB = 1_024L;

    private ProcessTable() {
    }

    /** What the machine runs now, at {@code gameTime}; nothing for one that is off or has no system. */
    public static List<LiveProcess> of(final IOsHost machine, final long gameTime) {
        final OsDef system = machine.installedOs();
        final ComputerConsoleState console = machine.console();
        if (system == null || !machine.isRunning() || console == null) {
            return List.of();
        }
        final Platform platform = system.platform();
        final boolean frames = platform == Platform.FRAMES;
        final long second = gameTime / TICKS_PER_SECOND;
        final List<ProcessDef> roster = ProcessRosters.of(platform, system.familyRank(), system.id().toString(),
                machine.bootedDesktopId() != null);
        final int[] pids = ProcessFigures.pids(roster.size(), frames, machine.hostAddress().hashCode());
        final Map<String, Integer> pidOf = new HashMap<>();
        final List<LiveProcess> out = new ArrayList<>();
        if (frames) {
            out.add(new LiveProcess(SystemProcesses.FRAMES_SYSTEM_PID, 0, SystemProcesses.FRAMES_SYSTEM_NAME,
                    SystemProcesses.FRAMES_SYSTEM_NAME, "SYSTEM", "Frames Kernel & System", ProcessDef.Group.SYSTEM,
                    ProcessFigures.cpu(8, SystemProcesses.FRAMES_SYSTEM_PID, second),
                    machine.ramLedger().usedMb(RamLedger.Kind.SYSTEM) * KB_PER_MB, 0, 0, 0, "", 0,
                    ProcessDef.Role.CRITICAL));
        }
        for (int i = 0; i < roster.size(); i++) {
            final ProcessDef def = roster.get(i);
            // An ended process is gone for the run; the network's, killed under systemd, until it is restarted.
            if (console.processEnded(def.image()) && def.role() != ProcessDef.Role.CRITICAL
                    || def.role() == ProcessDef.Role.NETWORK && console.networkDown(gameTime)) {
                continue;
            }
            // A Unix's first process is init at number one, whatever its roster calls it.
            final int pid = !frames && def.parent().isEmpty() && def.role() == ProcessDef.Role.CRITICAL
                    && !pidOf.containsValue(SystemProcesses.INIT_PID) && isInit(def)
                    ? SystemProcesses.INIT_PID : pids[i];
            pidOf.putIfAbsent(def.name(), pid);
            pidOf.putIfAbsent(def.image(), pid);
            final int ppid = def.parent().isEmpty() ? 0 : pidOf.getOrDefault(def.parent(),
                    frames ? 0 : SystemProcesses.INIT_PID);
            final int cpu = ProcessFigures.withPriority(ProcessFigures.cpu(def.cpuPermille(), pid, second),
                    console.priorityOf(pid));
            // A process reads the disk only while it is doing something.
            final int disk = cpu > 0 ? DISK_KBPS.getOrDefault(def.image(), 0) : 0;
            out.add(new LiveProcess(pid, ppid, def.name(), def.image(), def.user(), def.description(), def.group(),
                    cpu, def.memMb() * KB_PER_MB, disk, 0, 0, "", def.nice(), def.role()));
        }
        addShell(machine, out, frames, second, pidOf);
        addWindows(machine, out, frames, second, console);
        addHosted(machine, out, frames, second, console);
        addRemote(machine, out, platform, second, console);
        addMiner(out, frames, second, gameTime, console);
        return fitToMachine(out);
    }

    /**
     * The processes as the processors can run them: work past the whole machine is shared out in step, so the
     * shares add up to the machine at full and each process gets less of what it asked, as on a real machine.
     */
    public static List<LiveProcess> fitToMachine(final List<LiveProcess> asked) {
        int demand = 0;
        for (final LiveProcess p : asked) {
            demand += p.cpuPermille();
        }
        // The shares are of the whole machine already, so the whole machine is one unit here.
        final double slowdown = Workloads.slowdown(demand, 1);
        if (slowdown <= 1.0) {
            return asked;
        }
        final List<LiveProcess> fitted = new ArrayList<>(asked.size());
        for (final LiveProcess p : asked) {
            fitted.add(p.withCpu((int) (p.cpuPermille() / slowdown)));
        }
        return fitted;
    }

    /** The number a window's program runs under, from the window's own number. */
    public static int windowPid(final int windowId, final boolean frames) {
        return frames ? WINDOW_PID_FRAMES + 4 * windowId : WINDOW_PID_UNIX + windowId;
    }

    /** The window a program's number stands for, or -1 for one that is no window's. */
    public static int windowIdOf(final int pid, final boolean frames) {
        final int offset = pid - (frames ? WINDOW_PID_FRAMES : WINDOW_PID_UNIX);
        if (offset < 0 || frames && offset % 4 != 0) {
            return -1;
        }
        return frames ? offset / 4 : offset;
    }

    /** The remote session on {@code machine}'s screen the process numbered {@code pid} serves, if it serves one. */
    public static Optional<RemoteSessions.Session> remoteSession(final IOsHost machine, final int pid,
                                                                 final boolean frames) {
        final List<RemoteSessions.Session> sessions = RemoteSessions.watching(machine);
        for (int i = 0; i < sessions.size(); i++) {
            if (remotePid(i, frames) == pid) {
                return Optional.of(sessions.get(i));
            }
        }
        return Optional.empty();
    }

    private static int remotePid(final int place, final boolean frames) {
        return frames ? REMOTE_PID_FRAMES + FRAMES_STEP * place : REMOTE_PID_UNIX + place;
    }

    /* Whether a roster entry is the system's init, the process every other descends from. */
    private static boolean isInit(final ProcessDef def) {
        return def.image().endsWith("/init") || def.name().equals("systemd");
    }

    /* A Linux desktop's shell, under the player's own processes. */
    private static void addShell(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                 final long second, final Map<String, Integer> pidOf) {
        final ResourceLocation desktop = machine.bootedDesktopId();
        final String[] shell = frames || desktop == null ? null : SHELLS.get(desktop.toString());
        if (shell == null || machine.console() != null && machine.console().processEnded(shell[1])) {
            return;
        }
        final int pid = SHELL_PID_UNIX;
        out.add(new LiveProcess(pid, pidOf.getOrDefault("systemd --user", SystemProcesses.INIT_PID), shell[0],
                shell[1], ProcessDef.PLAYER, "the desktop's shell", ProcessDef.Group.BACKGROUND,
                ProcessFigures.cpu(SHELL_CPU, pid, second), SHELL_MB * KB_PER_MB, 0, 0, 24, "3D", 0,
                ProcessDef.Role.SHELL));
    }

    /* The windows the player opened, each a program of its own in the Apps group. */
    private static void addWindows(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                   final long second, final ComputerConsoleState console) {
        final boolean altivec = altivec(machine);
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            if (entry.kind() != RamLedger.Kind.WINDOW) {
                continue;
            }
            final int pid = windowPid(entry.id(), frames);
            // Each program weighs what its workload says: a game keeps the graphics chip busy, a studio the disk.
            final String program = entry.key().isEmpty() ? entry.name() : entry.key();
            final Workload work = Workloads.of(program);
            // A workload is a share of one core; the list shows a share of the whole machine, every core counted.
            final int share = Math.max(1, Workloads.cpuOn(program, altivec) / Math.max(1, machine.cpuCores()));
            final int cpu = ProcessFigures.withPriority(ProcessFigures.cpu(share, pid, second),
                    console.priorityOf(pid));
            out.add(new LiveProcess(pid, 0, entry.name(), entry.key().isEmpty() ? entry.name() : entry.key(),
                    ProcessDef.PLAYER, entry.name(), ProcessDef.Group.APPS, cpu, entry.heldBytes() / KB_PER_MB,
                    work.diskKbps(), work.netKbps(), work.gpuPermille(), work.engine(), 0, ProcessDef.Role.NONE));
        }
    }

    /* The work the machine runs for its devices: a Crafting Computer's plan, a Lithography Station's exposure. */
    private static void addHosted(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                  final long second, final ComputerConsoleState console) {
        int at = 0;
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            // A script answers to a number of its own and is listed by the script tools; these are the machine's.
            if (entry.kind() != RamLedger.Kind.PROCESS || entry.id() != 0) {
                continue;
            }
            final int pid = (frames ? HOSTED_PID_FRAMES : HOSTED_PID_UNIX) + 4 * at++;
            final int share = Math.max(1, Workloads.hostedCpu(entry.name(), entry.mb())
                    / Math.max(1, machine.cpuCores()));
            final int cpu = ProcessFigures.withPriority(ProcessFigures.cpu(share, pid, second),
                    console.priorityOf(pid));
            out.add(new LiveProcess(pid, 0, entry.name(), frames ? entry.name() + ".exe" : entry.name(),
                    frames ? "SYSTEM" : "root", entry.name(), ProcessDef.Group.BACKGROUND, cpu,
                    entry.heldBytes() / KB_PER_MB, 0, 0, 0, "", 0, ProcessDef.Role.NONE));
        }
    }

    /*
     * The server behind each remote session on the machine's screen (computers/docs/design/programs.md): it draws the
     * screen again for whoever is on it, about 4% of a core a session.
     */
    private static void addRemote(final IOsHost machine, final List<LiveProcess> out, final Platform platform,
                                  final long second, final ComputerConsoleState console) {
        final boolean frames = platform == Platform.FRAMES;
        final int share = Math.max(1, Workloads.REMOTE_SESSION.cpuPermille() / Math.max(1, machine.cpuCores()));
        final List<RemoteSessions.Session> sessions = RemoteSessions.watching(machine);
        for (int i = 0; i < sessions.size(); i++) {
            final int pid = remotePid(i, frames);
            final String image = remoteImage(sessions.get(i).protocol(), platform);
            final int cpu = ProcessFigures.withPriority(ProcessFigures.cpu(share, pid, second),
                    console.priorityOf(pid));
            out.add(new LiveProcess(pid, 0, image, image, frames ? "SYSTEM" : "root",
                    "a remote session's server", ProcessDef.Group.BACKGROUND, cpu, REMOTE_MB * KB_PER_MB, 0, 0, 0, "",
                    0, ProcessDef.Role.NONE));
        }
    }

    /* The file a session's server runs from, by how the session comes and the system it comes to. */
    private static String remoteImage(final RemoteProtocol protocol, final Platform platform) {
        final boolean frames = platform == Platform.FRAMES;
        return switch (protocol) {
            case RDP -> frames ? "rdpclip.exe" : "xrdp";
            case VNC -> frames ? "winvnc.exe" : platform == Platform.QUINCE ? "screensharingd" : "Xvnc";
            case PC_ELSEWHERE -> frames ? "awhost32.exe" : "awhost";
            case TEAMPEEKER -> frames ? "TeamPeeker.exe" : "teampeekerd";
        };
    }

    /** Whether the machine's processor has AltiVec: a PowerPC from the G4 on, as Quince's later PowerPC machines. */
    public static boolean altivec(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        if (build == null) {
            return false;
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.isa() == Isas.POWERPC && ALTIVEC_SOCKETS.contains(cpu.socket())) {
                return true;
            }
        }
        return false;
    }

    /* The Teracoin miner while it mines: a process of its own, on the graphics chip's Compute engine. */
    private static void addMiner(final List<LiveProcess> out, final boolean frames, final long second,
                                 final long gameTime, final ComputerConsoleState console) {
        if (!console.miner().running(gameTime)) {
            return;
        }
        final int pid = frames ? MINER_PID_FRAMES : MINER_PID_UNIX;
        final int cpu = ProcessFigures.withPriority(ProcessFigures.cpu(MINER_CPU, pid, second),
                console.priorityOf(pid));
        out.add(new LiveProcess(pid, 0, "Teracoin Miner", frames ? "teracoin-miner.exe" : "teracoin-miner",
                ProcessDef.PLAYER, "Teracoin Miner", ProcessDef.Group.BACKGROUND, cpu, MINER_MB * KB_PER_MB, 0,
                MINER_NET, MINER_GPU, "Compute", 0, ProcessDef.Role.NONE));
    }
}
