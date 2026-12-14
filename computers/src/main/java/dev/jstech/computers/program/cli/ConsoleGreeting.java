/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ConsoleIdentity;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What a Unix console says when somebody sits down at it: the line the terminal names itself with, the login,
 * and the system's word of welcome.
 *
 * <p>Each family says it in a shape of its own, and that shape is most of how one is told from another before a
 * single command is typed: a Linux names the system, the machine and the terminal and welcomes with its kernel
 * in brackets, where FreeBSD opens with its name over its architecture, puts the machine in brackets, and gives
 * its release on a line of its own after the login, and System V says the least of the three: the machine, the
 * login, and where its help is.
 */
@TextHolder
public final class ConsoleGreeting {

    /** Who is logged in at a console that is no installer's. */
    private static final String PLAYER = "player";

    private static final TextKey CONSOLE_LOGIN = TextKey.of("jsc.cli.greeting.console_login", "%s Console Login:");
    /* The help line of System V, split round the word "help", which is drawn in a colour of its own. */
    private static final TextKey HELP_BEFORE = TextKey.of("jsc.cli.greeting.help_before", "Type ");
    private static final TextKey HELP_AFTER =
            TextKey.of("jsc.cli.greeting.help_after", " for the UNIX system on-line help.");
    private static final TextKey LIVE_BANNER =
            TextKey.of("jsc.cli.greeting.live_banner", "%s installation medium (tty1)");
    private static final TextKey AUTO_LOGIN =
            TextKey.of("jsc.cli.greeting.auto_login", "%s login: root (automatic login)");
    private static final TextKey LIVE_HELP =
            TextKey.of("jsc.cli.greeting.live_help", "Type 'help' for the installation walkthrough.");
    private static final TextKey LOGIN_AS = TextKey.of("jsc.cli.greeting.login_as", "%s login: %s");
    private static final TextKey LOGIN = TextKey.of("jsc.cli.greeting.login", "login:");
    private static final TextKey PASSWORD = TextKey.of("jsc.cli.greeting.password", "Password:");
    private static final TextKey WELCOME = TextKey.of("jsc.cli.greeting.welcome", "Welcome to %s (%s)");
    private static final TextKey WELCOME_PLAYER =
            TextKey.of("jsc.cli.greeting.welcome_player", "Welcome to %s, %s.");
    /*
     * FreeBSD has no help builtin, so its welcome names the three ways a newcomer finds a command instead,
     * each label lined up on a column past the longest label any of the game's languages needs (the
     * Portuguese label runs longer than every English one), leaving room for the gap before the command
     * rather than falling back to a single cramped space.
     */
    private static final int DISCOVERY_COLUMN = 38;
    private static final TextKey FIND_A_COMMAND_LABEL =
            TextKey.of("jsc.cli.greeting.find_a_command_label", "Find a command by what it does:");
    private static final TextKey LEARN_THE_SYSTEM_LABEL =
            TextKey.of("jsc.cli.greeting.learn_the_system_label", "Learn the system:");
    private static final TextKey SEE_EVERY_COMMAND_LABEL =
            TextKey.of("jsc.cli.greeting.see_every_command_label", "See every command here:");
    private static final TextKey APROPOS_WORD = TextKey.of("jsc.cli.greeting.apropos_word", " <word>");
    private static final TextKey TAB_TWICE = TextKey.of("jsc.cli.greeting.tab_twice", ", twice");
    private static final TextKey FREEBSD_TIP =
            TextKey.of("jsc.cli.greeting.freebsd_tip", "Tip: pkg info lists every package installed here.");
    private static final TextKey LAST_LOGIN = TextKey.of("jsc.cli.greeting.last_login", "Last login: %s on %s");
    private static final TextKey OPENBSD_WELCOME = TextKey.of("jsc.cli.greeting.openbsd_welcome",
            "Welcome to OpenBSD: The proactively secure Unix-like operating system.");
    private static final TextKey OPENBSD_TIP =
            TextKey.of("jsc.cli.greeting.openbsd_tip", "Tip: rcctl ls on lists every service switched on here.");

    private ConsoleGreeting() {
    }

    /** The lines of that console's greeting, top to bottom, or none for a console that is no Unix prompt. */
    public static List<CliLine> of(final ConsoleIdentity console) {
        if (!console.posix()) {
            return List.of();
        }
        if (console.live()) {
            return live(console);
        }
        if (console.platform() == Platform.UNIX) {
            return systemV(console);
        }
        if (console.platform() == Platform.QUINCE) {
            return quince();
        }
        if (console.platform() == Platform.OPENBSD) {
            return openBsd(console);
        }
        return console.platform() == Platform.FREEBSD ? freeBsd(console) : linux(console);
    }

    /** System V: the machine's name before the login on one line, and where its own help is on the next. */
    private static List<CliLine> systemV(final ConsoleIdentity console) {
        return List.of(
                CliLine.of(new CliSpan(CONSOLE_LOGIN.with(console.hostname()), CliStyle.PLAIN),
                        new CliSpan(" ", CliStyle.PLAIN), new CliSpan(PLAYER, CliStyle.BRIGHT)),
                CliLine.of(new CliSpan(HELP_BEFORE.text(), CliStyle.PLAIN), new CliSpan("help", CliStyle.CYAN),
                        new CliSpan(HELP_AFTER.text(), CliStyle.PLAIN)),
                CliLine.plain(""));
    }

    /**
     * Quince's Terminal says nothing but when the player last logged in and on which terminal, then gives the prompt:
     * the player is logged in already, by the desktop.
     */
    private static List<CliLine> quince() {
        final String when = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE MMM d HH:mm:ss",
                Locale.ENGLISH));
        return List.of(CliLine.plain(LAST_LOGIN.with(when, KernelNames.terminal(Platform.QUINCE))));
    }

    /** An installer medium: its own banner, and root already logged in, as such a medium comes up. */
    private static List<CliLine> live(final ConsoleIdentity console) {
        return List.of(
                new CliLine(LIVE_BANNER.with(console.osLabel()), CliStyle.ACCENT),
                CliLine.plain(""),
                CliLine.plain(AUTO_LOGIN.with(console.hostname())),
                new CliLine(LIVE_HELP.text(), CliStyle.DIM),
                CliLine.plain(""));
    }

    private static List<CliLine> linux(final ConsoleIdentity console) {
        return List.of(
                new CliLine(console.osLabel() + " " + console.hostname() + " "
                        + KernelNames.terminal(Platform.LINUX), CliStyle.ACCENT),
                CliLine.plain(""),
                CliLine.plain(LOGIN_AS.with(console.hostname(), PLAYER)),
                CliLine.plain(PASSWORD.text()),
                new CliLine(WELCOME.with(console.osLabel(), KernelNames.kernel(Platform.LINUX, console.bits(), "",
                        console.distro())), CliStyle.DIM),
                CliLine.plain(""));
    }

    private static List<CliLine> freeBsd(final ConsoleIdentity console) {
        return List.of(
                CliLine.plain("FreeBSD/" + KernelNames.architecture(Platform.FREEBSD, console.bits())
                        + " (" + console.hostname() + ") (" + KernelNames.terminal(Platform.FREEBSD) + ")"),
                CliLine.plain(""),
                CliLine.of(new CliSpan(LOGIN.text(), CliStyle.PLAIN), new CliSpan(" ", CliStyle.PLAIN),
                        new CliSpan(PLAYER, CliStyle.BRIGHT)),
                CliLine.plain("FreeBSD " + KernelNames.FREEBSD_RELEASE + " (GENERIC)"),
                CliLine.plain(""),
                new CliLine(WELCOME_PLAYER.with("FreeBSD", PLAYER), CliStyle.BRIGHT),
                CliLine.of(CliSpan.pad(2), new CliSpan(FIND_A_COMMAND_LABEL.text(), CliStyle.PLAIN),
                        CliSpan.pad(DISCOVERY_COLUMN), new CliSpan("apropos", CliStyle.CYAN),
                        new CliSpan(APROPOS_WORD.text(), CliStyle.PLAIN)),
                CliLine.of(CliSpan.pad(2), new CliSpan(LEARN_THE_SYSTEM_LABEL.text(), CliStyle.PLAIN),
                        CliSpan.pad(DISCOVERY_COLUMN), new CliSpan(Text.literal("man intro"), CliStyle.CYAN)),
                CliLine.of(CliSpan.pad(2), new CliSpan(SEE_EVERY_COMMAND_LABEL.text(), CliStyle.PLAIN),
                        CliSpan.pad(DISCOVERY_COLUMN), new CliSpan("Tab", CliStyle.CYAN),
                        new CliSpan(TAB_TWICE.text(), CliStyle.PLAIN)),
                CliLine.plain(""),
                new CliLine(FREEBSD_TIP.text(), CliStyle.DIM),
                CliLine.plain(""));
    }

    /*
     * OpenBSD: its name over its architecture with the machine's whole name, the login, the release and its build,
     * and its own welcome; then the same three ways to find a command, the manual's two only where it has its pages.
     */
    private static List<CliLine> openBsd(final ConsoleIdentity console) {
        final List<CliLine> lines = new ArrayList<>(List.of(
                CliLine.plain("OpenBSD/" + KernelNames.architecture(Platform.OPENBSD, console.bits())
                        + " (" + console.hostname() + ".my.domain) (" + KernelNames.terminal(Platform.OPENBSD) + ")"),
                CliLine.plain(""),
                CliLine.of(new CliSpan(LOGIN.text(), CliStyle.PLAIN), new CliSpan(" ", CliStyle.PLAIN),
                        new CliSpan(PLAYER, CliStyle.BRIGHT)),
                CliLine.plain("OpenBSD " + KernelNames.OPENBSD_RELEASE + " (GENERIC) #79"),
                CliLine.plain(""),
                new CliLine(OPENBSD_WELCOME.text(), CliStyle.BRIGHT)));
        if (console.manual()) {
            lines.add(CliLine.of(CliSpan.pad(2), new CliSpan(FIND_A_COMMAND_LABEL.text(), CliStyle.PLAIN),
                    CliSpan.pad(DISCOVERY_COLUMN), new CliSpan("apropos", CliStyle.CYAN),
                    new CliSpan(APROPOS_WORD.text(), CliStyle.PLAIN)));
            lines.add(CliLine.of(CliSpan.pad(2), new CliSpan(LEARN_THE_SYSTEM_LABEL.text(), CliStyle.PLAIN),
                    CliSpan.pad(DISCOVERY_COLUMN), new CliSpan(Text.literal("man afterboot"), CliStyle.CYAN)));
        }
        lines.add(CliLine.of(CliSpan.pad(2), new CliSpan(SEE_EVERY_COMMAND_LABEL.text(), CliStyle.PLAIN),
                CliSpan.pad(DISCOVERY_COLUMN), new CliSpan("Tab", CliStyle.CYAN),
                new CliSpan(TAB_TWICE.text(), CliStyle.PLAIN)));
        lines.add(CliLine.plain(""));
        lines.add(new CliLine(OPENBSD_TIP.text(), CliStyle.DIM));
        lines.add(CliLine.plain(""));
        return lines;
    }
}
