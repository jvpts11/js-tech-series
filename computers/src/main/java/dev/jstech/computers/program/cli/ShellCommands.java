/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.program.cli.man.ManPage;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The commands about the shell itself: what it knows, what it says and how it is left.
 *
 * <p>Moved here from BuiltinCommands, which keeps the lists that say which system gets which command.
 */
final class ShellCommands {

    private ShellCommands() {
    }

    @TextHolder
    static final class Help implements ICliCommand, CliShell.IHandOver {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.shell.help.summary", "list commands, or show how one is used");
        private static final TextKey USAGE = TextKey.of("jsc.cli.shell.help.usage", "[command]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.shell.help.about", "Lists the commands of this"
                + " machine, or prints how one is used. On MC-DOS and MC-NET it takes the whole screen instead: the"
                + " manuals of the series beside the commands, each topic with its links, opened on the command or"
                + " the entry named after it.");
        private static final TextKey KEYS = TextKey.of("jsc.cli.shell.help.keys", "In the full-screen help, Tab"
                + " picks a button or a link and Enter follows it; Alt+C shows the contents, Alt+N the next topic,"
                + " Alt+B the one before and Alt+I the index. Alt+S finds a word, F3 finds it again, and Escape"
                + " leaves.");
        private static final TextKey SELF_EXAMPLE = TextKey.of("jsc.cli.shell.help.example.self",
                "this page: help on help itself, on every system that has it");
        private static final TextKey DOS_EXAMPLE = TextKey.of("jsc.cli.shell.help.example.dos",
                "MC-DOS's help, opened on the page of dir");
        private static final TextKey NO_SUCH = TextKey.of("jsc.cli.shell.help.no_such", "no such command: %s");
        private static final TextKey STARTS = TextKey.of("jsc.cli.shell.help.starts",
                "a program of this machine; type %s to start it");
        private static final TextKey ALSO = TextKey.of("jsc.cli.shell.help.also", "  also: %s");
        private static final TextKey COMMANDS = TextKey.of("jsc.cli.shell.help.commands", "commands");
        private static final TextKey DETAILS =
                TextKey.of("jsc.cli.shell.help.details", "'help <command>' for details");

        // The BSDs' shells have no help builtin; their welcome and their not-found line point to apropos and man.
        @Override public CommandScope scope() {
            return CommandScope.on(EnumSet.complementOf(EnumSet.of(Platform.FREEBSD, Platform.OPENBSD,
                    Platform.NETBSD)));
        }

        @Override public String name() {
            return "help";
        }

        @Override public CommandGroup group() {
            return CommandGroup.HELP;
        }

        @Override public List<String> aliases() {
            return List.of("?", "commands");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text(), KEYS.text());
        }

        @Override public List<Example> examples() {
            // The first works on every system help is on; dir is a command of the DOS family alone.
            return List.of(new Example("help help", SELF_EXAMPLE), new Example("help dir", DOS_EXAMPLE));
        }

        /** The DOS family's two systems give the terminal to their full-screen help; the others print. */
        @Override public String fileOf(final ICliComputer computer, final List<String> args) {
            return fullScreen(computer) ? HelpViews.dos(computer.platform().serializedName(), String.join(" ", args))
                    : null;
        }

        @Override public void run(final CliContext ctx) {
            if (fullScreen(ctx.computer())) {
                // The terminal has been given to the help; there is nothing to print behind it.
                return;
            }
            if (ctx.hasArgs()) {
                final ICliCommand command = ctx.shell().find(ctx.arg(0), ctx.computer());
                if (command == null || !command.available(ctx.computer())) {
                    // A program of the machine's is started by its word too, though it is no command of the shell.
                    final Text program = ctx.computer().programNamed(ctx.arg(0));
                    if (program != null) {
                        ctx.out().line(program);
                        ctx.out().dim(STARTS.with(ctx.arg(0)));
                    } else {
                        ctx.out().error(NO_SUCH.with(ctx.arg(0)));
                    }
                    return;
                }
                /*
                 * The command's own page, in this family's voice: the same words the manual has on a Unix
                 * system, which is the whole point of there being one body of text about a command.
                 */
                ctx.out().line(ManPage.synopsis(command, CliStyle.ACCENT));
                for (final CliLine line : ManPage.lines(command, false)) {
                    ctx.out().line(line);
                }
                if (!command.aliases().isEmpty()) {
                    ctx.out().dim(ALSO.with(String.join(", ", command.aliases())));
                }
                return;
            }
            ctx.out().header(COMMANDS);
            /*
             * The dots stop at one column for the whole list, worked out from the longest name there is,
             * so every summary starts in the same place however long the names happen to be.
             */
            int column = 0;
            for (final ICliCommand command : ctx.shell().commands()) {
                if (command.available(ctx.computer())) {
                    column = Math.max(column, command.name().length());
                }
            }
            column += 6;
            for (final ICliCommand command : ctx.shell().commands()) {
                if (command.available(ctx.computer())) {
                    ctx.out().entry("  " + command.name(), command.summary(), column);
                }
            }
            ctx.out().blank();
            ctx.out().dim(DETAILS);
        }

        private static boolean fullScreen(final ICliComputer computer) {
            return computer.platform() == Platform.MC_DOS || computer.platform() == Platform.MC_NET;
        }
    }

    @TextHolder
    static final class Clear implements ICliCommand, CliShell.IClearMarker {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.shell.cls.summary", "clear the console");

        /** The DOS family's own word for it; the Unix systems clear with {@code clear}. */
        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS);
        }

        @Override public String name() {
            return "cls";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            // The shell clears the scrollback because this command is a ClearMarker; nothing to print.
        }
    }

    @TextHolder
    static final class Echo implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.shell.echo.summary", "print the given text");
        private static final TextKey USAGE = TextKey.of("jsc.cli.shell.echo.usage", "<text>");
        /** The switch that has the Unix shells read the backslash escapes in the text. */
        private static final String ESCAPES = "-e";
        /** How many columns apart a terminal's tab stops are. */
        private static final int TAB = 8;
        /* The DOS family's own reads the line as typed, marks and quotes and all (DosEchoCommand). */
        private static final Set<Platform> SYSTEMS = CommandScope.EVERY_SYSTEM.stream()
                .filter(platform -> !CommandScope.DOS_SYSTEMS.contains(platform)).collect(Collectors.toSet());

        @Override public CommandScope scope() {
            return CommandScope.on(SYSTEMS);
        }

        @Override public String name() {
            return "echo";
        }

        @Override public CommandGroup group() {
            return CommandGroup.TEXT;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.computer().shellFamily() == ShellFamily.POSIX && ESCAPES.equals(ctx.arg(0))) {
                escaped(ctx, ctx.rest(1));
                return;
            }
            ctx.out().line(ctx.rest(0));
        }

        /*
         * On the Unix shells -e reads the backslash escapes in the text: \a rings the terminal's bell, \n starts a
         * new line, \t moves to the next tab stop and \\ is a backslash. The DOS family has no such switch and
         * prints it as it was typed.
         */
        private static void escaped(final CliContext ctx, final String text) {
            final StringBuilder line = new StringBuilder();
            boolean bell = false;
            for (int i = 0; i < text.length(); i++) {
                final char c = text.charAt(i);
                if (c != '\\' || i + 1 == text.length()) {
                    line.append(c);
                    continue;
                }
                final char next = text.charAt(++i);
                switch (next) {
                    case 'a' -> bell = true;
                    case 'n' -> {
                        ctx.out().line(line.toString());
                        line.setLength(0);
                    }
                    case 't' -> line.append(" ".repeat(TAB - line.length() % TAB));
                    case '\\' -> line.append('\\');
                    default -> line.append('\\').append(next);
                }
            }
            ctx.out().line(line.toString());
            if (bell) {
                ctx.computer().bell();
            }
        }
    }

    @TextHolder
    static final class Version implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.shell.version.summary", "show the shell version");

        /** {@code VER} is the DOS family's; a Unix system says what it is with {@code uname}. */
        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS);
        }

        @Override public String name() {
            return "version";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            // A product's name and number, which read the same in every language.
            ctx.out().accent(Text.literal("J's Computers Shell v1.0"));
        }
    }

    @TextHolder
    static final class Whoami implements ICliCommand {

        private static final TextKey SUMMARY =
                TextKey.of("jsc.cli.shell.whoami.summary", "show this computer's name and id");
        private static final TextKey NAME = TextKey.of("jsc.cli.shell.whoami.name", "name");
        private static final TextKey TYPE = TextKey.of("jsc.cli.shell.whoami.type", "type");
        private static final TextKey NODE = TextKey.of("jsc.cli.shell.whoami.node", "node");
        private static final TextKey UNNAMED = TextKey.of("jsc.cli.shell.whoami.unnamed", "(unnamed)");
        /* The account a real system is used as, until there are accounts of their own. */
        private static final String PLAYER = "player";

        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "whoami";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            /*
             * A real system's whoami names the user: player, signed in, on every one of the Unix systems, and the
             * machine and the user on a Frames. The mod's own shells keep their sheet of the machine.
             */
            if (CommandScope.UNIX_SYSTEMS.contains(c.platform())) {
                ctx.out().line(Text.literal(PLAYER));
                return;
            }
            if (c.platform() == Platform.FRAMES) {
                ctx.out().line(Text.literal(c.hostname().toLowerCase(Locale.ROOT) + "\\" + PLAYER));
                return;
            }
            ctx.out().row(NAME.text(), c.name().isEmpty() ? UNNAMED.text() : Text.literal(c.name()));
            ctx.out().row(TYPE, c.type());
            ctx.out().row(NODE, c.nodeId());
        }
    }

    /** Leaves a remote shell. With no session open there is nothing to leave but the window. */
    @TextHolder
    static final class Exit implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.shell.exit.summary",
                "close the remote shell and return to this computer");

        @Override public CommandScope scope() {
            return CommandScope.everywhere();
        }

        @Override public String name() {
            return "exit";
        }

        /** It leaves a shell on another machine, so it stands with the ways of reaching one. */
        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public List<String> aliases() {
            return List.of("logout");
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.OpResult result = ctx.computer().sshDisconnect();
            if (result.ok()) {
                ctx.out().ok(result.message());
            } else {
                // With no session to leave it is this shell that ends, and its window with it where it has one.
                ctx.shell().giveTerminal(new CliShell.HandOver(CliShell.HandOver.CLOSE, name()));
            }
        }
    }
}
