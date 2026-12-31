/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.proc;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.ProgramView;
import dev.jstech.computers.neural.ServedModel;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.work.GraphicsLoad;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.Workload;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.ShellSessions;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Every process a machine runs at this moment, as a task manager, {@code top} or {@code htop} lists them: the system's
 * crowd (its roster, less what was ended this run), its first process, the network's services it runs, its desktop's
 * shell, the windows the player opened, a server for each remote session on its screen and for each ssh session from
 * another computer, and the Teracoin miner while it mines, which fills the graphics chip. Worked out only when
 * something asks, which is when one of those is open.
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
    /* Where the numbers of the models' servers start, what one holds beside its model and takes while it answers. */
    private static final int MODEL_PID_FRAMES = 6_600;
    private static final int MODEL_PID_UNIX = 3_700;
    private static final int MODEL_MB = 640;
    private static final int MODEL_CPU = 90;
    /* Where the numbers of the remote sessions' servers start, one a session, and what each holds. */
    private static final int REMOTE_PID_FRAMES = 7_000;
    private static final int REMOTE_PID_UNIX = 4_100;
    private static final int REMOTE_MB = 6;
    private static final int FRAMES_STEP = 4;
    /* Where the numbers of the ssh sessions' own daemons start, one a session, and what each holds. */
    private static final int SHELL_SESSION_PID_FRAMES = 6_800;
    private static final int SHELL_SESSION_PID_UNIX = 4_200;
    private static final int SHELL_SESSION_MB = 5;
    private static final String SSHD = "sshd";
    /* What a service of the network's takes of the processors while nobody asks anything of it, in thousandths. */
    private static final int SERVICE_CPU = 3;
    /*
     * Each desktop's shell process, by the desktop's id: what it is on the Legacy, on the Transition and after. GNOME
     * had a panel before it had a Shell, and KDE its Kicker before Plasma; the others are the one program all along.
     */
    private static final Map<String, List<Shell>> SHELLS = Map.of(
            "jsc:gnome", List.of(new Shell("panel", 6), new Shell("gnome-panel", 28), new Shell("gnome-shell", 280)),
            "jsc:kde_plasma", List.of(new Shell("kicker", 9), new Shell("plasma-desktop", 64),
                    new Shell("plasmashell", 280)),
            "jsc:cinnamon", List.of(new Shell("cinnamon", 280)),
            "jsc:cde", List.of(new Shell("dtwm", 4)),
            "jsc:openwindows", List.of(new Shell("olwm", 2)),
            "jsc:ctwm", List.of(new Shell("ctwm", 2)));
    private static final int SHELL_CPU = 21;
    /* The Frames process that puts the desktop together on the graphics card, as a composited Unix shell does. */
    private static final Set<String> COMPOSERS = Set.of("dwm.exe");
    /* What that takes of a card with nothing open, and for each window in sight, in thousandths of its era's. */
    private static final int COMPOSER_GPU = 14;
    private static final int WINDOW_GPU = 5;
    private static final String DRAWING = "3D";
    private static final String COMPUTING = "Compute";
    /* What a system's own network process says over a second, in kilobits: who is there, what time it is. */
    private static final int NETWORK_KBPS = 24;
    /* The kinds of traffic a process's bursts are told apart by. */
    private static final int DISK_BURSTS = 1;
    private static final int LINE_BURSTS = 2;
    /* Where the numbers of the player's own programs start, past every number a system gives. */
    private static final int PROGRAM_PID = 40_000;
    private static final int WHOLE = GraphicsLoad.WHOLE;
    private static final long TICKS_PER_SECOND = 20L;
    private static final long KB_PER_MB = 1_024L;
    private static final long BYTES_PER_KB = 1_024L;
    private static final long BITS_PER_BYTE = 8L;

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
        final Card card = Card.of(machine);
        final boolean networked = machine.networkUuid() != null;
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
            // A process reads the disk and speaks to the network only while it is doing something.
            final int disk = cpu > 0 ? ProcessFigures.burst(DISK_KBPS.getOrDefault(def.image(), 0), pid, second,
                    DISK_BURSTS) : 0;
            final int line = cpu > 0 && networked && def.role() == ProcessDef.Role.NETWORK
                    ? ProcessFigures.burst(NETWORK_KBPS, pid, second, LINE_BURSTS) : 0;
            final boolean composes = COMPOSERS.contains(def.image());
            out.add(new LiveProcess(pid, ppid, def.name(), def.image(), def.user(), def.description(), def.group(),
                    cpu, ProcessFigures.memoryKb(def.memMb() * KB_PER_MB, pid, second), disk, line,
                    composes ? card.share(composing(machine), pid, second) : 0, composes ? DRAWING : "", def.nice(),
                    def.role()));
        }
        addServices(machine, out, platform, second, console);
        addShell(machine, out, frames, second, pidOf);
        addWindows(machine, out, frames, second, console);
        addHosted(machine, out, frames, second, console);
        addRemote(machine, out, platform, second, console);
        addShellSessions(machine, out, frames, second, pidOf);
        addMiner(out, frames, second, gameTime, console);
        addModels(machine, out, frames, second);
        addMoved(machine, out);
        return fitToMachine(out);
    }

    /**
     * The same with the programs the player wrote or runs from a file, as the task managers list them. The command
     * line lists those by itself, under the numbers its own commands know them by.
     */
    public static List<LiveProcess> withPrograms(final IOsHost machine, final long gameTime) {
        final List<LiveProcess> all = new ArrayList<>(of(machine, gameTime));
        if (all.isEmpty()) {
            return all;
        }
        addPrograms(machine, all, machine.installedOs().platform() == Platform.FRAMES, gameTime / TICKS_PER_SECOND);
        return fitToMachine(all);
    }

    /* The server behind each model loaded: the card's Compute engine busy while it answers, and little else. */
    private static void addModels(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                  final long second) {
        int at = 0;
        for (final ServedModel model : ServedModel.on(machine)) {
            final int pid = (frames ? MODEL_PID_FRAMES : MODEL_PID_UNIX) + 4 * at++;
            final boolean answering = model.loadPercent() > 0;
            out.add(new LiveProcess(pid, 0, "Model Server: " + model.name(),
                    frames ? "modelserver.exe" : "model-server", frames ? "SYSTEM" : "root",
                    "Model Server: " + model.name(), ProcessDef.Group.BACKGROUND,
                    ProcessFigures.cpu(answering ? MODEL_CPU : 1, pid, second),
                    ProcessFigures.memoryKb(MODEL_MB * KB_PER_MB + model.memoryKb(), pid, second), 0, 0,
                    model.loadPercent() * 10, COMPUTING, 0, ProcessDef.Role.NONE));
        }
    }

    /**
     * The processes as the processors can run them: work past the whole machine is shared out in step, so the
     * shares add up to the machine at full and each process gets less of what it asked, as on a real machine.
     */
    public static List<LiveProcess> fitToMachine(final List<LiveProcess> asked) {
        int demand = 0;
        int drawing = 0;
        for (final LiveProcess p : asked) {
            demand += p.cpuPermille();
            drawing += p.gpuPermille();
        }
        // The shares are of the whole machine already, so the whole machine is one unit here, and so is its card.
        final double slowdown = Workloads.slowdown(demand, 1);
        final double crowded = Workloads.slowdown(drawing, 1);
        if (slowdown <= 1.0 && crowded <= 1.0) {
            return asked;
        }
        final List<LiveProcess> fitted = new ArrayList<>(asked.size());
        for (final LiveProcess p : asked) {
            fitted.add(p.sharing((int) (p.cpuPermille() / slowdown), (int) (p.gpuPermille() / crowded)));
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

    /** The service {@code entry} is the running process of, or null for anything else or a language's runtime. */
    @Nullable
    public static ProgramSpec serviceOf(final RamLedger.Entry entry) {
        if (entry.kind() != RamLedger.Kind.SERVICE) {
            return null;
        }
        final ResourceLocation id = ResourceLocation.tryParse(entry.key());
        if (id == null || JsComputersApi.languages().get(id) != null || OsRegistry.serviceIndex(id) < 0) {
            return null;
        }
        return OsRegistry.getProgram(id);
    }

    /** The service running on {@code machine} under the number {@code pid}, if one is. */
    public static Optional<ProgramSpec> serviceAt(final IOsHost machine, final int pid) {
        final ProgramSpec named = OsRegistry.serviceAt(SystemProcesses.serviceIndex(pid));
        if (named == null) {
            return Optional.empty();
        }
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            if (named == serviceOf(entry)) {
                return Optional.of(named);
            }
        }
        return Optional.empty();
    }

    /** The terminal whose ssh session on {@code machine} the process numbered {@code pid} serves, if it serves one. */
    public static Optional<ShellSessions.Near> shellSession(final IOsHost machine, final int pid,
                                                            final boolean frames) {
        final List<ShellSessions.Near> near = ShellSessions.on(machine);
        for (int i = 0; i < near.size(); i++) {
            if (shellSessionPid(i, frames) == pid) {
                return Optional.of(near.get(i));
            }
        }
        return Optional.empty();
    }

    private static int remotePid(final int place, final boolean frames) {
        return frames ? REMOTE_PID_FRAMES + FRAMES_STEP * place : REMOTE_PID_UNIX + place;
    }

    private static int shellSessionPid(final int place, final boolean frames) {
        return frames ? SHELL_SESSION_PID_FRAMES + FRAMES_STEP * place : SHELL_SESSION_PID_UNIX + place;
    }

    /* The programs that run in the background for the network, each at the number its service keeps. */
    private static void addServices(final IOsHost machine, final List<LiveProcess> out, final Platform platform,
                                    final long second, final ComputerConsoleState console) {
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            final ProgramSpec service = serviceOf(entry);
            if (service == null) {
                continue;
            }
            final int pid = SystemProcesses.servicePid(OsRegistry.serviceIndex(service.id()));
            final String file = SystemProcesses.serviceFile(platform, service.commandName());
            final boolean frames = platform == Platform.FRAMES;
            out.add(new LiveProcess(pid, frames ? 0 : SystemProcesses.INIT_PID, service.commandName(),
                    frames ? service.commandName() + ".exe" : file, frames ? "SYSTEM" : "root", service.commandName(),
                    ProcessDef.Group.BACKGROUND, ProcessFigures.withPriority(
                            ProcessFigures.cpu(SERVICE_CPU, pid, second), console.priorityOf(pid)),
                    entry.heldBytes() / KB_PER_MB, 0, 0, 0, "", 0, ProcessDef.Role.NONE));
        }
    }

    /* The daemon each ssh session from another computer has of its own, under the one that let it in. */
    private static void addShellSessions(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                         final long second, final Map<String, Integer> pidOf) {
        final int sessions = ShellSessions.on(machine).size();
        for (int i = 0; i < sessions; i++) {
            final int pid = shellSessionPid(i, frames);
            final String image = frames ? SSHD + ".exe" : SSHD + ": " + ProcessDef.PLAYER + "@pts/" + i;
            out.add(new LiveProcess(pid, pidOf.getOrDefault(SSHD, frames ? 0 : SystemProcesses.INIT_PID), image, image,
                    ProcessDef.PLAYER, "an ssh session", ProcessDef.Group.BACKGROUND,
                    ProcessFigures.cpu(1, pid, second), SHELL_SESSION_MB * KB_PER_MB, 0, 0, 0, "", 0,
                    ProcessDef.Role.NONE));
        }
    }

    /* Whether a roster entry is the system's init, the process every other descends from. */
    private static boolean isInit(final ProcessDef def) {
        return def.image().endsWith("/init") || def.name().equals("systemd")
                || def.name().equals(SystemProcesses.NONSTOP_MONITOR);
    }

    /* What {@code desktop}'s shell is on a machine as old as {@code machine}; null for a desktop that lists none. */
    @Nullable
    private static Shell shellOf(final IOsHost machine, final ResourceLocation desktop) {
        final List<Shell> ages = SHELLS.get(desktop.toString());
        if (ages == null || ages.size() == 1) {
            return ages == null ? null : ages.getFirst();
        }
        final Era era = machine.displayEra();
        if (era == null || !era.isAtMost(HardwareEra.TRANSITION)) {
            return ages.getLast();
        }
        return ages.get(era.isAtMost(HardwareEra.LEGACY) ? 0 : 1);
    }

    /* A Unix desktop's shell, under the player's own processes. */
    private static void addShell(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                 final long second, final Map<String, Integer> pidOf) {
        final ResourceLocation desktop = machine.bootedDesktopId();
        final Shell shell = frames || desktop == null ? null : shellOf(machine, desktop);
        if (shell == null || machine.console() != null && machine.console().processEnded(shell.image())) {
            return;
        }
        final int pid = SHELL_PID_UNIX;
        out.add(new LiveProcess(pid, pidOf.getOrDefault("systemd --user", SystemProcesses.INIT_PID), shell.name(),
                shell.image(), ProcessDef.PLAYER, "the desktop's shell", ProcessDef.Group.BACKGROUND,
                ProcessFigures.cpu(SHELL_CPU, pid, second),
                ProcessFigures.memoryKb(shell.mb() * KB_PER_MB, pid, second), 0, 0,
                shell.composited() ? Card.of(machine).share(composing(machine), pid, second) : 0,
                shell.composited() ? DRAWING : "", 0, ProcessDef.Role.SHELL));
    }

    /* What putting the desktop together from its windows asks of a card: a little, and more for each one in sight. */
    private static int composing(final IOsHost machine) {
        int inSight = 0;
        for (final OpenWindow window : machine.openWindows()) {
            inSight += window.minimized() ? 0 : 1;
        }
        return COMPOSER_GPU + WINDOW_GPU * inSight;
    }

    /*
     * The windows that are down, by the program they are known by: nothing of them is drawn, so their programs take
     * nothing of the card. A program with another window in sight still draws.
     */
    private static Set<String> outOfSight(final IOsHost machine) {
        final Set<String> down = new HashSet<>();
        final Set<String> up = new HashSet<>();
        for (final OpenWindow window : machine.openWindows()) {
            (window.minimized() ? down : up).add(window.key());
        }
        down.removeAll(up);
        return down;
    }

    /**
     * What the programs a player has open on {@code machine} ask of its graphics card to draw, with the desktop that
     * puts them together, in thousandths of all it can do: past {@link GraphicsLoad#WHOLE} it is more than the card
     * can give, and what they draw slows down.
     */
    public static int drawingAsked(final IOsHost machine) {
        if (!machine.isRunning() || machine.bootedDesktopId() == null) {
            return 0;
        }
        final Set<String> hidden = outOfSight(machine);
        int asked = composing(machine);
        for (final OpenWindow window : machine.openWindows()) {
            final Workload work = hidden.contains(window.key()) ? Workload.RESTING : Workloads.of(window.key());
            asked += DRAWING.equals(work.engine()) ? work.gpuPermille() : 0;
        }
        final MachinePrograms programs = machine.programs();
        if (programs != null) {
            asked += GraphicsLoad.ofDots(programs.dotsASecond());
        }
        // What they compute there is a share of this very card already, whatever its era.
        return MachineActivity.onItsCard(machine, asked)
                + (programs == null ? 0 : (int) Math.round(programs.cardShare() * WHOLE));
    }

    /*
     * The programs the player wrote, or runs from a file: each its own process, with what its instructions take of the
     * processors, what it holds, and what drawing on its canvases takes of the card.
     */
    private static void addPrograms(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                    final long second) {
        final MachinePrograms programs = machine.programs();
        if (programs == null) {
            return;
        }
        final Card card = Card.of(machine);
        for (final ProgramView program : programs.view()) {
            final int pid = programPid(program.id(), frames);
            final int drawn = GraphicsLoad.ofDots(programs.dotsASecond(program.id()));
            final int computed = (int) Math.round(programs.cardShare(program.id()) * WHOLE);
            out.add(new LiveProcess(pid, 0, program.name(), program.file(), ProcessDef.PLAYER, program.name(),
                    programs.windowsOf(program.id()).isEmpty() ? ProcessDef.Group.BACKGROUND : ProcessDef.Group.APPS,
                    (int) Math.round(programs.cpuShare(program.id()) * WHOLE), program.heldBytes() / BYTES_PER_KB, 0,
                    0, Math.min(WHOLE, computed + (drawn == 0 ? 0 : card.share(drawn, pid, second))),
                    computed > 0 ? COMPUTING : drawn == 0 ? "" : DRAWING, 0, ProcessDef.Role.NONE));
        }
    }

    /** The number a player's program numbered {@code id} by its machine runs under in a task manager's list. */
    public static int programPid(final int id, final boolean frames) {
        return PROGRAM_PID + (frames ? FRAMES_STEP * id : id);
    }

    /** The player's program a number of a task manager's list stands for, or -1 for one that is no such program's. */
    public static int programIdOf(final int pid, final boolean frames) {
        return pid < PROGRAM_PID ? -1 : frames ? (pid - PROGRAM_PID) / FRAMES_STEP : pid - PROGRAM_PID;
    }

    /*
     * What the machine really moved in the last second, its files, its programs starting and the network's items, put
     * to its system, whose drivers do it, beside what its processes move of their own.
     */
    private static void addMoved(final IOsHost machine, final List<LiveProcess> out) {
        if (out.isEmpty()) {
            return;
        }
        final MachineActivity.Moved moved = MachineActivity.lastSecond(machine);
        out.set(0, out.getFirst().moving(moved.read() + moved.written(),
                (moved.sent() + moved.received()) * BITS_PER_BYTE));
    }

    /* The windows the player opened, each a program of its own in the Apps group. */
    private static void addWindows(final IOsHost machine, final List<LiveProcess> out, final boolean frames,
                                   final long second, final ComputerConsoleState console) {
        final boolean altivec = altivec(machine);
        final Card card = Card.of(machine);
        final Set<String> hidden = outOfSight(machine);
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
            final boolean draws = work.gpuPermille() > 0 && !hidden.contains(program);
            out.add(new LiveProcess(pid, 0, entry.name(), entry.key().isEmpty() ? entry.name() : entry.key(),
                    ProcessDef.PLAYER, entry.name(), ProcessDef.Group.APPS, cpu,
                    ProcessFigures.memoryKb(entry.heldBytes() / BYTES_PER_KB, pid, second),
                    ProcessFigures.burst(work.diskKbps(), pid, second, DISK_BURSTS),
                    ProcessFigures.burst(work.netKbps(), pid, second, LINE_BURSTS),
                    draws ? card.share(work.gpuPermille(), pid, second) : 0, draws ? work.engine() : "",
                    console.priorityOf(pid).nice(), ProcessDef.Role.NONE));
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
                MINER_NET, MINER_GPU, COMPUTING, 0, ProcessDef.Role.NONE));
    }

    /* The graphics a machine draws with: its era, whose programs are made for that era's middle card, and its power. */
    private record Card(Era era, long power) {

        static Card of(final IOsHost machine) {
            return new Card(machine.displayEra() == null ? HardwareEra.STANDARD : machine.displayEra(),
                    MachineActivity.graphicsPower(machine.currentBuild()));
        }

        /* What work of {@code permille} of that middle card takes of this one in {@code second}, up and down a bit. */
        int share(final int permille, final int pid, final long second) {
            return Math.min(WHOLE, GraphicsLoad.onCard(ProcessFigures.cpu(permille, pid + 1, second), this.era,
                    this.power));
        }
    }

    /* A desktop's shell: its program, and what it holds of the memory. */
    private record Shell(String name, int mb) {

        /* From where a desktop is drawn by the graphics chip, by its weight: Plasma's first shell and all since. */
        private static final int COMPOSITED_MB = 64;

        String image() {
            return "/usr/bin/" + name;
        }

        boolean composited() {
            return mb >= COMPOSITED_MB;
        }
    }
}
