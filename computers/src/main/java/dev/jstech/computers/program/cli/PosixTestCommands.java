/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * The Unix commands that print nothing and only say yes or no, for {@code &&} and {@code ||} to go by: {@code true},
 * {@code false}, and {@code test}, which is also written {@code [ ]}.
 */
@TextHolder
final class PosixTestCommands {

    private PosixTestCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Always("true", 0), new Always("false", 1), new Test("test"), new Test("["));
    }

    @TextHolder
    private record Always(String name, int status) implements ICliCommand {

        private static final TextKey WORKS = TextKey.of("jsc.cli.posix.true.summary", "do nothing, and work");
        private static final TextKey FAILS = TextKey.of("jsc.cli.posix.false.summary", "do nothing, and fail");

        @Override
        public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS);
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override
        public Text summary() {
            return (this.status == 0 ? WORKS : FAILS).text();
        }

        @Override
        public void run(final CliContext ctx) {
            ctx.out().fail(this.status);
        }
    }

    @TextHolder
    private record Test(String name) implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.posix.test.summary",
                "say whether a file is there, or how two words or numbers compare");
        private static final TextKey USAGE = TextKey.of("jsc.cli.posix.test.usage",
                "[!] -e|-f|-d|-s <file> | -z|-n <word> | <word> = <word> | <number> -lt <number>");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.posix.test.about", "Prints nothing: it works or fails,"
                + " which && and || go by. -e is for anything there, -f for a file, -d for a directory, -s for a file"
                + " with something in it, -z for an empty word and -n for one that is not. Words compare with = and"
                + " !=, numbers with -eq, -ne, -lt, -le, -gt and -ge, and ! before it all turns the answer round.");
        private static final TextKey MISSING = TextKey.of("jsc.cli.posix.test.missing", "[: missing `]'");
        private static final TextKey NOT_KNOWN = TextKey.of("jsc.cli.posix.test.not_known",
                "%s: %s: unary operator expected");
        private static final TextKey NOT_A_NUMBER = TextKey.of("jsc.cli.posix.test.not_a_number",
                "%s: %s: integer expression expected");
        private static final TextKey IF_THERE = TextKey.of("jsc.cli.posix.test.example", "only when the file is there");
        private static final String BRACKET = "[";
        private static final int FAULT = 2;

        @Override
        public CommandScope scope() {
            return CommandScope.on(CommandScope.UNIX_SYSTEMS).needing(CommandScope.Need.FILES);
        }

        @Override
        public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override
        public Text summary() {
            return SUMMARY.text();
        }

        @Override
        public Text usage() {
            return USAGE.text();
        }

        @Override
        public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override
        public List<Example> examples() {
            return List.of(new Example("[ -f plan.txt ] && cat plan.txt", IF_THERE));
        }

        @Override
        public void run(final CliContext ctx) {
            List<String> words = ctx.args();
            if (this.name.equals(BRACKET)) {
                if (words.isEmpty() || !words.getLast().equals("]")) {
                    ctx.out().error(MISSING);
                    ctx.out().fail(FAULT);
                    return;
                }
                words = words.subList(0, words.size() - 1);
            }
            final boolean turned = !words.isEmpty() && words.getFirst().equals("!");
            final List<String> asked = turned ? words.subList(1, words.size()) : words;
            final Boolean answer = switch (asked.size()) {
                case 0 -> false;
                case 1 -> !asked.getFirst().isEmpty();
                case 2 -> one(ctx, asked.get(0), asked.get(1));
                default -> two(ctx, asked.get(0), asked.get(1), asked.get(2));
            };
            ctx.out().fail(answer == null ? FAULT : answer != turned ? 0 : 1);
        }

        private Boolean one(final CliContext ctx, final String what, final String word) {
            final ICliComputer computer = ctx.computer();
            final String path = PosixPath.typed(computer, word);
            return switch (what) {
                case "-z" -> word.isEmpty();
                case "-n" -> !word.isEmpty();
                case "-d" -> DosCarrying.isFolder(computer, path);
                case "-f", "-r", "-w" -> FileSwap.taken(computer, path);
                case "-s" -> FileSwap.taken(computer, path) && computer.fileSize(path) != 0;
                case "-e", "-x" -> FileSwap.taken(computer, path) || DosCarrying.isFolder(computer, path);
                default -> {
                    ctx.out().error(NOT_KNOWN.with(this.name, what));
                    yield null;
                }
            };
        }

        private Boolean two(final CliContext ctx, final String left, final String how, final String right) {
            if (how.equals("=") || how.equals("==")) {
                return left.equals(right);
            }
            if (how.equals("!=")) {
                return !left.equals(right);
            }
            final int order;
            try {
                order = Long.compare(Long.parseLong(left.strip()), Long.parseLong(right.strip()));
            } catch (final NumberFormatException notOne) {
                ctx.out().error(NOT_A_NUMBER.with(this.name, left));
                return null;
            }
            return switch (how) {
                case "-eq" -> order == 0;
                case "-ne" -> order != 0;
                case "-lt" -> order < 0;
                case "-le" -> order <= 0;
                case "-gt" -> order > 0;
                case "-ge" -> order >= 0;
                default -> {
                    ctx.out().error(NOT_KNOWN.with(this.name, how));
                    yield null;
                }
            };
        }
    }
}
