/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsCapability;

import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.UnixTree;
import java.util.List;
import java.util.Map;

/**
 * The system folder skeleton a graphical desktop OS lays down on the system disk when it is
 * installed. Only a {@link OsCapability#FULL_DESKTOP} OS gets the full tree; terminal-only and
 * network OSes keep a bare filesystem.
 *
 * <p>This class is pure and carries no Minecraft dependency, so the layout can be unit-tested in
 * JUnit and reused by the install path in the binding layer. Parent directories are listed before
 * their children so a caller that materialises them in order never references a missing parent.
 */
public final class SystemLayout {

    private SystemLayout() {
    }

    /** The directory whose files are shown as icons on the desktop background. */
    public static final String DESKTOP_DIR = "Users/Public/Desktop";

    /** A person's documents on a Frames system. */
    public static final String DOCUMENTS_DIR = "Users/Public/Documents";

    /** What a person brings in from elsewhere, on a Frames system. */
    public static final String DOWNLOADS_DIR = "Users/Public/Downloads";

    /** A person's videos on a Frames system. */
    public static final String VIDEOS_DIR = "Users/Public/Videos";

    /** The directory songs are kept in on a Frames system, made the first time one is brought. */
    public static final String MUSIC_DIR = "Users/Public/Music";

    /** The directory a portable's pictures are kept in on a Frames system, made the first time one is sent. */
    public static final String PICTURES_DIR = "Users/Public/Pictures";

    /** The directory a scanner's files are kept in on a Frames system, made the first time one is scanned. */
    public static final String SCANS_DIR = "Users/Public/Documents/Scans";

    /** Where the Crypto Wallet keeps its wallets on a Windows-style system, made the first time one is made. */
    public static final String WALLETS_DIR = "Users/Public/Documents/Wallets";

    /** The folder the system itself lives in, named after the system line rather than after somebody else's. */
    public static final String SYSTEM_DIR = FramesTree.SYSTEM;

    /**
     * The directory a Linux or FreeBSD system shows as the desktop once a desktop environment is installed. What
     * asks on behalf of a particular system asks {@link #desktopDirFor(OsDef, KernelDef)}, since System V keeps
     * its people somewhere else.
     */
    public static final String POSIX_DESKTOP_DIR = UnixTree.HOME_AND_MEDIA.desktopPath();

    /**
     * Returns the system directories the given capability provisions on install.
     *
     * @param capability the capability tier of the OS being installed
     * @return the ordered directory paths to create, or an empty list for non-desktop OSes
     */
    public static List<String> directoriesFor(final OsCapability capability) {
        return capability == OsCapability.FULL_DESKTOP ? FramesTree.MODERN.directories() : List.of();
    }

    /**
     * The desktop folder for an OS: the desktop under that system's own home on a POSIX kernel, the one its Frames
     * edition keeps otherwise.
     */
    public static String desktopDirFor(final OsDef os, final KernelDef kernel) {
        if (!posix(kernel)) {
            return FramesTree.of(os).desktop();
        }
        return os == null ? POSIX_DESKTOP_DIR : UnixTree.of(os.platform(), os.familyRank()).desktopPath();
    }

    /** A person's documents for an OS: under that system's own home on a POSIX kernel, the edition's otherwise. */
    public static String documentsDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).documentsPath() : FramesTree.of(os).documents();
    }

    /**
     * What a person brings in from elsewhere, a file bought on a website say: Downloads beside the documents on a
     * POSIX kernel, the edition's own otherwise.
     */
    public static String downloadsDirFor(final OsDef os, final KernelDef kernel) {
        if (!posix(kernel)) {
            return FramesTree.of(os).downloads();
        }
        final String documents = unixTree(os).documentsPath();
        final int slash = documents.lastIndexOf('/');
        return (slash < 0 ? "" : documents.substring(0, slash + 1)) + "Downloads";
    }

    /** The music folder for an OS: under that system's own home on a POSIX kernel, the edition's otherwise. */
    public static String musicDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).musicPath() : FramesTree.of(os).music();
    }

    /** The pictures folder for an OS: under that system's own home on a POSIX kernel, the edition's otherwise. */
    public static String picturesDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).picturesPath() : FramesTree.of(os).pictures();
    }

    /** The videos folder for an OS: under that system's own home on a POSIX kernel, the edition's otherwise. */
    public static String videosDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).videosPath() : FramesTree.of(os).videos();
    }

    /** The scans folder for an OS: under that system's own home on a POSIX kernel, the edition's otherwise. */
    public static String scansDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).scansPath() : FramesTree.of(os).scans();
    }

    /** The Crypto Wallet's folder for an OS: under the system's own home on a POSIX kernel, the edition's otherwise. */
    public static String walletsDirFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) ? unixTree(os).walletsPath() : FramesTree.of(os).wallets();
    }

    /**
     * Returns the system directories an OS provisions on install, by its kernel's shell family: a POSIX
     * kernel lays down its family's Unix tree regardless of capability (a terminal system still has a home and
     * /etc), a graphical system of a DOS kernel its Frames edition's tree, and anything else nothing.
     */
    public static List<String> directoriesFor(final OsDef os,
                                              final KernelDef kernel) {
        if (posix(kernel)) {
            return UnixTree.of(os.platform(), os.familyRank()).directories();
        }
        return os.capability() == OsCapability.FULL_DESKTOP ? FramesTree.of(os).directories() : List.of();
    }

    /** The files a graphical Frames system writes at the root of its disk when it is installed, with what they hold. */
    public static Map<String, String> rootFilesFor(final OsDef os, final KernelDef kernel) {
        return posix(kernel) || os.capability() != OsCapability.FULL_DESKTOP ? Map.of() : FramesTree.of(os).rootFiles();
    }

    private static boolean posix(final KernelDef kernel) {
        return kernel != null && kernel.shellFamily() == ShellFamily.POSIX;
    }

    private static UnixTree unixTree(final OsDef os) {
        return os == null ? UnixTree.HOME_AND_MEDIA : UnixTree.of(os.platform(), os.familyRank());
    }
}
