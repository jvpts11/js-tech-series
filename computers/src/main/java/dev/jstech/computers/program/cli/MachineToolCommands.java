/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.nix.INixTools;
import dev.jstech.computers.os.nix.NixMachine;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * The small tools a person reaches for without thinking: what is running, what to stop, where a command lives,
 * how much room there is, what day it is.
 *
 * <p>None of them is about this mod's own subjects, which is exactly why they matter: a machine that answers
 * these is a machine, and one that does not is a menu with a prompt drawn on it. Each family's names and
 * switches over one answer, as everywhere else.
 */
@TextHolder
final class MachineToolCommands {

    /** What {@code which} and {@code WHERE} are both for, in the same words. */
    private static final TextKey SAYS_WHERE =
            TextKey.of("jsc.cli.tool.which.summary", "say where a command comes from");

    /** What both families' {@code date} is for. */
    private static final TextKey WORLD_CLOCK =
            TextKey.of("jsc.cli.tool.date.summary", "the day and the time by the world's own clock");

    private MachineToolCommands() {
    }

    static List<ICliCommand> posix() {
        final List<ICliCommand> out = new ArrayList<>(List.of(new Ps(), new Kill(), new Dmesg(), new Which(),
                new Du(), new Date(), new Sudo()));
        // The memory and its swap: free, swapon and top on Linux, swapinfo and sysctl on FreeBSD.
        out.addAll(SwapCommands.all());
        return List.copyOf(out);
    }

    static List<ICliCommand> dos() {
        return List.of(new Taskkill(), new Mem(), new DateDos(), new Tree());
    }

    /*
     * What is running, how to stop one and where a command came from are answered by MachineFacts, which
     * every family asks in its own words. They used to live here, which made this file the DOS and POSIX
     * verbs and the answers both, and left nowhere for a third family to ask the same questions.
     */

    @TextHolder
    static final class Ps implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.tool.ps.summary", "list the processes this computer is running");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.ps.about", "Lists what the machine is"
                + " running, with the number each answers to and what it is holding of the memory it was promised."
                + " Stop one with kill.");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "ps";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("kill", "sigma");
        }

        @Override public void run(final CliContext ctx) {
            MachineFacts.printProcesses(ctx, ShellFamily.POSIX);
        }
    }

    @TextHolder
    static final class Kill implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tool.kill.summary", "stop a running process");
        private static final TextKey USAGE = TextKey.of("jsc.cli.tool.kill.usage", "[-signal] <pid>");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.kill.about", "Stops the process of that"
                + " number. What it was doing stops where it stands, and what it had not finished stays not done.");
        private static final TextKey ABOUT_SIGNALS = TextKey.of("jsc.cli.tool.kill.about_signals", "A signal before"
                + " the number, as -9, -KILL or -s KILL, says how; without one it is TERM. kill -l lists them. Process"
                + " 1 is the system's own first process: ended, it takes the whole system down with it.");
        private static final TextKey JOB_DONE = TextKey.of("jsc.cli.tool.kill.job_done", "[%s] done");
        private static final TextKey NO_SUCH_JOB = TextKey.of("jsc.cli.tool.kill.no_such_job", "no such job: %s");
        /** Said by killall as well, which reads its signal the same way. */
        static final TextKey BAD_SIGNAL =
                TextKey.of("jsc.cli.tool.kill.bad_signal", "%s: invalid signal specification");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "kill";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text(), ABOUT_SIGNALS.text());
        }

        @Override public Offered next(final WordAt at) {
            return at.following("-l | [-s <signal>] <pid>... | -<signal> <pid>...");
        }

        @Override public List<String> seeAlso() {
            return List.of("ps", "dmesg");
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.hasArgs() && ctx.arg(0).equals("-l")) {
                ctx.out().line(Signals.listing());
                return;
            }
            // The signal comes first when there is one: -9, -KILL, -SIGKILL, or -s and its name.
            int signal = Signals.TERM;
            int at = 0;
            if (ctx.hasArgs() && ctx.arg(0).equals("-s") && ctx.argCount() > 1) {
                signal = Signals.parse(ctx.arg(1));
                at = 2;
            } else if (ctx.hasArgs() && ctx.arg(0).startsWith("-")) {
                signal = Signals.parse(ctx.arg(0));
                at = 1;
            }
            if (signal < 0) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), BAD_SIGNAL.with(ctx.arg(at - 1))));
                return;
            }
            if (at >= ctx.argCount()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final String typed = name() + " " + String.join(" ", ctx.args());
            for (int i = at; i < ctx.argCount(); i++) {
                /*
                 * A number after a per-cent mark is a job of this machine's own list, not a process: that is what
                 * the mark has always meant at a shell, and it is how a background line is stopped.
                 */
                if (ctx.arg(i).startsWith("%")) {
                    final int id = MachineFacts.whole(ctx.arg(i));
                    if (id > 0 && ctx.computer().stopJob(id)) {
                        ctx.out().ok(JOB_DONE.with(id));
                    } else {
                        ctx.out().error(NO_SUCH_JOB.with(ctx.arg(i)));
                    }
                } else {
                    MachineFacts.signalProcess(ctx, ctx.arg(i), signal, typed);
                }
            }
        }
    }

    @TextHolder
    static final class Dmesg implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tool.dmesg.summary", "print the kernel's messages");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.dmesg.about", "Prints what the kernel has"
                + " said since the machine came up: what it found as it started, and every program it ended when the"
                + " memory ran out.");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "dmesg";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("ps", "kill");
        }

        @Override public void run(final CliContext ctx) {
            for (final String line : ctx.computer().kernelLog()) {
                ctx.out().line(line);
            }
        }
    }

    @TextHolder
    static final class Which implements ICliCommand {

        private static final TextKey USAGE = TextKey.of("jsc.cli.tool.which.usage", "<command>...");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.which.about", "Says whether a command is"
                + " here at all and what put it there: the system itself, or a package installed on top of it,"
                + " which is the one to remove or reinstall if it misbehaves.");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "which";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SAYS_WHERE.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("whatis", "man");
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            // One line to each name, in the order they were typed.
            for (final String name : ctx.args()) {
                MachineFacts.whereIs(ctx, name, ShellFamily.POSIX);
            }
        }
    }

    @TextHolder
    static final class Du implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.tool.du.summary", "how much room a folder and what is in it take");
        private static final TextKey USAGE = TextKey.of("jsc.cli.tool.du.usage", "[-a] [-h] [-s] [folder...]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.du.about", "Counts what each folder named takes"
                + " up, or the one you are in when none is: a line for every folder inside it and its own last, in"
                + " kilobytes.");
        private static final TextKey OPTION_ALL = TextKey.of("jsc.cli.tool.du.option.all", "a line for every file too");
        private static final TextKey OPTION_HUMAN = TextKey.of("jsc.cli.tool.du.option.human",
                "in the largest unit that keeps the figure short");
        private static final TextKey OPTION_TOTAL = TextKey.of("jsc.cli.tool.du.option.total",
                "only the total of each folder named");
        private static final String HERE = ".";
        /* How wide the sizes are, and how many folders deep a tree is followed. */
        private static final int SIZE_W = 8;
        private static final int DEEPEST = 24;
        private static final long KILOBYTE = 1_024L;

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);
        }

        @Override public String name() {
            return "du";
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Option> options() {
            return List.of(new Option("-a", OPTION_ALL), new Option("-h", OPTION_HUMAN),
                    new Option("-s", OPTION_TOTAL));
        }

        @Override public List<String> seeAlso() {
            return List.of("df", "ls");
        }

        @Override public void run(final CliContext ctx) {
            boolean all = false;
            boolean human = false;
            boolean totals = false;
            final List<String> paths = new ArrayList<>();
            for (final String word : ctx.args()) {
                if (word.length() > 1 && word.startsWith("-")) {
                    all |= word.indexOf('a') > 0;
                    human |= word.indexOf('h') > 0;
                    totals |= word.indexOf('s') > 0;
                } else {
                    paths.add(word);
                }
            }
            final Shown shown = new Shown(all, human, totals);
            for (final String path : paths.isEmpty() ? List.of(HERE) : paths) {
                final long bytes = this.folder(ctx, path, shown, 0);
                if (bytes >= 0L) {
                    continue;
                }
                // Not a folder: a file is its own size, and what is not there is said.
                final long file = ctx.computer().fileSize(PosixPath.typed(ctx.computer(), path));
                if (file < 0L) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(), CliTexts.NO_SUCH_FILE.with(path)));
                } else {
                    line(ctx, file, path, shown);
                }
            }
        }

        /*
         * What the folder at {@code path} holds, in bytes, its own line written after those of the folders inside it as
         * the real one writes them; less than none when no folder is there.
         */
        private long folder(final CliContext ctx, final String path, final Shown shown, final int depth) {
            final ICliComputer computer = ctx.computer();
            final ICliComputer.FsResult listed = computer.listDisk(path.equals(HERE) ? ""
                    : PosixPath.typed(computer, path));
            if (!listed.ok()) {
                return -1L;
            }
            long total = 0L;
            for (final ICliComputer.FsEntry entry : listed.entries() == null ? List.<ICliComputer.FsEntry>of()
                    : listed.entries()) {
                final String inside = (path.endsWith("/") ? path : path + "/") + entry.name();
                if (entry.isDir()) {
                    total += depth < DEEPEST ? Math.max(0L, this.folder(ctx, inside, shown, depth + 1)) : 0L;
                    continue;
                }
                final long bytes = Math.max(0L, computer.fileSize(PosixPath.typed(computer, inside)));
                total += bytes;
                if (shown.all() && !shown.totals()) {
                    line(ctx, bytes, inside, shown);
                }
            }
            if (depth == 0 || !shown.totals()) {
                line(ctx, total, path, shown);
            }
            return total;
        }

        private static void line(final CliContext ctx, final long bytes, final String path, final Shown shown) {
            final String size = shown.human() ? PosixFileCommands.humanSize(bytes)
                    : Long.toString((bytes + KILOBYTE - 1L) / KILOBYTE);
            ctx.out().line(Text.literal(CliText.pad(size, Math.max(SIZE_W, size.length() + 2)) + path));
        }

        /* Whether every file has its line, whether the sizes are in units, and whether only the totals are said. */
        private record Shown(boolean all, boolean human, boolean totals) {
        }
    }

    @TextHolder
    static final class Date implements ICliCommand {

        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.date.about", "Prints the day and the hour"
                + " of the world this machine stands in, which is the clock everything on it is timed by: a job on a"
                + " schedule, a log, a file's hour.");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "date";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return WORLD_CLOCK.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(ctx.computer().worldTime());
        }
    }

    /**
     * {@code sudo}: a command run as the administrator on a Linux distribution. The player is root until accounts
     * come, so it runs what it is given exactly as typed alone, as OpenBSD's doas does.
     */
    @TextHolder
    static final class Sudo implements ICliCommand, CliShell.IRunsTheRest {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tool.sudo.summary",
                "run a command as the administrator");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.sudo.about", "Runs the command as root, or"
                + " as the user -u names. Your account may run every command, except on a NixOS computer whose"
                + " configuration leaves it out of the group wheel.");
        private static final TextKey NOT_A_SUDOER = TextKey.of("jsc.cli.tool.sudo.not_a_sudoer",
                "%s is not in the sudoers file. This incident will be reported.");

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public String name() {
            return "sudo";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[-u user] command [arg ...]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        /* The command after sudo's own switches, which until there are accounts change nothing. */
        @Override @Nullable public String lineToRun(final String typedAfter) {
            // Only the switches are taken off: the command is handed on as it was typed, its quotes and spacing kept.
            String rest = typedAfter.strip();
            String as = "root";
            while (rest.startsWith("-")) {
                final String flag = CliContext.firstWord(rest);
                rest = CliContext.after(rest, 1);
                if (flag.equals("-u") && !rest.isEmpty()) {
                    as = CliContext.firstWord(rest);
                    rest = CliContext.after(rest, 1);
                }
            }
            // Asked who it runs as, it says the user it runs the command as: root, or the one -u names.
            if (rest.equals("whoami")) {
                return "echo " + as;
            }
            return rest.isEmpty() ? null : rest;
        }

        @Override @Nullable public Text refuses(final ICliComputer computer) {
            final INixTools nix = computer.nix();
            return nix == null || nix.administers() ? null : NOT_A_SUDOER.with(NixMachine.ACCOUNT);
        }

        /* What is left when there is nothing to run. */
        @Override public void run(final CliContext ctx) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
        }
    }

    @TextHolder
    static final class Taskkill implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tool.taskkill.summary", "stop a running task");
        private static final TextKey USAGE = TextKey.of("jsc.cli.tool.taskkill.usage",
                "/PID <number> | /IM <image name>");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS).fromEdition(2);
        }

        @Override public String name() {
            return "taskkill";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<String> seeAlso() {
            return List.of("tasklist");
        }

        @Override public Offered next(final WordAt at) {
            return at.following("/PID <pid> | /IM <process>");
        }

        @Override public void run(final CliContext ctx) {
            String number = "";
            String image = "";
            for (int i = 0; i < ctx.argCount(); i++) {
                if (ctx.arg(i).equalsIgnoreCase("/pid") && i + 1 < ctx.argCount()) {
                    number = ctx.arg(i + 1);
                } else if (ctx.arg(i).toLowerCase(Locale.ROOT).startsWith("/pid:")) {
                    number = ctx.arg(i).substring(5);
                } else if (ctx.arg(i).equalsIgnoreCase("/im") && i + 1 < ctx.argCount()) {
                    image = ctx.arg(i + 1);
                }
            }
            if (number.isEmpty() && !image.isEmpty()) {
                MachineFacts.stopNamed(ctx, image);
            } else {
                MachineFacts.stopProcess(ctx, number, ShellFamily.DOS);
            }
        }
    }

    /** {@code MEM}: what the machine's memory is spent on, which is what that command was always for. */
    @TextHolder
    static final class Mem implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.tool.mem.summary", "how much memory there is and what is in it");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tool.mem.about", "Prints the memory this computer"
                + " has, how much of it is really held this moment, and how much is promised to what is running,"
                + " which is what says whether one more program fits.");
        private static final TextKey TOTAL = TextKey.of("jsc.cli.tool.mem.total", "Total memory");
        private static final TextKey IN_USE = TextKey.of("jsc.cli.tool.mem.in_use", "In use");
        private static final TextKey COMMITTED = TextKey.of("jsc.cli.tool.mem.committed", "Committed");
        private static final TextKey FREE = TextKey.of("jsc.cli.tool.mem.free", "Free");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS);
        }

        @Override public String name() {
            return "mem";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.MemoryUse use = ctx.computer().memory();
            // A size and its unit are data, written alike in every language.
            ctx.out().row(TOTAL.text(), Text.literal(use.totalMb() + " MB"));
            ctx.out().row(IN_USE, RamLedger.heldLabel(use.heldBytes()));
            ctx.out().row(COMMITTED.text(), Text.literal(use.usedMb() + " MB"));
            ctx.out().row(FREE.text(), Text.literal(Math.max(0, use.totalMb() - use.usedMb()) + " MB"));
        }
    }

    static final class DateDos implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS);
        }

        @Override public String name() {
            return "date";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return WORLD_CLOCK.text();
        }

        @Override public List<String> aliases() {
            return List.of("time");
        }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(ctx.computer().worldTime());
        }
    }

    /** {@code TREE}: the folders under this one, drawn the way that command drew them. */
    @TextHolder
    static final class Tree implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.tool.tree.summary", "draw the folders under this one");
        private static final TextKey NO_SUBFOLDERS = TextKey.of("jsc.cli.tool.tree.none", "No subfolders exist");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS).needing(CommandScope.Need.FILES);
        }

        @Override public String name() {
            return "tree";
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final List<String> names = new ArrayList<>();
            for (final String name : ctx.computer().fileNames()) {
                if (name.endsWith("/")) {
                    names.add(name.substring(0, name.length() - 1));
                }
            }
            ctx.out().line(ctx.computer().prompt());
            if (names.isEmpty()) {
                ctx.out().dim(NO_SUBFOLDERS);
                return;
            }
            for (int i = 0; i < names.size(); i++) {
                ctx.out().line((i == names.size() - 1 ? "\\---" : "+---") + names.get(i));
            }
        }
    }

}
