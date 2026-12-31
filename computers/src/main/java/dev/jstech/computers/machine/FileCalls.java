/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.IWorldCall;
import dev.jstech.computers.vm.program.OpenFile;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;

/**
 * The calls a program makes on the machine's drives, answered by its {@link FileService}.
 *
 * <p>Nothing here is free: a disk is slower than adding two numbers, and what each call costs is declared beside it. A
 * read or a write also says how many bytes it moved, since a large file costs more to move than a small one.
 */
@TextHolder
final class FileCalls {

    private static final String STRING = "string";
    /* Why a call on files answered no, which a program in the new Σ reads back with last_error(). */
    private static final TextKey NO_MODE = TextKey.of("jsc.vm.files.no_mode",
            "'%s' is no mode fopen knows: use r, w, a, r+, w+ or a+");
    private static final TextKey NO_PATH = TextKey.of("jsc.vm.files.no_path", "no file was named");
    private static final TextKey TOO_MANY = TextKey.of("jsc.vm.files.too_many",
            "the program has %s files open, as many as the machine allows");
    private static final TextKey NOT_WRITTEN = TextKey.of("jsc.vm.files.not_written", "%s could not be written");
    private static final TextKey NOT_DELETED = TextKey.of("jsc.vm.files.not_deleted", "%s could not be deleted");
    private static final TextKey NOT_MADE = TextKey.of("jsc.vm.files.not_made", "the folder %s could not be made");
    private static final TextKey NOT_MOVED = TextKey.of("jsc.vm.files.not_moved", "%s could not be moved");

    private FileCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        file(bindings, "Exists", (files, call, target, arguments, line) -> files.exists(at(files, call, arguments)),
                STRING);
        file(bindings, "Size", (files, call, target, arguments, line) -> files.sizeOf(at(files, call, arguments)),
                STRING);
        file(bindings, "Changed", (files, call, target, arguments, line) ->
                files.changedAt(at(files, call, arguments)), STRING);
        file(bindings, "Read", (files, call, target, arguments, line) -> {
            final ICliComputer.FsResult read = files.read(at(files, call, arguments));
            // A program reads in the machine's language: the file's own words, or why there were none.
            if (!read.ok()) {
                throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, read.message(), Halt.Thrown.FILE_NOT_FOUND);
            }
            final String found = read.message().english();
            call.moved(FileService.bytesOf(found));
            return found;
        }, STRING);
        file(bindings, "TryRead", (files, call, target, arguments, line) -> {
            // What was found is filled in beside the answer, and is empty when nothing was.
            final ICliComputer.FsResult read = files.read(at(files, call, arguments));
            final String found = read.ok() ? read.message().english() : "";
            call.moved(FileService.bytesOf(found));
            arguments[1] = found;
            return read.ok();
        }, STRING, "out " + STRING);
        file(bindings, "Write", (files, call, target, arguments, line) -> {
            final String text = text(arguments);
            call.moved(FileService.bytesOf(text));
            return said(call, files.write(at(files, call, arguments), text), NOT_WRITTEN, path(arguments));
        }, STRING, STRING);
        file(bindings, "Append", (files, call, target, arguments, line) -> {
            // Only what is added is moved: the file is added to where it ends, not read and written again.
            final String text = text(arguments);
            call.moved(FileService.bytesOf(text));
            return said(call, files.append(at(files, call, arguments), text), NOT_WRITTEN, path(arguments));
        }, STRING, STRING);
        file(bindings, "Delete", (files, call, target, arguments, line) ->
                said(call, files.delete(at(files, call, arguments)), NOT_DELETED, path(arguments)), STRING);
        file(bindings, "MkDir", (files, call, target, arguments, line) ->
                said(call, files.makeFolder(at(files, call, arguments)), NOT_MADE, path(arguments)), STRING);
        file(bindings, "List", (files, call, target, arguments, line) -> {
            final Values.ListValue names = new Values.ListValue();
            names.items().addAll(files.list(at(files, call, arguments)));
            call.rows(names.items().size());
            return names;
        }, STRING);
        file(bindings, "Move", (files, call, target, arguments, line) ->
                said(call, files.move(at(files, call, arguments), files.pathFor(call.callerId(), text(arguments))),
                        NOT_MOVED, path(arguments)), STRING, STRING);
        file(bindings, "Open", FileCalls::open, STRING, STRING);
        MachineCalls.bind(bindings, MachineServices::files, OpenFile.TYPE, "Close", FileCalls::close);
        directory(bindings);
    }

    /* What a call answered, with why it answered no told to the program when it did. */
    private static boolean said(final IWorldCall call, final boolean done, final TextKey why, final String path) {
        if (!done) {
            call.failed(why.with(path).english());
        }
        return done;
    }

    /* The machine's folders, read from the same listing File.List gives, where a folder's name ends with a slash. */
    private static void directory(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        folder(bindings, "Exists", (files, call, target, arguments, line) ->
                files.folderExists(at(files, call, arguments)));
        folder(bindings, "Make", (files, call, target, arguments, line) ->
                files.makeFolder(at(files, call, arguments)));
        folder(bindings, "Delete", (files, call, target, arguments, line) ->
                files.removeDir(at(files, call, arguments)).ok());
        folder(bindings, "Files", (files, call, target, arguments, line) -> named(call, files, arguments, false));
        folder(bindings, "Folders", (files, call, target, arguments, line) -> named(call, files, arguments, true));
    }

    /* The names in a folder: its folders' without their slash, or its files'. */
    private static Values.ListValue named(final IWorldCall call, final FileService files, final Object[] arguments,
                                          final boolean folders) {
        final Values.ListValue names = new Values.ListValue();
        for (final String name : files.list(at(files, call, arguments))) {
            final boolean folder = name.endsWith("/");
            if (folder == folders) {
                names.items().add(folder ? name.substring(0, name.length() - 1) : name);
            }
        }
        call.rows(names.items().size());
        return names;
    }

    private static void folder(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                               final MachineCalls.IServiceFunction<FileService> function) {
        MachineCalls.bind(bindings, MachineServices::files, "Directory", name, function, STRING);
    }

    /**
     * A file opened as C's fopen opens one: what it holds read into the program, or nothing when it is not there to
     * be read or the mode is none C has. One opened to be written from nothing reads nothing, and is only written, as
     * a whole, when it is closed.
     */
    private static Object open(final FileService files, final IWorldCall call, final Object target,
                               final Object[] arguments, final int line) {
        final String path = path(arguments);
        final String mode = OpenFile.mode(text(arguments));
        // A machine holds a program to so many files open at once, and fopen says no to one more, as C's does.
        if (mode == null) {
            call.failed(NO_MODE.with(text(arguments)).english());
            return null;
        }
        if (path.isBlank()) {
            call.failed(NO_PATH.text().english());
            return null;
        }
        if (call.openFiles() >= files.openFileLimit()) {
            call.failed(TOO_MANY.with(call.openFiles()).english());
            return null;
        }
        String held = "";
        if (!OpenFile.startsEmpty(mode)) {
            final ICliComputer.FsResult read = files.read(at(files, call, arguments));
            if (read.ok()) {
                held = read.message().english();
            } else if (OpenFile.needsFile(mode)) {
                call.failed(read.message().english());
                return null;
            }
        }
        call.moved(FileService.bytesOf(held));
        return OpenFile.opened(path, mode, held);
    }

    /**
     * Closes a file the program opened, writing back what it holds when anything was written to it. A file that could
     * not be written stops the program saying why, rather than losing what it wrote without a word.
     */
    private static Object close(final FileService files, final IWorldCall call, final Object target,
                                final Object[] arguments, final int line) {
        if (!OpenFile.isOpen(target)) {
            return null;
        }
        final Values.Obj file = (Values.Obj) target;
        OpenFile.close(file);
        if (OpenFile.changed(file)) {
            final String text = OpenFile.text(file);
            call.moved(FileService.bytesOf(text));
            final ICliComputer.FsResult written = files.writeFile(files.pathFor(call.callerId(),
                    OpenFile.path(file)), text);
            if (!written.ok()) {
                throw new Halt(Halt.Reason.REFUSED, line, written.message(), Halt.Thrown.IO);
            }
        }
        return null;
    }

    private static void file(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                             final MachineCalls.IServiceFunction<FileService> function, final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::files, "File", name, function, parameters);
    }

    /* The file of the machine the call is about: the path as given, or inside the container of a program in one. */
    private static String at(final FileService files, final IWorldCall call, final Object[] arguments) {
        return files.pathFor(call.callerId(), path(arguments));
    }

    /** The first argument, which is the path the call is about. */
    private static String path(final Object[] arguments) {
        return arguments.length == 0 ? "" : String.valueOf(arguments[0]);
    }

    /** The second argument of a write, which is the text to put there. */
    private static String text(final Object[] arguments) {
        return arguments.length < 2 ? "" : String.valueOf(arguments[1]);
    }
}
