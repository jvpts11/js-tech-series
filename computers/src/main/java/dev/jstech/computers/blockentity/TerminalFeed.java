/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.WireSink;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.operation.payload.program.TerminalViewers;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.TerminalForeground;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Moves the tool in front of each of a machine's terminals along, once a tick, writes what it printed onto that
 * terminal's glass, which a monitor in the world shows, and sends it to whoever has the terminal open.
 *
 * <p>The tool runs whether or not anybody is there, because a compile does not stop when the player walks
 * away from it. What changes is only that with nobody near enough to see it, on its screen or on a monitor, it is
 * told there is nowhere to print, and makes none of the lines it would have printed: a machine unpacking an archive
 * in an empty room costs a comparison a tick, not eight hundred lines a second.
 */
final class TerminalFeed {

    private final IFedTerminal terminal;
    /* The glasses a program run through a session draws on by itself. */
    private final GlassFeed glasses;
    /* What the screens showing each terminal with a tool in front were last told, by the terminal's number. */
    private final Map<Integer, Told> told = new HashMap<>();

    private static final String STOPPED = "^C";

    TerminalFeed(final IFedTerminal terminal) {
        this.terminal = terminal;
        this.glasses = new GlassFeed(terminal);
    }

    /** The feed of a computer. */
    static TerminalFeed of(final AbstractComputerBlockEntity machine) {
        return new TerminalFeed(IFedTerminal.of(machine));
    }

    void tick(final ServerLevel level) {
        final ComputerConsoleState console = this.terminal.console();
        final List<Integer> busy = console == null ? List.of() : console.terminals().busy();
        if (!this.told.isEmpty()) {
            this.told.keySet().retainAll(busy);
        }
        this.glasses.keepOnly(busy, () -> this.terminal.watching(level));
        for (final int number : busy) {
            AtTerminal.run(number, () -> this.tickOne(level, console));
        }
    }

    /**
     * Lines the machine says at its terminals of its own accord, as why a job left with it could not be run: they come
     * out on every one of them, between whatever else is on its glass, and whoever has the keyboard keeps it.
     */
    void tell(final ServerLevel level, final List<WireLine> lines) {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null) {
            return;
        }
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        for (final int number : console.terminals().numbers()) {
            AtTerminal.run(number, () -> {
                console.printed(false, lines);
                this.say(viewers, "", lines, TerminalTools.keyboardOf(console));
            });
        }
    }

    /* One tick of the terminal being spoken for. */
    private void tickOne(final ServerLevel level, final ComputerConsoleState console) {
        if (console.takePromptBack()) {
            this.promptBack(level);
        }
        final TerminalForeground front = console.foreground();
        if (!front.running()) {
            return;
        }
        final long now = level.getGameTime();
        // Read before the tool moves on: one that ends lets go of the terminal it was started at.
        final int session = AtTerminal.now();
        front.findAgain(line -> this.terminal.remake(level, line, session), now);
        if (front.tool() == null) {
            return;
        }
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        // Lines are made while somebody can see them: on the terminal's screen, or on a monitor in the world nearby.
        final WireSink out = viewers.isEmpty() && !this.terminal.inSight(level) ? null : new WireSink();
        final boolean ended = front.advance(now, out);
        this.glasses.push(ended || front.tool() == null ? null : front.tool().glass(), viewers, now);
        if (ended) {
            this.terminal.changed();
        }
        if (out == null) {
            return;
        }
        // The glass is what a monitor in the world shows, whether or not anybody has the terminal open.
        if (!out.isEmpty()) {
            console.printed(false, out.lines());
        }
        if (viewers.isEmpty()) {
            return;
        }
        final TerminalKeyboard held = TerminalTools.keyboardOf(console);
        final Told before = this.told.get(session);
        if (out.isEmpty() && !ended && before != null && before.asking() == held.asking()
                && before.raw() == held.raw()) {
            return;
        }
        // A terminal open as the tool comes in front is told once that the prompt is taken, printed anything or not.
        if (ended) {
            this.told.remove(session);
        } else {
            this.told.put(session, new Told(held.asking(), held.raw()));
        }
        /* A tool that has just ended gives the prompt back, named a run at a time so it comes back in colour. */
        final CliLine shown = ended ? this.terminal.prompt(session) : null;
        final String prompt = shown == null ? "" : shown.text();
        final TerminalKeyboard keyboard = shown == null ? held : TerminalKeyboard.atPrompt(shown);
        this.say(viewers, prompt, out.lines(), keyboard);
    }

    /* What stood in front was stopped by somebody who is at no terminal: whoever has it open has its prompt again. */
    private void promptBack(final ServerLevel level) {
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (!viewers.isEmpty()) {
            final CliLine shown = this.terminal.prompt(AtTerminal.now());
            this.say(viewers, shown.text(), List.of(WireLine.of(new CliLine(STOPPED, CliStyle.DIM))),
                    TerminalKeyboard.atPrompt(shown));
        }
    }

    private void say(final List<ServerPlayer> viewers, final String prompt, final List<WireLine> lines,
                     final TerminalKeyboard keyboard) {
        for (final ServerPlayer viewer : viewers) {
            TerminalViewers.send(viewer, this.terminal.windowOf(viewer), prompt, lines, keyboard.busy(), keyboard,
                    keyboard);
        }
    }

    /**
     * What the screens showing a terminal were told of the tool in front of it, which goes out once and not every tick.
     *
     * @param asking whether it stands at a question
     * @param raw    whether it reads the keyboard key by key
     */
    private record Told(boolean asking, boolean raw) {
    }
}
