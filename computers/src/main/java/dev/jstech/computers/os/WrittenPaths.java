/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.api.machine.ComputerFolder;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.PosixPath;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Paths between the way a system's prompt writes them and the way its disks keep them, for what other mods say and
 * are told (computers/docs/design/api.md): {@code /home/player/notes} and {@code C:/Users/Public/notes} outside,
 * a drive and its folders inside.
 */
public final class WrittenPaths {

    private static final char SYSTEM_DRIVE = 'C';

    private WrittenPaths() {
    }

    /** Where {@code written} is; one that says no drive and no root is read from the root of the system disk. */
    public static DosPath.Location located(@Nullable final OsDef os, final String written) {
        if (!unix(os)) {
            return DosPath.resolve(DosPath.Location.root(SYSTEM_DRIVE), written);
        }
        final boolean rooted = written.startsWith("/") || written.startsWith("~");
        return DosPath.resolve(DosPath.Location.root(SYSTEM_DRIVE),
                PosixPath.toDos(UnixTree.of(os.platform(), os.familyRank()), rooted ? written : "/" + written));
    }

    /** How that system writes a place, with forward slashes on every one, so a name is put after it the same way. */
    public static String written(@Nullable final OsDef os, final DosPath.Location at) {
        return unix(os) ? PosixPath.render(UnixTree.of(os.platform(), os.familyRank()), at)
                : at.drive() + ":/" + at.storagePath();
    }

    /** Where that system keeps one of the person's folders, as it writes it. */
    public static String folder(@Nullable final OsDef os, final ComputerFolder folder) {
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        // MC-DOS and its like keep no folders for anybody: everything starts at the root.
        final boolean kept = unix(os) || os != null && os.platform() == Platform.FRAMES;
        final String path = !kept ? "" : switch (folder) {
            case HOME -> unix(os) ? UnixTree.of(os.platform(), os.familyRank()).homePath() : FramesTree.of(os).home();
            case DESKTOP -> SystemLayout.desktopDirFor(os, kernel);
            case DOCUMENTS -> SystemLayout.documentsDirFor(os, kernel);
            case PICTURES -> SystemLayout.picturesDirFor(os, kernel);
            case DOWNLOADS -> SystemLayout.downloadsDirFor(os, kernel);
        };
        return written(os, new DosPath.Location(SYSTEM_DRIVE, path.isEmpty() ? List.of() : List.of(path.split("/"))));
    }

    /** Whether a place is on the disk the system itself is on. */
    public static boolean onSystemDisk(final DosPath.Location at) {
        return at.drive() == SYSTEM_DRIVE;
    }

    /** The place as the desktops' own programs name it: the path alone on the system disk, its drive before it else. */
    public static String onDesktop(final DosPath.Location at) {
        return onSystemDisk(at) ? at.storagePath() : at.drive() + ":/" + at.storagePath();
    }

    private static boolean unix(@Nullable final OsDef os) {
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        return kernel != null && kernel.shellFamily() == ShellFamily.POSIX;
    }
}
