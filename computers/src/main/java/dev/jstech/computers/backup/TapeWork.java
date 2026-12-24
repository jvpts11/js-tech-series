/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.core.uuid.NetworkUuid;
import java.util.Set;
import java.util.UUID;

/**
 * Something the Backup Service gave a Tape Library to do, waiting for its drive: a backup to write, or one to read back
 * and restore. Which tape and where on it is worked out when the drive takes it, from the tapes as they are then, so a
 * write queued behind another lands after it. Saved with the block that holds the library ({@link TapeWorkNbt}), so
 * what waited as its chunk or the world went goes on when it is back, its tape wound again from where its head is.
 */
public sealed interface TapeWork permits TapeWork.Write, TapeWork.Read {

    /** The job it is for, as the console names it. */
    String job();

    /**
     * A backup to write onto the first tape with room for it, and, when it is larger than that room, on the next tape
     * after, part by part, as tape backup software spans a backup over its tapes.
     *
     * @param backup      the backup, kept by the world once it is written
     * @param size        how much of a tape it takes, in items of the library's era
     * @param serviceRack the rack of the server running the service whose job it is, as a packed position
     * @param serviceRow  that server's row
     * @param written     how much of it the tapes before already hold
     * @param part        the part being written now, from 1
     * @param parts       how many parts it takes on the tapes the library had when it was queued
     */
    record Write(BackupArchive.Backup backup, long size, long serviceRack, int serviceRow, long written, int part,
                 int parts) implements TapeWork {

        @Override
        public String job() {
            return backup.job();
        }

        /** What is left once {@code piece} more went on the tape now full: the next part, on the next tape. */
        public Write after(final long piece) {
            return new Write(backup, size, serviceRack, serviceRow, written + piece, part + 1,
                    Math.max(parts, part + 1));
        }
    }

    /**
     * A backup to read back and restore.
     *
     * @param backup  the backup
     * @param job     the job that made it
     * @param network the network it is restored onto
     * @param parts   what of it is restored
     * @param images  the computers whose system images are restored, by their nodes
     * @param piece   the part of it read now, from 1: a backup spanning tapes is read tape by tape
     */
    record Read(UUID backup, String job, NetworkUuid network, Set<BackupPart> parts, Set<UUID> images, int piece)
            implements TapeWork {

        public Read {
            parts = Set.copyOf(parts);
            images = Set.copyOf(images);
        }

        /** The same restore, at the next part of the backup. */
        public Read next() {
            return new Read(backup, job, network, parts, images, piece + 1);
        }
    }
}
