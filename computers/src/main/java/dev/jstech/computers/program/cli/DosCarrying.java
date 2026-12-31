/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.core.text.Glob;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/**
 * Files being copied or moved from the DOS family's prompt, one after the other, stopping to ask before one is written
 * over another of its name.
 *
 * <p>The question is the family's own, answered yes, no or all, and {@code /Y} answers it beforehand. With nothing in
 * the way the files are carried at once, so a copy in a batch file or behind another command works like any other.
 */
@TextHolder
final class DosCarrying {

    private final CliContext ctx;
    private final boolean move;
    private final Deque<Trip> left = new ArrayDeque<>();
    private boolean overAll;
    private int carried;

    private static final TextKey OVERWRITE = TextKey.of("jsc.cli.dos.carry.overwrite", "Overwrite %s? (Yes/No/All): ");
    private static final TextKey ONTO_ITSELF = TextKey.of("jsc.cli.dos.carry.onto_itself",
            "The file cannot be copied onto itself.");
    /* The count as this family has always written it, in the one form for any number. */
    private static final TextKey COPIED = TextKey.of("jsc.cli.dos.carry.copied", "        %s file(s) copied.");
    private static final TextKey MOVED = TextKey.of("jsc.cli.dos.carry.moved", "        %s file(s) moved.");
    /* What a player answers with, in the words of the languages the question is asked in. */
    private static final String YES = "ys";
    private static final String NO = "n";
    private static final String ALL = "at";
    /* How deep a tree is followed, so a loop in a broken disk ends. */
    private static final int DEEPEST = 64;

    private DosCarrying(final CliContext ctx, final boolean move, final boolean overAll) {
        this.ctx = ctx;
        this.move = move;
        this.overAll = overAll;
    }

    /** Copies what {@code from} names, a star in it opened out, to {@code to}, or moves it there. */
    static void carry(final CliContext ctx, final String from, final String to, final boolean move,
                      final boolean overAll) {
        final DosCarrying work = new DosCarrying(ctx, move, overAll);
        for (final String one : work.named(from)) {
            work.left.add(new Trip(one, work.landing(one, to)));
        }
        work.begin();
    }

    /** Copies the files of a folder to another, those in the folders inside it with them when {@code deep}. */
    static void carryFolder(final CliContext ctx, final String from, final String to, final boolean deep,
                            final boolean overAll) {
        final DosCarrying work = new DosCarrying(ctx, false, overAll);
        work.gather(from, to, deep, 0);
        work.begin();
    }

    /**
     * Whether a name is a folder there. The DOS family lists a folder that is not there as an empty one, so on it the
     * folder is looked for by its name in the one above; the root of a drive or of a share is one if it lists at all.
     */
    static boolean isFolder(final ICliComputer computer, final String path) {
        final String bare = path.length() > 1 && (path.endsWith("\\") || path.endsWith("/"))
                ? path.substring(0, path.length() - 1) : path;
        final String name = leaf(bare);
        final String above = bare.substring(0, bare.length() - name.length());
        final NetPath shared = NetPath.parse(path);
        if (computer.shellFamily() == ShellFamily.POSIX || name.isEmpty() || name.endsWith(":") || name.equals(".")
                || name.equals("..") || shared != null && shared.rest().isEmpty()) {
            return !computer.readFile(path).ok() && computer.listDisk(path).ok();
        }
        return computer.listDisk(above).entries().stream()
                .anyMatch(entry -> entry.isDir() && entry.name().equalsIgnoreCase(name));
    }

    /** A name inside a folder, whether the folder was typed with its last stroke or without. */
    static String inside(final String folder, final String name) {
        return folder.isEmpty() || folder.endsWith("\\") || folder.endsWith("/") ? folder + name : folder + "\\" + name;
    }

    private void gather(final String from, final String to, final boolean deep, final int depth) {
        final ICliComputer.FsResult listed = this.ctx.computer().listDisk(from);
        if (!listed.ok() || depth > DEEPEST) {
            return;
        }
        if (!isFolder(this.ctx.computer(), to)) {
            this.ctx.computer().makeDir(to);
        }
        for (final ICliComputer.FsEntry entry : listed.entries()) {
            if (!entry.isDir()) {
                this.left.add(new Trip(inside(from, entry.name()), inside(to, entry.name())));
            } else if (deep) {
                gather(inside(from, entry.name()), inside(to, entry.name()), true, depth + 1);
            }
        }
    }

    /* The files a name stands for: itself, or those its last part matches when that has a star in it. */
    private List<String> named(final String from) {
        final String pattern = leaf(from);
        if (pattern.indexOf('*') < 0 && pattern.indexOf('?') < 0) {
            return List.of(from);
        }
        final String folder = from.substring(0, from.length() - pattern.length());
        final List<String> out = new ArrayList<>();
        for (final ICliComputer.FsEntry entry : this.ctx.computer().listDisk(folder).entries()) {
            if (!entry.isDir() && Glob.matches(pattern, entry.name(), true)) {
                out.add(folder + entry.name());
            }
        }
        return out.isEmpty() ? List.of(from) : out;
    }

    /* Where one of them lands: in the folder {@code to} names under its own name, or under the name given. */
    private String landing(final String from, final String to) {
        return isFolder(this.ctx.computer(), to) ? inside(to, leaf(from)) : to;
    }

    private void begin() {
        final TtyScript script = go();
        if (script.steps().stream().anyMatch(TtyScript.Ask.class::isInstance)) {
            this.ctx.out().start(new TtyScriptProcess(script));
            return;
        }
        for (final TtyScript.IStep step : script.steps()) {
            if (step instanceof TtyScript.Say say) {
                this.ctx.out().line(say.line());
            }
        }
    }

    /* Carries the files up to the first whose name is taken, which is asked about, or up to the last of them. */
    private TtyScript go() {
        final TtyScript.Builder out = TtyScript.script();
        while (!this.left.isEmpty()) {
            final Trip trip = this.left.peekFirst();
            final boolean taken = FileSwap.taken(this.ctx.computer(), trip.to());
            if (taken && !this.overAll) {
                return out.ask(CliLine.plain(OVERWRITE.with(shown(trip.to()))), answer -> answered(trip, answer))
                        .done();
            }
            this.left.removeFirst();
            out.sayAll(carried(trip, taken));
        }
        if (this.carried > 0) {
            out.say(new CliLine((this.move ? MOVED : COPIED).with(this.carried), CliStyle.OK));
        }
        return out.done();
    }

    private TtyScript answered(final Trip trip, final String answer) {
        final String said = answer.strip().toLowerCase(Locale.ROOT);
        final String first = said.isEmpty() ? " " : said.substring(0, 1);
        if (NO.contains(first)) {
            this.left.removeFirst();
            return go();
        }
        if (!ALL.contains(first) && !YES.contains(first)) {
            // Anything else is no answer, and the question stands.
            return go();
        }
        this.overAll |= ALL.contains(first);
        this.left.removeFirst();
        return TtyScript.script().sayAll(carried(trip, true)).then(go()).done();
    }

    /* Carries one, and what there is to say of it: nothing when it went. */
    private List<CliLine> carried(final Trip trip, final boolean over) {
        if (shown(trip.from()).equalsIgnoreCase(shown(trip.to()))) {
            return List.of(new CliLine(ONTO_ITSELF.text(), CliStyle.ERROR));
        }
        final ICliComputer.FsResult result = over
                ? FileSwap.replace(this.ctx.computer(), trip.from(), trip.to(), this.move)
                : sent(trip.from(), trip.to());
        if (!result.ok()) {
            return List.of(new CliLine(result.message(), CliStyle.ERROR));
        }
        this.carried++;
        return List.of();
    }

    /* A file moved under its own name goes to a folder, on any drive; one given another name is moved to that name. */
    private ICliComputer.FsResult sent(final String from, final String to) {
        final ICliComputer computer = this.ctx.computer();
        if (!this.move) {
            return computer.copyPath(from, to);
        }
        final String name = leaf(to);
        if (!name.equalsIgnoreCase(leaf(from)) || name.length() == to.length()) {
            return computer.moveTo(from, to);
        }
        final String folder = to.substring(0, to.length() - name.length());
        final boolean root = folder.length() == 1 || folder.endsWith(":\\") || folder.endsWith(":/");
        return computer.movePath(from, root ? folder : folder.substring(0, folder.length() - 1));
    }

    /* A path whole, from its drive's letter, which is how the question names a file. */
    private String shown(final String path) {
        return path.startsWith("\\\\") ? path : DosPath.resolve(this.ctx.computer().currentLocation(), path).dosPath();
    }

    private static String leaf(final String path) {
        return FileSwap.leaf(path);
    }

    /** One file's way: where it is, and where it goes. */
    private record Trip(String from, String to) {
    }
}
