/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.program.ComputerConsoleState;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * NixOS's generations (computers/docs/design/operating-systems.md): each build of the machine is kept on its disk as
 * a generation, the set of system packages it was built with, and every one of them stays at boot. Starting an older
 * one puts the machine back to its packages, and starting the newest again brings the newer ones back; a program
 * installed outside any generation is the user's own and is left alone, as a user profile is.
 *
 * <p>A generation is a file under the system's profiles, named as the real links are, holding its number, the day it
 * was built and its packages.
 */
public final class NixGenerations {

    /** The file the whole machine is declared in. */
    public static final String CONFIG = "etc/nixos/configuration.nix";
    /** Where the generations are kept. */
    public static final String PROFILES = "nix/var/nix/profiles";
    /** The release every generation built in this world is of, with its name, and its kernel. */
    public static final String RELEASE = "25.11";
    public static final String CODENAME = "Xantusia";
    public static final String LINUX = "6.18";
    /* What separates the system from the generation in the id a boot menu entry carries. */
    private static final char ENTRY_MARK = '@';
    private static final String LINK_PREFIX = "system-";
    private static final String LINK_SUFFIX = "-link";
    private static final String BUILT = "built=";
    private static final String PACKAGES = "packages=";
    private static final String SYSTEM_ID = "jsc:nixos";

    private NixGenerations() {
    }

    /**
     * One generation of the machine: its number, the world day it was built on, and the system packages it was built
     * with, as program ids.
     */
    public record Generation(int number, long day, List<String> packages) {

        public Generation {
            packages = List.copyOf(packages);
        }

        /** How systemd-boot lists it: "NixOS (Generation 42 Xantusia 25.11, Linux 6.18, built Day 291)". */
        public String label() {
            return "NixOS (Generation " + this.number + " " + CODENAME + " " + RELEASE + ", Linux " + LINUX
                    + ", built Day " + this.day + ")";
        }

        /** The file the generation is kept as. */
        public String text() {
            return BUILT + this.day + "\n" + PACKAGES + String.join(" ", this.packages) + "\n";
        }
    }

    /** Whether that system keeps generations. */
    public static boolean keepsGenerations(final String systemId) {
        return SYSTEM_ID.equals(systemId);
    }

    /** The path of generation {@code number}'s file. */
    public static String pathOf(final int number) {
        return PROFILES + "/" + LINK_PREFIX + number + LINK_SUFFIX;
    }

    /** A generation read back from its file and the number its name gives it. */
    public static Generation parse(final int number, final String text) {
        long day = 0L;
        final List<String> packages = new ArrayList<>();
        for (final String line : text.split("\n")) {
            if (line.startsWith(BUILT)) {
                try {
                    day = Long.parseLong(line.substring(BUILT.length()).trim());
                } catch (final NumberFormatException ignored) {
                    day = 0L;
                }
            } else if (line.startsWith(PACKAGES)) {
                for (final String id : line.substring(PACKAGES.length()).trim().split(" ")) {
                    if (!id.isEmpty()) {
                        packages.add(id);
                    }
                }
            }
        }
        return new Generation(number, day, packages);
    }

    /** The number a generation's file name gives it, or 0 for a file that is no generation. */
    public static int numberOf(final String path) {
        final String name = path.substring(path.lastIndexOf('/') + 1);
        if (!name.startsWith(LINK_PREFIX) || !name.endsWith(LINK_SUFFIX)) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(name.substring(LINK_PREFIX.length(),
                    name.length() - LINK_SUFFIX.length())));
        } catch (final NumberFormatException ignored) {
            return 0;
        }
    }

    /** The id a boot menu entry for that generation of that system carries: "jsc:nixos@42". */
    public static String entryId(final String systemId, final int number) {
        return systemId + ENTRY_MARK + number;
    }

    /** The system an entry id names, with any generation taken off. */
    public static String systemOf(final String entryId) {
        final int mark = entryId.indexOf(ENTRY_MARK);
        return mark < 0 ? entryId : entryId.substring(0, mark);
    }

    /** The generation an entry id names, or 0 for an entry that names none. */
    public static int generationOf(final String entryId) {
        final int mark = entryId.indexOf(ENTRY_MARK);
        if (mark < 0) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(entryId.substring(mark + 1)));
        } catch (final NumberFormatException ignored) {
            return 0;
        }
    }

    /** The configuration the installer writes: the machine's name, its desktop, its user and what it is built with. */
    public static String configuration(final String hostName, final String user) {
        return "{ config, pkgs, ... }:\n{\n  networking.hostName = \"" + hostName + "\";\n"
                + "  services.desktopManager.gnome.enable = true;\n"
                + "  users.users." + user + " = { isNormalUser = true; };\n"
                + "  environment.systemPackages = with pkgs; [ vim ];\n"
                + "  boot.loader.systemd-boot.enable = true;\n"
                + "  system.stateVersion = \"" + RELEASE + "\";\n}\n";
    }

    /** The generations on that disk, the newest first. */
    public static List<Generation> on(final ItemStack disk) {
        final List<Generation> out = new ArrayList<>();
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, PROFILES, FilesystemKind.HIERARCHICAL)) {
            final int number = numberOf(entry.path());
            if (number > 0) {
                out.add(parse(number, DiskFilesystem.read(disk, entry.path()).orElse("")));
            }
        }
        out.sort(Comparator.comparingInt(Generation::number).reversed());
        return out;
    }

    /** The text of the next generation of that disk, built on that day with those packages, and the path it goes to. */
    public static StoredFile next(final ItemStack disk, final long day, final Collection<String> packages) {
        final List<Generation> all = on(disk);
        final int number = all.isEmpty() ? 1 : all.getFirst().number() + 1;
        final String path = pathOf(number);
        return new StoredFile(path, FileType.ofPath(path), new Generation(number, day, List.copyOf(packages)).text());
    }

    /** Writes a new generation onto that disk, as a rebuild does, and answers its number. */
    public static int record(final ItemStack disk, final long day, final Collection<String> packages) {
        final StoredFile made = next(disk, day, packages);
        FilesystemContents fs = DiskFiles.of(disk);
        for (int slash = made.path().indexOf('/'); slash > 0; slash = made.path().indexOf('/', slash + 1)) {
            fs = fs.withDir(made.path().substring(0, slash));
        }
        DiskFiles.set(disk, fs.with(made));
        return numberOf(made.path());
    }

    /**
     * Starts that generation on the machine's console, the newest for 0 or a number the disk does not have: its
     * packages installed, and those of the other generations it lacks taken off. Answers whether anything changed.
     */
    public static boolean boot(final ItemStack disk, final ComputerConsoleState console, final int number) {
        final List<Generation> all = on(disk);
        final Generation chosen = find(all, number);
        if (chosen == null) {
            return false;
        }
        final Set<String> system = new HashSet<>();
        for (final Generation one : all) {
            system.addAll(one.packages());
        }
        final Set<String> wanted = new LinkedHashSet<>(chosen.packages());
        boolean changed = false;
        for (final String id : system) {
            if (!wanted.contains(id) && console.isInstalled(id)) {
                changed |= console.uninstall(id);
            }
        }
        for (final String id : wanted) {
            if (!console.isInstalled(id) && console.install(id)) {
                console.setInstalledVersion(id, ProgramVersions.of(id));
                changed = true;
            }
        }
        return changed;
    }

    @Nullable
    private static Generation find(final List<Generation> all, final int number) {
        if (all.isEmpty()) {
            return null;
        }
        for (final Generation one : all) {
            if (one.number() == number) {
                return one;
            }
        }
        return all.getFirst();
    }
}
