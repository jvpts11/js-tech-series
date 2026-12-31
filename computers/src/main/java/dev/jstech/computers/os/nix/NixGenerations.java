/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.StoredFile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The generations a NixOS machine keeps on its disk (computers/docs/design/nixos.md): each build of the machine stays
 * as one, and every one of them is offered at boot. Two more files say which one it starts by itself and what the
 * machine is now, which are not the same once an older one was picked at the boot menu, or a build was only tried.
 *
 * <p>A generation is a file under the system's profiles, named as the real links are ({@link NixGeneration}).
 */
public final class NixGenerations {

    /** Where the machine's configuration is. */
    public static final String FOLDER = "etc/nixos";
    /** The file the whole machine is declared in. */
    public static final String CONFIG = FOLDER + "/" + NixEvaluator.MAIN;
    /** Where the generations are kept. */
    public static final String PROFILES = "nix/var/nix/profiles";
    /** The release every generation built in this world is of, with its name, and its kernel. */
    public static final String RELEASE = "25.11";
    public static final String CODENAME = "Xantusia";
    public static final String LINUX = "6.18";
    /* What the machine starts by itself, and what it is now. */
    private static final String DEFAULT = PROFILES + "/system";
    private static final String RUNNING = "run/current-system";
    private static final String NUMBER = "number=";
    /* What separates the system from the generation in the id a boot menu entry carries. */
    private static final char ENTRY_MARK = '@';
    private static final String LINK_PREFIX = "system-";
    private static final String LINK_SUFFIX = "-link";
    private static final String SYSTEM_ID = "jsc:nixos";

    private NixGenerations() {
    }

    /** Whether that system keeps generations. */
    public static boolean keepsGenerations(final String systemId) {
        return SYSTEM_ID.equals(systemId);
    }

    /** How systemd-boot lists one: "NixOS (Generation 42 Xantusia 25.11, Linux 6.18, built Day 291)". */
    public static String label(final NixGeneration generation) {
        return "NixOS (Generation " + generation.number() + " " + CODENAME + " " + RELEASE + ", Linux " + LINUX
                + ", built Day " + generation.day() + ")";
    }

    /** The path of generation {@code number}'s file. */
    public static String pathOf(final int number) {
        return PROFILES + "/" + LINK_PREFIX + number + LINK_SUFFIX;
    }

    /** The number a generation's file name gives it, or 0 for a file that is no generation. */
    public static int numberOf(final String path) {
        final String name = path.substring(path.lastIndexOf('/') + 1);
        if (!name.startsWith(LINK_PREFIX) || !name.endsWith(LINK_SUFFIX)) {
            return 0;
        }
        return whole(name.substring(LINK_PREFIX.length(), name.length() - LINK_SUFFIX.length()));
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
        return mark < 0 ? 0 : whole(entryId.substring(mark + 1));
    }

    /** The generations on that disk, the newest first. */
    public static List<NixGeneration> on(final ItemStack disk) {
        final List<NixGeneration> out = new ArrayList<>();
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, PROFILES, FilesystemKind.HIERARCHICAL)) {
            final int number = numberOf(entry.path());
            if (number > 0) {
                out.add(NixGeneration.read(number, DiskFilesystem.read(disk, entry.path()).orElse("")));
            }
        }
        out.sort(Comparator.comparingInt(NixGeneration::number).reversed());
        return out;
    }

    /** The generation of that number, or null when it is not on the disk. */
    @Nullable
    public static NixGeneration find(final List<NixGeneration> all, final int number) {
        return all.stream().filter(one -> one.number() == number).findFirst().orElse(null);
    }

    /** The number of the generation the machine starts by itself: the one it was told to, or the newest; 0 for none. */
    public static int startsBy(final ItemStack disk) {
        final List<NixGeneration> all = on(disk);
        final int told = numberOf(DiskFilesystem.read(disk, DEFAULT).orElse("").strip());
        return find(all, told) != null ? told : all.isEmpty() ? 0 : all.getFirst().number();
    }

    /** Has the machine start that generation by itself from now on. */
    public static void startBy(final ItemStack disk, final int number) {
        lay(disk, DEFAULT, LINK_PREFIX + number + LINK_SUFFIX);
    }

    /**
     * What the machine is now: the generation it started with or was switched to, or a build it only tries, which has
     * the number of the one it was tried over. The one it starts by itself when nothing says, null for none.
     */
    @Nullable
    public static NixGeneration running(final ItemStack disk) {
        final String says = DiskFilesystem.read(disk, RUNNING).orElse("");
        if (says.startsWith(NUMBER)) {
            final int end = says.indexOf('\n');
            return NixGeneration.read(whole(says.substring(NUMBER.length(), end)), says.substring(end + 1));
        }
        return find(on(disk), startsBy(disk));
    }

    /** Writes down what the machine is now. */
    public static void run(final ItemStack disk, final NixGeneration now) {
        lay(disk, RUNNING, NUMBER + now.number() + "\n" + now.text());
    }

    /** The number the next generation of that disk takes. */
    public static int nextNumber(final ItemStack disk) {
        final List<NixGeneration> all = on(disk);
        return all.isEmpty() ? 1 : all.getFirst().number() + 1;
    }

    /** Keeps a generation on that disk. */
    public static void keep(final ItemStack disk, final NixGeneration generation) {
        lay(disk, pathOf(generation.number()), generation.text());
    }

    /** Takes those generations off the disk. */
    public static void forget(final ItemStack disk, final Collection<Integer> numbers) {
        numbers.forEach(number -> DiskFilesystem.delete(disk, pathOf(number)));
    }

    /** Writes a file of the system's own onto that disk, with the folders it needs. */
    public static void lay(final ItemStack disk, final String path, final String text) {
        FilesystemContents files = DiskFiles.of(disk);
        for (int slash = path.indexOf('/'); slash > 0; slash = path.indexOf('/', slash + 1)) {
            files = files.withDir(path.substring(0, slash));
        }
        DiskFiles.set(disk, files.with(new StoredFile(path, FileType.ofPath(path), text)));
    }

    private static int whole(final String digits) {
        return digits.matches("[0-9]{1,9}") ? Integer.parseInt(digits) : 0;
    }
}
