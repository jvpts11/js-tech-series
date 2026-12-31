/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.crash.PlayerPanic;
import dev.jstech.computers.os.player.PlayerBoot;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.desktop.PlayerScreenPayloads;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Running an operating system a player wrote (computers/docs/design/player-systems.md): the machine boots it as its
 * process 1 from the listing on its disk, it comes up as its {@code Boot} calls say until it calls {@code Done}, and
 * a fault it does not catch, a {@code Panic.Halt}, or its simply ending brings the machine down on its own page.
 */
@TextHolder
public final class PlayerSystemBoot {

    /** How long the machine waits for a player's system to say it is up: as long as it takes. */
    public static final int BOOT_TICKS = Integer.MAX_VALUE / 4;
    /** Where a system built of parts keeps its boot sector and its kernel, in its folder. */
    public static final String BOOT_SECTOR = "boot.bin";
    public static final String KERNEL_IMAGE = "kernel.img";
    /** The most instructions a boot sector runs before its kernel is started: a sector holds little code. */
    private static final int BOOT_SECTOR_BUDGET = 20_000;
    private static final TextKey NO_LISTING = TextKey.of("jsc.machine.player_system.no_listing",
            "the system's listing, %s, is not on its disk");
    private static final TextKey WENT_DOWN = TextKey.of("jsc.machine.player_system.went_down", "%s went down.");
    private static final TextKey ENDED = TextKey.of("jsc.machine.player_system.ended",
            "the system's process ended, and nothing was left to run the machine");

    private PlayerSystemBoot() {
    }

    /** Whether the system the machine runs is one a player wrote. */
    public static boolean isPlayers(final IOsHost machine) {
        final OsDef os = machine.installedOs();
        return os != null && PlayerSystems.os(os.id()) != null && machine.systemRun() != null;
    }

    /** Boots the system as process 1, told the machine is coming up; one that cannot start comes down on its page. */
    public static void start(final IOsHost machine) {
        machine.asItself(() -> {
            boot(machine);
            return null;
        });
    }

    /**
     * As the system comes up: the services it registered start, in the order it registered them, and the desktop it
     * started comes up with it, or its prompt or its own screen when it started none.
     */
    public static void cameUp(final IOsHost machine) {
        machine.asItself(() -> {
            final SystemRun run = machine.systemRun();
            if (isPlayers(machine) && machine.services() != null) {
                machine.services().system().startRegistered();
                machine.setBootedDesktopId(run.desktop());
            }
            return null;
        });
    }

    /**
     * How the machine hands its credits out to its programs: as the kernel of the player's system it runs says, the
     * system choosing each slice when it answers {@code OnSchedule}; as the mod's systems do on any other machine.
     */
    public static SchedulePolicy policy(final IOsHost machine) {
        final OsDef os = machine.installedOs();
        final PlayerSystem system = os == null ? null : PlayerSystems.withFiles(os.id());
        if (system == null || !system.facts().kernel().own()) {
            return SchedulePolicy.MOD;
        }
        final MachinePrograms programs = machine.programs();
        final SigmaProgram running = programs == null ? null : programs.system();
        // A kernel the player wrote in the new Σ chooses at each slice's end, with its timer's interrupt.
        return SchedulePolicy.of(system.facts().kernel(), running != null
                && (running.answers(SchedulePolicy.ON_SCHEDULE, 1) || running.answers(KernelHooks.ON_SLICE, 1)));
    }

    /** Whether the system said it is up, which ends its coming up. */
    public static boolean done(final IOsHost machine) {
        final SystemRun run = machine.systemRun();
        return run != null && run.done();
    }

    /**
     * One tick of a machine running a player's system: a system that faulted or ended comes down on its page, and the
     * picture of it coming up goes to whoever watches when it has changed.
     */
    public static void tick(final IOsHost machine, final ServerLevel level, final IHostAddress pos) {
        if (!machine.isRunning() || !isPlayers(machine)) {
            return;
        }
        final SystemRun run = machine.systemRun();
        final OsDef os = machine.installedOs();
        final MachinePrograms programs = machine.programs();
        final SigmaProgram system = programs == null ? null : programs.system();
        // A system between two of its turns has finished the last one and stays up; it ends when it exits.
        if (system != null && run.halted().isEmpty() && (system.state() == ILanguageProcess.State.HALTED
                || system.state() == ILanguageProcess.State.FINISHED && !system.isService())) {
            final boolean faulted = system.state() == ILanguageProcess.State.HALTED;
            panic(machine, os, WENT_DOWN.with(nameOf(os)).english(),
                    List.of(faulted ? system.message().english() : ENDED.english()));
            return;
        }
        // A kernel the player wrote shows on its tty what the program in front of it prints, as a terminal does.
        if (programs != null && programs.runsKernel() && run.focus() != MachinePrograms.SYSTEM_PID) {
            final ProgramEntry<IMachineRuntime> front = programs.byId(run.focus());
            if (front != null) {
                run.showConsole(front.id(), front.process().console(), front.process().written());
            } else {
                // The program in front has ended: the keyboard goes back to the system, and a line typed reaches none.
                run.focus(MachinePrograms.SYSTEM_PID);
            }
        }
        // Whoever watches the block sees this machine only while its monitors show it: a rack shows one server.
        final boolean shown = machine.shownOnItsMonitors();
        if (run.takePictureChange() && !run.done() && shown) {
            final PlayerBoot picture = pictureOf(pos, os, run);
            ScreenSessions.eachWatcher(level, pos, (player, monitor) ->
                    PacketDistributor.sendToPlayer(player, picture));
        }
        // Written over more than one tick, a page is sent once it is whole.
        final ProgramEntry<IMachineRuntime> writer = programs == null ? null
                : programs.byId(MachinePrograms.SYSTEM_PID);
        final boolean drawing = writer != null && writer.process().state() == ILanguageProcess.State.RUNNING;
        if (run.takeScreenChange(drawing) && shown) {
            final PlayerScreenPayloads.Screen screen = PlayerScreenPayloads.screenOf(pos, run);
            ScreenSessions.eachWatcher(level, pos, (player, monitor) ->
                    PacketDistributor.sendToPlayer(player, screen));
        }
    }

    /** The picture of the system coming up on that machine, as its calls set it. */
    public static PlayerBoot pictureOf(final IHostAddress pos, final OsDef os, final SystemRun run) {
        return new PlayerBoot(pos, os.displayName(), run.logo(), run.line(), run.progress(), run.background(),
                run.text());
    }

    /**
     * Brings the machine down on the system's own page, with {@code message} at the top and {@code trace} under it;
     * the process is stopped, and the page stands for the reboot the system asked for.
     */
    public static void panic(final IOsHost machine, @Nullable final OsDef os, final String message,
                             final List<String> trace) {
        final SystemRun run = machine.systemRun();
        // Already going down: what the system does as it is stopped, a halt among it, starts nothing over.
        if (run == null || os == null || !run.halted().isEmpty()) {
            return;
        }
        run.halt(message, trace);
        final MachinePrograms programs = machine.programs();
        final SigmaProgram system = programs == null ? null : programs.system();
        final int heldMb = system == null ? 0 : (int) (system.heldBytes() >> 20);
        if (programs != null) {
            programs.stop(MachinePrograms.SYSTEM_PID);
        }
        final PlayerSystem built = PlayerSystems.withFiles(os.id());
        final String author = built == null ? os.house().name() : built.facts().author();
        machine.panic(CrashPage.of(new PlayerPanic(os.displayName(), author, message, trace,
                MachinePrograms.SYSTEM_PID, Math.max(heldMb, os.ramMb()), run.background(), run.text(), run.logo(),
                run.rebootAfter())));
    }

    /*
     * Reads the system's listing off the machine's disk and starts it as process 1, with what the machine reads of
     * its block answering for this machine alone.
     */
    private static void boot(final IOsHost machine) {
        final SystemRun run = machine.systemRun();
        final MachinePrograms programs = machine.programs();
        final OsDef os = machine.installedOs();
        final BlockEntity block = machine.block();
        if (run == null || programs == null || os == null || block == null) {
            return;
        }
        run.reset();
        final PlayerSystem system = PlayerSystems.withFiles(os.id());
        final FileService files = machine.services() == null ? null : machine.services().files();
        final String folder = folderOn(files, system);
        // A system built of parts comes up from its boot sector, which prints what it does before its kernel runs.
        final ICliComputer.FsResult sector = files == null ? null : files.readFile(folder + BOOT_SECTOR);
        if (sector != null && sector.ok()) {
            for (final String line : MachineListing.runBootSector(sector.message().english(), block,
                    BOOT_SECTOR_BUDGET)) {
                run.screen().writeLine(line);
            }
            run.screenChanged();
        }
        String listing = folder + PlayerSystem.LISTING;
        ICliComputer.FsResult read = files == null ? null : files.readFile(listing);
        if (files != null && (read == null || !read.ok())) {
            listing = folder + KERNEL_IMAGE;
            read = files.readFile(listing);
        }
        if (read == null || !read.ok()) {
            panic(machine, os, WENT_DOWN.with(nameOf(os)).english(), List.of(NO_LISTING.with(listing).english()));
            return;
        }
        final MachinePrograms.Started started = programs.boot(os.displayName(), read.message().english(),
                ComputersServerConfig.playerSystemMemoryMb(machine.ramTotalMb()), block);
        if (!started.ok()) {
            panic(machine, os, WENT_DOWN.with(nameOf(os)).english(), List.of(started.message()));
        }
    }

    /*
     * The folder of the disk the system starts from, from the disk's root, since a POSIX prompt starts in its home:
     * the one its build was made from. Built again from a folder of another name since it was installed, it is still
     * in the one it was installed into, which is the one at the root that holds a system's listing.
     */
    private static String folderOn(@Nullable final FileService files, @Nullable final PlayerSystem system) {
        final String built = "/" + (system == null ? "" : system.folder() + "/");
        if (files == null || system == null || holdsSystem(files, built)) {
            return built;
        }
        final ICliComputer.FsResult root = files.listDisk("/");
        if (root.ok() && root.entries() != null) {
            for (final ICliComputer.FsEntry entry : root.entries()) {
                final String folder = "/" + entry.name() + "/";
                if (entry.isDir() && holdsSystem(files, folder)) {
                    return folder;
                }
            }
        }
        return built;
    }

    private static boolean holdsSystem(final FileService files, final String folder) {
        return files.readFile(folder + PlayerSystem.LISTING).ok() || files.readFile(folder + KERNEL_IMAGE).ok();
    }

    /* The system's name without its version, as its page names it: "Lantern OS". */
    private static String nameOf(final OsDef os) {
        final PlayerSystem built = PlayerSystems.withFiles(os.id());
        return built == null ? os.displayName() : built.facts().name();
    }
}
