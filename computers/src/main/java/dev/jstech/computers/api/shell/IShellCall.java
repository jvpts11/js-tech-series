/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.shell;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.program.cli.CliOutput;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** One run of a command: what was typed, the computer it was typed on, and where its answer goes. */
public interface IShellCall {

    /** The words after the command's own, each word in quotes counted as one. */
    List<String> args();

    /** The word at {@code index}, or an empty one when fewer were typed. */
    String arg(int index);

    /** Everything after the command's word as it was typed, quotes and spacing kept. */
    String typed();

    /** The lines the command before it in a pipe printed, or a file's that was fed to it; none for one run alone. */
    List<String> input();

    /** Where its answer is written. */
    CliOutput out();

    /** The computer it runs on. */
    IComputer computer();

    /** The folder its prompt stands in, with forward slashes on every system; the root of the disk is one too. */
    String folder();

    /** Who typed it, or empty when a script, a service or a program of the computer runs it. */
    Optional<ServerPlayer> player();

    /**
     * Hands the whole terminal to a program of a mod's, registered on the client with {@code TerminalPrograms}, once
     * the command is done; the prompt comes back when the program gives the terminal back. A line run where there is
     * no terminal to give (a script, another program's prompt) hands over nothing.
     *
     * @param program  the id it was registered under
     * @param argument what it is told as it opens, 1,024 characters at most
     */
    void openTerminal(ResourceLocation program, String argument);
}
