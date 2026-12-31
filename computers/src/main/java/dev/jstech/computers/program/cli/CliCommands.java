/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ShellFamily;
import java.util.ArrayList;
import java.util.List;

/**
 * The open registry of shell commands. The mod's built-ins are present by default; an add-on adds its own through the
 * register event, as an {@code IShellCommand}. Minecraft-free, so the registry and a shell built from it run in plain
 * unit tests.
 */
public final class CliCommands {

    private static final List<ICliCommand> EXTRA = new ArrayList<>();

    private CliCommands() {
    }

    /**
     * Adds a command to every prompt whose machine its scope admits, while the game loads. A name one of the mod's
     * own commands answers to stays that command's wherever both are.
     */
    public static synchronized void register(final ICliCommand command) {
        EXTRA.add(command);
    }

    /** Whether {@code command} is one another mod brought, rather than one of this mod's own. */
    static synchronized boolean brought(final ICliCommand command) {
        return EXTRA.contains(command);
    }

    /** Every command the prompt knows: the built-ins first, then anything add-ons registered. */
    public static synchronized List<ICliCommand> all() {
        final List<ICliCommand> commands = new ArrayList<>(BuiltinCommands.all());
        commands.addAll(EXTRA);
        return commands;
    }

    /**
     * The command set for a shell family: the DOS verbs (plus registered extras) for {@code DOS}, or the
     * shared network/program verbs plus the POSIX file verbs (plus extras) for {@code POSIX}.
     */
    public static synchronized List<ICliCommand> commandsFor(
            final ShellFamily family) {
        /*
         * The network appliance takes the verbs both families share and its own words for the rest. It never
         * sees the DOS file verbs, which is the whole point: a machine with no folders should not be offered
         * a way to change into one.
         */
        if (family == ShellFamily.NET) {
            final List<ICliCommand> commands = new ArrayList<>(BuiltinCommands.shared());
            commands.addAll(NetFileCommands.all());
            commands.addAll(NetTextCommands.all());
            commands.addAll(NetMachineCommands.all());
            commands.addAll(NetSoftwareCommands.all());
            commands.addAll(EXTRA);
            return commands;
        }
        if (family == ShellFamily.POSIX) {
            final List<ICliCommand> commands = new ArrayList<>(BuiltinCommands.shared());
            commands.addAll(PosixCommands.all());
            // Each of these says for itself which family it belongs to, as the package managers do.
            commands.addAll(SystemVCommands.all());
            // NonStop's TACL words, which only NonStop OS has; its STATUS stands in for the machine's own there.
            commands.addAll(TaclCommands.all());
            commands.addAll(EXTRA);
            return commands;
        }
        final List<ICliCommand> commands = all();
        // screenfetch is a Frames package as well as a Unix one, and says for itself it is not MC-DOS's.
        commands.add(new ScreenfetchCommand());
        // fetch, which every system of the Transition era and after answers, Frames 7 on among them.
        commands.add(new FetchCommand());
        // So is netsh a Frames tool, from XP on, and no MC-DOS one.
        commands.add(new NetshCommand());
        // And hostname, which every Frames edition answers with the computer's name.
        commands.add(new PosixSystemCommands.Hostname());
        return commands;
    }

    /** A shell speaking the given family's command set. */
    public static CliShell newShell(final ShellFamily family,
                                    final int width) {
        return new CliShell(commandsFor(family), width);
    }

    /** Whether a command only stands in for one of its name the computer cannot run now, to say why it cannot. */
    public static boolean standsIn(final ICliCommand command) {
        return command instanceof DosOfflineCommand;
    }

    /** The shell for a computer: the live installer's verbs while a live medium is booted, else its OS family's. */
    public static CliShell shellFor(final ICliComputer computer, final int width) {
        if (computer.liveInstall() != null) {
            return new CliShell(LiveInstallCommands.all(), width);
        }
        return newShell(computer.shellFamily(), width);
    }

    /** The command list a computer's terminal offers for completion: live verbs, or its family's set. */
    public static List<ICliCommand> commandsFor(final ShellFamily family,
                                               final boolean live) {
        return live ? LiveInstallCommands.all() : commandsFor(family);
    }

    /** A fresh shell over the current command set, sized to a console {@code width} in characters. */
    public static CliShell newShell(final int width) {
        return new CliShell(all(), width);
    }
}
