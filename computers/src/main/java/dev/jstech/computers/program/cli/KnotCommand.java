/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.IKnotStore;
import dev.jstech.computers.knot.KnotCommit;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotGraph;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotMerge;
import dev.jstech.computers.knot.KnotWire;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Knot at the prompt, as git's command line works: a repository begun in a folder, what changed added and committed,
 * branches made, gone to and brought together, and remotes on any KnotHub the machine reaches to push to, fetch and
 * pull from and clone. In a folder with no repository, {@code push}, {@code pull}, {@code log} and {@code status} with
 * a file's name work on the files the network's own KnotHub keeps one by one ({@link KnotLooseFiles}).
 */
final class KnotCommand implements ICliCommand {

    private static final String ORIGIN = KnotTrips.ORIGIN;
    /** The most commits a log lists. */
    private static final int LOG_ROWS = 40;

    /*
     * A program a player installs: 'command not found' until Knot is on the machine. Its id is written out, as the
     * scope reads it, so the command list loads where the game's registries do not.
     */
    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage("jsc:knot");
    }

    @Override
    public String name() {
        return "knot";
    }

    @Override
    public Text summary() {
        return KnotTexts.SUMMARY.text();
    }

    @Override
    public Text usage() {
        return KnotTexts.USAGE_LINE.text();
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("init | clone <address> | add <file> | commit -m <message> | status | log | diff"
                + " | branch <branch> | switch <branch> | merge <branch> | remote add <name> <address> | fetch"
                + " | push <remote> <branch> | pull <kept> | tag <name>", Map.of(
                "kept", there -> Offered.words(KnotLooseFiles.names(there.computer().knot())),
                "branch", there -> Offered.words(branches(there.computer())),
                "remote", there -> Offered.words(remotes(there.computer()))));
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.PROGRAMMING;
    }

    @Override
    public void run(final CliContext ctx) {
        final ICliKnot knot = ctx.computer().knot();
        final String verb = ctx.arg(0).toLowerCase(Locale.ROOT);
        if (knot == null || verb.isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(this.name(), KnotTexts.USAGE_LINE.text()));
            return;
        }
        final String here = ctx.computer().currentLocation().storagePath();
        final String root = knot.repositoryAbove(here);
        if (verb.equals("init") || verb.equals("clone")) {
            if (verb.equals("init")) {
                init(ctx, knot, here);
            } else {
                clone(ctx, knot, here);
            }
            return;
        }
        if (root == null) {
            if (KnotLooseFiles.takes(verb)) {
                KnotLooseFiles.run(ctx, knot, verb);
            } else {
                say(ctx, KnotTexts.NOT_ONE.text());
            }
            return;
        }
        final Work work = new Work(ctx, knot, root, KnotFolder.in(knot.files(root)),
                here.equals(root) ? "" : here.substring(root.isEmpty() ? 0 : root.length() + 1) + "/");
        switch (verb) {
            case "add" -> add(work);
            case "commit" -> commit(work);
            case "status" -> status(work);
            case "log" -> log(work);
            case "diff" -> diff(work);
            case "branch" -> branch(work);
            case "switch", "checkout" -> switchTo(work);
            case "merge" -> merge(work);
            case "remote" -> remote(work);
            case "fetch" -> fetch(work, work.ctx.arg(1).isEmpty() ? ORIGIN : work.ctx.arg(1), true);
            case "push" -> push(work);
            case "pull" -> pull(work);
            case "tag" -> tag(work);
            default -> ctx.out().error(CliTexts.USAGE.with(this.name(), KnotTexts.USAGE_LINE.text()));
        }
    }

    /**
     * A repository being worked on.
     *
     * @param root   its folder on the disk
     * @param inside the folder the player is in, inside it, ending in a slash; empty at its top
     */
    private record Work(CliContext ctx, ICliKnot knot, String root, KnotFolder folder, String inside) {

        /* A path as it was typed, as one inside the repository. */
        private String path(final String typed) {
            final String at = DosPath.resolve(this.ctx.computer().currentLocation(),
                    PosixPath.typed(this.ctx.computer(), typed)).storagePath();
            return !this.root.isEmpty() && at.startsWith(this.root + "/") ? at.substring(this.root.length() + 1) : at;
        }
    }

    // beginning one

    private static void init(final CliContext ctx, final ICliKnot knot, final String here) {
        final IKnotFiles files = knot.files(here);
        final boolean there = KnotFolder.in(files) != null;
        if (KnotFolder.make(files) == null) {
            say(ctx, KnotTexts.NO_ROOM.text());
            return;
        }
        ctx.out().dim((there ? KnotTexts.THERE_ALREADY : KnotTexts.EMPTY_ONE).with(shown(ctx, here)));
    }

    private static void clone(final CliContext ctx, final ICliKnot knot, final String here) {
        final String address = ctx.arg(1);
        if (address.isEmpty()) {
            say(ctx, KnotTexts.CLONE_WHAT.text());
            return;
        }
        final String name = ctx.arg(2).isEmpty() ? nameOf(address) : ctx.arg(2);
        final KnotTrips.Trip trip = KnotTrips.clone(knot, address, DosPath.resolve(ctx.computer().currentLocation(),
                PosixPath.typed(ctx.computer(), name)).storagePath());
        if (trip.why() != null) {
            say(ctx, trip.why());
        } else {
            ctx.out().ok(KnotTexts.CLONED.with(address, name));
        }
    }

    // what is being worked on

    private static void add(final Work work) {
        final List<String> typed = work.ctx.args().subList(1, work.ctx.argCount());
        if (typed.isEmpty()) {
            say(work.ctx, KnotTexts.ADD_WHAT.text());
            return;
        }
        final List<String> paths = new ArrayList<>();
        final KnotFolder.State state = work.folder.state();
        final Set<String> kept = work.folder.staged().keySet();
        for (final String one : typed) {
            final String path = one.equals(".") || one.equals("-A") ? "" : work.path(one);
            final List<String> found = new ArrayList<>();
            state.left().stream().map(KnotHistory.Changed::path)
                    .filter(file -> path.isEmpty() || file.equals(path) || file.startsWith(path + "/"))
                    .forEach(found::add);
            if (found.isEmpty() && !path.isEmpty() && !kept.contains(path)) {
                say(work.ctx, KnotTexts.NO_SUCH_FILE.with(one));
                return;
            }
            paths.addAll(found);
            // Adding one that both sides changed is how a merge is told it is settled.
            final KnotFolder.Merging merging = work.folder.merging();
            if (merging != null) {
                merging.unsettled().stream().filter(file -> path.isEmpty() || file.equals(path)).forEach(file -> {
                    if (settled(work, file)) {
                        work.folder.settle(file);
                    }
                });
            }
        }
        if (!work.folder.add(paths)) {
            say(work.ctx, KnotTexts.NO_ROOM.text());
        }
    }

    /* Whether a file has its marks taken out; one that has them still says so. */
    private static boolean settled(final Work work, final String file) {
        final String text = work.folder.now().getOrDefault(file, "");
        if (KnotMerge.marked(text)) {
            say(work.ctx, KnotTexts.STILL_MARKED.with(file));
            return false;
        }
        return true;
    }

    private static void commit(final Work work) {
        final List<String> args = work.ctx.args();
        if (args.contains("-a") || args.contains("-am")) {
            work.folder.add(work.folder.state().left().stream().map(KnotHistory.Changed::path)
                    .filter(path -> work.folder.staged().containsKey(path)).toList());
        }
        final int said = Math.max(args.indexOf("-m"), args.indexOf("-am"));
        final String message = said < 0 ? "" : work.ctx.arg(said + 1);
        final KnotFolder.Merging merging = work.folder.merging();
        if (message.isBlank() && merging == null) {
            say(work.ctx, KnotTexts.NO_MESSAGE.text());
            return;
        }
        final KnotFolder.Done done = work.folder.commit(work.knot.author(), work.knot.now(),
                message.isBlank() ? "Merge " + merging.name() : message);
        if (!done.ok()) {
            refused(work, done, "");
            return;
        }
        committed(work, done.commit());
    }

    private static void committed(final Work work, final String id) {
        final KnotCommit made = work.folder.history().commit(id);
        final int files = work.folder.history().changed(made).size();
        work.ctx.out().line(CliLine.of(new CliSpan(Text.literal("[" + work.folder.branch() + " " + made.shortId()
                + "] "), CliStyle.CYAN), new CliSpan((files == 1 ? KnotTexts.ONE_FILE : KnotTexts.FILES)
                .with(made.title(), files), CliStyle.DIM)));
    }

    private static void status(final Work work) {
        final CliOutput out = work.ctx.out();
        final KnotFolder folder = work.folder;
        final String head = folder.head();
        final String seen = folder.seen(ORIGIN);
        final int ahead = folder.history().ahead(head, seen);
        final int behind = seen == null ? 0 : folder.history().ahead(seen, head);
        out.dim(head == null ? KnotTexts.ON_NEW.with(folder.branch())
                : !folder.remotes().containsKey(ORIGIN) ? KnotTexts.ON.with(folder.branch())
                : ahead == 0 && behind == 0 ? KnotTexts.ON_SAME.with(folder.branch(), ORIGIN)
                : behind == 0 ? (ahead == 1 ? KnotTexts.ON_AHEAD_ONE : KnotTexts.ON_AHEAD).with(folder.branch(), ahead,
                ORIGIN) : KnotTexts.ON_APART.with(folder.branch(), ahead, behind, ORIGIN));
        final KnotFolder.Merging merging = folder.merging();
        if (merging != null) {
            out.warn(KnotTexts.MERGING.with(merging.name()));
            merging.unsettled().forEach(file -> out.line(CliLine.of(new CliSpan(KnotTexts.UNSETTLED.with(file),
                    CliStyle.RED))));
        }
        final KnotFolder.State state = folder.state();
        if (state.clean() && merging == null) {
            out.dim(KnotTexts.CLEAN.text());
            return;
        }
        state.added().forEach(one -> out.line(CliLine.of(changed(one, false, true))));
        state.left().forEach(one -> out.line(CliLine.of(changed(one, state.fresh().contains(one.path()), false))));
    }

    /* A file's line: green when the next commit saves it, yellow when it was changed and not added. */
    private static CliSpan changed(final KnotHistory.Changed one, final boolean fresh, final boolean added) {
        return new CliSpan((fresh ? KnotTexts.UNKNOWN_FILE : switch (one.kind()) {
            case ADDED -> KnotTexts.NEW_FILE;
            case MODIFIED -> KnotTexts.MODIFIED;
            case DELETED -> KnotTexts.DELETED;
        }).with(one.path()), added ? CliStyle.GREEN : fresh ? CliStyle.RED : CliStyle.YELLOW);
    }

    private static void diff(final Work work) {
        final String only = work.ctx.arg(1).isEmpty() ? "" : work.path(work.ctx.arg(1));
        final Map<String, String> staged = work.folder.staged();
        final Map<String, String> now = work.folder.now();
        for (final KnotHistory.Changed one : work.folder.state().left()) {
            if (!only.isEmpty() && !one.path().equals(only) || !staged.containsKey(one.path())) {
                continue;
            }
            work.ctx.out().line(CliLine.of(new CliSpan(Text.literal(one.path() + "  +" + one.added() + " -"
                    + one.removed()), CliStyle.BRIGHT)));
            for (final KnotDiff.Line line : KnotDiff.shown(KnotDiff.of(work.folder.object(staged.get(one.path())),
                    now.get(one.path())))) {
                work.ctx.out().line(CliLine.of(switch (line.kind()) {
                    case SAME -> new CliSpan(Text.literal("  " + line.text()), CliStyle.PLAIN);
                    case ADDED -> new CliSpan(Text.literal("+ " + line.text()), CliStyle.GREEN);
                    case REMOVED -> new CliSpan(Text.literal("- " + line.text()), CliStyle.RED);
                    case HEAD -> new CliSpan(Text.literal("@@ " + line.text()), CliStyle.CYAN);
                }));
            }
        }
    }

    // its history

    private static void log(final Work work) {
        final String head = work.folder.head();
        if (head == null) {
            work.ctx.out().dim(KnotTexts.NOTHING_YET.text());
            return;
        }
        final boolean graph = work.ctx.args().contains("--graph");
        final String named = work.ctx.args().stream().skip(1).filter(one -> !one.startsWith("-")).findFirst()
                .orElse("");
        final String at = named.isEmpty() ? null : work.folder.named(named);
        final List<KnotCommit> log = work.folder.history().log(graph && at == null
                ? List.copyOf(work.folder.refs().values()) : List.of(at == null ? head : at), LOG_ROWS);
        if (!graph) {
            final String file = named.isEmpty() || at != null ? "" : work.path(named);
            for (final KnotCommit one : log) {
                if (file.isEmpty() || work.folder.history().changed(one).stream()
                        .anyMatch(changed -> changed.path().equals(file))) {
                    work.ctx.out().line(row("", one));
                }
            }
            return;
        }
        for (final KnotGraph.Row one : KnotGraph.of(log, work.folder.branches().get(KnotFolder.MAIN))) {
            drawn(work.ctx.out(), one);
        }
    }

    /* A commit's row with the branches drawn beside it in letters, as git's own graph is. */
    private static void drawn(final CliOutput out, final KnotGraph.Row row) {
        int wide = row.column() + 1;
        for (final KnotGraph.Line line : row.lines()) {
            wide = Math.max(wide, Math.max(line.from(), line.to()) + 1);
        }
        final char[] marks = " ".repeat(wide * 2).toCharArray();
        boolean joins = false;
        boolean opens = false;
        for (final KnotGraph.Line line : row.lines()) {
            if (line.from() >= 0 && line.from() == line.to()) {
                marks[line.from() * 2] = '|';
            }
            joins |= line.to() < 0 && line.from() > row.column();
            opens |= line.from() < 0 && line.to() > row.column();
        }
        if (joins) {
            out.line(CliLine.of(new CliSpan(Text.literal("|/"), CliStyle.PURPLE)));
        }
        marks[row.column() * 2] = '*';
        out.line(row(new String(marks), row.commit()));
        if (opens) {
            out.line(CliLine.of(new CliSpan(Text.literal("|\\"), CliStyle.PURPLE)));
        }
    }

    private static CliLine row(final String marks, final KnotCommit one) {
        return CliLine.of(new CliSpan(Text.literal(marks), CliStyle.PURPLE),
                new CliSpan(Text.literal(one.shortId() + " "), CliStyle.YELLOW),
                new CliSpan(Text.literal(one.title()), CliStyle.PLAIN),
                new CliSpan(Text.literal("  " + one.author()), CliStyle.DIM));
    }

    // branches

    private static void branch(final Work work) {
        final List<String> args = work.ctx.args();
        if (args.size() > 2 && (args.get(1).equals("-d") || args.get(1).equals("-D"))) {
            final KnotFolder.Done done = work.folder.drop(args.get(2));
            if (!done.ok()) {
                refused(work, done, args.get(2));
            }
            return;
        }
        if (args.size() > 1) {
            if (!KnotFolder.name(args.get(1))) {
                say(work.ctx, KnotTexts.BAD_NAME.with(args.get(1)));
            } else if (work.folder.branches().containsKey(args.get(1))) {
                say(work.ctx, KnotTexts.BRANCH_THERE.with(args.get(1)));
            } else if (work.folder.head() != null) {
                work.folder.point(IKnotStore.HEADS + args.get(1), work.folder.head());
            }
            return;
        }
        final String mine = work.folder.branch();
        work.folder.branches().forEach((name, commit) -> work.ctx.out().line(CliLine.of(
                new CliSpan(Text.literal((name.equals(mine) ? "* " : "  ") + name), name.equals(mine) ? CliStyle.GREEN
                        : CliStyle.PLAIN))));
    }

    private static void switchTo(final Work work) {
        final String first = work.ctx.arg(1);
        final boolean make = first.equals("-c") || first.equals("-b");
        final String name = make ? work.ctx.arg(2) : first;
        if (!KnotFolder.name(name)) {
            say(work.ctx, KnotTexts.BAD_NAME.with(name));
            return;
        }
        final KnotFolder.Done done = work.folder.switchTo(name, make);
        if (!done.ok()) {
            refused(work, done, name);
            return;
        }
        work.ctx.out().dim((make ? KnotTexts.SWITCHED_NEW : KnotTexts.SWITCHED).with(name));
    }

    private static void merge(final Work work) {
        final String name = work.ctx.arg(1);
        if (name.equals("--abort")) {
            if (work.folder.leaveMerge()) {
                work.ctx.out().dim(KnotTexts.LEFT_MERGE.text());
            } else {
                say(work.ctx, KnotTexts.NOT_MERGING.text());
            }
            return;
        }
        final String other = name.isEmpty() ? null : work.folder.named(name);
        if (other == null) {
            say(work.ctx, KnotTexts.NO_SUCH_BRANCH.with(name));
            return;
        }
        merged(work, work.folder.merge(other, name, work.knot.author(), work.knot.now()), name);
    }

    private static void merged(final Work work, final KnotFolder.Done done, final String name) {
        if (done.ok()) {
            committed(work, done.commit());
        } else if (done.refusal() == KnotFolder.Refusal.SAME) {
            work.ctx.out().dim(KnotTexts.UP_TO_DATE.text());
        } else {
            refused(work, done, name);
        }
    }

    private static void tag(final Work work) {
        final String name = work.ctx.arg(1);
        if (name.isEmpty()) {
            work.folder.refs().keySet().stream().filter(ref -> ref.startsWith(IKnotStore.TAGS))
                    .forEach(ref -> work.ctx.out().line(ref.substring(IKnotStore.TAGS.length())));
        } else if (!KnotFolder.name(name) || work.folder.head() == null) {
            say(work.ctx, KnotTexts.BAD_NAME.with(name));
        } else {
            work.folder.point(IKnotStore.TAGS + name, work.folder.head());
        }
    }

    // remotes

    private static void remote(final Work work) {
        final String verb = work.ctx.arg(1);
        final String name = work.ctx.arg(2);
        if (verb.equals("add")) {
            if (!KnotFolder.name(name) || work.ctx.arg(3).isEmpty()) {
                say(work.ctx, KnotTexts.REMOTE_WHAT.text());
            } else {
                work.folder.remote(name, work.ctx.arg(3));
            }
            return;
        }
        if (verb.equals("remove") || verb.equals("rm")) {
            if (work.folder.remotes().containsKey(name)) {
                work.folder.remote(name, null);
            } else {
                say(work.ctx, KnotTexts.NO_SUCH_REMOTE.with(name));
            }
            return;
        }
        work.folder.remotes().forEach((one, address) -> work.ctx.out().line(CliLine.of(
                new CliSpan(Text.literal(one + "  "), CliStyle.PLAIN),
                new CliSpan(Text.literal(address), CliStyle.DIM))));
    }

    private static boolean fetch(final Work work, final String remote, final boolean tell) {
        final Map<String, String> before = work.folder.refs();
        final KnotTrips.Trip trip = KnotTrips.fetch(work.knot, work.folder, remote);
        if (trip.why() != null) {
            say(work.ctx, trip.why());
            return false;
        }
        if (tell) {
            work.ctx.out().dim(KnotTexts.FROM.with(work.folder.remotes().get(remote)));
            work.folder.refs().forEach((ref, commit) -> {
                if (ref.startsWith(IKnotStore.REMOTES + remote) && !commit.equals(before.get(ref))) {
                    work.ctx.out().line(CliLine.of(new CliSpan(KnotTexts.HAS.with(
                            ref.substring(IKnotStore.REMOTES.length()), KnotCommit.shortOf(commit)), CliStyle.GREEN)));
                }
            });
        }
        return true;
    }

    private static void push(final Work work) {
        final List<String> args = work.ctx.args().stream().skip(1).filter(one -> !one.startsWith("-")).toList();
        final String remote = args.isEmpty() ? ORIGIN : args.getFirst();
        final String branch = args.size() < 2 ? work.folder.branch() : args.get(1);
        final KnotTrips.Trip trip = KnotTrips.push(work.knot, work.folder, remote, branch);
        if (trip.why() != null) {
            say(work.ctx, trip.why());
        } else if (trip.sent() == KnotWire.Sent.UP_TO_DATE) {
            work.ctx.out().dim(KnotTexts.THERE.text());
        } else {
            work.ctx.out().dim(KnotTexts.TO.with(work.folder.remotes().get(remote)));
            work.ctx.out().line(CliLine.of(new CliSpan(trip.before() == null ? KnotTexts.NEW_BRANCH.with(branch, branch)
                    : KnotTexts.MOVED.with(KnotCommit.shortOf(trip.before()), KnotCommit.shortOf(trip.after()), branch,
                    branch), CliStyle.GREEN)));
        }
    }

    private static void pull(final Work work) {
        final String remote = work.ctx.arg(1).isEmpty() ? ORIGIN : work.ctx.arg(1);
        final String branch = work.ctx.arg(2).isEmpty() ? work.folder.branch() : work.ctx.arg(2);
        if (!fetch(work, remote, false)) {
            return;
        }
        final String name = remote + "/" + branch;
        final String at = work.folder.refs().get(IKnotStore.REMOTES + name);
        if (at == null) {
            say(work.ctx, KnotTexts.NO_SUCH_BRANCH.with(name));
            return;
        }
        merged(work, work.folder.merge(at, name, work.knot.author(), work.knot.now()), name);
    }

    // what it says

    private static void refused(final Work work, final KnotFolder.Done done, final String name) {
        switch (done.refusal()) {
            case NOTHING -> say(work.ctx, KnotTexts.NOTHING_ADDED.text());
            case NO_ROOM -> say(work.ctx, KnotTexts.NO_ROOM.text());
            case NO_SUCH -> say(work.ctx, KnotTexts.NO_SUCH_BRANCH.with(name));
            case SAME -> say(work.ctx, KnotTexts.BRANCH_THERE.with(name));
            case MERGING -> say(work.ctx, KnotTexts.STILL_MERGING.text());
            case WOULD_LOSE -> done.paths().forEach(path -> say(work.ctx, KnotTexts.WOULD_LOSE.with(path)));
            case UNSETTLED -> {
                for (final String path : done.paths()) {
                    work.ctx.out().line(CliLine.of(new CliSpan(Text.literal(path + ": "), CliStyle.RED),
                            new CliSpan(both(work, path), CliStyle.DIM)));
                }
                work.ctx.out().dim(KnotTexts.SETTLE_IT.text());
            }
        }
    }

    /* Which lines of a file both sides changed, as they stand on this one. */
    private static Text both(final Work work, final String path) {
        int line = 1;
        int from = 0;
        int to = 0;
        for (final KnotMerge.Part part : work.folder.sides(path)) {
            if (part.from() == KnotMerge.From.UNSETTLED) {
                from = from == 0 ? line : from;
                to = line + Math.max(0, part.ours().size() - 1);
            }
            line += part.from() == KnotMerge.From.THEIRS ? 0 : part.ours().size();
        }
        return from == to ? KnotTexts.BOTH_CHANGED_ONE.with(from) : KnotTexts.BOTH_CHANGED.with(from, to);
    }

    static void say(final CliContext ctx, final Text why) {
        ctx.out().error(CliTexts.SAID_BY.with("knot", why));
    }

    /* A folder of the disk as this machine's shell writes it. */
    private static String shown(final CliContext ctx, final String folder) {
        final String whole = (folder.isEmpty() ? "" : folder + "/") + KnotFolder.OWN;
        return ctx.computer().shellFamily() == ShellFamily.POSIX ? "/" + whole
                : "C:\\" + whole.replace('/', '\\');
    }

    private static List<String> branches(final ICliComputer computer) {
        final KnotFolder folder = here(computer);
        return folder == null ? List.of() : List.copyOf(folder.branches().keySet());
    }

    private static List<String> remotes(final ICliComputer computer) {
        final KnotFolder folder = here(computer);
        return folder == null ? List.of() : List.copyOf(folder.remotes().keySet());
    }

    @Nullable
    private static KnotFolder here(final ICliComputer computer) {
        final ICliKnot knot = computer.knot();
        final String root = knot == null ? null : knot.repositoryAbove(computer.currentLocation().storagePath());
        return root == null ? null : KnotFolder.in(knot.files(root));
    }

    /** The name a file is kept by among the loose ones: its own, without the folders it stood in. */
    static String nameOf(final String path) {
        return FsPaths.fileName(path.replace('\\', '/'));
    }
}
