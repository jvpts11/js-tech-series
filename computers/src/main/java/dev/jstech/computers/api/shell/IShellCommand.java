/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.shell;

import dev.jstech.computers.program.cli.CommandGroup;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.core.text.Text;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;

/**
 * A command typed at a computer's prompt, or in one of its scripts.
 *
 * <p>It runs on the server's thread and answers at once, by writing into {@link IShellCall#out}. One with work that
 * takes time leaves a tool running in front of the prompt ({@code call.out().start(tool)}), and one that wants the
 * whole terminal hands it to a program of its mod's ({@link IShellCall#openTerminal}).
 *
 * <pre>{@code
 * public final class PingCommand implements IShellCommand {
 *     public String name() { return "pingpong"; }
 *     public Text summary() { return SUMMARY.text(); }
 *     public CommandScope scope() { return CommandScope.everywhere().fromPackage("mymod:pingpong"); }
 *     public void run(final IShellCall call) { call.out().ok(PONG.with(call.computer().name())); }
 * }
 * }</pre>
 */
public interface IShellCommand {

    /** The word that runs it, in lowercase and with no spaces. The computers' own word wins over another mod's. */
    String name();

    /** Other words that run it. */
    default List<String> aliases() {
        return List.of();
    }

    /** What it does, in the one line the list of commands shows. */
    Text summary();

    /** Which systems have it, on which computers, and what must be installed for it to be there. */
    CommandScope scope();

    /** The heading the list of commands puts it under. */
    default CommandGroup group() {
        return CommandGroup.SOFTWARE;
    }

    /** Its page of the manual, which {@code man}, {@code help} and the {@code --help} of every command read. */
    default ShellManual manual() {
        return ShellManual.EMPTY;
    }

    /**
     * What may be typed at the word a player pressed Tab at, for the names only this command knows. The usage and the
     * options of its {@link #manual} are read without this: the verbs and switches written there are offered as they
     * stand, and {@code <file>}, {@code <folder>}, {@code <service>}, {@code <host>}, {@code <package>} or
     * {@code <item>} as what the computer has of each. What is answered here is offered beside them, each whole and
     * with no quotes round it; which of them begin with what is typed is worked out for it.
     *
     * <p>It is asked on the server's thread each time Tab is pressed, so it reads what a listing would and no more,
     * and it answers nothing where nobody can say what fits.
     */
    @ApiStatus.Experimental
    default List<String> choices(final IShellTyping typing) {
        return List.of();
    }

    /** Runs it. An error a player can cause is written with {@code call.out().error(...)}, never thrown. */
    void run(IShellCall call);
}
