/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.operation.payload.files.SaveBuiltPayload;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.vm.listing.PackedListing;
import dev.jstech.core.text.Text;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Files a program on the glass sends to be saved, each checked against what a file holds before it goes.
 *
 * <p>A message longer than its cap is not cut on the way: writing it throws, and the player is dropped from the
 * game. So every save that sends text the player or a compiler made goes through here, and a file that is too
 * long stays on the glass with a word to the player instead.
 */
public final class FileSaves {

    private FileSaves() {
    }

    /**
     * Sends the file to be saved; false, with nothing sent, when it is longer than a file holds or its path longer
     * than a disk's paths go, which a program's own save path can be. The machine answers every save, so whoever calls
     * this says right after it that it waits for the answer ({@link CodeFileReplies#expectSaved}); one that does not
     * wait sends with {@link #sendUnheard} instead.
     */
    public static boolean send(final IHostAddress host, final String path, final String content) {
        if (content.length() > SaveFilePayload.MAX_CONTENT || path.length() > FsPaths.MAX_PATH_LENGTH) {
            return false;
        }
        PacketDistributor.sendToServer(new SaveFilePayload(host, path, content));
        return true;
    }

    /** The same, with the machine's answer handed to {@code heard} when it comes. */
    public static boolean send(final IHostAddress host, final String path, final String content,
                               final CodeFileReplies.IReader heard) {
        if (!send(host, path, content)) {
            return false;
        }
        CodeFileReplies.expectSaved(heard);
        return true;
    }

    /**
     * The same, for a file nobody waits to hear of, a list of recent folders or an empty file just made: the machine's
     * answer to it is taken as its own, and not as the answer to whatever is saved next.
     */
    public static boolean sendUnheard(final IHostAddress host, final String path, final String content) {
        if (!send(host, path, content)) {
            return false;
        }
        CodeFileReplies.expectSavedUnheard();
        return true;
    }

    /**
     * Sends a program a studio built to be written where the machine's own build writes one, with the memory it asks
     * for in the {@code .config} beside it; false, with nothing sent, when it is too long to travel.
     */
    public static boolean sendBuilt(final IHostAddress host, final String path, final String listing, final int heapMb,
                                    final String builtFor) {
        // One too long for a file goes packed, as the machine's own build keeps it.
        final String program = PackedListing.fitted(listing, StoredFile.PART_CHARS);
        if (program.length() > StoredFile.mostOf(program) || path.length() > FsPaths.MAX_PATH_LENGTH) {
            return false;
        }
        // The build says for itself how it went; the machine's answer is still not the next save's.
        CodeFileReplies.expectSavedUnheard();
        PacketDistributor.sendToServer(new SaveBuiltPayload(host, path, program, heapMb,
                builtFor.length() > SaveBuiltPayload.MOST_BUILT_FOR ? "" : builtFor));
        return true;
    }

    /** What the player is told about a file too long to save. */
    public static Text tooLong(final String content) {
        return EditorTexts.TOO_LONG.with(content.length(), SaveFilePayload.MAX_CONTENT);
    }

    /** What the player is told of a program {@link #sendBuilt} refused: its length packed, and the most it may be. */
    public static Text tooLongBuilt(final String path, final String listing) {
        return path.length() > FsPaths.MAX_PATH_LENGTH ? tooLong(path, listing)
                : EditorTexts.TOO_LONG.with(PackedListing.fitted(listing, StoredFile.PART_CHARS).length(),
                        StoredFile.MOST_PROGRAM_CHARS);
    }

    /** What the player is told about a file {@link #send} refused: its path too long, or else its content. */
    public static Text tooLong(final String path, final String content) {
        return path.length() > FsPaths.MAX_PATH_LENGTH
                ? EditorTexts.PATH_TOO_LONG.with(path.length(), FsPaths.MAX_PATH_LENGTH) : tooLong(content);
    }
}
