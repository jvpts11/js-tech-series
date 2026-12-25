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
final class PosixFileCommands {

    /** The Unix systems' words for files: the distributions, UNIX and FreeBSD, which all keep files. */
    private static final CommandScope POSIX_FILES =
            CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);

    /** How wide the size column of a long listing is. */
    private static final int SIZE_W = 12;

    private PosixFileCommands() {
    }

    @TextHolder
    static final class Ls implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.ls.summary", "list directory contents");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.ls.usage", "[-l] [file...]");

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
            final List<String> named = new ArrayList<>();
            for (final String arg : ctx.args()) {
                // Options are letters after a dash, run together or apart (-l, -la, -lh, -a -l), never a place.
                if (arg.length() > 1 && arg.startsWith("-")) {
                    longFormat |= arg.indexOf('l') > 0;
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
                    folders.put(path, result.entries());
                } else {
                    ctx.out().error(said(ctx, this, result, path));
                }
            }
            print(ctx, files, longFormat);
            boolean between = !files.isEmpty();
            for (final Map.Entry<String, List<ICliComputer.FsEntry>> folder : folders.entrySet()) {
                if (between) {
                    ctx.out().blank();
                }
                if (named.size() > 1) {
                    ctx.out().line(folder.getKey() + ":");
                }
                print(ctx, folder.getValue(), longFormat);
                between = true;
            }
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

        /* The entries on one line, two spaces between them, or a line each with -l; nothing for none. */
        private static void print(final CliContext ctx, final List<ICliComputer.FsEntry> entries,
                                  final boolean longFormat) {
            if (entries.isEmpty()) {
                return;
            }
            if (longFormat) {
                /*
                 * Columns, the way ls -l prints them: the mode, the size, then the name. The name goes last
                 * because it is the one column nothing can plan a width for; pushed to the right edge with
                 * the size, every line ran the width of the glass and folded in half on a narrow window.
                 * Every column is data (a mode, a figure and its unit, a name), so the line is one.
                 */
                for (final ICliComputer.FsEntry e : entries) {
                    final String mode = (e.isDir() ? "d" : "-") + (e.readOnly() ? "r--r--r--" : "rw-r--r--");
                    // One link, and the player's own, as everything the player made on their machine is.
                    ctx.out().line(Text.literal(mode + " 1 player player" + CliText.padLeft(
                            e.isDir() ? "" : String.format(Locale.ROOT, "%,d mB", e.weightMbEq()), SIZE_W)
                            + "  " + e.name() + (e.isDir() ? "/" : "")));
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
                ctx.out().error(said(ctx, this, result, target));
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

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.rm.summary", "remove a file");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.rm.usage", "<file>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "rm"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().deleteFile(dos(ctx, ctx.arg(0)));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0)));
            }
        }
    }

    @TextHolder
    static final class Mkdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.mkdir.summary", "create a directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.mkdir.usage", "<directory>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "mkdir"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().makeDir(dos(ctx, ctx.rest(0)));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.rest(0)));
            }
        }
    }

    @TextHolder
    static final class Rmdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.rmdir.summary", "remove an empty directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.rmdir.usage", "<directory>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "rmdir"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().removeDir(dos(ctx, ctx.rest(0)));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.rest(0)));
            }
        }
    }

    @TextHolder
    static final class Cp implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.cp.summary", "copy a file to another location");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.cp.usage", "<source> <destination>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "cp"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().copyPath(dos(ctx, ctx.arg(0)), dos(ctx, ctx.arg(1)));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0), ctx.arg(1)));
            }
        }
    }

    @TextHolder
    static final class Mv implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.posix.mv.summary", "move a file into a directory, or rename it");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.mv.usage", "<source> <directory|new-name>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "mv"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            // An existing directory takes the source in; anything else is the new path, read from where we stand.
            final ICliComputer.FsResult result = ctx.computer().moveTo(dos(ctx, ctx.arg(0)), dos(ctx, ctx.arg(1)));
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0), ctx.arg(1)));
            }
        }
    }

    @TextHolder
    static final class Touch implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.touch.summary", "create an empty file");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.touch.usage", "<file>");

        @Override public CommandScope scope() {
            return POSIX_FILES;
        }

        @Override public String name() { return "touch"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            // Adding nothing makes a missing file and stamps one that is there, and never touches what it holds.
            final ICliComputer.FsResult result = ctx.computer().appendFile(dos(ctx, ctx.arg(0)), "");
            if (!result.ok()) {
                ctx.out().error(said(ctx, this, result, ctx.arg(0)));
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
                + " when the manuals of the series hold a page for the command, that page opens in the pager. On UNIX"
                + " and FreeBSD it also reads the rest of the manuals: an entry named by the last part of its id or by"
                + " its title, such as graphics-cards, opens as a page of section 7 in the pager.");
        private static final TextKey ENTRY_EXAMPLE = TextKey.of("jsc.cli.posix.man.example.entry",
                "the manual's entry on graphics cards, on UNIX and FreeBSD");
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
         * page wherever it runs, or, on the two systems whose man reads the manuals, an entry named by a word that
         * names no command and no topic. The page is laid out on the player's side.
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
         * hold one: that is the command's page on every system that runs it. For no command and no topic, on UNIX
         * and FreeBSD, the entry the word names; a command's page always comes first, as a section 1 page comes
         * before a section 7 one.
         */
        private static Optional<String> manualEntry(final ICliComputer computer, final String word) {
            final Platform platform = computer.platform();
            for (final ICliCommand command : CliCommands.commandsFor(computer.shellFamily())) {
                if (command.available(computer) && (command.name().equalsIgnoreCase(word)
                        || command.aliases().stream().anyMatch(alias -> alias.equalsIgnoreCase(word)))) {
                    return ManualEntries.commandEntry(platform, command.name());
                }
            }
            if (platform != Platform.UNIX && !platform.bsd() || ManTopics.find(word, platform).isPresent()) {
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
            final List<ICliComputer.MountInfo> mounts = this.asked(ctx);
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
            for (final ICliComputer.MountInfo m : mounts) {
                nameEnds = Math.max(nameEnds, DEV.length() + m.device().length());
            }
            final int typeAt = nameEnds + 1;
            final int figuresAt = typed ? typeAt + TYPE_WIDTH : typeAt;
            ctx.out().line(typed ? CliLine.of(CliSpan.of(FILESYSTEM, CliStyle.HEADER), CliSpan.pad(typeAt),
                    CliSpan.of(TYPE, CliStyle.HEADER), CliSpan.pad(figuresAt), CliSpan.of(FIGURES, CliStyle.HEADER))
                    : CliLine.of(CliSpan.of(FILESYSTEM, CliStyle.HEADER), CliSpan.pad(figuresAt),
                    CliSpan.of(FIGURES, CliStyle.HEADER)));
            for (final ICliComputer.MountInfo m : mounts) {
                final String mount = PosixPath.render(ctx.computer().tree(), DosPath.Location.root(m.drive()));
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
         * The file systems the paths on the line are in, each once, or every one when no path is named. A path that is
         * not there is said, and shows none.
         */
        private List<ICliComputer.MountInfo> asked(final CliContext ctx) {
            final List<ICliComputer.MountInfo> all = ctx.computer().mounts();
            final List<String> paths = ctx.args().stream().filter(word -> !word.startsWith("-")).toList();
            if (paths.isEmpty()) {
                return all;
            }
            final List<ICliComputer.MountInfo> out = new ArrayList<>();
            for (final String path : paths) {
                final String asked = dos(ctx, path);
                final DosPath.Location at = DosPath.resolve(ctx.computer().currentLocation(), asked);
                final ICliComputer.MountInfo on = all.stream().filter(m -> m.drive() == at.drive()).findFirst()
                        .orElse(null);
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

    /* Why {@code command} failed on the paths typed after it: its name, then what is wrong ({@link PosixPath#said}). */
    private static Text said(final CliContext ctx, final ICliCommand command, final ICliComputer.FsResult result,
                             final String... typed) {
        return CliTexts.SAID_BY.with(command.name(), PosixPath.said(ctx.computer(), result.message(), typed));
    }
}
