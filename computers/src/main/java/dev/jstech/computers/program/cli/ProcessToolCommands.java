/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The Unix tools that read the process list as a tree and with its figures
 * (computers/docs/design/operating-systems.md): htop with a meter per processor and the tree from the first process
 * down, pstree, renice, killall, FreeBSD's top with the system's own processes, and OpenRC's rc-status on Gentoo.
 * Each prints once, as this game's top does; what htop's keys do is done with renice and kill.
 */
@TextHolder
final class ProcessToolCommands {

    private static final TextKey HTOP_SUMMARY = TextKey.of("jsc.cli.proc.htop.summary",
            "the processors, the memory and every process, as a tree");
    private static final TextKey HTOP_ABOUT = TextKey.of("jsc.cli.proc.htop.about",
            "Prints a meter for each processor, the memory and the swap, the tasks and the load, then every process"
                    + " with its number, user, priority, nice, memory and share of a processor, as the tree it makes"
                    + " from the first process down. renice changes a process's nice and kill ends it.");
    private static final TextKey HTOP_INDEX = TextKey.of("jsc.cli.proc.htop.index",
            "the network engine, the index it keeps in memory:");
    private static final TextKey HTOP_SHORT = TextKey.of("jsc.cli.proc.htop.short",
            "  memory short: %s%% of the index waits on the disk, and a lookup that lands there waits for it");
    private static final TextKey HTOP_MORE_ROOM = TextKey.of("jsc.cli.proc.htop.more_room",
            "  more room: a Memory Expansion Module, a Subframe, or federate");
    private static final TextKey PSTREE_SUMMARY = TextKey.of("jsc.cli.proc.pstree.summary",
            "the processes as a tree");
    private static final TextKey PSTREE_ABOUT = TextKey.of("jsc.cli.proc.pstree.about",
            "Prints the running processes as a tree, the first process at its root and each under the one that"
                    + " started it.");
    private static final TextKey RENICE_SUMMARY = TextKey.of("jsc.cli.proc.renice.summary",
            "change a process's scheduling priority");
    private static final TextKey RENICE_USAGE = TextKey.of("jsc.cli.proc.renice.usage", "<priority> -p <pid>");
    private static final TextKey RENICE_ABOUT = TextKey.of("jsc.cli.proc.renice.about",
            "Gives a running process a nice value from -20, the most favoured, to 19, the least: the scheduler gives"
                    + " it a bigger or a smaller share of the processors.");
    private static final TextKey RENICE_DONE = TextKey.of("jsc.cli.proc.renice.done",
            "%s (process ID) old priority %s, new priority %s");
    private static final TextKey KILLALL_SUMMARY = TextKey.of("jsc.cli.proc.killall.summary",
            "end every process of a name");
    private static final TextKey KILLALL_USAGE = TextKey.of("jsc.cli.proc.killall.usage", "<name>");
    private static final TextKey KILLALL_ABOUT = TextKey.of("jsc.cli.proc.killall.about",
            "Ends every running process of that name, as kill would end each by its number.");
    private static final TextKey KILLALL_NONE = TextKey.of("jsc.cli.proc.killall.none", "%s: no process found");
    private static final TextKey KILLALL_EXAMPLE = TextKey.of("jsc.cli.proc.killall.example",
            "the signals a process can be sent");
    private static final TextKey RENICE_EXAMPLE = TextKey.of("jsc.cli.proc.renice.example",
            "the first process at nice 10, a smaller share of the processors");
    private static final TextKey TOP_SUMMARY = TextKey.of("jsc.cli.proc.top_bsd.summary",
            "what is running, the system's own processes with -S");
    private static final TextKey TOP_ABOUT = TextKey.of("jsc.cli.proc.top_bsd.about",
            "Prints the load, the processes and the memory once, then every process by its share of the processors;"
                    + " -S shows the system's own too: idle, the kernel's threads and the interrupts.");
    private static final TextKey RC_SUMMARY = TextKey.of("jsc.cli.proc.rc_status.summary",
            "the services of the runlevel and how they stand");
    private static final TextKey RC_ABOUT = TextKey.of("jsc.cli.proc.rc_status.about",
            "Lists the services OpenRC starts in the default runlevel, each with whether it is started.");
    private static final TextKey RC_RUNLEVEL = TextKey.of("jsc.cli.proc.rc_status.runlevel",
            "Runlevel: default");
    private static final TextKey RC_STARTED = TextKey.of("jsc.cli.proc.rc_status.started", "[  started  ]");
    private static final TextKey RC_STOPPED = TextKey.of("jsc.cli.proc.rc_status.stopped", "[  stopped  ]");
    private static final TextKey RC_CRASHED = TextKey.of("jsc.cli.proc.rc_status.crashed", "[  crashed  ]");
    private static final TextKey USAGE = TextKey.of("jsc.cli.proc.usage", "usage: %s %s");
    /* The columns the tools lay a row out in. */
    private static final int NAME_W = 26;
    private static final int PERMILLE = 1_000;

    private ProcessToolCommands() {
    }

    /** The commands, in the order help lists them. */
    static List<ICliCommand> all() {
        return List.of(new Htop(), new Pstree(), new Renice(), new Killall(), new TopBsd(), new RcStatus());
    }

    /* The processes as a tree, each with how deep it stands, from the first process down. */
    static List<Object[]> tree(final List<LiveProcess> all) {
        final Map<Integer, List<LiveProcess>> children = new HashMap<>();
        for (final LiveProcess p : all) {
            children.computeIfAbsent(p.ppid(), any -> new ArrayList<>()).add(p);
        }
        final List<Object[]> out = new ArrayList<>();
        walk(children, 0, 0, out);
        return out;
    }

    private static void walk(final Map<Integer, List<LiveProcess>> children, final int parent, final int depth,
                             final List<Object[]> out) {
        for (final LiveProcess p : children.getOrDefault(parent, List.of())) {
            out.add(new Object[] {p, depth});
            if (p.pid() != parent) {
                walk(children, p.pid(), depth + 1, out);
            }
        }
    }

    /* The command a process goes by: the last part of the file it runs from. */
    static String command(final LiveProcess p) {
        final int slash = p.image().lastIndexOf('/');
        return slash < 0 ? p.image() : p.image().substring(slash + 1);
    }

    /* A meter of {@code permille} as htop draws it, {@code width} cells wide. */
    private static String bar(final int permille, final int width) {
        final int filled = Math.min(width, permille * width / PERMILLE);
        return "|".repeat(filled) + " ".repeat(width - filled);
    }

    private static String clip(final String text, final int most) {
        return text.length() <= most ? text : text.substring(0, Math.max(0, most));
    }

    /** htop, printed once: a meter per processor, the memory, the tasks, and the processes as a tree. */
    static final class Htop implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD);
        }

        @Override public String name() {
            return "htop";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return HTOP_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(HTOP_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final List<LiveProcess> all = ctx.computer().liveProcesses();
            final int cores = Math.max(1, ctx.computer().cores());
            int busy = 0;
            for (final LiveProcess p : all) {
                busy += p.cpuPermille();
            }
            for (int core = 0; core < Math.min(cores, 8); core++) {
                final int share = Math.min(PERMILLE, busy / cores + (core == 0 ? busy % cores : 0));
                ctx.out().line(String.format(Locale.ROOT, "%3d[%s%5.1f%%]", core, bar(share, 30), share / 10.0));
            }
            final ICliComputer.MemoryUse memory = ctx.computer().memory();
            final int memShare = (int) (memory.usedMb() * PERMILLE / Math.max(1L, memory.totalMb()));
            ctx.out().line(String.format(Locale.ROOT, "Mem[%s%dM/%dM]", bar(memShare, 30), memory.usedMb(),
                    memory.totalMb()));
            ctx.out().line(String.format(Locale.ROOT, "Tasks: %d, %d running", all.size(), 1));
            ctx.out().line("");
            ctx.out().line("    PID USER      PRI  NI   RES S CPU% Command");
            for (final Object[] row : tree(all)) {
                final LiveProcess p = (LiveProcess) row[0];
                final int depth = (int) row[1];
                final String indent = depth == 0 ? "" : "  ".repeat(depth - 1) + "`- ";
                ctx.out().line(String.format(Locale.ROOT, "%7d %-9s %3d %3d %5dM S %4.1f %s%s", p.pid(),
                        clip(p.user(), 9), 20 + p.nice(), p.nice(), p.memKb() / 1_024L, p.cpuPermille() / 10.0,
                        indent, p.image()));
            }
            indexLines(ctx);
        }

        /* On a Mainframe, the index its engine keeps in memory, a line a database, and what is short. */
        private static void indexLines(final CliContext ctx) {
            final List<ICliMachine.IndexLine> lines = ctx.computer().indexLines();
            if (lines.isEmpty()) {
                return;
            }
            ctx.out().line("");
            ctx.out().line(HTOP_INDEX.text());
            for (final ICliMachine.IndexLine line : lines) {
                if (line.database().isEmpty()) {
                    if (line.onDisk() > 0) {
                        ctx.out().line(HTOP_SHORT.with(line.onDisk()));
                        ctx.out().line(HTOP_MORE_ROOM.text());
                    }
                    continue;
                }
                ctx.out().line(String.format(Locale.ROOT, "  %-10s %,10d rows  %s", clip(line.database(), 10),
                        line.rows(), bytes(line.bytes())));
            }
        }

        private static String bytes(final long bytes) {
            if (bytes >= 1L << 30) {
                return String.format(Locale.ROOT, "%.2f GB", bytes / (double) (1L << 30));
            }
            return bytes >= 1L << 20 ? String.format(Locale.ROOT, "%.1f MB", bytes / (double) (1L << 20))
                    : String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0);
        }
    }

    /** pstree: the processes as a tree of names. */
    static final class Pstree implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public String name() {
            return "pstree";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return PSTREE_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(PSTREE_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            for (final Object[] row : tree(ctx.computer().liveProcesses())) {
                final int depth = (int) row[1];
                ctx.out().line((depth == 0 ? "" : "  ".repeat(depth - 1) + "|-") + command((LiveProcess) row[0]));
            }
        }
    }

    /** renice: a process's nice value. */
    static final class Renice implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() {
            return "renice";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return RENICE_SUMMARY.text();
        }

        @Override public Text usage() {
            return RENICE_USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(RENICE_ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("renice 10 -p 1", RENICE_EXAMPLE.text()));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = new ArrayList<>(ctx.args());
            args.remove("-p");
            args.remove("-n");
            if (args.size() < 2) {
                ctx.out().error(USAGE.with(name(), RENICE_USAGE.text()));
                return;
            }
            final int nice;
            final int pid;
            try {
                nice = Math.max(-20, Math.min(19, Integer.parseInt(args.get(0))));
                pid = Integer.parseInt(args.get(1));
            } catch (final NumberFormatException e) {
                ctx.out().error(USAGE.with(name(), RENICE_USAGE.text()));
                return;
            }
            int was = 0;
            for (final LiveProcess p : ctx.computer().liveProcesses()) {
                if (p.pid() == pid) {
                    was = p.nice();
                }
            }
            final ICliComputer.OpResult done = ctx.computer().renice(pid, nice);
            if (done.ok()) {
                ctx.out().line(RENICE_DONE.with(pid, was, nice));
            } else {
                ctx.out().error(done.message());
            }
        }
    }

    /** killall: every process of a name. */
    static final class Killall implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.OPENBSD, Platform.NETBSD);
        }

        @Override public String name() {
            return "killall";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return KILLALL_SUMMARY.text();
        }

        @Override public Text usage() {
            return KILLALL_USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(KILLALL_ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("killall -l", KILLALL_EXAMPLE.text()));
        }

        @Override public Offered next(final WordAt at) {
            return at.following("-l | [-s <signal>] <running> | -<signal> <running>", Map.of("running",
                    there -> Offered.words(there.computer().liveProcesses().stream().map(ProcessToolCommands::command)
                            .distinct().toList())));
        }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(USAGE.with(name(), KILLALL_USAGE.text()));
                return;
            }
            if (ctx.argCount() == 1 && ctx.arg(0).equals("-l")) {
                ctx.out().line(Signals.listing());
                return;
            }
            // The signal comes before the name when there is one, as kill takes it: -9, -KILL, or -s and its name.
            int signal = Signals.TERM;
            int at = 0;
            if (ctx.arg(0).equals("-s") && ctx.argCount() > 1) {
                signal = Signals.parse(ctx.arg(1));
                at = 2;
            } else if (ctx.arg(0).startsWith("-")) {
                signal = Signals.parse(ctx.arg(0));
                at = 1;
            }
            if (signal < 0) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), MachineToolCommands.Kill.BAD_SIGNAL.with(
                        ctx.arg(at - 1))));
                return;
            }
            if (at >= ctx.argCount()) {
                ctx.out().error(USAGE.with(name(), KILLALL_USAGE.text()));
                return;
            }
            final String named = ctx.arg(ctx.argCount() - 1);
            boolean any = false;
            for (final LiveProcess p : ctx.computer().liveProcesses()) {
                if (command(p).equals(named) || p.name().equals(named)) {
                    ctx.computer().signal(p.pid(), signal, "killall " + named);
                    any = true;
                }
            }
            if (!any) {
                ctx.out().error(KILLALL_NONE.with(named));
            }
        }
    }

    /** FreeBSD's top: the system's own processes with -S, each by its share of the processors. */
    static final class TopBsd implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD);
        }

        @Override public String name() {
            return "top";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return TOP_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(TOP_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final boolean system = ctx.args().contains("-S");
            final List<LiveProcess> all = new ArrayList<>(ctx.computer().liveProcesses());
            all.sort(Comparator.comparingInt(LiveProcess::cpuPermille).reversed());
            int busy = 0;
            for (final LiveProcess p : all) {
                busy += p.cpuPermille();
            }
            final ICliComputer.MemoryUse memory = ctx.computer().memory();
            ctx.out().line(String.format(Locale.ROOT, "last pid: %5d;  load averages:  %.2f,  %.2f,  %.2f",
                    all.stream().mapToInt(LiveProcess::pid).max().orElse(1), busy / 1_000.0, busy / 1_100.0,
                    busy / 1_200.0));
            ctx.out().line(String.format(Locale.ROOT, "%d processes:  1 running, %d sleeping", all.size(),
                    Math.max(0, all.size() - 1)));
            ctx.out().line(String.format(Locale.ROOT, "Mem: %dM Active, %dM Free", memory.usedMb(),
                    Math.max(0L, memory.totalMb() - memory.usedMb())));
            ctx.out().line("");
            ctx.out().line("  PID USERNAME    THR PRI NICE   SIZE    RES STATE    TIME    WCPU COMMAND");
            if (system) {
                ctx.out().line(String.format(Locale.ROOT, "   11 root          1 155 ki31     0B    16K RUN      "
                        + "0:00  %5.2f%% idle", Math.max(0, PERMILLE - busy) / 10.0));
            }
            for (final LiveProcess p : all) {
                if (!system && p.memKb() == 0L) {
                    continue;
                }
                final String line = String.format(Locale.ROOT, "%5d %-11s %3d %3d %4d %5dM %5dM %-8s %s %6.2f%% %s",
                        p.pid(), clip(p.user(), 11), 1, 20 + p.nice(), p.nice(), p.memKb() / 1_024L,
                        p.memKb() / 1_024L, "select", "0:00", p.cpuPermille() / 10.0, command(p));
                ctx.out().line(clip(line, ctx.out().width()));
            }
        }
    }

    /** OpenRC's rc-status: the default runlevel's services. */
    static final class RcStatus implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.packageManager() == PackageManagerKind.EMERGE;
        }

        @Override public String name() {
            return "rc-status";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return RC_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(RC_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(RC_RUNLEVEL);
            for (final LiveProcess p : ctx.computer().liveProcesses()) {
                if (p.ppid() != 0 && !"init".equals(command(p))) {
                    row(ctx, command(p), RC_STARTED);
                }
            }
            // And the programs the player's scripts in /etc/init.d run, each by its service's own name.
            for (final ServiceReport own : ctx.computer().serviceReports()) {
                row(ctx, own.unit().name(), switch (own.run().state()) {
                    case ACTIVE, WAITING -> RC_STARTED;
                    case INACTIVE -> RC_STOPPED;
                    case FAILED -> RC_CRASHED;
                });
            }
        }

        private static void row(final CliContext ctx, final String name, final TextKey state) {
            ctx.out().line(" " + String.format(Locale.ROOT, "%-" + NAME_W + "s", name) + state.text().english());
        }
    }

}
