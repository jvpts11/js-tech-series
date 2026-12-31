/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.X86Level;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.computers.os.disk.DiskMarks;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;

/**
 * Whether what is on the disk is still enough to start the system that is installed on it.
 *
 * <p>Nothing on these machines is protected: a player who deletes the system folder has deleted it, which is
 * the point. What that costs them is decided here, and it is decided by what is missing rather than by the
 * fact that something is. A machine that is running does not care at all, because the system is already in
 * memory, exactly as a real one would not; the reckoning comes at the next start.
 *
 * <p>Three answers, because there are three cases worth telling apart: everything is there; the system's own
 * folder is gone, so there is no system to find at all; or the folder is there but what starts it is not, and
 * the machine can say which file it wanted. Each family says that last one in its own words, because each of
 * them really did.
 *
 * <p>The words are the family's, read in the player's language where that family's machines were sold in one;
 * a file's name is data, and so is a kernel's panic, which no kernel ever printed in anything but its own words.
 */
@TextHolder
public final class SystemIntegrity {

    private static final TextKey FILE_MISSING = TextKey.of("jsc.boot.system_integrity.file_missing", "%s is missing");
    // Droidix's recovery screen, which speaks to the person in front of it as Android's does.
    private static final TextKey DROIDIX_CORRUPT = TextKey.of("jsc.boot.system_integrity.droidix_corrupt",
            "Can't load Droidix system. Your data may be corrupt.");
    // ChromoOS's recovery page, which says it large and in the middle of the glass.
    private static final TextKey CHROMO_MISSING = TextKey.of("jsc.boot.system_integrity.chromo_missing",
            "ChromoOS is missing or damaged.");
    private static final TextKey NO_INTERPRETER =
            TextKey.of("jsc.boot.system_integrity.no_interpreter", "Bad or missing command interpreter");
    private static final TextKey NON_SYSTEM = TextKey.of("jsc.boot.system_integrity.non_system",
            "Non-System disk or disk error. Replace and press any key when ready");
    // What the first sector of a partitioned disk says when no system is behind it.
    private static final TextKey MISSING_SYSTEM = TextKey.of("jsc.boot.system_integrity.missing_system",
            "Missing operating system");
    private static final TextKey NOT_ALLOWED = TextKey.of("jsc.boot.system_integrity.not_allowed",
            "Startup Security does not allow %s");
    private static final TextKey REPAIR_FROM_SETUP = TextKey.of("jsc.boot.system_integrity.repair_from_setup",
            "Put in an installation medium and press F10 to install over it.");
    private static final TextKey REPAIR_BY_BOOTING = TextKey.of("jsc.boot.system_integrity.repair_by_booting",
            "Boot an installation medium and install over it to repair.");

    /* Quince's classic systems keep their System file in the System Folder; the later ones start from their loader. */
    private static final String CLASSIC_SYSTEM_FOLDER = "System Folder";
    private static final String CLASSIC_SYSTEM_FILE = "System";
    private static final String QUINCE_LOADER = "boot.efi";
    /* NonStop OS's system image on $SYSTEM, and what its processor says without it. */
    private static final String NONSTOP_LOADER = "G/system/system/osimage";
    private static final String NONSTOP_NO_IMAGE = "System load failed: $SYSTEM.SYSTEM.OSIMAGE not found";

    private SystemIntegrity() {
    }

    /** What a check found. */
    public enum State {
        /** Enough to start. */
        WHOLE,
        /** No system folder on the disk: nothing to find, so the firmware looks elsewhere. */
        NO_SYSTEM,
        /** The folder is there and what starts it is not: found, and it will not run. */
        NO_LOADER
    }

    /** What a check found, and what the machine says about it. */
    public record Result(State state, Text complaint, String missing) {

        public boolean whole() {
            return this.state == State.WHOLE;
        }
    }

    private static final Result FINE = new Result(State.WHOLE, Text.EMPTY, "");

    /**
     * Looks at the disk under the installed system.
     *
     * <p>A machine with no system installed at all is not damaged, it is empty, and that is somebody else's
     * question; the same goes for one whose disk keeps no files, since there was never anything to delete.
     */
    public static Result check(final IOsHost machine) {
        final OsDef os = machine.installedOs();
        final ItemStack disk = machine.systemDisk();
        if (os == null || disk == null || disk.isEmpty()) {
            return halfInstalled(machine) ? new Result(State.NO_SYSTEM, MISSING_SYSTEM.text(), "") : FINE;
        }
        /*
         * A system built for another processor is no system this machine can find, whole as it is: a disk carried
         * from one maker's machine to another's shows the firmware nothing to start, as a real one did.
         */
        if (!machine.runsSystem(os)) {
            return new Result(State.NO_SYSTEM, Text.EMPTY, "");
        }
        // A Quince chip set to start less than what is on its disk says so, and starts none of it.
        if (!machine.firmwareStarts(os)) {
            return new Result(State.NO_SYSTEM, NOT_ALLOWED.with(os.displayName()), "");
        }
        // Verified Boot puts back everything but the kernel as the system comes up, so only that one stops the start.
        if (VerifiedBoot.guards(os)) {
            return VerifiedBoot.kernelGone(disk)
                    ? new Result(State.NO_LOADER, CHROMO_MISSING.text(), loaderOf(os)) : FINE;
        }
        final String folder = folderOf(os);
        final String loader = loaderOf(os);
        if (folder.isEmpty() && loader.isEmpty()) {
            return FINE;
        }
        /*
         * A system on a flat disk has no folder to lose, only the file that starts it, so it has one way of
         * being broken where the others have two. Asking after a folder that cannot exist would say a whole
         * machine was gone the moment it was installed.
         */
        final FilesystemKind kind = FilesystemKind.HIERARCHICAL;
        if (!folder.isEmpty()
                && DiskFilesystem.listDirs(disk, "", kind).stream().noneMatch(folder::equalsIgnoreCase)
                && !DiskFilesystem.exists(disk, loader)) {
            return new Result(State.NO_SYSTEM, Text.EMPTY, folder);
        }
        /*
         * The files the start reads, in the order it reads them: the first a player deleted is the one it names, in
         * the family's own words. A system with no tree of its own (MC-NET's flat disk) has its loader alone.
         */
        final SystemTree.SystemFile gone = RemovedFiles.firstEssentialGone(disk, os.platform(), classicQuince(os));
        if (gone != null) {
            return new Result(State.NO_LOADER, complaintOf(os, gone), gone.path());
        }
        if (SystemTree.essential(os.platform(), classicQuince(os)).isEmpty() && !loader.isEmpty()
                && !DiskFilesystem.exists(disk, loader)) {
            return new Result(State.NO_LOADER, complaintOf(os), loader);
        }
        return levelOf(machine, os, disk);
    }

    /*
     * Whether a machine with no system holds a disk a copy was cut short on: a table and part of the files, and
     * nothing that starts. A BIOS reads such a disk's first sector, finds no system behind it and says so in the
     * words that sector carries; the later firmwares list no entry for it and say what they say of an empty disk.
     */
    private static boolean halfInstalled(final IOsHost machine) {
        if (machine.installing() != null || machine.quinceStart() != QuinceStart.NONE
                || !BootRunner.beepsAfterSelfTest(machine.installedEra())) {
            return false;
        }
        for (int slot = 0; slot < machine.diskSlots(); slot++) {
            if (DiskMarks.halfInstalled(machine.diskInSlot(slot))) {
                return true;
            }
        }
        return false;
    }

    /*
     * A system installed for a level of the x86-64 line this processor lacks (CachyOS's v4 packages on a v3 machine)
     * finds its files whole and stops at the first instruction it cannot run, in the words the real C library uses.
     */
    private static Result levelOf(final IOsHost machine, final OsDef os, final ItemStack disk) {
        if (!X86Level.levelled(os.id().toString())) {
            return FINE;
        }
        final X86Level installed = DiskFilesystem.read(disk, X86Level.CONFIG_PATH).flatMap(X86Level::readFrom)
                .orElse(null);
        final ComputerBuild build = machine.currentBuild();
        if (installed == null || build == null || build.cpus().isEmpty()
                || installed.runsOn(X86Level.of(build.cpus().getFirst()))) {
            return FINE;
        }
        return new Result(State.NO_LOADER,
                Text.literal("Fatal glibc error: CPU does not support " + installed.shown()), X86Level.CONFIG_PATH);
    }

    /**
     * What the machine says when {@code gone}, a file its start needs, is missing: in the words that family said it,
     * the loader's and the kernel's own (computers/docs/design/operating-systems.md).
     */
    public static Text complaintOf(final OsDef os, final SystemTree.SystemFile gone) {
        // ChromoOS stops at the one page whichever file it wanted.
        if (VerifiedBoot.guards(os)) {
            return CHROMO_MISSING.text();
        }
        final String path = "/" + gone.path();
        return switch (os.platform()) {
            // Its boot manager is named bare, as the real one's "BOOTMGR is missing" names it; any other file whole.
            case FRAMES -> gone.path().equalsIgnoreCase(loaderOf(os)) ? complaintOf(os)
                    : FILE_MISSING.with(gone.name());
            case MC_DOS -> NON_SYSTEM.text();
            // GRUB finds its own files and the kernel's; anything after that is the kernel's to miss.
            case LINUX -> gone.path().startsWith("boot/")
                    ? Text.literal("error: file '" + path + "' not found. Entering rescue mode... grub rescue>")
                    : Text.literal("Kernel panic - not syncing: No working init found.");
            case FREEBSD, UNIX -> gone.path().startsWith("boot/") ? Text.literal("can't load 'kernel'")
                    : Text.literal("panic: no init");
            case OPENBSD -> "bsd".equals(gone.path())
                    ? Text.literal("cannot open hd0a:/bsd: No such file or directory")
                    : Text.literal("panic: no init");
            case NETBSD -> "netbsd".equals(gone.path())
                    ? Text.literal("open netbsd: No such file or directory")
                    : Text.literal("panic: init died (signal 0, exit 1)");
            case SOLARIX -> gone.path().startsWith("platform/") || gone.path().startsWith("kernel/")
                    ? Text.literal("boot: cannot open kernel/unix")
                    : Text.literal("panic[cpu0]/thread=180e000: no init");
            case PK_UX -> gone.path().startsWith("stand/")
                    ? Text.literal("PK-UX Boot Loader: cannot open /stand/vmunix")
                    : Text.literal("panic: no init");
            case NONSTOP -> NONSTOP_LOADER.equals(gone.path()) ? Text.literal(NONSTOP_NO_IMAGE)
                    : Text.literal("System load failed: $SYSTEM." + gone.name().toUpperCase(Locale.ROOT)
                            + " missing");
            case QUINCE, MC_NET -> FILE_MISSING.with(gone.name());
            case DROIDIX -> DROIDIX_CORRUPT.text();
        };
    }

    /**
     * The folder the system lives in, whose absence means there is no system at all.
     *
     * <p>MC-NET keeps no files and has nothing to lose; the rest each have the one folder their system is.
     */
    public static String folderOf(final OsDef os) {
        return switch (os.platform()) {
            case FRAMES -> SystemLayout.SYSTEM_DIR;
            case MC_DOS -> "DOS";
            case LINUX, UNIX, FREEBSD -> "boot";
            case SOLARIX -> "platform";
            case PK_UX -> "stand";
            case NONSTOP -> "G/system/system";
            case DROIDIX -> "system";
            // OpenBSD and NetBSD keep their kernel at the root, with no folder of their own to lose.
            case MC_NET, OPENBSD, NETBSD -> "";
            case QUINCE -> classicQuince(os) ? CLASSIC_SYSTEM_FOLDER : "System";
        };
    }

    /**
     * The one file that starts the system, whose absence stops it where it stands.
     *
     * <p>MC-NET's sits at the root because its disk is flat: there is no folder to put it in.
     */
    public static String loaderOf(final OsDef os) {
        return switch (os.platform()) {
            case FRAMES -> SystemLayout.SYSTEM_DIR + "/kickmgr.sys";
            case MC_DOS -> "COMMAND.COM";
            case LINUX -> "boot/vmlinuz";
            case UNIX, FREEBSD -> "boot/kernel";
            case OPENBSD -> "bsd";
            case NETBSD -> "netbsd";
            case SOLARIX -> "platform/kernel/unix";
            case PK_UX -> "stand/vmunix";
            case NONSTOP -> NONSTOP_LOADER;
            case DROIDIX -> "system/framework/framework.jar";
            case MC_NET -> "netstart.sys";
            case QUINCE -> classicQuince(os) ? CLASSIC_SYSTEM_FOLDER + "/" + CLASSIC_SYSTEM_FILE
                    : "System/Library/CoreServices/" + QUINCE_LOADER;
        };
    }

    /** What the machine says when the loader is gone, in the words that family used. */
    public static Text complaintOf(final OsDef os) {
        return switch (os.platform()) {
            case FRAMES -> FILE_MISSING.with("kickmgr");
            case MC_DOS -> NO_INTERPRETER.text();
            case LINUX, UNIX, FREEBSD -> Text.literal("kernel panic - not syncing: no init found");
            // Its boot loader's own words for a kernel it cannot find, which are a log in every language.
            case OPENBSD -> Text.literal("cannot open hd0a:/bsd: No such file or directory");
            case NETBSD -> Text.literal("open netbsd: No such file or directory");
            case SOLARIX -> Text.literal("boot: cannot open kernel/unix");
            case PK_UX -> Text.literal("PK-UX Boot Loader: cannot open /stand/vmunix");
            case NONSTOP -> Text.literal(NONSTOP_NO_IMAGE);
            case DROIDIX -> DROIDIX_CORRUPT.text();
            case MC_NET -> FILE_MISSING.with("netstart.sys");
            case QUINCE -> FILE_MISSING.with(classicQuince(os) ? CLASSIC_SYSTEM_FILE : QUINCE_LOADER);
        };
    }

    /** What to tell a player standing in front of a machine that will not start. */
    public static Text repairLine(final Platform platform) {
        return (platform == Platform.MC_DOS || platform == Platform.FRAMES
                ? REPAIR_FROM_SETUP : REPAIR_BY_BOOTING).text();
    }

    /* Whether it is one of Quince's classic systems, the Quince System or Quince OS 9, which start from a System Folder. */
    private static boolean classicQuince(final OsDef os) {
        return QuinceFamily.classic(os.familyRank());
    }
}
