/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What a Unix's file commands say when a file call is refused. The drives answer in the words of the system they were
 * first written for; a Unix has one short sentence for each thing that can go wrong with a file, the same for every
 * command, and each command puts what it was doing in front of it: GNU's on a Linux, {@code mkdir: cannot create
 * directory 'box': File exists}, and the plainer {@code mkdir: box: File exists} of the other systems.
 */
@TextHolder
final class PosixWords {

    private static final TextKey NO_SUCH = TextKey.of("jsc.cli.unix.why.no_such", "No such file or directory");
    private static final TextKey EXISTS = TextKey.of("jsc.cli.unix.why.exists", "File exists");
    private static final TextKey NOT_EMPTY = TextKey.of("jsc.cli.unix.why.not_empty", "Directory not empty");
    private static final TextKey IS_A_FOLDER = TextKey.of("jsc.cli.unix.why.is_a_folder", "Is a directory");
    private static final TextKey NOT_A_FOLDER = TextKey.of("jsc.cli.unix.why.not_a_folder", "Not a directory");
    private static final TextKey BUSY = TextKey.of("jsc.cli.unix.why.busy", "Device or resource busy");
    private static final TextKey NO_SPACE = TextKey.of("jsc.cli.unix.why.no_space", "No space left on device");
    private static final TextKey DENIED = TextKey.of("jsc.cli.unix.why.denied", "Permission denied");
    private static final TextKey NOT_PERMITTED =
            TextKey.of("jsc.cli.unix.why.not_permitted", "Operation not permitted");
    private static final TextKey READ_ONLY = TextKey.of("jsc.cli.unix.why.read_only", "Read-only file system");
    private static final TextKey TOO_LARGE = TextKey.of("jsc.cli.unix.why.too_large", "File too large");
    private static final TextKey INVALID = TextKey.of("jsc.cli.unix.why.invalid", "Invalid argument");
    private static final TextKey NO_MEDIUM = TextKey.of("jsc.cli.unix.why.no_medium", "No medium found");
    private static final TextKey NOT_SUPPORTED =
            TextKey.of("jsc.cli.unix.why.not_supported", "Operation not supported");
    /* What the drives answer with, by the name each of their sentences goes by, and the Unix's own for it. */
    private static final Map<String, TextKey> WHY = Map.ofEntries(Map.entry("jsc.service.file.not_found", NO_SUCH),
            Map.entry("jsc.service.file.no_such_folder", NO_SUCH),
            Map.entry(CliTexts.PATH_NOT_FOUND.key(), NO_SUCH), Map.entry(CliTexts.FILE_NOT_FOUND.key(), NO_SUCH),
            Map.entry(CliTexts.NO_SUCH_FILE.key(), NO_SUCH), Map.entry("jsc.service.file.already_exists", EXISTS),
            Map.entry("jsc.service.file.name_taken", EXISTS),
            Map.entry("jsc.service.file.folder_not_empty", NOT_EMPTY),
            Map.entry("jsc.service.file.folder_in_use", BUSY), Map.entry("jsc.service.file.disk_full", NO_SPACE),
            Map.entry("jsc.service.file.invalid_name", INVALID),
            Map.entry("jsc.service.file.cannot_make_folder", INVALID),
            Map.entry("jsc.service.file.not_permitted", NOT_PERMITTED),
            Map.entry("jsc.service.file.dat_read_only", NOT_PERMITTED),
            Map.entry("jsc.service.file.dat_undeletable", NOT_PERMITTED),
            Map.entry("jsc.service.file.type_read_only", DENIED), Map.entry("jsc.service.file.not_editable", DENIED),
            Map.entry("jsc.service.file.shared_read_only", READ_ONLY),
            Map.entry("jsc.service.file.destination_read_only", READ_ONLY),
            Map.entry("jsc.service.file.too_large", TOO_LARGE), Map.entry("jsc.service.file.no_medium", NO_MEDIUM),
            Map.entry("jsc.service.file.no_folders", NOT_SUPPORTED));
    private static final TextKey PLAIN = TextKey.of("jsc.cli.unix.says.plain", "%s: %s: %s");

    /** What a command was doing with a path as it was refused, as GNU's put it. */
    @TextHolder
    enum Doing {
        MAKE_FOLDER(TextKey.of("jsc.cli.unix.says.make_folder", "%s: cannot create directory '%s': %s")),
        REMOVE(TextKey.of("jsc.cli.unix.says.remove", "%s: cannot remove '%s': %s")),
        REMOVE_FOLDER(TextKey.of("jsc.cli.unix.says.remove_folder", "%s: failed to remove '%s': %s")),
        LOOK_AT(TextKey.of("jsc.cli.unix.says.look_at", "%s: cannot stat '%s': %s")),
        MAKE_FILE(TextKey.of("jsc.cli.unix.says.make_file", "%s: cannot create regular file '%s': %s")),
        MOVE_TO(TextKey.of("jsc.cli.unix.says.move_to", "%s: cannot move to '%s': %s")),
        TOUCH(TextKey.of("jsc.cli.unix.says.touch", "%s: cannot touch '%s': %s")),
        LIST(TextKey.of("jsc.cli.unix.says.list", "%s: cannot access '%s': %s")),
        /** Reading it or anything else, for which GNU's say what the others do. */
        ANYTHING(TextKey.of("jsc.cli.unix.says.anything", "%s: %s: %s"));

        private final TextKey words;

        Doing(final TextKey words) {
            this.words = words;
        }
    }

    private PosixWords() {
    }

    /** What went wrong, in a Unix's own sentence, or null for a refusal it has none for. */
    @Nullable
    static Text why(final Text refusal) {
        final TextKey own = refusal instanceof Text.Translated told ? WHY.get(told.key().key()) : null;
        return own == null ? null : own.text();
    }

    /**
     * That {@code command} could not do that with {@code path}, as the player typed it, in the words of the system
     * {@code computer} runs; a refusal no Unix has a sentence for is told as the drive gave it.
     */
    static Text complaint(final ICliComputer computer, final String command, final Doing doing, final String path,
                          final Text refusal) {
        final Text why = why(refusal);
        return why == null ? CliTexts.SAID_BY.with(command, PosixPath.said(computer, refusal, path))
                : says(computer, command, doing, path, why);
    }

    static Text noSuch(final ICliComputer computer, final String command, final Doing doing, final String path) {
        return says(computer, command, doing, path, NO_SUCH.text());
    }

    static Text isFolder(final ICliComputer computer, final String command, final Doing doing, final String path) {
        return says(computer, command, doing, path, IS_A_FOLDER.text());
    }

    static Text notFolder(final ICliComputer computer, final String command, final Doing doing, final String path) {
        return says(computer, command, doing, path, NOT_A_FOLDER.text());
    }

    /**
     * Whether the folder the file at {@code path} would stand in is there, {@code path} as the drives write one. The
     * drives make the folders on the way to a file by themselves, as the mod's own programs need; a Unix's commands
     * and its arrows do not, and say so.
     */
    static boolean folderThere(final ICliComputer computer, final String path) {
        final String leaf = FileSwap.leaf(path);
        final String folder = path.substring(0, path.length() - leaf.length());
        return folder.isEmpty() || computer.listDisk(folder).ok();
    }

    private static Text says(final ICliComputer computer, final String command, final Doing doing, final String path,
                             final Text why) {
        return (computer.platform() == Platform.LINUX ? doing.words : PLAIN).with(command, path, why);
    }
}
