/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * What the Unix systems say about themselves: {@code uname}, {@code uptime} and {@code hostname}, which Frames has
 * too.
 *
 * <p>Moved here from PosixCommands, which keeps the lists that say which system gets which command. screenfetch,
 * which also runs at Frames' Command Prompt, is a command of its own, {@link ScreenfetchCommand}.
 */
final class PosixSystemCommands {

    private PosixSystemCommands() {
    }

    @TextHolder
    static final class Uname implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.system.uname.summary", "print system information");
        private static final TextKey EXTRA_OPERAND =
                TextKey.of("jsc.cli.system.uname.extra_operand", "extra operand '%s'");
        private static final TextKey INVALID_OPTION =
                TextKey.of("jsc.cli.system.uname.invalid_option", "invalid option -- '%s'");

        /** Every letter the tool takes: all of it, the kernel, the machine's name, the release, the architecture. */
        private static final String LETTERS = "asnrm";

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() { return "uname"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        /** Nothing but switches, written as the tool takes them, so there is nothing in it to translate. */
        @Override public Text usage() { return Text.literal("[-a|-s|-r|-m|-sr]"); }

        /*
         * The letters may come together or apart, as they always could: -sr is -s -r. What is printed is in
         * the order the tool has always printed it, whatever order it was asked in.
         */
        @Override public void run(final CliContext ctx) {
            final Platform platform = ctx.computer().platform();
            final int bits = ctx.computer().processorBits();
            final StringBuilder asked = new StringBuilder();
            for (int i = 0; i < ctx.argCount(); i++) {
                if (!ctx.arg(i).startsWith("-") || ctx.arg(i).length() < 2) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(), EXTRA_OPERAND.with(ctx.arg(i))));
                    return;
                }
                asked.append(ctx.arg(i).substring(1));
            }
            for (int i = 0; i < asked.length(); i++) {
                if (LETTERS.indexOf(asked.charAt(i)) < 0) {
                    ctx.out().error(CliTexts.SAID_BY.with(name(),
                            INVALID_OPTION.with(String.valueOf(asked.charAt(i)))));
                    return;
                }
            }
            // A system installed by hand runs the kernel its install built, and says so.
            final ICliComputer.SystemInfo system = ctx.computer().systemInfo();
            final String distro = system == null ? "" : system.distroId();
            if (asked.indexOf("a") >= 0) {
                ctx.out().line(KernelNames.everything(platform, ctx.computer().hostname(), bits,
                        ctx.computer().processorIsa(), distro, ctx.computer().processorDesign()));
                return;
            }
            // Asked nothing, it names the kernel, which is what -s alone says.
            final String wanted = asked.isEmpty() ? "s" : asked.toString();
            final List<String> said = new ArrayList<>();
            if (wanted.indexOf('s') >= 0) {
                said.add(KernelNames.name(platform));
            }
            if (wanted.indexOf('n') >= 0) {
                said.add(ctx.computer().hostname());
            }
            if (wanted.indexOf('r') >= 0) {
                said.add(KernelNames.release(platform, distro));
            }
            if (wanted.indexOf('m') >= 0) {
                said.add(KernelNames.architecture(platform, bits, ctx.computer().processorIsa(),
                        ctx.computer().processorDesign()));
            }
            ctx.out().line(String.join(" ", said));
        }
    }

    /**
     * The clock, how long the system has been up, who is on it and how busy it is, in one line. The load counts the
     * processors its processes keep busy, so it is read against how many the machine has.
     */
    @TextHolder
    static final class Uptime implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.system.uptime.summary",
                "how long this computer has been up, and how busy it is");
        /* The clock, how long it has been up, and the load. */
        private static final TextKey LINE = TextKey.of("jsc.cli.system.uptime.line",
                "%s up %s, 1 user, load average: %s");
        private static final TextKey MINUTES = TextKey.of("jsc.cli.system.uptime.minutes", "%s min");
        private static final TextKey ONE_DAY = TextKey.of("jsc.cli.system.uptime.one_day", "1 day, %s");
        private static final TextKey DAYS = TextKey.of("jsc.cli.system.uptime.days", "%s days, %s");
        private static final long TICKS_PER_MINUTE = 1_200L;
        private static final long MINUTES_PER_HOUR = 60L;
        private static final long HOURS_PER_DAY = 24L;
        private static final double PERMILLE = 1_000.0;

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override public String name() { return "uptime"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final ICliComputer.SystemInfo system = computer.systemInfo();
            final long minutes = system == null ? 0L : system.uptimeTicks() / TICKS_PER_MINUTE;
            int busy = 0;
            for (final LiveProcess process : computer.liveProcesses()) {
                busy += process.cpuPermille();
            }
            ctx.out().line(LINE.with(computer.worldTime(), lasting(minutes),
                    String.format(Locale.ROOT, "%.2f", busy / PERMILLE * computer.cores())));
        }

        /* So many minutes as the tool says them: in minutes under an hour, then as a clock, then with the days. */
        private static Text lasting(final long minutes) {
            final long hours = minutes / MINUTES_PER_HOUR;
            final Text clock = hours == 0L ? MINUTES.with(minutes)
                    : Text.literal(String.format(Locale.ROOT, "%d:%02d", hours % HOURS_PER_DAY,
                            minutes % MINUTES_PER_HOUR));
            final long days = hours / HOURS_PER_DAY;
            return days == 0L ? clock : days == 1L ? ONE_DAY.with(clock) : DAYS.with(days, clock);
        }
    }

    @TextHolder
    static final class Hostname implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.system.hostname.summary", "print or set this computer's hostname");
        private static final TextKey BAD = TextKey.of("jsc.cli.system.hostname.bad",
                "hostname: %s: a hostname is lower case letters, digits and hyphens, at most 63, no hyphen at an end");
        private static final TextKey FRAMES_SETS = TextKey.of("jsc.cli.system.hostname.frames",
                "sethostname: Use the System Control Panel to change the computer name.");
        // Every Unix has it, and so does every Frames edition, whose Command Prompt prints the computer's name with it.
        private static final Set<Platform> SYSTEMS = Stream.concat(CommandScope.UNIX_SYSTEMS.stream(),
                Stream.of(Platform.FRAMES)).collect(Collectors.toUnmodifiableSet());

        @Override public CommandScope scope() {
            return CommandScope.on(SYSTEMS);
        }

        @Override public String name() { return "hostname"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        /*
         * With no word it prints the hostname; on a Unix, {@code hostname NAME} sets it, as root does there. Frames'
         * hostname only prints: its computer is renamed in its own window, as the real one answers.
         */
        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().line(ctx.computer().hostname());
                return;
            }
            if (ctx.computer().platform() == Platform.FRAMES) {
                ctx.out().error(FRAMES_SETS);
                return;
            }
            final String name = ctx.arg(0).toLowerCase(Locale.ROOT);
            if (!Hostnames.valid(name) || !ctx.computer().setHostname(name)) {
                ctx.out().error(BAD.with(ctx.arg(0)));
            } else if (!ctx.computer().hostnameConflict().isEmpty()) {
                ctx.out().warn(ctx.computer().hostnameConflict());
            }
        }
    }
}
