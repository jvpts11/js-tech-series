/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * rm at work: every name it was given, a folder with all there is in it when {@code -r} says so, one after the other,
 * stopping to ask before each with {@code -i}. What cannot go is complained of and the rest goes all the same, as a
 * Unix's always has.
 */
@TextHolder
final class PosixRemoving {

    private final CliContext ctx;
    private final PosixOptions asked;
    private final Deque<String> left;

    private static final String NAME = "rm";
    /* How deep a tree is followed, so a loop in a broken disk ends. */
    private static final int DEEPEST = 64;
    /* What a player answers yes with, in the words of the languages the question is asked in. */
    private static final String YES = "ys";
    private static final TextKey REMOVE_FILE =
            TextKey.of("jsc.cli.posix.rm.ask_file", "rm: remove regular file '%s'? ");
    private static final TextKey REMOVE_FOLDER =
            TextKey.of("jsc.cli.posix.rm.ask_folder", "rm: remove directory '%s'? ");
    private static final TextKey REMOVED = TextKey.of("jsc.cli.posix.rm.removed", "removed '%s'");
    private static final TextKey REMOVED_FOLDER =
            TextKey.of("jsc.cli.posix.rm.removed_folder", "removed directory '%s'");
    private static final TextKey ROOT = TextKey.of("jsc.cli.posix.rm.root",
            "rm: it is dangerous to operate recursively on '/'");

    private PosixRemoving(final CliContext ctx, final PosixOptions asked) {
        this.ctx = ctx;
        this.asked = asked;
        this.left = new ArrayDeque<>(asked.names());
    }

    /** Removes what the line names, as its options say. */
    static void run(final CliContext ctx, final PosixOptions asked) {
        final TtyScript script = new PosixRemoving(ctx, asked).go();
        if (script.steps().stream().anyMatch(TtyScript.Ask.class::isInstance)) {
            ctx.out().start(new TtyScriptProcess(script));
            return;
        }
        for (final TtyScript.IStep step : script.steps()) {
            if (step instanceof TtyScript.Say say) {
                ctx.out().line(say.line());
            }
        }
    }

    /* Removes them up to the first that is asked about, or up to the last of them. */
    private TtyScript go() {
        final TtyScript.Builder out = TtyScript.script();
        while (!this.left.isEmpty()) {
            final String named = this.left.peekFirst();
            final String path = PosixPath.typed(this.ctx.computer(), named);
            final boolean folder = DosCarrying.isFolder(this.ctx.computer(), path);
            if (!folder && !FileSwap.taken(this.ctx.computer(), path)) {
                this.left.removeFirst();
                if (!this.asked.has('f')) {
                    out.say(error(PosixWords.noSuch(this.ctx.computer(), NAME, PosixWords.Doing.REMOVE, named)));
                }
            } else if (folder && !this.asked.has('r')) {
                this.left.removeFirst();
                out.say(error(PosixWords.isFolder(this.ctx.computer(), NAME, PosixWords.Doing.REMOVE, named)));
            } else if (this.asked.has('i') && !this.asked.has('f')) {
                return out.ask(CliLine.plain((folder ? REMOVE_FOLDER : REMOVE_FILE).with(named)),
                        answer -> answered(answer, named, path, folder)).done();
            } else {
                this.left.removeFirst();
                remove(out, named, path, folder, 0);
            }
        }
        return out.done();
    }

    private TtyScript answered(final String answer, final String named, final String path, final boolean folder) {
        this.left.removeFirst();
        final TtyScript.Builder out = TtyScript.script();
        final String said = answer.strip();
        if (!said.isEmpty() && YES.indexOf(Character.toLowerCase(said.charAt(0))) >= 0) {
            remove(out, named, path, folder, 0);
        }
        return out.then(go()).done();
    }

    /* Removes one, the deepest of a folder's first, saying each that goes with -v and each that does not. */
    private void remove(final TtyScript.Builder out, final String named, final String path, final boolean folder,
                        final int depth) {
        final ICliComputer computer = this.ctx.computer();
        if (folder) {
            if (DosPath.resolve(computer.currentLocation(), path).segments().isEmpty()) {
                out.say(error(ROOT.text()));
                return;
            }
            final List<ICliComputer.FsEntry> held = depth > DEEPEST ? List.of() : computer.listDisk(path).entries();
            for (final ICliComputer.FsEntry entry : held) {
                remove(out, inside(named, entry.name()), DosCarrying.inside(path, entry.name()), entry.isDir(),
                        depth + 1);
            }
        }
        final ICliComputer.FsResult gone = folder ? computer.removeDir(path) : computer.deleteFile(path);
        if (!gone.ok()) {
            out.say(error(PosixWords.complaint(computer, NAME, PosixWords.Doing.REMOVE, named, gone.message())));
        } else if (this.asked.has('v')) {
            out.say(CliLine.plain((folder ? REMOVED_FOLDER : REMOVED).with(named)));
        }
    }

    private static String inside(final String folder, final String name) {
        return folder.endsWith("/") ? folder + name : folder + "/" + name;
    }

    private static CliLine error(final Text words) {
        return new CliLine(words, CliStyle.ERROR);
    }
}
