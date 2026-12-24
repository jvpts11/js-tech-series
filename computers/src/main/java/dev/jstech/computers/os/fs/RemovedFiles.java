/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * The generated files a player deleted from a disk: the system's own ({@link SystemTree}) and the programs' (the
 * projection of what is installed). They are generated from what is installed, so deleting one is written down on
 * the disk, which then goes without it, and does without what it does, until the system or the program is installed
 * again.
 */
public final class RemovedFiles {

    /** The most files a disk keeps written down as deleted. */
    public static final int MOST = 512;

    private RemovedFiles() {
    }

    /** The paths deleted from {@code disk}, as {@link SystemTree#key} compares them. */
    public static Set<String> of(final ItemStack disk) {
        return new LinkedHashSet<>(disk.getOrDefault(ComputingComponents.REMOVED_FILES.get(), List.of()));
    }

    /** Whether the generated file at {@code path} was deleted from {@code disk}. */
    public static boolean removed(final ItemStack disk, final String path) {
        return disk.getOrDefault(ComputingComponents.REMOVED_FILES.get(), List.of()).contains(SystemTree.key(path));
    }

    /** Writes down that the generated file at {@code path} is gone from {@code disk}; false when it was already. */
    public static boolean remove(final ItemStack disk, final String path) {
        final Set<String> now = of(disk);
        if (now.size() >= MOST || !now.add(SystemTree.key(path))) {
            return false;
        }
        disk.set(ComputingComponents.REMOVED_FILES.get(), List.copyOf(now));
        return true;
    }

    /**
     * Gives back the generated file {@code parked} stands for, that went from {@code disk} with corruption, as a Defrag
     * or a mirror's repair does: the system makes it again, so nothing is written for it. So is one the system has made
     * again already, installed once more since, whose parked file is as empty as every one of these is. False when it
     * was not one, and its content is to be written.
     */
    public static boolean giveBack(final ItemStack disk, final StoredFile parked) {
        final String key = SystemTree.key(parked.path());
        if (removed(disk, parked.path())) {
            return restoreWhere(disk, key::equals);
        }
        return parked.content().isEmpty() && madeBySystem(disk, key);
    }

    /** Puts every deleted file back, as installing the system again does. */
    public static void restoreAll(final ItemStack disk) {
        disk.remove(ComputingComponents.REMOVED_FILES.get());
    }

    /** Puts back every deleted file whose path, as {@link SystemTree#key} has it, {@code which} picks; true if any. */
    public static boolean restoreWhere(final ItemStack disk, final Predicate<String> which) {
        final Set<String> now = of(disk);
        if (!now.removeIf(which)) {
            return false;
        }
        write(disk, now);
        return true;
    }

    /**
     * Puts back the system's logs, temporary files and prefetches, which it writes again as it starts: deleting
     * one costs nothing but the file.
     */
    public static void restoreLogs(final ItemStack disk, final Platform platform, final boolean classicQuince) {
        final Set<String> now = of(disk);
        boolean changed = false;
        for (final SystemTree.SystemFile file : SystemTree.files(platform, classicQuince)) {
            if (file.role() == SystemTree.Role.LOG) {
                changed |= now.remove(SystemTree.key(file.path()));
            }
        }
        if (changed) {
            write(disk, now);
        }
    }

    /**
     * What the system on {@code disk} goes without: the role of every one of its files deleted, the start's own among
     * them. A system's fonts, cursors, sounds and wallpaper are all gone with any one of them.
     */
    public static Set<SystemTree.Role> missingRoles(final ItemStack disk, final Platform platform,
                                                    final boolean classicQuince) {
        // Asked every tick of a running machine, so a disk nothing was deleted from answers at once.
        final List<String> stored = disk.get(ComputingComponents.REMOVED_FILES.get());
        if (stored == null || stored.isEmpty()) {
            return Set.of();
        }
        final Set<String> gone = new LinkedHashSet<>(stored);
        final Set<SystemTree.Role> out = EnumSet.noneOf(SystemTree.Role.class);
        for (final SystemTree.SystemFile file : SystemTree.files(platform, classicQuince)) {
            if (file.role() != SystemTree.Role.NONE && file.role() != SystemTree.Role.LOG
                    && gone.contains(SystemTree.key(file.path()))) {
                out.add(file.role());
            }
        }
        return out;
    }

    /** The first file the start needs that was deleted from {@code disk}, in the order the start looks; or null. */
    public static SystemTree.SystemFile firstEssentialGone(final ItemStack disk, final Platform platform,
                                                           final boolean classicQuince) {
        final Set<String> gone = of(disk);
        if (gone.isEmpty()) {
            return null;
        }
        for (final SystemTree.SystemFile file : SystemTree.essential(platform, classicQuince)) {
            if (gone.contains(SystemTree.key(file.path()))) {
                return file;
            }
        }
        return null;
    }

    /** The roles as names, for a payload: {@code shell}, {@code network} and the rest. */
    public static List<String> names(final Set<SystemTree.Role> roles) {
        final List<String> out = new ArrayList<>(roles.size());
        for (final SystemTree.Role role : roles) {
            out.add(role.name().toLowerCase(Locale.ROOT));
        }
        return out;
    }

    /* Whether a system on the disk makes the file of that key itself. */
    private static boolean madeBySystem(final ItemStack disk, final String key) {
        for (final ResourceLocation id : OsDisks.systemsOn(disk).ids()) {
            final OsDef os = OsRegistry.getOs(id);
            if (os == null) {
                continue;
            }
            final boolean classic = os.platform() == Platform.QUINCE && QuinceFamily.classic(os.familyRank());
            for (final SystemTree.SystemFile file : SystemTree.files(os.platform(), classic)) {
                if (SystemTree.key(file.path()).equals(key)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void write(final ItemStack disk, final Set<String> paths) {
        if (paths.isEmpty()) {
            disk.remove(ComputingComponents.REMOVED_FILES.get());
        } else {
            disk.set(ComputingComponents.REMOVED_FILES.get(), List.copyOf(paths));
        }
    }
}
