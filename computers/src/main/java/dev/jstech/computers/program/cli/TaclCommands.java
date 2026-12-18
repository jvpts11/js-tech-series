/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * TACL's own words on NonStop OS (computers/docs/design/servers-and-racks.md): {@code STATUS}, which lists the
 * machine's processes as process pairs, the primary here and its backup in the partner, and with {@code PAIR} says
 * how the Neverstop pair stands and when one last took over from the other; and {@code PEEK}, a processor's figures.
 * TACL takes its words in any case, as the real one did.
 */
final class TaclCommands {

    private static final CommandScope TACL = CommandScope.on(Platform.NONSTOP);
    /* The priority every system process runs at, as TACL lists it. */
    private static final String PRIORITY = "150";
    /* The width a process's name takes in the list. */
    private static final int NAME_WIDTH = 8;
    private static final int FILE_LENGTH = 8;
    private static final double MB_A_GB = 1_024.0;
    /* How far the backups' numbers sit from their primaries' in the partner. */
    private static final int BACKUP_OFFSET = 24;

    private TaclCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Status(), new Peek());
    }

    /** The processes as pairs, or with PAIR the pair itself. */
    @TextHolder
    static final class Status implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tacl.status.summary",
                "list the processes as pairs, or with PAIR how the Neverstop pair stands");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.tacl.status.about",
                "Every process of NonStop OS runs twice: its primary on this server and its backup on the partner,"
                        + " which the primary checkpoints as it works. If this server goes down, each backup takes"
                        + " over where its primary stopped. STATUS * lists them; STATUS *, PROG $SYSTEM.SYSTEM.NAME"
                        + " lists one program's; STATUS PAIR says how the pair stands.");
        private static final TextKey HEADER = TextKey.of("jsc.cli.tacl.status.header",
                "Process        Pri  PFR  %WT  Userid    Program file");
        private static final TextKey NONE_RUNNING = TextKey.of("jsc.cli.tacl.status.none",
                "No process runs that program.");
        private static final TextKey ALONE = TextKey.of("jsc.cli.tacl.status.alone",
                "No second NS16200 in this rack: every process runs with no backup.");
        private static final TextKey NOT_NEVERSTOP = TextKey.of("jsc.cli.tacl.status.not_neverstop",
                "This machine is no NS16200, so it has no pair.");
        private static final TextKey IN_STEP = TextKey.of("jsc.cli.tacl.status.in_step",
                "NS16200 %sU and %sU: in step, last failover %s");
        private static final TextKey RUNNING_ALONE = TextKey.of("jsc.cli.tacl.status.running_alone",
                "NS16200 %sU and %sU: %sU is down; every process runs here as the primary, with no backup");
        private static final TextKey NO_FAILOVER = TextKey.of("jsc.cli.tacl.status.no_failover", "none");
        private static final TextKey FAILED = TextKey.of("jsc.cli.tacl.status.failed",
                "%s  The NS16200 at %sU went down. Its processes' backups took over.");
        private static final TextKey TOOK_OVER = TextKey.of("jsc.cli.tacl.status.took_over",
                "%s  Every process is primary at %sU; no transaction lost.");

        @Override public CommandScope scope() {
            return TACL;
        }

        @Override public String name() {
            return "status";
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
            return List.of("peek");
        }

        @Override public void run(final CliContext ctx) {
            final String said = String.join(" ", ctx.args()).toUpperCase(Locale.ROOT);
            final NeverstopFacts facts = ctx.computer().neverstop().orElse(null);
            if (said.startsWith("PAIR")) {
                pair(ctx, facts);
                return;
            }
            final int prog = said.indexOf("PROG");
            final String wanted = prog < 0 ? "" : programOf(said.substring(prog + "PROG".length()).trim());
            final boolean backed = facts != null && facts.state() == NeverstopFacts.State.IN_STEP;
            ctx.out().styled(HEADER.text(), CliStyle.HEADER);
            int shown = 0;
            for (final ICliComputer.SigmaProcess process : ctx.computer().systemProcesses()) {
                final String file = fileOf(process.name());
                if (!wanted.isEmpty() && !file.equals(wanted)) {
                    continue;
                }
                ctx.out().line(row(process, 0, process.id(), "P", file));
                if (backed) {
                    ctx.out().line(row(process, 1, process.id() + BACKUP_OFFSET, "B", file));
                }
                shown++;
            }
            if (shown == 0 && !wanted.isEmpty()) {
                ctx.out().line(NONE_RUNNING);
            }
            if (facts != null && !backed) {
                ctx.out().styled(ALONE.text(), CliStyle.WARN);
            }
        }

        /* How the pair stands, then the last failover's two lines when there has been one. */
        private static void pair(final CliContext ctx, final NeverstopFacts facts) {
            if (facts == null) {
                ctx.out().error(NOT_NEVERSTOP);
                return;
            }
            if (facts.partnerU() == 0) {
                ctx.out().styled(ALONE.text(), CliStyle.WARN);
                return;
            }
            if (facts.state() == NeverstopFacts.State.IN_STEP) {
                ctx.out().ok(IN_STEP.with(facts.selfU(), facts.partnerU(),
                        facts.failedOver() ? facts.failoverTime() : NO_FAILOVER.text()));
            } else {
                ctx.out().styled(RUNNING_ALONE.with(facts.selfU(), facts.partnerU(), facts.partnerU()),
                        CliStyle.WARN);
            }
            if (facts.failedOver()) {
                final int survivor = facts.downU() == facts.selfU() ? facts.partnerU() : facts.selfU();
                ctx.out().error(FAILED.with(facts.failoverTime(), facts.downU()));
                ctx.out().ok(TOOK_OVER.with(facts.failoverTime(), survivor));
            }
        }

        /* One process as TACL lists it: its name, its processor and number, priority, P or B, and its program. */
        private static String row(final ICliComputer.SigmaProcess process, final int cpu, final int pid,
                                  final String role, final String file) {
            final String name = "$" + upperShort(process.name(), NAME_WIDTH - 1);
            return padded(name, NAME_WIDTH) + cpu + "," + pid + "  " + PRIORITY + "  " + role
                    + "    001  255,255   $SYSTEM.SYSTEM." + file;
        }

        /* The program file a STATUS asks for: the last part of $SYSTEM.SYSTEM.NAME, in capitals. */
        private static String programOf(final String typed) {
            final String bare = typed.startsWith(",") ? typed.substring(1).trim() : typed;
            final int dot = bare.lastIndexOf('.');
            return (dot < 0 ? bare : bare.substring(dot + 1)).trim();
        }

        private static String fileOf(final String name) {
            return upperShort(name, FILE_LENGTH);
        }
    }

    /** A processor's figures: how busy it is, its memory, and the checkpoints it has sent its partner. */
    @TextHolder
    static final class Peek implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.tacl.peek.summary",
                "a processor's figures: how busy, its memory, its checkpoints");
        private static final TextKey LINE = TextKey.of("jsc.cli.tacl.peek.line",
                "CPU %s  busy %s%%   memory %s of %s GB   checkpoints sent %s");

        @Override public CommandScope scope() {
            return TACL;
        }

        @Override public String name() {
            return "peek";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<String> seeAlso() {
            return List.of("status");
        }

        @Override public void run(final CliContext ctx) {
            int permille = 0;
            for (final LiveProcess process : ctx.computer().liveProcesses()) {
                permille += process.cpuPermille();
            }
            final ICliComputer.MemoryUse memory = ctx.computer().memory();
            final long checkpoints = ctx.computer().neverstop().map(NeverstopFacts::checkpoints).orElse(0L);
            ctx.out().line(LINE.with(cpuAsked(ctx.args()), Math.min(100, permille / 10),
                    String.format(Locale.ROOT, "%.1f", memory.usedMb() / MB_A_GB),
                    String.format(Locale.ROOT, "%.0f", memory.totalMb() / MB_A_GB),
                    String.format(Locale.ROOT, "%,d", checkpoints)));
        }

        /* The processor PEEK / CPU n names, 0 when it names none. */
        private static String cpuAsked(final List<String> args) {
            for (int at = 0; at < args.size(); at++) {
                if ("CPU".equalsIgnoreCase(args.get(at)) && at + 1 < args.size()) {
                    return args.get(at + 1).replaceAll("[^0-9]", "");
                }
            }
            return "0";
        }
    }

    /* A name cut to {@code most} characters, in capitals, with what TACL cannot take dropped. */
    private static String upperShort(final String name, final int most) {
        final String letters = name.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
        return letters.length() <= most ? letters : letters.substring(0, most);
    }

    private static String padded(final String text, final int width) {
        return text.length() >= width ? text + " " : text + " ".repeat(width - text.length());
    }
}
