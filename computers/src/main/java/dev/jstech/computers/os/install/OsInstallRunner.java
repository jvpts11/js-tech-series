/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.machine.PortsService;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.operation.payload.OpenInstallDonePayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.disk.DiskMarks;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Carries a system being copied onto a disk along, one tick at a time, and writes it when the copy ends.
 *
 * <p>The copy belongs to the machine, the way a program's setup does ({@link SetupRunner} beside this). Nobody
 * has to be watching for it to finish, closing the monitor does not throw it away, and it is saved with the
 * machine, so one that was under way when the world went away carries on where it was. Three things end it early
 * and leave no system: the machine going dark, which takes it with everything else in its memory, the medium
 * leaving the drive it was being read from, and the disk leaving its slot. Each lets the medium and the disk go,
 * and a disk an installer had begun writing says at the next start that it holds half a system
 * ({@link DiskMarks#halfInstalled}).
 *
 * <p>How far it may run is the installer's business, not the clock's: the work goes to the end of the page it is
 * on and waits there, so a question nobody has answered is never copied past.
 */
@TextHolder
public final class OsInstallRunner {

    private static final TextKey MEDIUM_TAKEN_OUT = TextKey.of("jsc.install.os_install_runner.medium_taken_out",
            "The medium was taken out before the system was written.");
    private static final TextKey DISK_TAKEN_OUT = TextKey.of("jsc.install.os_install_runner.disk_taken_out",
            "The disk was taken out before the system was written.");
    private static final TextKey DISK_REFUSED = TextKey.of("jsc.install.os_install_runner.disk_refused",
            "The disk would not take the system.");
    private static final TextKey DEFAULT_DISK = TextKey.of("jsc.install.os_install_runner.default_disk",
            "the default disk");
    private static final TextKey DISK_SLOT = TextKey.of("jsc.install.os_install_runner.disk_slot", "Disk %s");
    /* How long a machine is dark before the copy it held is given up: two seconds. */
    private static final int DARK_TICKS = 40;

    private OsInstallRunner() {
    }

    /** One tick of whatever copy this machine is doing, if it is doing one. */
    public static void tick(final IOsHost machine, final ServerLevel level, final IHostAddress at) {
        final OsInstallJob job = machine.installing();
        if (job == null) {
            startOver(machine, level, at);
            return;
        }
        final OsDef system = OsRegistry.getOs(ResourceLocation.tryParse(job.osId()));
        final InstallerFlow flow = machine.installer();
        if (!machine.isRunning()) {
            /*
             * A machine that went dark copies nothing: its switch, its power, a part pulled out of it. The copy is
             * not waited for either, since it was in a memory that is now empty, so the disk and the medium are
             * let go. A moment is given first: a machine whose parts are still being gathered as its part of the
             * world loads is not running for a tick or two, and its copy carries on where it was.
             */
            if (job.darkFor(DARK_TICKS)) {
                cut(machine, job, flow);
            }
            return;
        }
        job.lit();
        if (flow != null && flow.page() == InstallerPage.INSERT) {
            waitForDisk(machine, level, at, job, flow);
            return;
        }
        if (readerAway(level, job)) {
            return;
        }
        if (mediumGone(machine, level, job, flow)) {
            cut(machine, job, flow);
            tell(level, machine, at, job, system, MEDIUM_TAKEN_OUT.text());
            return;
        }
        if (diskGone(machine, job, targetOf(job, flow))) {
            machine.setInstalling(null);
            machine.setInstaller(null);
            tell(level, machine, at, job, system, DISK_TAKEN_OUT.text());
            return;
        }
        noteFound(machine, level, job);
        if (flow != null && !carry(machine, level, at, job, flow)) {
            return;
        }
        if (flow == null) {
            aim(machine, job, job.targetSlot());
            if (!job.tick()) {
                machine.markUnsaved();
                return;
            }
        }
        finish(machine, level, at, job, flow, system);
    }

    /**
     * The machine is starting over: a copy that had begun writing was in the run that ended, and is cut short. A
     * machine in a rack keeps what it holds while its bay is off, so this is where its copy learns of it; one that
     * has written nothing yet is the installation the machine was restarted for, and stays.
     */
    public static void restarted(final IOsHost machine) {
        final OsInstallJob job = machine.installing();
        if (job != null && job.ticksLeft() < job.ticksTotal()) {
            cut(machine, job, machine.installer());
        }
    }

    /** What ending the installer leaves: no installer, the copy done, and the disk it wrote booted first. */
    public static void leave(final IOsHost machine, final InstallerFlow flow) {
        final int slot = flow.targetSlot();
        machine.setInstaller(null);
        machine.setInstalling(null);
        machine.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL);
        if (slot >= 0) {
            machine.setBootDiskSlot(slot);
        }
    }

    /*
     * An install nobody answers, done and its last page read: the machine starts over by itself into the system it
     * wrote, and whoever watched the install watches it come up.
     */
    private static void startOver(final IOsHost machine, final ServerLevel level, final IHostAddress at) {
        final InstallerFlow flow = machine.installer();
        if (flow == null || !machine.isRunning() || !flow.restedOnTheLastPage()) {
            return;
        }
        leave(machine, flow);
        machine.setNeedsPost(true);
        machine.markChanged();
        if (machine.onScreen()) {
            ScreenSessions.bootWatchers(level, at);
        }
    }

    /**
     * One tick of the work under an installer, answering whether the whole of it is now done.
     *
     * <p>The clock only runs inside what the page it is on has unlocked; when that page's steps are over, the
     * installer moves on by itself unless the next page is one that asks something.
     *
     * <p>A screen watching this is not told every tick: it holds the same installer and walks the same clock,
     * and is only sent the page again when the page really changes, which is the one thing it cannot work out.
     *
     * <p>Ticking out every step the job was given is not the same as being over: a job is quoted from the steps
     * an installer knows about when the copy starts, and a page later in the order can still add a step of its
     * own (a desktop chosen from the Mirror, fetched after the extraction rather than during it) before that page
     * is even reached. So the job is only really finished once the installer has landed on a page that does not
     * itself ask something; landing on one that does pauses the clock there, however many of the job's own ticks
     * are already spent, until an answer moves the installer on.
     */
    private static boolean carry(final IOsHost machine, final ServerLevel level,
                                 final IHostAddress at, final OsInstallJob job, final InstallerFlow flow) {
        final int done = job.ticksTotal() - job.ticksLeft();
        if (done < flow.ticksUnlocked()) {
            // The table is written as the copy starts: a disk taken whole is erased then, and not a moment sooner.
            if (done == 0) {
                Installers.prepareDisk(machine, flow);
            }
            aim(machine, job, flow.targetSlot());
            job.tick();
            machine.markUnsaved();
        }
        final boolean moved = flow.advance(job.ticksTotal() - job.ticksLeft());
        final boolean over = job.finished() && !flow.stage().asks();
        if (moved && !over) {
            show(level, machine, at, flow);
        }
        return over;
    }

    /* The disk slot the copy goes on, or -1 for the machine's default disk. */
    private static int targetOf(final OsInstallJob job, @Nullable final InstallerFlow flow) {
        return flow != null ? flow.targetSlot() : job.targetSlot();
    }

    /*
     * Marks the disk in {@code slot} as the one the copy goes on, once: the system is written at the very end, and
     * must land on the disk that was chosen and prepared, whatever has been put in its slot meanwhile.
     */
    private static void aim(final IOsHost machine, final OsInstallJob job, final int slot) {
        if (!job.aimed() && slot >= 0 && slot < machine.diskSlots()) {
            DiskMarks.write(machine.diskInSlot(slot), DiskMarks.COPYING, job.osId());
            job.aim();
        }
    }

    /* Takes the copy's mark off the disk in {@code slot}: the copy is over, and the disk holds no half of it. */
    private static void letGo(final IOsHost machine, final int slot) {
        if (slot >= 0 && slot < machine.diskSlots()) {
            DiskMarks.write(machine.diskInSlot(slot), DiskMarks.COPYING, "");
        }
    }

    /*
     * Ends a copy before its end: the machine holds neither it nor its installer, so the medium it read can be taken
     * and the disk it went on is free for another. A disk an installer had begun writing keeps the copy's mark, which
     * is how the next start knows it holds half a system; one written only at the very end is as it was.
     */
    private static void cut(final IOsHost machine, final OsInstallJob job, @Nullable final InstallerFlow flow) {
        if (flow == null) {
            letGo(machine, job.targetSlot());
        }
        machine.setInstalling(null);
        machine.setInstaller(null);
        machine.markChanged();
    }

    /* Whether the disk the copy was going on is no longer in its slot: taken out, or another in its place. */
    private static boolean diskGone(final IOsHost machine, final OsInstallJob job, final int slot) {
        return job.aimed() && slot >= 0 && (slot >= machine.diskSlots()
                || !job.osId().equals(DiskMarks.read(machine.diskInSlot(slot), DiskMarks.COPYING)));
    }

    /*
     * As the copy starts, whether it reads an installer found in an abandoned building: only its first disk is ever
     * found, and the drive holds the last one by the end.
     */
    private static void noteFound(final IOsHost machine, final ServerLevel level, final OsInstallJob job) {
        if (job.found() || !job.hasReader() || job.ticksLeft() != job.ticksTotal()) {
            return;
        }
        final IMediaDrive drive = MachineMedia.of(machine, level).find(job.volume());
        if (drive != null && InstallerStacks.isFound(drive.medium())) {
            job.markFound();
            machine.markUnsaved();
        }
    }

    /** Writes the system, gives the machine the name it was asked for, and leaves the installer on its last page. */
    private static void finish(final IOsHost machine, final ServerLevel level,
                               final IHostAddress at, final OsInstallJob job, @Nullable final InstallerFlow flow,
                               @Nullable final OsDef system) {
        machine.setInstalling(null);
        final ResourceLocation id = ResourceLocation.tryParse(job.osId());
        final int slot = targetOf(job, flow);
        letGo(machine, slot);
        if (id == null || !machine.installOs(id, slot)) {
            machine.setInstaller(null);
            tell(level, machine, at, job, system, DISK_REFUSED.text());
            return;
        }
        if (job.found()) {
            JscEvents.awardHost(machine, JscEvents.FOUND_SYSTEM, "");
        }
        /*
         * The files are on the disk, but the machine is still running the installer until it restarts:
         * remember that, so the monitor comes back to the reboot prompt rather than to the system.
         */
        machine.setPendingInstallSlot(slot);
        if (flow == null) {
            tell(level, machine, at, job, system, Text.EMPTY);
            return;
        }
        name(machine, flow);
        desktop(machine, flow);
        services(machine, flow, slot, level);
        openBsdAnswers(machine, flow, slot);
        flow.goTo(InstallerPage.DONE);
        machine.markChanged();
        show(level, machine, at, flow);
    }

    /**
     * The name the installer asked for becomes the machine's description, and, made a hostname, the name its network
     * knows it by, as a real installer's "computer name" is the hostname ("Steve's desk" is {@code steve-s-desk}). It
     * is given to the machine and not only to the new system: a machine that already had a name would otherwise give
     * its old one back to the system the moment the disk is read, and what the player typed would be lost.
     */
    private static void name(final IOsHost machine, final InstallerFlow flow) {
        if (!flow.computerName().isBlank()) {
            machine.setCustomName(flow.computerName());
            if (machine.console() != null) {
                machine.console().setChosenHostname(Hostnames.normalize(flow.computerName()));
            }
        }
    }

    /** A desktop chosen from the Mirror is installed with the system, which is what its own step paid for. */
    private static void desktop(final IOsHost machine, final InstallerFlow flow) {
        final InstallerFlow.Desktop chosen = flow.desktop();
        if (chosen != null && machine.console() != null) {
            machine.console().install(chosen.id());
        }
    }

    /**
     * bsdinstall's own answers become the system's own state: the services page's two switches, and the ports
     * tree when the component was ticked, laid full from what the Mirror serves when it is the one being used, or
     * empty and ready for the first {@code portsnap fetch} to fill otherwise.
     *
     * <p>Every other guided installer leaves both alone: {@code cron} stays on and {@code config remote} keeps
     * whichever default that system already ships with, since only bsdinstall's services page ever asks.
     */
    private static void services(final IOsHost machine, final InstallerFlow flow, final int slot,
                                 final ServerLevel level) {
        if (flow.style() != InstallerStyle.BSD_INSTALL) {
            return;
        }
        if (machine.console() != null) {
            machine.console().settings().setCronEnabled(flow.cronEnabled());
            machine.console().settings().setRemoteAllowed(flow.sshdEnabled());
        }
        if (flow.portsSelected()) {
            final int target = slot >= 0 ? slot : machine.defaultInstallSlot();
            final ItemStack disk = target >= 0 && target < machine.diskSlots()
                    ? machine.diskInSlot(target) : ItemStack.EMPTY;
            if (!disk.isEmpty()) {
                if (flow.useMirror() && flow.mirrorAnswers()) {
                    PortsService.layFullTree(disk, FilesystemKind.HIERARCHICAL, level);
                } else {
                    PortsService.layEmptyTree(disk, FilesystemKind.HIERARCHICAL);
                }
            }
        }
    }

    /**
     * OpenBSD's installer answers become the system's own state: sshd switched on or off, xenodm starting the desktop
     * at boot or not, and the sets left out, which keep their room off the disk and take their commands with them.
     */
    private static void openBsdAnswers(final IOsHost machine, final InstallerFlow flow, final int slot) {
        if (flow.style() != InstallerStyle.OPENBSD) {
            return;
        }
        final int leftOut = flow.options() & OpenBsdInstall.SETS_LEFT_OUT;
        if (machine.console() != null) {
            machine.console().settings().setRemoteAllowed(flow.sshdEnabled());
            machine.console().settings().setXenodmEnabled(flow.has(InstallerFlow.XENODM));
            machine.console().settings().setSetsLeftOut(leftOut);
            // A release written afresh is the release as it shipped, before any of its patches.
            machine.console().settings().setPatchesInstalled(0);
        }
        final int target = slot >= 0 ? slot : machine.defaultInstallSlot();
        final ItemStack disk = target >= 0 && target < machine.diskSlots()
                ? machine.diskInSlot(target) : ItemStack.EMPTY;
        final OsDef system = OsRegistry.getOs(ResourceLocation.tryParse(flow.systemId()));
        if (!disk.isEmpty() && system != null) {
            OsDisks.keepOff(disk, system.id(), OpenBsdInstall.savedMb(leftOut, system.footprintMb()));
        }
    }

    /*
     * Whether the copy reads a drive on a cable that stands in a part of the world that is not loaded: nobody can have
     * touched it, so the copy waits where it is until the drive can be read again. A drive on the machine's own front
     * is wherever the machine is.
     */
    private static boolean readerAway(final ServerLevel level, final OsInstallJob job) {
        return job.hasReader() && job.volume().bay() >= MediaVolume.MEDIUM
                && !Loaded.at(level, BlockPos.of(job.volume().readerPos()));
    }

    /**
     * Whether what was being read has left the drive it was in: taken out, or swapped for another of the system's
     * disks than the one the copy is reading.
     */
    private static boolean mediumGone(final IOsHost machine, final ServerLevel level, final OsInstallJob job,
                                      @Nullable final InstallerFlow flow) {
        if (!job.hasReader()) {
            return false;
        }
        final IMediaDrive drive = MachineMedia.of(machine, level).find(job.volume());
        return drive == null || !drive.installs(MediaKind.OS_INSTALL)
                || !drive.payload().toString().equals(job.osId())
                || flow != null && MediaItem.part(drive.medium()) != flow.disk();
    }

    /**
     * A page asking for the next disk: the one already read is put out of the slot to whoever is at the machine, and
     * the copy goes on once the disk asked for is in. With nobody there the disk waits in the drive for a hand.
     */
    private static void waitForDisk(final IOsHost machine, final ServerLevel level, final IHostAddress at,
                                     final OsInstallJob job, final InstallerFlow flow) {
        // A system the network brings has every disk at once: there is nothing to swap, so the copy goes on.
        if (!job.hasReader()) {
            flow.diskInserted();
            machine.markUnsaved();
            show(level, machine, at, flow);
            return;
        }
        final IMediaDrive drive = MachineMedia.of(machine, level).find(job.volume());
        if (drive == null || !drive.installs(MediaKind.OS_INSTALL)
                || !drive.payload().toString().equals(job.osId())) {
            return;
        }
        final int part = MediaItem.part(drive.medium());
        if (part == flow.disk()) {
            flow.diskInserted();
            machine.markUnsaved();
            show(level, machine, at, flow);
        } else if (part < flow.disk()) {
            ScreenSessions.firstWatcher(level, at).ifPresent(player -> drive.eject(level, player));
        }
    }

    /** Puts every player watching this machine on the installer's page, wherever it has got to. */
    public static void show(final ServerLevel level, final IOsHost machine, final IHostAddress at,
                            final InstallerFlow flow) {
        if (!machine.onScreen()) {
            /*
             * Every machine in a rack shares the rack's position and its monitor shows one of them at a time,
             * so a page for one of them must not land in front of somebody looking at another. The work goes
             * on regardless; whoever switches to this one is put where it has got to.
             */
            return;
        }
        final OsInstallJob job = machine.installing();
        ScreenSessions.eachWatcher(level, at, (player, monitor) -> {
            PacketDistributor.sendToPlayer(player, pageOf(at, monitor, flow, job));
            MonitorBlock.openSession(player, level, monitor, at, machine,
                    MonitorSessionMenu.Phase.INSTALLER);
        });
    }

    /**
     * The installer's page as the machine at {@code at} holds it, with what its copy has done; {@code job} is null once
     * the copy is over. While it runs, the copy says what it reads, which follows its drive when a structure moves it.
     */
    public static OpenInstallerPayload pageOf(final IHostAddress at, final IHostAddress monitor,
                                              final InstallerFlow flow, @Nullable final OsInstallJob job) {
        if (job != null) {
            flow.readFrom(job.volume());
        }
        return OpenInstallerPayload.of(at, monitor, flow,
                job == null ? flow.ticksTotal() : job.ticksTotal() - job.ticksLeft());
    }

    /**
     * The disk a copy is going onto, as the installer's last page names it: by its slot, or as the machine's
     * default one when none was chosen.
     */
    public static Text targetLabel(final int slot) {
        return slot < 0 ? DEFAULT_DISK.text() : DISK_SLOT.with(slot);
    }

    /** Puts every player watching this machine on the installer's last beat, finished or refused. */
    private static void tell(final ServerLevel level, final IOsHost machine, final IHostAddress at,
                             final OsInstallJob job, @Nullable final OsDef system, final Text failure) {
        if (!machine.onScreen()) {
            return;
        }
        final Era era = machine.displayEra();
        final int kind = FirmwareKind.forEra(era != null ? era : HardwareEra.STANDARD).id();
        final String name = system != null ? system.displayName() : job.osId();
        final Text target = targetLabel(job.targetSlot());
        ScreenSessions.eachWatcher(level, at, (player, monitor) -> {
            PacketDistributor.sendToPlayer(player, new OpenInstallDonePayload(at, monitor, kind, name, target,
                    failure.isEmpty() ? job.targetSlot() : -1, failure));
            MonitorBlock.openSession(player, level, monitor, at, machine,
                    MonitorSessionMenu.Phase.INSTALL_PROGRESS);
        });
    }
}
