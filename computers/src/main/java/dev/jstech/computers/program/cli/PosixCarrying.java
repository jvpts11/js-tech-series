/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * cp and mv at work: the last name is where the others go, a folder that takes each under its own name or, for a
 * single one, the name it is to have. A file already of that name is written over without a question, as a Unix's
 * always has, and only once the new one is safely on the disk.
 */
@TextHolder
final class PosixCarrying {

    private final CliContext ctx;
    private final String name;
    private final boolean move;
    private final PosixOptions asked;

    /* How deep a tree is followed, so a loop in a broken disk ends. */
    private static final int DEEPEST = 64;
    private static final TextKey SAME_FILE =
            TextKey.of("jsc.cli.posix.carry.same_file", "%s: '%s' and '%s' are the same file");
    private static final TextKey OMITTING =
            TextKey.of("jsc.cli.posix.carry.omitting", "%s: -r not specified; omitting directory '%s'");
    private static final TextKey WENT = TextKey.of("jsc.cli.posix.carry.went", "'%s' -> '%s'");
    private static final TextKey RENAMED = TextKey.of("jsc.cli.posix.carry.renamed", "renamed '%s' -> '%s'");
    private static final TextKey INTO_ITSELF =
            TextKey.of("jsc.cli.posix.carry.into_itself", "%s: cannot copy a directory, '%s', into itself, '%s'");

    private PosixCarrying(final CliContext ctx, final String name, final boolean move, final PosixOptions asked) {
        this.ctx = ctx;
        this.name = name;
        this.move = move;
        this.asked = asked;
    }

    /** Copies what the line names, or moves it, as its options say. */
    static void run(final CliContext ctx, final String name, final boolean move, final PosixOptions asked) {
        new PosixCarrying(ctx, name, move, asked).go();
    }

    private void go() {
        final List<String> sources = this.asked.names().subList(0, this.asked.names().size() - 1);
        final String to = this.asked.names().getLast();
        final boolean folder = DosCarrying.isFolder(this.ctx.computer(), dos(to));
        if (sources.size() > 1 && !folder) {
            this.ctx.out().error(PosixWords.notFolder(this.ctx.computer(), this.name, PosixWords.Doing.ANYTHING, to));
            return;
        }
        for (final String from : sources) {
            carry(from, folder ? inside(to, FileSwap.leaf(bare(from))) : to, 0);
        }
    }

    private void carry(final String from, final String to, final int depth) {
        final ICliComputer computer = this.ctx.computer();
        final String source = dos(bare(from));
        final String target = dos(bare(to));
        final boolean folder = DosCarrying.isFolder(computer, source);
        if (!folder && !FileSwap.taken(computer, source)) {
            this.ctx.out().error(PosixWords.noSuch(computer, this.name, PosixWords.Doing.LOOK_AT, from));
            return;
        }
        if (whole(source).equalsIgnoreCase(whole(target))) {
            this.ctx.out().error(SAME_FILE.with(this.name, from, to));
            return;
        }
        if (!PosixWords.folderThere(computer, target)) {
            this.ctx.out().error(PosixWords.noSuch(computer, this.name, doing(), to));
            return;
        }
        if (folder && !this.move) {
            copyFolder(from, to, source, target, depth);
            return;
        }
        final boolean over = !folder && FileSwap.taken(computer, target);
        if (over && this.asked.has('n')) {
            return;
        }
        final ICliComputer.FsResult result = over ? FileSwap.replace(computer, source, target, this.move)
                : this.move ? computer.moveTo(source, target) : computer.copyPath(source, target);
        if (!result.ok()) {
            this.ctx.out().error(PosixWords.complaint(computer, this.name, doing(), to, result.message()));
        } else if (this.asked.has('v')) {
            this.ctx.out().line((this.move ? RENAMED : WENT).with(from, to));
        }
    }

    /* A folder, a file at a time: into one of that name that is there already, or into one made for it. */
    private void copyFolder(final String from, final String to, final String source, final String target,
                            final int depth) {
        final ICliComputer computer = this.ctx.computer();
        if (!this.asked.has('r')) {
            this.ctx.out().error(OMITTING.with(this.name, from));
            return;
        }
        if ((whole(target) + "\\").toLowerCase(Locale.ROOT)
                .startsWith((whole(source) + "\\").toLowerCase(Locale.ROOT))) {
            this.ctx.out().error(INTO_ITSELF.with(this.name, from, to));
            return;
        }
        if (!DosCarrying.isFolder(computer, target)) {
            final ICliComputer.FsResult made = computer.makeDir(target);
            if (!made.ok()) {
                this.ctx.out().error(PosixWords.complaint(computer, this.name, PosixWords.Doing.MAKE_FOLDER, to,
                        made.message()));
                return;
            }
            if (this.asked.has('v')) {
                this.ctx.out().line(WENT.with(from, to));
            }
        }
        if (depth > DEEPEST) {
            return;
        }
        for (final ICliComputer.FsEntry entry : computer.listDisk(source).entries()) {
            carry(inside(from, entry.name()), inside(to, entry.name()), depth + 1);
        }
    }

    private PosixWords.Doing doing() {
        return this.move ? PosixWords.Doing.MOVE_TO : PosixWords.Doing.MAKE_FILE;
    }

    private String dos(final String typed) {
        return PosixPath.typed(this.ctx.computer(), typed);
    }

    /* A path whole, from its drive's letter, which is how two names of one file are told to be the same. */
    private String whole(final String path) {
        return path.startsWith("\\\\") ? path
                : DosPath.resolve(this.ctx.computer().currentLocation(), path).dosPath();
    }

    private static String inside(final String folder, final String leaf) {
        return folder.endsWith("/") ? folder + leaf : folder + "/" + leaf;
    }

    /* A folder's name without the slash it may be typed with at its end. */
    private static String bare(final String typed) {
        return typed.length() > 1 && typed.endsWith("/") ? typed.substring(0, typed.length() - 1) : typed;
    }
}
