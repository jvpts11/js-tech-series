/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.ICliProcesses;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The programs on a machine, as what runs on the machine reaches them.
 *
 * <p>A program can be started from a compiled file on the machine's disks, asked how it is getting on, read, stopped
 * and sent a line; a program another one started on a computer of the network can be asked after the same way. The
 * machine's list of programs is the only place any of this lives, so what is started here shows in the Task Manager
 * like anything started at the prompt.
 */
@TextHolder
public final class ProgramService {

    private final IOsHost machine;
    /** The same machine as a block, which is where it stands in the world. */
    private final BlockEntity block;
    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    /** The machine's drives, which is where a program is read from before it is started. */
    private final FileService files;
    /** The other computers of the network, for a program asked after by the machine it runs on. */
    private final RemoteComputerService remotes;

    /*
     * Why a program did not start, said alike at the prompt, to a program that asked for another, and to a desktop
     * that opened one.
     */
    static final TextKey NO_RUNNER = TextKey.of("jsc.service.programs.no_runner",
            "%s: nothing installed runs a program of this kind (compile a source file first)");
    public static final TextKey NO_ROOM =
            TextKey.of("jsc.service.programs.no_room", "%s: %s MB will not fit in %s MB of free memory");

    private static final TextKey STOPPED = TextKey.of("jsc.service.programs.stopped", "stopped %s");

    /** How wide a prompt is taken to be for a line run there. */
    private static final int SHELL_WIDTH = 80;

    /**
     * The programs of {@code machine}: a computer, or a rack, which answers for whichever of its servers is being
     * addressed when it is asked.
     */
    public <M extends BlockEntity & IOsHost> ProgramService(final M machine, final IComputerTerminalHost terminal,
                                                            final ServerLevel level, final FileService files,
                                                            final RemoteComputerService remotes) {
        this(machine, machine, terminal, level, files, remotes);
    }

    /** The same, for a caller that holds the machine as its block and as its system apart. */
    ProgramService(final BlockEntity block, final IOsHost machine, final IComputerTerminalHost terminal,
                   final ServerLevel level, final FileService files, final RemoteComputerService remotes) {
        this.machine = machine;
        this.block = block;
        this.terminal = terminal;
        this.level = level;
        this.files = files;
        this.remotes = remotes;
    }

    /**
     * Starts a compiled program from the machine's disks, as the prompt would, without handing it the terminal: what
     * it prints goes to a console of its own that whoever started it can read.
     */
    public ProgramLauncher.Launch start(final String path, final List<String> arguments, final IProgramParent parent,
                                        final ProgramPriority priority) {
        return ProgramLauncher.launch(this.block, this.machine, path, this.files::readFile, arguments, parent,
                priority, 0);
    }

    /**
     * Runs one line at the machine's own prompt and hands back what it printed.
     *
     * <p>The line runs on a shell made for it. What a command sets on a shell, a reboot asked for or the terminal
     * window it speaks for, belongs to whoever sits at that shell, and the one the machine keeps for its programs is
     * one no command ever touches.
     */
    public List<String> shell(final String command) {
        return run(new ServerCliComputer(this.terminal, this.level), command);
    }

    /** Whether the program under that number, on this machine or on the computer host names, is still going. */
    public boolean running(final int id, final String host) {
        final ProgramEntry<IMachineRuntime> one = this.find(id, host);
        return one != null && MachinePrograms.running(one.process());
    }

    /** The code the program under that number ended with, or 0 when it has none or is gone. */
    public int exitCode(final int id, final String host) {
        final ProgramEntry<IMachineRuntime> one = this.find(id, host);
        return one == null ? 0 : one.process().exitCode();
    }

    /** What the program under that number printed, in English as a program reads it, or nothing when it is gone. */
    public List<String> output(final int id, final String host) {
        final ProgramEntry<IMachineRuntime> one = this.find(id, host);
        return one == null ? List.of() : one.process().console();
    }

    /** Stops the program under that number; false when there was none to stop. */
    public boolean kill(final int id, final String host) {
        final IOsHost where = this.machineFor(host);
        final MachinePrograms programs = where == null ? null : where.programs();
        final boolean stopped = programs != null && programs.stop(id);
        if (stopped) {
            where.setChanged();
        }
        return stopped;
    }

    /** Sends a line from one program on the machine to another; false when that one has no room for it or is gone. */
    public boolean send(final int from, final int to, final String text) {
        final MachinePrograms programs = this.machine.programs();
        final long tick = this.block.getLevel() == null ? 0L : this.block.getLevel().getGameTime();
        return programs != null && programs.send(from, to, text, tick);
    }

    /**
     * The program sitting in front of the machine's terminal, or null when none is.
     *
     * <p>A machine has one prompt, so it has at most one program in front of it; whoever is at the keyboard is
     * typing at that program until it returns.
     */
    @Nullable
    public MachinePrograms foreground() {
        final MachinePrograms programs = this.machine.programs();
        return programs != null && programs.held() != 0 ? programs : null;
    }

    /**
     * Starts a program from the prompt, which is not the same as starting one for another program.
     *
     * <p>A program started this way that runs at a terminal TAKES it, the way it does on any machine: the prompt is
     * its until it returns. One that is a service does not, and says what it started instead.
     */
    public ICliComputer.OpResult startAtTerminal(final String path, final int heapMb, final List<String> arguments) {
        return this.start(path, heapMb, arguments, true);
    }

    /**
     * The same for a line put in the background: the program leaves the terminal to whoever is at it, and what it
     * prints comes out there between their lines.
     */
    public ICliComputer.OpResult startInBackground(final String path, final int heapMb, final List<String> arguments) {
        return this.start(path, heapMb, arguments, false);
    }

    private ICliComputer.OpResult start(final String path, final int heapMb, final List<String> arguments,
                                        final boolean inFront) {
        final ProgramLauncher.Launch launch = ProgramLauncher.launch(this.block, this.machine, path,
                this.files::readFile, arguments, IProgramParent.NONE, ProgramPriority.MEDIUM, heapMb);
        if (!launch.ok()) {
            /*
             * Named by the file itself rather than by any one caller's verb: the prompt reaches this from
             * "sigma run" and from a bare name run by itself alike, and neither owns the words a refusal is
             * said in.
             */
            return ICliComputer.OpResult.fail(switch (launch.refusal()) {
                case NO_RUNNER -> NO_RUNNER.with(path);
                case NO_MEMORY -> NO_ROOM.with(path, launch.roomMb(), launch.freeMb());
                case UNREADABLE, NOT_STARTED -> launch.said();
            });
        }
        // A program that started is on a machine that keeps programs, so the list it went into is there.
        final MachinePrograms programs = this.machine.programs();
        final ProgramEntry<IMachineRuntime> one = programs == null ? null : programs.byId(launch.id());
        if (inFront && one != null && !one.process().isService()) {
            programs.hold(launch.id());
            return ICliComputer.OpResult.ok("");
        }
        // One that does not take the terminal runs in the background, and what it prints comes out here.
        if (one != null) {
            programs.printsAtTerminal(launch.id());
        }
        return ICliComputer.OpResult.ok(launch.said());
    }

    /**
     * Starts one of the system's own tools at the prompt, as {@link #startAtTerminal} starts a program from a file: the
     * tool's source is the mod's, not the disk's, so it runs on any machine whose system ships it.
     */
    public ICliComputer.OpResult startToolAtTerminal(final String name, final List<String> arguments) {
        final Optional<String> source = SystemTools.source(name);
        if (source.isEmpty()) {
            return ICliComputer.OpResult.fail(NO_RUNNER.with(name));
        }
        final String file = SystemTools.fileOf(name);
        final ProgramLauncher.Launch launch = ProgramLauncher.launch(this.block, this.machine, file,
                path -> ICliComputer.FsResult.ok(source.get()), arguments, IProgramParent.NONE, ProgramPriority.MEDIUM,
                0);
        if (!launch.ok()) {
            return ICliComputer.OpResult.fail(launch.refusal() == ProgramLauncher.Refusal.NO_MEMORY
                    ? NO_ROOM.with(name, launch.roomMb(), launch.freeMb()) : launch.said());
        }
        final MachinePrograms programs = this.machine.programs();
        if (programs != null) {
            programs.hold(launch.id());
        }
        return ICliComputer.OpResult.ok("");
    }

    /**
     * Starts the program at {@code path} under a debugger, which holds it from its first instruction until it lets it
     * go: the sgdb at the prompt, or the debugger of a studio.
     */
    public DebugSession.Started debug(final String path, final List<String> arguments) {
        return DebugSession.start(this, this.machine.programs(), path, arguments, this.level.getGameTime());
    }

    /** Stops the program under that number, in the words the prompt answers with. */
    public ICliComputer.OpResult stop(final int id) {
        return this.stop(id, true);
    }

    /** The same, with its farewell, or at once as kill -9 stops one. */
    public ICliComputer.OpResult stop(final int id, final boolean farewell) {
        final MachinePrograms programs = this.machine.programs();
        if (programs == null || !programs.stop(id, farewell)) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(Text.literal("sigma"),
                    ICliProcesses.ProcessWords.NOTHING_RUNNING_AS.with(id)));
        }
        this.machine.setChanged();
        return ICliComputer.OpResult.ok(STOPPED.with(id));
    }

    /** The last lines the program under that number printed, for a prompt to show; null when none runs under it. */
    @Nullable
    public List<Text> printed(final int id) {
        final MachinePrograms programs = this.machine.programs();
        final ProgramEntry<IMachineRuntime> one = programs == null ? null : programs.byId(id);
        return one == null ? null : List.copyOf(one.process().consoleText());
    }

    /** Every program running on this machine, as a prompt lists them. */
    public List<ICliComputer.SigmaProcess> processes() {
        final MachinePrograms programs = this.machine.programs();
        if (programs == null) {
            return List.of();
        }
        final List<ICliComputer.SigmaProcess> running = new ArrayList<>();
        for (final ProgramView one : programs.view()) {
            running.add(new ICliComputer.SigmaProcess(one.id(), one.name(), one.state(), one.heldBytes(),
                    one.heapBytes(), one.file()));
        }
        return running;
    }

    /** Runs one line at a computer's prompt, as that shell sees it, and hands back what it printed. */
    static List<String> run(final ServerCliComputer on, final String command) {
        final CliShell prompt = CliCommands.newShell(SHELL_WIDTH);
        final List<String> lines = new ArrayList<>();
        for (final CliLine printed : prompt.run(command, on).lines()) {
            lines.add(printed.text());
        }
        return lines;
    }

    @Nullable
    private ProgramEntry<IMachineRuntime> find(final int id, final String host) {
        final IOsHost where = this.machineFor(host);
        final MachinePrograms programs = where == null ? null : where.programs();
        return programs == null ? null : programs.byId(id);
    }

    /**
     * The machine a program's number is on: this one when no host is named, or the one of the network the name picks
     * out. Null when that one is not on the network any more, or cannot run programs at all.
     *
     * <p>A server in a rack is that server, whichever of them the rack shows, as a program started there from elsewhere
     * is started on it: what that program prints, whether it runs and how it ended are asked of the same machine it was
     * started on.
     */
    @Nullable
    private IOsHost machineFor(final String host) {
        if (host == null || host.isEmpty()) {
            return this.machine;
        }
        final NetworkHosts.Host reached = this.remotes.computer(host);
        if (reached == null) {
            return null;
        }
        // Another machine is reached only while it runs and lets programs from elsewhere in, as any remote call is.
        final Boolean open = this.remotes.within(reached, remote -> remote.running() && remote.remoteAllowed());
        return Boolean.TRUE.equals(open) ? reached.osHost().orElse(null) : null;
    }
}
