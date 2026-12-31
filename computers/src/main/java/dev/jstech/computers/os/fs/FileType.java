/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.core.text.TextKey;
import dev.jstech.core.video.VideoIndex;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * The file types the filesystem recognises, each bound to a lowercase extension, and {@link #OTHER} for a file of
 * any other extension.
 *
 * <p>Two flags describe how a type is handled:
 * <ul>
 *   <li>{@code userEditable}, the player can open and edit this type in the Text Editor.</li>
 *   <li>{@code virtualProjection}, the type is generated on-the-fly from the disk's item
 *       storage and is never persisted as a real file. Only {@link #DAT} is a virtual
 *       projection; all others are stored on disk.</li>
 * </ul>
 *
 * <p>This enum is pure and carries no Minecraft dependency; it can be used freely
 * in JUnit tests and in binding code without pulling in the MC runtime.
 */
public enum FileType {

    /** IQL query script, user-editable. */
    IQL("iql", true, false, FileTypeNames.IQL),

    /** Plain text file, user-editable. */
    TXT("txt", true, false, FileTypeNames.TXT),

    /** Text that keeps how its letters are written, as SimpleText and TextPad save it, user-editable. */
    RTF("rtf", true, false, FileTypeNames.RTF),

    /** System log, append-only; not directly editable by the player. */
    LOG("log", false, false, FileTypeNames.LOG),

    /** Configuration file, user-editable. */
    CFG("cfg", true, false, FileTypeNames.CFG),

    /** Comma-separated values, user-editable. */
    CSV("csv", true, false, FileTypeNames.CSV),

    /** A style sheet: how a website's pages look, a rule after another, which the browsers read with the page. */
    CSS("css", true, false, FileTypeNames.CSS),

    /** Command script, user-editable. */
    CMD("cmd", true, false, FileTypeNames.CMD),

    /** Crafting-pattern data, not directly editable (managed by the Crafting Computer). */
    CRAFT("craft", false, false, FileTypeNames.CRAFT),

    /** An AutodeckCAD drawing, written by AutodeckCAD, not edited as text. */
    ADK("adk", false, false, FileTypeNames.ADK),

    /** A database drawn as a model in the YourIQL Workbench, user-editable: its tables and columns a line each. */
    MWB("mwb", true, false, FileTypeNames.MWB),

    /** A drawing of Visual Paradox, user-editable: its shapes and what they say, a line each. */
    VPX("vpx", true, false, FileTypeNames.VPX),

    /** A Teracoin wallet, user-editable: its address and the key that spends from it, a line each. */
    WALLET("wallet", true, false, FileTypeNames.WALLET),

    /** Virtual read-only projection of a disk's item/fluid storage; never persisted. */
    DAT("dat", false, true, FileTypeNames.DAT),
    /*
     * What an install medium shows when opened: generated from its payload the way DAT is generated
     * from a disk's storage, never stored, never a player's to create, copy or delete.
     */
    /** A setup program a player runs to install what the medium carries. */
    EXE("exe", false, true, FileTypeNames.EXE),
    /** The same on a Linux medium. */
    SH("sh", false, true, FileTypeNames.SH),
    /** The package manifest: name, package id, requirements and the install commands. */
    PKG("pkg", false, true, FileTypeNames.PKG),
    /** Setup information beside the installer, the way a disc of the era carried it. */
    INF("inf", false, true, FileTypeNames.INF),
    /** Opaque installer payload (a cabinet, an image, a kernel): listed, never opened. */
    BIN("bin", false, true, FileTypeNames.BIN),
    /*
     * What the system folder and Program Files show: generated from the system and the programs
     * installed on it, never stored, never a player's to edit. A system has files in it, and a
     * computer whose system folder is empty is not a computer anybody has used.
     */
    /** A settings file the system keeps for itself. */
    INI("ini", false, true, null),
    /**
     * A piece of the system: the loader, the kernel, a driver.
     *
     * <p>A real file on the disk, not a projection, because the system a machine boots has to be something a
     * player can really delete. That is what makes a machine wreckable: the file is there, it can go, and at
     * the next start the machine says what it wanted and will not run without it.
     */
    SYS("sys", false, false, null),
    /** A font the system draws with. */
    FON("fon", false, true, null),
    /** A library of the system's, which its programs share. */
    DLL("dll", false, true, FileTypeNames.DLL),

    /** Σ# source, user-editable, and what the compiler reads. */
    SGS("sgs", true, false, null),
    /** Σ source: the smaller language the earliest machines are programmed in, which every later one reads too. */
    SG("sg", true, false, null),

    /**
     * The assembly the compiler writes, user-editable, and meant to be read.
     *
     * <p>It is text on purpose: a player can open what their program was turned into and follow it a
     * line at a time, which is the whole reason the compiler does not keep it to itself.
     */
    ASM("asm", true, false, null),

    /**
     * A Σ# package: its manifest and every file in it, in one piece of text.
     *
     * <p>Editable like the rest, because a package is something one player hands to another and the one
     * receiving it should be able to read every line before installing it. It is not {@code .pkg},
     * which already means the manifest projected off an installation disc: one extension meaning two
     * things depending on where the file sits is how a player learns not to trust what they open.
     */
    CPK("cpk", true, false, FileTypeNames.CPK),
    /** An app for Droidix telephones, read as the program packages are. */
    APK("apk", true, false, FileTypeNames.APK),
    /** An app for qOS telephones. */
    QPA("qpa", true, false, FileTypeNames.QPA),
    /** An app for Frames Pocket. */
    CAB("cab", true, false, FileTypeNames.CAB),
    /** A solution: the projects a studio works on together, and which starts. */
    SLN("sln", true, false, FileTypeNames.SLN),
    /** A project: what it is made of and what it builds. */
    SGSPROJ("sgsproj", true, false, FileTypeNames.SGSPROJ),
    /** A project written in Σ, which keeps itself in a file of its own kind so nobody takes it for a Σ# one. */
    SGPROJ("sgproj", true, false, FileTypeNames.SGPROJ),

    /**
     * Many files packed into one, which weighs less than they did apart.
     *
     * <p>Not editable, because most of it is compressed and a character changed by hand would make the rest
     * of it unreadable. An archiver opens it, and its listing is plain enough to read without one.
     */
    ARK("ark", false, false, null),

    /**
     * A picture: a grid of pixels naming colours in a palette, run length encoded.
     *
     * <p>Not editable by hand, because it is numbers rather than words and a character changed in it moves
     * every pixel after that point. A paint program opens it.
     */
    PIX("pix", false, false, FileTypeNames.PIX),

    /**
     * A song or any other sound kept as Ogg Vorbis. The file names a recording the server keeps and weighs what the
     * recording does; see {@link RecordingFile}. A player never writes one by hand: they bring it, or a program does.
     */
    OGG("ogg", false, false, FileTypeNames.OGG, true),
    /** The same, kept as an uncompressed wave, which weighs many times what the Ogg of it would. */
    WAV("wav", false, false, FileTypeNames.WAV, true),
    /**
     * A picture a portable's camera took (computers/docs/design/wireless.md), sent here from its gallery. Like a song,
     * the file names the picture the server keeps and weighs what the picture does.
     */
    PNG("png", false, false, FileTypeNames.PNG, true),
    /** A video a portable took, sent here the same way: the file names the video the server keeps and weighs as it. */
    MP4("mp4", false, false, FileTypeNames.MP4, true),

    /**
     * A backup the Backup Service wrote onto a server's drive: the file names the backup the world keeps and weighs
     * what the backup does, as a song's file weighs its song (see {@link BackupFile}). Only the service writes one.
     */
    BAK("bak", false, false, FileTypeNames.BAK),
    /**
     * A book a scanner read, written or still being written, as plain text: its title and author when it was signed,
     * then each page under its own heading (see {@link BookFile}). A player edits it like any text, and the Large Scale
     * Printer prints it back as the book it was.
     */
    BOOK("book", true, false, FileTypeNames.BOOK),
    /**
     * An enchanted book a scanner read: its enchantments in words, then the same as the printer reads them, sealed by
     * the world (see {@link ScanFile}). It opens to be read but never to be edited, since a changed level would print
     * a book nobody enchanted.
     */
    ENCH("ench", false, false, FileTypeNames.ENCH),
    /**
     * A map a scanner read: the map it is a copy of and its picture as Paint holds one, sealed the same way, so it
     * prints back as that map and nothing else (see {@link ScanFile}).
     */
    MAP("map", false, false, FileTypeNames.MAP),
    /**
     * A program's licence, as TeamPeeker's is (computers/docs/design/programs.md): who it is licensed to and on what
     * terms, sealed by its maker, so it is read by the program it is for and never edited by hand.
     */
    LIC("lic", false, false, FileTypeNames.LIC),
    /**
     * A dataset (computers/docs/design/ai.md): the samples a SAMPLE read of an item, or an item's stock day by day,
     * weighing what it holds (see {@code DatasetFile}). Written by SAMPLE, never by hand.
     */
    DS("ds", false, false, FileTypeNames.DS),
    /**
     * A model: its architecture, size and window, the items it knows and the name and icon the player gave it, weighing
     * its parameters times two bytes from the moment it is made (see {@code ModelFile}).
     */
    MDL("mdl", false, false, FileTypeNames.MDL),
    /** A training's checkpoint, next to its model, weighing what the model weighs (see {@code CheckpointFile}). */
    CKPT("ckpt", false, false, FileTypeNames.CKPT),

    /**
     * A file of a kind the machines do not know: whatever a player or a program chose to call it, such as
     * {@code thing.fk}.
     *
     * <p>It is stored and edited like text, because text is what every file here holds. It has no extension of its
     * own: the one it was given lives in its name, and nothing needs to know what that extension means.
     */
    OTHER("", true, false, null);

    private final String extension;
    private final boolean userEditable;
    private final boolean virtualProjection;
    @Nullable
    private final TextKey typeName;
    private final boolean recording;

    /* The first word of a machine's listing, which tells one from any other text. */
    private static final String LISTING_HEADER = ".asm";

    FileType(final String extension, final boolean userEditable, final boolean virtualProjection,
             @Nullable final TextKey typeName) {
        this(extension, userEditable, virtualProjection, typeName, false);
    }

    FileType(final String extension, final boolean userEditable, final boolean virtualProjection,
             @Nullable final TextKey typeName, final boolean recording) {
        this.extension = extension;
        this.userEditable = userEditable;
        this.virtualProjection = virtualProjection;
        this.typeName = typeName;
        this.recording = recording;
    }

    /** The lowercase extension, without a leading dot (e.g. {@code "iql"}). */
    public String extension() {
        return extension;
    }

    /**
     * What this kind of file is called in a listing, or null when something else names it: the language whose
     * files these are, or, for a kind nothing names, its extension.
     */
    @Nullable
    public TextKey typeName() {
        return typeName;
    }

    /**
     * Whether the player can open and edit files of this type in the Text Editor.
     * True for the ones written by hand or meant to be read, false for logs, patterns and payloads.
     */
    public boolean userEditable() {
        return userEditable;
    }

    /**
     * Whether a program writes a file of this kind whole although nobody edits one by hand: a paint program saves its
     * picture. Such a save is taken only when what it carries is one of these, so an editor cannot write words into it.
     */
    public boolean writtenByPrograms() {
        return this == PIX || this == ADK;
    }

    /**
     * Whether files of this type are generated on-the-fly from the disk's item storage
     * rather than being persisted. Only {@link #DAT} returns true.
     */
    public boolean virtualProjection() {
        return virtualProjection;
    }

    /**
     * Whether a file of this type is a recording: it names a recording the server keeps rather than holding it, and
     * weighs what that recording weighs; a camera's picture is kept the same way. Such a file is only ever the
     * recording it was made as; it never turns into text, and text never turns into one.
     */
    public boolean recording() {
        return recording;
    }

    /** Whether a file of this type is a sound: a recording a music player plays, not a camera's picture or video. */
    public boolean sound() {
        return recording && this != PNG && this != MP4;
    }

    /**
     * What the server keeps the recording a file of this type names as: the file's own kind, but for a video, which is
     * an MP4 on a disk and in the Core's own video format on the server.
     */
    public String keptAs() {
        return this == MP4 ? VideoIndex.FORMAT : extension;
    }

    /** The type a sound of that kind of file is kept as on a disk, or empty for a kind no sound is kept as. */
    public static Optional<FileType> forRecording(final String format) {
        return fromExtension(format).filter(FileType::sound);
    }

    /**
     * Resolves a file extension (case-insensitive, no leading dot) to the matching
     * {@link FileType}, or {@link Optional#empty()} if the extension is not recognised.
     *
     * @param ext the file extension to look up (e.g. {@code "iql"} or {@code "IQL"})
     * @return the matching type, or empty
     */
    public static Optional<FileType> fromExtension(final String ext) {
        if (ext == null) {
            return Optional.empty();
        }
        for (final FileType type : values()) {
            if (type != OTHER && type.extension.equalsIgnoreCase(ext)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    /**
     * The kind a file with that extension is: the one the machines know, or {@link #OTHER} for any other extension,
     * a name without one included.
     *
     * @param ext the file extension (e.g. {@code "iql"} or {@code "fk"}), in any case, without the dot
     */
    public static FileType of(final String ext) {
        return fromExtension(ext).orElse(OTHER);
    }

    /**
     * The kind of the file a path names, from the extension of its last segment, so a dot in a folder name is not
     * mistaken for one. A name without an extension is {@link #OTHER}.
     */
    public static FileType ofPath(final String path) {
        final String name = path.substring(path.lastIndexOf('/') + 1);
        final int dot = name.lastIndexOf('.');
        return dot >= 0 && dot < name.length() - 1 ? of(name.substring(dot + 1)) : OTHER;
    }

    /**
     * The kind a file a program made is kept as: its name's, unless its name is of a kind the machine only ever shows
     * of what is installed (an {@code .exe}, a {@code .bin}, an {@code .inf}). Then what was made under it, a built
     * program, a system's boot sector, its setup's files, is kept as what it holds: the listing it is, or text. A
     * {@code .dat} is what the disk stores of an item, and nothing makes one: it stays what no write is let through.
     */
    public static FileType madeAs(final String path, final String content) {
        final FileType named = ofPath(path);
        if (!named.virtualProjection() || named == DAT) {
            return named;
        }
        return content != null && content.startsWith(LISTING_HEADER) ? ASM : TXT;
    }
}
