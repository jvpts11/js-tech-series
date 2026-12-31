/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.boot.SystemWelcome;
import dev.jstech.computers.os.disk.DiskMarks;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.DiskSnapshots;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.PartitionScheme;
import dev.jstech.computers.os.disk.PartitionTable;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystem;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.IntFunction;
import java.util.function.ObjIntConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * The disk-set logic every OS-hosting machine shares: which disk boots, where an install lands,
 * whether a footprint fits, and what a format erases. Extracted so a desk computer (disks in its
 * hardware inventory) and a rack server (drives in the rack's front-panel bays) run the exact same
 * rules over different physical slots: the callers supply slot accessors, this class supplies the
 * behavior.
 */
public final class OsDisks {

    /** Answered by the slot search when a disk already carries the system and nothing has to be written. */
    private static final int ALREADY_THERE = -2;
    /* Where a partitioned disk says which partition it starts by itself. */
    private static final String BOOTS = "JscBoots";

    private OsDisks() {
    }

    /** The systems that disk carries; a disk nobody has installed anything onto carries none. */
    public static DiskSystems systemsOn(final ItemStack disk) {
        return disk.getOrDefault(ComputingComponents.DISK_SYSTEMS.get(), DiskSystems.NONE);
    }

    /**
     * The system that disk boots, or nothing when it carries none the machines know.
     *
     * <p>What almost every caller wants: a disk may carry several now, and the one it boots is the one that
     * answers for it everywhere a single system used to.
     */
    @Nullable
    public static ResourceLocation systemOn(final ItemStack disk) {
        final ResourceLocation osId = systemsOn(disk).boots();
        return osId != null && OsRegistry.getOs(osId) != null ? osId : null;
    }

    /** Whether the stack is a disk carrying at least one registered operating system. */
    public static boolean hasSystem(final ItemStack disk) {
        for (final ResourceLocation osId : systemsOn(disk).ids()) {
            if (OsRegistry.getOs(osId) != null) {
                return true;
            }
        }
        return false;
    }

    /** What the system that disk boots remembers about being greeted; a disk with no mark has met nobody. */
    public static SystemWelcome welcomeOn(final ItemStack disk) {
        return welcomeOn(disk, systemsOn(disk).boots());
    }

    /** What that system on that disk remembers about being greeted, since each of them remembers its own. */
    public static SystemWelcome welcomeOn(final ItemStack disk, @Nullable final ResourceLocation osId) {
        return systemsOn(disk).welcomeOf(osId);
    }

    /** The same disk with that system's mark written back onto it. */
    public static ItemStack remembering(final ItemStack disk, @Nullable final ResourceLocation osId,
                                        final SystemWelcome welcome) {
        final ItemStack updated = disk.copy();
        updated.set(ComputingComponents.DISK_SYSTEMS.get(), systemsOn(disk).remembering(osId, welcome));
        return updated;
    }

    /**
     * The slot the machine boots from, or {@code -1} when nothing on it carries a system.
     *
     * <p>The same search {@link #systemDisk} makes, answering where rather than what, for the callers that have
     * to write something back onto that disk.
     */
    public static int systemDiskSlot(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                     final int preferredSlot) {
        if (preferredSlot >= 0 && preferredSlot < diskCount) {
            final ItemStack preferred = diskInSlot.apply(preferredSlot);
            if (DriveVolumes.isDisk(preferred) && hasSystem(preferred)) {
                return preferredSlot;
            }
        }
        for (int i = 0; i < diskCount; i++) {
            final ItemStack stack = diskInSlot.apply(i);
            if (DriveVolumes.isDisk(stack) && hasSystem(stack)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * The disk that boots: the preferred slot when it holds a system, else the first disk with a
     * system, else EMPTY, so a machine with two installed OSes dual-boots by choice.
     */
    public static ItemStack systemDisk(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                       final int preferredSlot) {
        final int slot = systemDiskSlot(diskCount, diskInSlot, preferredSlot);
        return slot < 0 ? ItemStack.EMPTY : diskInSlot.apply(slot);
    }

    /**
     * The slot the firmware installs onto by default: the first disk without a system (a second OS
     * lands beside the first for dual boot), else the first disk; {@code -1} with no disk at all.
     */
    public static int defaultInstallSlot(final int diskCount, final IntFunction<ItemStack> diskInSlot) {
        int firstDisk = -1;
        for (int i = 0; i < diskCount; i++) {
            final ItemStack stack = diskInSlot.apply(i);
            if (!DriveVolumes.isDisk(stack)) {
                continue;
            }
            if (!hasSystem(stack)) {
                return i;
            }
            if (firstDisk == -1) {
                firstDisk = i;
            }
        }
        return firstDisk;
    }

    /**
     * Whether that system can go onto that disk at all: the same question {@link #installOs} answers on its way
     * to writing, asked on its own so a machine can refuse before it spends a minute copying rather than after.
     *
     * <p>A disk already carrying the system answers yes, since putting it there again is nothing to do.
     */
    public static boolean roomFor(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                  final ResourceLocation osId, final int preferredSlot) {
        final OsDef def = OsRegistry.getOs(osId);
        if (def == null) {
            return false;
        }
        final int targetSlot = targetFor(diskCount, diskInSlot, osId, preferredSlot);
        if (targetSlot == ALREADY_THERE) {
            return true;
        }
        if (targetSlot < 0) {
            return false;
        }
        final ItemStack disk = diskInSlot.apply(targetSlot);
        if (systemsOn(disk).has(osId)) {
            return true;
        }
        // A full list would drop the new entry off its end, leaving the install reported as done but not on the disk.
        if (systemsOn(disk).count() >= DiskSystems.MOST_SYSTEMS) {
            return false;
        }
        final DiskSpec target = HardwareRegistry.disk(disk);
        // The room left already accounts for the systems the disk carries, so a second one cannot overfill it.
        return target != null
                && def.footprintItemsOn(target.era()) * StorageKey.MB_EQ_PER_ITEM <= systemDiskFreeWeight(disk);
    }

    /**
     * The slot that system would go onto: the one asked for, and with none asked for ({@code -1}) a disk already
     * carrying it ({@link #ALREADY_THERE}), else the default target. {@code -1} when there is no disk there, or no disk
     * at all: a system asked onto one disk never lands on another because that one is gone.
     */
    private static int targetFor(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                 final ResourceLocation osId, final int preferredSlot) {
        if (preferredSlot >= 0) {
            return preferredSlot < diskCount && DriveVolumes.isDisk(diskInSlot.apply(preferredSlot))
                    ? preferredSlot : -1;
        }
        for (int i = 0; i < diskCount; i++) {
            final ItemStack stack = diskInSlot.apply(i);
            if (DriveVolumes.isDisk(stack) && systemsOn(stack).has(osId)) {
                return ALREADY_THERE;
            }
        }
        return defaultInstallSlot(diskCount, diskInSlot);
    }

    /**
     * Installs {@code osId} onto {@code preferredSlot}, or ({@code -1}) onto the default target: a
     * slot already carrying this OS (an idempotent re-install), else the first disk without a
     * system, else the first disk. The OS footprint must fit the chosen disk's free weight
     * (capacity − stored items − files). On success the stamped disk is written back through
     * {@code setDiskInSlot} so the owner's change hooks fire.
     */
    public static boolean installOs(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                    final ObjIntConsumer<ItemStack> setDiskInSlot,
                                    final ResourceLocation osId, final int preferredSlot) {
        final OsDef def = OsRegistry.getOs(osId);
        if (def == null) {
            return false;
        }
        if (!roomFor(diskCount, diskInSlot, osId, preferredSlot)) {
            return false;
        }
        final int targetSlot = targetFor(diskCount, diskInSlot, osId, preferredSlot);
        if (targetSlot == ALREADY_THERE) {
            /*
             * A disk already carries it, so there is nothing to add; what there may be is something to put
             * back. Installing over a system whose files have been deleted is how a wrecked machine is
             * repaired, and a repair that did nothing because the disk still remembered the system would be
             * no repair at all.
             */
            for (int slot = 0; slot < diskCount; slot++) {
                final ItemStack carrying = diskInSlot.apply(slot);
                if (systemsOn(carrying).has(osId)) {
                    final ItemStack repaired = carrying.copy();
                    restoreDeleted(repaired, def, true);
                    writeLoader(repaired, def);
                    setDiskInSlot.accept(repaired, slot);
                    break;
                }
            }
            return true;
        }
        final ItemStack disk = diskInSlot.apply(targetSlot);
        /*
         * Installed beside whatever the disk already carries rather than over it, and booting by default, which
         * is what a machine does the moment you finish installing something on it. A disk that carried a system
         * used to simply lose it here, with nothing anywhere saying so.
         */
        final ItemStack updated = disk.copy();
        updated.set(ComputingComponents.DISK_SYSTEMS.get(), systemsOn(disk).with(osId));
        /*
         * A graphical desktop OS lays down its edition's system folder skeleton on first install (Program Files,
         * Frames, My Documents on Frames 95, Users\Public\Desktop from Frames 7 on, ...) and the files it keeps at
         * the root of its disk, which on Frames 95 are the two it reads as it starts. Terminal/network OSes get
         * nothing.
         */
        final KernelDef kernel = OsRegistry.kernelOf(def);
        final List<String> systemDirs = SystemLayout.directoriesFor(def, kernel);
        final Map<String, String> rootFiles = SystemLayout.rootFilesFor(def, kernel);
        if (!systemDirs.isEmpty() || !rootFiles.isEmpty()) {
            FilesystemContents fs = DiskFiles.of(updated);
            for (final String d : systemDirs) {
                fs = fs.withDir(d);
            }
            for (final Map.Entry<String, String> file : new TreeMap<>(rootFiles).entrySet()) {
                // A root file a player changed since is theirs: a second install leaves it as it is.
                if (!fs.files().containsKey(file.getKey())) {
                    fs = fs.with(new StoredFile(file.getKey(), FileType.ofPath(file.getKey()), file.getValue()));
                }
            }
            DiskFiles.set(updated, fs);
        }
        restoreDeleted(updated, def, systemsOn(disk).has(osId));
        writeLoader(updated, def);
        shipPackages(updated, def);
        layPlayerFiles(updated, def);
        startBy(updated, DiskPartitions.table(updated).open());
        setDiskInSlot.accept(updated, targetSlot);
        return true;
    }

    /**
     * Writes a file of the system's own onto the disk that carries it, as its install lays it down: a setting the
     * install worked out for the machine it went on (CachyOS's package level), written over whatever was there.
     */
    public static void writeSystemFile(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                       final ObjIntConsumer<ItemStack> setDiskInSlot, final ResourceLocation osId,
                                       final String path, final String content) {
        for (int slot = 0; slot < diskCount; slot++) {
            final ItemStack carrying = diskInSlot.apply(slot);
            if (!systemsOn(carrying).has(osId)) {
                continue;
            }
            final ItemStack updated = carrying.copy();
            FilesystemContents fs = DiskFiles.of(updated);
            for (int slash = path.indexOf('/'); slash > 0; slash = path.indexOf('/', slash + 1)) {
                fs = fs.withDir(path.substring(0, slash));
            }
            DiskFiles.set(updated, fs.with(new StoredFile(path, FileType.ofPath(path), content)));
            setDiskInSlot.accept(updated, slot);
            return;
        }
    }

    /*
     * A system a player wrote brings its own files (computers/docs/design/player-systems.md), put in the folder it
     * was built from, so every path it names, its listing and its pictures, is where it says. Nothing for the mod's.
     */
    private static void layPlayerFiles(final ItemStack disk, final OsDef def) {
        final PlayerSystem system = PlayerSystems.withFiles(def.id());
        if (system == null) {
            return;
        }
        FilesystemContents fs = DiskFiles.of(disk).withDir(system.folder());
        for (final Map.Entry<String, String> file : system.files().entrySet()) {
            final String path = system.folder() + "/" + file.getKey();
            for (int slash = path.indexOf('/'); slash > 0; slash = path.indexOf('/', slash + 1)) {
                fs = fs.withDir(path.substring(0, slash));
            }
            // A boot sector or a setup's file is kept as what it holds, as the build that made it kept it.
            fs = fs.with(new StoredFile(path, FileType.madeAs(path, file.getValue()), file.getValue()));
        }
        DiskFiles.set(disk, fs);
    }

    /**
     * Records on the disk the packages the system's install lays down with it (Linux Mint's Cinnamon and its own
     * two programs), each at its version, onto the disk the system went on whichever disk the machine was started
     * from; one the disk already has is left at the version it was installed at.
     */
    private static void shipPackages(final ItemStack disk, final OsDef def) {
        if (def.packages().isEmpty()) {
            return;
        }
        final ComputerConsoleState console = new ComputerConsoleState();
        final CompoundTag saved = disk.get(ComputingComponents.DISK_CONSOLE.get());
        if (saved != null) {
            console.load(saved);
        }
        shipPackages(def, console);
        final CompoundTag written = new CompoundTag();
        console.save(written);
        disk.set(ComputingComponents.DISK_CONSOLE.get(), written);
    }

    /**
     * Puts on {@code console} the packages {@code def}'s install lays down with it, each at its version; whether any
     * was put. A desk computer's go with the disk; a server keeps its system's state itself, so its own is told.
     */
    public static boolean shipPackages(final OsDef def, final ComputerConsoleState console) {
        boolean put = false;
        for (final ResourceLocation shipped : def.packages()) {
            final String id = shipped.toString();
            if (OsRegistry.getProgram(shipped) != null && console.install(id)) {
                console.setInstalledVersion(id, ProgramVersions.of(id));
                put = true;
            }
        }
        return put;
    }

    /**
     * Puts on an installed system the programs it comes with that its disk lacks, for one installed by a version whose
     * system came with fewer; whether any was put. Only those no package manager installs: another it lacks is one its
     * player took off.
     */
    public static boolean completeShipped(@Nullable final OsDef os, @Nullable final ComputerConsoleState console) {
        if (os == null || console == null) {
            return false;
        }
        boolean put = false;
        for (final ResourceLocation shipped : os.packages()) {
            final ProgramSpec spec = OsRegistry.getProgram(shipped);
            final String id = shipped.toString();
            if (spec != null && !spec.installable() && console.install(id)) {
                console.setInstalledVersion(id, ProgramVersions.of(id));
                put = true;
            }
        }
        return put;
    }

    /*
     * Puts back what a player deleted, or corruption took, of the files {@code def} makes itself, as its install lays
     * them down again; installed {@code again} over itself, a repair, its programs' files come back too. What the
     * other systems on the disk miss stays gone: their own repair is what puts it back. A system alone on its disk has
     * all of it.
     */
    private static void restoreDeleted(final ItemStack disk, final OsDef def, final boolean again) {
        final Set<String> others = new HashSet<>();
        boolean alone = true;
        for (final ResourceLocation id : systemsOn(disk).ids()) {
            final OsDef other = OsRegistry.getOs(id);
            if (other != null && !other.id().equals(def.id())) {
                alone = false;
                others.addAll(ownFiles(other));
            }
        }
        if (alone) {
            RemovedFiles.restoreAll(disk);
            return;
        }
        final Set<String> own = ownFiles(def);
        RemovedFiles.restoreWhere(disk, key -> own.contains(key) || again && !others.contains(key));
    }

    /* The files a system makes itself, as the deleted ones are written down. */
    private static Set<String> ownFiles(final OsDef os) {
        final Set<String> keys = new HashSet<>();
        for (final SystemTree.SystemFile file : SystemTree.files(os.platform(),
                QuinceFamily.classic(os.familyRank()))) {
            keys.add(SystemTree.key(file.path()));
        }
        return keys;
    }

    /**
     * Writes the one file that starts the system, and the folder it sits in.
     *
     * <p>A system is a real thing on a real disk here, which is what makes deleting it mean something: a
     * machine whose loader is gone finds a system and will not start it, and one whose folder is gone finds
     * nothing at all. Installing again writes this back, which is how such a machine is repaired.
     */
    private static void writeLoader(final ItemStack disk, final OsDef def) {
        final String loader = SystemIntegrity.loaderOf(def);
        final String folder = SystemIntegrity.folderOf(def);
        if (loader.isEmpty()) {
            return;
        }
        FilesystemContents fs = DiskFiles.of(disk);
        if (!folder.isEmpty()) {
            fs = fs.withDir(folder);
        }
        DiskFiles.set(disk, fs);
        // A family with a tree of its own has its loader in it (SystemTree), generated and deletable as the rest.
        if (!SystemTree.essential(def.platform(), QuinceFamily.classic(def.familyRank())).isEmpty()) {
            return;
        }
        /*
         * Written in the kind of filesystem the system's own kernel gives it, not in the one every system
         * used to have. A flat disk keeps its loader at the root because it has no folder to keep it in.
         */
        final KernelDef kernel = OsRegistry.kernelOf(def);
        DiskFilesystem.write(disk, loader, FileType.SYS, def.displayName() + " loader",
                Long.MAX_VALUE,
                kernel != null ? kernel.filesystem() : FilesystemKind.HIERARCHICAL);
    }

    /**
     * Formats the disk in {@code slot}: erases the installed system, every file, the item storage
     * and the privacy split, leaving a blank disk written back through {@code setDiskInSlot}.
     * Returns whether the erased disk carried a system (so the caller can wipe its software state).
     */
    public static FormatResult formatDisk(final int diskCount, final IntFunction<ItemStack> diskInSlot,
                                          final ObjIntConsumer<ItemStack> setDiskInSlot, final int slot) {
        if (slot < 0 || slot >= diskCount) {
            return FormatResult.NOTHING;
        }
        final ItemStack disk = diskInSlot.apply(slot);
        if (!DriveVolumes.isDisk(disk)) {
            return FormatResult.NOTHING;
        }
        final boolean hadSystem = hasSystem(disk) || anyPartitionHasSystem(disk);
        final ItemStack updated = disk.copy();
        // Every partition goes with the whole disk, what each held and the table with them, and which one it started.
        DiskPartitions.unpartition(updated);
        DiskMarks.write(updated, BOOTS, "");
        // Half a system a copy cut short left on it goes too: a formatted disk is an empty one, and says so.
        DiskMarks.write(updated, DiskMarks.COPYING, "");
        /*
         * Every system on it, and with them every greeting each of them remembered: installing again on this
         * disk is a first meeting again, which is what a format means.
         */
        updated.remove(ComputingComponents.DISK_SYSTEMS.get());
        DiskFiles.clear(updated);
        DriveVolumes.erase(updated);
        updated.remove(ComputingComponents.DISK_PUBLIC_PERMILLE.get());
        // The console (history, installed programs, a setup half done) lived on the systems just erased; left on
        // the disk it would come back when a system is installed here again.
        updated.remove(ComputingComponents.DISK_CONSOLE.get());
        setDiskInSlot.accept(updated, slot);
        return hadSystem ? FormatResult.ERASED_SYSTEM : FormatResult.ERASED_DATA;
    }

    /**
     * The desktop environments installed as packages on a system that ships none of its own, in the order they were
     * installed: what its greeter offers as sessions. Empty for a system with a desktop of its own, or none installed.
     */
    public static List<ResourceLocation> installedDesktopIds(@Nullable final OsDef os,
                                                             @Nullable final ComputerConsoleState console) {
        final List<ResourceLocation> out = new ArrayList<>();
        if (os == null || os.bundledDesktop().isPresent() || console == null) {
            return out;
        }
        for (final String id : console.installed()) {
            final ResourceLocation rl = ResourceLocation.tryParse(id);
            final ProgramSpec spec = rl == null ? null : OsRegistry.getProgram(rl);
            if (spec != null && spec.kind() == ProgramKind.DESKTOP_ENVIRONMENT && OsRegistry.getDesktop(rl) != null
                    && !out.contains(rl)) {
                out.add(rl);
            }
        }
        return out;
    }

    /**
     * The desktop environment a machine boots into: the OS's bundled one (the Frames editions), else the session its
     * greeter last logged into while that desktop is installed, else the first desktop-environment package installed
     * on it (a Linux distribution after its desktop package went in), else a desktop a player wrote and installed from
     * the Mirror, else null (a TTY-only or network OS).
     */
    @Nullable
    public static ResourceLocation installedDesktopId(
            @Nullable final OsDef os,
            @Nullable
            final ComputerConsoleState console) {
        if (os == null) {
            return null;
        }
        if (os.bundledDesktop().isPresent()) {
            return os.bundledDesktop().get();
        }
        if (console == null) {
            return null;
        }
        // The session the greeter last logged into, while its desktop is still installed; else the first one installed.
        final List<ResourceLocation> desktops = installedDesktopIds(os, console);
        final ResourceLocation remembered =
                ResourceLocation.tryParse(GreeterSessions.desktopIdOf(console.settings().session()));
        if (remembered != null && desktops.contains(remembered)) {
            return remembered;
        }
        if (!desktops.isEmpty()) {
            return desktops.getFirst();
        }
        for (final ComputerConsoleState.Community theirs : console.community()) {
            final ResourceLocation desktop = PlayerDesktop.idOf(theirs.name());
            if (PlayerSystems.knownDesktop(desktop) != null) {
                return desktop;
            }
        }
        return null;
    }

    /**
     * The operating space a network machine draws with, or null when it has none and is a bare prompt.
     *
     * <p>What a desktop environment is to a Linux, for the system that has no desktop: the space is a package,
     * so the machine draws whatever is installed on it and falls back to its prompt when nothing is. That is
     * why what a monitor opens is asked of this and not of {@link OsCapability}: a network system is capable of
     * a screen, and whether it has one to show is a thing about the machine rather than about the system.
     */
    @Nullable
    public static ResourceLocation installedSpaceId(
            @Nullable final OsDef os,
            @Nullable final ComputerConsoleState console) {
        if (os == null || os.capability() != OsCapability.NETWORK_GUI || console == null) {
            return null;
        }
        /*
         * A space made for this kind of machine (BorderLink, a WAN Gateway Computer's) is what the machine is for, so
         * it draws before one any machine takes. A program installs only on the machine it is made for, so one
         * installed here that names a machine names this one. A program with a panel of its own counts as a space when
         * it has one.
         */
        ResourceLocation any = null;
        for (final String id : console.installed()) {
            final ResourceLocation rl = ResourceLocation.tryParse(id);
            final ProgramSpec spec = rl == null ? null : OsRegistry.getProgram(rl);
            if (spec == null || OsRegistry.getSpace(rl) == null
                    || spec.kind() != ProgramKind.OPERATING_SPACE && spec.kind() != ProgramKind.HYBRID) {
                continue;
            }
            if (spec.hostScope() != HostScope.ANY) {
                return rl;
            }
            if (any == null) {
                any = rl;
            }
        }
        return any;
    }

    /**
     * Puts the space a network system ships with onto the machine, which is what its install pays for.
     *
     * <p>Every other kind of system either bundles its interface with itself (the Frames editions) or leaves
     * the player to fetch one (the distributions). A network system does neither: it arrives with a space on
     * and the space can be taken off afterwards, so the install writes it and nothing else does. A machine
     * that already has one keeps it, so installing the system again over a space somebody chose does not
     * quietly swap it for ours.
     *
     * <p>Which space is the system's own is read off the register rather than named here, so a network system
     * an addon brings arrives with the addon's space by the same rule.
     *
     * @return whether a space was put on, so a caller only writes the machine back when something changed
     */
    public static boolean installBundledSpace(@Nullable final OsDef os,
                                              @Nullable final ComputerConsoleState console) {
        if (os == null || os.capability() != OsCapability.NETWORK_GUI || console == null
                || installedSpaceId(os, console) != null) {
            return false;
        }
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.kind() == ProgramKind.OPERATING_SPACE
                    && spec.platforms().contains(os.platform())
                    && OsRegistry.getSpace(spec.id()) != null) {
                console.install(spec.id().toString());
                console.setInstalledVersion(spec.id().toString(), ProgramVersions.of(spec.id().toString()));
                return true;
            }
        }
        return false;
    }

    /**
     * Free weight in mB-equivalents available on a system volume for user files: its capacity (its partition's, or the
     * whole disk's) minus the stored items, the existing files, and the installed OS footprint.
     */
    public static long systemDiskFreeWeight(final ItemStack disk) {
        final DiskSpec spec = HardwareRegistry.disk(disk);
        if (spec == null) {
            return 0L;
        }
        final long capacity = DiskPartitions.capacityItems(disk) * StorageKey.MB_EQ_PER_ITEM;
        final long storageUsed = DriveVolumes.usedWeight(disk);
        // The files a snapshot keeps that were since changed or deleted weigh as files do.
        final long fsUsed = DiskFilesystem.filesWeight(disk) + DiskSnapshots.filesWeight(disk);
        /*
         * Every system on the disk takes its own room. A disk carrying two used to be charged for one of them,
         * so it read as having space it did not have and a third install could be accepted onto nothing.
         */
        long osReserved = 0L;
        for (final ResourceLocation osId : systemsOn(disk).ids()) {
            final OsDef os = OsRegistry.getOs(osId);
            if (os != null) {
                // Its page file and the programs set up on it weigh on the disk as files do
                // (computers/docs/design/hardware.md).
                osReserved += (footprintItemsOn(disk, os, spec.era()) + pageItemsOn(disk, osId, spec.era())
                        + programItemsOn(disk, osId, spec.era())) * StorageKey.MB_EQ_PER_ITEM;
            }
        }
        return Math.max(0L, capacity - storageUsed - fsUsed - osReserved);
    }

    /**
     * How many items that system really takes on that disk, at the cost per item of {@code diskEra}: its footprint,
     * less whatever its installer left off this disk.
     */
    public static long footprintItemsOn(final ItemStack disk, final OsDef os, final Era diskEra) {
        final int left = Math.max(0, os.footprintMb() - systemsOn(disk).savedMbOf(os.id()));
        return EraStorage.itemsFor(diskEra, left);
    }

    /** How many items the page file that system keeps on that disk takes, at the cost per item of {@code diskEra}. */
    public static long pageItemsOn(final ItemStack disk, final ResourceLocation osId, final Era diskEra) {
        final int pageMb = systemsOn(disk).pageMbOf(osId);
        return pageMb <= 0 ? 0L : EraStorage.itemsFor(diskEra, pageMb);
    }

    /** How many items the programs set up on that system take on that disk, at the cost per item of {@code diskEra}. */
    public static long programItemsOn(final ItemStack disk, final ResourceLocation osId, final Era diskEra) {
        final int programsMb = systemsOn(disk).programsMbOf(osId);
        return programsMb <= 0 ? 0L : EraStorage.itemsFor(diskEra, programsMb);
    }

    /** Writes onto that disk what the programs set up on that system take on it. */
    public static void keepPrograms(final ItemStack disk, final ResourceLocation osId, final int mb) {
        disk.set(ComputingComponents.DISK_SYSTEMS.get(), systemsOn(disk).holding(osId, mb));
    }

    /** Writes onto that disk the page file of {@code mb} that system keeps on it, as Frames sizes it coming up. */
    public static void keepPageFile(final ItemStack disk, final ResourceLocation osId, final int mb) {
        disk.set(ComputingComponents.DISK_SYSTEMS.get(), systemsOn(disk).paging(osId, mb));
    }

    /** Writes onto that disk that {@code mb} of that system stays off it, as its installer was told to leave out. */
    public static void keepOff(final ItemStack disk, final ResourceLocation osId, final int mb) {
        disk.set(ComputingComponents.DISK_SYSTEMS.get(), systemsOn(disk).saving(osId, mb));
    }

    /**
     * Opens the partition a disk starts by itself (computers/docs/design/storage-devices.md): on a Master Boot Record
     * the active one when it carries a system, which is how MC-DOS and UNIX System V share a disk with no boot manager;
     * otherwise the one its last install made its default ({@link #startBy}), whatever was chosen for one start
     * since; else the one it has open when that carries a system, and the first that does when it does not.
     *
     * @return whether another partition was opened
     */
    public static boolean openForBoot(final ItemStack disk) {
        if (!DiskPartitions.written(disk)) {
            return false;
        }
        final PartitionTable table = DiskPartitions.table(disk);
        if (table.layout().scheme() == PartitionScheme.MBR) {
            final PartitionEntry active = table.layout().active();
            if (active != null && hasSystem(DiskPartitions.view(disk, active.number()))) {
                return opened(disk, table, active.number());
            }
        }
        final int boots = startsBy(disk);
        if (boots > 0 && table.layout().find(boots) != null && hasSystem(DiskPartitions.view(disk, boots))) {
            return opened(disk, table, boots);
        }
        if (table.open() != 0 && hasSystem(disk)) {
            return false;
        }
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            if (hasSystem(volume.stack())) {
                return opened(disk, table, volume.partition().number());
            }
        }
        return false;
    }

    /**
     * Makes partition {@code number} the one a partitioned disk starts by itself, as the firmware's boot entry of a
     * GUID Partition Table's disk names one: what an install does with its own.
     */
    public static void startBy(final ItemStack disk, final int number) {
        if (DiskPartitions.written(disk) && number > 0) {
            DiskMarks.write(disk, BOOTS, String.valueOf(number));
        }
    }

    /**
     * Keeps the partition the disk has open as the one it starts by itself, when nothing says which that is yet and
     * another is about to be opened for one start alone: a disk installed on before its default was written down.
     */
    public static void keepStart(final ItemStack disk) {
        if (startsBy(disk) == 0 && hasSystem(disk)) {
            startBy(disk, DiskPartitions.table(disk).open());
        }
    }

    /* The partition the disk starts by itself, or 0 while nothing says. */
    private static int startsBy(final ItemStack disk) {
        final String written = DiskMarks.read(disk, BOOTS);
        try {
            return written.isEmpty() ? 0 : Integer.parseInt(written);
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /* Opens partition {@code number} when it is not the open one already; whether it opened it. */
    private static boolean opened(final ItemStack disk, final PartitionTable table, final int number) {
        if (table.open() == number) {
            return false;
        }
        DiskPartitions.open(disk, number);
        return true;
    }

    /* Whether a partition of that disk other than its open one carries a system. */
    private static boolean anyPartitionHasSystem(final ItemStack disk) {
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            if (volume.stack() != disk && hasSystem(volume.stack())) {
                return true;
            }
        }
        return false;
    }

    /** What a format actually erased. */
    public enum FormatResult {
        /** No disk in the slot; nothing changed. */
        NOTHING,
        /** A data disk was blanked. */
        ERASED_DATA,
        /** The blanked disk carried a system, so the machine's software state died with it. */
        ERASED_SYSTEM;

        public boolean formatted() {
            return this != NOTHING;
        }
    }
}
