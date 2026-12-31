/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.registry.ComputingComponents;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

/**
 * The files on a disk, a medium or a volume: the one way to read and write them. They are kept in the world's save
 * under the id the item carries ({@link DiskFileStore}), and the item carries only that id and a summary of them for
 * its tooltip ({@link FilesSummary}). A disk keeps its files wherever it goes, as it did when they rode on it, without
 * the thousands of them going into the chunk and to every player who opens the machine it is in.
 *
 * <p>Files are read and written on the server's thread, as everything that changes the world is. Off it (a client, a
 * render pass) a disk reads as holding none, and the summary is what there is to show; a disk made there, as a
 * creative tab makes one with a system on it, carries its files on the item until the server first reads them.
 *
 * <p>A copy of a disk's item names the same id, so both read the same files until the two are told apart
 * ({@code MachineIdentities}): in one player's pockets, or once each is in a machine or a drive, the copy takes files
 * of its own, as they stood. Copying a disk onto another, as a disc copier does, writes the files under the other's
 * own id.
 */
public final class DiskFiles {

    /* Whether what is worked on now is a draft: see {@link #drafting}. Only the server's thread reads or writes it. */
    private static boolean draft;

    private DiskFiles() {
    }

    /**
     * Does {@code work} on copies of disks to see what would come of it, writing nothing into the world's save: the
     * files it writes ride on the copies, as on a disk made off the server, and are kept in the save when the server
     * first reads one of them as a disk. The same work on the same disks gives the same stacks each time, and the
     * disks the copies were made of keep their files as they are meanwhile. For a machine that shows, and compares,
     * what it is about to write.
     */
    public static <T> T drafting(final Supplier<T> work) {
        final boolean before = draft;
        draft = true;
        try {
            return work.get();
        } finally {
            draft = before;
        }
    }

    /**
     * The files on {@code disk}; none on a disk nothing was written to. Off the server's thread, only those riding on
     * the item, which a disk made there carries.
     */
    public static FilesystemContents of(final ItemStack disk) {
        if (disk.isEmpty()) {
            return FilesystemContents.EMPTY;
        }
        final DiskFileStore store = store();
        if (store == null) {
            return disk.getOrDefault(ComputingComponents.FILESYSTEM.get(), FilesystemContents.EMPTY);
        }
        if (draft) {
            final FilesystemContents carried = disk.get(ComputingComponents.FILESYSTEM.get());
            if (carried != null) {
                return carried;
            }
        } else {
            moveFromTheItem(disk);
        }
        final UUID id = disk.get(ComputingComponents.FILES_ID.get());
        final FilesystemContents own = id == null ? FilesystemContents.EMPTY : store.files(id);
        // A copy being worked on has its partitions' files as they are; only what is written stays a draft.
        return MountedFolders.joined(disk, own, store::files);
    }

    /**
     * Writes {@code files} as the files on {@code disk}, and its summary onto the item. Off the server's thread, as a
     * creative tab's disk with a system on it is made, they ride on the item, as a disk's files did, until the server
     * first reads them and keeps them in the world's save; each copy taken from the tab is then a disk of its own.
     */
    public static void set(final ItemStack disk, final FilesystemContents files) {
        final DiskFileStore store = store();
        final boolean none = files.files().isEmpty() && files.directories().isEmpty();
        if (store == null) {
            carry(disk, files, none);
            return;
        }
        if (draft) {
            carry(disk, files, none);
            // A draft emptied of the files its disk has in the save says so itself, or they would be read there.
            if (none && disk.has(ComputingComponents.FILES_ID.get())) {
                disk.set(ComputingComponents.FILESYSTEM.get(), FilesystemContents.EMPTY);
            }
            return;
        }
        final FilesystemContents own = MountedFolders.parted(disk, files);
        disk.remove(ComputingComponents.FILESYSTEM.get());
        UUID id = disk.get(ComputingComponents.FILES_ID.get());
        if (none) {
            if (id != null) {
                store.put(id, FilesystemContents.EMPTY);
            }
            disk.remove(ComputingComponents.FILES_SUMMARY.get());
            return;
        }
        if (id == null) {
            id = UUID.randomUUID();
            disk.set(ComputingComponents.FILES_ID.get(), id);
        }
        store.put(id, own);
        disk.set(ComputingComponents.FILES_SUMMARY.get(),
                FilesSummary.of(own, own.usedWeight(DiskFilesystem.eraOf(disk))));
    }

    /** Empties {@code disk} of its files, as formatting it does; what a partition of its folders keeps stays there. */
    public static void clear(final ItemStack disk) {
        MountedFolders.set(disk, Map.of());
        set(disk, FilesystemContents.EMPTY);
    }

    /** Whether {@code disk} holds any file: its files on the server's thread, its summary off it. */
    public static boolean hasFiles(final ItemStack disk) {
        return store() != null ? !of(disk).files().isEmpty() : !summary(disk).isEmpty();
    }

    /** What the files on {@code disk} weigh on it: worked out on the server's thread, as summed up off it. */
    public static long weight(final ItemStack disk) {
        final DiskFileStore store = store();
        if (store == null) {
            return summary(disk).weight();
        }
        // What lies in a folder on a partition of its own weighs there, and not on the system's.
        final UUID id = MountedFolders.of(disk).isEmpty() ? null : disk.get(ComputingComponents.FILES_ID.get());
        return (id == null ? of(disk) : store.files(id)).usedWeight(DiskFilesystem.eraOf(disk));
    }

    /** What {@code disk}'s tooltip shows of its files, on either side. */
    public static FilesSummary summary(final ItemStack disk) {
        return disk.getOrDefault(ComputingComponents.FILES_SUMMARY.get(), FilesSummary.EMPTY);
    }

    /**
     * The world's tick now, which every level of it shares, for what is written to say when; none off the server's
     * thread, nor in a draft, whose stacks are the same each time the same work is done.
     */
    static long tick() {
        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return draft || server == null || !server.isSameThread() ? StoredFile.NO_TICK
                : server.overworld().getGameTime();
    }

    /* The files put on the item itself, with the summary its tooltip shows. */
    private static void carry(final ItemStack disk, final FilesystemContents files, final boolean none) {
        if (none) {
            disk.remove(ComputingComponents.FILESYSTEM.get());
            disk.remove(ComputingComponents.FILES_SUMMARY.get());
            return;
        }
        disk.set(ComputingComponents.FILESYSTEM.get(), files);
        disk.set(ComputingComponents.FILES_SUMMARY.get(),
                FilesSummary.of(files, files.usedWeight(DiskFilesystem.eraOf(disk))));
    }

    /*
     * A disk saved while its files rode on it hands them to the world's save the first time they are read, and the
     * component comes off: from then on it is a small item like any other.
     */
    private static void moveFromTheItem(final ItemStack disk) {
        final FilesystemContents carried = disk.get(ComputingComponents.FILESYSTEM.get());
        if (carried != null) {
            set(disk, carried);
        }
    }

    /* The running server's store, or null off the server's thread. */
    @Nullable
    private static DiskFileStore store() {
        final MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread() ? DiskFileStore.get(server) : null;
    }
}
