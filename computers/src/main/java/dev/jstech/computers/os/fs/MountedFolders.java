/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.PartitionTable;
import dev.jstech.computers.registry.ComputingComponents;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The folders of a system that are on a partition of their own (computers/docs/design/storage-devices.md): {@code
 * /home} on one, {@code /var} on another, each of the disk the system is on. What is read and written of the system's
 * disk is one tree, as a Unix shows it; what lies in such a folder is kept on its own partition, weighs there, and
 * finds its room there, so filling one leaves the others as they were and installing the system again leaves it alone.
 */
public final class MountedFolders {

    /* The trees put together last, by the system's own files: read for every file asked for, and made only as they change. */
    private static final Map<UUID, Joined> LATEST = new LinkedHashMap<>(16, 0.75F, true) {

        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(final Map.Entry<UUID, Joined> eldest) {
            return this.size() > MOST_KEPT;
        }
    };
    private static final int MOST_KEPT = 64;

    private MountedFolders() {
    }

    /** A tree and what it was put together from. */
    private record Joined(FilesystemContents own, List<FilesystemContents> parts, FilesystemContents whole) {
    }

    /** The folders of the system on that volume that are partitions of their own, each with the partition's number. */
    public static Map<String, Integer> of(final ItemStack volume) {
        return volume.getOrDefault(ComputingComponents.MOUNTED_FOLDERS.get(), Map.of());
    }

    /** Has those folders of the system on that volume be those partitions of its disk; none for an empty map. */
    public static void set(final ItemStack volume, final Map<String, Integer> folders) {
        if (folders.isEmpty()) {
            volume.remove(ComputingComponents.MOUNTED_FOLDERS.get());
        } else {
            volume.set(ComputingComponents.MOUNTED_FOLDERS.get(), Map.copyOf(folders));
        }
    }

    /** The volume a file of that path is kept on: its folder's own partition, or the system's. */
    public static ItemStack volumeOf(final ItemStack system, final String path) {
        final String folder = folderOf(system, path);
        return folder == null ? system : DiskPartitions.view(system, of(system).get(folder));
    }

    /** What is free where a file of that path is kept: {@code free} on the system's own volume. */
    static long freeFor(final ItemStack system, final String path, final long free) {
        return folderOf(system, path) == null ? free : OsDisks.systemDiskFreeWeight(volumeOf(system, path));
    }

    /**
     * The one tree of a system, its own files with those of its folders' partitions in their places.
     *
     * @param files what a set of files in the world's save holds, by its id
     */
    static FilesystemContents joined(final ItemStack system, final FilesystemContents own,
                                     final Function<UUID, FilesystemContents> files) {
        final Map<String, Integer> folders = there(system);
        if (folders.isEmpty()) {
            return own;
        }
        // None for a system's partition just formatted: it has no file yet, and what its folders keep is there already.
        final UUID id = system.get(ComputingComponents.FILES_ID.get());
        final PartitionTable table = DiskPartitions.table(system);
        final List<String> names = folders.keySet().stream().sorted().toList();
        final List<FilesystemContents> parts = new ArrayList<>();
        for (final String name : names) {
            final Optional<? extends UUID> kept = table.heldBy(folders.get(name)).get(ComputingComponents.FILES_ID.get());
            parts.add(kept == null || kept.isEmpty() ? FilesystemContents.EMPTY : files.apply(kept.get()));
        }
        final Joined last = id == null ? null : LATEST.get(id);
        if (last != null && last.own() == own && same(last.parts(), parts)) {
            return last.whole();
        }
        final Map<String, StoredFile> all = new LinkedHashMap<>(own.files());
        final Set<String> places = new LinkedHashSet<>(own.directories());
        for (int i = 0; i < names.size(); i++) {
            final String under = names.get(i) + "/";
            // What the system itself has of such a folder is out of sight for as long as the partition is over it.
            all.keySet().removeIf(path -> path.startsWith(under));
            places.removeIf(path -> path.startsWith(under));
            places.add(names.get(i));
            parts.get(i).files().forEach((path, file) -> all.put(under + path, file.at(under + path, file.type())));
            parts.get(i).directories().forEach(path -> places.add(under + path));
        }
        final FilesystemContents whole = new FilesystemContents(all, places);
        if (id != null) {
            LATEST.put(id, new Joined(own, List.copyOf(parts), whole));
        }
        return whole;
    }

    /**
     * Writes what of a system's tree lies in its folders' partitions onto those, and answers what is left to keep on
     * the system's own.
     */
    static FilesystemContents parted(final ItemStack system, final FilesystemContents whole) {
        final Map<String, Integer> folders = there(system);
        if (folders.isEmpty()) {
            return whole;
        }
        final Map<String, StoredFile> own = new LinkedHashMap<>(whole.files());
        final Set<String> places = new LinkedHashSet<>(whole.directories());
        for (final Map.Entry<String, Integer> folder : folders.entrySet()) {
            final String under = folder.getKey() + "/";
            final Map<String, StoredFile> theirs = new LinkedHashMap<>();
            final Set<String> inside = new LinkedHashSet<>();
            whole.files().forEach((path, file) -> {
                if (path.startsWith(under)) {
                    theirs.put(path.substring(under.length()), file.at(path.substring(under.length()), file.type()));
                    own.remove(path);
                }
            });
            whole.directories().forEach(path -> {
                if (path.startsWith(under)) {
                    inside.add(path.substring(under.length()));
                    places.remove(path);
                }
            });
            places.add(folder.getKey());
            final ItemStack volume = DiskPartitions.view(system, folder.getValue());
            final FilesystemContents next = new FilesystemContents(theirs, inside);
            if (!volume.isEmpty() && !DiskFiles.of(volume).equals(next)) {
                DiskFiles.set(volume, next);
                DiskPartitions.commit(system, volume);
            }
        }
        return new FilesystemContents(own, places);
    }

    /* The folder on a partition of its own that path lies in, or null when it lies on the system's. */
    @Nullable
    private static String folderOf(final ItemStack system, final String path) {
        for (final String folder : there(system).keySet()) {
            if (path.startsWith(folder + "/")) {
                return folder;
            }
        }
        return null;
    }

    /*
     * The folders whose partitions are there to be used. One deleted from another system leaves its folder on the
     * system's own partition again, where what is written in it is kept rather than lost.
     */
    private static Map<String, Integer> there(final ItemStack system) {
        final Map<String, Integer> told = of(system);
        if (told.isEmpty() || !DiskPartitions.written(system)) {
            return Map.of();
        }
        final DiskLayout layout = DiskPartitions.layout(system);
        final Map<String, Integer> out = new LinkedHashMap<>();
        told.forEach((folder, number) -> {
            final PartitionEntry partition = layout.find(number);
            if (partition != null && partition.holdsData()) {
                out.put(folder, number);
            }
        });
        return out;
    }

    private static boolean same(final List<FilesystemContents> some, final List<FilesystemContents> others) {
        for (int i = 0; i < some.size(); i++) {
            if (i >= others.size() || some.get(i) != others.get(i)) {
                return false;
            }
        }
        return some.size() == others.size();
    }
}
