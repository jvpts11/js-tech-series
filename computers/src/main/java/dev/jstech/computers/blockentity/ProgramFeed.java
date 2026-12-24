/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.ProgramKeyboard;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.LineRun;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Sends what the program in front of a machine's terminal prints to whoever is at that terminal.
 *
 * <p>This is what makes a program at a terminal behave like one anywhere else: its lines appear as it prints them
 * rather than all at once when it is over, and the prompt comes back the moment it returns. A program nobody is
 * watching still runs, and its lines still go onto the terminal's glass, which a monitor in the world shows. A computer
 * has one terminal and so one feed; a rack has one for every server in it.
 */
final class ProgramFeed {

    private final IFedTerminal terminal;
    /**
     * The question the program in front was last seen asking, with how much it had written by then, or null while
     * it asks nothing: a terminal is told only when that changes.
     */
    @Nullable
    private String asked;
    /** The program the terminals were last told is in front, or 0 for none. */
    private int told;

    /** What a shell says of the program in front of it that was killed: the signal's own name. */
    private static final String KILLED = "Killed";

    ProgramFeed(final IFedTerminal terminal) {
        this.terminal = terminal;
    }

    /** Sends what the program in front has printed since it was last asked, and the prompt once it has returned. */
    void push(final ServerLevel level) {
        final MachinePrograms programs = this.terminal.programs();
        if (programs == null) {
            this.asked = null;
            return;
        }
        this.background(level, programs);
        if (programs.held() == 0) {
            this.asked = null;
            this.told = 0;
            return;
        }
        final var one = programs.byId(programs.held());
        if (one == null) {
            programs.release();
            return;
        }
        final var state = one.process().state();
        final boolean over = !MachinePrograms.running(one.process());
        final List<Text> fresh = programs.unseen();
        final Text halt = over && state == ILanguageProcess.State.HALTED ? one.process().message() : null;
        /*
         * A program waiting for a line asks with what it left open. The question is sent when it changes: when the
         * program comes to ask, and again after every line typed, since each one is written down and so moves on.
         */
        final String asking = over || !one.process().waitingForInput() ? null
                : one.process().written() + "\n" + one.process().openLine();
        final boolean askedAnew = !Objects.equals(asking, this.asked);
        this.asked = asking;
        // The prompt that comes back is the one of the shell that started it, in the folder it stood in.
        final CliLine given = over ? programs.heldPrompt() : null;
        final LineRun followed = over ? programs.unfollow() : null;
        final boolean well = over && halt == null && one.process().exitCode() == 0;
        if (over) {
            programs.release();
            this.terminal.changed();
        }
        // A terminal open as the program comes in front is told once that the prompt is taken, printed anything or not.
        final boolean taken = !over && this.told != one.id();
        this.told = over ? 0 : one.id();
        if (fresh.isEmpty() && halt == null && !over && !askedAnew && !taken) {
            return;
        }
        final List<WireLine> wire = new ArrayList<>();
        /*
         * The program wrote why it stopped on its own console as it halted, so that line is the one shown in the
         * error's colour; adding the reason again printed it twice.
         */
        boolean haltShown = false;
        for (final Text line : fresh) {
            final boolean isHalt = halt != null && !haltShown && line.english().equals(halt.english());
            haltShown |= isHalt;
            wire.add(new WireLine(line, isHalt ? CliStyle.ERROR.id() : CliStyle.PLAIN.id()));
        }
        if (halt != null && !haltShown) {
            wire.add(new WireLine(halt, CliStyle.ERROR.id()));
        }
        programs.heard(wire);
        if (followed != null) {
            followed.lines(wire);
            followed.ended(well ? ITypedLine.End.DONE : ITypedLine.End.FAILED);
        }
        // The glass is what a monitor in the world shows, whether or not anybody has the terminal open.
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && !wire.isEmpty()) {
            console.printed(false, wire);
        }
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (viewers.isEmpty()) {
            return;
        }
        if (over) {
            say(viewers, wire, (given != null ? given : this.terminal.prompt()).text(), false, TerminalKeyboard.PROMPT,
                    TerminalKeyboard.PROMPT);
        } else {
            say(viewers, wire, "", true, ProgramKeyboard.onDesktop(one.process()),
                    ProgramKeyboard.atTerminal(one.process()));
        }
    }

    /**
     * The program in front of the terminal was ended from outside it: the shell says so in its own word, as a shell
     * says it of a program killed under it, and gives the prompt back.
     */
    void frontKilled(final ServerLevel level) {
        this.asked = null;
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (!viewers.isEmpty()) {
            say(viewers, List.of(new WireLine(Text.literal(KILLED), CliStyle.PLAIN.id())),
                    this.terminal.prompt().text(), false, TerminalKeyboard.PROMPT, TerminalKeyboard.PROMPT);
        }
    }

    /*
     * What the programs started at this terminal in the background print comes out at it, between whatever else is on
     * it, as a background job's lines do at the terminal it was started from; and onto the glass while nobody has the
     * terminal open, since the program keeps running when its prompt is closed. Whoever has the keyboard keeps it.
     */
    private void background(final ServerLevel level, final MachinePrograms programs) {
        final List<Text> fresh = programs.backgroundUnseen();
        if (fresh.isEmpty()) {
            return;
        }
        final List<WireLine> wire = new ArrayList<>();
        for (final Text line : fresh) {
            wire.add(new WireLine(line, CliStyle.PLAIN.id()));
        }
        final ComputerConsoleState console = this.terminal.console();
        if (console != null) {
            console.printed(false, wire);
        }
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (viewers.isEmpty()) {
            return;
        }
        final var front = programs.held() == 0 ? null : programs.byId(programs.held());
        final TerminalKeyboard tool = TerminalTools.keyboardOf(console);
        if (front != null) {
            say(viewers, wire, "", true, ProgramKeyboard.onDesktop(front.process()),
                    ProgramKeyboard.atTerminal(front.process()));
        } else {
            say(viewers, wire, "", tool.busy(), tool, tool);
        }
    }

    /**
     * The same said twice, once in each terminal's own words: a window on a desktop, and the prompt that is
     * the whole glass of a machine that has none. Both are watching this one console, so each viewer is sent
     * the one its own screen speaks, with who has its keyboard.
     */
    private static void say(final List<ServerPlayer> viewers, final List<WireLine> wire, final String prompt,
                            final boolean holdsTerminal, final TerminalKeyboard onDesktop,
                            final TerminalKeyboard atTerminal) {
        final var desktop = new DesktopShellOutputPayload(false, holdsTerminal, prompt, wire, "", "", 0, false,
                false, onDesktop);
        final var terminal = new CommandOutputPayload(prompt, wire, atTerminal);
        // A desktop's terminal and a monitor's Console heading are shell views; a Command Prompt is its own screen.
        for (final ServerPlayer viewer : viewers) {
            PacketDistributor.sendToPlayer(viewer, viewer.containerMenu instanceof DesktopMenu
                    || viewer.containerMenu instanceof ComputerTerminalMenu ? desktop : terminal);
        }
    }
}
