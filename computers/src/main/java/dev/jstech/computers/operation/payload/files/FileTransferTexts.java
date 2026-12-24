/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the machine says from its corner when a copy or a move did not go: which one, and why. Kept apart from the
 * handlers, which reach the client's windows, so the language generator can read it on a server.
 */
@TextHolder
final class FileTransferTexts {

    static final TextKey NOT_COPIED = TextKey.of("jsc.file_transfer.not_copied", "Cannot copy %s");
    static final TextKey NOT_MOVED = TextKey.of("jsc.file_transfer.not_moved", "Cannot move %s");

    static final TextKey INTO_ITSELF = TextKey.of("jsc.file_transfer.into_itself",
            "The destination folder is a subfolder of the source folder");
    static final TextKey NOT_READ = TextKey.of("jsc.file_transfer.not_read",
            "It is no longer there, or it is not a file that can be taken");
    static final TextKey NAME_TAKEN =
            TextKey.of("jsc.file_transfer.name_taken", "That name is already taken there");
    static final TextKey HOLDS_THE_SOURCE = TextKey.of("jsc.file_transfer.holds_the_source",
            "The folder it would replace is the one it is in");
    static final TextKey NO_FOLDER =
            TextKey.of("jsc.file_transfer.no_folder", "The folder could not be made there");
    static final TextKey NOT_WHOLE =
            TextKey.of("jsc.file_transfer.not_whole", "Not everything in the folder could be written");
    static final TextKey THROUGH_THE_DISK = TextKey.of("jsc.file_transfer.through_the_disk",
            "Between another machine and a drive, copy it to this computer first");

    private FileTransferTexts() {
    }
}
