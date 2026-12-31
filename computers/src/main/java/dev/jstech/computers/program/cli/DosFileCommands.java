/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Glob;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The DOS family's file commands, in the words MC-DOS and the Frames editions use.
 *
 * <p>Moved here from BuiltinCommands, which keeps the lists that say which system gets which command.
 */
final class DosFileCommands {

    /** The DOS family's words for files, on a system that keeps files at all: MC-NET keeps none. */
    private static final CommandScope DOS_FILES =
            CommandScope.on(CommandScope.DOS_SYSTEMS).needing(CommandScope.Need.FILES);

    private DosFileCommands() {
    }

    @TextHolder
    static final class Format implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.format.summary", "erase everything on a drive");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.format.usage", "<drive>: [/y]");
        private static final TextKey INVALID_DRIVE =
                TextKey.of("jsc.cli.dos.format.invalid_drive", "invalid drive: %s");
        private static final TextKey WARNING =
                TextKey.of("jsc.cli.dos.format.warning", "WARNING: ALL DATA ON DRIVE %s: WILL BE LOST!");
        private static final TextKey PROCEED =
                TextKey.of("jsc.cli.dos.format.proceed", "Run 'format %s: /y' to proceed.");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() {
            return "format";
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("<drive> [/y]", Map.of("drive", MachineNames::otherDrives));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String arg = ctx.arg(0).toUpperCase(Locale.ROOT);
            if (arg.isEmpty() || !Character.isLetter(arg.charAt(0))) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), INVALID_DRIVE.with(ctx.arg(0))));
                return;
            }
            final char drive = arg.charAt(0);
            // The real format asks before destroying a volume; a stateless shell asks for the /y flag.
            final boolean confirmed = ctx.argCount() > 1 && ctx.arg(1).equalsIgnoreCase("/y");
            if (!confirmed) {
                ctx.out().styled(WARNING.with(String.valueOf(drive)), CliStyle.ERROR);
                ctx.out().dim(PROCEED.with(String.valueOf(drive)));
                return;
            }
            final ICliComputer.OpResult result = ctx.computer().formatDrive(drive);
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    /**
     * Prints the content of a file on the system disk to the console.
     * Refuses to open {@code .dat} (read-only storage projections).
     */
    @TextHolder
    static final class Type implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.type.summary", "print the content of a file");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.type.usage", "<file>");
        private static final TextKey EMPTY_FILE = TextKey.of("jsc.cli.dos.type.empty_file", "(empty file)");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "type"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().readFile(ctx.arg(0));
            if (!result.ok()) {
                ctx.out().error(result.message());
                return;
            }
            // Print each line of the file content as a plain output line.
            final String content = result.message().english();
            if (content.isEmpty()) {
                ctx.out().dim(EMPTY_FILE);
                return;
            }
            for (final String line : content.split("\n", -1)) {
                ctx.out().line(line);
            }
        }
    }

    /**
     * Deletes a file from the system disk. Refuses to delete {@code .dat} storage projections;
     * use the Network Interactor to move items out of disk storage.
     */
    @TextHolder
    static final class Del implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.del.summary", "delete a file from the system disk");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.del.usage", "<file>");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "del"; }

        @Override public List<String> aliases() { return List.of("erase"); }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().deleteFile(ctx.arg(0));
            if (!result.ok()) {
                ctx.out().error(result.message());
                return;
            }
            ctx.out().styled(result.message(), CliStyle.OK);
        }
    }

    /**
     * Creates or overwrites a file on the system disk with the given text. The file type is inferred
     * from the extension; non-editable types ({@code .dat}, {@code .log}) are refused.
     */
    @TextHolder
    static final class Write implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.write.summary", "create or overwrite a file on the system disk");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.write.usage", "<file> <text...>");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "write"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public List<String> aliases() { return List.of("save"); }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        /* Everything after the file's name is what goes in the file: an arrow or a bar in it is its own, not a mark. */
        @Override public boolean takesLineAsStatement() { return true; }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 1) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            // MC-DOS hands a command the rest of its line as it was typed: quotes in the text are part of the text.
            final ICliComputer.FsResult result = ctx.computer().writeFile(ctx.arg(0), ctx.typedAfter(1));
            if (!result.ok()) {
                ctx.out().error(result.message());
                return;
            }
            ctx.out().styled(result.message(), CliStyle.OK);
        }
    }

    /**
     * Reads a {@code .iql} file from the system disk and runs the IQL statements in it, each through the path a
     * statement typed after {@code iql} takes, and answered as one.
     */
    @TextHolder
    static final class Run implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.run.summary", "execute an .iql script from the system disk");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.run.usage", "<file.iql>");

        @Override public CommandScope scope() {
            return DOS_FILES;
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
            final ICliComputer.FsResult result = ctx.computer().runScript(ctx.arg(0));
            // Each statement of the file is answered as if it had been typed; a file that never ran says why.
            if (result.answers().isEmpty()) {
                ctx.out().error(result.message());
            } else {
                IqlAnswers.print(ctx.out(), result.answers());
            }
        }
    }

    /**
     * Shows or changes the current directory. With no argument it prints the current path (DOS
     * behaviour); with a path it changes to that directory relative to the current one.
     */
    @TextHolder
    static final class Cd implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.cd.summary", "show or change the current directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.cd.usage", "[/d] [directory]");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "cd"; }

        @Override public List<String> aliases() { return List.of("chdir"); }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            /*
             * cmd's /d takes the prompt to another drive with the folder. This prompt goes there either way, so the
             * switch is only read past; COMMAND.COM, which 95 still had, never knew it.
             */
            final boolean other = ctx.hasArgs() && ctx.arg(0).equalsIgnoreCase("/d")
                    && ctx.computer().osEdition() > 1;
            final String place = ctx.rest(other ? 1 : 0);
            if (place.isEmpty()) {
                ctx.out().line(ctx.computer().currentLocation().dosPath());
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().changeDir(place);
            if (!result.ok()) {
                ctx.out().error(result.message());
            }
        }
    }

    /** Creates a directory on the current drive. */
    @TextHolder
    static final class Mkdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.mkdir.summary", "create a directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.mkdir.usage", "<directory>");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "mkdir"; }

        @Override public List<String> aliases() { return List.of("md"); }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().makeDir(ctx.rest(0));
            if (!result.ok()) {
                ctx.out().error(result.message());
            }
        }
    }

    /** Removes an empty directory from the current drive. */
    @TextHolder
    static final class Rmdir implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.rmdir.summary", "remove an empty directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.rmdir.usage", "[/s] [/q] <directory>");
        /* How deep a tree /s goes into, folders inside folders, so a loop in a broken disk ends. */
        private static final int DEEPEST = 64;

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "rmdir"; }

        @Override public List<String> aliases() { return List.of("rd"); }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            boolean tree = false;
            final List<String> named = new ArrayList<>();
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                if (word.equalsIgnoreCase("/s")) {
                    tree = true;
                } else if (!word.equalsIgnoreCase("/q")) {
                    named.add(word);
                }
            }
            if (named.isEmpty()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String path = String.join(" ", named);
            // /s takes the folder with everything in it; /q is taken, as there is nothing here it would ask first.
            final ICliComputer.FsResult result = tree ? removeTree(ctx, path, 0) : ctx.computer().removeDir(path);
            if (!result.ok()) {
                ctx.out().error(result.message());
            }
        }

        /* Removes the folder at {@code path} with every file and folder in it, the deepest first. */
        private static ICliComputer.FsResult removeTree(final CliContext ctx, final String path, final int depth) {
            final ICliComputer.FsResult listed = ctx.computer().listDisk(path);
            if (!listed.ok() || depth > DEEPEST) {
                return listed;
            }
            for (final ICliComputer.FsEntry entry : listed.entries()) {
                final String inside = path + "\\" + entry.name();
                final ICliComputer.FsResult gone = entry.isDir() ? removeTree(ctx, inside, depth + 1)
                        : ctx.computer().deleteFile(inside);
                if (!gone.ok()) {
                    return gone;
                }
            }
            return ctx.computer().removeDir(path);
        }
    }

    /** Copies a file (or directory subtree) to a new location. */
    @TextHolder
    static final class Copy implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.copy.summary", "copy a file to another location");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.copy.usage", "[/Y] <source> <destination>");
        private static final TextKey OPTION_OVER = TextKey.of("jsc.cli.dos.copy.option.over",
                "write over a file already of that name without asking");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "copy"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Option> options() { return List.of(new Option("/Y", OPTION_OVER)); }

        @Override public void run(final CliContext ctx) {
            final Asked asked = Asked.of(ctx);
            if (asked.names().size() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            DosCarrying.carry(ctx, asked.names().get(0), asked.names().get(1), false, asked.has("/y"));
        }
    }

    /**
     * Copies a folder with what is in it, into a folder made for it when there is none: {@code xcopy}, and
     * {@code robocopy} on the systems that brought it, which replaces what is there without being told to.
     */
    @TextHolder
    static final class Xcopy implements ICliCommand {

        private final String name;
        private final int edition;

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.xcopy.summary",
                "copy a folder with everything in it");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.xcopy.usage", "<folder> <destination> [/S] [/Y]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.xcopy.about",
                "Copies the files of a folder to another, which is made when it is not there. /S or /E takes the"
                        + " folders inside it as well, and /Y writes over files already of the same name without"
                        + " asking. A single file is copied as copy does.");
        private static final TextKey OPTION_DEEP = TextKey.of("jsc.cli.dos.xcopy.option.deep",
                "take the folders inside it as well");
        private static final String REPLACES = "robocopy";

        Xcopy(final String name, final int edition) {
            this.name = name;
            this.edition = edition;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).needing(CommandScope.Need.FILES).fromEdition(this.edition);
        }

        @Override public String name() { return this.name; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<Option> options() {
            return List.of(new Option("/S", OPTION_DEEP), new Option("/Y", Copy.OPTION_OVER));
        }

        @Override public List<String> seeAlso() { return List.of("copy"); }

        @Override public void run(final CliContext ctx) {
            final Asked asked = Asked.of(ctx);
            if (asked.names().size() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String from = asked.names().get(0);
            final String to = asked.names().get(1);
            final boolean over = asked.has("/y") || this.name.equals(REPLACES);
            if (DosCarrying.isFolder(ctx.computer(), from)) {
                DosCarrying.carryFolder(ctx, from, to, asked.has("/s") || asked.has("/e"), over);
            } else {
                DosCarrying.carry(ctx, from, to, false, over);
            }
        }
    }

    /** Moves a file (or directory subtree) into another directory. */
    @TextHolder
    static final class Move implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.dos.move.summary", "move a file into another directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.move.usage", "[/Y] <source> <destination>");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "move"; }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            final Asked asked = Asked.of(ctx);
            if (asked.names().size() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            DosCarrying.carry(ctx, asked.names().get(0), asked.names().get(1), true, asked.has("/y"));
        }
    }

    /** What a copy or a move was asked: the names on its line, and its switches in small letters. */
    private record Asked(List<String> names, List<String> switches) {

        private static final int LONGEST_SWITCH = 3;

        /*
         * A word that starts with a stroke is a switch when it is as short as one; a longer one is a path from the
         * root, which this family reads with either stroke.
         */
        static Asked of(final CliContext ctx) {
            final List<String> names = new ArrayList<>();
            final List<String> switches = new ArrayList<>();
            for (final String word : ctx.args()) {
                if (word.startsWith("/") && word.length() <= LONGEST_SWITCH && word.length() > 1) {
                    switches.add(word.toLowerCase(Locale.ROOT));
                } else {
                    names.add(word);
                }
            }
            return new Asked(names, switches);
        }

        boolean has(final String asked) {
            return this.switches.contains(asked);
        }
    }

    /** Renames a file or directory in place. */
    @TextHolder
    static final class Ren implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.ren.summary", "rename a file or directory");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.ren.usage", "<file> <new name>");

        @Override public CommandScope scope() {
            return DOS_FILES;
        }

        @Override public String name() { return "ren"; }

        @Override public List<String> aliases() { return List.of("rename"); }

        @Override public CommandGroup group() { return CommandGroup.FILES; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() < 2) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer.FsResult result = ctx.computer().renamePath(ctx.arg(0), ctx.arg(1));
            if (!result.ok()) {
                ctx.out().error(result.message());
            }
        }
    }
}
