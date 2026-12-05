/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import java.util.List;
import java.util.Map;

/**
 * Where a Frames edition keeps a person's things on its disk, as the real line of systems moved them over the years.
 *
 * <p>Frames 95 keeps the desktop in its own system folder and a person's files in My Documents at the root of the disk,
 * beside the two files the machine reads as it starts, autoexec.bat and config.sys. Frames XP keeps each person under
 * Documents and Settings, the desktop and My Documents in their own folder, and what everybody shares under All Users.
 * From Frames 7 on, the people are under Users, and the files a machine's people share are in Users\Public, which is
 * where the mod keeps them. A 32 bit system has one Program Files; the 64 bit ones have a second for older programs.
 * Everything that writes or reads such a folder on a Frames machine asks here, by the edition installed.
 *
 * <p>Pure, with no Minecraft types, so the path arithmetic built on it is unit-tested.
 *
 * @param desktop     the folder whose files the desktop shows on its background
 * @param documents   the folder a person's documents are kept in
 * @param downloads   what a person brings in from elsewhere
 * @param music       the songs
 * @param pictures    the pictures, a portable's among them
 * @param videos      the videos
 * @param shared      what every person of the machine shares, or the documents where the edition has no such folder
 * @param home        the folder a person's own files are under, which a backup of them keeps
 * @param directories the tree the system lays down on its disk when it is installed, parents before children
 * @param rootFiles   the files it writes at the root of its disk, with what they hold
 */
public record FramesTree(String desktop, String documents, String downloads, String music, String pictures,
                         String videos, String shared, String home, List<String> directories,
                         Map<String, String> rootFiles) {

    /** The folder the system itself lives in, named after the system line rather than after somebody else's. */
    public static final String SYSTEM = "Frames";
    /** Where programs are installed. */
    public static final String PROGRAM_FILES = "Program Files";
    /** Where a 64 bit system installs programs of the older generation. */
    public static final String PROGRAM_FILES_X86 = "Program Files (x86)";
    /** The person an XP machine keeps, as its prompt names them. */
    public static final String XP_PERSON = "player";

    /** Frames 95's: the desktop in the system folder, My Documents at the root, and the two start-up files. */
    public static final FramesTree NINETY_FIVE = new FramesTree(SYSTEM + "/Desktop", "My Documents",
            "My Documents/Downloads", "My Documents/My Music", "My Documents/My Pictures", "My Documents/My Videos",
            "My Documents", "My Documents",
            List.of(PROGRAM_FILES, SYSTEM, SYSTEM + "/Desktop", "My Documents", "My Documents/Downloads",
                    "My Documents/My Music", "My Documents/My Pictures", "My Documents/My Videos"),
            Map.of("autoexec.bat", "@ECHO OFF\r\nSET PATH=C:\\FRAMES;C:\\FRAMES\\COMMAND\r\n",
                    "config.sys", "DEVICE=C:\\FRAMES\\HIMEM.SYS\r\nFILES=40\r\nBUFFERS=20\r\n"));

    /** Frames XP's: each person under Documents and Settings, what everybody shares under All Users. */
    public static final FramesTree XP = xp();

    /** The tree from Frames 7 on: the people under Users, and what they share in Users\Public. */
    public static final FramesTree MODERN = new FramesTree("Users/Public/Desktop", "Users/Public/Documents",
            "Users/Public/Downloads", "Users/Public/Music", "Users/Public/Pictures", "Users/Public/Videos",
            "Users/Public/Documents", "Users/Public",
            List.of(PROGRAM_FILES, PROGRAM_FILES_X86, SYSTEM, "Users", "Users/Public", "Users/Public/Desktop",
                    "Users/Public/Documents", "Users/Public/Downloads", "Users/Public/Music", "Users/Public/Pictures",
                    "Users/Public/Videos"),
            Map.of());

    public FramesTree {
        directories = List.copyOf(directories);
        rootFiles = Map.copyOf(rootFiles);
    }

    /** The tree of the Frames edition at {@code familyRank} in its family: 95 is the first, XP the second. */
    public static FramesTree ofRank(final int familyRank) {
        return switch (familyRank) {
            case 1 -> NINETY_FIVE;
            case 2 -> XP;
            default -> MODERN;
        };
    }

    /** The tree of {@code os}: its edition's on a Frames system, the modern one on any other or on none. */
    public static FramesTree of(final OsDef os) {
        return os == null || os.platform() != Platform.FRAMES ? MODERN : ofRank(os.familyRank());
    }

    /** Where the edition keeps scanned pages: a folder of the documents. */
    public String scans() {
        return documents + "/Scans";
    }

    /** Where the Crypto Wallet keeps its wallets: a folder of the documents. */
    public String wallets() {
        return documents + "/Wallets";
    }

    /** Whether the edition has a second Program Files for programs of the older generation, as a 64 bit one does. */
    public boolean hasOlderProgramFiles() {
        return directories.contains(PROGRAM_FILES_X86);
    }

    private static FramesTree xp() {
        final String person = "Documents and Settings/" + XP_PERSON;
        final String all = "Documents and Settings/All Users";
        return new FramesTree(person + "/Desktop", person + "/My Documents", person + "/My Documents/Downloads",
                person + "/My Documents/My Music", person + "/My Documents/My Pictures",
                person + "/My Documents/My Videos", all + "/Documents", person,
                List.of(PROGRAM_FILES, SYSTEM, "Documents and Settings", person, person + "/Desktop",
                        person + "/My Documents", person + "/My Documents/Downloads",
                        person + "/My Documents/My Music", person + "/My Documents/My Pictures",
                        person + "/My Documents/My Videos", all, all + "/Documents"),
                Map.of());
    }
}
