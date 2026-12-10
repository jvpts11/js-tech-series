/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * What the Unix systems say about themselves: {@code uname} and {@code hostname}, which Frames has too.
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
                        ctx.computer().processorIsa(), distro));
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
                said.add(KernelNames.architecture(platform, bits, ctx.computer().processorIsa()));
            }
            ctx.out().line(String.join(" ", said));
        }
    }

    @TextHolder
    static final class Hostname implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.system.hostname.summary", "print this computer's host name");
        // Every Unix has it, and so does every Frames edition, whose Command Prompt prints the computer's name with it.
        private static final Set<Platform> SYSTEMS = Stream.concat(CommandScope.UNIX_SYSTEMS.stream(),
                Stream.of(Platform.FRAMES)).collect(Collectors.toUnmodifiableSet());

        @Override public CommandScope scope() {
            return CommandScope.on(SYSTEMS);
        }

        @Override public String name() { return "hostname"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            ctx.out().line(ctx.computer().hostname());
        }
    }
}
