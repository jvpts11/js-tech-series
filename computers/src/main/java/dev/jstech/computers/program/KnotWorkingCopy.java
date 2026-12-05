/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.item.ItemStack;

/**
 * A folder on a machine's disk as Knot reads it: a working copy of one repository the hub keeps under the folder's
 * name. Its files are read the whole way down, but for what a build writes, and set beside what the repository holds
 * to say which came new and which changed.
 */
public final class KnotWorkingCopy {

    /** The folders a build writes, which are not source and stay out of a repository. */
    private static final Set<String> BUILT = Set.of("bin", "obj");
    /** How many files a working copy is read for at most. */
    private static final int MOST_FILES = 128;

    private KnotWorkingCopy() {
    }

    /**
     * The files of {@code folder} and of every folder in it, by their paths inside it ({@code src/Silo.sgs}), with
     * their text; what a build wrote is left out.
     */
    public static Map<String, String> read(final ItemStack disk, final FilesystemKind kind, final String folder) {
        final Map<String, String> out = new LinkedHashMap<>();
        readInto(disk, kind, folder, folder.isEmpty() ? "" : folder + "/", out);
        return out;
    }

    private static void readInto(final ItemStack disk, final FilesystemKind kind, final String dir,
                                 final String root, final Map<String, String> out) {
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, dir, kind)) {
            if (out.size() >= MOST_FILES || entry.type().virtualProjection()) {
                continue;
            }
            DiskFilesystem.read(disk, entry.path()).ifPresent(text -> out.put(entry.path().substring(root.length()),
                    text));
        }
        for (final String sub : DiskFilesystem.listDirs(disk, dir, kind)) {
            final String name = sub.substring(sub.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
            if (!BUILT.contains(name) && sub.startsWith(root)) {
                readInto(disk, kind, sub, root, out);
            }
        }
    }

    /**
     * What the working copy changed against the repository named {@code top}: a file the repository does not have
     * came new, one whose text differs from its newest revision changed, one the repository has and the folder
     * does not was deleted.
     */
    public static List<KnotRepository.Changed> changes(final KnotRepository repository, final String top,
                                                       final Map<String, String> local) {
        final List<KnotRepository.Changed> out = new ArrayList<>();
        for (final Map.Entry<String, String> file : local.entrySet()) {
            final String head = repository.head(top + "/" + file.getKey());
            if (head == null) {
                out.add(new KnotRepository.Changed(file.getKey(), KnotRepository.Changed.ADDED));
            } else if (!head.equals(file.getValue())) {
                out.add(new KnotRepository.Changed(file.getKey(), KnotRepository.Changed.MODIFIED));
            }
        }
        final String prefix = top + "/";
        for (final String kept : repository.files()) {
            if (kept.startsWith(prefix) && !local.containsKey(kept.substring(prefix.length()))
                    && !repository.head(kept).isEmpty()) {
                out.add(new KnotRepository.Changed(kept.substring(prefix.length()), KnotRepository.Changed.DELETED));
            }
        }
        return out;
    }

    /** The type a file is written as, by its extension. */
    public static FileType typeOf(final String path) {
        final int dot = path.lastIndexOf('.');
        return FileType.of(dot >= 0 && dot < path.length() - 1
                ? path.substring(dot + 1).toLowerCase(Locale.ROOT) : "");
    }
}
