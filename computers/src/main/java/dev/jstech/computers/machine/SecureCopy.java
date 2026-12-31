/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.program.cli.ScpPath;
import dev.jstech.computers.program.cli.SecureCopied;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * scp: a file, or a folder with all in it, carried between this computer and one a remote shell reaches, on its own
 * network or on one federated with it (computers/docs/design/internet.md). Each end reads and writes its own drives at
 * its own shell, so a path means there what it means at that computer's prompt; a path that begins nowhere is read from
 * the home folder of the account signed in with. What is already there is written over, as scp does.
 */
@TextHolder
public final class SecureCopy {

    private final ServerCliComputer here;
    private final ServerLevel level;
    private final RemoteComputerService remotes;

    private static final TextKey NOT_REGULAR = TextKey.of("jsc.service.scp.not_regular",
            "%s: not a regular file (a folder is copied with -r)");
    private static final TextKey NO_SUCH_FILE = TextKey.of("jsc.service.scp.no_such_file",
            "%s: No such file or directory");
    private static final TextKey INTO_ITSELF = TextKey.of("jsc.service.scp.into_itself",
            "%s: a folder cannot be copied into itself");
    /* How deep a folder is followed: deeper than any a player makes, short of one that never ends. */
    private static final int MOST_DEPTH = 32;

    public SecureCopy(final ServerCliComputer here, final ServerLevel level, final RemoteComputerService remotes) {
        this.here = here;
        this.level = level;
        this.remotes = remotes;
    }

    /** Copies what {@code from} names to where {@code to} says; {@code folders} lets a folder go with all in it. */
    public SecureCopied copy(final String from, final String to, final boolean folders) {
        final ScpPath source = ScpPath.parse(from);
        final ScpPath target = ScpPath.parse(to);
        final End near = this.end(source);
        final End far = this.end(target);
        final Text refused = near.refusal() != null ? near.refusal() : far.refusal();
        if (refused != null) {
            return SecureCopied.refused(refused);
        }
        final DosPath.Location at = near.locate(source.path());
        final DosPath.Location told = far.locate(target.path());
        final List<SecureCopied.File> copied = new ArrayList<>();
        // A folder that is there takes the copy in, under the name it had.
        final DosPath.Location into = far.isFolder(told) && !at.isRoot() ? told.child(at.name()) : told;
        if (!near.isFolder(at)) {
            return new SecureCopied(copied, this.file(near, at, from, far, into, copied));
        }
        if (!folders) {
            return SecureCopied.refused(NOT_REGULAR.with(from));
        }
        if (near.sameComputer(far) && (within(into, at) || within(at, into))) {
            return SecureCopied.refused(INTO_ITSELF.with(from));
        }
        return new SecureCopied(copied, this.folder(near, at, far, into, copied, 0));
    }

    /* Whether {@code path} is {@code folder} or lies in it, whatever the case of either. */
    private static boolean within(final DosPath.Location path, final DosPath.Location folder) {
        final String in = path.dosPath().toLowerCase(Locale.ROOT) + "\\";
        return in.startsWith(folder.dosPath().toLowerCase(Locale.ROOT) + "\\");
    }

    /* Copies one file; why not, when it could not be, and null when it was. */
    @Nullable
    private Text file(final End from, final DosPath.Location at, final String typed, final End to,
                      final DosPath.Location into, final List<SecureCopied.File> copied) {
        final ICliComputer.FsResult read = from.run(shell -> shell.readFile(at.dosPath()));
        if (!read.ok()) {
            return NO_SUCH_FILE.with(typed);
        }
        final String text = read.message().english();
        final int dot = into.name().lastIndexOf('.');
        // A program built on one computer goes as it was made, though it is no file a player writes.
        final boolean made = FileType.of(dot < 0 ? "" : into.name().substring(dot + 1)).virtualProjection();
        final ICliComputer.FsResult written = to.run(shell -> made ? shell.writeMade(into.dosPath(), text)
                : shell.writeFile(into.dosPath(), text));
        if (!written.ok()) {
            return written.message();
        }
        copied.add(new SecureCopied.File(at.name(), text.length()));
        return null;
    }

    /* Copies a folder and all in it, stopping at the first thing that cannot be; why, or null when all of it went. */
    @Nullable
    private Text folder(final End from, final DosPath.Location at, final End to, final DosPath.Location into,
                        final List<SecureCopied.File> copied, final int depth) {
        if (!to.isFolder(into)) {
            final ICliComputer.FsResult made = to.run(shell -> shell.makeDir(into.dosPath()));
            if (!made.ok()) {
                return made.message();
            }
        }
        final ICliComputer.FsResult listed = from.run(shell -> shell.listDisk(at.dosPath()));
        final List<ICliComputer.FsEntry> entries = listed.entries() == null ? List.of() : listed.entries();
        for (final ICliComputer.FsEntry entry : entries) {
            final String name = entry.isDir() || entry.ext().isEmpty() || entry.name().endsWith("." + entry.ext())
                    ? entry.name() : entry.name() + "." + entry.ext();
            Text why = null;
            if (!entry.isDir()) {
                why = this.file(from, at.child(name), name, to, into.child(name), copied);
            } else if (depth < MOST_DEPTH) {
                why = this.folder(from, at.child(name), to, into.child(name), copied, depth + 1);
            }
            if (why != null) {
                return why;
            }
        }
        return null;
    }

    private End end(final ScpPath path) {
        if (path.host().isEmpty()) {
            return new End(null, this.here, null);
        }
        final RemoteComputerService.Reached reached = this.remotes.reachable(path.host());
        return reached.session() == null ? new End(null, this.here, reached.refusal())
                : new End(reached.session(), reached.session().shell(this.level), null);
    }

    /* One end of a copy: this computer when there is no session, or what the session reaches. */
    private record End(@Nullable SshTerminal.Session session, ServerCliComputer shell, @Nullable Text refusal) {

        <T> T run(final Function<ServerCliComputer, T> work) {
            return SshTerminal.within(this.session, () -> work.apply(this.shell));
        }

        /* Where a path typed for this end leads on its drives. */
        DosPath.Location locate(final String typed) {
            return this.run(at -> {
                final boolean posix = at.shellFamily() == ShellFamily.POSIX;
                final DosPath.Location home = posix ? PosixPath.home(at.tree())
                        : DosPath.Location.root(PosixPath.SYSTEM_DRIVE);
                final String path = posix ? PosixPath.typed(at, typed) : typed;
                return DosPath.resolve(this.session == null ? at.currentLocation() : home, path);
            });
        }

        /* Whether a folder is there. A listing of a path that is not comes back empty, so the one above is asked. */
        boolean isFolder(final DosPath.Location at) {
            if (at.isRoot()) {
                return true;
            }
            final ICliComputer.FsResult above = this.run(shell -> shell.listDisk(at.parent().dosPath()));
            return above.ok() && above.entries() != null && above.entries().stream()
                    .anyMatch(entry -> entry.isDir() && entry.name().equalsIgnoreCase(at.name()));
        }

        boolean sameComputer(final End other) {
            return this.shell.hostBlock() == other.shell.hostBlock() && Objects.equals(this.session, other.session);
        }
    }
}
