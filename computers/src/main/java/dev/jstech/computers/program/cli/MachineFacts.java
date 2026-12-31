/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * The small answers a machine gives about itself, said once and worn by every family.
 *
 * <p>What is running, how to stop one of them, and where a command came from are one question each however
 * they are asked. Three shells ask them here under three sets of words, so the answers live apart from any
 * one shell's verbs: {@code ps} and {@code tasklist} and {@code tasklist} again on the appliance are three
 * faces over the list below, never three listings that drift apart.
 */
@TextHolder
final class MachineFacts {

    /** Which column of a process listing the names stand in, after the numbers. */
    private static final int NAME_COLUMN = 1;
    /** Where a Unix keeps every command and every program's file. */
    private static final String UNIX_COMMANDS = "/usr/bin/";

    private static final TextKey NO_TASKS = TextKey.of("jsc.cli.facts.no_tasks", "No tasks are running.");
    private static final TextKey NO_PROCESSES = TextKey.of("jsc.cli.facts.no_processes", "no processes");
    private static final TextKey NOTHING_RUNNING = TextKey.of("jsc.cli.facts.nothing_running", "nothing is running");

    /* The heads of a process listing's columns. */
    private static final TextKey PID = TextKey.of("jsc.cli.facts.col.pid", "PID");
    private static final TextKey NAME = TextKey.of("jsc.cli.facts.col.name", "NAME");
    private static final TextKey FILE = TextKey.of("jsc.cli.facts.col.file", "FILE");
    private static final TextKey STATE = TextKey.of("jsc.cli.facts.col.state", "STATE");
    private static final TextKey MEM = TextKey.of("jsc.cli.facts.col.mem", "MEM");

    private static final TextKey BAD_TASK = TextKey.of("jsc.cli.facts.bad_task", "/PID takes the number of a task");
    /* The extension taskkill names a program's image with, and Megashell leaves out. */
    private static final String EXE = ".exe";
    private static final TextKey NO_SUCH_IMAGE = TextKey.of("jsc.cli.facts.no_such_image",
            "ERROR: The process \"%s\" not found.");
    private static final TextKey BAD_PID = TextKey.of("jsc.cli.facts.bad_pid", "not a process id");
    private static final TextKey BAD_THING =
            TextKey.of("jsc.cli.facts.bad_thing", "say the number of the thing to stop");

    private static final TextKey NOT_FOUND_DOS =
            TextKey.of("jsc.cli.facts.not_found_dos", "INFO: Could not find \"%s\".");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.facts.not_found", "%s not found");
    private static final TextKey NO_SUCH_COMMAND =
            TextKey.of("jsc.cli.facts.no_such_command", "this machine has no command called %s");
    private static final TextKey THE_SYSTEM = TextKey.of("jsc.cli.facts.the_system", "the system");

    private MachineFacts() {
    }

    /** The processes a machine is running, with what each is holding. */
    static void printProcesses(final CliContext ctx, final ShellFamily family) {
        /*
         * A Unix lists what the system runs of its own first, its init and its services, then the programs; Frames
         * lists its System process and its services the same way. MC-DOS runs nothing of its own to list.
         */
        final List<ICliComputer.SigmaProcess> running = new ArrayList<>();
        if (family != ShellFamily.NET) {
            running.addAll(ctx.computer().systemProcesses());
        }
        running.addAll(ctx.computer().sigmaProcesses());
        if (running.isEmpty()) {
            ctx.out().dim(switch (family) {
                case DOS -> NO_TASKS;
                case POSIX -> NO_PROCESSES;
                case NET -> NOTHING_RUNNING;
            });
            return;
        }
        /*
         * The file as well as the name: a program that gave itself no name is listed under the runtime that
         * runs it, and then the file is the only thing telling two of them apart. The heads are laid out once they
         * are in the reader's language, so a longer word still leaves the next column where it was.
         */
        /*
         * Each column is as wide as what it holds, with room after it: with widths fixed ahead, a name exactly as
         * long as its column ran into the file after it. A narrow glass takes its room from the widest of them.
         */
        final CliTable table = CliTable.of(false, false, false, false, true).row(PID.text().english(),
                NAME.text().english(), FILE.text().english(), STATE.text().english(), MEM.text().english());
        for (final ICliComputer.SigmaProcess one : running) {
            table.row(String.valueOf(one.id()), one.name(), one.file(), one.state(),
                    RamLedger.heldLabel(one.heldBytes()));
        }
        final int width = ctx.out().width();
        final int[] at = table.starts(width);
        ctx.out().line(CliLine.of(new CliSpan(PID.text(), CliStyle.HEADER), CliSpan.pad(at[NAME_COLUMN]),
                new CliSpan(NAME.text(), CliStyle.HEADER), CliSpan.pad(at[NAME_COLUMN + 1]),
                new CliSpan(FILE.text(), CliStyle.HEADER), CliSpan.pad(at[NAME_COLUMN + 2]),
                new CliSpan(STATE.text(), CliStyle.HEADER),
                new CliSpan(Text.EMPTY, CliStyle.PLAIN, new CliSpan.Fill(at[at.length - 1], true, true)),
                new CliSpan(MEM.text(), CliStyle.HEADER)));
        // The first line is the heads in English, which gave the columns their room and is drawn in colour above.
        final List<String> lines = table.lines(width);
        for (final String line : lines.subList(1, lines.size())) {
            ctx.out().line(line);
        }
    }

    /** Stops the process of that number, in whichever family's words. */
    static void stopProcess(final CliContext ctx, final String number, final ShellFamily family) {
        final int id = whole(number);
        if (id <= 0) {
            ctx.out().error(switch (family) {
                case DOS -> CliTexts.SAID_BY.with("taskkill", BAD_TASK);
                case POSIX -> CliTexts.SAID_BY.with("kill", BAD_PID);
                case NET -> CliTexts.SAID_BY.with("end", BAD_THING);
            });
            return;
        }
        // On Frames the system's own processes answer to taskkill as well: ending its System process brings it down.
        final ICliComputer.OpResult result = family == ShellFamily.DOS
                ? ctx.computer().signal(id, Signals.TERM, "taskkill /pid " + id) : ctx.computer().stopSigma(id);
        if (!result.message().english().isEmpty()) {
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    /**
     * Stops every process running from the program {@code image}, with its extension or without, as taskkill's /IM
     * and Megashell's Stop-Process -Name do: the programs, the windows' and the system's own.
     */
    static void stopNamed(final CliContext ctx, final String image) {
        final Set<Integer> ids = new LinkedHashSet<>();
        final List<ICliComputer.SigmaProcess> listed = new ArrayList<>(ctx.computer().sigmaProcesses());
        listed.addAll(ctx.computer().systemProcesses());
        for (final ICliComputer.SigmaProcess one : listed) {
            if (called(one.name(), image) || called(one.file(), image)) {
                ids.add(one.id());
            }
        }
        for (final LiveProcess one : ctx.computer().liveProcesses()) {
            if (called(one.image(), image)) {
                ids.add(one.pid());
            }
        }
        if (ids.isEmpty()) {
            ctx.out().error(NO_SUCH_IMAGE.with(image));
            return;
        }
        for (final int id : ids) {
            stopProcess(ctx, String.valueOf(id), ShellFamily.DOS);
        }
    }

    /* Whether the program at {@code path} is the one {@code image} names, its folder and extension aside. */
    private static boolean called(final String path, final String image) {
        return !image.isBlank() && stem(path).equalsIgnoreCase(stem(image));
    }

    /* A program's name without its folder and without .exe. */
    private static String stem(final String path) {
        final String leaf = path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
        return leaf.toLowerCase(Locale.ROOT).endsWith(EXE) ? leaf.substring(0, leaf.length() - EXE.length()) : leaf;
    }

    /**
     * Sends {@code signal} to the process of that number from a Unix prompt, as {@code typed} asked: the system's own
     * processes answer to it as well as the programs.
     */
    static void signalProcess(final CliContext ctx, final String number, final int signal, final String typed) {
        final int id = whole(number);
        if (id <= 0) {
            ctx.out().error(CliTexts.SAID_BY.with("kill", BAD_PID));
            return;
        }
        final ICliComputer.OpResult result = ctx.computer().signal(id, signal, typed);
        if (!result.message().english().isEmpty()) {
            ctx.out().styled(result.message(), result.ok() ? CliStyle.OK : CliStyle.ERROR);
        }
    }

    /** Where a command lives, which for a machine like this is which package put it there. */
    static void whereIs(final CliContext ctx, final String name, final ShellFamily family) {
        final ICliCommand found = ctx.shell().find(name, ctx.computer());
        if (family == ShellFamily.POSIX && (found != null && found.available(ctx.computer())
                || ctx.computer().programs().stream().anyMatch(program -> program.name().equalsIgnoreCase(name)))) {
            // On a Unix a command and an installed program are the same thing, a file in one folder, and which says it.
            ctx.out().line(Text.literal(UNIX_COMMANDS + (found == null ? name.toLowerCase(Locale.ROOT)
                    : found.name())));
            return;
        }
        if (found == null || !found.available(ctx.computer())) {
            ctx.out().error(switch (family) {
                case DOS -> NOT_FOUND_DOS.with(name);
                case POSIX -> NOT_FOUND.with(name);
                case NET -> NO_SUCH_COMMAND.with(name);
            });
            return;
        }
        final Text path = found.scope().fromAPackage()
                ? Text.literal(found.scope().packageId()) : THE_SYSTEM.text();
        ctx.out().row(Text.literal(found.name()), path);
    }

    /**
     * A number typed at a prompt, or {@code -1} when it was not one.
     *
     * <p>The per cent sign goes because one family writes a job as {@code %1} and means the number after it.
     */
    static int whole(final String text) {
        try {
            return Integer.parseInt(text.trim().replace("%", ""));
        } catch (final NumberFormatException notANumber) {
            return -1;
        }
    }
}
