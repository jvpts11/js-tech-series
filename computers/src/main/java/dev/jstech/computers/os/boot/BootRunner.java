/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ComputerEvents;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.machine.PlayerSystemBoot;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.MachineSwap;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.nix.NixActivation;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Carries a machine up: the power-on self-test, the wait at a boot manager, and the system coming up.
 *
 * <p>The three belong together because a machine passes through them in order and is only ever in one of
 * them, and they belong to the machine rather than to the screen, the way a copy onto a disk does
 * ({@link OsInstallRunner} beside this). Closing the monitor halfway through
 * no longer stops a machine coming up, opening it again shows how far it has got, and a machine nobody is
 * looking at comes up all the same, which is what a machine does.
 *
 * <p>Written over the machine rather than over one class of machine, because a machine in a rack is a
 * machine: it has the same phases, on the same clocks, and only differs in whether anybody can see them.
 * Nothing is pushed to a screen without asking the machine whether it is the one being looked at.
 */
@TextHolder
public final class BootRunner {

    /** How long a boot manager waits before booting its first entry: the five seconds those menus always gave. */
    public static final int MENU_TICKS = 100;

    /** Where in its family the one edition sits that greets with a notice instead of a window. */
    private static final int BALLOON_GREETER_RANK = 2;

    /** How often a machine standing at its failure asks again whether it has somewhere to go: once a second. */
    private static final int HALT_RECHECK_TICKS = 20;

    /** The notice that one edition greets its owner with, and the words it uses for a machine with no name. */
    private static final TextKey WELCOME_TO = TextKey.of("jsc.boot.boot_runner.welcome_to", "Welcome to %s");
    private static final TextKey A_COMPUTER = TextKey.of("jsc.boot.boot_runner.a_computer", "this computer");
    private static final TextKey THIS_COMPUTER = TextKey.of("jsc.boot.boot_runner.this_computer", "This computer");
    private static final TextKey IS_READY = TextKey.of("jsc.boot.boot_runner.is_ready",
            "%s is ready. Click here to see what is on this computer.");

    private BootRunner() {
    }

    /** One tick of wherever this machine is on its way up. */
    public static void tick(final IOsHost machine, final BootPhases phases, final ServerLevel level,
                            final BlockPos pos) {
        mediumTakenOut(machine, level);
        down(machine, phases, level);
        post(machine, phases, level, pos);
        halted(machine, phases, level, pos);
        menu(machine, phases, level);
        boot(machine, phases, level);
        PlayerSystemBoot.tick(machine, level, machine.hostAddress());
    }

    /**
     * The medium a machine was started from has been taken out of the drive.
     *
     * <p>Which ends the session the way it ends on a real machine: there is nothing left to run, so the
     * machine starts again, finds nothing to start with, and shows its firmware. Anybody looking at it
     * watches that happen, instead of being left at a terminal that has quietly stopped answering, which is
     * what this used to do and what made a machine look broken rather than unplugged.
     */
    private static void mediumTakenOut(final IOsHost machine, final ServerLevel level) {
        if (!machine.settleLiveInstall()) {
            return;
        }
        machine.restart();
        ScreenSessions.bootWatchers(level, machine.hostAddress());
    }

    /**
     * A system was chosen at the boot menu: the machine boots it, unless the choice hands over to another manager's
     * menu, as GRUB's Frames Boot Manager does to the Midsoft Boot Manager when the disk carries more than one Frames
     * (computers/docs/design/storage-devices.md), which is then what the machine stands at.
     */
    public static void chosen(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        final BootManager was = phases.menuOf();
        phases.endMenu();
        final BootMenu next = BootLines.menuFor(machine, MENU_TICKS);
        if (was == BootManager.GRUB && next.manager() == BootManager.KICKMGR && !next.isEmpty()) {
            phases.beginMenu(level.getGameTime(), MENU_TICKS, next.manager());
            showMenu(machine, level);
            return;
        }
        // A system chosen at the menu is looked at as one started on its own: one missing what it needs stops there.
        if (machine.hasOs() && !SystemIntegrity.check(machine).whole()) {
            standAtFailure(machine, phases, level);
            return;
        }
        phases.beginBoot();
    }

    /** How long this machine's system takes to come up: its size, over the disk it sits on and the era. */
    public static int bootLength(final IOsHost machine) {
        final OsDef system = machine.installedOs();
        if (system == null) {
            return 0;
        }
        final ItemStack disk = machine.systemDisk();
        final int diskSpeed = HardwareRegistry.disk(disk) instanceof DiskSpec drive
                ? drive.tier().speedMultiplier() : 1;
        final Era era = machine.installedEra();
        return BootTiming.bootTicks(system.footprintMb(), diskSpeed, era,
                BootTiming.tightRam(machine.ramTotalMb(), system.ramMb()));
    }

    /**
     * The desktop the machine comes up at, or nothing when it starts at the terminal: the desktop installed, but on
     * OpenBSD only once xenodm is switched on, which is that system secure by default
     * (computers/docs/design/operating-systems.md).
     */
    @Nullable
    public static ResourceLocation desktopAtBoot(final IOsHost machine) {
        // A player's system chooses its desktop as it comes up, with Desktop.Start, and none is known before.
        if (PlayerSystemBoot.isPlayers(machine)) {
            return machine.systemRun().desktop();
        }
        final OsDef system = machine.installedOs();
        final boolean xenodmOff = system != null && system.platform() == Platform.OPENBSD
                && (machine.console() == null || !machine.console().settings().xenodmEnabled());
        return xenodmOff ? null : machine.installedDesktopId();
    }

    /**
     * Carries a closing-down along, and when the system has finished saying goodbye switches the machine off or
     * starts its self-test, whichever the closing-down was for.
     *
     * <p>A restart used to jump straight to the self-test, and a shut-down straight to the dark, which meant the
     * one screen a system of any age put up on its way down was the one screen a player could never see.
     */
    private static void down(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        if (!phases.goingDown()) {
            return;
        }
        if (!machine.isRunning()) {
            phases.endDown();
            return;
        }
        if (!phases.downDone(level.getGameTime())) {
            return;
        }
        final boolean off = phases.poweringOff();
        phases.endDown();
        if (off) {
            // The goodbye was the last thing on the screen; the monitor goes dark on its own as the power goes.
            machine.finishShutdown();
            return;
        }
        machine.setNeedsPost(true);
        /*
         * Timed here rather than on the next tick, so the screen put in front of whoever is watching joins a
         * self-test of the length this machine's self-test actually has. Opened before it was timed, it drew
         * the fallback length instead and read out its lines over a test that had already ended.
         */
        timePost(machine, phases, level.getGameTime());
        if (machine.onScreen()) {
            // Everybody at the machine, whoever asked for the restart: a desktop left up is of a run that is over.
            final IHostAddress at = machine.hostAddress();
            ScreenSessions.eachAtMachine(level, at,
                    (player, monitor) -> MonitorBlock.openPost(player, level, monitor, at));
        }
    }

    /*
     * Puts the self-test in front of the players still at a desktop, a prompt or a terminal of the run that ended,
     * where a system with no goodbye to show starts over at once. A monitor's own screens change by themselves.
     */
    private static void takeDesktopsToPost(final IOsHost machine, final ServerLevel level) {
        if (!machine.onScreen()) {
            return;
        }
        final IHostAddress at = machine.hostAddress();
        ScreenSessions.eachAtMachine(level, at, (player, monitor) -> {
            if (!(player.containerMenu instanceof MonitorSessionMenu)) {
                MonitorBlock.openPost(player, level, monitor, at);
            }
        });
    }

    /** Works out how long this machine's own self-test takes and says when it ends. */
    private static void timePost(final IOsHost machine, final BootPhases phases, final long now) {
        phases.timePost(now + BootTiming.postTicks(memoryModules(machine), postDevices(machine),
                machine.installedEra()));
    }

    /**
     * Carries the self-test along: works out how long this machine's own takes the first tick after the power
     * goes on, and ends it when its time is up, booting whoever is watching.
     */
    private static void post(final IOsHost machine, final BootPhases phases, final ServerLevel level,
                             final BlockPos pos) {
        if (!machine.isRunning() || !phases.needsPost()) {
            return;
        }
        final long now = level.getGameTime();
        if (phases.postUntimed()) {
            // A copy the run before this one was writing went with that run, as its memory did.
            OsInstallRunner.restarted(machine);
            timePost(machine, phases, now);
            takeDesktopsToPost(machine, level);
            return;
        }
        final FirmwareHouse house = machine.firmwareHouse();
        final boolean choices = machine.atStartupChoices();
        /*
         * A machine at the start-up choices a sneaking power-on opened waits there for the player's choice. The Quince
         * chip has them on its self-test's own glass; on the firmwares before it the choices are the setup itself.
         */
        if (!phases.postDone(now) || choices && house == FirmwareHouse.QUINCE_CHIP) {
            return;
        }
        machine.setNeedsPost(false);
        JscEvents.awardOperatorAt(level, pos, JscEvents.POST_PASSED);
        if (beepsAfterSelfTest(machine.installedEra())) {
            Audio.at(level, pos, ComputingSounds.POST_BEEP);
        }
        final boolean asked = phases.takeBootAsked();
        if (house.hasSetup() && !asked && (choices || !machine.firmwareSettings().autoBoot())) {
            // Told to stop at its own prompt every time, or this time: it starts nothing until it is told what.
            machine.leaveStartupChoices();
            phases.standAtFirmware();
            showFirmware(machine, level);
            return;
        }
        startUp(machine, phases, level);
    }

    /*
     * Goes on from the end of the self-test, or from the firmware's own prompt when it is told to: settles what the
     * machine is running now, and starts it, or stands at what stopped it.
     */
    private static void startUp(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        /*
         * The self-test is the moment the machine settles what it is running, which is what makes a desktop
         * installed a moment ago wait for a restart instead of turning up on the next look at the monitor. A live
         * medium asked for from the setup is what it runs now, and one that was running is gone with the restart.
         */
        machine.settleLiveSession();
        // Each disk opens the partition it starts, before anything asks what system the machine runs.
        machine.openBootPartitions();
        // The logs, temporary files and prefetches a player deleted are written again as the system comes up.
        final OsDef starting = machine.installedOs();
        final ItemStack systemDisk = machine.systemDisk();
        if (starting != null && systemDisk != null && !systemDisk.isEmpty()) {
            RemovedFiles.restoreLogs(systemDisk, starting.platform(), QuinceFamily.classic(starting.familyRank())
                    && starting.platform() == Platform.QUINCE);
        }
        // A start asked for in MC-DOS mode comes up at the prompt, its desktop left for the next start.
        final boolean dosMode = machine.console() != null && machine.console().takeDosMode();
        // Every start greets again, where a greeter has more than one desktop to offer, and begins a fresh run.
        if (machine.console() != null) {
            machine.console().setGreeted(false);
            machine.console().startRun();
            // A guest runs only while its host does: the server comes up with every virtual machine off.
            VirtualHosts.stopAll(machine);
            Zones.haltAll(machine);
            Harbor.stopAll(machine, 0L);
        }
        machine.setBootedDesktopId(dosMode ? null : desktopAtBoot(machine));
        /*
         * An installation the machine was restarted for comes before its own system. It is why the machine
         * started over at all, so booting what is already installed first, and stopping at a boot manager to
         * ask which of two systems that should be, is the machine answering a question nobody asked. It comes before
         * the search for something to boot too: one brought over the network has no medium in a drive to be found.
         */
        if (machine.installationWaiting()) {
            if (machine.onScreen()) {
                ScreenSessions.bootWatchers(level, machine.hostAddress());
            }
            return;
        }
        /*
         * A machine with nothing to boot ends its self-test on the era's own failure and stays there, the way
         * one does: whoever is watching reads what happened instead of being dropped into the setup.
         */
        /*
         * What is on the disk is looked at before it is trusted. Nothing on these machines is protected, so a
         * player really can delete the system, and what that costs them is decided by what is missing: the
         * whole folder leaves nothing to find, which is the same as an empty disk; the loader alone leaves a
         * system that is found and will not start, and the machine says which file it wanted.
         */
        final SystemIntegrity.Result health = SystemIntegrity.check(machine);
        /*
         * A system on a disk takes time to come up, and that time is the machine's too. The systems that bring a
         * boot manager stop at it first, which is also how a player finds out that the other disk has something on
         * it.
         */
        if (systemToBoot(machine, health)) {
            enterMenuOrBoot(machine, phases, level, level.getGameTime());
            return;
        }
        // With no system of its own to start, the machine goes on to the next device: a medium in a drive.
        if (startedFromMedium(machine, phases, level)) {
            return;
        }
        if (machine.hasOs() || !machine.hasBootableMedium() || machine.firmwareHouse().own()) {
            /*
             * Written down rather than simply left: the machine is standing at its own failure, and a monitor
             * opened after the fact has to find it there. It used to be a moment only the player already
             * watching ever saw, so looking at such a machine later opened its setup with no word about why. A
             * system that cannot start stands here whatever is in the drives: a medium this machine cannot start
             * from either gives it nowhere to go. A maker's own firmware is where its machine stands in any case.
             */
            standAtFailure(machine, phases, level);
            return;
        }
        // An empty machine holding a medium it cannot start from opens its setup, which says why by the medium.
        if (machine.onScreen()) {
            ScreenSessions.bootWatchers(level, machine.hostAddress());
        }
    }

    /*
     * Leaves the machine at its own failure and puts that failure in front of whoever watched the self-test: they
     * hold the test's screen, which was told nothing of how it would end, and would stay on its last line for ever.
     */
    private static void standAtFailure(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        phases.halt();
        if (!machine.onScreen()) {
            return;
        }
        if (machine.firmwareHouse().standsAtSetup()) {
            // A maker's prompt is where its machine is left when it finds nothing to start, and says why there.
            showFirmware(machine, level);
            return;
        }
        final IHostAddress at = machine.hostAddress();
        ScreenSessions.eachWatcher(level, at, (player, monitor) -> {
            // Somebody in the setup is left there: the failure is what the monitor shows once they leave it.
            if (player.containerMenu instanceof MonitorSessionMenu session
                    && session.phase() == MonitorSessionMenu.Phase.POST) {
                MonitorBlock.openPost(player, level, monitor, at);
            }
        });
    }

    /* Puts the firmware's own setup, where the machine now stands, in front of whoever watched the self-test. */
    private static void showFirmware(final IOsHost machine, final ServerLevel level) {
        if (!machine.onScreen()) {
            return;
        }
        final IHostAddress at = machine.hostAddress();
        ScreenSessions.eachWatcher(level, at, (player, monitor) -> {
            if (player.containerMenu instanceof MonitorSessionMenu session
                    && session.phase() != MonitorSessionMenu.Phase.FIRMWARE) {
                MonitorBlock.openSession(player, level, monitor, at);
            }
        });
    }

    /*
     * Starts the machine from the first medium it can start from, answering whether it did. An installer or a
     * medium's shell is in front of whoever watches at once; a live desktop comes up as a system does.
     */
    private static boolean startedFromMedium(final IOsHost machine, final BootPhases phases,
                                             final ServerLevel level) {
        if (!machine.hasBootableMedium() || !FirmwarePayloads.startFromFirstMedium(level, machine)) {
            return false;
        }
        if (!machine.installationWaiting() && systemToBoot(machine, SystemIntegrity.check(machine))) {
            enterMenuOrBoot(machine, phases, level, level.getGameTime());
        } else if (machine.onScreen()) {
            ScreenSessions.bootWatchers(level, machine.hostAddress());
        }
        return true;
    }

    /**
     * A machine standing at a self-test that found nothing to boot, once something to boot turns up.
     *
     * <p>It is waiting for exactly one thing, so when that thing arrives it stops waiting. A machine is powered
     * the moment it is built and its self-test ends seconds later, which is usually before anybody has plugged a
     * drive into it: without this it would stand at a failure that stopped being true, and opening its monitor
     * would show that failure rather than the machine it had become.
     *
     * <p>Switching it off and on again would do the same, and still does. This only spares a player doing it for
     * a machine that is plainly ready.
     */
    private static void halted(final IOsHost machine, final BootPhases phases, final ServerLevel level,
                               final BlockPos pos) {
        if (!phases.halted() || !machine.isRunning()) {
            return;
        }
        // At its firmware's own setup it waits for the player alone, whatever is put in its drives meanwhile.
        if (phases.atFirmware()) {
            if (phases.takeBootAsked()) {
                phases.resume();
                startUp(machine, phases, level);
            }
            return;
        }
        /*
         * Nothing the answer below depends on changes by itself: a disk goes in, a medium goes into a drive the
         * machine reaches, a player installs over the system. So a machine standing here asks once a second
         * rather than every tick, which for a rack of servers with no system on them was half of what an idle
         * base cost. Each machine asks on its own tick of the second, taken from where it stands, so a whole
         * datacenter that halted together does not ask together again.
         */
        if (Math.floorMod(level.getGameTime() + Mth.getSeed(pos), HALT_RECHECK_TICKS) != 0) {
            return;
        }
        /*
         * Somewhere to go is a system that is there and whole, or a medium to start from instead. A machine
         * standing at a wrecked system stays there: what is on its disk is not whole, although the disk still
         * says a system is installed, which is the very reason it was found and refused. Putting a medium in is
         * what gives it somewhere to go, and that is how such a machine is repaired. The system is asked about
         * first because the medium means walking every drive the machine is cabled to.
         */
        final SystemIntegrity.Result health = SystemIntegrity.check(machine);
        if (systemToBoot(machine, health)) {
            phases.resume();
            enterMenuOrBoot(machine, phases, level, level.getGameTime());
            return;
        }
        if (!machine.hasBootableMedium()) {
            return;
        }
        /*
         * The medium it was given is what it goes on to when its own system is gone, as a self-test decides. It
         * leaves its failure first: what is put in front of whoever watches is asked of the machine as it stands.
         */
        phases.resume();
        if (startedFromMedium(machine, phases, level)) {
            return;
        }
        // A wrecked system with a medium the machine cannot start from has nowhere to go yet, and stays.
        if (machine.hasOs()) {
            phases.halt();
            return;
        }
        if (machine.onScreen()) {
            ScreenSessions.bootWatchers(level, machine.hostAddress());
        }
    }

    /*
     * Whether the machine's own system is one to start: installed, and whole. One missing a file its start needs is
     * passed over for a medium in a drive, as a firmware goes to the next device; it started anyway before, with a
     * disc in the drive.
     */
    private static boolean systemToBoot(final IOsHost machine, final SystemIntegrity.Result health) {
        return machine.hasOs() && health.whole();
    }

    /** Stops at the boot manager when it has something to ask and the player wants it, and boots otherwise. */
    private static void enterMenuOrBoot(final IOsHost machine, final BootPhases phases, final ServerLevel level,
                                        final long now) {
        final BootMenu list = BootLines.menuFor(machine, MENU_TICKS);
        if (!list.isEmpty() && ComputersServerConfig.showBootMenu()) {
            phases.beginMenu(now, MENU_TICKS, list.manager());
            showMenu(machine, level);
        } else {
            phases.beginBoot();
        }
    }

    /** Carries the wait at the boot menu along, and goes on by itself when nobody chooses. */
    private static void menu(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        if (!phases.atMenu()) {
            return;
        }
        if (!machine.isRunning()) {
            phases.endMenu();
            return;
        }
        if (phases.menuDone(level.getGameTime())) {
            // systemd-boot starts the generation it was told to when nobody chooses, so one picked by hand was for once.
            if (phases.menuOf() == BootManager.SYSTEMD_BOOT && machine.systemDisk() != null
                    && machine.console() != null && NixActivation.start(machine, level, 0)) {
                machine.setChanged();
            }
            phases.endMenu();
            phases.beginBoot();
        }
    }

    /**
     * Carries the system's own coming-up along, after the self-test and before the desktop or the prompt.
     *
     * <p>Built the same way as the self-test and for the same reason: how long a system takes is read off the
     * machine it is on, the screen only watches, and a machine nobody is looking at comes up all the same.
     */
    private static void boot(final IOsHost machine, final BootPhases phases, final ServerLevel level) {
        if (!phases.booting()) {
            return;
        }
        if (!machine.isRunning()) {
            phases.endBoot();
            return;
        }
        final long now = level.getGameTime();
        // A player's system comes up until it says it is up (computers/docs/design/player-systems.md).
        final boolean players = PlayerSystemBoot.isPlayers(machine);
        if (phases.bootUntimed()) {
            if (players) {
                PlayerSystemBoot.start(machine);
                // A system that could not start went down on its page, which stays in front of whoever watches.
                if (phases.goingDown()) {
                    return;
                }
            }
            // Disks a sudden shutdown left unclean are checked first, as long as their file system takes.
            final DiskCheck check = DiskChecks.atBoot(machine);
            // ChromoOS puts its own files right with that, and shows the two as one wait.
            phases.timeBoot(now, players ? PlayerSystemBoot.BOOT_TICKS : bootLength(machine),
                    VerifiedBoot.putRight(machine, check));
            if (!check.isEmpty()) {
                JscEvents.awardHost(machine, JscEvents.DISK_CHECKED, "");
            }
            /*
             * Whoever watched the self-test end is still looking at it, so they are shown the system coming up the
             * moment the machine knows how long that takes.
             */
            if (machine.onScreen()) {
                final IHostAddress at = machine.hostAddress();
                ScreenSessions.eachWatcher(level, at, (player, monitor) ->
                        MonitorBlock.openSystemBoot(player, level, monitor, at, machine));
            }
            return;
        }
        if (players ? !PlayerSystemBoot.done(machine) : !phases.bootDone(now)) {
            return;
        }
        phases.endBoot();
        phases.systemUp(now);
        final boolean checked = DiskChecks.cameUp(machine);
        // A Frames sizes its page file as it comes up, by the memory the machine has now.
        final boolean paged = MachineSwap.sizePageFile(machine);
        // One installed by an earlier version gets what its system has come with since.
        final boolean completed = OsDisks.completeShipped(machine.installedOs(), machine.console());
        if (checked || paged || completed) {
            machine.setChanged();
        }
        machine.systemCameUp();
        MachineJournals.cameUp(machine);
        // OpenBSD's rc starts only the services rcctl switched on.
        OpenBsdServices.cameUp(machine);
        // The programs installed as services and set to start with the system start now.
        ServiceRunner.cameUp(machine);
        // A player's system starts what it registered, and the desktop it chose.
        PlayerSystemBoot.cameUp(machine);
        ComputerEvents.started(machine);
        machine.systemSound(level, SystemSound.STARTUP);
        final boolean balloon = greet(machine);
        if (machine.onScreen()) {
            ScreenSessions.bootWatchers(level, machine.hostAddress());
            /*
             * After the desktop is in front of them, never before: a notice raised at a screen that does not
             * exist yet is a notice nobody ever sees.
             */
            if (balloon) {
                sayHello(machine, level);
            }
        }
    }

    /**
     * The notice one edition greeted its owner with, raised from the corner of the desktop it just opened.
     *
     * <p>A sentence and an offer rather than a window: that edition did not interrupt anybody on a first
     * start, it said the machine was ready and left the way to Welcome one click away for as long as the
     * notice was up.
     */
    private static void sayHello(final IOsHost machine, final ServerLevel level) {
        final OsDef system = machine.installedOs();
        final Text name = machine.customName().isEmpty() ? THIS_COMPUTER.text() : Text.literal(machine.customName());
        final IHostAddress at = machine.hostAddress();
        ScreenSessions.eachWatcher(level, at, (player, monitor) ->
                PacketDistributor.sendToPlayer(player, new DesktopBalloonPayload(at,
                        WELCOME_TO.with(system == null ? A_COMPUTER.text() : Text.literal(system.displayName())),
                        IS_READY.with(name), WelcomeFacts.WINDOW_KEY)));
    }

    /** Puts the boot menu in front of whoever is watching. */
    private static void showMenu(final IOsHost machine, final ServerLevel level) {
        if (!machine.onScreen()) {
            return;
        }
        final IHostAddress at = machine.hostAddress();
        ScreenSessions.eachWatcher(level, at, (player, monitor) ->
                MonitorBlock.openBootMenu(player, level, monitor, at, machine));
    }

    /**
     * Puts the system's welcome on the desktop as the system finishes coming up, when it has one to put and is
     * owed the putting: the first time always, and after that only while it is still wanted.
     *
     * <p>The window is the machine's, like every other window on it, so a machine that came up with nobody
     * watching still has its welcome waiting when somebody opens the monitor. It is never put up twice.
     *
     * <p>One edition greeted differently, and the difference is the whole of what that start felt like: it
     * raised a notice from the corner and waited to be asked. That one answers yes here, and the notice is
     * sent once the desktop it belongs to is open.
     *
     * @return whether this machine owes a notice rather than a window
     */
    private static boolean greet(final IOsHost machine) {
        if (!WelcomeFacts.greeter(machine) || !machine.systemWelcome().greets()) {
            return false;
        }
        final OsDef system = machine.installedOs();
        if (system == null) {
            return false;
        }
        // The server on that edition's desktop opens on its own window, as every system with one of its own does.
        if (system.familyRank() == BALLOON_GREETER_RANK && !WelcomeFacts.ownWelcome(system)) {
            return true;
        }
        final OpenWindow greeting = WelcomeFacts.windowOf(system);
        final List<OpenWindow> windows = new ArrayList<>(machine.openWindows());
        for (final OpenWindow open : windows) {
            if (open.key().equals(greeting.key())) {
                return false;
            }
        }
        windows.add(greeting);
        machine.setOpenWindows(windows);
        return false;
    }

    /** How many memory modules the self-test has to count. */
    private static int memoryModules(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        return build == null ? 0 : build.rams().size();
    }

    /** How many devices the self-test has to find: everything seated that is not memory. */
    private static int postDevices(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        return build == null ? 0 : build.allDisks().size() + build.pcieCards().size();
    }

    /**
     * Whether the speaker inside the case beeps the self-test's outcome: one short beep when it passes, a pattern
     * when it fails, on the machines of the ages whose firmware was a BIOS, up to the Transition; a machine of the
     * Standard on, whose firmware is a UEFI, comes up without it.
     */
    public static boolean beepsAfterSelfTest(@Nullable final Era era) {
        return era != null && era.isAtMost(HardwareEra.TRANSITION);
    }
}
