/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.vm.listing.PackedListing;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Server-side filesystem API over the files of a disk's {@link ItemStack}, as {@link DiskFiles} keeps them in the
 * world's save under the id the stack carries.
 *
 * <p>Every operation reads and writes the disk's files through {@link DiskFiles}, which also writes the summary on the
 * stack in place; the caller is responsible for propagating the mutated stack back to the inventory if needed.
 *
 * <p>The {@link #list} method includes both real stored files and the read-only
 * {@link StorageProjection} that mirrors the disk's item/fluid storage as {@code .dat} entries.
 * The {@link #read} and {@link #delete} methods reject {@code .dat} entries, since items leave only via
 * the Network Interactor.
 */
public final class DiskFilesystem {

    /* How far past the world's tick a file's may be and still be of this world, written over and over within one. */
    private static final long SAME_TICK = 1_000L;

    /**
     * The hardware era a volume was made for, which decides what its files' bytes weigh: a drive's own era,
     * a medium's format era, and the standard era for anything else.
     */
    public static Era eraOf(final ItemStack volume) {
        if (HardwareRegistry.disk(volume) instanceof DiskSpec disk) {
            return disk.era();
        }
        if (volume.getItem() instanceof FormattedMediaItem medium) {
            return medium.format().era();
        }
        return HardwareEra.STANDARD;
    }

    /**
     * The weight of every file on {@code volume}, in mB-equivalents at the volume's own era; off the server's thread,
     * as its item sums it up for a tooltip.
     */
    public static long filesWeight(final ItemStack volume) {
        return DiskFiles.weight(volume);
    }

    /**
     * What the file at {@code path} weighs on {@code volume}, in mB-equivalents, or 0 when there is none: the room a
     * write over it hands back.
     */
    public static long weightOf(final ItemStack volume, final String path) {
        final StoredFile file = DiskFiles.of(volume).files().get(path);
        return file == null ? 0L : file.weight(eraOf(volume));
    }

    private DiskFilesystem() {
    }

    // FileEntry

    /**
     * A single entry returned by {@link #list}: the file path, type, disk-space weight in
     * mB-equivalents, and a flag indicating whether the entry is read-only (e.g. a {@code .dat}
     * projection).
     *
     * @param path     the full path within the volume
     * @param type     the file type
     * @param weight   space consumed on disk in mB-equivalents
     * @param readOnly true if the entry cannot be written or deleted via this API
     * @param modified the world's day time (total ticks) the file was last written, as the machines' clocks have it;
     *                 {@code 0} means unknown
     */
    public record FileEntry(String path, FileType type, long weight, boolean readOnly, long modified) {

        /** A file entry with an unknown modification time (0), e.g. a virtual {@code .dat} projection. */
        public FileEntry(final String path, final FileType type, final long weight, final boolean readOnly) {
            this(path, type, weight, readOnly, 0L);
        }
    }

    // WriteResult

    /**
     * The outcome of a {@link #write} call.
     */
    public enum WriteResult {
        /** The file was written (created or overwritten) successfully. */
        OK,
        /** The path is syntactically invalid for the given {@link FilesystemKind}, or already names a folder. */
        INVALID_PATH,
        /** The file's size would exceed the available free-weight budget. */
        DISK_FULL,
        /** The file would be longer than a file holds ({@link StoredFile#MOST_CHARS}). */
        TOO_LARGE,
        /**
         * The requested {@link FileType} is a virtual projection ({@link FileType#virtualProjection()}
         * returns true) and cannot be written as a real file.
         */
        READ_ONLY
    }

    // list

    /**
     * Lists the files visible in the given directory of a disk.
     *
     * <p>The result combines:
     * <ol>
     *   <li>Real files from the disk's files, filtered to {@code dir}:
     *       <ul>
     *         <li>In {@link FilesystemKind#FLAT} mode, {@code dir} is ignored and all files are
     *             listed at the root.</li>
     *         <li>In {@link FilesystemKind#HIERARCHICAL} mode, only files whose parent directory
     *             equals {@code dir} are included.</li>
     *       </ul>
     *   </li>
     *   <li>Read-only {@code .dat} projection of the disk's storage volume (its stored items):
     *       <ul>
     *         <li>In {@link FilesystemKind#FLAT} mode, {@code .dat} entries are placed at the root.</li>
     *         <li>In {@link FilesystemKind#HIERARCHICAL} mode, {@code .dat} entries are placed
     *             under a {@code Storage/} directory; they appear only when {@code dir} equals
     *             {@code "Storage"}.</li>
     *       </ul>
     *   </li>
     * </ol>
     *
     * <p>Returns an empty list if the kind is {@link FilesystemKind#NONE}.
     *
     * @param disk  the disk {@link ItemStack} to read from
     * @param dir   the directory to list; ignored for FLAT; use {@code ""} for the root in HIERARCHICAL
     * @param kind  the filesystem model in use
     * @return an unmodifiable list of visible entries
     */
    public static List<FileEntry> list(final ItemStack disk, final String dir, final FilesystemKind kind) {
        if (kind == FilesystemKind.NONE) {
            return List.of();
        }

        final FilesystemContents fs = DiskFiles.of(disk);
        final Era era = eraOf(disk);

        final List<FileEntry> result = new ArrayList<>();

        if (kind == FilesystemKind.FLAT) {
            // All real files live at the root; dir is ignored.
            for (final StoredFile file : fs.files().values()) {
                result.add(new FileEntry(file.path(), file.type(), file.weight(era), false, file.modified()));
            }
            // .dat projection also at root for FLAT.
            result.addAll(StorageProjection.project(DriveVolumes.contents(disk)));
        } else {
            // HIERARCHICAL: include real files whose parent dir matches.
            for (final StoredFile file : fs.files().values()) {
                if (dir.equals(FsPaths.parentDir(file.path()))) {
                    result.add(new FileEntry(file.path(), file.type(), file.weight(era), false, file.modified()));
                }
            }
            // .dat projection lives under "Storage/"; include only when dir == "Storage".
            if ("Storage".equals(dir)) {
                result.addAll(StorageProjection.project(DriveVolumes.contents(disk)));
            }
        }

        return List.copyOf(result);
    }

    // read

    /**
     * Reads the content of a real user file at {@code path} on the disk.
     *
     * <p>Returns {@link Optional#empty()} if:
     * <ul>
     *   <li>the path does not exist among the disk's files, or</li>
     *   <li>the file's type is a virtual projection (i.e. a {@code .dat} entry, where items only
     *       leave storage via the Network Interactor).</li>
     * </ul>
     *
     * @param disk the disk {@link ItemStack} to read from
     * @param path the full path of the file
     * @return the file's content, or empty if not readable
     */
    public static Optional<String> read(final ItemStack disk, final String path) {
        // One of the kinds a machine seals carries its seal wherever it goes from here, also one from before seals.
        return stored(disk, path).map(file -> MachineSeal.sealed(file.type(), file.content()));
    }

    /**
     * The file at {@code path} as the disk stores it, with its size and the tick it last changed; none for a path
     * that holds no file of its own, or a virtual {@code .dat} projection.
     */
    public static Optional<StoredFile> stored(final ItemStack disk, final String path) {
        final FilesystemContents fs = DiskFiles.of(disk);
        final StoredFile file = fs.files().get(path);
        return file == null || file.type().virtualProjection() ? Optional.empty() : Optional.of(file);
    }

    // write

    /**
     * Creates or overwrites a file at {@code path} on the disk.
     *
     * <p>Checks are applied in this order:
     * <ol>
     *   <li>If {@code path} is not valid for {@code kind} ({@link FsPaths#isValidPath}),
     *       returns {@link WriteResult#INVALID_PATH} without mutation.</li>
     *   <li>If {@code type} is a virtual projection ({@link FileType#virtualProjection()}), or the content is not
     *       what a file of that type may hold (a recording the server does not keep, or a recording's lines under
     *       another type), returns {@link WriteResult#READ_ONLY} without mutation.</li>
     *   <li>If the content is longer than a file holds ({@link StoredFile#MOST_CHARS}), returns
     *       {@link WriteResult#TOO_LARGE} without mutation.</li>
     *   <li>If the file's byte cost ({@link FsPaths#sizeMbEq} of {@link StoredFile#bytesOf})
     *       exceeds {@code freeWeight}, returns {@link WriteResult#DISK_FULL} without
     *       mutation.</li>
     *   <li>Otherwise, updates the files of {@code disk} and returns
     *       {@link WriteResult#OK}.</li>
     * </ol>
     *
     * @param disk       the disk {@link ItemStack} to write to (mutated on success)
     * @param path       the full file path
     * @param type       the file type
     * @param content    the file content (UTF-8 text)
     * @param freeWeight available space in mB-equivalents for this write
     * @param kind       the filesystem model in use
     * @return the result of the write attempt
     */
    public static WriteResult write(final ItemStack disk, final String path, final FileType type,
                                    final String content, final long freeWeight,
                                    final FilesystemKind kind) {
        return write(disk, path, type, content, freeWeight, kind, 0L, StoredFile.NO_TICK);
    }

    /**
     * As {@link #write(ItemStack, String, FileType, String, long, FilesystemKind)}, but stamps the file's
     * modification time with {@code now}, the world's day time, which is what the machine's clock shows; pass
     * {@code 0} for an unknown time. The world's own tick is written down beside it, for the programs that ask when
     * the file changed.
     */
    public static WriteResult write(final ItemStack disk, final String path, final FileType type,
                                    final String content, final long freeWeight,
                                    final FilesystemKind kind, final long now) {
        return write(disk, path, type, content, freeWeight, kind, now, tickAfter(DiskFiles.of(disk).files().get(path)));
    }

    private static WriteResult write(final ItemStack disk, final String path, final FileType type,
                                     final String content, final long freeWeight, final FilesystemKind kind,
                                     final long now, final long tick) {
        if (!FsPaths.isValidPath(path, kind)) {
            return WriteResult.INVALID_PATH;
        }
        if (type.virtualProjection() || installerLocked(disk) || !holdsItsKind(type, content)) {
            return WriteResult.READ_ONLY;
        }
        // A program with a long listing is kept packed, which whatever reads a program opens.
        final String kept = PackedListing.fitted(content, StoredFile.PART_CHARS);
        if (kept.length() > StoredFile.mostOf(kept) || overItsFileSystem(disk, StoredFile.bytesOf(type, kept))) {
            return WriteResult.TOO_LARGE;
        }
        final long cost = FsPaths.sizeMbEq(StoredFile.bytesOf(type, kept), eraOf(disk));
        if (cost > MountedFolders.freeFor(disk, path, freeWeight)) {
            return WriteResult.DISK_FULL;
        }
        final FilesystemContents current = DiskFiles.of(disk);
        if (namesAFolder(current, path) || standsUnderAFile(current, path)) {
            return WriteResult.INVALID_PATH;
        }
        final FilesystemContents updated = current.with(new StoredFile(path, type, kept, now, tick));
        if (overfull(updated)) {
            return WriteResult.DISK_FULL;
        }
        DiskFiles.set(disk,updated);
        return WriteResult.OK;
    }

    /**
     * Adds {@code addition} at the end of the file at {@code path}, making the file when there is none, with the same
     * checks as {@link #write(ItemStack, String, FileType, String, long, FilesystemKind, long)}, except that only what
     * the file grows by has to fit in {@code freeWeight}.
     *
     * @param now the world's day time the file is stamped with, or {@code 0} for an unknown time
     */
    public static WriteResult append(final ItemStack disk, final String path, final FileType type,
                                     final String addition, final long freeWeight,
                                     final FilesystemKind kind, final long now) {
        if (!FsPaths.isValidPath(path, kind)) {
            return WriteResult.INVALID_PATH;
        }
        // A recording is only ever the song it names: nothing is added to the end of one.
        if (type.virtualProjection() || type.recording() || installerLocked(disk)) {
            return WriteResult.READ_ONLY;
        }
        final FilesystemContents current = DiskFiles.of(disk);
        final StoredFile had = current.files().get(path);
        if (had != null && (had.type().virtualProjection() || had.type().recording())) {
            return WriteResult.READ_ONLY;
        }
        /*
         * A file that is already there is neither a folder nor under a file, so only a new one is looked for among
         * the others: a line added to a log does not read the name of every file on its disk.
         */
        if (had == null && (namesAFolder(current, path) || standsUnderAFile(current, path))) {
            return WriteResult.INVALID_PATH;
        }
        if ((long) (had == null ? 0 : had.content().length()) + addition.length() > StoredFile.MOST_CHARS) {
            return WriteResult.TOO_LARGE;
        }
        final long held = had == null ? 0L : had.byteSize();
        final long added = addition.getBytes(StandardCharsets.UTF_8).length;
        if (overItsFileSystem(disk, held + added)) {
            return WriteResult.TOO_LARGE;
        }
        final long grows = FsPaths.sizeMbEq(held + added, eraOf(disk)) - FsPaths.sizeMbEq(held, eraOf(disk));
        if (grows > MountedFolders.freeFor(disk, path, freeWeight)) {
            return WriteResult.DISK_FULL;
        }
        final StoredFile file = had == null ? new StoredFile(path, type, addition, now, tickAfter(null))
                : had.at(path, type).grown(addition, added, now, tickAfter(had));
        if (!holdsItsKind(type, file.content())) {
            return WriteResult.READ_ONLY;
        }
        final FilesystemContents updated = current.with(file);
        if (overfull(updated)) {
            return WriteResult.DISK_FULL;
        }
        DiskFiles.set(disk,updated);
        return WriteResult.OK;
    }

    // delete

    /**
     * Whether {@code volume} is an install medium: a stamp on blank media whose whole listing is a
     * projection. Nothing is ever written to, removed from or moved on one, so a setup disc can neither
     * be damaged nor turned into a place to hide files.
     */
    static boolean installerLocked(final ItemStack volume) {
        if (!(volume.getItem() instanceof MediaItem)) {
            return false;
        }
        final MediaKind kind =
                MediaItem.kind(volume);
        return kind != MediaKind.DATA
                && MediaItem.payload(volume) != null;
    }

    /**
     * Deletes a real file at {@code path} from the disk.
     *
     * <p>Returns {@code false}, without mutation, if the path does not exist as a real stored
     * file or if the path corresponds to a {@code .dat} virtual projection (items cannot be removed
     * this way; use the Network Interactor instead).
     *
     * @param disk the disk {@link ItemStack} to modify
     * @param path the full path of the file to delete
     * @return true if the file was found and removed; false otherwise
     */
    public static boolean delete(final ItemStack disk, final String path) {
        if (installerLocked(disk)) {
            return false;
        }
        final FilesystemContents fs = DiskFiles.of(disk);
        final StoredFile file = fs.files().get(path);
        // Guard: never delete a .dat entry (virtual projection) or a missing file.
        if (file == null || file.type().virtualProjection()) {
            return false;
        }
        DiskFiles.set(disk,fs.without(path));
        return true;
    }

    // exists

    /**
     * Returns {@code true} if a real stored file exists at {@code path} on the disk.
     *
     * <p>Virtual {@code .dat} entries are not tracked among the disk's files and
     * therefore always return {@code false} here; use {@link #list} to enumerate them.
     *
     * @param disk the disk {@link ItemStack} to query
     * @param path the full path to check
     * @return true if the path maps to a stored file
     */
    public static boolean exists(final ItemStack disk, final String path) {
        final FilesystemContents fs = DiskFiles.of(disk);
        return fs.files().containsKey(path);
    }

    /** Whether {@code path} names a folder on the disk: one made as such, or one a stored file sits under. */
    public static boolean isFolder(final ItemStack disk, final String path) {
        return !path.isEmpty() && namesAFolder(DiskFiles.of(disk), path);
    }

    /**
     * The path a new file of {@code content} should take so nothing already on the disk is overwritten:
     * {@code base + extension} when that path is free or already holds this very content, else the first of
     * {@code base_2}, {@code base_3}, ... that is. A write replaces a same-path file silently, and a recipe
     * named after its result would otherwise erase another recipe for the same result.
     */
    public static String uniquePath(final ItemStack disk, final String base, final String extension,
                                    final String content) {
        String candidate = base + extension;
        int n = 2;
        while (exists(disk, candidate) && !read(disk, candidate).map(content::equals).orElse(false)) {
            candidate = base + "_" + n++ + extension;
        }
        return candidate;
    }

    // mkdir

    /**
     * Creates an empty directory at {@code path}. Only the {@link FilesystemKind#HIERARCHICAL}
     * model supports real folders; flat and absent filesystems return {@code false}.
     *
     * <p>Returns {@code false}, without mutation, when the path is invalid for {@code kind}, or
     * when it already exists as a stored file or directory. Directories cost no disk weight, so no
     * free-space check is needed.
     *
     * @param disk the disk {@link ItemStack} (mutated on success)
     * @param path the directory path to create
     * @param kind the filesystem model in use
     * @return true if the directory was created
     */
    public static boolean mkdir(final ItemStack disk, final String path, final FilesystemKind kind) {
        if (kind != FilesystemKind.HIERARCHICAL || !FsPaths.isValidPath(path, kind) || installerLocked(disk)) {
            return false;
        }
        final FilesystemContents fs = DiskFiles.of(disk);
        if (fs.files().containsKey(path) || fs.hasDir(path)) {
            return false;
        }
        final FilesystemContents updated = fs.withDir(path);
        if (overfull(updated)) {
            return false;
        }
        DiskFiles.set(disk,updated);
        return true;
    }

    /**
     * Makes the folder at {@code path} and every folder above it that is not there yet, so a program can put a file
     * in a folder the system never laid down.
     *
     * @return whether the folder is there afterwards; false when the kind has no folders, the path is invalid or a
     *         file stands where one of the folders would go
     */
    public static boolean mkdirs(final ItemStack disk, final String path, final FilesystemKind kind) {
        if (kind != FilesystemKind.HIERARCHICAL || !FsPaths.isValidPath(path, kind) || installerLocked(disk)) {
            return false;
        }
        String at = "";
        for (final String segment : path.split("/")) {
            at = FsPaths.join(at, segment);
            final FilesystemContents fs = DiskFiles.of(disk);
            if (fs.files().containsKey(at)) {
                return false;
            }
            if (!namesAFolder(fs, at) && !mkdir(disk, at, kind)) {
                return false;
            }
        }
        return true;
    }

    // listDirs

    /**
     * Lists the immediate subdirectories of {@code dir} on a hierarchical disk.
     *
     * <p>The result is the union of explicit empty directories whose parent is {@code dir} and
     * implicit directories inferred from files nested deeper than {@code dir}. Returns an empty
     * list for {@link FilesystemKind#FLAT} and {@link FilesystemKind#NONE} (no folders).
     *
     * @param disk the disk {@link ItemStack} to read from
     * @param dir  the directory whose children to list ({@code ""} for the root)
     * @param kind the filesystem model in use
     * @return an unmodifiable list of immediate subdirectory paths
     */
    public static List<String> listDirs(final ItemStack disk, final String dir, final FilesystemKind kind) {
        if (kind != FilesystemKind.HIERARCHICAL) {
            return List.of();
        }
        final FilesystemContents fs = DiskFiles.of(disk);
        final Set<String> dirs = new LinkedHashSet<>();
        // Explicit directories whose immediate parent is `dir`.
        for (final String d : fs.directories()) {
            if (dir.equals(FsPaths.parentDir(d))) {
                dirs.add(d);
            }
        }
        // Implicit directories inferred from files nested deeper than `dir`.
        final String prefix = dir.isEmpty() ? "" : dir + "/";
        for (final String filePath : fs.files().keySet()) {
            if (!filePath.startsWith(prefix)) {
                continue;
            }
            final String remainder = filePath.substring(prefix.length());
            final int slash = remainder.indexOf('/');
            if (slash > 0) {
                dirs.add(prefix + remainder.substring(0, slash));
            }
        }
        /*
         * Virtual "Storage" directory: the .dat projection of the storage volume lives under "Storage/"
         * (see list()), but those entries come from the volume, not the disk's files, so
         * nothing else implies a "Storage" parent here. Surface it at the root when the disk holds
         * stored items, so the Files app drive tree can reach the projected .dat files.
         */
        if (dir.isEmpty() && !DriveVolumes.peek(disk).isEmpty()) {
            dirs.add("Storage");
        }
        return List.copyOf(dirs);
    }

    // rmdir

    /**
     * Removes the directory at {@code path} and everything nested under it (subdirectories and
     * files) from a hierarchical disk.
     *
     * <p>Virtual {@code .dat} entries are never stored among the disk's files, so they
     * are unaffected. Returns {@code false} when the kind is not hierarchical, the path is the root, or nothing
     * matched.
     *
     * @param disk the disk {@link ItemStack} to modify
     * @param path the directory path to remove recursively
     * @param kind the filesystem model in use
     * @return true if at least one directory or file was removed
     */
    public static boolean rmdir(final ItemStack disk, final String path, final FilesystemKind kind) {
        // An empty path is the volume's root, under which everything sits: it is never removed as a folder.
        if (kind != FilesystemKind.HIERARCHICAL || installerLocked(disk) || path.isEmpty()) {
            return false;
        }
        final FilesystemContents fs = DiskFiles.of(disk);
        FilesystemContents updated = fs;
        boolean changed = false;
        if (updated.hasDir(path)) {
            updated = updated.withoutDir(path);
            changed = true;
        }
        for (final String d : new ArrayList<>(updated.directories())) {
            if (FsPaths.isUnder(path, d)) {
                updated = updated.withoutDir(d);
                changed = true;
            }
        }
        for (final String f : new ArrayList<>(updated.files().keySet())) {
            if (FsPaths.isUnder(path, f)) {
                updated = updated.without(f);
                changed = true;
            }
        }
        if (changed) {
            DiskFiles.set(disk,updated);
        }
        return changed;
    }

    // move

    /**
     * Moves a file or directory {@code src} into directory {@code destDir} on a hierarchical disk,
     * keeping its name. A directory move re-keys every nested file and subdirectory.
     *
     * @param disk    the disk {@link ItemStack} to modify
     * @param src     the file or directory path to move
     * @param destDir the destination directory ({@code ""} for the root)
     * @param kind    the filesystem model in use
     * @return true if the move was performed
     */
    public static boolean move(final ItemStack disk, final String src, final String destDir,
                               final FilesystemKind kind) {
        return !installerLocked(disk) && relocate(disk, src, FsPaths.join(destDir, FsPaths.fileName(src)), kind);
    }

    /**
     * Renames a file or directory {@code src} to {@code dest} on a hierarchical disk. This is a
     * relocation to a new full path, so it also moves the entry when {@code dest} has a different
     * parent. A directory rename re-keys every nested file and subdirectory.
     *
     * @param disk the disk {@link ItemStack} to modify
     * @param src  the current file or directory path
     * @param dest the new full path
     * @param kind the filesystem model in use
     * @return true if the rename was performed
     */
    public static boolean rename(final ItemStack disk, final String src, final String dest,
                                 final FilesystemKind kind) {
        return !installerLocked(disk) && relocate(disk, src, dest, kind);
    }

    /**
     * The kind a path's extension names, or {@code fallback} when it has none.
     *
     * <p>A name with no extension keeps the kind it had: a text file renamed to {@code notes} is still text. An
     * extension the machines do not know makes the file one of a kind they do not know, so a file renamed to
     * {@code thing.fk} is not text wearing another name.
     */
    /*
     * The kind a file renamed or copied to {@code dest} has: its new name's, except that a file a build made under the
     * name of a kind the machine projects (a built program's .exe) keeps the kind it is stored as under another name
     * of that kind, so the program can be copied and moved like any other file.
     */
    private static FileType keptKind(final String src, final String dest, final FileType stored) {
        final FileType named = typeOfPath(dest, stored);
        return named.virtualProjection() && named == typeOfPath(src, stored) ? stored : named;
    }

    private static FileType typeOfPath(final String path, final FileType fallback) {
        final int slash = path.lastIndexOf('/');
        final String name = slash >= 0 ? path.substring(slash + 1) : path;
        final int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) {
            return fallback;
        }
        return FileType.of(name.substring(dot + 1));
    }

    /**
     * Whether {@code content} may be written as a file of {@code type}.
     *
     * <p>A recording file names a recording the server keeps and weighs what that recording weighs, so one is only
     * written when the server really keeps the recording it names, of the kind the file is. And a recording's lines
     * are never written as any other kind: as text they would weigh a few bytes, and could be written back as the
     * song, leaving a disk that holds music for nothing.
     */
    private static boolean holdsItsKind(final FileType type, final String content) {
        // A picture is a picture: anything else written under its name would be a file no paint program can open.
        if (type == FileType.PIX && PixImage.decode(content) == null) {
            return false;
        }
        // A drawing is a drawing, for the same reason: AutodeckCAD must be able to open what bears its name.
        if (type == FileType.ADK && AdkFile.read(content).isEmpty()) {
            return false;
        }
        // A backup file weighs the backup it names, so only one that names a backup is written under its kind.
        if (type == FileType.BAK) {
            return BackupFile.read(content) != null;
        }
        // A scanned enchanted book or map prints back as what it names, so only one the world sealed is written.
        if (type == FileType.ENCH || type == FileType.MAP) {
            return ScanSeal.key().map(key -> ScanFile.open(content, key) != null).orElse(false);
        }
        // A model makes items and a dataset stands for items eaten, so neither is anything a hand wrote.
        if (!MachineSeal.holds(type, content)) {
            return false;
        }
        final RecordingFile recording = RecordingFile.read(content);
        if (!type.recording()) {
            return recording == null;
        }
        return recording != null && type.keptAs().equals(recording.media().format())
                && MediaStore.current().map(store -> store.has(recording.media())).orElse(false);
    }

    /*
     * The world's tick a file written now changes in. One written twice in a tick says a tick later the second time, so
     * a program that looked between the two still sees it change; a disk from a world far older starts afresh.
     */
    private static long tickAfter(@Nullable final StoredFile had) {
        final long now = DiskFiles.tick();
        final boolean again = had != null && now != StoredFile.NO_TICK && had.tick() >= now
                && had.tick() - now < SAME_TICK;
        return again ? had.tick() + 1L : now;
    }

    /**
     * Whether {@code path} is a folder: one made on its own, or one that exists because files sit inside it.
     *
     * <p>A file is never put at such a path. The disk would then hold a file and a folder of the same name, which
     * a listing shows twice and nothing can tell apart.
     */
    private static boolean namesAFolder(final FilesystemContents fs, final String path) {
        return fs.hasDir(path) || fs.files().keySet().stream().anyMatch(p -> FsPaths.isUnder(path, p));
    }

    /*
     * Whether a disk would hold more files or folders than its contents can be sent to the players holding it. Past
     * that, every time the disk was sent, the player holding it was dropped from the game, so a disk is full there.
     */
    private static boolean overfull(final FilesystemContents fs) {
        return fs.files().size() > FilesystemContents.MOST_FILES
                || fs.directories().size() > FilesystemContents.MOST_DIRS;
    }

    /*
     * Whether a file of {@code bytes} is more than the volume's file system keeps in one file: no file on FAT is over
     * 4 GB (computers/docs/design/storage-devices.md), so a system's image does not fit on one.
     */
    private static boolean overItsFileSystem(final ItemStack volume, final long bytes) {
        final FileSystemType fs = DiskPartitions.fileSystemOf(volume);
        return fs != null && bytes > fs.mostFileBytes();
    }

    /**
     * Whether a proper ancestor of {@code path} is a stored file, so nothing can be put at {@code path}: the disk
     * would hold one name as both a file and a folder.
     */
    private static boolean standsUnderAFile(final FilesystemContents fs, final String path) {
        int slash = path.indexOf('/');
        while (slash >= 0) {
            if (fs.files().containsKey(path.substring(0, slash))) {
                return true;
            }
            slash = path.indexOf('/', slash + 1);
        }
        return false;
    }

    /*
     * Whether something inside the folder {@code src} would have a longer path than a file keeps once the folder is at
     * {@code dest}: there it could be neither saved nor renamed, and past what travels to the players not even opened.
     * A folder going somewhere no longer always may, which is the way back for one that outgrew them before.
     */
    private static boolean outgrowsItsPaths(final FilesystemContents fs, final String src, final String dest) {
        if (dest.length() <= src.length()) {
            return false;
        }
        final int longest = FsPaths.MAX_PATH_LENGTH - (dest.length() - src.length());
        for (final String file : fs.files().keySet()) {
            if (file.length() > longest && FsPaths.isUnder(src, file)) {
                return true;
            }
        }
        for (final String folder : fs.directories()) {
            if (folder.length() > longest && FsPaths.isUnder(src, folder)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Re-keys a file or directory from {@code src} to the full path {@code dest}.
     *
     * <p>Returns {@code false}, without mutation, when the destination is the source, the
     * destination path is invalid for the kind of disk it is, the source does not exist, the
     * source is a {@code .dat} projection, the destination already holds a file, the move would
     * place a directory inside its own subtree, or what is inside a directory would outgrow the longest path.
     */
    private static boolean relocate(final ItemStack disk, final String src, final String dest,
                                    final FilesystemKind kind) {
        final FilesystemContents fs = DiskFiles.of(disk);
        // A flat disk takes no path with a folder in it, so there a file only ever gets another name.
        if (dest.equals(src) || !FsPaths.isValidPath(dest, kind)) {
            return false;
        }

        // File: re-key the single stored file.
        final StoredFile file = fs.files().get(src);
        if (file != null) {
            if (file.type().virtualProjection() || fs.files().containsKey(dest) || namesAFolder(fs, dest)
                    || standsUnderAFile(fs, dest)) {
                return false;
            }
            /*
             * The kind follows the new name. A file's kind is read off its extension everywhere else,
             * so one renamed from .txt to .sgs has to become a program rather than a text file wearing
             * a program's name. A name whose kind is one the machine writes by itself is refused, the
             * way writing such a file by hand is: renaming into it would make a file nothing can edit.
             */
            final FileType newType = keptKind(src, dest, file.type());
            if (newType.virtualProjection()) {
                return false;
            }
            /*
             * A recording keeps its kind. Renamed to text it would weigh a few bytes and could be renamed back into
             * the song, and text renamed into one would be a song nobody brought.
             */
            if (newType != file.type() && (newType.recording() || file.type().recording())) {
                return false;
            }
            // Nor does a name turn a file into a kind its content is not, such as text into a sealed scan.
            if (newType != file.type() && !holdsItsKind(newType, file.content())) {
                return false;
            }
            DiskFiles.set(disk, fs.without(src).with(file.at(dest, newType)));
            return true;
        }

        // Directory: src must be an explicit or implicit directory.
        final boolean isDir = fs.hasDir(src)
                || fs.files().keySet().stream().anyMatch(p -> FsPaths.isUnder(src, p));
        if (!isDir) {
            return false;
        }
        // Reject relocating a directory into itself or its own subtree.
        if (src.equals(dest) || FsPaths.isUnder(src, dest)) {
            return false;
        }
        /*
         * Reject relocating onto an already-occupied destination: re-keying the files into an existing
         * directory (or over an existing file) would silently overwrite colliding entries and destroy
         * data. Mirrors the collision guard on the file-rename branch above.
         */
        if (fs.hasDir(dest) || fs.files().containsKey(dest) || standsUnderAFile(fs, dest)
                || fs.files().keySet().stream().anyMatch(p -> FsPaths.isUnder(dest, p))) {
            return false;
        }
        if (outgrowsItsPaths(fs, src, dest)) {
            return false;
        }
        FilesystemContents updated = fs.withDir(dest);
        for (final String d : new ArrayList<>(fs.directories())) {
            if (d.equals(src) || FsPaths.isUnder(src, d)) {
                updated = updated.withoutDir(d).withDir(dest + d.substring(src.length()));
            }
        }
        for (final String f : new ArrayList<>(fs.files().keySet())) {
            if (FsPaths.isUnder(src, f)) {
                final StoredFile sf = fs.files().get(f);
                updated = updated.without(f).with(sf.at(dest + f.substring(src.length()), sf.type()));
            }
        }
        DiskFiles.set(disk,updated);
        return true;
    }

    /**
     * Copies a file or a whole directory subtree from {@code src} to {@code dest}, leaving the source in place; on a
     * flat disk, which has no folders, a file under another name.
     * {@code freeWeight} is the disk's remaining space; the caller computes it (this class stays disk-spec-free).
     * Returns {@code false} without mutation when the destination path is invalid for the kind of disk it is,
     * the source is missing or a read-only projection, the destination is already occupied, the copy would place
     * a directory inside itself or give what is in it a longer path than a file keeps, or the copied weight would
     * exceed {@code freeWeight}.
     */
    public static boolean copy(final ItemStack disk, final String src, final String dest,
                               final long freeWeight, final FilesystemKind kind) {
        if (dest.equals(src) || !FsPaths.isValidPath(dest, kind) || installerLocked(disk)) {
            return false;
        }
        final FilesystemContents fs = DiskFiles.of(disk);

        // File: duplicate the single stored file at the new path.
        final StoredFile file = fs.files().get(src);
        if (file != null) {
            if (file.type().virtualProjection() || fs.files().containsKey(dest) || namesAFolder(fs, dest)
                    || standsUnderAFile(fs, dest)) {
                return false;
            }
            if (file.weight(eraOf(disk)) > MountedFolders.freeFor(disk, dest, freeWeight)) {
                return false;
            }
            // The copy's kind follows its name, by the same rules as a rename's.
            final FileType newType = keptKind(src, dest, file.type());
            if (newType.virtualProjection()
                    || newType != file.type() && (newType.recording() || file.type().recording()
                    || !holdsItsKind(newType, file.content()))) {
                return false;
            }
            final FilesystemContents copied = fs.with(file.at(dest, newType));
            if (overfull(copied)) {
                return false;
            }
            DiskFiles.set(disk,copied);
            return true;
        }

        // Directory: duplicate the whole subtree under a new root.
        final boolean isDir = fs.hasDir(src)
                || fs.files().keySet().stream().anyMatch(p -> FsPaths.isUnder(src, p));
        if (!isDir || FsPaths.isUnder(src, dest)) {
            return false;
        }
        if (fs.hasDir(dest) || fs.files().containsKey(dest) || standsUnderAFile(fs, dest)
                || fs.files().keySet().stream().anyMatch(p -> FsPaths.isUnder(dest, p))) {
            return false;
        }
        if (outgrowsItsPaths(fs, src, dest)) {
            return false;
        }
        long added = 0;
        final Era era = eraOf(disk);
        for (final String f : fs.files().keySet()) {
            if (FsPaths.isUnder(src, f)) {
                added += fs.files().get(f).weight(era);
            }
        }
        if (added > MountedFolders.freeFor(disk, dest + "/", freeWeight)) {
            return false;
        }
        FilesystemContents updated = fs.withDir(dest);
        for (final String d : new ArrayList<>(fs.directories())) {
            if (d.equals(src) || FsPaths.isUnder(src, d)) {
                updated = updated.withDir(dest + d.substring(src.length()));
            }
        }
        for (final String f : new ArrayList<>(fs.files().keySet())) {
            if (FsPaths.isUnder(src, f)) {
                final StoredFile sf = fs.files().get(f);
                updated = updated.with(sf.at(dest + f.substring(src.length()), sf.type()));
            }
        }
        if (overfull(updated)) {
            return false;
        }
        DiskFiles.set(disk,updated);
        return true;
    }
}
