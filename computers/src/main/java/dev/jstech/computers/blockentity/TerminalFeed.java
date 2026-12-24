/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.WireSink;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.TerminalForeground;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Moves the tool in front of a machine's terminal along, once a tick, writes what it printed onto the terminal's
 * glass, which a monitor in the world shows, and sends it to whoever has the terminal open.
 *
 * <p>The tool runs whether or not anybody is there, because a compile does not stop when the player walks
 * away from it. What changes is only that with nobody near enough to see it, on its screen or on a monitor, it is
 * told there is nowhere to print, and makes none of the lines it would have printed: a machine unpacking an archive
 * in an empty room costs a comparison a tick, not eight hundred lines a second.
 */
final class TerminalFeed {

    private final IFedTerminal terminal;

    /** Whether the question the tool is standing at has been sent, so it goes out once and not every tick. */
    private boolean asked;
    /** Whether the terminals open were told that a tool is in front. */
    private boolean told;

    private static final String STOPPED = "^C";

    TerminalFeed(final IFedTerminal terminal) {
        this.terminal = terminal;
    }

    /** The feed of a computer, which has the one terminal. */
    static TerminalFeed of(final AbstractComputerBlockEntity machine) {
        return new TerminalFeed(IFedTerminal.of(machine));
    }

    void tick(final ServerLevel level) {
        final ComputerConsoleState console = this.terminal.console();
        if (console != null && console.takePromptBack()) {
            this.promptBack(level);
        }
        if (console == null || !console.foreground().running()) {
            this.asked = false;
            this.told = false;
            return;
        }
        final TerminalForeground front = console.foreground();
        final long now = level.getGameTime();
        // Read before the tool moves on: one that ends lets go of the window it was started from.
        final int session = front.session();
        front.findAgain(line -> this.terminal.remake(level, line, session), now);
        if (front.tool() == null) {
            return;
        }
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        // Lines are made while somebody can see them: on the terminal's screen, or on a monitor in the world nearby.
        final WireSink out = viewers.isEmpty() && !this.terminal.inSight(level) ? null : new WireSink();
        final boolean ended = front.advance(now, out);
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
        final boolean asking = held.asking();
        if (out.isEmpty() && !ended && asking == this.asked && this.told) {
            return;
        }
        // A terminal open as the tool comes in front is told once that the prompt is taken, printed anything or not.
        this.told = !ended;
        this.asked = asking;
        /* A tool that has just ended gives the prompt back, named a run at a time so it comes back in colour. */
        final CliLine shown = ended ? this.terminal.prompt(session) : null;
        final String prompt = shown == null ? "" : shown.text();
        final TerminalKeyboard keyboard = shown == null ? held : TerminalKeyboard.atPrompt(shown);
        say(viewers, prompt, out.lines(), keyboard);
    }

    /* What stood in front was stopped by somebody who is at no terminal: every terminal open has its prompt again. */
    private void promptBack(final ServerLevel level) {
        final List<ServerPlayer> viewers = this.terminal.watching(level);
        if (!viewers.isEmpty()) {
            final CliLine shown = this.terminal.prompt();
            say(viewers, shown.text(), List.of(WireLine.of(new CliLine(STOPPED, CliStyle.DIM))),
                    TerminalKeyboard.atPrompt(shown));
        }
    }

    // A desktop's terminal and a monitor's Console heading are shell views; a Command Prompt is its own screen.
    private static void say(final List<ServerPlayer> viewers, final String prompt, final List<WireLine> lines,
                            final TerminalKeyboard keyboard) {
        for (final ServerPlayer viewer : viewers) {
            PacketDistributor.sendToPlayer(viewer,
                    viewer.containerMenu instanceof DesktopMenu || viewer.containerMenu instanceof ComputerTerminalMenu
                            ? new DesktopShellOutputPayload(prompt, lines, keyboard)
                            : new CommandOutputPayload(prompt, lines, keyboard));
        }
    }
}
