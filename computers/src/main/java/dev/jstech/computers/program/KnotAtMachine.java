/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.knot.DiskFolder;
import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.knot.KnotService;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.program.cli.ICliKnot;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Knot at one machine's prompt, or in its window: its system disk's folders and the hubs its network reaches.
 *
 * @param machine the machine
 * @param author  the player at it, or its own name when a program it runs asks
 */
public record KnotAtMachine(IOsHost machine, ServerLevel level, String author) implements ICliKnot {

    @Nullable
    @Override
    public String repositoryAbove(final String folder) {
        return this.machine.systemDisk().isEmpty() ? null : DiskFolder.above(this.machine, folder);
    }

    @Override
    public IKnotFiles files(final String folder) {
        return new DiskFolder(this.machine, FileAccess.filesystemKindOf(this.machine), folder, this.now());
    }

    @Override
    public boolean holds(final String folder) {
        final FilesystemKind kind = FileAccess.filesystemKindOf(this.machine);
        return !DiskFilesystem.list(this.machine.systemDisk(), folder, kind).isEmpty()
                || !DiskFilesystem.listDirs(this.machine.systemDisk(), folder, kind).isEmpty();
    }

    @Override
    public long now() {
        return this.level.getDayTime();
    }

    @Override
    public Far far(final String address) {
        final KnotService.Reached reached = KnotService.remote(this.level, this.machine, address);
        if (reached.site() == null) {
            return lost(reached.why() == KnotService.Lost.BAD_ADDRESS ? Lost.BAD_ADDRESS : Lost.NO_HUB);
        }
        final KnotService.Site site = reached.site();
        final KnotService.Rights rights = KnotService.rights(this.level, this.machine.networkUuid(), site.network());
        final KnotHub hub = site.hub();
        final KnotHub.Repo repo = hub.repo(reached.path().owner(), reached.path().repo());
        // One it may not see is not there, as far as it is told.
        return !rights.see() ? lost(Lost.MAY_NOT_SEE) : repo == null || !KnotHub.reads(repo, this.author)
                ? new Far(hub, null, false, Lost.NO_REPOSITORY, site::changed)
                : new Far(hub, repo, rights.send() && KnotHub.writes(repo, this.author), null, site::changed);
    }

    @Nullable
    @Override
    public Near hub() {
        final KnotService.Near near = KnotService.nearest(this.level, this.machine.networkUuid());
        return near == null ? null : new Near(near.site().hub(), near.site().hostname(), near.network(), near.see(),
                near.send(), near.site()::changed);
    }

    private static Far lost(final Lost why) {
        return new Far(null, null, false, why, () -> { });
    }
}
