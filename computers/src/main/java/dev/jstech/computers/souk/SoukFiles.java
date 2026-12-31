/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.souk;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.cli.ICliComputer;
import java.util.Optional;

/**
 * The files OpenSouk sells (computers/docs/design/teracoin.md, "OpenSouk"): read from the seller's computer when put
 * up, the site keeping their text, and written into the buyer's Downloads folder when bought, as often as the buyer
 * downloads them again.
 */
public final class SoukFiles {

    private SoukFiles() {
    }

    /**
     * The file a seller named as {@code typed}: a whole path, or a name in the computer's documents. Its path as read
     * and its text, or none when there is no such file.
     */
    public static Optional<Read> read(final IOsHost host, final FileService files, final String typed) {
        final String path = typed.contains(":") || typed.startsWith("/") ? typed.replace('\\', '/')
                : "C:/" + documents(host.installedOs()) + "/" + typed.replace('\\', '/');
        final ICliComputer.FsResult read = files.readFile(path);
        // A folder's listing has entries; a file's text has none.
        return read.ok() && read.entries().isEmpty() ? Optional.of(new Read(path, read.message().english()))
                : Optional.empty();
    }

    /**
     * Writes the file bought as {@code name} into {@code host}'s Downloads folder, a number added to its name when one
     * of that name is there. The path written as the system shows paths, or empty when it could not be written.
     */
    public static String save(final IOsHost host, final FileService files, final String name, final String text) {
        final OsDef os = host.installedOs();
        final String folder = "C:/" + (os == null ? SystemLayout.DOWNLOADS_DIR
                : SystemLayout.downloadsDirFor(os, OsRegistry.kernelOf(os)));
        if (!files.folderExists(folder)) {
            files.makeFolder(folder);
        }
        final int dot = name.lastIndexOf('.');
        final String stem = dot > 0 ? name.substring(0, dot) : name;
        final String ending = dot > 0 ? name.substring(dot) : "";
        String path = folder + "/" + name;
        for (int n = 2; files.exists(path) && n < 100; n++) {
            path = folder + "/" + stem + " (" + n + ")" + ending;
        }
        // Kept as what its name says it is: an archive or a picture that comes down is one, whoever may not write one.
        return files.installFile(path, text).ok() ? FileService.shown(host, path) : "";
    }

    /** The name at the end of {@code path}. */
    public static String nameOf(final String path) {
        final String forward = path.replace('\\', '/');
        return forward.substring(forward.lastIndexOf('/') + 1);
    }

    private static String documents(final OsDef os) {
        return os == null ? SystemLayout.DOCUMENTS_DIR : SystemLayout.documentsDirFor(os, OsRegistry.kernelOf(os));
    }

    /** A file read: the path it was read at and its text. */
    public record Read(String path, String text) {
    }
}
