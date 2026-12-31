/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.nix.INixTools;
import dev.jstech.computers.program.cli.man.ManPage;
import dev.jstech.computers.program.cli.sh.ShLine;
import dev.jstech.computers.program.cli.sh.ShRunner;
import dev.jstech.computers.program.cli.sh.ShSteps;
import dev.jstech.computers.program.cli.sh.ShWord;
import dev.jstech.computers.program.install.LiveLine;
import dev.jstech.computers.program.job.JobWhen;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The command interpreter: it owns a set of {@link ICliCommand}s, looks one up by name or alias, and runs it against an {@link ICliComputer}, collecting the styled output. Pure logic with no Minecraft types, so the whole parse-and-dispatch path is unit-tested with a fake computer.
 */
@TextHolder
public final class CliShell {

    private final List<ICliCommand> all = new ArrayList<>();
    /* Every command a word names, in registration order: one per system that has a command of that name. */
    private final Map<String, List<ICliCommand>> lookup = new LinkedHashMap<>();
    private final int width;
    /* What the command being run handed the terminal to as it ran, until its reply carries it; null for none. */
    @Nullable
    private HandOver given;

    /* What a program's file ends in on MC-DOS and the Frames. */
    private static final String EXECUTABLE = ".exe";
    private static final TextKey TRY_HELP = TextKey.of("jsc.cli.shell.try_help", "type 'help' to list commands");
    /* FreeBSD's and NetBSD's sh have no help to point to, so their not-found line points to the two ways they have. */
    private static final TextKey NOT_FOUND_TRY_APROPOS = TextKey.of("jsc.cli.shell.not_found_try_apropos",
            "%s: not found. Try: apropos <word>, or man intro");
    private static final TextKey KSH_NOT_FOUND = TextKey.of("jsc.cli.shell.ksh_not_found", "ksh: %s: not found");
    /* The word Frames' programs are run with on a Linux. */
    private static final String FRAMER = "framer";
    /* What a shell ends a line with that it could not read, and one whose command it did not find. */
    private static final int SYNTAX_STATUS = 2;
    private static final int NOT_FOUND_STATUS = 127;
    private static final TextKey NO_JOB_MEMORY =
            TextKey.of("jsc.cli.shell.no_job_memory", "the machine has no memory left for another job");
    /* What leaves a shell started inside another. */
    private static final Set<String> LEAVES = Set.of("exit", "logout");
    private static final TextKey SYNTAX_ERROR = TextKey.of("jsc.cli.shell.syntax_error",
            "syntax error near unexpected token `%s'");
    private static final TextKey NO_JOBS = TextKey.of("jsc.cli.shell.no_jobs", "this machine keeps no jobs");
    private static final TextKey SESSION_LOST = TextKey.of("jsc.cli.shell.session_lost",
            "Connection closed by remote host. The line was not run.");
    /* A program with only windows, typed at a system with no desktop: there is nowhere to show it, as on a real one. */
    private static final TextKey CANNOT_OPEN_DISPLAY =
            TextKey.of("jsc.cli.shell.cannot_open_display", "%s: cannot open display");
    private static final TextKey NO_DESKTOP = TextKey.of("jsc.cli.shell.no_desktop",
            "(it shows itself in windows, and this system has no desktop to show them on)");

    public CliShell(final List<ICliCommand> commands, final int width) {
        this.width = width;
        this.all.addAll(commands);
        /*
         * The last command under a word is the one it names where several can answer, so the ones other mods brought
         * go in first: a word of this mod's own stays its own command's wherever that command is.
         */
        this.name(commands.stream().filter(CliCommands::brought).toList());
        this.name(commands.stream().filter(command -> !CliCommands.brought(command)).toList());
    }

    /**
     * The commands this shell knows, in registration order, for {@code help} and tab completion. A name can come
     * more than once, each of its commands on other systems, so whoever lists them keeps the ones the machine has.
     */
    public List<ICliCommand> commands() {
        return List.copyOf(all);
    }

    /** How many columns this shell lays its lines out for. */
    public int width() {
        return width;
    }

    /** The command a word names on some system, the last one registered under it, or null when none is. */
    @Nullable
    public ICliCommand find(final String name) {
        final List<ICliCommand> found = name == null ? null : lookup.get(name.toLowerCase(Locale.ROOT));
        return found == null ? null : found.getLast();
    }

    /**
     * The command a word names on this computer. fdisk is Linux's on a distribution, OpenBSD's on OpenBSD and
     * UNIX's on UNIX, each its own command; when this system has none of them, the last one registered is given,
     * so the caller still tells a command this machine lacks from a word that is no command at all.
     */
    @Nullable
    public ICliCommand find(final String name, final ICliComputer computer) {
        final List<ICliCommand> found = name == null ? null : lookup.get(name.toLowerCase(Locale.ROOT));
        if (found == null) {
            return null;
        }
        for (int i = found.size() - 1; i >= 0; i--) {
            if (found.get(i).available(computer)) {
                return found.get(i);
            }
        }
        return found.getLast();
    }

    /**
     * Interprets one command line against the given computer.
     *
     * @return the styled output plus whether the console should be cleared first
     */
    public Response run(final String line, final ICliComputer computer) {
        // Typed into a remote shell whose far end went away: it was another machine's line, and is run on none.
        if (computer.takeLostSession()) {
            final CliOutput out = new CliOutput(width);
            out.error(SESSION_LOST);
            return new Response(out.lines(), false);
        }
        // A shell standing in Megashell reads the line Megashell's way and runs what it comes to here.
        if (computer.megashell()) {
            return MegashellShell.run(this, line, computer);
        }
        // A shell nix-shell started is left by its exit, and what it had goes with it.
        final INixTools nix = LEAVES.contains(line.strip()) ? computer.nix() : null;
        if (nix != null && nix.leaveShell()) {
            return new Response(List.of(new CliLine("exit", CliStyle.PLAIN)), false);
        }
        // The exit of a cmd started from Megashell goes back to that Megashell.
        if (computer.returnsToMegashell() && line.strip().equalsIgnoreCase("exit")) {
            computer.backToMegashell();
            return new Response(List.of(), false);
        }
        return prompt(line, computer);
    }

    /**
     * Runs a line at the prompt itself, the Command Prompt's way on the Frames, whatever shell stands over it. A line
     * with several commands on it is taken apart first, each family's shell by its own marks, and every one of them
     * comes back here when its turn does.
     */
    Response prompt(final String line, final ICliComputer computer) {
        // Megashell has read its line's marks itself: what it hands on is one command, whatever letters are in it.
        final Response marked = computer.megashell() ? null : DosPrompt.run(this, line, computer);
        if (marked != null) {
            return marked;
        }
        final Response several = several(line, computer);
        if (several != null) {
            return several;
        }
        final CliOutput out = new CliOutput(width);
        final Response said = one(line, computer, out);
        if (!line.isBlank()) {
            final boolean complained = said.lines().stream().anyMatch(each -> each.style() == CliStyle.ERROR);
            computer.setExitStatus(out.status() != 0 ? out.status() : complained ? 1 : 0);
        }
        return said;
    }

    /* Runs a Unix line of several commands, or gives null for a line of one, and for another family's prompt. */
    @Nullable
    private Response several(final String line, final ICliComputer computer) {
        if (computer.shellFamily() != ShellFamily.POSIX || computer.liveInstall() != null) {
            return null;
        }
        final ShSteps read = ShSteps.of(line, word -> {
            final ICliCommand command = find(word, computer);
            return command != null && command.takesLineAsStatement() && command.available(computer);
        });
        if (read.simple()) {
            return null;
        }
        if (!read.badToken().isEmpty()) {
            final CliOutput out = new CliOutput(width);
            out.error(SYNTAX_ERROR.with(read.badToken()));
            computer.setExitStatus(SYNTAX_STATUS);
            return new Response(out.lines(), false);
        }
        final List<CommandChain.IChained> commands = new ArrayList<>(read.steps().size());
        for (final ShSteps.Step step : read.steps()) {
            commands.add(worked -> step.join() == ShSteps.Join.IF_WORKED && !worked
                    || step.join() == ShSteps.Join.IF_FAILED && worked ? null : run(step.text(), computer));
        }
        return CommandChain.run(computer, commands);
    }

    /* Runs one command, or a row of them with pipes between. */
    private Response one(final String line, final ICliComputer computer, final CliOutput out) {
        /*
         * What the machine has to say for itself is said before whatever the player typed (an empty Enter
         * included), the way a shell shows a finished job ahead of the next prompt.
         */
        for (final Text notice : computer.drainNotices()) {
            out.ok(notice);
        }
        /*
         * What the shell does to a line before anything else sees it: puts in what a name stands for, and,
         * on the family whose shell does that, opens out a word with a star in it into the names it matches.
         */
        final boolean live = computer.liveInstall() != null;
        final List<CliTokenizer.Token> typed = CliTokenizer.words(line);
        final List<ShWord> words = live ? ShWord.typed(typed) : ShRunner.expand(computer, typed);
        final List<String> tokens = ShWord.texts(words);
        if (tokens.isEmpty()) {
            return new Response(out.lines(), false);
        }
        /*
         * A live medium's installer is a shell of its own, swapped in whole: its verbs take the line as it was
         * typed, arrows and all, because on a real one the arrow is part of the step being taught. The words
         * are still found so the verb can be looked up, but the verb is handed the typed text itself below. A line
         * of several commands is the installer's to tell apart, whatever the first of them is.
         */
        if (live && LiveLine.isSeveral(line)) {
            final CliContext several = new CliContext(List.of(), computer, out, this, List.of(), "");
            LiveInstallCommands.LiveVerb.runLine(several, line.strip());
            return new Response(out.lines(), LiveLine.beginsWith(line, "clear"), null, out.started());
        }
        /*
         * A line that ends in & is not run here at all: it is left with the machine, which runs it on its own
         * tick and hands the prompt straight back. That is what the mark has always meant on this family.
         */
        if (!live && words.get(words.size() - 1).isBackground() && computer.shellFamily() == ShellFamily.POSIX) {
            // The line is kept as it was typed, its quotes too, so what it says reads the same when it runs.
            return backgrounded(line.substring(0, line.lastIndexOf('&')).strip(), computer, out);
        }
        final ICliCommand first = live ? null : find(tokens.get(0), computer);
        final boolean statement = first != null && first.takesLineAsStatement() && first.available(computer);
        final ShLine whole = live || statement ? ShLine.NOTHING : ShLine.of(words);
        if (!whole.badToken().isEmpty()) {
            out.error(SYNTAX_ERROR.with(whole.badToken()));
            return new Response(out.lines(), false);
        }
        if (!whole.isEmpty() && !whole.isSimple()) {
            return ShRunner.run(this, whole, computer, out);
        }
        final String word = tokens.get(0);
        // A bare drive qualifier like "D:" switches the current drive (DOS-style), not a command.
        if (tokens.size() == 1 && word.length() == 2 && word.charAt(1) == ':'
                && Character.isLetter(word.charAt(0)) && computer.shellFamily() == ShellFamily.DOS) {
            final ICliComputer.FsResult switched = computer.changeDrive(word.charAt(0));
            if (!switched.ok()) {
                out.error(DosPrompt.noDrive(switched.message(), computer));
            }
            return new Response(out.lines(), false);
        }
        /*
         * A line that is nothing but NAME=value is not a command at all: it is how the POSIX shells have
         * always given a name a value, and a player who types it expects it to have worked, not to be told
         * there is no such command.
         */
        if (tokens.size() == 1 && computer.shellFamily() == ShellFamily.POSIX
                && VariableCommands.isAssignment(word)) {
            final ICliComputer.OpResult set = VariableCommands.assignmentOf(word, computer);
            if (!set.ok()) {
                out.error(set.message());
            }
            return new Response(out.lines(), false);
        }
        final ICliCommand command = find(word, computer);
        final List<String> args = new ArrayList<>(tokens.subList(1, tokens.size()));
        final boolean unresolved = command == null || !command.available(computer);
        /*
         * A word that answers to no command here, or to one this system does not have, may be the name of a
         * listing on this machine: the current directory or the PATH, depending on what the family asks of a bare
         * name. Tried only for a word nothing already runs, so a command this system does have is never shadowed
         * by a file of the same name.
         */
        if (unresolved) {
            // A batch file runs its lines here, one after the other; a Megashell script says where it runs.
            final Response script = ShellScripts.tryRun(this, word, computer, out);
            if (script != null) {
                return script;
            }
            // The setup on an installer's medium, run by its path as the disc's own README says to.
            final String setup = computer.setupAt(word);
            if (setup != null) {
                final ICliComputer.OpResult started = computer.setup(setup, args);
                if (started.ok()) {
                    out.ok(started.message());
                } else {
                    out.error(started.message());
                }
                return new Response(out.lines(), false);
            }
            // Framer given a program runs that program, as its path alone would; its window is for its settings.
            if (FRAMER.equals(word) && !args.isEmpty()
                    && (computer.windowNamed(word) != null || computer.windowsWithoutDesktop(word))) {
                final String given = restAfter(line.strip(), word).strip();
                return run(args.getFirst().indexOf('/') >= 0 ? given : "./" + given, computer);
            }
            final Response ranByName = ByNameProgram.tryRun(word, args, computer, out);
            if (ranByName != null) {
                return ranByName;
            }
            final String shown = shownProgram(word, computer);
            if (shown != null) {
                return prompt(shown + restAfter(line.strip(), word), computer);
            }
        }
        /*
         * A program the machine has, which only shows itself in windows, on a system with no desktop to show them;
         * also where another system has a verb of that name, as UNIX has its own Snake.
         */
        final ITtyProcess setup = unresolved && computer.windowsWithoutDesktop(word) ? computer.siteSetup(word) : null;
        if (setup != null) {
            return new Response(out.lines(), false, null, setup);
        }
        if (unresolved && computer.windowsWithoutDesktop(word)) {
            out.error(CANNOT_OPEN_DISPLAY.with(word));
            out.dim(NO_DESKTOP);
            return new Response(out.lines(), false);
        }
        // A program of the desktop, typed by its command, opens in a window of its own beside the terminal.
        final String windowed = unresolved ? computer.windowNamed(word) : null;
        if (windowed != null) {
            return new Response(out.lines(), false, new HandOver(HandOver.WINDOW, windowed));
        }
        /*
         * A command that is not available on this computer (another distribution's package manager, an
         * uninstalled program's verbs) does not exist here, exactly like an unknown word this system found no
         * program under either.
         */
        if (unresolved) {
            out.fail(NOT_FOUND_STATUS);
            if (computer.platform() == Platform.FREEBSD || computer.platform() == Platform.NETBSD) {
                out.error(NOT_FOUND_TRY_APROPOS.with(word));
            } else if (computer.platform() == Platform.OPENBSD) {
                // OpenBSD's ksh names itself before the word it did not find, and has no help to point at.
                out.error(KSH_NOT_FOUND.with(word));
            } else if (command == null && ByNameProgram.ownsItsWording(computer)) {
                out.line(CliTexts.PROGRAM_NOT_FOUND.with(word));
            } else if (computer.megashell()) {
                MegashellShell.notRecognized(out, word);
            } else if (computer.shellFamily() == ShellFamily.DOS) {
                DosPrompt.notRecognized(out, word, computer);
            } else {
                out.error(CliTexts.notFound(computer.platform(), word));
                out.dim(TRY_HELP);
            }
            return new Response(out.lines(), false);
        }
        /*
         * Asking a command what it does: --help anywhere, and /? on the family that has written it that way
         * since there was a DOS. Answered here rather than by every command, so no command can be written
         * that forgets to answer, and so the words are the ones in its manual page and nowhere else.
         *
         * <p>The switch belongs to that family alone, not to everything that is not Unix: the network
         * appliance speaks neither, and teaches what it has its own way.
         */
        if (args.contains("--help")
                || (computer.shellFamily() == ShellFamily.DOS && args.contains("/?"))) {
            out.line(ManPage.synopsis(command, CliStyle.ACCENT));
            for (final CliLine said : ManPage.lines(command, false)) {
                out.line(said);
            }
            return new Response(out.lines(), false);
        }
        final String typedLine = line.strip();
        final boolean asTyped = typedLine.regionMatches(true, 0, word, 0, word.length());
        /*
         * A word that runs the rest of the line as a command of its own (OpenBSD's doas) hands that line on whole,
         * so what it runs prints, holds the terminal or opens an editor exactly as it would typed alone.
         */
        final String handedOn = command instanceof IRunsTheRest runner && asTyped
                ? runner.lineToRun(typedLine.substring(word.length()).strip()) : null;
        final Text refused = handedOn == null ? null : ((IRunsTheRest) command).refuses(computer);
        if (refused != null) {
            out.error(refused);
            return new Response(out.lines(), false);
        }
        if (handedOn != null) {
            final Response ran = run(handedOn, computer);
            out.fail(computer.exitStatus());
            final List<CliLine> lines = new ArrayList<>(out.lines());
            lines.addAll(ran.lines());
            return new Response(lines, ran.clearScreen(), ran.handOver(), ran.started());
        }
        final CliContext context = new CliContext(args, computer, out, this, List.of(),
                asTyped ? typedLine.substring(word.length()).strip() : String.join(" ", args));
        try {
            if (live && command instanceof LiveInstallCommands.LiveVerb && asTyped) {
                // The installer reads the rest exactly as typed: quotes and runs of spaces are part of it.
                LiveInstallCommands.LiveVerb.runLine(context, word + typedLine.substring(word.length()));
            } else {
                command.run(context);
            }
        } catch (final RuntimeException unexpected) {
            /*
             * A command must not throw for ordinary errors; if one does anyway, the shell stays alive
             * and reports it rather than tearing down the session.
             */
            out.error(CliTexts.FAILED.with(word, String.valueOf(unexpected.getMessage())));
        }
        final boolean clear = command instanceof IClearMarker;
        /*
         * A command that gives the terminal away says so by being one; which file is in the arguments it
         * was just run with, which the shell already has, so nothing has to be remembered anywhere.
         */
        final String file = command instanceof IHandOver giving ? giving.fileOf(computer, args) : null;
        // A command that opens a window names nothing when the line it ran refused (no such guest), and opens nothing.
        final String window = command instanceof IOpensWindow opens ? opens.programOf(computer, args) : null;
        final HandOver whileRunning = given;
        given = null;
        final CliShell.HandOver handOver = window != null ? new HandOver(HandOver.WINDOW, window)
                : file == null ? whileRunning : new HandOver(editorNameFor(command.name(), computer), file);
        return new Response(out.lines(), clear, handOver, out.started());
    }

    /**
     * Hands the terminal to what {@code to} names once the command being run is done, for a command that decides it
     * as it runs rather than by what it is; the shell's reply to the line carries it.
     */
    public void giveTerminal(final HandOver to) {
        this.given = to;
    }

    /**
     * The verb a hand-over is opened under: the command's own name, except {@code vi}, which is one engine
     * behind two systems' own voices and answers to whichever the machine is running.
     */
    private static String editorNameFor(final String commandName, final ICliComputer computer) {
        if (!commandName.equals("vi")) {
            return commandName;
        }
        return computer.platform() == Platform.UNIX ? "vi-unix" : "vi-freebsd";
    }

    /**
     * Leaves a line with the machine instead of running it, and says under what number.
     *
     * <p>A job costs the machine a megabyte while it has it, which is what says how many a computer can be
     * left with; a machine with none left says so rather than quietly dropping the line.
     */
    private Response backgrounded(final String typed, final ICliComputer computer, final CliOutput out) {
        if (typed.isBlank()) {
            // A lone mark has nothing to leave with the machine; it would only burn a job number.
            out.error(JobCommands.NOTHING_TO_RUN);
            return new Response(out.lines(), false);
        }
        final ICliComputer.MemoryUse memory = computer.memory();
        if (!MachineJobs.roomForOneMore(memory.totalMb(), memory.usedMb(), computer.jobs().size())) {
            out.error(NO_JOB_MEMORY);
            return new Response(out.lines(), false);
        }
        final MachineJobs.Job job = computer.addJob(typed, JobWhen.AT_ONCE);
        if (job == null) {
            out.error(NO_JOBS);
        } else {
            out.ok("[" + job.id() + "] " + job.line());
        }
        return new Response(out.lines(), false);
    }

    /*
     * The command an installed program's own file runs, typed by its path as /usr/bin/nmap or
     * C:\PROGRAMS\LITHO\LITHO.EXE: that file only shows the program, whose name is what this prompt runs. Null when
     * the word is no path, or shows no program there.
     */
    @Nullable
    private String shownProgram(final String word, final ICliComputer computer) {
        final int slash = Math.max(word.lastIndexOf('/'), word.lastIndexOf('\\'));
        if (slash < 0 || !computer.hasFiles()) {
            return null;
        }
        final boolean dos = computer.shellFamily() == ShellFamily.DOS;
        final String leaf = word.substring(slash + 1);
        final String name = dos && leaf.toLowerCase(Locale.ROOT).endsWith(EXECUTABLE)
                ? leaf.substring(0, leaf.length() - EXECUTABLE.length()) : leaf;
        final ICliCommand command = name.isEmpty() ? null : find(name, computer);
        final boolean runs = command != null && command.available(computer) || computer.windowsWithoutDesktop(name)
                || computer.windowNamed(name) != null;
        // A disk's root keeps its slash; any other folder is named without one.
        final boolean root = slash == 0 || word.charAt(slash - 1) == ':';
        final ICliComputer.FsResult folder = runs
                ? computer.listDisk(PosixPath.typed(computer, word.substring(0, root ? slash + 1 : slash))) : null;
        if (folder == null || !folder.ok()) {
            return null;
        }
        final String file = dos ? name + EXECUTABLE : name;
        return folder.entries().stream().anyMatch(entry -> !entry.isDir()
                && (dos ? entry.name().equalsIgnoreCase(file) : entry.name().equals(file))) ? name : null;
    }

    /* What a line says after its first word, which may stand between quotes; nothing when the word was opened out. */
    private static String restAfter(final String line, final String word) {
        for (final String written : List.of(word, "\"" + word + "\"", "'" + word + "'")) {
            if (line.regionMatches(true, 0, written, 0, written.length())) {
                return line.substring(written.length());
            }
        }
        return "";
    }

    /* Puts each command under its name and its other names, after the ones already there. */
    private void name(final List<ICliCommand> commands) {
        for (final ICliCommand command : commands) {
            named(command.name()).add(command);
            for (final String alias : command.aliases()) {
                named(alias).add(command);
            }
        }
    }

    private List<ICliCommand> named(final String word) {
        return lookup.computeIfAbsent(word.toLowerCase(Locale.ROOT), key -> new ArrayList<>());
    }

    /**
     * Implemented by the clear-screen command so the shell can tell the console to wipe its scrollback
     * after running it, without a magic line or a special style leaking into the output model.
     */
    public interface IClearMarker {
    }

    /**
     * Implemented by a command that gives the terminal away rather than printing to it.
     *
     * <p>Which editor and which file is decided by the machine; drawing it is the screen's half. A
     * terminal that has never heard of the editor named simply carries on with its prompt.
     *
     * <p>The file comes out of the arguments the shell just handed over, so nothing here has to remember
     * anything between one line and the next.
     */
    /** A command that runs the rest of its line as another command, the way OpenBSD's doas does. */
    public interface IRunsTheRest {

        /**
         * The line to run, from what was typed after the command's own word, or null when what was typed is the
         * command's own work instead (its own switches, or nothing at all).
         */
        @Nullable
        String lineToRun(String typedAfter);

        /** Why this computer does not let its account run it, or null when it does. */
        @Nullable
        default Text refuses(final ICliComputer computer) {
            return null;
        }
    }

    public interface IHandOver {

        /**
         * The file the terminal is given away on, or null to keep the terminal after all.
         *
         * <p>It is named the way the player typed it, read as every command of that prompt reads a path; the terminal
         * that draws the editor asks the machine for it by its whole name ({@link ICliFiles#openedAs}), since it knows
         * nothing about where the prompt stands. A command whose files are not the disk's names them its own way.
         */
        default String fileOf(final ICliComputer computer, final List<String> args) {
            return args.isEmpty() ? null : computer.openedAs(PosixPath.typed(computer, args.getFirst()));
        }
    }

    /**
     * A command that opens a program in its own window on the desktop in front of the terminal, the way the Frames'
     * prompt opens the Task Manager when {@code taskmgr} is typed.
     */
    public interface IOpensWindow {

        /** The program to open, by the path of its id. */
        String programOf(ICliComputer computer);

        /**
         * The program to open for a line typed with {@code args}: its id's path, and after a slash what the window
         * opens on (the guest a console shows), when the command names one.
         */
        default String programOf(final ICliComputer computer, final List<String> args) {
            return programOf(computer);
        }
    }

    /**
     * The terminal was given to {@code editor}, on {@code path}; or, under {@link #WINDOW}, the program whose id's
     * path is {@code path} was opened in a window of its own beside the terminal.
     */
    public record HandOver(String editor, String path) {

        /** What a hand-over is under when it opens a program's window rather than an editor. */
        public static final String WINDOW = "window";

        /** What it is under when the shell is over, which closes the terminal window it stood in. */
        public static final String CLOSE = "close";
    }

    /**
     * The result of one line: the output to print, whether to clear the console before printing it, the
     * editor the terminal was given to, if it was, and the tool the command left running, if it left one.
     */
    public record Response(List<CliLine> lines, boolean clearScreen, HandOver handOver, ITtyProcess started) {

        /** A reply that only printed. */
        public Response(final List<CliLine> lines, final boolean clearScreen) {
            this(lines, clearScreen, null, null);
        }

        /** A reply that printed and may have given the terminal to an editor. */
        public Response(final List<CliLine> lines, final boolean clearScreen, final HandOver handOver) {
            this(lines, clearScreen, handOver, null);
        }
    }
}
