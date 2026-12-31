/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.SoftwareHouse;
import dev.jstech.computers.os.SystemReleases;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.WifiBsdCommands;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What the system folder and the program folders hold: the system's own files, and one folder per
 * program installed on the machine.
 *
 * <p>Nothing here is stored. A program's folder is generated from the fact that it is installed, the
 * way an install disc's files are generated from what it installs, so it appears when the program is
 * set up and goes when it is removed; the system's own tree is {@link SystemTree}'s. A player may delete any
 * of these files, which {@link RemovedFiles} writes down, and the disk goes without it, and without what it
 * does, until the system or the program is installed again. On Frames the layout is the
 * one everybody knows: the system under {@code Frames}, programs under {@code Program Files}, and
 * programs of an older generation than the system under {@code Program Files (x86)}. On Linux it is
 * {@code /usr/bin} and {@code /usr/share}.
 */
public final class ProgramFilesProjection {

    public static final String PROGRAM_FILES = "Program Files";
    public static final String PROGRAM_FILES_X86 = "Program Files (x86)";
    public static final String SYSTEM = SystemLayout.SYSTEM_DIR + "/System";
    /* The system's help folder, whose readme says what the system folder holds. */
    private static final String HELP = SystemLayout.SYSTEM_DIR + "/Help";

    /**
     * The program ids a desktop environment bundles rather than the base system itself: on a platform with
     * no desktop installed, none of these are there to find, no matter which platforms they declare.
     */
    private static final Set<String> DESKTOP_BUNDLE_PROGRAMS = Set.of("network", "this_pc", "settings", "files",
            "editor", "command_prompt", "system_monitor", "calculator", "network_manager", "task_manager",
            "workstation_info", "help_viewer", "disks");

    /** The programs Quince OS X keeps in Applications/Utilities rather than in Applications itself. */
    private static final Set<String> QUINCE_UTILITIES = Set.of("command_prompt", "system_monitor", "defrag",
            "network_manager", "server_admin");

    /** Where each Unix-like system keeps what a program brings along, which is also where its readme goes. */
    private static final String SYSV_SHARE = "usr/lib/";
    private static final String FREEBSD_SHARE = "usr/local/share/";
    private static final String LINUX_SHARE = "usr/share/";
    private static final long KB_PER_MB = 1_024L;

    private ProgramFilesProjection() {
    }

    /** Every projected folder and file on {@code host}'s system disk, folders before what is in them. */
    public static List<InstallerLayout.Entry> all(final IOsHost host) {
        final OsDef os = host.installedOs();
        if (os == null) {
            return List.of();
        }
        final List<InstallerLayout.Entry> out = new ArrayList<>();
        if (os.platform() == Platform.FRAMES) {
            frames(host, os, out);
        } else if (os.platform() == Platform.LINUX) {
            linux(host, os, out);
        } else if (os.platform() == Platform.FREEBSD) {
            freebsd(host, out);
        } else if (os.platform() == Platform.OPENBSD) {
            openbsd(host, out);
        } else if (os.platform() == Platform.UNIX) {
            systemV(host, out);
        } else if (os.platform() == Platform.MC_DOS) {
            out.addAll(McDosTree.entries(dosFacts(host, os)));
        } else if (os.platform() == Platform.QUINCE) {
            quince(host, os, out);
        }
        systemTree(os, out);
        // A generated file the player deleted stays gone until what generates it is installed again.
        final ItemStack disk = host.systemDisk();
        if (disk != null && !disk.isEmpty()) {
            final Set<String> gone = RemovedFiles.of(disk);
            if (!gone.isEmpty()) {
                out.removeIf(entry -> !entry.directory() && gone.contains(SystemTree.key(entry.path())));
            }
        }
        return out;
    }

    /**
     * The size the system's own file at {@code path} is shown at, in the listing's megabytes, never under one; none
     * for anything else generated.
     */
    public static long weightOf(final IOsHost host, final String path) {
        final OsDef os = host.installedOs();
        final SystemTree.SystemFile file = os == null ? null : SystemTree.at(os.platform(), classic(os), path);
        return file == null ? 0L : Math.max(1L, (file.sizeKb() + KB_PER_MB - 1) / KB_PER_MB);
    }

    /* Every folder and file of the system's own tree, but those the family's own listing already has. */
    private static void systemTree(final OsDef os, final List<InstallerLayout.Entry> out) {
        final Set<String> have = new HashSet<>();
        for (final InstallerLayout.Entry entry : out) {
            have.add(SystemTree.key(entry.path()));
        }
        final boolean classic = classic(os);
        for (final String folder : SystemTree.dirs(os.platform(), classic)) {
            if (have.add(SystemTree.key(folder))) {
                out.add(dir(folder));
            }
        }
        for (final SystemTree.SystemFile file : SystemTree.files(os.platform(), classic)) {
            if (have.add(SystemTree.key(file.path()))) {
                out.add(file(file.path(), file.type()));
            }
        }
    }

    /* Whether it is one of Quince's classic systems, whose own tree is its System Folder. */
    private static boolean classic(final OsDef os) {
        return os.platform() == Platform.QUINCE && QuinceFamily.classic(os.familyRank());
    }

    /*
     * Quince keeps its programs by the names the desktop calls them: the Quince System beside its System Folder at the
     * disk's root, Quince OS 9 in Applications, and from Quince OS X on as bundles named .app in Applications, its
     * own tools in Applications/Utilities (computers/docs/design/quince.md).
     */
    private static void quince(final IOsHost host, final OsDef os, final List<InstallerLayout.Entry> out) {
        final DesktopEnvironmentDef desktop = os.bundledDesktop().map(OsRegistry::getDesktop).orElse(null);
        final List<ProgramSpec> programs = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.preinstalled() && desktop != null && desktop.bundles(spec.id())
                    && spec.kind() == ProgramKind.APP) {
                programs.add(spec);
            }
        }
        programs.addAll(installed(host));
        if (QuinceFamily.classic(os.familyRank())) {
            final String folder = os.familyRank() <= QuinceFamily.QUINCE_SYSTEM ? "" : "Applications/";
            if (!folder.isEmpty()) {
                out.add(dir("Applications"));
            }
            for (final ProgramSpec spec : programs) {
                out.add(file(folder + nameOn(desktop, spec), FileType.BIN));
            }
            return;
        }
        out.add(dir("Applications"));
        out.add(dir("Applications/Utilities"));
        for (final ProgramSpec spec : programs) {
            final String where = QUINCE_UTILITIES.contains(spec.id().getPath()) ? "Applications/Utilities/"
                    : "Applications/";
            out.add(dir(where + nameOn(desktop, spec) + ".app"));
        }
    }

    /** What the desktop calls a program, in English, which is how its file is named on the disk. */
    private static String nameOn(@Nullable final DesktopEnvironmentDef desktop, final ProgramSpec spec) {
        return desktop == null ? spec.displayName() : desktop.launcherLabel(spec).text().english();
    }

    /*
     * System V keeps its kernel as a file at the root, called what the system is called, and the table init
     * reads beside it in /etc. A program added to it goes in /usr/bin with what it brings under /usr/lib, which
     * is where that system put such things before anybody had a /usr/share.
     */
    private static void systemV(final IOsHost host, final List<InstallerLayout.Entry> out) {
        out.add(file("unix", FileType.BIN));
        out.add(file("etc/inittab", FileType.CFG));
        for (final ProgramSpec spec : shown(host, Platform.UNIX)) {
            out.add(file("usr/bin/" + spec.commandName(), FileType.BIN));
            out.add(dir("usr/lib/" + spec.commandName()));
            out.add(file(readmeUnder(SYSV_SHARE, spec), FileType.TXT));
        }
    }

    /** What MC-DOS's own tree is made from on that machine: the system, its maker's line, and what is installed. */
    private static McDosTree.Facts dosFacts(final IOsHost host, final OsDef os) {
        final List<String> programs = new ArrayList<>();
        for (final ProgramSpec spec : installed(host)) {
            programs.add(McDosTree.nameOf(spec.commandName()));
        }
        return new McDosTree.Facts(os.displayName(), Branding.systemCopyright(os.displayName(), os.minEra()),
                McDosTree.nameOf(os.id().getPath()) + ".SYS", programs);
    }

    /*
     * FreeBSD keeps what it is made of apart from what is added to it: the base system has the root and /usr to
     * itself, and everything installed afterwards, from a package or from ports, goes under /usr/local. It is
     * the first thing anybody coming from a Linux notices, and looking in /usr/bin for a program is how.
     */
    private static void freebsd(final IOsHost host, final List<InstallerLayout.Entry> out) {
        out.add(file("etc/rc.conf", FileType.CFG));
        out.add(dir("usr/local"));
        out.add(dir("usr/local/share"));
        // The base system's own binaries, vi and ee among them, apart from anything a package brings in.
        for (final ProgramSpec spec : preinstalledOn(Platform.FREEBSD)) {
            out.add(file("usr/bin/" + spec.commandName(), FileType.BIN));
        }
        for (final ProgramSpec spec : installed(host)) {
            out.add(file("usr/local/bin/" + spec.commandName(), FileType.BIN));
            out.add(dir("usr/local/share/" + spec.commandName()));
            out.add(file(readmeUnder(FREEBSD_SHARE, spec), FileType.TXT));
        }
    }

    /*
     * OpenBSD keeps its base apart from what is added to it, as FreeBSD does: the kernel and its ramdisk twin at the
     * root, the configuration rcctl, pf and doas read under /etc, the manual pages when the man set went in, and
     * every package under /usr/local (computers/docs/design/operating-systems.md).
     */
    private static void openbsd(final IOsHost host, final List<InstallerLayout.Entry> out) {
        final ComputerConsoleState console = host.console();
        final int leftOut = console == null ? 0 : console.settings().setsLeftOut();
        if ((leftOut & InstallerFlow.NO_BSD_RD) == 0) {
            out.add(file("bsd.rd", FileType.SYS));
        }
        out.add(file("etc/myname", FileType.CFG));
        out.add(file("etc/rc.conf.local", FileType.CFG));
        out.add(file("etc/pf.conf", FileType.CFG));
        out.add(file("etc/doas.conf", FileType.CFG));
        if ((leftOut & InstallerFlow.NO_MAN) == 0) {
            out.add(dir("usr/share/man"));
        }
        out.add(dir("usr/local"));
        out.add(dir("usr/local/share"));
        for (final ProgramSpec spec : preinstalledOn(Platform.OPENBSD)) {
            out.add(file("usr/bin/" + spec.commandName(), FileType.BIN));
        }
        for (final ProgramSpec spec : installed(host)) {
            out.add(file("usr/local/bin/" + spec.commandName(), FileType.BIN));
            out.add(dir("usr/local/share/" + spec.commandName()));
            out.add(file(readmeUnder(FREEBSD_SHARE, spec), FileType.TXT));
        }
    }

    private static void frames(final IOsHost host, final OsDef os, final List<InstallerLayout.Entry> out) {
        // The system's own folders and files are SystemTree's, added after; its programs are here.
        out.add(dir(SYSTEM));
        // What only one edition lays down is on the machines it was laid on, among what is installed.
        final Set<ResourceLocation> ofOneEdition = new HashSet<>();
        OsRegistry.oses().forEach(edition -> ofOneEdition.addAll(edition.packages()));
        // What every edition ships with lives with the system, the way notepad always has.
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.preinstalled() && spec.platforms().contains(Platform.FRAMES)
                    && !ofOneEdition.contains(spec.id())) {
                out.add(file(SYSTEM + "/" + spec.commandName() + ".exe", FileType.EXE));
            }
        }
        for (final ProgramSpec spec : installed(host)) {
            final String folder = folderOf(host, spec);
            // One put somewhere of the player's own choosing brings the folders on the way there with it.
            for (int slash = folder.indexOf('/'); slash > 0; slash = folder.indexOf('/', slash + 1)) {
                final String above = folder.substring(0, slash);
                if (!above.equals(PROGRAM_FILES) && !above.equals(PROGRAM_FILES_X86)
                        && out.stream().noneMatch(entry -> entry.path().equalsIgnoreCase(above))) {
                    out.add(dir(above));
                }
            }
            out.add(dir(folder));
            out.add(file(folder + "/" + spec.commandName() + ".exe", FileType.EXE));
            out.add(file(folder + "/readme.txt", FileType.TXT));
            out.add(file(folder + "/uninstall.exe", FileType.EXE));
            // The files of each part that was put in, for a program that comes in parts and was asked which.
            final InstalledCopy copy = host.console().copyOf(spec.id().toString());
            if (copy.sizeMb() > 0) {
                for (final ProgramPart part : ProgramParts.of(spec.id().toString())) {
                    if (copy.has(part.id()) && !part.bringsProgram()) {
                        part.files().forEach(name -> out.add(file(folder + "/" + name, FileType.ofPath(name))));
                    }
                }
            }
        }
    }

    /**
     * The folder a program is in on {@code host}'s system disk, from the volume's root: the one its setup was asked
     * for, or the usual one. Empty on a system that keeps no folder for each program.
     */
    public static String folderOf(final IOsHost host, final ProgramSpec spec) {
        final OsDef os = host.installedOs();
        if (os == null || os.platform() != Platform.FRAMES) {
            return "";
        }
        final ComputerConsoleState console = host.console();
        final String chosen = console == null ? "" : console.copyOf(spec.id().toString()).folder();
        return chosen.isEmpty() ? usualFolder(os, spec) : chosen;
    }

    /**
     * Where that Frames puts a program nobody chose a folder for. A program written for an older generation than the
     * system goes where a system of the day put programs made for the one before it; a 32 bit edition, which has no
     * such folder, keeps every program in its one Program Files.
     */
    public static String usualFolder(final OsDef os, final ProgramSpec spec) {
        final boolean older = spec.era() != null && os.minEra() != null
                && !spec.era().isAtLeast(os.minEra()) && FramesTree.of(os).hasOlderProgramFiles();
        return (older ? PROGRAM_FILES_X86 : PROGRAM_FILES) + "/" + spec.displayName();
    }

    private static void linux(final IOsHost host, final OsDef os, final List<InstallerLayout.Entry> out) {
        out.add(file("etc/os-release", FileType.CFG));
        out.add(dir("usr/share"));
        for (final ProgramSpec spec : installed(host)) {
            out.add(file("usr/bin/" + spec.commandName(), FileType.BIN));
            out.add(dir("usr/share/" + spec.commandName()));
            out.add(file(readmeUnder(LINUX_SHARE, spec), FileType.TXT));
        }
    }

    /**
     * What the base system itself bundles for that platform, {@code vi} and {@code ee} among them: never a
     * desktop's own apps, which reach that platform only once a desktop environment is installed on it.
     */
    private static List<ProgramSpec> preinstalledOn(final Platform platform) {
        final List<ProgramSpec> out = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.preinstalled() && spec.platforms().contains(platform)
                    && !DESKTOP_BUNDLE_PROGRAMS.contains(spec.id().getPath())) {
                out.add(spec);
            }
        }
        return out;
    }

    /**
     * Every program a Unix listing that keeps only one folder for its binaries shows in it: what the system
     * bundles for that platform, and then whatever was installed on top of it.
     */
    private static List<ProgramSpec> shown(final IOsHost host, final Platform platform) {
        final List<ProgramSpec> out = new ArrayList<>();
        final Set<ResourceLocation> seen = new LinkedHashSet<>();
        for (final ProgramSpec spec : preinstalledOn(platform)) {
            if (seen.add(spec.id())) {
                out.add(spec);
            }
        }
        for (final ProgramSpec spec : installed(host)) {
            if (seen.add(spec.id())) {
                out.add(spec);
            }
        }
        return out;
    }

    /** The programs installed on the machine, in the order they were installed, that the registry knows. */
    private static List<ProgramSpec> installed(final IOsHost host) {
        final ComputerConsoleState console = host.console();
        final List<ProgramSpec> out = new ArrayList<>();
        if (console == null) {
            return out;
        }
        final Set<String> ids = new LinkedHashSet<>(console.installed());
        final ResourceLocation desktop = host.installedDesktopId();
        if (desktop != null) {
            ids.add(desktop.toString());
        }
        for (final String id : ids) {
            final ResourceLocation key = ResourceLocation.tryParse(id);
            final ProgramSpec spec = key == null ? null : OsRegistry.getProgram(key);
            if (spec != null) {
                out.add(spec);
            }
        }
        return out;
    }

    /** The projected folders and files directly inside {@code dir}, folders first. */
    public static List<InstallerLayout.Entry> list(final IOsHost host, final String dir) {
        final String prefix = dir.isEmpty() ? "" : dir + "/";
        final boolean exact = exactCase(host);
        final List<InstallerLayout.Entry> out = new ArrayList<>();
        for (final InstallerLayout.Entry entry : all(host)) {
            if (!entry.path().regionMatches(!exact, 0, prefix, 0, prefix.length())) {
                continue;
            }
            final String rest = entry.path().substring(prefix.length());
            if (rest.isEmpty() || rest.contains("/")) {
                continue;
            }
            out.add(entry);
        }
        return out;
    }

    /** Whether {@code path} is a projected folder, or has projected things inside it. */
    public static boolean isDir(final IOsHost host, final String path) {
        if (path.isEmpty()) {
            return false;
        }
        final boolean exact = exactCase(host);
        final String inside = path + "/";
        for (final InstallerLayout.Entry entry : all(host)) {
            if (entry.directory() && same(exact, entry.path(), path)
                    || entry.path().regionMatches(!exact, 0, inside, 0, inside.length())) {
                return true;
            }
        }
        return false;
    }

    /** Whether {@code path} is a projected file. */
    public static boolean isFile(final IOsHost host, final String path) {
        return fileAt(host, path) != null;
    }

    /**
     * The programs whose executable the player deleted from the host's system disk, by their ids: such a program no
     * longer opens, and its icon says it cannot find its file, until it or the system is installed again.
     */
    public static Set<String> missingPrograms(final IOsHost host) {
        final ItemStack disk = host.systemDisk();
        if (host.installedOs() == null || disk == null || disk.isEmpty()) {
            return Set.of();
        }
        final Set<String> gone = RemovedFiles.of(disk);
        if (gone.isEmpty()) {
            return Set.of();
        }
        final Set<String> names = new HashSet<>();
        for (final String path : gone) {
            final String name = path.substring(path.lastIndexOf('/') + 1);
            // An executable: a program's .exe or .com, or a Unix one, which has no extension.
            final int dot = name.lastIndexOf('.');
            final String extension = dot < 0 ? "" : name.substring(dot + 1);
            if (extension.isEmpty() || "exe".equals(extension) || "com".equals(extension)) {
                names.add(dot < 0 ? name : name.substring(0, dot));
            }
        }
        final Set<String> out = new HashSet<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            final String command = spec.commandName().toLowerCase(Locale.ROOT);
            if (names.contains(command) || names.contains(McDosTree.nameOf(spec.commandName()).toLowerCase(Locale.ROOT))
                    || names.contains(spec.displayName().toLowerCase(Locale.ROOT))) {
                out.add(spec.id().toString());
            }
        }
        return out;
    }

    /**
     * Puts back the files of {@code spec} the player deleted from the host's system disk, as installing the program
     * again does: its executable and everything in its own folder; true when one was gone.
     */
    public static boolean restoreProgram(final IOsHost host, final ProgramSpec spec) {
        final ItemStack disk = host.systemDisk();
        if (disk == null || disk.isEmpty()) {
            return false;
        }
        // A command's DOS name and its shown name are often the command itself: the same name once.
        final Set<String> names = Set.copyOf(List.of(spec.commandName().toLowerCase(Locale.ROOT),
                McDosTree.nameOf(spec.commandName()).toLowerCase(Locale.ROOT),
                spec.displayName().toLowerCase(Locale.ROOT)));
        final String folder = folderOf(host, spec).toLowerCase(Locale.ROOT);
        // A file of the program is named after it, or lies in a folder that is: its notes and its uninstaller too.
        return RemovedFiles.restoreWhere(disk, path -> {
            if (!folder.isEmpty() && path.startsWith(folder + "/")) {
                return true;
            }
            for (final String part : path.split("/")) {
                final int dot = part.lastIndexOf('.');
                if (names.contains(part) || dot > 0 && names.contains(part.substring(0, dot))) {
                    return true;
                }
            }
            return false;
        });
    }

    /**
     * Deletes the generated file at {@code path} from {@code disk}, the host's system disk: written down, it stays
     * gone, and what it does with it. False when no generated file is there.
     */
    public static boolean remove(final IOsHost host, final ItemStack disk, final String path) {
        final InstallerLayout.Entry found = fileAt(host, path);
        return found != null && RemovedFiles.remove(disk, found.path());
    }

    /** The text of a projected file, or empty for one that is not text or not there. */
    public static Optional<String> text(final IOsHost host, final String typed) {
        final OsDef os = host.installedOs();
        final InstallerLayout.Entry found = os == null ? null : fileAt(host, typed);
        if (found == null) {
            return Optional.empty();
        }
        // The path as the tree spells it, which on the families that ignore case need not be how it was typed.
        final String path = found.path();
        if (os.platform() == Platform.MC_DOS) {
            final Optional<String> own = McDosTree.text(dosFacts(host, os), path);
            if (own.isPresent()) {
                return own;
            }
        }
        if (path.equals(SYSTEM + "/frames.ini")) {
            return Optional.of("[system]\nedition=" + os.displayName() + "\nversion=" + ProgramVersions.of(os.id())
                    + "\nyear=" + Branding.osYear(os.displayName(), os.minEra()) + "\n\n[boot]\nkernel=kernel.sys\n"
                    + "shell=" + shellOf(os) + "\n");
        }
        if (path.equals(SYSTEM + "/boot.log")) {
            return Optional.of("POST ok\nkernel.sys loaded\n" + os.displayName() + " started\n"
                    + "desktop up\n");
        }
        if (path.equals(HELP + "/readme.txt")) {
            return Optional.of(os.displayName() + "\n(c) " + Branding.osYear(os.displayName(), os.minEra())
                    + " Midsoft\n\nThis folder holds the system. Do not move or delete what is in it.\n"
                    + "Programs you install go under Program Files; your own files under "
                    + FramesTree.of(os).home().replace('/', '\\') + ".\n");
        }
        if (path.equals("etc/os-release")) {
            return Optional.of(SystemReleases.file(os.id().getPath(), os.displayName()));
        }
        if (path.equals("etc/rc.conf")) {
            // What the startup scripts read, which is this machine: its name, its network, and its services.
            final ComputerConsoleState console = host.console();
            final boolean cron = console == null || console.settings().cronEnabled();
            final boolean sshd = console != null && console.settings().remoteAllowed();
            return Optional.of("hostname=\"" + Installers.hostName(host) + "\"\n"
                    + (host.networkAttached() ? "ifconfig_" + WifiBsdCommands.wired(os.platform()) + "=\"DHCP\"\n"
                            : "")
                    + "cron_enable=\"" + (cron ? "YES" : "NO") + "\"\n"
                    + "sshd_enable=\"" + (sshd ? "YES" : "NO") + "\"\n"
                    + "dumpdev=\"AUTO\"\n");
        }
        final Optional<String> openBsd = openBsdFile(host, os, path);
        if (openBsd.isPresent()) {
            return openBsd;
        }
        final Optional<String> setting = SettingsFiles.text(host, os, path);
        if (setting.isPresent()) {
            return setting;
        }
        if (path.equals("etc/inittab")) {
            // The run level the system comes up at, and the one line that keeps a login on the console.
            return Optional.of("is:2:initdefault:\nco:234:respawn:/etc/getty console console\n");
        }
        for (final ProgramSpec spec : installed(host)) {
            final String folder = folderOf(host, spec);
            if (!folder.isEmpty() && path.equals(folder + "/readme.txt")
                    || path.equals(readmeUnder(LINUX_SHARE, spec))
                    || path.equals(readmeUnder(FREEBSD_SHARE, spec))
                    || path.equals(readmeUnder(SYSV_SHARE, spec))
                    || path.equals(McDosTree.readmeOf(McDosTree.nameOf(spec.commandName())))) {
                return Optional.of(readme(spec, os.platform() == Platform.FRAMES));
            }
        }
        return Optional.empty();
    }

    /**
     * Whether a path on that machine has to be spelt in the case the tree spells it in. The families met at a
     * Unix prompt tell {@code Readme} from {@code README}; MC-DOS and Frames never did, and somebody typing
     * {@code type autoexec.bat} means the file that is listed in capitals.
     */
    private static boolean exactCase(final IOsHost host) {
        final OsDef os = host.installedOs();
        return os == null || os.platform().unixLike();
    }

    private static boolean same(final boolean exact, final String listed, final String typed) {
        return exact ? listed.equals(typed) : listed.equalsIgnoreCase(typed);
    }

    /** The projected file at that path, by that family's rule about case, or null when there is none. */
    @Nullable
    private static InstallerLayout.Entry fileAt(final IOsHost host, final String path) {
        final boolean exact = exactCase(host);
        for (final InstallerLayout.Entry entry : all(host)) {
            if (!entry.directory() && same(exact, entry.path(), path)) {
                return entry;
            }
        }
        return null;
    }

    /** The desktop shell a Frames edition starts: the first edition's own, and the one every edition after it has. */
    private static String shellOf(final OsDef os) {
        return os.familyRank() == 1 ? "explorer.exe" : "frames.exe";
    }

    /*
     * What OpenBSD's own configuration files say, which is this machine: its name, the services rcctl switched off
     * or on, pf's rules as the system ships them, and doas's one rule.
     */
    private static Optional<String> openBsdFile(final IOsHost host, final OsDef os, final String path) {
        if (os.platform() != Platform.OPENBSD) {
            return Optional.empty();
        }
        final ComputerConsoleState console = host.console();
        return switch (path) {
            case "etc/myname" -> Optional.of(Installers.hostName(host) + ".my.domain\n");
            case "etc/rc.conf.local" -> {
                final boolean cron = console == null || console.settings().cronEnabled();
                final boolean sshd = console != null && console.settings().remoteAllowed();
                final boolean xenodm = console != null && console.settings().xenodmEnabled();
                yield Optional.of((cron ? "" : "cron_flags=NO\n") + (sshd ? "" : "sshd_flags=NO\n")
                        + (xenodm ? "xenodm_flags=\n" : ""));
            }
            case "etc/pf.conf" -> Optional.of("# See pf.conf(5) and /etc/examples/pf.conf\n\nset skip on lo\n\n"
                    + "block return    # block stateless traffic\npass            # establish keep-state\n");
            case "etc/doas.conf" -> Optional.of("permit persist :wheel\n");
            default -> Optional.empty();
        };
    }

    /** The path of a program's readme under a Unix-like system's share folder; the layout and the matcher share it. */
    private static String readmeUnder(final String share, final ProgramSpec spec) {
        return share + spec.commandName() + "/readme";
    }

    /**
     * A program's own notes, ending on how to take it off again.
     *
     * @param hasThisPc whether the system is one with This PC on it, which is the only place that way out exists
     */
    private static String readme(final ProgramSpec spec, final boolean hasThisPc) {
        final String description = Component.translatableWithFallback(spec.descriptionKey(), spec.description())
                .getString();
        return spec.displayName() + " " + ProgramVersions.of(spec.id()) + "\n"
                + spec.houseOr(SoftwareHouse.MIDSOFT).name() + "\n\n"
                + (description.isBlank() ? "" : description + "\n\n")
                + "Installed on this computer. To remove it, use "
                + (hasThisPc ? "This PC or the prompt's uninstall" : "the prompt's uninstall") + ".\n";
    }

    private static InstallerLayout.Entry dir(final String path) {
        return new InstallerLayout.Entry(path, FileType.TXT, true);
    }

    private static InstallerLayout.Entry file(final String path, final FileType type) {
        return new InstallerLayout.Entry(path, type, false);
    }
}
