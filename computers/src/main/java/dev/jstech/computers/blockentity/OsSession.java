/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.hardware.X86Level;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.FirmwareSettings;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.LiveOverlay;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.computers.os.boot.BootPartitions;
import dev.jstech.computers.os.boot.SystemWelcome;
import dev.jstech.computers.os.boot.VerifiedBoot;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.InstallerProjection;
import dev.jstech.computers.os.media.LiveMedium;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.computers.os.nix.NixInstall;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.rescue.RescueStick;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The system a computer is running and the session it is running it in: which disk it boots, which
 * system is on that disk, which desktop this session came up in, and which windows are open on it.
 *
 * <p>The session lives on the machine rather than in any client, so whoever opens the monitor next
 * finds what the last person left, and it survives the game being closed.
 */
final class OsSession {

    private final AbstractComputerBlockEntity machine;
    /*
     * The windows open on this machine's desktop. Kept here, not in the client, so they belong to the
     * machine: whoever opens the monitor next sees them, and they survive the game being closed.
     */
    private final List<OpenWindow> openWindows = new ArrayList<>();
    /* Which of the desktop's workspaces is up. It belongs with the windows it sorts and goes when they do. */
    private int desktopWorkspace;
    /*
     * A guided installer that finished writing the system but has not rebooted yet. Persisted: the
     * machine is still in the installer after a reload, the same way it keeps its booted desktop.
     */
    private int pendingInstall = IOsHost.NO_PENDING_INSTALL;
    /*
     * A system being copied onto a disk right now. Persisted: the copy belongs to the machine, so it carries on
     * where it was after a reload, and closing the monitor is not what decides whether it happened.
     */
    @Nullable
    private OsInstallJob installing;
    /*
     * The installer the machine is in: which page it is on and what has been answered. Persisted with the copy
     * it belongs to, so leaving the monitor and coming back finds the same page with the same answers.
     */
    @Nullable
    private InstallerFlow installer;
    /*
     * The answers read back from the save, waiting for a level to build the installer from. A machine is loaded
     * before it has one, and the list of disks and of desktops has to be read off the world.
     */
    @Nullable
    private CompoundTag installerMemo;
    /*
     * The desktop this session booted into. Held apart from what is on disk so that installing or
     * removing a desktop package takes effect on the next boot, not the next time the monitor is opened.
     */
    @Nullable
    private ResourceLocation bootedDesktop;
    /* The firmware's preferred boot disk slot (-1 = the first disk with a system). Persisted, so dual boot sticks. */
    private int bootDisk = -1;
    /* What a maker's firmware keeps of the machine besides that. */
    private FirmwareSettings firmwareSettings = FirmwareSettings.NEW;
    /*
     * A disk picked from the one-time boot menu, for this boot and no other. Deliberately not persisted and
     * dropped with the session: "this boot only" means exactly that, and the order saved in setup is untouched.
     */
    private int bootOnce = -1;
    /*
     * And which system on that disk, for a disk carrying several. "This boot only" means this system this time;
     * the one the disk boots by default is written on the disk and is not touched by choosing here.
     */
    @Nullable
    private ResourceLocation bootOnceOs;
    /* And which partition of that disk the system is on, 0 for whatever the disk has open. */
    private int bootOncePartition;
    /*
     * The disk in memory a live medium's desktop runs off (Linux Mint's), which the machine boots instead of any of
     * its own while the session lasts; empty for none. Persisted with the session, since a world closed and opened
     * again is the machine still running; dropped with it at a restart or a power cut, as a live session is.
     */
    private ItemStack liveDisk = ItemStack.EMPTY;
    /*
     * The system whose live desktop the next start brings up, asked for from the setup's boot from a medium; null
     * for none. Kept across the restart it asks for, which is the point of it, and taken when the start settles it.
     */
    @Nullable
    private ResourceLocation liveRequested;
    /* Whether that live desktop is to come over the network from the Mirror rather than off a medium. */
    private boolean liveRequestedOverNetwork;
    /* Whether the live desktop running came over the network, so its installer copies from the Mirror. */
    private boolean liveOverNetwork;
    /* The system the live desktop running is, whose medium has to stay in its drive while it runs. */
    @Nullable
    private ResourceLocation liveSystem;

    OsSession(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
    }

    /** Whether the machine is running a live desktop off a disk in its memory. */
    boolean liveSession() {
        return !this.liveDisk.isEmpty();
    }

    /** Asks for the live desktop of that system at the next start, off its medium or over the network. */
    void requestLive(final ResourceLocation systemId, final boolean overNetwork) {
        this.liveRequested = systemId;
        this.liveRequestedOverNetwork = overNetwork;
        this.machine.setChanged();
    }

    /** Whether the live desktop running came over the network rather than off a medium in a drive. */
    boolean liveOverNetwork() {
        return this.liveOverNetwork;
    }

    /** At the end of the self-test: the live desktop asked for comes up, and none was running any more. */
    void settleLive() {
        final ResourceLocation asked = this.liveRequested;
        this.liveRequested = null;
        final OsDef system = asked == null ? null : OsRegistry.getOs(asked);
        final Era era = this.machine.installedEra();
        this.liveDisk = system == null || era == null ? ItemStack.EMPTY : LiveOverlay.build(system, era);
        this.liveOverNetwork = !this.liveDisk.isEmpty() && this.liveRequestedOverNetwork;
        this.liveSystem = this.liveDisk.isEmpty() ? null : asked;
        this.liveRequestedOverNetwork = false;
        this.machine.setChanged();
    }

    /**
     * A live system off a medium has its root on that medium: pulled out while it runs, the system loses it as a real
     * one does and goes down on its page, needing a restart, and a copy under way is left unfinished, its disk not
     * starting. One that came over the network has nothing in a drive to lose.
     */
    void checkLiveMedium(final ServerLevel level) {
        if (this.liveDisk.isEmpty() || this.liveOverNetwork || this.liveSystem == null) {
            return;
        }
        for (final IMediaDrive drive : MachineMedia.of(this.machine, level).drives()) {
            final ItemStack medium = drive.medium();
            if (!medium.isEmpty() && InstallerProjection.facts(medium)
                    .map(f -> f.idPath().equals(this.liveSystem.getPath())).orElse(false)) {
                return;
            }
        }
        final OsDef system = OsRegistry.getOs(this.liveSystem);
        final String name = system == null ? this.liveSystem.getPath() : system.displayName();
        if (this.machine.crash(CrashCause.HARDWARE, CrashPages.Moment.hardware(name))) {
            this.installing = null;
            this.machine.setChanged();
        }
    }

    int pendingInstallSlot() {
        return this.pendingInstall;
    }

    void setPendingInstallSlot(final int slot) {
        this.pendingInstall = slot;
        this.machine.setChanged();
    }

    /** The system being copied onto a disk right now, or nothing. */
    @Nullable
    OsInstallJob installing() {
        return this.installing;
    }

    /** Starts, replaces or ends the copy this machine is doing. */
    void setInstalling(@Nullable final OsInstallJob job) {
        this.installing = job;
        this.machine.setChanged();
    }

    /**
     * The installer this machine is in, or nothing.
     *
     * <p>Built back from the answers the first time it is asked for after a reload, since the disks and the
     * desktops it offers are read off the world and the machine is loaded before it can reach one.
     */
    @Nullable
    InstallerFlow installer() {
        if (this.installer == null && this.installerMemo != null
                && this.machine.getLevel() instanceof ServerLevel level) {
            final CompoundTag memo = this.installerMemo;
            this.installerMemo = null;
            final OsDef system = OsRegistry.getOs(ResourceLocation.tryParse(memo.getString("Os")));
            if (system != null) {
                this.installer = Installers.restored(this.machine, level, system, memo);
                Installers.restorePlacement(memo, this.installer);
            }
        }
        return this.installer;
    }

    /** Puts the machine in an installer, or takes it out of one. */
    void setInstaller(@Nullable final InstallerFlow flow) {
        this.installer = flow;
        this.installerMemo = null;
        this.machine.setChanged();
    }

    @Nullable
    ResourceLocation bootedDesktopId() {
        return this.bootedDesktop;
    }

    void setBootedDesktopId(@Nullable final ResourceLocation id) {
        this.bootedDesktop = id;
        this.machine.setChanged();
    }

    List<OpenWindow> openWindows() {
        return List.copyOf(this.openWindows);
    }

    void setOpenWindows(final List<OpenWindow> windows) {
        this.openWindows.clear();
        for (final OpenWindow window : windows) {
            if (this.openWindows.size() >= OpenWindow.MAX) {
                break;
            }
            this.openWindows.add(window);
        }
        this.machine.setChanged();
    }

    int desktopWorkspace() {
        return this.desktopWorkspace;
    }

    void setDesktopWorkspace(final int workspace) {
        this.desktopWorkspace = WorkspaceSet.clampIndex(workspace);
        this.machine.setChanged();
    }

    /** What a cold start and a power cut leave of the session: no desktop, and no installer waiting. */
    void drop() {
        this.openWindows.clear();
        this.desktopWorkspace = 0;
        this.pendingInstall = IOsHost.NO_PENDING_INSTALL;
        // A copy dies with the power, as it would on any machine, and nothing of it reaches the disk.
        this.installing = null;
        this.installer = null;
        this.installerMemo = null;
        // "This boot only" ends with the boot it was for.
        this.bootOnce = -1;
        this.bootOnceOs = null;
        this.bootOncePartition = 0;
        // A live session lives in the machine's memory, which the stop empties.
        this.liveDisk = ItemStack.EMPTY;
        this.liveOverNetwork = false;
        this.liveSystem = null;
    }

    /**
     * The disk this machine boots from: the live session's in memory while one runs, else the one chosen in the
     * firmware's boot order when it holds a system, otherwise the first disk that has one, so a computer with two
     * installed systems dual-boots by choice.
     */
    ItemStack systemDisk() {
        if (!this.liveDisk.isEmpty()) {
            return this.liveDisk;
        }
        final int from = this.bootOnce >= 0 ? this.bootOnce : this.bootDisk;
        return OsDisks.systemDisk(diskCount(), this::diskInSlot, from);
    }

    /** The slot the machine boots from, or -1 when nothing in it carries a system or it runs off its memory. */
    int systemDiskSlot() {
        if (!this.liveDisk.isEmpty()) {
            return -1;
        }
        final int from = this.bootOnce >= 0 ? this.bootOnce : this.bootDisk;
        return OsDisks.systemDiskSlot(diskCount(), this::diskInSlot, from);
    }

    /** What the system this machine boots remembers about being greeted. */
    SystemWelcome welcome() {
        final int slot = this.systemDiskSlot();
        return slot < 0 ? SystemWelcome.UNSEEN
                : OsDisks.welcomeOn(this.diskInSlot(slot));
    }

    /**
     * Writes that back onto the disk, against the system it belongs to.
     *
     * <p>Against that system and not against the disk: a disk carrying two systems remembers having met each of
     * them on its own, so installing a second one beside the first does not have it arrive already greeted.
     */
    void setWelcome(final SystemWelcome welcome) {
        final int slot = this.systemDiskSlot();
        if (slot < 0) {
            return;
        }
        final ItemStack disk = this.diskInSlot(slot);
        this.putDisk(OsDisks.remembering(disk, this.installedOsId(), welcome), slot);
    }

    /** Boots that system on that disk for this boot only, leaving what the disk boots by default alone. */
    void setBootOnce(final int slot, @Nullable final ResourceLocation osId) {
        setBootOnce(slot, 0, osId);
    }

    /**
     * Boots that system on partition {@code partition} of that disk for this boot only (0 for whatever the disk has
     * open): the disk opens that partition now, so the system on it is what the machine runs, and the next start
     * opens the one the disk starts by itself again.
     */
    void setBootOnce(final int slot, final int partition, @Nullable final ResourceLocation osId) {
        this.bootOnce = slot;
        this.bootOnceOs = osId;
        this.bootOncePartition = partition;
        if (partition > 0 && slot >= 0 && slot < diskCount()) {
            // The system now open keeps what its console holds: written back before its partition is put away.
            this.machine.setChanged();
            OsDisks.keepStart(diskInSlot(slot));
            DiskPartitions.open(diskInSlot(slot), partition);
            this.machine.setChanged();
        }
    }

    /**
     * Each disk opens the partition it starts as the self-test ends, and each partition starts as its file system does
     * ({@link BootPartitions}). A disk chosen for this boot only keeps the partition chosen.
     */
    void openBootPartitions() {
        BootPartitions.open(this.machine, this.bootOncePartition > 0 ? this.bootOnce : BootPartitions.NONE_CHOSEN);
    }

    /** The disk slot the firmware boots first, or -1 for "the first disk with a system". */
    int bootDiskSlot() {
        return this.bootDisk;
    }

    void setBootDiskSlot(final int slot) {
        this.bootDisk = slot;
        this.machine.setChanged();
        this.machine.markBuildDirty();
    }

    /** What the machine's firmware keeps besides that order. */
    FirmwareSettings firmwareSettings() {
        return this.firmwareSettings;
    }

    void setFirmwareSettings(final FirmwareSettings settings) {
        this.firmwareSettings = settings;
        this.machine.setChanged();
    }

    /**
     * The desktop environment this computer boots into: the system's bundled one (the Frames editions), else
     * the first desktop-environment package installed on it (a Linux distribution after {@code apt install
     * gnome}), else null for a terminal-only or network system.
     */
    ResourceLocation installedDesktopId() {
        return OsDisks.installedDesktopId(installedOs(), this.machine.console());
    }

    /** The operating space this computer draws with, or null when it has none and comes up at its prompt. */
    ResourceLocation installedSpaceId() {
        return OsDisks.installedSpaceId(installedOs(), this.machine.console());
    }

    boolean hasOs() {
        return !systemDisk().isEmpty();
    }

    /**
     * The stacks in this computer's disk slots, in slot order. Entries may be empty or hold non-disk items;
     * callers filter as needed (the "This PC" disk listing reads it).
     */
    List<ItemStack> diskStacks() {
        final int count = diskCount();
        final List<ItemStack> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(diskInSlot(i));
        }
        return out;
    }

    /**
     * The disk stack in that 0-based disk slot, or EMPTY when the slot is out of range: the layout's disk slots, and
     * after them the bays of the case's front a disk slides into.
     */
    ItemStack diskInSlot(final int slot) {
        final int inside = this.machine.layout().diskCount();
        if (slot < 0 || slot >= diskCount()) {
            return ItemStack.EMPTY;
        }
        return slot < inside ? this.machine.getHardware().getStackInSlot(this.machine.layout().diskStart() + slot)
                : this.machine.frontDisk(slot - inside);
    }

    /**
     * The system this machine boots, or null when no bootable disk is installed.
     *
     * <p>What the boot manager was told this time, when it was told anything, and otherwise what the disk boots
     * by default. A disk carries several systems now, so which of them is running is a question with an answer
     * that is not simply "the disk".
     */
    @Nullable
    ResourceLocation installedOsId() {
        final ItemStack disk = systemDisk();
        if (this.bootOnceOs != null && OsDisks.systemsOn(disk).has(this.bootOnceOs)) {
            return this.bootOnceOs;
        }
        return OsDisks.systemOn(disk);
    }

    /** The system on the boot disk, or null when there is no bootable disk or the registry has no entry. */
    @Nullable
    OsDef installedOs() {
        final ResourceLocation osId = installedOsId();
        return osId != null ? OsRegistry.getOs(osId) : null;
    }

    /**
     * What the installed system takes on its disk, in item-equivalents, or zero when there is none. It is
     * subtracted from the usable capacity, so the system competes for space with stored data.
     */
    long reservedByOs() {
        // One lookup of the system disk serves both the system and the era the system sits on.
        final ItemStack disk = systemDisk();
        /*
         * Every system on the disk, not only the one running: they are all really on it, and each takes its own
         * room away from what the disk can store.
         */
        long reserved = 0L;
        for (final ResourceLocation osId : OsDisks.systemsOn(disk).ids()) {
            final OsDef os = OsRegistry.getOs(osId);
            if (os != null) {
                reserved += OsDisks.footprintItemsOn(disk, os, diskEra(disk))
                        + OsDisks.programItemsOn(disk, osId, diskEra(disk));
            }
        }
        return reserved;
    }

    /**
     * Free weight in mB-equivalents on the system disk for a player's files: the disk's capacity less the
     * items stored, the files already there and the system's own footprint. Zero when no system disk is in.
     */
    long systemDiskFreeWeight() {
        return OsDisks.systemDiskFreeWeight(systemDisk());
    }

    /**
     * Free space on the system disk in real MB, for the program-install footprint gate: the free
     * mB-equivalent weight at what an item costs on that disk's era.
     */
    long systemDiskFreeMb() {
        final ItemStack disk = systemDisk();
        return OsDisks.systemDiskFreeWeight(disk) * EraStorage.mbPerItem(diskEra(disk)) / StorageKey.MB_EQ_PER_ITEM;
    }

    /** Whether that system could go on that disk, asked before a copy starts rather than after it ends. */
    boolean canTakeOs(final ResourceLocation osId, final int preferredSlot) {
        return OsDisks.roomFor(diskCount(), this::diskInSlot, osId, preferredSlot);
    }

    /**
     * Installs {@code osId} onto disk slot {@code preferredSlot}, or (-1) onto the default target: a slot
     * already carrying this system (so a re-install is idempotent), else the first disk without one, else the
     * first disk. False when the system is unknown, built for another processor, no disk is present, or the
     * footprint does not fit.
     */
    boolean installOs(final ResourceLocation osId, final int preferredSlot) {
        // Every path into a machine's disks comes through here, so a system its processor cannot run stops here.
        final OsDef system = OsRegistry.getOs(osId);
        if (system != null && !this.machine.runsSystem(system)) {
            return false;
        }
        /*
         * Writing back through setStackInSlot makes onContentsChanged fire (setChanged + build
         * invalidation); the block update then pushes the new disk state to watching clients.
         */
        final boolean installed = OsDisks.installOs(
                diskCount(), this::diskInSlot, this::putDisk, osId, preferredSlot);
        if (installed) {
            // A system whose packages come in levels takes this processor's, which an older one refuses at its start.
            final ComputerBuild build = this.machine.currentBuild();
            final X86Level level = build == null || build.cpus().isEmpty() ? null : X86Level.of(build.cpus().get(0));
            if (level != null && X86Level.levelled(osId.toString())) {
                OsDisks.writeSystemFile(diskCount(), this::diskInSlot, this::putDisk, osId, X86Level.CONFIG_PATH,
                        level.config());
            }
            // NixOS lays down the files the machine is declared in, and its first generation, built from them.
            if (system != null && NixGenerations.keepsGenerations(osId.toString())) {
                NixInstall.files(this.machine, system, this.machine.getLevel()).forEach((path, text) ->
                        OsDisks.writeSystemFile(diskCount(), this::diskInSlot, this::putDisk, osId, path, text));
            }
            /*
             * A network system arrives with its interface on, which is the one install that also puts a
             * package down. Here rather than in whichever screen asked, because every path into a machine's
             * disks comes through this one.
             *
             * After the write and not before: the console is read off whichever disk stack is current, and
             * the install has just replaced that stack. Asking for it now reads the new one; setChanged then
             * writes what was added back onto it, which the disk's own write has already been and gone for.
             */
            if (OsDisks.installBundledSpace(OsRegistry.getOs(osId), this.machine.console())) {
                this.machine.setChanged();
            }
            tellClients();
        }
        return installed;
    }

    /**
     * Whether the session on screen still stands: an installer running from live medium needs that medium to
     * still be in a linked drive, and anything else needs a system on the boot disk.
     */
    boolean validateOsSession() {
        // The Rescue Stick stands whatever is on the disks: it was started to mend them.
        if (this.machine.console() != null && this.machine.console().rescue()) {
            return true;
        }
        final LiveInstallState live = liveInstall();
        if (live != null && LiveMedium.holding(this.machine.getLevel(), this.machine,
                live) != LiveMedium.Answer.GONE) {
            /*
             * Asked, never acted on. This is a predicate: it is called by the network gate on every payload
             * a screen sends and by the container on every tick, and one that threw the session away on a
             * reading it took for itself would throw it away the first time a drive was a tick late to load.
             * Ending the session is the machine's own business, once a tick, in settleLiveInstall.
             */
            return true;
        }
        return installedOsId() != null;
    }

    /**
     * Ends a live session whose medium has really been taken out, which only the machine itself does.
     *
     * <p>Only on a certain answer: a drive nobody can see is not a drive that is empty. The machine tells
     * the player rather than going quiet, because a terminal that stops answering with nothing on the
     * screen to say why is the worst thing a machine in this mod can do.
     */
    boolean settleLiveInstall() {
        final ComputerConsoleState console = this.machine.console();
        // The Rescue Stick ends as a live medium does when it is taken out, unless its system was copied into memory.
        if (console != null && console.rescue() && !console.rescueInMemory()
                && RescueStick.present(this.machine.getLevel(), this.machine) == LiveMedium.Answer.GONE) {
            console.endRescue();
            this.machine.setChanged();
            return true;
        }
        final LiveInstallState live = liveInstall();
        if (live == null) {
            return false;
        }
        if (LiveMedium.holding(this.machine.getLevel(), this.machine, live)
                != LiveMedium.Answer.GONE) {
            return false;
        }
        this.machine.console().clearLiveInstall();
        this.machine.setChanged();
        return true;
    }

    /** The live installation this machine is running, or nothing when it is not running one. */
    @Nullable
    private LiveInstallState liveInstall() {
        final ComputerConsoleState console = this.machine.console();
        return console == null ? null : console.liveInstall();
    }

    /**
     * Formats that disk slot: erases the installed system, every file, the item storage and the privacy split
     * on it, leaving a blank disk. The boot-order pointer is cleared when it pointed there. Whether a disk was
     * actually formatted comes back.
     */
    boolean formatDisk(final int slot) {
        /*
         * The console in memory belongs to the disk the machine runs from. It is taken before the format because
         * afterwards the running disk is a different stack, or another system's disk, and asking for the console
         * then would hand back that one and wipe the wrong software.
         */
        final boolean runningDisk = slot >= 0 && !diskInSlot(slot).isEmpty() && diskInSlot(slot) == systemDisk();
        final ComputerConsoleState runningConsole = runningDisk ? this.machine.console() : null;
        // A disk of a software array leaves it as it is formatted, and the array goes on from the other one.
        if (slot >= 0) {
            MdArrays.diskLeaves(this.machine, diskInSlot(slot), ItemStack.EMPTY);
        }
        // Write back through the handler so onContentsChanged fires (setChanged + build invalidation).
        final OsDisks.FormatResult result = OsDisks.formatDisk(
                diskCount(), this::diskInSlot, this::putDisk, slot);
        if (!result.formatted()) {
            return false;
        }
        if (this.bootDisk == slot) {
            this.bootDisk = -1;
        }
        // Only the system the machine starts from takes its software with it: another disk's system is just erased.
        if (result == OsDisks.FormatResult.ERASED_SYSTEM && runningDisk) {
            if (runningConsole != null) {
                runningConsole.wipeSoftware();
            }
            this.machine.onSystemErased();
        }
        this.machine.setChanged();
        return true;
    }

    /**
     * ChromoOS's Powerwash (computers/docs/design/operating-systems.md): the files, the installed programs and the
     * settings of the partition the machine runs from go, and the system is laid down there again as new, with what it
     * ships. The items stored on the disk stay, since they are no file of anybody's. Nothing is done from a live
     * session, during an install, or on a partition another system shares, whose files these would be too.
     */
    boolean powerwash() {
        final OsDef system = this.machine.installedOs();
        final int slot = this.systemDiskSlot();
        if (!VerifiedBoot.guards(system) || slot < 0 || this.installing != null || this.installer() != null
                || OsDisks.systemsOn(this.diskInSlot(slot)).count() > 1) {
            return false;
        }
        final ItemStack disk = this.diskInSlot(slot);
        final ComputerConsoleState console = this.machine.console();
        this.openWindows.clear();
        this.desktopWorkspace = 0;
        DiskFiles.clear(disk);
        if (console != null) {
            console.clear();
        }
        // The install reads the console off the disk to add what the system ships, so the old one leaves it first.
        disk.remove(ComputingComponents.DISK_CONSOLE.get());
        this.machine.onSystemErased();
        return this.installOs(system.id(), slot);
    }

    /**
     * The disk slot the firmware installs onto by default: the first disk without a system, so a second
     * system lands beside the first for dual boot, else the first disk; -1 when no disk is installed.
     */
    int defaultInstallSlot() {
        return OsDisks.defaultInstallSlot(diskCount(), this::diskInSlot);
    }

    /** Takes the system off the boot disk. Nothing at all when no bootable disk is installed. */
    void uninstallOs() {
        for (int i = 0; i < diskCount(); i++) {
            final ItemStack stack = diskInSlot(i);
            if (!DriveVolumes.isDisk(stack) || OsDisks.systemOn(stack) == null) {
                continue;
            }
            /*
             * Clear the component whether or not the system's id is still registered: if an addon system was
             * installed and the addon later removed, the id is unknown but the player must still be able to
             * uninstall it, rather than pull the disk physically and risk losing the files on it.
             */
            final ItemStack updated = stack.copy();
            updated.remove(ComputingComponents.DISK_SYSTEMS.get());
            putDisk(updated, i);
            tellClients();
            return;
        }
    }

    void save(final CompoundTag tag, final HolderLookup.Provider registries) {
        if (this.bootDisk >= 0) {
            tag.putInt("BootDisk", this.bootDisk);
        }
        this.firmwareSettings.save(tag);
        if (!this.liveDisk.isEmpty()) {
            tag.put("LiveDisk", this.liveDisk.save(registries));
        }
        if (this.liveSystem != null) {
            tag.putString("LiveSystem", this.liveSystem.toString());
        }
        if (this.liveRequested != null) {
            tag.putString("LiveRequested", this.liveRequested.toString());
        }
        if (this.liveRequestedOverNetwork) {
            tag.putBoolean("LiveRequestedOverNetwork", true);
        }
        if (this.liveOverNetwork) {
            tag.putBoolean("LiveOverNetwork", true);
        }
        /*
         * The running session survives a reload, exactly like the POST flag: a machine that was left up
         * with a desktop on screen must come back to that desktop, not fall to a shell.
         */
        if (this.bootedDesktop != null) {
            tag.putString("BootedDesktop", this.bootedDesktop.toString());
        }
        if (!this.openWindows.isEmpty()) {
            tag.put("OpenWindows", OpenWindow.saveAll(this.openWindows));
        }
        if (this.desktopWorkspace != 0) {
            tag.putInt("DesktopWorkspace", this.desktopWorkspace);
        }
        if (this.pendingInstall != IOsHost.NO_PENDING_INSTALL) {
            tag.putInt("PendingInstall", this.pendingInstall);
        }
        if (this.installing != null) {
            final CompoundTag copying = new CompoundTag();
            copying.putString("Os", this.installing.osId());
            copying.putInt("Slot", this.installing.targetSlot());
            copying.putLong("Reader", this.installing.readerPos());
            if (this.installing.readerBay() != MediaVolume.MEDIUM) {
                copying.putInt("ReaderBay", this.installing.readerBay());
            }
            copying.putInt("Total", this.installing.ticksTotal());
            copying.putInt("Left", this.installing.ticksLeft());
            if (this.installing.found()) {
                copying.putBoolean("Found", true);
            }
            if (this.installing.aimed()) {
                copying.putBoolean("Aimed", true);
            }
            tag.put("Installing", copying);
        }
        if (this.installer != null) {
            final CompoundTag pages = new CompoundTag();
            pages.putString("Os", this.installer.systemId());
            pages.putInt("Copy", this.installer.copyTicks());
            pages.putInt("Stage", this.installer.stageIndex());
            pages.putInt("Slot", this.installer.targetSlot());
            pages.putString("Name", this.installer.computerName());
            pages.putString("Desktop", this.installer.desktopId());
            pages.putInt("Erase", this.installer.eraseSlot());
            pages.putBoolean("Ports", this.installer.portsSelected());
            pages.putBoolean("UseMirror", this.installer.useMirror());
            pages.putBoolean("Cron", this.installer.cronEnabled());
            pages.putBoolean("Sshd", this.installer.sshdEnabled());
            pages.putInt("Options", this.installer.options());
            Installers.savePlacement(pages, this.installer);
            tag.put("Installer", pages);
        } else if (this.installerMemo != null) {
            // Saved again without ever being asked for: a machine unloaded before anybody looked at it.
            tag.put("Installer", this.installerMemo);
        }
    }

    void load(final CompoundTag tag, final HolderLookup.Provider registries) {
        this.bootDisk = tag.contains("BootDisk") ? tag.getInt("BootDisk") : -1;
        this.firmwareSettings = FirmwareSettings.load(tag);
        this.liveDisk = tag.contains("LiveDisk")
                ? ItemStack.parse(registries, tag.getCompound("LiveDisk")).orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        this.liveRequested = tag.contains("LiveRequested")
                ? ResourceLocation.tryParse(tag.getString("LiveRequested")) : null;
        this.liveRequestedOverNetwork = tag.getBoolean("LiveRequestedOverNetwork");
        this.liveOverNetwork = tag.getBoolean("LiveOverNetwork");
        this.liveSystem = tag.contains("LiveSystem") ? ResourceLocation.tryParse(tag.getString("LiveSystem")) : null;
        this.bootedDesktop = tag.contains("BootedDesktop")
                ? ResourceLocation.tryParse(tag.getString("BootedDesktop")) : null;
        this.openWindows.clear();
        this.openWindows.addAll(OpenWindow.loadAll(tag.getList("OpenWindows", Tag.TAG_COMPOUND)));
        this.desktopWorkspace = WorkspaceSet.clampIndex(tag.getInt("DesktopWorkspace"));
        this.pendingInstall = tag.contains("PendingInstall")
                ? tag.getInt("PendingInstall") : IOsHost.NO_PENDING_INSTALL;
        if (tag.contains("Installing")) {
            final CompoundTag copying = tag.getCompound("Installing");
            // A copy saved before a drive could stand on the computer's own front read a reader's medium.
            this.installing = new OsInstallJob(copying.getString("Os"), copying.getInt("Slot"),
                    copying.getLong("Reader"), copying.contains("ReaderBay") ? copying.getInt("ReaderBay")
                    : MediaVolume.MEDIUM, copying.getInt("Total"), copying.getInt("Left"));
            if (copying.getBoolean("Found")) {
                this.installing.markFound();
            }
            // One saved before a copy marked its disk marks it as it goes on.
            if (copying.getBoolean("Aimed")) {
                this.installing.aim();
            }
        } else {
            this.installing = null;
        }
        this.installer = null;
        this.installerMemo = tag.contains("Installer") ? tag.getCompound("Installer") : null;
    }

    /** Puts a disk stack back in its slot through the handler, so the machine hears the change. */
    private void putDisk(final ItemStack stack, final int slot) {
        final int inside = this.machine.layout().diskCount();
        if (slot < inside) {
            this.machine.getHardware().setStackInSlot(this.machine.layout().diskStart() + slot, stack);
        } else {
            this.machine.putFrontDisk(slot - inside, stack);
        }
    }

    /* The disk slots the system sees: the layout's, then the bays of the case's front a disk slides into. */
    /*
     * The disk slots the system reads, the same count its firmware and its slots show: a board that wires fewer disks
     * than the case holds leaves the case's other slots unread.
     */
    private int diskCount() {
        return this.machine.diskSlots();
    }

    /** The disks changed under the players watching this block, who are drawing what is in them. */
    private void tellClients() {
        this.machine.fields().syncToClients();
    }

    /** The era a disk was made for, which sets what an item and a system image cost on it; standard for none. */
    private static Era diskEra(final ItemStack disk) {
        final DiskSpec spec = HardwareRegistry.disk(disk);
        return spec != null ? spec.era() : HardwareEra.STANDARD;
    }
}
