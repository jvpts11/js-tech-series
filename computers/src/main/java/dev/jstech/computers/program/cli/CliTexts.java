/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What every family of commands says the same way, declared once so a machine with no system reads alike whichever
 * command found it out.
 */
@TextHolder
public final class CliTexts {

    public static final TextKey NO_SYSTEM = TextKey.of("jsc.cli.no_system", "no system disk or OS installed");

    /** A command's name in front of what it has to say, which is how every Unix tool opens a complaint. */
    public static final TextKey SAID_BY = TextKey.of("jsc.cli.said_by", "%s: %s");

    /** How a command is typed, said when it was typed some other way: its name, then its usage. */
    public static final TextKey USAGE = TextKey.of("jsc.cli.usage", "usage: %s %s");

    /** The same for a usage that is the whole line, the command's name in it already. */
    public static final TextKey USAGE_WHOLE = TextKey.of("jsc.cli.usage_whole", "usage: %s");

    /** A word no command answers to, said alike by the prompt and by a script the shell runs. */
    public static final TextKey NOT_FOUND = TextKey.of("jsc.cli.shell.not_found", "command not found: %s");

    /**
     * A word neither a command nor a file on the current directory or the PATH answers to, in a real shell's own
     * words rather than this one's: what {@code sh} says of a name it never had a chance to run.
     */
    public static final TextKey PROGRAM_NOT_FOUND = TextKey.of("jsc.cli.shell.program_not_found", "%s: not found");

    /** A command that broke instead of answering, said alike by the prompt and by a script. */
    public static final TextKey FAILED = TextKey.of("jsc.cli.shell.failed", "error running '%s': %s");

    /* The system messages of the DOS prompt, which every command that reaches a drive answers with alike. */
    public static final TextKey BAD_SYNTAX =
            TextKey.of("jsc.cli.dos.bad_syntax", "The syntax of the command is incorrect.");
    public static final TextKey PATH_NOT_FOUND =
            TextKey.of("jsc.cli.dos.path_not_found", "The system cannot find the path specified.");
    /* The same said by a Unix command, in its own words, with the path it was asked for; it puts its name in front. */
    public static final TextKey NO_SUCH_FILE =
            TextKey.of("jsc.cli.unix.no_such_file", "%s: No such file or directory");
    public static final TextKey FILE_NOT_FOUND =
            TextKey.of("jsc.cli.dos.file_not_found", "The system cannot find the file specified.");

    /** What {@code iqlengine} takes: words typed as they are in every language, so they are no text to translate. */
    public static final String IQLENGINE_TAKES = "start|stop|status|role [orchestrator|subframe]";

    private static final TextKey BASH_NOT_FOUND =
            TextKey.of("jsc.cli.shell.bash_not_found", "bash: %s: command not found");
    private static final TextKey ZSH_NOT_FOUND =
            TextKey.of("jsc.cli.shell.zsh_not_found", "zsh: command not found: %s");

    private CliTexts() {
    }

    /** That no command answers to {@code word}, as the shell of a system of {@code platform} says it. */
    public static Text notFound(final Platform platform, final String word) {
        return switch (platform) {
            case LINUX, UNIX -> BASH_NOT_FOUND.with(word);
            case QUINCE -> ZSH_NOT_FOUND.with(word);
            default -> NOT_FOUND.with(word);
        };
    }

    /**
     * How the command {@code name} is typed, as a line of its own: its name and what it takes, the name said once.
     * Some commands write their usage with their name in front, as a real tool's usage line has it, and the name put
     * before that again read as the command typed twice.
     */
    public static Text usageOf(final String name, final Text usage) {
        return namesItself(name, usage) ? USAGE_WHOLE.with(usage) : USAGE.with(name, usage);
    }

    /** Whether a command's usage opens with the command's own name, so nothing is to be put before it. */
    public static boolean namesItself(final String name, final Text usage) {
        final String written = usage.english();
        return written.equals(name) || written.startsWith(name + " ");
    }
}
