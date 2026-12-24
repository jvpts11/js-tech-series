/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.machine.ComputerFolder;
import dev.jstech.computers.api.machine.FileAnswer;
import dev.jstech.computers.api.machine.FileEntry;
import dev.jstech.computers.api.machine.IComputerFiles;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.WrittenPaths;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.MachineSeal;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.PosixPath;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

/**
 * A machine's files as another mod reaches them (computers/docs/design/api.md): the same service its prompt goes
 * through, so what is refused there is refused here in the same words. It always stands at the root of the system
 * disk, wherever the terminals of the machine stand.
 */
final class OpenFiles implements IComputerFiles {

    private final IOsHost host;
    private final IComputerTerminalHost terminal;
    private final ServerLevel level;

    OpenFiles(final IOsHost host, final IComputerTerminalHost terminal, final ServerLevel level) {
        this.host = host;
        this.terminal = terminal;
        this.level = level;
    }

    @Override
    public FileAnswer read(final String path) {
        return with(path, (files, at) -> {
            final ICliComputer.FsResult read = files.readFile(at);
            // What a file holds comes back as the answer's words, which are the file's own and not a message.
            return read.ok() ? new FileAnswer(true, Text.EMPTY, read.message().english()) : answer(read);
        });
    }

    @Override
    public FileAnswer write(final String path, final String content) {
        /*
         * A program lays down what programs make: a picture, a recording. Every other kind is refused where a player at
         * the prompt would be refused it: a system's settings, a pattern, a model or a stock's own file is no text
         * that somebody may put in its place.
         */
        final FileType kind = FileType.ofPath(path.replace('\\', '/'));
        final boolean made = kind.writtenByPrograms() || kind.recording() || MachineSeal.made(kind, content);
        return with(path, (files, at) -> answer(made ? files.installFile(at, content)
                : files.writeFile(at, content)));
    }

    @Override
    public FileAnswer append(final String path, final String content) {
        return with(path, (files, at) -> answer(files.appendFile(at, content)));
    }

    @Override
    public FileAnswer delete(final String path) {
        return with(path, (files, at) -> answer(files.deleteFile(at)));
    }

    @Override
    public FileAnswer move(final String from, final String to) {
        return with(from, (files, at) -> answer(files.moveTo(at, spelled(to))));
    }

    @Override
    public FileAnswer makeFolder(final String path) {
        return with(path, (files, at) -> answer(files.makeDir(at)));
    }

    @Override
    public boolean exists(final String path) {
        return with(path, FileService::exists);
    }

    @Override
    public boolean folderExists(final String path) {
        return with(path, FileService::folderExists);
    }

    @Override
    public List<FileEntry> list(final String path) {
        return with(path, (files, at) -> {
            final ICliComputer.FsResult listing = files.listDisk(at);
            return listing.ok() ? listing.entries().stream()
                    .map(entry -> new FileEntry(entry.name(), entry.isDir(), entry.readOnly(), entry.modified()))
                    .toList() : List.of();
        });
    }

    @Override
    public String folder(final ComputerFolder folder) {
        return WrittenPaths.folder(host.installedOs(), folder);
    }

    /* Work done on the files at a path already spelled the way the service reads one. */
    @FunctionalInterface
    private interface IFileWork<T> {
        T on(FileService files, String path);
    }

    /* A server in a rack reads its own disks only while the rack answers as it, so everything is asked as itself. */
    private <T> T with(final String path, final IFileWork<T> work) {
        return host.asItself(() -> {
            final FileService files = new ServerCliComputer(terminal, level).filesAt(() -> DosPath.Location.root('C'));
            return work.on(files, spelled(path));
        });
    }

    /* The service reads a drive's path; a Unix's is turned into one by the system's own tree of mounts. */
    private String spelled(final String path) {
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        if (shell.shellFamily() != ShellFamily.POSIX) {
            return path;
        }
        final boolean rooted = path.startsWith("/") || path.startsWith("~");
        return PosixPath.toDos(shell.tree(), rooted ? path : "/" + path);
    }

    private static FileAnswer answer(final ICliComputer.FsResult result) {
        return new FileAnswer(result.ok(), result.message(), "");
    }
}
