/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.ProgramKeyboard;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.operation.payload.program.TerminalViewers;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.LineRun;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Sends what the program in front of each of a machine's terminals prints to whoever is at that terminal.
 *
 * <p>This is what makes a program at a terminal behave like one anywhere else: its lines appear as it prints them
 * rather than all at once when it is over, and the prompt comes back the moment it returns. A program nobody is
 * watching still runs, and its lines still go onto the terminal's glass, which a monitor in the world shows. A computer
 * has one feed for all its terminals; a rack has one for every server in it.
 */
final class ProgramFeed {

    private final IFedTerminal terminal;
    /* The glasses the programs in front draw on by themselves. */
    private final GlassFeed glasses;
    /* What the screens showing each terminal were last told of the program in front of it, by the terminal's number. */
    private final Map<Integer, Told> told = new HashMap<>();

    /** What a shell says of the program in front of it that was killed: the signal's own name. */
    private static final String KILLED = "Killed";
    /* What stands for a question while the program reads the keyboard by itself. */
    private static final String KEY_BY_KEY = "keys";

    ProgramFeed(final IFedTerminal terminal) {
        this.terminal = terminal;
        this.glasses = new GlassFeed(terminal);
    }

    /** Sends what the programs in front have printed since they were last asked, and the prompt once one returned. */
    void push(final ServerLevel level) {
        final MachinePrograms programs = this.terminal.programs();
        final Set<Integer> busy = programs == null ? Set.of() : programs.terminals();
        if (!this.told.isEmpty()) {
            this.told.keySet().retainAll(busy);
        }
        this.glasses.keepOnly(busy, () -> this.terminal.watching(level));
        for (final int number : busy) {
            AtTerminal.run(number, () -> this.pushOne(level, programs));
        }
    }

    /**
     * The programs in front of the terminals {@code killed} were ended from outside them: each terminal's shell says
     * so in its own word, as a shell says it of a program killed under it, and gives the prompt back.
     */
    void frontKilled(final ServerLevel level, final Collection<Integer> killed) {
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        for (final int number : killed) {
            this.told.remove(number);
            AtTerminal.run(number, () -> {
                final List<WireLine> lines = List.of(new WireLine(Text.literal(KILLED), CliStyle.PLAIN.id()));
                this.glasses.over(viewers);
                this.onGlass(lines);
                if (!viewers.isEmpty()) {
                    this.say(viewers, lines, this.terminal.prompt(number).text(), false, TerminalKeyboard.PROMPT,
                            TerminalKeyboard.PROMPT);
                }
            });
        }
    }

    /* What the programs at the terminal being spoken for have printed, in front of it and in its background. */
    private void pushOne(final ServerLevel level, final MachinePrograms programs) {
        this.background(level, programs);
        if (programs.held() == 0) {
            this.told.remove(AtTerminal.now());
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
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        this.glasses.push(over ? null : one.process().glass(), viewers, level.getGameTime());
        /*
         * A program waiting for a line asks with what it left open. The question is sent when it changes: when the
         * program comes to ask, and again after every line typed, since each one is written down and so moves on. One
         * that reads the keyboard by itself asks nothing, and is told of once, as it begins to.
         */
        final String asking = over ? null
                : ProgramKeyboard.keyByKey(one.process().glass(), one.process().waitingForInput()) ? KEY_BY_KEY
                : !one.process().waitingForInput() ? null
                : one.process().written() + "\n" + one.process().openLine();
        final Told before = this.told.get(AtTerminal.now());
        final boolean askedAnew = !Objects.equals(asking, before == null ? null : before.asked());
        // The prompt that comes back is the one of the shell that started it, in the folder it stood in.
        final CliLine given = over ? programs.heldPrompt() : null;
        final LineRun followed = over ? programs.unfollow() : null;
        final boolean well = over && halt == null && one.process().exitCode() == 0;
        // A terminal open as the program comes in front is told once that the prompt is taken, printed anything or not.
        final boolean taken = !over && (before == null || before.program() != one.id());
        if (over) {
            programs.release();
            this.told.remove(AtTerminal.now());
            this.terminal.changed();
        } else {
            this.told.put(AtTerminal.now(), new Told(one.id(), asking));
        }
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
        if (followed != null) {
            followed.lines(wire);
            followed.ended(well ? ITypedLine.End.DONE : ITypedLine.End.FAILED);
        } else {
            programs.heard(wire);
        }
        // The glass is what a monitor in the world shows, whether or not anybody has the terminal open.
        this.onGlass(wire);
        if (viewers.isEmpty()) {
            return;
        }
        if (over) {
            this.say(viewers, wire, (given != null ? given : this.terminal.prompt(AtTerminal.now())).text(), false,
                    TerminalKeyboard.PROMPT, TerminalKeyboard.PROMPT);
        } else {
            this.say(viewers, wire, "", true, ProgramKeyboard.onDesktop(one.process()),
                    ProgramKeyboard.atTerminal(one.process()));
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
        this.onGlass(wire);
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (viewers.isEmpty()) {
            return;
        }
        final var front = programs.held() == 0 ? null : programs.byId(programs.held());
        final TerminalKeyboard tool = TerminalTools.keyboardOf(this.terminal.console());
        if (front != null) {
            this.say(viewers, wire, "", true, ProgramKeyboard.onDesktop(front.process()),
                    ProgramKeyboard.atTerminal(front.process()));
        } else {
            this.say(viewers, wire, "", tool.busy(), tool, tool);
        }
    }

    /* Onto the glass of the terminal being spoken for, unless its window was closed and it is gone. */
    private void onGlass(final List<WireLine> wire) {
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && !wire.isEmpty() && console.terminals().has(AtTerminal.now())) {
            console.printed(false, wire);
        }
    }

    /**
     * The same said twice, once in each terminal's own words: a window on a desktop, and the prompt that is
     * the whole glass of a machine that has none, each viewer the one its own screen speaks, with who has its keyboard.
     */
    private void say(final List<ServerPlayer> viewers, final List<WireLine> wire, final String prompt,
                     final boolean holdsTerminal, final TerminalKeyboard onDesktop,
                     final TerminalKeyboard atTerminal) {
        for (final ServerPlayer viewer : viewers) {
            TerminalViewers.send(viewer, this.terminal.windowOf(viewer), prompt, wire, holdsTerminal, onDesktop,
                    atTerminal);
        }
    }

    /**
     * What the screens showing a terminal were told of the program in front of it.
     *
     * @param program the program's number
     * @param asked   the question it was last seen asking, with how much it had written by then, or null while it asks
     *                nothing: a terminal is told only when that changes
     */
    private record Told(int program, @Nullable String asked) {
    }
}
