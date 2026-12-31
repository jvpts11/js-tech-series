/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;


import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.PartitionNames;
import dev.jstech.computers.program.cli.man.ManPage;
import dev.jstech.computers.program.cli.man.ManTopics;
import dev.jstech.computers.program.cli.man.ManualEntries;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * The Unix systems' file commands, in the words the distributions, UNIX and FreeBSD use.
 *
 * <p>Moved here from PosixCommands, which keeps the lists that say which system gets which command.
 */
@TextHolder
final class PosixFileCommands {

    /** The Unix systems' words for files: the distributions, UNIX and FreeBSD, which all keep files. */
    private static final CommandScope POSIX_FILES =
            CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);

    /** Whose a file is and its group, in a long listing: the one account these machines have. */
    private static final String OWNER = "player";
    /** The step between two units of size, and the units' letters from the kilobyte up. */
    private static final long BYTES_STEP = 1024L;
    private static final String SIZE_UNITS = "KMGTPE";
    private static final TextKey BAD_OPTION = TextKey.of("jsc.cli.posix.bad_option", "%s: invalid option -- '%s'");

    private PosixFileCommands() {
    }

    @TextHolder
    static final class Ls implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.ls.summary", "list directory contents");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.ls.usage", "[-l] [-h] [-R] [file...]");
        /* How deep -R goes into a tree, so a loop in a broken disk ends. */
        private static final int DEEPEST = 32;
        private static final String HERE = ".";

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "ls"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        /**
         * Everything it was given, as ls lists it: the files first, by the names they were typed under, and then what
         * each folder holds, under the folder's own name when there is more than one thing to tell apart.
         */
        @Override public void run(final CliContext ctx) {
            boolean longFormat = false;
            boolean human = false;
            boolean deep = false;
            final List<String> named = new ArrayList<>();
            for (final String arg : ctx.args()) {
                // Options are letters after a dash, run together or apart (-l, -la, -lh, -a -l), never a place.
                if (arg.startsWith("--")) {
                    human |= arg.equals("--human-readable");
                    deep |= arg.equals("--recursive");
                } else if (arg.length() > 1 && arg.startsWith("-")) {
                    longFormat |= arg.indexOf('l') > 0;
                    human |= arg.indexOf('h') > 0;
                    deep |= arg.indexOf('R') > 0;
                } else {
                    named.add(arg);
                }
            }
            if (named.isEmpty()) {
                named.add("");
            }
            final List<ICliComputer.FsEntry> files = new ArrayList<>();
            final Map<String, List<ICliComputer.FsEntry>> folders = new LinkedHashMap<>();
            // A star opens out into many names of one folder, which is read once for all of them.
            final Map<String, ICliComputer.FsResult> read = new HashMap<>();
            for (final String path : named) {
                final ICliComputer.FsEntry file = fileAt(ctx, path, read);
                if (file != null) {
                    files.add(file);
                    continue;
                }
                final ICliComputer.FsResult result = ctx.computer().listDisk(dos(ctx, path));
                if (result.ok()) {
                    this.into(ctx, path, withMounts(ctx, path, result.entries()), folders, deep ? DEEPEST : 0);
                } else {
                    ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.LIST, path,
                            result.message()));
                }
            }
            // The files are called by the paths typed, so they are found from where the shell stands.
            print(ctx, "", files, longFormat, human);
            boolean between = !files.isEmpty();
            for (final Map.Entry<String, List<ICliComputer.FsEntry>> folder : folders.entrySet()) {
                if (between) {
                    ctx.out().blank();
                }
                if (named.size() > 1 || deep) {
                    ctx.out().line((folder.getKey().isEmpty() ? HERE : folder.getKey()) + ":");
                }
                print(ctx, folder.getKey(), folder.getValue(), longFormat, human);
                between = true;
            }
        }

        /* Puts a folder in the listing and, while it goes on, every folder in it after it, as -R lists a tree. */
        private void into(final CliContext ctx, final String path, final List<ICliComputer.FsEntry> held,
                          final Map<String, List<ICliComputer.FsEntry>> folders, final int deeper) {
            folders.put(path, held);
            if (deeper == 0) {
                return;
            }
            final String under = path.isEmpty() ? HERE + "/" : path.endsWith("/") ? path : path + "/";
            for (final ICliComputer.FsEntry entry : held) {
                if (!entry.isDir()) {
                    continue;
                }
                final String at = under + entry.name();
                final ICliComputer.FsResult result = ctx.computer().listDisk(dos(ctx, at));
                if (result.ok()) {
                    this.into(ctx, at, withMounts(ctx, at, result.entries()), folders, deeper - 1);
                }
            }
        }

        /*
         * What the folder at {@code path} holds, and, when it is the one this system mounts its other drives under,
         * a folder for each drive mounted there: the drives are not files of the system disk, so a listing read off
         * the disk alone showed the mount point empty with three drives under it.
         */
        private static List<ICliComputer.FsEntry> withMounts(final CliContext ctx, final String path,
                                                             @Nullable final List<ICliComputer.FsEntry> held) {
            final List<ICliComputer.FsEntry> entries = held == null ? List.of() : held;
            final DosPath.Location at = DosPath.resolve(ctx.computer().currentLocation(), dos(ctx, path));
            if (at.drive() != PosixPath.SYSTEM_DRIVE
                    || !at.segments().equals(List.of(ctx.computer().tree().mounts().split("/")))) {
                return entries;
            }
            final List<ICliComputer.FsEntry> all = new ArrayList<>(entries);
            for (final ICliComputer.MountInfo mount : ctx.computer().mounts()) {
                final String letter = String.valueOf(Character.toLowerCase(mount.drive()));
                if (mount.drive() != PosixPath.SYSTEM_DRIVE
                        && all.stream().noneMatch(entry -> entry.name().equals(letter))) {
                    all.add(new ICliComputer.FsEntry(letter, "", 0L, false, true, 0L));
                }
            }
            return all;
        }

        /*
         * The file a path names, as the folder it is in lists it but called by what was typed; null for a folder, and
         * for a path with nothing at it, which listing it then says.
         */
        @Nullable
        private static ICliComputer.FsEntry fileAt(final CliContext ctx, final String path,
                                                   final Map<String, ICliComputer.FsResult> read) {
            final int cut = path.lastIndexOf('/') + 1;
            final String name = path.substring(cut);
            if (name.isEmpty()) {
                return null;
            }
            final ICliComputer.FsResult folder = read.computeIfAbsent(path.substring(0, cut),
                    at -> ctx.computer().listDisk(dos(ctx, at)));
            if (!folder.ok() || folder.entries() == null) {
                return null;
            }
            for (final ICliComputer.FsEntry entry : folder.entries()) {
                if (!entry.isDir() && entry.name().equals(name)) {
                    return new ICliComputer.FsEntry(path, entry.ext(), entry.weightMbEq(), entry.readOnly(), false,
                            entry.modified());
                }
            }
            return null;
        }

        /*
         * The entries of the folder {@code at} on one line, two spaces between them, or a line each with -l; nothing
         * for none.
         */
        private static void print(final CliContext ctx, final String at, final List<ICliComputer.FsEntry> entries,
                                  final boolean longFormat, final boolean human) {
            if (entries.isEmpty()) {
                return;
            }
            if (longFormat) {
                /*
                 * Columns, the way ls -l prints them: the mode, the links, whose it is, the size, then the name. The
                 * name goes last because it is the one column nothing can plan a width for, and the size is as wide
                 * as the largest of them: in a column of a width fixed ahead, a file of terabytes lost its first
                 * digits into the owner beside it. Every column is data, so the line is one.
                 */
                final CliTable table = CliTable.of(false, true, false, false, true, false);
                for (final ICliComputer.FsEntry e : entries) {
                    final String mode = (e.isDir() ? "d" : "-") + (e.readOnly() ? "r--r--r--" : "rw-r--r--");
                    // One link, and the player's own, as everything the player made on their machine is.
                    table.row(mode, "1", OWNER, OWNER, e.isDir() ? "" : size(ctx, at, e, human),
                            e.name() + (e.isDir() ? "/" : ""));
                }
                for (final String line : table.lines(ctx.out().width())) {
                    ctx.out().line(Text.literal(line));
                }
                return;
            }
            final StringBuilder line = new StringBuilder();
            for (final ICliComputer.FsEntry e : entries) {
                if (line.length() > 0) {
                    line.append("  ");
                }
                line.append(e.name()).append(e.isDir() ? "/" : "");
            }
            ctx.out().line(line.toString());
        }

        /*
         * A file's size as ls -l gives it: in bytes, the unit df and lsblk count in, or with -h in the largest unit
         * that keeps it short. A file whose bytes this machine cannot count, one on another machine's share, keeps the
         * weight its listing gave.
         */
        private static String size(final CliContext ctx, final String at, final ICliComputer.FsEntry entry,
                                   final boolean human) {
            final String path = at.isEmpty() || at.endsWith("/") ? at + entry.name() : at + "/" + entry.name();
            final long bytes = ctx.computer().fileSize(dos(ctx, path));
            if (bytes < 0) {
                return CliText.group(entry.weightMbEq()) + " mB";
            }
            return human ? humanSize(bytes) : Long.toString(bytes);
        }
    }

    /** A count of bytes as ls -h and du -h write it: whole under 1024, then one decimal under ten of a unit. */
    static String humanSize(final long bytes) {
        if (bytes < BYTES_STEP) {
            return Long.toString(bytes);
        }
        double value = bytes;
        int unit = -1;
        while (value >= BYTES_STEP && unit < SIZE_UNITS.length() - 1) {
            value /= BYTES_STEP;
            unit++;
        }
        return String.format(Locale.ROOT, value < 10 ? "%.1f%c" : "%.0f%c", value, SIZE_UNITS.charAt(unit));
    }

    @TextHolder
    static final class Pwd implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.pwd.summary", "print the current directory");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "pwd"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(PosixPath.render(ctx.computer().tree(), ctx.computer().currentLocation()));
        }
    }

    @TextHolder
    static final class Cd implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.cd.summary",
                "change the current directory (home when no argument)");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.cd.usage", "[directory]");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "cd"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            final String target = ctx.hasArgs() ? ctx.rest(0) : "~";
            final ICliComputer.FsResult result = ctx.computer().changeDir(dos(ctx, target));
            if (!result.ok()) {
                // cd is the shell's own, which says its own name first.
                ctx.out().error(PosixPath.shellSays(ctx.computer(), said(ctx, this, result, target)));
            }
        }
    }

    @TextHolder
    static final class Cat implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.cat.summary", "print the content of a file");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.cat.usage", "<file> [file...]");
        private static final TextKey USAGE_ERROR = TextKey.of("jsc.cli.posix.cat.usage_error", "usage: cat <file>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "cat"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        /**
         * Every file it was given, one after another, which is what the name is short for and what a word with
         * a star in it turns into by the time it gets here.
         */
        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE_ERROR);
                return;
            }
            for (final String named : ctx.args()) {
                final ICliComputer.FsResult result = ctx.computer().readFile(dos(ctx, named));
                if (!result.ok()) {
                    ctx.out().error(said(ctx, this, result, named));
                    continue;
                }
                for (final String line : result.message().english().split("\n", -1)) {
                    ctx.out().line(line);
                }
            }
        }
    }

    @TextHolder
    static final class Rm implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.rm.summary", "remove files and directories");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.rm.usage", "[-r] [-f] [-i] [-v] <file...>");
        private static final TextKey OPTION_TREE = TextKey.of("jsc.cli.posix.rm.option.tree",
                "remove directories, with everything in them");
        private static final TextKey OPTION_FORCE = TextKey.of("jsc.cli.posix.rm.option.force",
                "say nothing of a name that is not there, and never ask");
        private static final TextKey OPTION_ASK = TextKey.of("jsc.cli.posix.rm.option.ask", "ask before each one");
        private static final TextKey OPTION_SAY =
                TextKey.of("jsc.cli.posix.rm.option.say", "say what is being removed");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "rm"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Option> options() {
            return List.of(new Option("-r", OPTION_TREE), new Option("-f", OPTION_FORCE),
                    new Option("-i", OPTION_ASK), new Option("-v", OPTION_SAY));
        }

        @Override public void run(final CliContext ctx) {
            final PosixOptions asked = PosixOptions.of(ctx.args().stream()
                    .map(word -> word.startsWith("-") && !word.startsWith("--") ? word.replace('R', 'r') : word)
                    .toList(), "rfiv", Map.of("recursive", 'r', "force", 'f', "interactive", 'i', "verbose", 'v'));
            if (understood(ctx, this, asked, asked.has('f') ? 0 : 1)) {
                PosixRemoving.run(ctx, asked);
            }
        }
    }

    @TextHolder
    static final class Mkdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.mkdir.summary", "create a directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.mkdir.usage", "[-p] <directory...>");
        private static final TextKey MADE = TextKey.of("jsc.cli.posix.mkdir.made", "mkdir: created directory '%s'");
        private static final TextKey OPTION_PARENTS = TextKey.of("jsc.cli.posix.mkdir.option.parents",
                "make the folders on the way to it too, and say nothing of one already there");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "mkdir"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Option> options() { return List.of(new Option("-p", OPTION_PARENTS)); }

        @Override public void run(final CliContext ctx) {
            final PosixOptions asked = PosixOptions.of(ctx.args(), "pv", Map.of("parents", 'p', "verbose", 'v'));
            if (!understood(ctx, this, asked, 1)) {
                return;
            }
            for (final String path : asked.names()) {
                final String made = dos(ctx, path);
                if (!asked.has('p') && !PosixWords.folderThere(ctx.computer(), made)) {
                    ctx.out().error(PosixWords.noSuch(ctx.computer(), name(), PosixWords.Doing.MAKE_FOLDER, path));
                    continue;
                }
                final ICliComputer.FsResult result = asked.has('p') ? withParents(ctx, path)
                        : ctx.computer().makeDir(made);
                if (!result.ok()) {
                    ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.MAKE_FOLDER, path,
                            result.message()));
                } else if (asked.has('v')) {
                    ctx.out().line(MADE.with(path));
                }
            }
        }

        /* Makes every folder of {@code path} that is not there yet, from the first on; the first that fails ends it. */
        private static ICliComputer.FsResult withParents(final CliContext ctx, final String path) {
            ICliComputer.FsResult last = ICliComputer.FsResult.listing(List.of());
            for (int end = path.indexOf('/', 1); ; end = path.indexOf('/', end + 1)) {
                final String part = end < 0 ? path : path.substring(0, end);
                if (!ctx.computer().listDisk(dos(ctx, part)).ok()) {
                    last = ctx.computer().makeDir(dos(ctx, part));
                }
                if (end < 0 || end == path.length() - 1 || !last.ok()) {
                    return last;
                }
            }
        }
    }

    @TextHolder
    static final class Rmdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.rmdir.summary", "remove empty directories");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.rmdir.usage", "<directory...>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "rmdir"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            final PosixOptions asked = PosixOptions.of(ctx.args(), "", Map.of());
            if (!understood(ctx, this, asked, 1)) {
                return;
            }
            for (final String path : asked.names()) {
                final String gone = dos(ctx, path);
                if (!DosCarrying.isFolder(ctx.computer(), gone) && FileSwap.taken(ctx.computer(), gone)) {
                    ctx.out().error(PosixWords.notFolder(ctx.computer(), name(), PosixWords.Doing.REMOVE_FOLDER,
                            path));
                    continue;
                }
                final ICliComputer.FsResult result = ctx.computer().removeDir(gone);
                if (!result.ok()) {
                    ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.REMOVE_FOLDER, path,
                            result.message()));
                }
            }
        }
    }

    @TextHolder
    static final class Cp implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.cp.summary", "copy files and directories");
        private static final TextKey USAGE =
                TextKey.of("jsc.cli.posix.cp.usage", "[-r] [-n] [-v] <source...> <destination>");
        private static final TextKey OPTION_TREE = TextKey.of("jsc.cli.posix.cp.option.tree",
                "copy directories, with everything in them");
        private static final TextKey OPTION_KEEP = TextKey.of("jsc.cli.posix.cp.option.keep",
                "leave a file that is already there as it is");
        private static final TextKey OPTION_SAY =
                TextKey.of("jsc.cli.posix.cp.option.say", "say what is being copied");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "cp"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Option> options() {
            return List.of(new Option("-r", OPTION_TREE), new Option("-n", OPTION_KEEP),
                    new Option("-v", OPTION_SAY));
        }

        @Override public void run(final CliContext ctx) {
            // -a and -R are the ways of asking for a whole folder too, and -f and -p what this one does anyway.
            final PosixOptions asked = PosixOptions.of(ctx.args().stream().map(word -> word.startsWith("-")
                    && !word.startsWith("--") ? word.replace('R', 'r').replace('a', 'r') : word).toList(), "rnvfp",
                    Map.of("recursive", 'r', "archive", 'r', "no-clobber", 'n', "verbose", 'v', "force", 'f'));
            if (understood(ctx, this, asked, 2)) {
                PosixCarrying.run(ctx, name(), false, asked);
            }
        }
    }

    @TextHolder
    static final class Mv implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.mv.summary", "move files into a directory, or rename one");
        private static final TextKey USAGE =
                TextKey.of("jsc.cli.posix.mv.usage", "[-n] [-v] <source...> <directory|new-name>");
        private static final TextKey OPTION_SAY =
                TextKey.of("jsc.cli.posix.mv.option.say", "say what is being moved");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "mv"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Option> options() {
            return List.of(new Option("-n", Cp.OPTION_KEEP), new Option("-v", OPTION_SAY));
        }

        @Override public void run(final CliContext ctx) {
            final PosixOptions asked = PosixOptions.of(ctx.args(), "nvf",
                    Map.of("no-clobber", 'n', "verbose", 'v', "force", 'f'));
            // An existing directory takes the sources in; anything else is the new path, read from where we stand.
            if (understood(ctx, this, asked, 2)) {
                PosixCarrying.run(ctx, name(), true, asked);
            }
        }
    }

    @TextHolder
    static final class Touch implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.touch.summary", "create an empty file");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.touch.usage", "<file...>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "touch"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            final PosixOptions asked = PosixOptions.of(ctx.args(), "acm", Map.of());
            if (!understood(ctx, this, asked, 1)) {
                return;
            }
            for (final String path : asked.names()) {
                if (!PosixWords.folderThere(ctx.computer(), dos(ctx, path))) {
                    ctx.out().error(PosixWords.noSuch(ctx.computer(), name(), PosixWords.Doing.TOUCH, path));
                    continue;
                }
                // Adding nothing makes a missing file and stamps one that is there, and never touches what it holds.
                final ICliComputer.FsResult result = ctx.computer().appendFile(dos(ctx, path), "");
                if (!result.ok()) {
                    ctx.out().error(PosixWords.complaint(ctx.computer(), name(), PosixWords.Doing.TOUCH, path,
                            result.message()));
                }
            }
        }
    }

    @TextHolder
    static final class Write implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.write.summary", "create or overwrite a file with the given text");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.write.usage", "<file> <text...>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "write"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().writeFile(dos(ctx, ctx.arg(0)), ctx.rest(1));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0)));
            } else if (!result.message().english().isEmpty()) {
                ctx.out().ok(result.message());
            }
        }
    }

    @TextHolder
    static final class Run implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.run.summary", "execute an .iql script");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.run.usage", "<file.iql>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "run"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().runScript(dos(ctx, ctx.arg(0)));
            // Each statement of the file is answered as if it had been typed; a file that never ran says why.
            if (result.answers().isEmpty()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0)));
            } else {
                IqlAnswers.print(ctx.out(), result.answers());
            }
        }
    }

    @TextHolder
    static final class Clear implements ICliCommand, CliShell.IClearMarker {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.clear.summary", "clear the terminal");

        /** Clearing the glass needs no files, so it is the one here that asks nothing of the disk. */
        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() { return "clear"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            // The shell clears the scrollback because this command is a ClearMarker; nothing to print.
        }
    }

    @TextHolder
    static final class Man implements ICliCommand, CliShell.IHandOver {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.man.summary", "show the manual entry for a command");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.man.usage", "<command>");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.posix.man.about", "Prints a command's manual page;"
                + " when the manuals of the series hold a page for the command, that page opens in the pager. On every"
                + " system but the Linuxes, which have info for it, man also reads the rest of the manuals: an entry"
                + " named by the last part of its id or by its title, such as graphics-cards, opens as a page of"
                + " section 7 in the pager.");
        private static final TextKey ENTRY_EXAMPLE = TextKey.of("jsc.cli.posix.man.example.entry",
                "the manual's entry on graphics cards; on Linux, info graphics-cards");
        private static final TextKey WHICH_PAGE =
                TextKey.of("jsc.cli.posix.man.which_page", "What manual page do you want?");
        private static final TextKey TRY_INTRO =
                TextKey.of("jsc.cli.posix.man.try_intro", "For example, try 'man intro'.");
        private static final TextKey TRY_MAN =
                TextKey.of("jsc.cli.posix.man.try_man", "For example, try 'man man'.");
        /* The page a newcomer is pointed at, on the systems that have it. */
        private static final String INTRO = "intro";
        private static final TextKey NO_ENTRY = TextKey.of("jsc.cli.posix.man.no_entry", "No manual entry for %s");

        /*
         * The manual is about commands, not about files, so a system with no disk still has it; an OpenBSD installed
         * without its man set has none.
         */
        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.MANUAL);
        }

        @Override public String name() { return "man"; }

        @Override public CommandGroup group() { return CommandGroup.HELP; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<Example> examples() {
            return List.of(new Example("man graphics-cards", ENTRY_EXAMPLE));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<page>", Map.of("page", MachineNames::manualPages));
        }

        /**
         * The terminal goes to the pager when the manuals hold the page asked for: a command's own entry, which is its
         * page wherever it runs, or, everywhere but on a Linux, an entry named by a word that names no command and no
         * topic. The page is laid out on the player's side.
         */
        @Override public String fileOf(final ICliComputer computer, final List<String> args) {
            return args.isEmpty() ? null : manualEntry(computer, args.getFirst()).map(HelpViews::manual).orElse(null);
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(WHICH_PAGE);
                // The systems with no intro of their own are pointed at the one page every one of them has: man's.
                ctx.out().dim(ManTopics.find(INTRO, ctx.computer().platform()).isPresent() ? TRY_INTRO : TRY_MAN);
                return;
            }
            if (manualEntry(ctx.computer(), ctx.arg(0)).isPresent()) {
                // The pager has the terminal; the page is the manual's, read there.
                ctx.computer().report(JscEvents.MAN_PAGE, ctx.arg(0));
                return;
            }
            final ICliCommand command = ctx.shell().find(ctx.arg(0), ctx.computer());
            if (command != null && command.available(ctx.computer())) {
                ctx.out().accent(command.name().toUpperCase(Locale.ROOT) + "(1)");
                for (final CliLine line : ManPage.lines(command, true)) {
                    ctx.out().line(line);
                }
                ctx.computer().report(JscEvents.MAN_PAGE, command.name());
                return;
            }
            final Optional<ManTopics.Topic> topic = ManTopics.find(ctx.arg(0), ctx.computer().platform());
            if (topic.isPresent()) {
                final ManTopics.Topic found = topic.get();
                ctx.out().accent(found.name().toUpperCase(Locale.ROOT) + "(1)");
                for (final CliLine line : ManPage.topicLines(found.name(), found.summary(), found.description(),
                        found.seeAlso(), true)) {
                    ctx.out().line(line);
                }
                ctx.computer().report(JscEvents.MAN_PAGE, found.name());
                return;
            }
            ctx.out().error(NO_ENTRY.with(ctx.arg(0)));
        }

        /**
         * The manual's entry man shows for a word. For a command, the entry that prints its page, when the manuals
         * hold one: that is the command's page on every system that runs it. For no command and no topic, the entry the
         * word names, but on a Linux, whose info reads those; a command's page always comes first, as a section 1 page
         * comes before a section 7 one.
         */
        private static Optional<String> manualEntry(final ICliComputer computer, final String word) {
            final Platform platform = computer.platform();
            for (final ICliCommand command : CliCommands.commandsFor(computer.shellFamily())) {
                if (command.available(computer) && (command.name().equalsIgnoreCase(word)
                        || command.aliases().stream().anyMatch(alias -> alias.equalsIgnoreCase(word)))) {
                    return ManualEntries.commandEntry(platform, command.name());
                }
            }
            if (platform == Platform.LINUX || ManTopics.find(word, platform).isPresent()) {
                return Optional.empty();
            }
            return ManualEntries.find(word);
        }
    }

    @TextHolder
    static final class Df implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.df.summary", "report filesystem space usage");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.df.usage", "[-h] [-T] [file...]");
        private static final TextKey NONE_MOUNTED =
                TextKey.of("jsc.cli.posix.df.none_mounted", "no filesystems mounted");
        private static final TextKey FILESYSTEM = TextKey.of("jsc.cli.posix.df.filesystem", "Filesystem");
        // df -T: each file system's type after its device.
        private static final TextKey TYPE = TextKey.of("jsc.cli.posix.df.type", "Type");
        /* The spacing of the figures' heading lines up with the columns of the figures printed under it. */
        private static final TextKey FIGURES = TextKey.of("jsc.cli.posix.df.figures",
                "  Size   Used  Avail Use%  Mounted on");
        /* The least room a drive's name has, how wide a type is, and the figures from the size to the mount. */
        private static final int LEAST_NAME = 14;
        private static final int TYPE_WIDTH = 7;
        private static final int FIGURES_WIDTH = 27;
        private static final String DEV = "/dev/";
        /*
         * Said after where the drive is mounted, where its length cannot push anything out of line, since a
         * drive with nothing in it has no figures to line up.
         */
        private static final TextKey NO_MEDIUM = TextKey.of("jsc.cli.posix.df.no_medium", "%s  (no medium)");
        private static final long MB_PER_GB = 1024L;
        private static final long MB_PER_TB = MB_PER_GB * MB_PER_GB;

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "df"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (ctx.computer().mounts().isEmpty()) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), NONE_MOUNTED));
                return;
            }
            final List<Mounted> mounts = this.asked(ctx, everyOne(ctx));
            if (mounts.isEmpty()) {
                return;
            }
            /*
             * A table, the way df prints one, with where it is mounted in the last column: pushed to the
             * right edge instead, every row ran the width of the glass and folded in half on a window
             * narrower than a monitor.
             */
            boolean typed = false;
            for (int i = 0; i < ctx.argCount(); i++) {
                typed |= ctx.arg(i).startsWith("-") && ctx.arg(i).contains("T");
            }
            // The names decide where the rest begins: a Sun disk's, by controller, target and slice, is a long one.
            int nameEnds = LEAST_NAME;
            for (final Mounted m : mounts) {
                nameEnds = Math.max(nameEnds, DEV.length() + m.device().length());
            }
            final int typeAt = nameEnds + 1;
            final int figuresAt = typed ? typeAt + TYPE_WIDTH : typeAt;
            ctx.out().line(typed ? CliLine.of(CliSpan.of(FILESYSTEM, CliStyle.HEADER), CliSpan.pad(typeAt),
                    CliSpan.of(TYPE, CliStyle.HEADER), CliSpan.pad(figuresAt), CliSpan.of(FIGURES, CliStyle.HEADER))
                    : CliLine.of(CliSpan.of(FILESYSTEM, CliStyle.HEADER), CliSpan.pad(figuresAt),
                    CliSpan.of(FIGURES, CliStyle.HEADER)));
            for (final Mounted m : mounts) {
                final String mount = m.at();
                final String device = CliText.pad(CliText.pad(DEV + m.device(), typeAt) + (typed ? m.type() : ""),
                        figuresAt);
                if (!m.ready()) {
                    ctx.out().line(NO_MEDIUM.with(Text.literal(CliText.pad(device, figuresAt + FIGURES_WIDTH)
                            + mount)));
                    continue;
                }
                // In megabytes as the file system counts them, the same sizes lsblk gives the disk.
                final long capacity = m.capacityMb();
                final long free = Math.min(capacity, m.freeMb());
                final long used = Math.max(0L, capacity - free);
                final int pct = capacity <= 0 ? 0 : (int) (used * 100 / capacity);
                final String figures = String.format(Locale.ROOT, "%6s %6s %6s %3d%%", size(capacity),
                        size(used), size(free), pct);
                ctx.out().line(Text.literal(CliText.pad(device + figures, figuresAt + FIGURES_WIDTH) + mount));
            }
        }

        /*
         * A file system and where it is: a drive's, or a folder of the system's own drive that is kept on a partition
         * of its own, {@code folder} its name and empty for a drive's.
         */
        private record Mounted(char drive, String folder, String device, String type, long capacityMb, long freeMb,
                               boolean ready, String at) {

            boolean holds(final DosPath.Location path) {
                return this.drive == path.drive() && (this.folder.isEmpty()
                        || !path.segments().isEmpty() && path.segments().getFirst().equals(this.folder));
            }
        }

        /* Every drive there is, and after the system's own the folders of it that are on partitions of their own. */
        private static List<Mounted> everyOne(final CliContext ctx) {
            final List<Mounted> out = new ArrayList<>();
            for (final ICliComputer.MountInfo m : ctx.computer().mounts()) {
                out.add(new Mounted(m.drive(), "", m.device(), m.type(), m.capacityMb(), m.freeMb(), m.ready(),
                        PosixPath.render(ctx.computer().tree(), DosPath.Location.root(m.drive()))));
                if (m.drive() != PosixPath.SYSTEM_DRIVE) {
                    continue;
                }
                for (final DiskReport.Disk disk : DiskToolLines.report(ctx.computer()).disks()) {
                    for (final DiskReport.Part part : disk.parts()) {
                        if (!part.folder().isEmpty()) {
                            out.add(new Mounted(m.drive(), part.folder(), disk.linux(part.number()),
                                    PartitionNames.lsblk(part), part.sizeMb(), part.freeMb(), true,
                                    "/" + part.folder()));
                        }
                    }
                }
            }
            return out;
        }

        /*
         * The file systems the paths on the line are in, each once, or every one when no path is named. A path that is
         * not there is said, and shows none.
         */
        private List<Mounted> asked(final CliContext ctx, final List<Mounted> all) {
            final List<String> paths = ctx.args().stream().filter(word -> !word.startsWith("-")).toList();
            if (paths.isEmpty()) {
                return all;
            }
            final List<Mounted> out = new ArrayList<>();
            for (final String path : paths) {
                final String asked = dos(ctx, path);
                final DosPath.Location at = DosPath.resolve(ctx.computer().currentLocation(), asked);
                // The last that holds it, since a folder's own comes after the drive it is in.
                final Mounted on = all.stream().filter(m -> m.holds(at)).reduce((first, last) -> last).orElse(null);
                if (on == null || !at.segments().isEmpty() && !ctx.computer().listDisk(asked).ok()
                        && !ctx.computer().readFile(asked).ok()) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(), CliTexts.NO_SUCH_FILE.with(path)));
                } else if (!out.contains(on)) {
                    out.add(on);
                }
            }
            return out;
        }

        /* A size in megabytes as df -h prints it, in steps of 1024 as lsblk does. */
        private static String size(final long mb) {
            if (mb >= MB_PER_TB) {
                return String.format(Locale.ROOT, "%.1fT", mb / (double) MB_PER_TB);
            }
            if (mb >= MB_PER_GB) {
                return String.format(Locale.ROOT, "%.1fG", mb / (double) MB_PER_GB);
            }
            return mb + "M";
        }
    }

    /** A path as it was typed, turned into the form the drives understand, by the tree that system keeps. */
    private static String dos(final CliContext ctx, final String typed) {
        return PosixPath.typed(ctx.computer(), typed);
    }

    /*
     * Whether a line was typed as {@code command} takes one, with {@code least} names on it at the least; one that was
     * not is answered with what is wrong with it.
     */
    private static boolean understood(final CliContext ctx, final ICliCommand command, final PosixOptions asked,
                                      final int least) {
        if (!asked.unknown().isEmpty()) {
            ctx.out().error(BAD_OPTION.with(command.name(), asked.unknown()));
        }
        if (!asked.unknown().isEmpty() || asked.names().size() < least) {
            ctx.out().error(CliTexts.USAGE.with(command.name(), command.usage()));
            return false;
        }
        return true;
    }

    /* Why {@code command} failed on the path typed after it: its name, the path, and what is wrong. */
    private static Text said(final CliContext ctx, final ICliCommand command, final ICliComputer.FsResult result,
                             final String typed) {
        return PosixWords.complaint(ctx.computer(), command.name(), PosixWords.Doing.ANYTHING, typed,
                result.message());
    }
}
