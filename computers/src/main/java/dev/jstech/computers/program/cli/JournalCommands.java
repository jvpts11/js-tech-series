/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalLines;
import dev.jstech.computers.os.journal.JournalMark;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * What a system of the Unix kind reads the machine's journal with, which is kept from one start to the next: systemd's
 * {@code journalctl}, and {@code last}, which every one of them has.
 */
final class JournalCommands {

    private JournalCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Journalctl(), new Last());
    }

    /** {@code journalctl}: everything the system wrote down, of every run or of the one asked for. */
    @TextHolder
    static final class Journalctl implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.journal.journalctl.summary",
                "read what the system wrote down, from this start and the ones before it");
        private static final TextKey USAGE = TextKey.of("jsc.cli.journal.journalctl.usage",
                "[-b [-N]] [-u unit] [-k] [-n N] [-p err|warning|info] [-r] [--list-boots]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.journal.journalctl.about", "Prints the system's"
                + " journal: each start and how the run ended, the services, the programs installed and who came in"
                + " over ssh. It is kept when the computer goes off, so it is where to look for why one went dark."
                + " -b shows this start and -b -1 the one before, --list-boots lists them, -u keeps one service's"
                + " lines, -k the kernel's, -p err only what went wrong, -n the last lines and -r the latest first.");
        private static final TextKey LAST_RUN = TextKey.of("jsc.cli.journal.journalctl.last_run",
                "how the run before this one ended");
        private static final TextKey WRONG = TextKey.of("jsc.cli.journal.journalctl.wrong", "only what went wrong");
        private static final TextKey BOOT_MARK = TextKey.of("jsc.cli.journal.journalctl.boot_mark", "-- Boot %s --");
        private static final TextKey NONE = TextKey.of("jsc.cli.journal.journalctl.none", "-- No entries --");
        private static final TextKey NO_BOOT = TextKey.of("jsc.cli.journal.journalctl.no_boot",
                "Data from the specified boot (%s) is not available: No such boot ID in journal");
        private static final TextKey UNKNOWN = TextKey.of("jsc.cli.journal.journalctl.unknown",
                "unrecognized option '%s'");
        private static final TextKey BAD_LEVEL = TextKey.of("jsc.cli.journal.journalctl.bad_level",
                "Unknown log level %s");
        private static final TextKey FIRST = TextKey.of("jsc.cli.journal.journalctl.first", "FIRST ENTRY");
        private static final TextKey LATEST = TextKey.of("jsc.cli.journal.journalctl.latest", "LAST ENTRY");
        private static final String UNIT_SUFFIX = ".service";
        /* What the options say about paging and colour, which a terminal here has nothing to do for. */
        private static final List<String> PASSED = List.of("--no-pager", "-x", "-q", "-a", "-e", "--all", "--quiet",
                "--pager-end", "--catalog", "-xe", "-xeu", "-ex");
        /* The levels by their names and their numbers, and the least of ours each one takes in. */
        private static final Map<String, EventLevel> LEVELS = Map.ofEntries(Map.entry("emerg", EventLevel.ERROR),
                Map.entry("alert", EventLevel.ERROR), Map.entry("crit", EventLevel.ERROR),
                Map.entry("err", EventLevel.ERROR), Map.entry("warning", EventLevel.WARN),
                Map.entry("notice", EventLevel.INFO), Map.entry("info", EventLevel.INFO),
                Map.entry("debug", EventLevel.INFO), Map.entry("0", EventLevel.ERROR),
                Map.entry("1", EventLevel.ERROR), Map.entry("2", EventLevel.ERROR),
                Map.entry("3", EventLevel.ERROR), Map.entry("4", EventLevel.WARN), Map.entry("5", EventLevel.INFO),
                Map.entry("6", EventLevel.INFO), Map.entry("7", EventLevel.INFO));

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /** Not on Gentoo, which comes up under OpenRC and keeps its log in a file. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer)
                    && !SystemProcesses.openRc(computer.platform(), computer.packageManager());
        }

        @Override public boolean onSystem(final OsDef os) {
            return !SystemProcesses.openRc(os.platform(), os.packageManager());
        }

        @Override public String name() { return "journalctl"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<Example> examples() {
            return List.of(new Example("journalctl -b -1 -n 20", LAST_RUN), new Example("journalctl -p err", WRONG));
        }

        @Override public List<String> seeAlso() { return List.of("systemctl", "dmesg", "last"); }

        @Override public void run(final CliContext ctx) {
            final Asked asked = asked(ctx);
            if (asked == null) {
                return;
            }
            final List<JournalLines.Run> runs = JournalLines.runs(ctx.computer().journal());
            if (asked.boots()) {
                boots(ctx, runs);
                return;
            }
            final List<JournalLines.Run> read = new ArrayList<>(runs);
            if (asked.boot() != null) {
                final int at = asked.boot() > 0 ? asked.boot() - 1 : runs.size() - 1 + asked.boot();
                if (at < 0 || at >= runs.size()) {
                    ctx.out().error(NO_BOOT.with(asked.boot()));
                    return;
                }
                read.retainAll(List.of(runs.get(at)));
            }
            final boolean now = !runs.isEmpty() && read.contains(runs.getLast());
            final List<Text> lines = new ArrayList<>();
            int before = 0;
            for (final JournalLines.Run run : read) {
                final List<Text> said = run.entries().stream().filter(asked::takes)
                        .map(entry -> JournalLines.line(entry, ctx.computer().hostname(), true)).toList();
                if (!said.isEmpty() && before != 0) {
                    lines.add(BOOT_MARK.with(run.boot()));
                }
                before = said.isEmpty() ? before : run.boot();
                lines.addAll(said);
            }
            if (asked.kernel() && now && asked.least() == EventLevel.INFO) {
                // What the kernel said as it came up is only known of the run it is in.
                ctx.computer().kernelLog().forEach(line -> lines.add(Text.literal(line)));
            }
            if (lines.isEmpty()) {
                ctx.out().line(NONE);
                return;
            }
            final List<Text> shown = new ArrayList<>(lines.subList(Math.max(0, lines.size() - asked.lines()),
                    lines.size()));
            if (asked.latestFirst()) {
                Collections.reverse(shown);
            }
            shown.forEach(ctx.out()::line);
        }

        /* The runs there are, the one under way numbered 0 and those before it backwards from there. */
        private static void boots(final CliContext ctx, final List<JournalLines.Run> runs) {
            final CliTable table = CliTable.of(true, false, false);
            table.row("IDX", FIRST.text().english(), LATEST.text().english());
            for (int i = 0; i < runs.size(); i++) {
                table.row(String.valueOf(i - runs.size() + 1), JournalLines.when(runs.get(i).first()).english(),
                        JournalLines.when(runs.get(i).last()).english());
            }
            table.lines(ctx.out().width()).forEach(line -> ctx.out().line(Text.literal(line)));
        }

        /* What the options ask for, or null after saying what was wrong with them. */
        @Nullable
        private Asked asked(final CliContext ctx) {
            Asked asked = new Asked(false, null, "", false, Integer.MAX_VALUE, false, EventLevel.INFO);
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                final String value = word.startsWith("--") && word.indexOf('=') > 0
                        ? word.substring(word.indexOf('=') + 1) : ctx.arg(i + 1);
                final String option = word.startsWith("--") && word.indexOf('=') > 0
                        ? word.substring(0, word.indexOf('=')) : word;
                final int took = option.equals(word) ? 1 : 0;
                switch (option) {
                    case "--list-boots" -> asked = asked.ofBoots();
                    case "-k", "--dmesg" -> asked = asked.ofKernel();
                    case "-r", "--reverse" -> asked = asked.ofLatestFirst();
                    case "-b", "--boot" -> {
                        final boolean named = value.matches("-?\\d{1,4}");
                        asked = asked.ofBoot(named ? Integer.parseInt(value) : 0);
                        i += named ? took : 0;
                    }
                    case "-n", "--lines" -> {
                        final boolean named = value.matches("\\d{1,6}");
                        asked = asked.ofLines(named ? Integer.parseInt(value) : 10);
                        i += named ? took : 0;
                    }
                    case "-u", "--unit", "-xeu" -> {
                        asked = asked.ofUnit(value.endsWith(UNIT_SUFFIX)
                                ? value.substring(0, value.length() - UNIT_SUFFIX.length()) : value);
                        i += took;
                    }
                    case "-p", "--priority" -> {
                        final EventLevel least = LEVELS.get(value);
                        if (least == null) {
                            ctx.out().error(BAD_LEVEL.with(value));
                            return null;
                        }
                        asked = asked.ofLeast(least);
                        i += took;
                    }
                    default -> {
                        if (!PASSED.contains(option)) {
                            ctx.out().error(CliTexts.SAID_BY.with(name(), UNKNOWN.with(word)));
                            return null;
                        }
                    }
                }
            }
            return asked;
        }

        /**
         * What a line asks of the journal.
         *
         * @param boots       whether it is the list of runs
         * @param boot        the run, 0 the one under way and -1 the one before it, or null for all of them
         * @param unit        the service whose lines alone are kept, or empty
         * @param kernel      whether only the kernel's are
         * @param lines       the most lines shown, the latest
         * @param latestFirst whether the latest comes first
         * @param least       the least a line has to matter
         */
        private record Asked(boolean boots, @Nullable Integer boot, String unit, boolean kernel, int lines,
                             boolean latestFirst, EventLevel least) {

            boolean takes(final JournalEntry entry) {
                return entry.level().id() >= this.least.id()
                        && (this.unit.isEmpty() || this.unit.equalsIgnoreCase(entry.tag()))
                        && (!this.kernel || entry.source() == JournalSource.KERNEL);
            }

            Asked ofBoots() {
                return new Asked(true, this.boot, this.unit, this.kernel, this.lines, this.latestFirst, this.least);
            }

            Asked ofBoot(final int which) {
                return new Asked(this.boots, which, this.unit, this.kernel, this.lines, this.latestFirst, this.least);
            }

            Asked ofUnit(final String name) {
                return new Asked(this.boots, this.boot, name, this.kernel, this.lines, this.latestFirst, this.least);
            }

            /* The kernel's lines are those of this run unless another is named, as dmesg's are. */
            Asked ofKernel() {
                return new Asked(this.boots, this.boot == null ? Integer.valueOf(0) : this.boot, this.unit, true,
                        this.lines, this.latestFirst, this.least);
            }

            Asked ofLines(final int most) {
                return new Asked(this.boots, this.boot, this.unit, this.kernel, most, this.latestFirst, this.least);
            }

            Asked ofLatestFirst() {
                return new Asked(this.boots, this.boot, this.unit, this.kernel, this.lines, true, this.least);
            }

            Asked ofLeast(final EventLevel level) {
                return new Asked(this.boots, this.boot, this.unit, this.kernel, this.lines, this.latestFirst, level);
            }
        }
    }

    /** {@code last}: the runs of the computer and the sessions opened on it over the network, the latest first. */
    @TextHolder
    static final class Last implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.journal.last.summary",
                "list when this computer was up, and who came in over the network");
        private static final TextKey USAGE = TextKey.of("jsc.cli.journal.last.usage", "[-n N] [-x] [reboot | player]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.journal.last.about", "Lists the starts of this"
                + " computer and the sessions opened on it, the latest first. A run that ended with nobody having shut"
                + " the system down says crash. -x adds the shutdowns, -n keeps the latest lines, and reboot or player"
                + " only the lines of that one.");
        private static final TextKey SPAN = TextKey.of("jsc.cli.journal.last.span", "%s - %s");
        private static final TextKey STILL = TextKey.of("jsc.cli.journal.last.still", "%s   still running");
        private static final TextKey CRASH = TextKey.of("jsc.cli.journal.last.crash", "crash");
        private static final TextKey DOWN = TextKey.of("jsc.cli.journal.last.down", "down %s");
        private static final TextKey ROW = TextKey.of("jsc.cli.journal.last.row", "%s%s");
        private static final TextKey BEGINS = TextKey.of("jsc.cli.journal.last.begins", "wtmp begins %s");
        private static final String REBOOT = "reboot";
        private static final String SHUTDOWN = "shutdown";
        private static final String PLAYER = "player";
        private static final int WHO_W = 9;
        private static final int LINE_W = 13;

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() { return "last"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<String> seeAlso() { return List.of("uptime", "dmesg"); }

        @Override public void run(final CliContext ctx) {
            int most = Integer.MAX_VALUE;
            boolean shutdowns = false;
            String only = "";
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                final String count = word.equals("-n") ? ctx.arg(++i) : word.startsWith("-") ? word.substring(1) : "";
                if (count.matches("\\d{1,6}")) {
                    most = Integer.parseInt(count);
                } else if (word.equals("-x")) {
                    shutdowns = true;
                } else if (!word.startsWith("-")) {
                    only = word;
                } else {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                    return;
                }
            }
            final List<JournalLines.Run> runs = JournalLines.runs(ctx.computer().journal());
            final List<Text> lines = new ArrayList<>();
            for (int i = runs.size() - 1; i >= 0; i--) {
                run(lines, runs.get(i), i == runs.size() - 1, shutdowns, who(only));
            }
            lines.stream().limit(most).forEach(ctx.out()::line);
            if (!runs.isEmpty()) {
                ctx.out().blank();
                ctx.out().line(BEGINS.with(JournalLines.when(runs.getFirst().first())));
            }
        }

        private static Predicate<String> who(final String only) {
            return name -> only.isEmpty() || only.equals(name);
        }

        /* The lines of one run, the latest first: its end, who came in, and its start. */
        private static void run(final List<Text> lines, final JournalLines.Run run, final boolean latest,
                                final boolean shutdowns, final Predicate<String> kept) {
            final JournalEntry end = run.end();
            final boolean down = end != null && end.mark() == JournalMark.DOWN;
            if (down && shutdowns && kept.test(SHUTDOWN)) {
                lines.add(row(SHUTDOWN, "system down", JournalLines.when(end)));
            }
            for (int i = run.entries().size() - 1; i >= 0; i--) {
                final JournalEntry entry = run.entries().get(i);
                if (entry.source() == JournalSource.LOGIN && kept.test(PLAYER)) {
                    lines.add(row(PLAYER, "ssh", JournalLines.when(entry)));
                }
            }
            if (kept.test(REBOOT)) {
                final Text began = JournalLines.when(run.first());
                lines.add(row(REBOOT, "system boot", latest && end == null ? STILL.with(began)
                        : SPAN.with(began, down ? DOWN.with(end.clock()) : CRASH.text())));
            }
        }

        private static Text row(final String who, final String line, final Text when) {
            return ROW.with(CliText.pad(who, WHO_W) + CliText.pad(line, LINE_W), when);
        }
    }
}
