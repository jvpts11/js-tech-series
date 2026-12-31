/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A folder on a machine's disk, for Knot to work on: read as it is, written with the machine's own room and hour. */
public final class DiskFolder implements IKnotFiles {

    private final IOsHost machine;
    private final ItemStack disk;
    private final FilesystemKind kind;
    private final String root;
    private final long now;
    /** The folders a build writes, which are not source and stay out of a repository. */
    private static final Set<String> BUILT = Set.of("bin", "obj", "out");

    /**
     * The folder {@code root} of a machine's system disk.
     *
     * @param now the world's day time, which what is written is dated with
     */
    public DiskFolder(final IOsHost machine, final FilesystemKind kind, final String root, final long now) {
        this.machine = machine;
        this.disk = machine.systemDisk();
        this.kind = kind;
        this.root = root.isEmpty() ? "" : root + "/";
        this.now = now;
    }

    /** The nearest folder at or above {@code folder} that has a repository in it, or null. */
    @Nullable
    public static String above(final IOsHost machine, final String folder) {
        String at = folder;
        while (true) {
            if (DiskFilesystem.exists(machine.systemDisk(), (at.isEmpty() ? "" : at + "/") + KnotFolder.OWN + "/HEAD")) {
                return at;
            }
            if (at.isEmpty()) {
                return null;
            }
            at = at.contains("/") ? at.substring(0, at.lastIndexOf('/')) : "";
        }
    }

    @Nullable
    @Override
    public String read(final String path) {
        return DiskFilesystem.read(this.disk, this.root + path).orElse(null);
    }

    @Override
    public boolean write(final String path, final String text) {
        final String whole = this.root + path;
        final int slash = whole.lastIndexOf('/');
        if (slash > 0) {
            DiskFilesystem.mkdirs(this.disk, whole.substring(0, slash), this.kind);
        }
        // A setup's program or its autorun.inf, which a build made, is kept as what it holds: it is no medium's own.
        final boolean done = DiskFilesystem.write(this.disk, whole, FileType.madeAs(path, text), text,
                this.machine.systemDiskFreeWeight(), this.kind, this.now) == DiskFilesystem.WriteResult.OK;
        this.machine.setChanged();
        return done;
    }

    @Override
    public void delete(final String path) {
        DiskFilesystem.delete(this.disk, this.root + path);
        this.machine.setChanged();
    }

    @Override
    public Set<String> sources() {
        final Set<String> out = new LinkedHashSet<>();
        this.into(this.root.isEmpty() ? "" : this.root.substring(0, this.root.length() - 1), out);
        return out;
    }

    @Override
    public void clear() {
        final String folder = this.root.isEmpty() ? "" : this.root.substring(0, this.root.length() - 1);
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(this.disk, folder, this.kind)) {
            DiskFilesystem.delete(this.disk, entry.path());
        }
        for (final String sub : DiskFilesystem.listDirs(this.disk, folder, this.kind)) {
            DiskFilesystem.rmdir(this.disk, sub, this.kind);
        }
        this.machine.setChanged();
    }

    private void into(final String folder, final Set<String> out) {
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(this.disk, folder, this.kind)) {
            if (!entry.type().virtualProjection()) {
                out.add(entry.path().substring(this.root.length()));
            }
        }
        for (final String sub : DiskFilesystem.listDirs(this.disk, folder, this.kind)) {
            final String name = sub.substring(sub.lastIndexOf('/') + 1).toLowerCase(Locale.ROOT);
            if (!BUILT.contains(name) && !name.equals(KnotFolder.OWN) && sub.startsWith(this.root)) {
                this.into(sub, out);
            }
        }
    }
}
