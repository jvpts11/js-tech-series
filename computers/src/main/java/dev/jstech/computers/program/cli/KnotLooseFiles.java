/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.knot.KnotCommit;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotHub;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The files a network's KnotHub keeps one by one, with no repository of anybody's round them: {@code knot push} of a
 * file by its name saves it there as a new revision, {@code pull} writes one back, and {@code log} and {@code status}
 * read them. They are the network's own repository, which everybody on it writes to; a file is kept by its name,
 * without the folders it stood in, so what one machine pushes another pulls by name.
 */
final class KnotLooseFiles {

    private static final Set<String> VERBS = Set.of("push", "pull", "log", "status");
    /* The width of a revision number in the log, as they line up. */
    private static final int NUMBER_WIDTH = 3;
    private static final int LOG_ROWS = 20;

    private KnotLooseFiles() {
    }

    static boolean takes(final String verb) {
        return VERBS.contains(verb);
    }

    /** The names kept, for the prompt to offer. */
    static List<String> names(@Nullable final ICliKnot knot) {
        final ICliKnot.Near hub = knot == null ? null : knot.hub();
        final KnotHub.Repo repo = hub == null || !hub.see() ? null : hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES);
        return repo == null ? List.of() : List.copyOf(files(repo).keySet());
    }

    static void run(final CliContext ctx, final ICliKnot knot, final String verb) {
        final boolean sends = verb.equals("push");
        if ((sends || verb.equals("pull")) && ctx.arg(1).isEmpty()) {
            KnotCommand.say(ctx, KnotTexts.NOT_ONE.text());
            return;
        }
        final ICliKnot.Near hub = knot.hub();
        if (hub == null) {
            KnotCommand.say(ctx, KnotTexts.NO_HUB.text());
            return;
        }
        if (sends ? !hub.send() : !hub.see()) {
            KnotCommand.say(ctx, (sends ? KnotTexts.MAY_NOT_SEND : KnotTexts.MAY_NOT_SEE).with(hub.host()));
            return;
        }
        switch (verb) {
            case "push" -> push(ctx, knot, hub);
            case "pull" -> pull(ctx, hub);
            case "log" -> log(ctx, hub, ctx.arg(1).isEmpty() ? "" : KnotCommand.nameOf(ctx.arg(1)));
            default -> status(ctx, hub);
        }
    }

    /* Saves the named file of this machine as a new revision, with the message after -m. */
    private static void push(final CliContext ctx, final ICliKnot knot, final ICliKnot.Near hub) {
        final String path = ctx.arg(1);
        final ICliComputer.FsResult read = ctx.computer().readFile(PosixPath.typed(ctx.computer(), path));
        if (!read.ok()) {
            KnotCommand.say(ctx, KnotTexts.CANNOT_READ.with(path,
                    PosixPath.said(ctx.computer(), read.message(), path)));
            return;
        }
        if (hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES) == null) {
            hub.hub().create(KnotHub.NETWORK, KnotHub.FILES, new KnotHub.Start("", true, false, true, true),
                    knot.now());
        }
        final KnotHub.Repo repo = hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES);
        final int said = ctx.args().indexOf("-m");
        final String file = KnotCommand.nameOf(path);
        final Map<String, String> one = new HashMap<>();
        one.put(file, read.message().english());
        if (KnotHub.commit(repo.shelf(), KnotFolder.MAIN, one, knot.author(), knot.now(),
                said < 0 ? "" : ctx.arg(said + 1)) == null) {
            ctx.out().warn(KnotTexts.NOTHING_CHANGED.with(file));
            return;
        }
        hub.hub().touched();
        hub.kept().run();
        ctx.out().ok(KnotTexts.PUSHED.with(revisions(repo, file).size(), file, knot.author()));
    }

    /*
     * Writes the named file's newest revision, or the one numbered, onto this machine where the path says. As git
     * does, it leaves alone a file whose text is none of the repository's: it was written here and never pushed.
     */
    private static void pull(final CliContext ctx, final ICliKnot.Near hub) {
        final String path = ctx.arg(1);
        final String file = KnotCommand.nameOf(path);
        final KnotHub.Repo repo = hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES);
        final List<KnotCommit> revisions = repo == null ? List.of() : revisions(repo, file);
        if (revisions.isEmpty()) {
            KnotCommand.say(ctx, KnotTexts.NOT_KEPT.with(file));
            return;
        }
        final KnotHistory history = new KnotHistory(repo.shelf());
        int chosen = revisions.size();
        if (!ctx.arg(2).isEmpty()) {
            chosen = ctx.arg(2).matches("\\d{1,6}") ? Integer.parseInt(ctx.arg(2)) : 0;
        }
        final String text = chosen < 1 || chosen > revisions.size() ? null
                : history.text(revisions.get(chosen - 1).id(), file);
        if (text == null) {
            KnotCommand.say(ctx, KnotTexts.NO_SUCH_REVISION.with(file, ctx.arg(2)));
            return;
        }
        final String at = PosixPath.typed(ctx.computer(), path);
        final ICliComputer.FsResult here = ctx.computer().readFile(at);
        if (here.ok() && revisions.stream().noneMatch(one -> here.message().english()
                .equals(history.text(one.id(), file)))) {
            KnotCommand.say(ctx, KnotTexts.WOULD_OVERWRITE.with(path));
            return;
        }
        final ICliComputer.FsResult written = ctx.computer().writeMade(at, text);
        if (!written.ok()) {
            KnotCommand.say(ctx, written.message());
            return;
        }
        ctx.out().ok(KnotTexts.PULLED.with(file, chosen, path));
    }

    /* The revisions of a file, or of every file when none is named, newest first. */
    private static void log(final CliContext ctx, final ICliKnot.Near hub, final String file) {
        final KnotHub.Repo repo = hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES);
        final List<KnotCommit> rows = repo == null ? List.of() : (file.isEmpty() ? all(repo) : revisions(repo, file))
                .reversed();
        if (rows.isEmpty()) {
            ctx.out().line(file.isEmpty() ? KnotTexts.EMPTY.text() : KnotTexts.NOT_KEPT.with(file));
            return;
        }
        final KnotHistory history = new KnotHistory(repo.shelf());
        for (int i = 0; i < Math.min(rows.size(), file.isEmpty() ? LOG_ROWS : rows.size()); i++) {
            final KnotCommit one = rows.get(i);
            final String number = String.valueOf(rows.size() - i);
            final String which = file.isEmpty() ? "  " + String.join(", ", history.changed(one).stream()
                    .map(KnotHistory.Changed::path).toList()) : "";
            ctx.out().line(" ".repeat(Math.max(0, NUMBER_WIDTH - number.length())) + number + "  " + one.author()
                    + which + "  " + one.title());
        }
    }

    /* Which hub this machine reached, and each file it keeps with how many revisions. */
    private static void status(final CliContext ctx, final ICliKnot.Near hub) {
        ctx.out().line(hub.network().isEmpty() ? KnotTexts.HUB_HERE.with(hub.host())
                : KnotTexts.HUB_THERE.with(hub.host(), hub.network()));
        final KnotHub.Repo repo = hub.hub().repo(KnotHub.NETWORK, KnotHub.FILES);
        final List<String> files = repo == null ? List.of() : List.copyOf(files(repo).keySet());
        if (files.isEmpty()) {
            ctx.out().line(KnotTexts.EMPTY.text());
            return;
        }
        final int widest = files.stream().mapToInt(String::length).max().orElse(0);
        for (final String file : files) {
            final int count = revisions(repo, file).size();
            ctx.out().line("  " + file + " ".repeat(widest - file.length() + 3)
                    + (count == 1 ? KnotTexts.ONE_REVISION.text() : KnotTexts.REVISIONS.with(count)).english());
        }
    }

    private static Map<String, String> files(final KnotHub.Repo repo) {
        return new KnotHistory(repo.shelf()).files(repo.at(KnotFolder.MAIN));
    }

    /* The commits that saved a file, oldest first: its revisions, numbered from one. */
    private static List<KnotCommit> revisions(final KnotHub.Repo repo, final String file) {
        final KnotHistory history = new KnotHistory(repo.shelf());
        final List<KnotCommit> out = new ArrayList<>();
        String before = null;
        for (final KnotCommit one : all(repo)) {
            final String now = history.files(one.id()).get(file);
            if (now != null && !now.equals(before)) {
                out.add(one);
            }
            before = now;
        }
        return out;
    }

    private static List<KnotCommit> all(final KnotHub.Repo repo) {
        final String head = repo.at(KnotFolder.MAIN);
        return head == null ? List.of() : new KnotHistory(repo.shelf()).log(head, KnotHistory.MOST).reversed();
    }
}
