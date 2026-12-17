/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.ToLongFunction;

/**
 * DTrace on Solarix 10 and later and on FreeBSD (computers/docs/design/operating-systems.md): a probe description
 * names what to count, and the aggregation by program comes back at once, as when the trace is stopped. The probes
 * read what each running process is doing now: its system calls, its disk reads and writes, its network traffic, its
 * share of the processors. Chime draws the same figures live.
 */
@TextHolder
final class DtraceCommands {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dtrace.summary",
            "count what each program does: calls, disk, network, processor time");
    private static final TextKey USAGE = TextKey.of("jsc.cli.dtrace.usage", "-n '<probe> { @[execname] = count(); }'"
            + " | -l");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dtrace.about",
            "Probes: syscall:::entry counts system calls, io:::start the disk's reads and writes in kilobytes,"
                    + " ip:::send the network's traffic in kilobits, profile-997 the processor's samples. The counts"
                    + " come back by program, the busiest last.");
    private static final TextKey MATCHED = TextKey.of("jsc.cli.dtrace.matched",
            "dtrace: description '%s' matched %s probes");
    private static final TextKey UNKNOWN = TextKey.of("jsc.cli.dtrace.unknown",
            "dtrace: invalid probe specifier %s: probe description %s does not match any probes");
    private static final TextKey LISTED = TextKey.of("jsc.cli.dtrace.listed",
            "%s probes across the syscall, io, ip and profile providers");
    private static final TextKey NEEDS_USAGE = TextKey.of("jsc.cli.dtrace.needs_usage", "usage: dtrace %s");
    private static final TextKey EXAMPLE = TextKey.of("jsc.cli.dtrace.example",
            "counts the system calls of each program");
    /* Each provider: how many probes it matches, and what it counts of a process. */
    private static final Map<String, Probe> PROBES = new LinkedHashMap<>();
    private static final int CALLS_PER_PERMILLE = 150;

    static {
        PROBES.put("syscall", new Probe(234, DtraceCommands::calls));
        PROBES.put("io", new Probe(6, p -> p.diskKbps()));
        PROBES.put("ip", new Probe(8, p -> p.netKbps()));
        PROBES.put("tcp", new Probe(14, p -> p.netKbps()));
        PROBES.put("profile", new Probe(1, p -> p.cpuPermille()));
    }

    private DtraceCommands() {
    }

    /** The command. */
    static List<ICliCommand> all() {
        return List.of(new Dtrace());
    }

    /** The system calls a process makes in a second, from how busy it is and what it moves. */
    static long calls(final LiveProcess process) {
        return (long) process.cpuPermille() * CALLS_PER_PERMILLE + process.diskKbps() * 2L + process.netKbps();
    }

    /** dtrace -n, -l. */
    static final class Dtrace implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX, Platform.FREEBSD);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && (computer.platform() != Platform.SOLARIX
                    || SolarixFamily.zonesAndDtrace(computer.osEdition()));
        }

        @Override public String name() {
            return "dtrace";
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
            return List.of(ABOUT.text());
        }

        @Override public List<Example> examples() {
            return List.of(new Example("dtrace -n 'syscall:::entry { @[execname] = count(); }'", EXAMPLE.text()));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            if (args.contains("-l")) {
                int total = 0;
                for (final Probe probe : PROBES.values()) {
                    total += probe.matches();
                }
                ctx.out().line(LISTED.with(total));
                return;
            }
            final int at = args.indexOf("-n");
            if (at < 0 || at + 1 >= args.size()) {
                ctx.out().error(NEEDS_USAGE.with(USAGE.text()));
                return;
            }
            final String program = String.join(" ", args.subList(at + 1, args.size())).replace("'", "");
            final String description = program.contains("{") ? program.substring(0, program.indexOf('{')).trim()
                    : program.trim();
            final String provider = description.contains(":")
                    ? description.substring(0, description.indexOf(':')).toLowerCase(Locale.ROOT) : description;
            final Probe probe = PROBES.get(provider.startsWith("profile") ? "profile" : provider);
            if (probe == null) {
                ctx.out().error(UNKNOWN.with(description, description));
                return;
            }
            ctx.out().line(MATCHED.with(description + " ", probe.matches()));
            ctx.out().line("^C");
            ctx.out().line("");
            final Map<String, Long> counts = new LinkedHashMap<>();
            for (final LiveProcess p : ctx.computer().liveProcesses()) {
                final long n = probe.count().applyAsLong(p);
                if (n > 0) {
                    counts.merge(ProcessToolCommands.command(p), n, Long::sum);
                }
            }
            final List<Map.Entry<String, Long>> rows = new ArrayList<>(counts.entrySet());
            rows.sort(Comparator.comparingLong(Map.Entry::getValue));
            for (final Map.Entry<String, Long> row : rows) {
                ctx.out().line(String.format(Locale.ROOT, "  %-28s %12d", row.getKey(), row.getValue()));
            }
        }
    }

    /* A provider: the probes it matches, and what it counts of a process in a second. */
    private record Probe(int matches, ToLongFunction<LiveProcess> count) {
    }
}
