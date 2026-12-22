/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

/**
 * A RESTORE (computers/docs/design/operations.md, "Upkeep of the storage"): a backup put back as the Backup Console
 * puts it, named by its job, for that job's newest backup, or by its id as the console shows it:
 * {@code RESTORE BACKUP 'nightly'}. Pure: no part of the game.
 *
 * @param backup the job's name or the backup's id
 */
public record IqlRestore(String backup) implements IIqlRequest {

    public IqlRestore {
        backup = backup == null ? "" : backup.strip();
    }

    static IqlRestore parse(final IqlCursor words) {
        words.expect("RESTORE");
        words.expect("BACKUP");
        final String backup = words.name(IqlError.A_BACKUP_JOB);
        words.end();
        return new IqlRestore(backup);
    }
}
